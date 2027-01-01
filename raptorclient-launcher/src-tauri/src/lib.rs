use std::path::{Path, PathBuf};
use std::io::Cursor;
use std::process::Command;
use std::sync::{Mutex, OnceLock};

const MICROSOFT_CLIENT_ID: &str = "4ff196bb-781f-4c80-a581-6a6c4445fc05";
const MICROSOFT_DEVICE_CODE_URL: &str = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode";
const MICROSOFT_TOKEN_URL: &str = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token";
static MINECRAFT_ACCOUNT: OnceLock<Mutex<Option<(String, String, String)>>> = OnceLock::new();

fn minecraft_account_store() -> &'static Mutex<Option<(String, String, String)>> {
    MINECRAFT_ACCOUNT.get_or_init(|| Mutex::new(None))
}

#[derive(serde::Serialize)]
struct MicrosoftDeviceCode {
    device_code: String,
    user_code: String,
    verification_uri: String,
    expires_in: u64,
    interval: u64,
    message: String,
}

#[tauri::command]
async fn begin_microsoft_sign_in() -> Result<MicrosoftDeviceCode, String> {
    let response = reqwest::Client::new()
        .post(MICROSOFT_DEVICE_CODE_URL)
        .form(&[
            ("client_id", MICROSOFT_CLIENT_ID),
            ("scope", "XboxLive.signin offline_access openid profile"),
        ])
        .send()
        .await
        .map_err(|error| format!("Could not contact Microsoft sign-in: {error}"))?;
    let status = response.status();
    let body: serde_json::Value = response.json().await
        .map_err(|error| format!("Could not read Microsoft's sign-in response: {error}"))?;
    if !status.is_success() {
        return Err(body["error_description"].as_str().unwrap_or("Microsoft rejected the sign-in request. Check the app registration and permissions.").to_string());
    }
    Ok(MicrosoftDeviceCode {
        device_code: body["device_code"].as_str().ok_or("Microsoft did not return a device code.")?.to_string(),
        user_code: body["user_code"].as_str().ok_or("Microsoft did not return a user code.")?.to_string(),
        verification_uri: body["verification_uri"].as_str().ok_or("Microsoft did not return a verification URL.")?.to_string(),
        expires_in: body["expires_in"].as_u64().unwrap_or(900),
        interval: body["interval"].as_u64().unwrap_or(5),
        message: body["message"].as_str().unwrap_or("Open the Microsoft sign-in page and enter the code shown.").to_string(),
    })
}

async fn exchange_json(
    client: &reqwest::Client,
    url: &str,
    payload: serde_json::Value,
    stage: &str,
) -> Result<serde_json::Value, String> {
    let response = client.post(url).json(&payload).send().await
        .map_err(|error| format!("{stage}: network request failed: {error}"))?;
    let status = response.status();
    let body: serde_json::Value = response.json().await
        .map_err(|error| format!("{stage}: could not read response: {error}"))?;
    if !status.is_success() {
        let detail = body["Message"].as_str()
            .or_else(|| body["errorMessage"].as_str())
            .or_else(|| body["error"].as_str())
            .unwrap_or("The service rejected the request.");
        return Err(format!("{stage}: {detail} (HTTP {status})"));
    }
    Ok(body)
}

async fn authenticate_minecraft(microsoft_access_token: &str) -> Result<(String, String, String), String> {
    let client = reqwest::Client::new();
    let xbl = exchange_json(
        &client,
        "https://user.auth.xboxlive.com/user/authenticate",
        serde_json::json!({
            "Properties": {
                "AuthMethod": "RPS",
                "SiteName": "user.auth.xboxlive.com",
                "RpsTicket": format!("d={microsoft_access_token}")
            },
            "RelyingParty": "http://auth.xboxlive.com",
            "TokenType": "JWT"
        }),
        "Xbox Live authentication",
    ).await?;
    let xbl_token = xbl["Token"].as_str().ok_or("Xbox Live did not return a token.")?;
    let user_hash = xbl["DisplayClaims"]["xui"][0]["uhs"].as_str()
        .ok_or("Xbox Live did not return a user hash.")?;

    let xsts = exchange_json(
        &client,
        "https://xsts.auth.xboxlive.com/xsts/authorize",
        serde_json::json!({
            "Properties": {
                "SandboxId": "RETAIL",
                "UserTokens": [xbl_token]
            },
            "RelyingParty": "rp://api.minecraftservices.com/",
            "TokenType": "JWT"
        }),
        "Xbox security authentication",
    ).await?;
    let xsts_token = xsts["Token"].as_str().ok_or("Xbox security did not return a token.")?;

    let login = exchange_json(
        &client,
        "https://api.minecraftservices.com/authentication/login_with_xbox",
        serde_json::json!({
            "identityToken": format!("XBL3.0 x={user_hash};{xsts_token}")
        }),
        "Minecraft authentication",
    ).await?;
    let minecraft_token = login["access_token"].as_str()
        .ok_or("Minecraft did not return an access token.")?.to_string();

    let entitlements = client.get("https://api.minecraftservices.com/entitlements/mcstore")
        .bearer_auth(&minecraft_token).send().await
        .map_err(|error| format!("Could not check Minecraft ownership: {error}"))?;
    if !entitlements.status().is_success() {
        return Err(format!("Minecraft ownership check failed (HTTP {}).", entitlements.status()));
    }
    let entitlement_body: serde_json::Value = entitlements.json().await
        .map_err(|error| format!("Could not read Minecraft ownership: {error}"))?;
    if !entitlement_body["items"].as_array().is_some_and(|items| !items.is_empty()) {
        return Err("This Microsoft account does not appear to own Minecraft: Java Edition.".to_string());
    }

    let profile = client.get("https://api.minecraftservices.com/minecraft/profile")
        .bearer_auth(&minecraft_token).send().await
        .map_err(|error| format!("Could not load Minecraft profile: {error}"))?;
    if !profile.status().is_success() {
        return Err(format!("Minecraft profile is unavailable (HTTP {}).", profile.status()));
    }
    let profile_body: serde_json::Value = profile.json().await
        .map_err(|error| format!("Could not read Minecraft profile: {error}"))?;
    let name = profile_body["name"].as_str().ok_or(
        "No Java Edition profile was found for this account."
    )?.to_string();
    let uuid = profile_body["id"].as_str().ok_or("Minecraft profile UUID was missing.")?.to_string();
    Ok((minecraft_token, name, uuid))
}

#[tauri::command]
async fn poll_microsoft_sign_in(device_code: String) -> Result<String, String> {
    let response = reqwest::Client::new()
        .post(MICROSOFT_TOKEN_URL)
        .form(&[
            ("grant_type", "urn:ietf:params:oauth:grant-type:device_code"),
            ("client_id", MICROSOFT_CLIENT_ID),
            ("device_code", device_code.as_str()),
        ])
        .send()
        .await
        .map_err(|error| format!("Could not check Microsoft sign-in: {error}"))?;
    let status = response.status();
    let body: serde_json::Value = response.json().await
        .map_err(|error| format!("Could not read Microsoft's token response: {error}"))?;
    if status.is_success() {
        let microsoft_token = body["access_token"].as_str()
            .ok_or("Microsoft did not return an access token.")?.to_string();
        let (minecraft_token, profile_name, profile_uuid) = authenticate_minecraft(&microsoft_token).await?;
        *minecraft_account_store().lock().map_err(|_| "Sign-in storage is unavailable.".to_string())? = Some((minecraft_token, profile_name.clone(), profile_uuid));
        return Ok(format!("Minecraft account connected as {profile_name}. Ownership verified."));
    }
    match body["error"].as_str().unwrap_or("") {
        "authorization_pending" => Ok("Waiting for you to approve sign-in in your browser...".to_string()),
        "slow_down" => Ok("Microsoft asked us to slow down. Keep the sign-in page open and try again in a moment.".to_string()),
        "authorization_declined" => Err("Microsoft sign-in was declined.".to_string()),
        "expired_token" => Err("The sign-in code expired. Please start again.".to_string()),
        "bad_verification_code" => Err("Microsoft rejected the sign-in code. Please start again.".to_string()),
        _ => Err(body["error_description"].as_str().unwrap_or("Microsoft sign-in failed.").to_string()),
    }
}

#[tauri::command]
fn microsoft_sign_in_status() -> Result<bool, String> {
    Ok(minecraft_account_store().lock().map_err(|_| "Sign-in storage is unavailable.".to_string())?.is_some())
}


const VERSION_MANIFEST_URL: &str =
    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

#[tauri::command]
fn detect_java() -> Result<String, String> {
    let output = Command::new("java")
        .arg("-version")
        .output()
        .map_err(|_| {
            "Java was not found. Please install Java 25 or newer.".to_string()
        })?;

    if !output.status.success() {
        return Err("Java could not be started.".to_string());
    }

    let version = String::from_utf8_lossy(&output.stderr);
    let first_line = version.lines().next().unwrap_or("Java detected");

    Ok(first_line.to_string())
}

fn find_mod_project_root() -> Result<PathBuf, String> {
    let mut candidates = Vec::new();

    if let Ok(current_dir) = std::env::current_dir() {
        candidates.extend(current_dir.ancestors().map(PathBuf::from));
    }

    if let Ok(executable) = std::env::current_exe() {
        if let Some(parent) = executable.parent() {
            candidates.extend(parent.ancestors().map(PathBuf::from));
        }
    }

    for candidate in candidates {
        let wrapper = if cfg!(windows) {
            candidate.join("gradlew.bat")
        } else {
            candidate.join("gradlew")
        };

        if wrapper.is_file() && candidate.join("build.gradle").is_file() {
            return Ok(candidate);
        }
    }

    Err(
        "RaptorClient's development project was not found. Offline Dev Client is for running the source project from its folder; it is not a standalone Minecraft launcher."
            .to_string(),
    )
}

#[tauri::command]
fn launch_offline_dev_client() -> Result<String, String> {
    let project_root = find_mod_project_root()?;

    let mut command = if cfg!(windows) {
        let mut cmd = Command::new("cmd");
        cmd.args(["/C", "gradlew.bat", "runClient"]);
        cmd
    } else {
        let mut cmd = Command::new("./gradlew");
        cmd.arg("runClient");
        cmd
    };

    command
        .current_dir(&project_root)
        .stdin(std::process::Stdio::null())
        .stdout(std::process::Stdio::null())
        .stderr(std::process::Stdio::null())
        .spawn()
        .map_err(|error| format!("Could not start the Fabric development client: {error}"))?;

    Ok("Starting the local Fabric development client. The first launch may download Minecraft and Fabric files.".to_string())
}


fn game_directory() -> Result<PathBuf, String> {
    let base = if cfg!(windows) { std::env::var_os("APPDATA").map(PathBuf::from) }
        else { std::env::var_os("HOME").map(|v| PathBuf::from(v).join(".local").join("share")) }
        .ok_or("Could not locate application data folder.")?;
    Ok(base.join("RaptorClient").join("game"))
}

async fn get_json(client: &reqwest::Client, url: &str) -> Result<serde_json::Value, String> {
    client.get(url).send().await.map_err(|e| format!("Request failed: {e}"))?
        .error_for_status().map_err(|e| format!("Download failed: {e}"))?
        .json().await.map_err(|e| format!("Invalid JSON: {e}"))
}

async fn save_download(client: &reqwest::Client, url: &str, path: &Path) -> Result<(), String> {
    if path.is_file() { return Ok(()); }
    if let Some(parent) = path.parent() { std::fs::create_dir_all(parent).map_err(|e| e.to_string())?; }
    let bytes = client.get(url).send().await.map_err(|e| e.to_string())?
        .error_for_status().map_err(|e| e.to_string())?.bytes().await.map_err(|e| e.to_string())?;
    std::fs::write(path, &bytes).map_err(|e| format!("Could not save game file: {e}"))
}

fn is_library_allowed(lib: &serde_json::Value) -> bool {
    let Some(rules) = lib["rules"].as_array() else { return true; };
    let platform = if cfg!(windows) { "windows" } else if cfg!(target_os="macos") { "osx" } else { "linux" };
    let mut allowed = false;
    for rule in rules {
        if rule["os"]["name"].as_str().map(|v| v == platform).unwrap_or(true) {
            allowed = rule["action"].as_str() == Some("allow");
        }
    }
    allowed
}

#[tauri::command]
async fn install_and_launch_minecraft(version: String, ram_gb: u32) -> Result<String, String> {
    if !(2..=32).contains(&ram_gb) { return Err("RAM must be between 2 and 32 GB.".into()); }
    let (token, player, uuid) = minecraft_account_store().lock()
        .map_err(|_| "Account storage unavailable.".to_string())?.clone()
        .ok_or("Sign in with a Minecraft: Java Edition account before playing.")?;
    let client = reqwest::Client::new();
    let root = game_directory()?;
    let assets = root.join("assets");
    let libs = root.join("libraries");
    let versions = root.join("versions");
    let natives = root.join("natives");
    for dir in [&assets, &libs, &versions, &natives, &root.join("mods")] {
        std::fs::create_dir_all(dir).map_err(|e| e.to_string())?;
    }
    let manifest = get_json(&client, VERSION_MANIFEST_URL).await?;
    let entry = manifest["versions"].as_array().and_then(|v| v.iter().find(|x| x["id"].as_str()==Some(version.as_str())))
        .ok_or_else(|| format!("Minecraft version {version} was not found."))?;
    let vanilla = get_json(&client, entry["url"].as_str().ok_or("Minecraft metadata URL missing.")?).await?;
    let loader = "0.20.1";
    let fabric_url = format!("https://meta.fabricmc.net/v2/versions/loader/{}/{}/profile/json", version, loader);
    let fabric = get_json(&client, &fabric_url).await.map_err(|e| format!("Fabric loader not available for this Minecraft version: {e}"))?;

    let client_jar = versions.join(&version).join(format!("{}.jar", version));
    save_download(&client, vanilla["downloads"]["client"]["url"].as_str().ok_or("Client JAR URL missing.")?, &client_jar).await?;
    let asset_id = vanilla["assetIndex"]["id"].as_str().ok_or("Asset index missing.")?;
    let index_path = assets.join("indexes").join(format!("{}.json", asset_id));
    save_download(&client, vanilla["assetIndex"]["url"].as_str().ok_or("Asset index URL missing.")?, &index_path).await?;
    let index: serde_json::Value = serde_json::from_slice(&std::fs::read(index_path).map_err(|e| e.to_string())?)
        .map_err(|e| format!("Invalid asset index: {e}"))?;
    if let Some(objects) = index["objects"].as_object() {
        for object in objects.values() {
            if let Some(hash) = object["hash"].as_str() {
                if hash.len() >= 2 {
                    let rel = format!("{}/{}", &hash[..2], hash);
                    save_download(&client, &format!("https://resources.download.minecraft.net/{}", rel), &assets.join("objects").join(rel)).await?;
                }
            }
        }
    }

    let mut libraries = Vec::new();
    if let Some(items) = vanilla["libraries"].as_array() { libraries.extend(items.iter().cloned()); }
    if let Some(items) = fabric["libraries"].as_array() { libraries.extend(items.iter().cloned()); }
    let mut classpath = Vec::new();
    for lib in libraries.iter().filter(|v| is_library_allowed(v)) {
        if let Some(artifact) = lib["downloads"]["artifact"].as_object() {
            if let (Some(rel), Some(url)) = (artifact["path"].as_str(), artifact["url"].as_str()) {
                let path = libs.join(rel);
                save_download(&client, url, &path).await?;
                classpath.push(path.to_string_lossy().to_string());
            }
        } else if let Some(name) = lib["name"].as_str() {
            let p: Vec<&str> = name.split(':').collect();
            if p.len() >= 3 {
                let rel = format!("{}/{}/{}/{}-{}.jar", p[0].replace('.', "/"), p[1], p[2], p[1], p[2]);
                let path = libs.join(&rel);
                let base = lib["url"].as_str().unwrap_or("https://libraries.minecraft.net/");
                save_download(&client, &format!("{}{}", base.trim_end_matches('/'), format!("/{rel}")), &path).await?;
                classpath.push(path.to_string_lossy().to_string());
            }
        }
        let platform = if cfg!(windows) { "windows" } else if cfg!(target_os="macos") { "osx" } else { "linux" };
        let arch = if cfg!(target_arch="x86_64") { "64" } else { "32" };
        if let Some(template) = lib["natives"][platform].as_str() {
            let classifier = template.replace("${arch}", arch);
            if let Some(native) = lib["downloads"]["classifiers"][&classifier].as_object() {
                if let (Some(rel), Some(url)) = (native["path"].as_str(), native["url"].as_str()) {
                    let jar_path = libs.join(rel);
                    save_download(&client, url, &jar_path).await?;
                    let bytes = std::fs::read(&jar_path).map_err(|e| e.to_string())?;
                    let mut archive = zip::ZipArchive::new(Cursor::new(bytes)).map_err(|e| format!("Invalid native archive: {e}"))?;
                    for i in 0..archive.len() {
                        let mut item = archive.by_index(i).map_err(|e| e.to_string())?;
                        let name = item.name().to_string();
                        if name.starts_with("META-INF/") || name.contains("..") { continue; }
                        if name.ends_with(".dll") || name.ends_with(".so") || name.ends_with(".dylib") {
                            let filename = Path::new(&name).file_name().ok_or("Invalid native filename.")?;
                            let mut output = std::fs::File::create(root.join("natives").join(filename)).map_err(|e| e.to_string())?;
                            std::io::copy(&mut item, &mut output).map_err(|e| e.to_string())?;
                        }
                    }
                }
            }
        }
    }
    classpath.push(client_jar.to_string_lossy().to_string());

    let mut game_args = Vec::new();
    for group in [&vanilla["arguments"]["game"], &fabric["arguments"]["game"]] {
        if let Some(items) = group.as_array() {
            for item in items {
                if let Some(value) = item.as_str() { game_args.push(value.to_string()); }
                else if let Some(values) = item["value"].as_array() {
                    for value in values { if let Some(arg) = value.as_str() { game_args.push(arg.to_string()); } }
                } else if let Some(value) = item["value"].as_str() { game_args.push(value.to_string()); }
            }
        }
    }
    let game_path = root.to_string_lossy().to_string();
    let asset_path = assets.to_string_lossy().to_string();
    let resolve = |mut a: String| {
        a = a.replace("$" , "$"); // keep literal token prefix stable
        let pairs = [
            (concat!("$", "{auth_player_name}"), player.as_str()),
            (concat!("$", "{version_name}"), version.as_str()),
            (concat!("$", "{game_directory}"), game_path.as_str()),
            (concat!("$", "{assets_root}"), asset_path.as_str()),
            (concat!("$", "{assets_index_name}"), asset_id),
            (concat!("$", "{auth_uuid}"), uuid.as_str()),
            (concat!("$", "{auth_access_token}"), token.as_str()),
            (concat!("$", "{user_type}"), "msa"),
            (concat!("$", "{version_type}"), "release"),
            (concat!("$", "{user_properties}"), "{}"),
            (concat!("$", "{clientid}"), ""),
            (concat!("$", "{auth_xuid}"), "")
        ];
        for (key, val) in pairs { a = a.replace(key, val); }
        a
    };
    let main_class = fabric["mainClass"].as_str().or(vanilla["mainClass"].as_str()).ok_or("Minecraft main class missing.")?;
    let natives = root.join("natives");
    let native_path = natives.to_string_lossy().to_string();
    let mut jvm_args = Vec::new();
    if let Some(items) = vanilla["arguments"]["jvm"].as_array() {
        for item in items {
            if let Some(value) = item.as_str() { jvm_args.push(value.to_string()); }
            else if let Some(values) = item["value"].as_array() {
                for value in values { if let Some(arg) = value.as_str() { jvm_args.push(arg.to_string()); } }
            } else if let Some(value) = item["value"].as_str() { jvm_args.push(value.to_string()); }
        }
    }
    if let Some(items) = fabric["arguments"]["jvm"].as_array() {
        for item in items {
            if let Some(value) = item.as_str() { jvm_args.push(value.to_string()); }
            else if let Some(values) = item["value"].as_array() {
                for value in values { if let Some(arg) = value.as_str() { jvm_args.push(arg.to_string()); } }
            } else if let Some(value) = item["value"].as_str() { jvm_args.push(value.to_string()); }
        }
    }
    std::fs::create_dir_all(&natives).map_err(|e| e.to_string())?;
    let java = std::env::var("JAVA").unwrap_or_else(|_| "java".into());
    let mut cmd = Command::new(java);
    cmd.arg(format!("-Xmx{}G", ram_gb)).arg("-Xms1G");
    for arg in jvm_args {
        let arg = resolve(arg);
        if arg == "-cp" || arg == "-classpath" || arg == "${classpath}" { continue; }
        cmd.arg(arg.replace("${natives_directory}", &native_path));
    }
    cmd.arg(format!("-Djava.library.path={}", native_path))
        .arg("-cp").arg(classpath.join(if cfg!(windows) { ";" } else { ":" }))
        .arg(main_class).args(game_args.into_iter().map(resolve)).current_dir(&root);
    cmd.spawn().map_err(|e| format!("Could not launch Minecraft. Check Java is installed: {e}"))?;
    Ok(format!("Minecraft {} with Fabric is starting. Game folder: {}", version, root.display()))
}

#[tauri::command]
async fn search_mods(
    query: String,
    game_version: String,
) -> Result<serde_json::Value, String> {
    let facets = serde_json::json!([
        ["project_type:mod"],
        ["categories:fabric"],
        [format!("versions:{}", game_version)]
    ]);

    let facets_string = facets.to_string();

    let response = reqwest::Client::new()
        .get("https://api.modrinth.com/v2/search")
        .query(&[
            ("query", query.as_str()),
            ("facets", facets_string.as_str()),
            ("limit", "20"),
        ])
        .send()
        .await
        .map_err(|error| format!("Could not connect to Modrinth: {}", error))?;

    if !response.status().is_success() {
        return Err(format!(
            "Modrinth returned an error: {}",
            response.status()
        ));
    }

    response
        .json::<serde_json::Value>()
        .await
        .map_err(|error| format!("Could not read Modrinth results: {}", error))
}

#[tauri::command]
async fn get_minecraft_version_metadata(
    version: String,
) -> Result<serde_json::Value, String> {
    let client = reqwest::Client::new();

    let manifest_response = client
        .get(VERSION_MANIFEST_URL)
        .send()
        .await
        .map_err(|error| format!("Could not contact Mojang: {}", error))?;

    if !manifest_response.status().is_success() {
        return Err(format!(
            "Mojang manifest error: {}",
            manifest_response.status()
        ));
    }

    let manifest: serde_json::Value = manifest_response
        .json()
        .await
        .map_err(|error| format!("Could not read version manifest: {}", error))?;

    let versions = manifest["versions"]
        .as_array()
        .ok_or("Mojang version list was missing.")?;

    let version_entry = versions
        .iter()
        .find(|entry| entry["id"].as_str() == Some(version.as_str()))
        .ok_or_else(|| format!("Minecraft version {} was not found.", version))?;

    let metadata_url = version_entry["url"]
        .as_str()
        .ok_or("Minecraft metadata URL was missing.")?;

    let metadata_response = client
        .get(metadata_url)
        .send()
        .await
        .map_err(|error| format!("Could not download Minecraft metadata: {}", error))?;

    if !metadata_response.status().is_success() {
        return Err(format!(
            "Minecraft metadata error: {}",
            metadata_response.status()
        ));
    }

    metadata_response
        .json::<serde_json::Value>()
        .await
        .map_err(|error| format!("Could not read Minecraft metadata: {}", error))
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .plugin(tauri_plugin_opener::init())
        .invoke_handler(tauri::generate_handler![
            detect_java,
            begin_microsoft_sign_in,
            poll_microsoft_sign_in,
            microsoft_sign_in_status,
            launch_offline_dev_client,
            install_and_launch_minecraft,
            search_mods,
            get_minecraft_version_metadata
        ])
        .run(tauri::generate_context!())
        .expect("error while running RaptorClient");
}

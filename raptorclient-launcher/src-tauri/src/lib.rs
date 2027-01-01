use std::path::PathBuf;
use std::process::Command;
use std::sync::{Mutex, OnceLock};

const MICROSOFT_CLIENT_ID: &str = "4ff196bb-781f-4c80-a581-6a6c4445fc05";
const MICROSOFT_DEVICE_CODE_URL: &str = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode";
const MICROSOFT_TOKEN_URL: &str = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token";
static MICROSOFT_ACCESS_TOKEN: OnceLock<Mutex<Option<String>>> = OnceLock::new();

fn microsoft_token_store() -> &'static Mutex<Option<String>> {
    MICROSOFT_ACCESS_TOKEN.get_or_init(|| Mutex::new(None))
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
        let token = body["access_token"].as_str().ok_or("Microsoft did not return an access token.")?.to_string();
        *microsoft_token_store().lock().map_err(|_| "Sign-in storage is unavailable.".to_string())? = Some(token);
        return Ok("Microsoft account signed in. Xbox and Minecraft authorization are the next step.".to_string());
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
    Ok(microsoft_token_store().lock().map_err(|_| "Sign-in storage is unavailable.".to_string())?.is_some())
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
            search_mods,
            get_minecraft_version_metadata
        ])
        .run(tauri::generate_context!())
        .expect("error while running RaptorClient");
}

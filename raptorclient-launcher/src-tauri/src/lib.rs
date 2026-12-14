
use std::process::Command;

const VERSION_MANIFEST_URL: &str =
    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

#[tauri::command]
fn detect_java() -> Result<String, String> {
    let output = Command::new("java")
        .arg("-version")
        .output()
        .map_err(|_| {
            "Java was not found. Please install a compatible Java version.".to_string()
        })?;

    if !output.status.success() {
        return Err("Java could not be started.".to_string());
    }

    let version = String::from_utf8_lossy(&output.stderr);
    let first_line = version.lines().next().unwrap_or("Java detected");

    Ok(first_line.to_string())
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

    // Download Mojang's official version manifest.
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

    // Find the requested Minecraft version.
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

    // Download the official metadata for that version.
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
            search_mods,
            get_minecraft_version_metadata
        ])
        .run(tauri::generate_context!())
        .expect("error while running RaptorClient");
}

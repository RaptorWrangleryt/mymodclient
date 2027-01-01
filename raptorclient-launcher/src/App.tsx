
import { useState } from "preact/hooks";
import { invoke } from "@tauri-apps/api/core";
import { openUrl } from "@tauri-apps/plugin-opener";
import "./App.css";

interface ModResult {
  project_id: string;
  slug: string;
  title: string;
  description: string;
  author: string;
  downloads: number;
  icon_url?: string;
  project_type: string;
}

interface MicrosoftDeviceCode {
  device_code: string;
  user_code: string;
  verification_uri: string;
  expires_in: number;
  interval: number;
  message: string;
}

interface ModSearchResponse {
  hits: ModResult[];
  total_hits: number;
}

function App() {
  const [version, setVersion] = useState("26.2");
  const [ram, setRam] = useState("4");
  const [signedIn, setSignedIn] = useState(false);
  const [signingIn, setSigningIn] = useState(false);
  const [signInMessage, setSignInMessage] = useState("");
  const [deviceCodeInfo, setDeviceCodeInfo] = useState<MicrosoftDeviceCode | null>(null);
  const [page, setPage] = useState("home");
  const [javaStatus, setJavaStatus] = useState("Not checked");
  const [launchingOffline, setLaunchingOffline] = useState(false);

  const [modQuery, setModQuery] = useState("");
  const [mods, setMods] = useState<ModResult[]>([]);
  const [searchingMods, setSearchingMods] = useState(false);
  const [modError, setModError] = useState("");
  const [hasSearched, setHasSearched] = useState(false);


  async function signInMicrosoft() {
    if (signingIn) return;
    setSigningIn(true);
    setSignInMessage("Starting secure Microsoft sign-in...");
    setDeviceCodeInfo(null);
    try {
      const info = await invoke<MicrosoftDeviceCode>("begin_microsoft_sign_in");
      setDeviceCodeInfo(info);
      setSignInMessage(info.message);
      await openUrl(info.verification_uri);

      const startedAt = Date.now();
      while (Date.now() - startedAt < info.expires_in * 1000) {
        await new Promise((resolve) => setTimeout(resolve, Math.max(info.interval, 5) * 1000));
        const result = await invoke<string>("poll_microsoft_sign_in", {
          deviceCode: info.device_code,
        });
        if (result.startsWith("Minecraft account connected")) {
          setSignedIn(true);
          setSignInMessage(result);
          setDeviceCodeInfo(null);
          return;
        }
        setSignInMessage(result);
      }
      setSignInMessage("The sign-in code expired. Please try again.");
      setDeviceCodeInfo(null);
    } catch (error) {
      setSignInMessage(String(error));
      setDeviceCodeInfo(null);
    } finally {
      setSigningIn(false);
    }
  }

  async function play() {
    setLaunchingOffline(true);
    setJavaStatus("Checking Java...");

    try {
      if (!signedIn) {
        throw new Error("Sign in with your Minecraft: Java Edition account before playing.");
      }
      const java = await invoke<string>("detect_java");
      setJavaStatus("Java detected: " + java + ". Preparing Minecraft...");

      const result = await invoke<string>("install_and_launch_minecraft", {
        version,
        ramGb: Number(ram),
      });
      setJavaStatus(result);
    } catch (error) {
      setJavaStatus(String(error));
    } finally {
      setLaunchingOffline(false);
    }
  }

  async function searchMods() {
    setSearchingMods(true);
    setModError("");
    setHasSearched(true);
    setMods([]);

    try {
      const result = await invoke<ModSearchResponse>("search_mods", {
        query: modQuery.trim(),
        gameVersion: version,
      });

      setMods(result.hits || []);
    } catch (error) {
      setModError(String(error));
    } finally {
      setSearchingMods(false);
    }
  }

  return (
    <main class="launcher">
      <aside class="sidebar">
        <div class="brand">
          <div class="brand-icon">R</div>
          <div>
            <h1>RAPTOR<span>CLIENT</span></h1>
            <small>YOUR GAME. YOUR RULES.</small>
          </div>
        </div>

        <nav class="navigation">
          <button class={page === "home" ? "nav-item active" : "nav-item"} onClick={() => setPage("home")}>
            <span>⌂</span> Home
          </button>
          <button class={page === "mods" ? "nav-item active" : "nav-item"} onClick={() => setPage("mods")}>
            <span>◈</span> Mods
          </button>
          <button class={page === "settings" ? "nav-item active" : "nav-item"} onClick={() => setPage("settings")}>
            <span>⚙</span> Settings
          </button>
        </nav>

        <div class="sidebar-bottom">
          <div class="status-dot" />
          <span>LAUNCHER READY</span>
          <small>VERSION 1.0.5</small>
        </div>
      </aside>

      <section class="main-content">
        <header class="topbar">
          <div>
            <span class="eyebrow">RAPTORCLIENT / {page.toUpperCase()}</span>
            <h2>
              {page === "home"
                ? "Welcome back."
                : page === "mods"
                  ? "Your modifications."
                  : "Launcher settings."}
            </h2>
          </div>

          <button class="account" onClick={signInMicrosoft} disabled={signingIn || signedIn}>
            <span class="account-icon">♙</span>
            <span>{signedIn ? "Account connected" : signingIn ? "Signing in..." : "Sign in with Microsoft"}</span>
          </button>
        </header>

        {signInMessage && (
          <section class="mods-message">
            {signInMessage}
            {deviceCodeInfo && (
              <div>
                <strong>Code: {deviceCodeInfo.user_code}</strong>
                <p>Enter this code at {deviceCodeInfo.verification_uri}</p>
              </div>
            )}
          </section>
        )}

        {page === "home" && (
          <>
            <section class="hero">
              <div class="hero-glow" />
              <div class="hero-content">
                <span class="pill"><span class="status-dot" /> FABRIC CLIENT</span>
                <h1>UNLEASH<br /><span>YOUR GAME.</span></h1>
                <p>Welcome to RaptorClient. Your Minecraft experience, upgraded.</p>

                <button class="play-button" onClick={play} disabled={launchingOffline}>
                  <span>▶</span>
                  {launchingOffline ? "INSTALLING / STARTING..." : "PLAY MINECRAFT"}
                </button>

                <small class="play-note">{javaStatus}</small>
                <small class="play-note">Installs Minecraft and Fabric into your RaptorClient game folder on first launch.</small>
              </div>
              <div class="hero-mark">R</div>
              <div class="hero-version">RC / 001</div>
            </section>

            <div class="section-heading">
              <span>QUICK CONFIGURATION</span>
              <span class="line" />
            </div>

            <section class="config-grid">
              <div class="config-card">
                <div class="card-top">
                  <span class="card-icon">◇</span>
                  <span class="card-label">GAME VERSION</span>
                </div>
                <h3>Minecraft</h3>
                <select
                  value={version}
                  onChange={(e) => setVersion(e.currentTarget.value)}
                >
                  <option value="26.3">Minecraft 26.3</option>
                  <option value="26.2">Minecraft 26.2</option>
                  <option value="1.21.11">Minecraft 1.21.11</option>
                  <option value="1.21.10">Minecraft 1.21.10</option>
                  <option value="1.21.8">Minecraft 1.21.8</option>
                </select>
                <small>Selected version: {version}</small>
              </div>

              <div class="config-card">
                <div class="card-top">
                  <span class="card-icon">▤</span>
                  <span class="card-label">MEMORY ALLOCATION</span>
                </div>
                <h3>{ram} GB RAM</h3>
                <select
                  value={ram}
                  onChange={(e) => setRam(e.currentTarget.value)}
                >
                  <option value="2">2 GB</option>
                  <option value="4">4 GB</option>
                  <option value="6">6 GB</option>
                  <option value="8">8 GB</option>
                  <option value="12">12 GB</option>
                </select>
                <small>Memory preference for your game</small>
              </div>
            </section>
          </>
        )}

        {page === "mods" && (
          <>
            <div class="section-heading">
              <span>MODRINTH MOD BROWSER</span>
              <span class="line" />
            </div>

            <section class="mods-browser">
              <div class="mods-search">
                <input
                  type="text"
                  placeholder="Search Fabric mods..."
                  value={modQuery}
                  onInput={(e) => setModQuery(e.currentTarget.value)}
                  onKeyDown={(e) => {
                    if (e.key === "Enter" && !searchingMods) {
                      searchMods();
                    }
                  }}
                />

                <button
                  class="mods-search-button"
                  onClick={searchMods}
                  disabled={searchingMods}
                >
                  {searchingMods ? "SEARCHING..." : "SEARCH MODS"}
                </button>
              </div>

              <div class="mods-filter-info">
                <span>◇ FABRIC</span>
                <span>◇ MINECRAFT {version}</span>
                <span>◇ MODRINTH</span>
              </div>

              {searchingMods && (
                <div class="mods-message">
                  Searching Modrinth...
                </div>
              )}

              {modError && (
                <div class="mods-message mods-error">
                  {modError}
                </div>
              )}

              {!searchingMods && !modError && hasSearched && mods.length === 0 && (
                <div class="mods-message">
                  No mods found. Try another search.
                </div>
              )}

              {!hasSearched && (
                <div class="mods-message">
                  Search thousands of Fabric mods from Modrinth.
                </div>
              )}

              <div class="mods-list">
                {mods.map((mod) => (
                  <article class="mod-card" key={mod.project_id}>
                    {mod.icon_url ? (
                      <img class="mod-icon" src={mod.icon_url} alt="" />
                    ) : (
                      <div class="mod-icon mod-icon-placeholder">◈</div>
                    )}

                    <div class="mod-details">
                      <h3>{mod.title}</h3>
                      <p>{mod.description}</p>
                      <small>
                        By {mod.author} · {mod.downloads.toLocaleString()} downloads
                      </small>
                    </div>

                    <button
                      class="mod-view-button"
                      onClick={() =>
                        window.open(
                          `https://modrinth.com/mod/${mod.slug}`,
                          "_blank"
                        )
                      }
                    >
                      VIEW
                    </button>
                  </article>
                ))}
              </div>
            </section>
          </>
        )}

        {page === "settings" && (
          <section class="placeholder-panel">
            <div class="placeholder-icon">⚙</div>
            <h2>LAUNCHER SETTINGS</h2>
            <p>Your launcher preferences will live here.</p>
            <span>COMING SOON</span>
          </section>
        )}

        <footer class="footer">
          <span>RAPTORCLIENT © 2026</span>
          <span>BUILT FOR THE COMMUNITY <b>◆</b></span>
        </footer>
      </section>
    </main>
  );
}

export default App;

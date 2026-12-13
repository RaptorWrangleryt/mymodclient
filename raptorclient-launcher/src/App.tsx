
import { useState } from "preact/hooks";
import "./App.css";

function App() {
  const [version, setVersion] = useState("26.2");
  const [ram, setRam] = useState("4");
  const [signedIn, setSignedIn] = useState(false);
  const [page, setPage] = useState("home");
  const [launching, setLaunching] = useState(false);

  function play() {
    setLaunching(true);
    setTimeout(() => setLaunching(false), 1800);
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
          <button
            class={page === "home" ? "nav-item active" : "nav-item"}
            onClick={() => setPage("home")}
          >
            <span>⌂</span> Home
          </button>
          <button
            class={page === "mods" ? "nav-item active" : "nav-item"}
            onClick={() => setPage("mods")}
          >
            <span>◈</span> Mods
          </button>
          <button
            class={page === "settings" ? "nav-item active" : "nav-item"}
            onClick={() => setPage("settings")}
          >
            <span>⚙</span> Settings
          </button>
        </nav>

        <div class="sidebar-bottom">
          <div class="status-dot" />
          <span>LAUNCHER READY</span>
          <small>VERSION 1.0.0</small>
        </div>
      </aside>

      <section class="main-content">
        <header class="topbar">
          <div>
            <span class="eyebrow">RAPTORCLIENT / {page.toUpperCase()}</span>
            <h2>{page === "home" ? "Welcome back." : page === "mods" ? "Your modifications." : "Launcher settings."}</h2>
          </div>

          <button
            class={signedIn ? "account signed-in" : "account"}
            onClick={() => setSignedIn(!signedIn)}
          >
            <span class="account-icon">♙</span>
            <span>{signedIn ? "Demo Account" : "Sign in"}</span>
          </button>
        </header>

        {page === "home" && (
          <>
            <section class="hero">
              <div class="hero-glow" />
              <div class="hero-content">
                <span class="pill"><span class="status-dot" /> FABRIC CLIENT</span>
                <h1>UNLEASH<br /><span>YOUR GAME.</span></h1>
                <p>
                  Welcome to RaptorClient. Your Minecraft experience,
                  upgraded.
                </p>

                <button class="play-button" onClick={play}>
                  <span>{launching ? "PREPARING..." : "▶"}</span>
                  {launching ? "GETTING READY" : "PLAY NOW"}
                </button>
                <small class="play-note">
                  {launching
                    ? "This is a visual preview. Game launching isn't connected yet."
                    : "YOUR NEXT ADVENTURE STARTS HERE"}
                </small>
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
          <section class="placeholder-panel">
            <div class="placeholder-icon">◈</div>
            <h2>MOD MANAGEMENT</h2>
            <p>Your Fabric mods will be managed here.</p>
            <span>COMING SOON</span>
          </section>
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

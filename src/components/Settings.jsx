import React from 'react';

export default function Settings({
  settings,
  onUpdateSettings,
  onResetProgress,
  onBack
}) {
  return (
    <main className="taju-shell">
      <div className="taju-portrait-frame" style={{ justifyContent: 'flex-start' }}>
        <header className="taju-topbar">
          <button
            type="button"
            className="taju-back-btn"
            onClick={onBack}
            aria-label="Back to Main Menu"
          >
            ←
          </button>
          <div>
            <h1 className="taju-screen-title">RACE SETTINGS</h1>
            <div className="taju-screen-subtitle">CONTROLS, AUDIO &amp; STORAGE</div>
          </div>
        </header>

        <section className="taju-settings-group">
          <div className="taju-screen-subtitle">AUDIO &amp; HAPTICS</div>

          <label className="taju-setting-row">
            <span>Engine &amp; UI Sound FX</span>
            <input
              type="checkbox"
              checked={settings.soundEnabled}
              onChange={(e) => onUpdateSettings({ soundEnabled: e.target.checked })}
            />
          </label>

          <label className="taju-setting-row">
            <span>Pit Radio &amp; Music</span>
            <input
              type="checkbox"
              checked={settings.musicEnabled}
              onChange={(e) => onUpdateSettings({ musicEnabled: e.target.checked })}
            />
          </label>

          <label className="taju-setting-row">
            <span>Haptic Kerb Feedback</span>
            <input
              type="checkbox"
              checked={settings.vibrationEnabled}
              onChange={(e) => onUpdateSettings({ vibrationEnabled: e.target.checked })}
            />
          </label>
        </section>

        <section className="taju-settings-group">
          <div className="taju-screen-subtitle">DRIVING &amp; CANVAS</div>

          <div>
            <div style={{ fontSize: '0.85rem', marginBottom: 8 }}>Steering Control Mode</div>
            <div className="taju-chip-row">
              <button
                type="button"
                className={`taju-chip ${settings.controlScheme === 'touch_lanes' ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ controlScheme: 'touch_lanes' })}
              >
                Touch Lanes
              </button>
              <button
                type="button"
                className={`taju-chip ${settings.controlScheme === 'tilt_steer' ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ controlScheme: 'tilt_steer' })}
              >
                Tilt Steer
              </button>
            </div>
          </div>

          <div>
            <div style={{ fontSize: '0.85rem', marginBottom: 8 }}>Canvas Render Quality</div>
            <div className="taju-chip-row">
              <button
                type="button"
                className={`taju-chip ${settings.graphicsQuality === 'high' ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ graphicsQuality: 'high' })}
              >
                High (60 FPS)
              </button>
              <button
                type="button"
                className={`taju-chip ${settings.graphicsQuality === 'balanced' ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ graphicsQuality: 'balanced' })}
              >
                Balanced
              </button>
            </div>
          </div>
        </section>

        <button
          type="button"
          className="taju-btn taju-btn-danger-outline"
          onClick={onResetProgress}
        >
          RESET LOCAL RACE DATA
        </button>
      </div>
    </main>
  );
}

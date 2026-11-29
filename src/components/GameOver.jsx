import React from 'react';

export default function GameOver({ gameData, sessionResult, onRetry, onMainMenu }) {
  return (
    <main className="taju-shell">
      <div className="taju-portrait-frame" style={{ justifyContent: 'center' }}>
        <section className="taju-placeholder-box">
          {sessionResult?.isNewBest && (
            <div className="taju-new-best-pill">NEW BEST RECORD</div>
          )}
          <h1 style={{ margin: '0 0 6px', fontSize: '1.35rem', letterSpacing: '0.1em' }}>
            CRASHED • GAME OVER
          </h1>
          <div className="taju-screen-subtitle" style={{ marginBottom: 18 }}>
            RACE TELEMETRY SUMMARY
          </div>

          <div className="taju-stats-grid" style={{ marginBottom: 10 }}>
            <div className="taju-stat-card" style={{ '--stat-accent': '#FF2A1F' }}>
              <div>
                <div className="taju-stat-label">SESSION SCORE</div>
                <div className="taju-stat-value">{sessionResult?.score ?? 0}</div>
              </div>
            </div>
            <div className="taju-stat-card" style={{ '--stat-accent': '#00E5FF' }}>
              <div>
                <div className="taju-stat-label">DISTANCE</div>
                <div className="taju-stat-value">{sessionResult?.distanceMeters ?? 0}m</div>
              </div>
            </div>
          </div>

          <div className="taju-stats-grid" style={{ marginBottom: 20 }}>
            <div className="taju-stat-card" style={{ '--stat-accent': '#FF2A1F' }}>
              <div>
                <div className="taju-stat-label">BEST SCORE</div>
                <div className="taju-stat-value">{gameData.bestScore}</div>
              </div>
            </div>
            <div className="taju-stat-card" style={{ '--stat-accent': '#FFB800' }}>
              <div>
                <div className="taju-stat-label">COINS EARNED</div>
                <div className="taju-stat-value">+{sessionResult?.coinsEarned ?? 0}</div>
              </div>
            </div>
          </div>

          <div className="taju-actions">
            <button type="button" className="taju-btn taju-btn-play" onClick={onRetry}>
              ↻ RESTART
            </button>
            <button type="button" className="taju-btn taju-btn-secondary" onClick={onMainMenu}>
              MAIN MENU
            </button>
          </div>
        </section>
      </div>
    </main>
  );
}

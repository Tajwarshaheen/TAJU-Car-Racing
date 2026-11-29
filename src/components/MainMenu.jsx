import React from 'react';
import { getCarById } from '../game/carsCatalog';

export default function MainMenu({
  gameData,
  onPlay,
  onOpenGarage,
  onOpenSettings
}) {
  const activeCar = getCarById(gameData.selectedCarId);

  return (
    <main className="taju-shell">
      <div className="taju-portrait-frame">
        <div>
          <header className="taju-header">
            <div className="taju-logo-row">
              <span className="taju-brand-badge">TAJU</span>
              <span className="taju-brand-sub">CAR RACING</span>
            </div>
            <div className="taju-phase-pill">
              <span className="taju-status-dot" />
              <span>PHASE 1 • ENGINE READY</span>
            </div>
          </header>

          <section
            className="taju-stats-grid"
            style={{ marginTop: 14 }}
            aria-label="Player Telemetry"
          >
            <div
              className="taju-stat-card"
              style={{ '--stat-accent': '#FF2A1F' }}
            >
              <div className="taju-stat-icon" aria-hidden="true">🏆</div>
              <div>
                <div className="taju-stat-label">BEST SCORE</div>
                <div className="taju-stat-value">
                  {Number(gameData.bestScore || 0).toLocaleString()}
                </div>
              </div>
            </div>

            <div
              className="taju-stat-card"
              style={{ '--stat-accent': '#FFB800' }}
            >
              <div className="taju-stat-icon" aria-hidden="true">🪙</div>
              <div>
                <div className="taju-stat-label">COIN BALANCE</div>
                <div className="taju-stat-value">
                  {Number(gameData.coins || 0).toLocaleString()}
                </div>
              </div>
            </div>
          </section>
        </div>

        <section className="taju-hero-card" aria-label="Selected Racing Car">
          <div className="taju-hero-visual">
            <span className="taju-active-tag">ACTIVE MACHINE</span>
            <img src={activeCar.assetPath} alt={activeCar.name} />
          </div>
          <div className="taju-hero-body">
            <div className="taju-hero-title-row">
              <div>
                <h2 className="taju-car-name">{activeCar.name}</h2>
                <span className="taju-car-cat">{activeCar.category}</span>
              </div>
              <span className="taju-spec-badge">SPEC READY</span>
            </div>

            <div className="taju-bars-row">
              <div>
                <div className="taju-bar-label-row">
                  <span>SPEED</span>
                  <span>{activeCar.topSpeed}</span>
                </div>
                <div className="taju-bar-track">
                  <div
                    className="taju-bar-fill"
                    style={{ width: `${activeCar.topSpeed}%`, background: '#FF2A1F' }}
                  />
                </div>
              </div>
              <div>
                <div className="taju-bar-label-row">
                  <span>ACCEL</span>
                  <span>{activeCar.acceleration}</span>
                </div>
                <div className="taju-bar-track">
                  <div
                    className="taju-bar-fill"
                    style={{ width: `${activeCar.acceleration}%`, background: '#FFB800' }}
                  />
                </div>
              </div>
              <div>
                <div className="taju-bar-label-row">
                  <span>GRIP</span>
                  <span>{activeCar.handling}</span>
                </div>
                <div className="taju-bar-track">
                  <div
                    className="taju-bar-fill"
                    style={{ width: `${activeCar.handling}%`, background: '#00E5FF' }}
                  />
                </div>
              </div>
            </div>
          </div>
        </section>

        <section className="taju-actions">
          <button
            type="button"
            className="taju-btn taju-btn-play"
            onClick={onPlay}
          >
            <span>▶</span>
            <span>PLAY</span>
          </button>

          <div className="taju-btn-row">
            <button
              type="button"
              className="taju-btn taju-btn-secondary"
              onClick={onOpenGarage}
            >
              <span>🏎️</span>
              <span>GARAGE</span>
            </button>
            <button
              type="button"
              className="taju-btn taju-btn-secondary"
              onClick={onOpenSettings}
            >
              <span>⚙️</span>
              <span>SETTINGS</span>
            </button>
          </div>

          <footer className="taju-footer">
            TAJU MOTORSPORT • com.taju.carracing
          </footer>
        </section>
      </div>
    </main>
  );
}

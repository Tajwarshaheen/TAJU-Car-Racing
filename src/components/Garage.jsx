import React from 'react';
import { CARS_CATALOG } from '../game/carsCatalog';

export default function Garage({ gameData, onSelectCar, onBack }) {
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
            <h1 className="taju-screen-title">TAJU GARAGE</h1>
            <div className="taju-screen-subtitle">SELECT YOUR RACING CHASSIS</div>
          </div>
        </header>

        <div
          className="taju-stat-card"
          style={{ '--stat-accent': '#FFB800', justifyContent: 'space-between' }}
        >
          <span className="taju-stat-label">COIN BALANCE</span>
          <span className="taju-stat-value" style={{ color: '#FFB800' }}>
            🪙 {Number(gameData.coins || 0).toLocaleString()}
          </span>
        </div>

        <section className="taju-card-list">
          {CARS_CATALOG.map((car) => {
            const isUnlocked = gameData.unlockedCarIds.includes(car.id);
            const isSelected = gameData.selectedCarId === car.id;

            return (
              <article
                key={car.id}
                className="taju-hero-card"
                style={{
                  borderColor: isSelected ? '#FF2A1F' : '#2D3342'
                }}
              >
                <div className="taju-hero-visual" style={{ height: 145 }}>
                  <span className="taju-active-tag">
                    {isSelected ? 'EQUIPPED' : isUnlocked ? 'UNLOCKED' : `LOCKED • ${car.unlockCost}`}
                  </span>
                  <img src={car.assetPath} alt={car.name} />
                </div>
                <div className="taju-hero-body">
                  <div className="taju-hero-title-row">
                    <div>
                      <h2 className="taju-car-name">{car.name}</h2>
                      <span className="taju-car-cat">{car.category}</span>
                    </div>
                  </div>
                  <div className="taju-bars-row" style={{ marginBottom: 12 }}>
                    <div>
                      <div className="taju-bar-label-row">
                        <span>SPEED</span>
                        <span>{car.topSpeed}</span>
                      </div>
                      <div className="taju-bar-track">
                        <div
                          className="taju-bar-fill"
                          style={{ width: `${car.topSpeed}%`, background: '#FF2A1F' }}
                        />
                      </div>
                    </div>
                    <div>
                      <div className="taju-bar-label-row">
                        <span>ACCEL</span>
                        <span>{car.acceleration}</span>
                      </div>
                      <div className="taju-bar-track">
                        <div
                          className="taju-bar-fill"
                          style={{ width: `${car.acceleration}%`, background: '#FFB800' }}
                        />
                      </div>
                    </div>
                    <div>
                      <div className="taju-bar-label-row">
                        <span>GRIP</span>
                        <span>{car.handling}</span>
                      </div>
                      <div className="taju-bar-track">
                        <div
                          className="taju-bar-fill"
                          style={{ width: `${car.handling}%`, background: '#00E5FF' }}
                        />
                      </div>
                    </div>
                  </div>

                  <button
                    type="button"
                    className={`taju-btn ${isSelected ? 'taju-btn-secondary' : 'taju-btn-play'}`}
                    style={{
                      width: '100%',
                      minHeight: 46,
                      fontSize: '0.85rem',
                      opacity: isUnlocked ? 1 : 0.6
                    }}
                    disabled={!isUnlocked || isSelected}
                    onClick={() => onSelectCar(car.id)}
                  >
                    {isSelected
                      ? 'EQUIPPED'
                      : isUnlocked
                        ? 'SELECT MACHINE'
                        : `UNLOCK IN PHASE 2 (${car.unlockCost} COINS)`}
                  </button>
                </div>
              </article>
            );
          })}
        </section>
      </div>
    </main>
  );
}

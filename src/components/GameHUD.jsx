import React from 'react';

export default function GameHUD({
  score = 0,
  distanceMeters = 0,
  coins = 0,
  speedKmh = 0,
  isPaused = false,
  onBack,
  onTogglePause
}) {
  return (
    <div className="taju-hud">
      <button
        type="button"
        className="taju-back-btn"
        onClick={onBack}
        aria-label="Return to Main Menu"
      >
        ←
      </button>

      <div className="taju-hud-metrics">
        <div className="taju-hud-pill">
          <span>SCORE</span>
          <strong>{score}</strong>
        </div>
        <div className="taju-hud-pill">
          <span>DIST</span>
          <strong>{distanceMeters}m</strong>
        </div>
        <div className="taju-hud-pill">
          <span>COINS</span>
          <strong style={{ color: '#FFB800' }}>{coins}</strong>
        </div>
        <div className="taju-hud-pill">
          <span>KM/H</span>
          <strong style={{ color: '#00E5FF' }}>{speedKmh}</strong>
        </div>
      </div>

      <button
        type="button"
        className="taju-back-btn"
        onClick={onTogglePause}
        aria-label={isPaused ? 'Resume' : 'Pause'}
        style={{
          borderColor: isPaused ? '#FF2A1F' : undefined
        }}
      >
        {isPaused ? '▶' : '⏸'}
      </button>
    </div>
  );
}

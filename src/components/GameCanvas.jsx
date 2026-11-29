import React, { useEffect, useRef, useState, useCallback } from 'react';
import GameHUD from './GameHUD';
import { getCarById } from '../game/carsCatalog';
import {
  STEER,
  createInitialRaceState,
  renderRaceFrame,
  stepRaceState
} from '../game/canvasEngineShell';

export default function GameCanvas({
  gameData,
  onBack,
  onGameOver
}) {
  const canvasRef = useRef(null);
  const raceStateRef = useRef(createInitialRaceState());
  const steerRef = useRef(STEER.NONE);
  const keysRef = useRef({ left: false, right: false });
  const rafRef = useRef(null);

  const selectedCar = getCarById(gameData.selectedCarId);
  const [hud, setHud] = useState({
    score: 0,
    distanceMeters: 0,
    coins: 0,
    speedKmh: 112
  });
  const [isPaused, setIsPaused] = useState(false);

  const syncSteerFromKeys = useCallback(() => {
    if (keysRef.current.left && !keysRef.current.right) {
      steerRef.current = STEER.LEFT;
    } else if (keysRef.current.right && !keysRef.current.left) {
      steerRef.current = STEER.RIGHT;
    } else {
      steerRef.current = STEER.NONE;
    }
  }, []);

  const handleRestart = useCallback(() => {
    raceStateRef.current = createInitialRaceState();
    steerRef.current = STEER.NONE;
    setHud({ score: 0, distanceMeters: 0, coins: 0, speedKmh: 112 });
    setIsPaused(false);
  }, []);

  // Keyboard arrow-key controls + Escape/P pause shortcut
  useEffect(() => {
    const onKeyDown = (e) => {
      if (e.key === 'ArrowLeft' || e.key === 'a' || e.key === 'A') {
        keysRef.current.left = true;
        syncSteerFromKeys();
      } else if (e.key === 'ArrowRight' || e.key === 'd' || e.key === 'D') {
        keysRef.current.right = true;
        syncSteerFromKeys();
      } else if ((e.key === 'Escape' || e.key === 'p' || e.key === 'P') && !raceStateRef.current.isGameOver) {
        setIsPaused((prev) => !prev);
      }
    };

    const onKeyUp = (e) => {
      if (e.key === 'ArrowLeft' || e.key === 'a' || e.key === 'A') {
        keysRef.current.left = false;
        syncSteerFromKeys();
      } else if (e.key === 'ArrowRight' || e.key === 'd' || e.key === 'D') {
        keysRef.current.right = false;
        syncSteerFromKeys();
      }
    };

    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, [syncSteerFromKeys]);

  // requestAnimationFrame game loop — stops cleanly on pause, game over, or unmount
  useEffect(() => {
    renderRaceFrame(canvasRef.current, raceStateRef.current, { carId: selectedCar.id });

    if (isPaused || raceStateRef.current.isGameOver) {
      return undefined;
    }

    let lastTime = 0;
    let gameOverTimeout = null;

    const loop = (timestamp) => {
      if (lastTime === 0) {
        lastTime = timestamp;
      }
      const deltaSeconds = (timestamp - lastTime) / 1000;
      lastTime = timestamp;

      const nextState = stepRaceState(
        raceStateRef.current,
        deltaSeconds,
        steerRef.current,
        selectedCar
      );
      raceStateRef.current = nextState;

      renderRaceFrame(canvasRef.current, nextState, { carId: selectedCar.id });
      setHud({
        score: nextState.score,
        distanceMeters: Math.floor(nextState.distanceMeters),
        coins: nextState.coinsCollected,
        speedKmh: nextState.speedKmh
      });

      if (nextState.isGameOver) {
        gameOverTimeout = window.setTimeout(() => {
          onGameOver({
            score: nextState.score,
            coinsEarned: nextState.coinsCollected,
            distanceMeters: Math.floor(nextState.distanceMeters)
          });
        }, 320);
        return;
      }

      rafRef.current = window.requestAnimationFrame(loop);
    };

    rafRef.current = window.requestAnimationFrame(loop);

    return () => {
      if (rafRef.current !== null) {
        window.cancelAnimationFrame(rafRef.current);
        rafRef.current = null;
      }
      if (gameOverTimeout !== null) {
        window.clearTimeout(gameOverTimeout);
      }
    };
  }, [isPaused, selectedCar, onGameOver]);

  const pointerStartXRef = useRef(null);

  const handleCanvasPointerDown = (e) => {
    if (isPaused || raceStateRef.current.isGameOver) return;
    pointerStartXRef.current = e.clientX;
    const rect = e.currentTarget.getBoundingClientRect();
    const x = e.clientX - rect.left;
    steerRef.current = x < rect.width / 2 ? STEER.LEFT : STEER.RIGHT;
  };

  const handleCanvasPointerMove = (e) => {
    if (pointerStartXRef.current === null || isPaused || raceStateRef.current.isGameOver) return;
    const dx = e.clientX - pointerStartXRef.current;
    if (Math.abs(dx) > 4) {
      steerRef.current = dx < 0 ? STEER.LEFT : STEER.RIGHT;
      pointerStartXRef.current = e.clientX;
    }
  };

  const handleSteerRelease = () => {
    pointerStartXRef.current = null;
    steerRef.current = STEER.NONE;
  };

  return (
    <main className="taju-shell">
      <div className="taju-canvas-stage">
        <canvas
          ref={canvasRef}
          className="taju-canvas"
          onPointerDown={handleCanvasPointerDown}
          onPointerMove={handleCanvasPointerMove}
          onPointerUp={handleSteerRelease}
          onPointerCancel={handleSteerRelease}
          onPointerLeave={handleSteerRelease}
        />

        <GameHUD
          score={hud.score}
          distanceMeters={hud.distanceMeters}
          coins={hud.coins}
          speedKmh={hud.speedKmh}
          isPaused={isPaused}
          onBack={onBack}
          onTogglePause={() => {
            if (!raceStateRef.current.isGameOver) {
              setIsPaused((prev) => !prev);
            }
          }}
        />

        {!isPaused && (
          <div className="taju-touch-controls">
            <button
              type="button"
              className="taju-steer-pad"
              aria-label="Steer Left"
              onPointerDown={() => {
                steerRef.current = STEER.LEFT;
              }}
              onPointerUp={handleSteerRelease}
              onPointerCancel={handleSteerRelease}
              onPointerLeave={handleSteerRelease}
            >
              ◀
            </button>
            <button
              type="button"
              className="taju-steer-pad"
              aria-label="Steer Right"
              onPointerDown={() => {
                steerRef.current = STEER.RIGHT;
              }}
              onPointerUp={handleSteerRelease}
              onPointerCancel={handleSteerRelease}
              onPointerLeave={handleSteerRelease}
            >
              ▶
            </button>
          </div>
        )}

        {isPaused && (
          <div className="taju-pause-backdrop">
            <div className="taju-placeholder-box">
              <h2 style={{ margin: '0 0 6px', fontSize: '1.2rem', letterSpacing: '0.1em' }}>
                RACE PAUSED
              </h2>
              <p style={{ margin: '0 0 18px', fontSize: '0.82rem', color: '#9CA3AF' }}>
                Tap Resume to continue your run.
              </p>
              <div className="taju-actions">
                <button
                  type="button"
                  className="taju-btn taju-btn-play"
                  onClick={() => setIsPaused(false)}
                >
                  ▶ RESUME
                </button>
                <div className="taju-btn-row">
                  <button
                    type="button"
                    className="taju-btn taju-btn-secondary"
                    onClick={handleRestart}
                  >
                    ↻ RESTART
                  </button>
                  <button
                    type="button"
                    className="taju-btn taju-btn-secondary"
                    onClick={onBack}
                  >
                    MAIN MENU
                  </button>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    </main>
  );
}

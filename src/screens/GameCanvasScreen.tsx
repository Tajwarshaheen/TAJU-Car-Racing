import React, { useEffect, useRef, useState } from 'react';
import {
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  ChevronUp,
  Flag,
  Home,
  ListMusic,
  Play,
  RotateCcw,
  Zap,
} from 'lucide-react';
import { drawPseudo3DHighway } from '../canvas/gameCanvasRenderer';
import { GameHudOverlay, RacingSpeedometerHud } from '../components/GameHudOverlay';
import { TajuPrimaryButton, TajuSecondaryButton } from '../components/RacingComponents';
import { CarCatalog, MapCatalog } from '../data/catalogs';
import { RacingSessionState, SteerInput } from '../game/RacingEngine';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  CameraMode,
  ControlLayout,
  ControlScheme,
  GAME_MODE_META,
  GameMode,
  GameUiState,
  WEATHER_META,
} from '../types/racing';

interface GameCanvasScreenProps {
  uiState: GameUiState;
  sessionState: RacingSessionState;
  isPaused: boolean;
  onStepRace: (
    deltaSeconds: number,
    steer: SteerInput,
    accelerate: boolean,
    brake: boolean,
    nitro: boolean
  ) => void;
  onSetPaused: (paused: boolean) => void;
  onPauseAudio: () => void;
  onEndFreeDrive: () => void;
  onRestartRace: () => void;
  onBackClick: () => void;
  onCycleCamera: () => void;
  onGameOver: () => void;
  onOpenMusicPlayer?: () => void;
}

export const GameCanvasScreen: React.FC<GameCanvasScreenProps> = ({
  uiState,
  sessionState,
  isPaused,
  onStepRace,
  onSetPaused,
  onPauseAudio,
  onEndFreeDrive,
  onRestartRace,
  onBackClick,
  onCycleCamera,
  onGameOver,
  onOpenMusicPlayer,
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const selectedCar = CarCatalog.getCustomizedCar(uiState);
  const selectedMap = MapCatalog.getById(sessionState.mapId);
  const controlScheme = uiState.settings.controlScheme;
  const controlLayout = uiState.settings.controlLayout;

  const [touchSteer, setTouchSteer] = useState<SteerInput>(SteerInput.NONE);
  const [tiltSteer, setTiltSteer] = useState<SteerInput>(SteerInput.NONE);
  const [leftKeyDown, setLeftKeyDown] = useState(false);
  const [rightKeyDown, setRightKeyDown] = useState(false);

  const [touchAccelerate, setTouchAccelerate] = useState(false);
  const [touchBrake, setTouchBrake] = useState(false);
  const [touchNitro, setTouchNitro] = useState(false);
  const [accelKeyDown, setAccelKeyDown] = useState(false);
  const [brakeKeyDown, setBrakeKeyDown] = useState(false);
  const [nitroKeyDown, setNitroKeyDown] = useState(false);

  const activeSteer: SteerInput =
    leftKeyDown && !rightKeyDown
      ? SteerInput.LEFT
      : rightKeyDown && !leftKeyDown
        ? SteerInput.RIGHT
        : touchSteer !== SteerInput.NONE
          ? touchSteer
          : controlScheme === ControlScheme.TILT_STEER
            ? tiltSteer
            : SteerInput.NONE;

  const isAccelerateHeld = touchAccelerate || accelKeyDown;
  const isBrakeHeld = touchBrake || brakeKeyDown;
  const isNitroHeld = touchNitro || nitroKeyDown;

  // Live mutable refs for the 60fps requestAnimationFrame physics & render loop
  const activeSteerRef = useRef(activeSteer);
  activeSteerRef.current = activeSteer;
  const isAccelerateHeldRef = useRef(isAccelerateHeld);
  isAccelerateHeldRef.current = isAccelerateHeld;
  const isBrakeHeldRef = useRef(isBrakeHeld);
  isBrakeHeldRef.current = isBrakeHeld;
  const isNitroHeldRef = useRef(isNitroHeld);
  isNitroHeldRef.current = isNitroHeld;

  const sessionStateRef = useRef(sessionState);
  sessionStateRef.current = sessionState;
  const selectedMapRef = useRef(selectedMap);
  selectedMapRef.current = selectedMap;
  const selectedCarRef = useRef(selectedCar);
  selectedCarRef.current = selectedCar;
  const uiStateRef = useRef(uiState);
  uiStateRef.current = uiState;
  const isPausedRef = useRef(isPaused);
  isPausedRef.current = isPaused;
  const onStepRaceRef = useRef(onStepRace);
  onStepRaceRef.current = onStepRace;
  const onCycleCameraRef = useRef(onCycleCamera);
  onCycleCameraRef.current = onCycleCamera;
  const onSetPausedRef = useRef(onSetPaused);
  onSetPausedRef.current = onSetPaused;
  const onPauseAudioRef = useRef(onPauseAudio);
  onPauseAudioRef.current = onPauseAudio;

  // Smooth camera transition state inside render loop
  const camStateRef = useRef({
    horizonRatio: 0.33,
    roadWidthScale: 1.0,
    camTrackMult: 0.11,
    chaseAlpha: 1,
    hoodAlpha: 0,
    cockpitAlpha: 0,
  });

  // Pause audio cleanly on unmount
  useEffect(() => {
    return () => {
      onPauseAudioRef.current();
    };
  }, []);

  // Auto-pause on tab visibility hidden / blur
  useEffect(() => {
    const handleVisibility = () => {
      if (document.hidden && !sessionStateRef.current.isGameOver) {
        onPauseAudioRef.current();
        onSetPausedRef.current(true);
      }
    };
    document.addEventListener('visibilitychange', handleVisibility);
    return () => document.removeEventListener('visibilitychange', handleVisibility);
  }, []);

  // Clear held controls when paused or game over
  useEffect(() => {
    if (isPaused || sessionState.isGameOver) {
      setTouchSteer(SteerInput.NONE);
      setTiltSteer(SteerInput.NONE);
      setLeftKeyDown(false);
      setRightKeyDown(false);
      setTouchAccelerate(false);
      setTouchBrake(false);
      setTouchNitro(false);
      setAccelKeyDown(false);
      setBrakeKeyDown(false);
      setNitroKeyDown(false);
    }
  }, [isPaused, sessionState.isGameOver]);

  // DeviceOrientation tilt steering for TILT_STEER mode
  useEffect(() => {
    if (controlScheme !== ControlScheme.TILT_STEER || isPaused || sessionState.isGameOver) {
      setTiltSteer(SteerInput.NONE);
      return;
    }

    const deadzoneDeg = Math.max(
      4.5,
      Math.min(14, 8.5 / Math.max(0.6, Math.min(1.5, uiState.settings.steeringSensitivity)))
    );

    const handleOrientation = (event: DeviceOrientationEvent) => {
      const gamma = event.gamma;
      const beta = event.beta;
      if (gamma == null && beta == null) return;
      const isLandscape = window.innerWidth > window.innerHeight;
      const axis = isLandscape ? (beta ?? 0) : (gamma ?? 0);
      if (axis < -deadzoneDeg) {
        setTiltSteer(SteerInput.LEFT);
      } else if (axis > deadzoneDeg) {
        setTiltSteer(SteerInput.RIGHT);
      } else {
        setTiltSteer(SteerInput.NONE);
      }
    };

    window.addEventListener('deviceorientation', handleOrientation);
    return () => {
      window.removeEventListener('deviceorientation', handleOrientation);
      setTiltSteer(SteerInput.NONE);
    };
  }, [controlScheme, isPaused, sessionState.isGameOver, uiState.settings.steeringSensitivity]);

  // Keyboard controls (WASD / Arrow Keys / Space / Shift / C / Escape / P)
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (
        e.code === 'ArrowLeft' ||
        e.code === 'ArrowRight' ||
        e.code === 'ArrowUp' ||
        e.code === 'ArrowDown' ||
        e.code === 'Space'
      ) {
        e.preventDefault();
      }
      switch (e.code) {
        case 'ArrowLeft':
        case 'KeyA':
          setLeftKeyDown(true);
          break;
        case 'ArrowRight':
        case 'KeyD':
          setRightKeyDown(true);
          break;
        case 'ArrowUp':
        case 'KeyW':
          setAccelKeyDown(true);
          break;
        case 'ArrowDown':
        case 'KeyS':
          setBrakeKeyDown(true);
          break;
        case 'Space':
        case 'ShiftLeft':
          setNitroKeyDown(true);
          break;
        case 'KeyC':
          if (!e.repeat && !isPausedRef.current && !sessionStateRef.current.isGameOver) {
            onCycleCameraRef.current();
          }
          break;
        case 'Escape':
        case 'KeyP':
          if (!e.repeat && !sessionStateRef.current.isGameOver) {
            onSetPausedRef.current(!isPausedRef.current);
          }
          break;
      }
    };

    const handleKeyUp = (e: KeyboardEvent) => {
      switch (e.code) {
        case 'ArrowLeft':
        case 'KeyA':
          setLeftKeyDown(false);
          break;
        case 'ArrowRight':
        case 'KeyD':
          setRightKeyDown(false);
          break;
        case 'ArrowUp':
        case 'KeyW':
          setAccelKeyDown(false);
          break;
        case 'ArrowDown':
        case 'KeyS':
          setBrakeKeyDown(false);
          break;
        case 'Space':
        case 'ShiftLeft':
          setNitroKeyDown(false);
          break;
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    window.addEventListener('keyup', handleKeyUp);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
      window.removeEventListener('keyup', handleKeyUp);
    };
  }, []);

  // Main 60fps animation + physics loop
  useEffect(() => {
    let rafId = 0;
    let lastTimeMs = 0;

    const frame = (nowMs: number) => {
      const dt = lastTimeMs > 0 ? Math.min(0.05, Math.max(0, (nowMs - lastTimeMs) / 1000)) : 0.016;
      lastTimeMs = nowMs;

      if (!isPausedRef.current && !sessionStateRef.current.isGameOver && dt > 0) {
        onStepRaceRef.current(
          dt,
          activeSteerRef.current,
          isAccelerateHeldRef.current,
          isBrakeHeldRef.current,
          isNitroHeldRef.current
        );
      }

      // Smoothly interpolate camera parameters
      const camMode = uiStateRef.current.cameraMode;
      const targetHorizon =
        camMode === CameraMode.CHASE ? 0.33 : camMode === CameraMode.HOOD ? 0.35 : 0.34;
      const targetRoadScale =
        camMode === CameraMode.CHASE ? 1.0 : camMode === CameraMode.HOOD ? 1.18 : 1.24;
      const targetTrackMult =
        camMode === CameraMode.CHASE ? 0.11 : camMode === CameraMode.HOOD ? 0.22 : 0.26;
      const targetChase = camMode === CameraMode.CHASE ? 1 : 0;
      const targetHood = camMode === CameraMode.HOOD ? 1 : 0;
      const targetCockpit = camMode === CameraMode.COCKPIT ? 1 : 0;

      const lerpFactor = 1 - Math.exp(-dt * 10);
      const cam = camStateRef.current;
      cam.horizonRatio += (targetHorizon - cam.horizonRatio) * lerpFactor;
      cam.roadWidthScale += (targetRoadScale - cam.roadWidthScale) * lerpFactor;
      cam.camTrackMult += (targetTrackMult - cam.camTrackMult) * lerpFactor;
      cam.chaseAlpha += (targetChase - cam.chaseAlpha) * lerpFactor;
      cam.hoodAlpha += (targetHood - cam.hoodAlpha) * lerpFactor;
      cam.cockpitAlpha += (targetCockpit - cam.cockpitAlpha) * lerpFactor;

      const canvas = canvasRef.current;
      if (canvas) {
        const w = canvas.clientWidth;
        const h = canvas.clientHeight;
        if (w > 0 && h > 0) {
          const dpr = Math.min(window.devicePixelRatio || 1, 2);
          const targetW = Math.round(w * dpr);
          const targetH = Math.round(h * dpr);
          if (canvas.width !== targetW || canvas.height !== targetH) {
            canvas.width = targetW;
            canvas.height = targetH;
          }
          const ctx = canvas.getContext('2d');
          if (ctx) {
            ctx.save();
            ctx.scale(dpr, dpr);
            drawPseudo3DHighway({
              ctx,
              w,
              h,
              sessionState: sessionStateRef.current,
              map: selectedMapRef.current,
              car: selectedCarRef.current,
              graphicsQuality: uiStateRef.current.settings.graphicsQuality,
              horizonRatio: cam.horizonRatio,
              roadWidthScale: cam.roadWidthScale,
              camTrackMult: cam.camTrackMult,
              chaseAlpha: cam.chaseAlpha,
              hoodAlpha: cam.hoodAlpha,
              cockpitAlpha: cam.cockpitAlpha,
            });
            ctx.restore();
          }
        }
      }

      rafId = requestAnimationFrame(frame);
    };

    rafId = requestAnimationFrame(frame);
    return () => cancelAnimationFrame(rafId);
  }, []);

  // Game Over delay (340ms matching Android GameCanvasScreen)
  useEffect(() => {
    if (!sessionState.isGameOver) return;
    const timer = window.setTimeout(() => {
      onGameOver();
    }, 340);
    return () => window.clearTimeout(timer);
  }, [sessionState.isGameOver, onGameOver]);

  // Canvas pointer steering (Split Tap / Touch Drag / Touch Lanes)
  const pointerXRef = useRef<number | null>(null);
  const pointerIdRef = useRef<number | null>(null);

  const handleCanvasPointerDown = (e: React.PointerEvent<HTMLCanvasElement>) => {
    if (isPaused || sessionState.isGameOver) return;
    pointerIdRef.current = e.pointerId;
    pointerXRef.current = e.clientX;
    if (controlScheme === ControlScheme.SPLIT_TAP || controlScheme === ControlScheme.TOUCH_LANES) {
      const rect = e.currentTarget.getBoundingClientRect();
      setTouchSteer(e.clientX - rect.left < rect.width / 2 ? SteerInput.LEFT : SteerInput.RIGHT);
    }
  };

  const handleCanvasPointerMove = (e: React.PointerEvent<HTMLCanvasElement>) => {
    if (isPaused || sessionState.isGameOver) return;
    if (pointerIdRef.current !== e.pointerId || pointerXRef.current == null) return;
    const deltaX = e.clientX - pointerXRef.current;
    pointerXRef.current = e.clientX;

    if (controlScheme === ControlScheme.SPLIT_TAP) {
      const rect = e.currentTarget.getBoundingClientRect();
      setTouchSteer(e.clientX - rect.left < rect.width / 2 ? SteerInput.LEFT : SteerInput.RIGHT);
    } else if (controlScheme === ControlScheme.TILT_STEER) {
      if (Math.abs(deltaX) > 2.5) {
        setTouchSteer(deltaX < 0 ? SteerInput.LEFT : SteerInput.RIGHT);
      }
    } else {
      if (Math.abs(deltaX) > 2.5) {
        setTouchSteer(deltaX < 0 ? SteerInput.LEFT : SteerInput.RIGHT);
      } else {
        const rect = e.currentTarget.getBoundingClientRect();
        setTouchSteer(e.clientX - rect.left < rect.width / 2 ? SteerInput.LEFT : SteerInput.RIGHT);
      }
    }
  };

  const clearCanvasPointer = () => {
    pointerIdRef.current = null;
    pointerXRef.current = null;
    setTouchSteer(SteerInput.NONE);
  };

  const steeringCluster = (
    <div className="pointer-events-auto">
      {controlScheme === ControlScheme.TOUCH_LANES ? (
        <div className="flex items-end gap-3">
          <SteerTouchPad
            icon={ChevronLeft}
            ariaLabel="Steer Left"
            isActive={activeSteer === SteerInput.LEFT}
            testId="steer_left_button"
            onPressChange={(pressed) =>
              setTouchSteer(pressed ? SteerInput.LEFT : SteerInput.NONE)
            }
          />
          <SteerTouchPad
            icon={ChevronRight}
            ariaLabel="Steer Right"
            isActive={activeSteer === SteerInput.RIGHT}
            testId="steer_right_button"
            onPressChange={(pressed) =>
              setTouchSteer(pressed ? SteerInput.RIGHT : SteerInput.NONE)
            }
          />
        </div>
      ) : controlScheme === ControlScheme.SPLIT_TAP ? (
        <ControlHintPill
          text="HOLD LEFT / RIGHT TO STEER"
          isActive={activeSteer !== SteerInput.NONE}
        />
      ) : (
        <ControlHintPill
          text="TILT DEVICE OR DRAG TO STEER"
          isActive={activeSteer !== SteerInput.NONE}
        />
      )}
    </div>
  );

  const pedalsCluster = (
    <div
      className={`pointer-events-auto flex flex-col gap-2 ${
        controlLayout === ControlLayout.SWAPPED ? 'items-start' : 'items-end'
      }`}
    >
      <NitroTouchButton
        nitroEnergy={sessionState.nitroEnergy}
        isActive={sessionState.isNitroActive}
        isHeld={isNitroHeld}
        onPressChange={setTouchNitro}
      />

      <div className="flex items-end gap-2.5">
        <PedalTouchButton
          label="BRAKE"
          icon={ChevronDown}
          ariaLabel="Brake"
          isActive={isBrakeHeld}
          activeColor={Colors.RacingRed}
          activeBorder={Colors.RacingRedBright}
          width={64}
          height={62}
          testId="brake_button"
          onPressChange={setTouchBrake}
        />
        <PedalTouchButton
          label="GAS"
          icon={ChevronUp}
          ariaLabel="Accelerate"
          isActive={isAccelerateHeld && !isBrakeHeld}
          activeColor={Colors.EmeraldCheck}
          activeBorder="#34D399"
          width={72}
          height={76}
          testId="accelerate_button"
          onPressChange={setTouchAccelerate}
        />
      </div>
    </div>
  );

  const modeMeta = GAME_MODE_META[sessionState.gameMode];
  const weatherMeta = WEATHER_META[sessionState.weather];

  return (
    <div
      className="relative w-screen h-screen overflow-hidden select-none"
      style={{ backgroundColor: Colors.CarbonVoid }}
    >
      <canvas
        ref={canvasRef}
        data-testid="game_canvas_surface"
        onPointerDown={handleCanvasPointerDown}
        onPointerMove={handleCanvasPointerMove}
        onPointerUp={clearCanvasPointer}
        onPointerCancel={clearCanvasPointer}
        onPointerLeave={clearCanvasPointer}
        className="w-full h-full block touch-none"
      />

      {/* Top HUD Overlay */}
      <GameHudOverlay
        mapName={selectedMap.name}
        sessionState={sessionState}
        cameraMode={uiState.cameraMode}
        isPaused={isPaused}
        onBackClick={onBackClick}
        onCycleCamera={onCycleCamera}
        onTogglePause={() => {
          if (!sessionState.isGameOver) {
            onSetPaused(!isPaused);
          }
        }}
        className="absolute top-0 inset-x-0 z-10"
      />

      {/* Bottom Control Deck & Speedometer */}
      {!isPaused && !sessionState.isGameOver && (
        <div className="pointer-events-none absolute bottom-0 inset-x-0 z-10 px-4 sm:px-5 pb-3 flex items-end justify-between gap-2">
          {controlLayout === ControlLayout.SWAPPED ? pedalsCluster : steeringCluster}

          <RacingSpeedometerHud
            speedKmh={sessionState.speedKmh}
            maxSpeedKmh={sessionState.maxSpeedKmh}
            rpmNorm={sessionState.rpmNorm}
            nitroEnergy={sessionState.nitroEnergy}
            isNitroActive={sessionState.isNitroActive}
            className="hidden sm:block"
          />

          {controlLayout === ControlLayout.SWAPPED ? steeringCluster : pedalsCluster}
        </div>
      )}

      {/* Mobile compact speedometer placement */}
      {!isPaused && !sessionState.isGameOver && (
        <div className="pointer-events-none sm:hidden absolute top-[84px] right-3 z-10">
          <RacingSpeedometerHud
            speedKmh={sessionState.speedKmh}
            maxSpeedKmh={sessionState.maxSpeedKmh}
            rpmNorm={sessionState.rpmNorm}
            nitroEnergy={sessionState.nitroEnergy}
            isNitroActive={sessionState.isNitroActive}
            className="scale-90 origin-top-right"
          />
        </div>
      )}

      {/* Pause Overlay Modal */}
      {isPaused && !sessionState.isGameOver && (
        <div
          className="absolute inset-0 z-30 flex items-center justify-center p-4"
          style={{ backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.72) }}
        >
          <div
            data-testid="pause_overlay_card"
            className="w-full max-w-[520px] max-h-[90vh] overflow-y-auto rounded-[24px] border-[1.5px] p-5 shadow-2xl flex flex-col items-center"
            style={{
              background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonPanel})`,
              borderColor: hexWithAlpha(Colors.RacingRedBright, 0.85),
              boxShadow: `0 18px 40px ${hexWithAlpha(Colors.RacingRed, 0.35)}`,
            }}
          >
            <h2 className="font-orbitron font-extrabold text-2xl text-white text-center">
              RACE PAUSED
            </h2>
            <p
              className="mt-1 font-rajdhani font-semibold uppercase text-xs text-center"
              style={{ color: Colors.SteelMist }}
            >
              {`${modeMeta.title.toUpperCase()} • ${selectedMap.name.toUpperCase()} • ${weatherMeta.label.toUpperCase()}`}
            </p>

            <div className="w-full mt-4 space-y-2.5">
              <TajuPrimaryButton
                text="RESUME RACE"
                icon={Play}
                onClick={() => onSetPaused(false)}
                testId="resume_race_button"
                height={60}
              />

              {sessionState.gameMode === GameMode.FREE_DRIVE && (
                <TajuSecondaryButton
                  text="FINISH CRUISE"
                  icon={Flag}
                  onClick={onEndFreeDrive}
                  testId="pause_finish_cruise_button"
                  accentColor={Colors.EmeraldCheck}
                />
              )}

              {onOpenMusicPlayer && (
                <TajuSecondaryButton
                  text="MUSIC PLAYER"
                  icon={ListMusic}
                  onClick={onOpenMusicPlayer}
                  testId="pause_music_player_button"
                  accentColor={Colors.TelemetryCyan}
                />
              )}

              <div className="grid grid-cols-2 gap-2.5">
                <TajuSecondaryButton
                  text="RESTART"
                  icon={RotateCcw}
                  onClick={onRestartRace}
                  testId="pause_restart_button"
                  accentColor={Colors.RacingRedBright}
                />
                <TajuSecondaryButton
                  text="MAIN MENU"
                  icon={Home}
                  onClick={onBackClick}
                  testId="pause_menu_button"
                />
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

const ControlHintPill: React.FC<{ text: string; isActive: boolean }> = ({ text, isActive }) => (
  <div
    className="rounded-[14px] border px-3 py-2.5 font-orbitron font-bold text-[10px]"
    style={{
      backgroundColor: isActive
        ? hexWithAlpha(Colors.RacingRed, 0.85)
        : hexWithAlpha(Colors.CarbonPanel, 0.78),
      borderColor: isActive ? Colors.RacingRedBright : Colors.CarbonStroke,
      color: isActive ? Colors.PureWhite : Colors.SteelMist,
    }}
  >
    {text}
  </div>
);

const SteerTouchPad: React.FC<{
  icon: React.FC<{ size?: number; className?: string }>;
  ariaLabel: string;
  isActive: boolean;
  testId: string;
  onPressChange: (pressed: boolean) => void;
}> = ({ icon: Icon, ariaLabel, isActive, testId, onPressChange }) => (
  <button
    type="button"
    data-testid={testId}
    aria-label={ariaLabel}
    onPointerDown={(e) => {
      e.preventDefault();
      try {
        e.currentTarget.setPointerCapture(e.pointerId);
      } catch {
        // ignore
      }
      onPressChange(true);
    }}
    onPointerUp={() => onPressChange(false)}
    onPointerCancel={() => onPressChange(false)}
    onLostPointerCapture={() => onPressChange(false)}
    className="h-[70px] w-[70px] rounded-2xl border-[1.5px] flex items-center justify-center touch-none select-none cursor-pointer transition-colors"
    style={{
      backgroundColor: isActive
        ? hexWithAlpha(Colors.RacingRed, 0.88)
        : hexWithAlpha(Colors.CarbonElevated, 0.72),
      borderColor: isActive ? Colors.RacingRedBright : hexWithAlpha(Colors.CarbonStroke, 0.9),
    }}
  >
    <Icon size={36} className="text-white" />
  </button>
);

const PedalTouchButton: React.FC<{
  label: string;
  icon: React.FC<{ size?: number; className?: string }>;
  ariaLabel: string;
  isActive: boolean;
  activeColor: string;
  activeBorder: string;
  width: number;
  height: number;
  testId: string;
  onPressChange: (pressed: boolean) => void;
}> = ({
  label,
  icon: Icon,
  ariaLabel,
  isActive,
  activeColor,
  activeBorder,
  width,
  height,
  testId,
  onPressChange,
}) => (
  <button
    type="button"
    data-testid={testId}
    aria-label={ariaLabel}
    onPointerDown={(e) => {
      e.preventDefault();
      try {
        e.currentTarget.setPointerCapture(e.pointerId);
      } catch {
        // ignore
      }
      onPressChange(true);
    }}
    onPointerUp={() => onPressChange(false)}
    onPointerCancel={() => onPressChange(false)}
    onLostPointerCapture={() => onPressChange(false)}
    className="rounded-2xl border-[1.5px] flex flex-col items-center justify-center touch-none select-none cursor-pointer transition-colors"
    style={{
      width: `${width}px`,
      height: `${height}px`,
      backgroundColor: isActive
        ? hexWithAlpha(activeColor, 0.88)
        : hexWithAlpha(Colors.CarbonElevated, 0.74),
      borderColor: isActive ? activeBorder : hexWithAlpha(Colors.CarbonStroke, 0.95),
    }}
  >
    <Icon size={22} className="text-white" />
    <span className="font-orbitron font-bold text-[10px] text-white">{label}</span>
  </button>
);

const NitroTouchButton: React.FC<{
  nitroEnergy: number;
  isActive: boolean;
  isHeld: boolean;
  onPressChange: (pressed: boolean) => void;
}> = ({ nitroEnergy, isActive, isHeld, onPressChange }) => {
  const hasCharge = nitroEnergy > 0.05;
  return (
    <button
      type="button"
      data-testid="nitro_button"
      onPointerDown={(e) => {
        e.preventDefault();
        try {
          e.currentTarget.setPointerCapture(e.pointerId);
        } catch {
          // ignore
        }
        onPressChange(true);
      }}
      onPointerUp={() => onPressChange(false)}
      onPointerCancel={() => onPressChange(false)}
      onLostPointerCapture={() => onPressChange(false)}
      className="w-[146px] h-12 rounded-[14px] border-[1.5px] flex items-center justify-center gap-1 touch-none select-none cursor-pointer transition-colors"
      style={{
        backgroundColor: isActive
          ? hexWithAlpha(Colors.TelemetryCyan, 0.88)
          : isHeld && hasCharge
            ? hexWithAlpha(Colors.TelemetryCyan, 0.6)
            : hasCharge
              ? hexWithAlpha(Colors.CarbonPanel, 0.85)
              : hexWithAlpha(Colors.CarbonVoid, 0.72),
        borderColor: hasCharge
          ? hexWithAlpha(Colors.TelemetryCyan, isActive ? 1 : 0.65)
          : Colors.CarbonStroke,
      }}
    >
      <Zap
        size={18}
        style={{
          color: isActive
            ? Colors.CarbonVoid
            : hasCharge
              ? Colors.TelemetryCyan
              : Colors.SteelMist,
        }}
      />
      <span
        className="font-orbitron font-extrabold text-[11px]"
        style={{
          color: isActive
            ? Colors.CarbonVoid
            : hasCharge
              ? Colors.PureWhite
              : Colors.SteelMist,
        }}
      >
        NITRO
      </span>
    </button>
  );
};

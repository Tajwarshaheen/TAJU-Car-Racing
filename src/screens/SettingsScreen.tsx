import React, { useState } from 'react';
import { Trash2 } from 'lucide-react';
import { AudioMixerCard } from '../components/AudioMixerCard';
import { MusicPlayerDialog } from '../components/MusicPlayerDialog';
import {
  RacingGridBackground,
  ScreenTopBar,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  AudioMixPreset,
  CONTROL_LAYOUT_META,
  CONTROL_SCHEME_META,
  ControlLayout,
  ControlScheme,
  GRAPHICS_QUALITY_META,
  GameUiState,
  GraphicsQuality,
} from '../types/racing';

interface SettingsScreenProps {
  uiState: GameUiState;
  isMusicPreviewPlaying: boolean;
  onToggleMusicEngineMix: (enabled: boolean) => void;
  onSelectAudioMixPreset: (preset: AudioMixPreset) => void;
  onMasterVolumeChange: (volume: number) => void;
  onToggleSound: (enabled: boolean) => void;
  onToggleMusic: (enabled: boolean) => void;
  onToggleEngineSound: (enabled: boolean) => void;
  onToggleVibration: (enabled: boolean) => void;
  onSoundVolumeChange: (volume: number) => void;
  onMusicVolumeChange: (volume: number) => void;
  onEngineVolumeChange: (volume: number) => void;
  onToggleMusicPreview: () => void;
  onSelectBundledMusicTrack: (trackId: string) => void;
  onSelectCustomMusicFile: (uriString: string, displayName?: string | null) => void;
  onClearCustomMusicFile: () => void;
  onSteeringSensitivityChange: (sensitivity: number) => void;
  onSelectControlScheme: (scheme: ControlScheme) => void;
  onSelectControlLayout: (layout: ControlLayout) => void;
  onSelectGraphicsQuality: (quality: GraphicsQuality) => void;
  onResetProgress: () => void;
  onBackClick: () => void;
}

export const SettingsScreen: React.FC<SettingsScreenProps> = ({
  uiState,
  isMusicPreviewPlaying,
  onToggleMusicEngineMix,
  onSelectAudioMixPreset,
  onMasterVolumeChange,
  onToggleSound,
  onToggleMusic,
  onToggleEngineSound,
  onToggleVibration,
  onSoundVolumeChange,
  onMusicVolumeChange,
  onEngineVolumeChange,
  onToggleMusicPreview,
  onSelectBundledMusicTrack,
  onSelectCustomMusicFile,
  onClearCustomMusicFile,
  onSteeringSensitivityChange,
  onSelectControlScheme,
  onSelectControlLayout,
  onSelectGraphicsQuality,
  onResetProgress,
  onBackClick,
}) => {
  const [showResetDialog, setShowResetDialog] = useState(false);
  const [showMusicPlayerDialog, setShowMusicPlayerDialog] = useState(false);
  const ambientPhase = useAmbientMenuPhase(true);

  const schemes = Object.values(ControlScheme);
  const layouts = Object.values(ControlLayout);
  const qualities = Object.values(GraphicsQuality);

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1080px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        <ScreenTopBar
          title="RACE SETTINGS"
          subtitle="AUDIO MIXER • STEERING • GRAPHICS"
          onBackClick={onBackClick}
          backTestId="settings_back_button"
        />

        <div className="mt-2.5 flex-1 min-h-0 grid grid-cols-1 md:grid-cols-2 gap-4 overflow-y-auto pr-0.5 pb-2">
          <div>
            <AudioMixerCard
              uiState={uiState}
              isMusicPreviewPlaying={isMusicPreviewPlaying}
              onToggleMusicEngineMix={onToggleMusicEngineMix}
              onSelectPreset={onSelectAudioMixPreset}
              onMasterVolumeChange={onMasterVolumeChange}
              onToggleMusic={onToggleMusic}
              onMusicVolumeChange={onMusicVolumeChange}
              onToggleEngineSound={onToggleEngineSound}
              onEngineVolumeChange={onEngineVolumeChange}
              onToggleSound={onToggleSound}
              onSoundVolumeChange={onSoundVolumeChange}
              onToggleVibration={onToggleVibration}
              onToggleMusicPreview={onToggleMusicPreview}
              onOpenMusicPlayer={() => setShowMusicPlayerDialog(true)}
            />
          </div>

          <div className="space-y-3">
            {/* Controls & Graphics */}
            <div>
              <SectionHeader title="CONTROLS & GRAPHICS" />
              <div
                className="mt-1.5 rounded-[18px] border p-3.5 space-y-3 shadow-lg"
                style={{ backgroundColor: Colors.CarbonPanel, borderColor: Colors.MetallicRim }}
              >
                <div>
                  <div className="font-orbitron font-bold text-sm text-white mb-1.5">
                    Steering Controls
                  </div>
                  <div className="grid grid-cols-3 gap-2">
                    {schemes.map((scheme) => {
                      const selected = uiState.settings.controlScheme === scheme;
                      return (
                        <button
                          key={scheme}
                          type="button"
                          data-testid={`control_${scheme.toLowerCase()}`}
                          onClick={() => onSelectControlScheme(scheme)}
                          className="h-11 px-2 rounded-xl border font-orbitron font-semibold text-[11px] truncate cursor-pointer"
                          style={{
                            backgroundColor: selected ? Colors.RacingRed : Colors.CarbonElevated,
                            borderColor: selected ? Colors.RacingRedBright : Colors.CarbonStroke,
                            color: selected ? Colors.PureWhite : Colors.SteelMist,
                          }}
                        >
                          {CONTROL_SCHEME_META[scheme].label}
                        </button>
                      );
                    })}
                  </div>
                </div>

                <div>
                  <div className="font-orbitron font-bold text-sm text-white mb-1.5">
                    Control Layout
                  </div>
                  <div className="grid grid-cols-2 gap-2">
                    {layouts.map((layout) => {
                      const selected = uiState.settings.controlLayout === layout;
                      const meta = CONTROL_LAYOUT_META[layout];
                      return (
                        <button
                          key={layout}
                          type="button"
                          data-testid={`layout_${layout.toLowerCase()}`}
                          onClick={() => onSelectControlLayout(layout)}
                          className="h-11 px-2.5 rounded-xl border font-orbitron font-semibold text-[10px] truncate cursor-pointer"
                          style={{
                            backgroundColor: selected ? Colors.TelemetryCyan : Colors.CarbonElevated,
                            borderColor: selected ? Colors.TelemetryCyan : Colors.CarbonStroke,
                            color: selected ? Colors.CarbonPanel : Colors.SteelMist,
                          }}
                        >
                          {meta.label} ({meta.description})
                        </button>
                      );
                    })}
                  </div>
                </div>

                <div>
                  <div className="flex items-center justify-between text-xs mb-1">
                    <span className="font-rajdhani font-semibold" style={{ color: Colors.SteelMist }}>
                      Steering Sensitivity
                    </span>
                    <span className="font-orbitron font-bold" style={{ color: Colors.TelemetryCyan }}>
                      {uiState.settings.steeringSensitivity.toFixed(2)}x
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0.6}
                    max={1.5}
                    step={0.05}
                    value={uiState.settings.steeringSensitivity}
                    data-testid="setting_sensitivity_slider"
                    onChange={(e) => onSteeringSensitivityChange(Number.parseFloat(e.target.value))}
                    className="taju-slider w-full"
                    style={{ accentColor: Colors.RacingRedBright }}
                  />
                </div>

                <div>
                  <div className="font-orbitron font-bold text-sm text-white mb-1.5">
                    Graphics Quality
                  </div>
                  <div className="grid grid-cols-3 gap-2">
                    {qualities.map((quality) => {
                      const selected = uiState.settings.graphicsQuality === quality;
                      return (
                        <button
                          key={quality}
                          type="button"
                          data-testid={`quality_${quality.toLowerCase()}`}
                          onClick={() => onSelectGraphicsQuality(quality)}
                          className="h-11 px-2 rounded-xl border font-orbitron font-semibold text-[10px] truncate cursor-pointer"
                          style={{
                            backgroundColor: selected ? Colors.RacingRed : Colors.CarbonElevated,
                            borderColor: selected ? Colors.RacingRedBright : Colors.CarbonStroke,
                            color: selected ? Colors.PureWhite : Colors.SteelMist,
                          }}
                        >
                          {GRAPHICS_QUALITY_META[quality].label}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </div>
            </div>

            {/* Local Storage / Reset */}
            <div>
              <SectionHeader title="LOCAL STORAGE" />
              <button
                type="button"
                data-testid="reset_progress_button"
                onClick={() => setShowResetDialog(true)}
                className="mt-1.5 w-full h-[50px] rounded-[14px] border flex items-center justify-center gap-2 font-orbitron font-bold text-xs cursor-pointer hover:bg-red-500/10"
                style={{
                  borderColor: hexWithAlpha(Colors.RacingRed, 0.7),
                  color: Colors.RacingRedBright,
                }}
              >
                <Trash2 size={18} />
                <span>RESET LOCAL PROGRESS</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      {showMusicPlayerDialog && (
        <MusicPlayerDialog
          settings={uiState.settings}
          isMusicPreviewPlaying={isMusicPreviewPlaying}
          onToggleMusicPreview={onToggleMusicPreview}
          onSelectBundledTrack={onSelectBundledMusicTrack}
          onSelectCustomMusicFile={onSelectCustomMusicFile}
          onClearCustomMusicFile={onClearCustomMusicFile}
          onMusicVolumeChange={onMusicVolumeChange}
          onDismiss={() => setShowMusicPlayerDialog(false)}
        />
      )}

      {showResetDialog && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm"
          onClick={() => setShowResetDialog(false)}
        >
          <div
            data-testid="reset_confirm_dialog"
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-[420px] rounded-[20px] border p-5 space-y-4 shadow-2xl"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: Colors.MetallicRim,
            }}
          >
            <h2 className="font-orbitron font-bold text-lg text-white">Reset Local Data?</h2>
            <p className="font-inter text-sm leading-relaxed" style={{ color: Colors.SteelMist }}>
              This clears your stored best score, coin balance, unlocked tracks/cars,
              customizations, missions, and career progress back to defaults.
            </p>
            <div className="flex items-center justify-end gap-3 pt-1">
              <button
                type="button"
                onClick={() => setShowResetDialog(false)}
                className="px-4 py-2 rounded-xl font-orbitron font-bold text-xs cursor-pointer hover:bg-white/5"
                style={{ color: Colors.SteelMist }}
              >
                CANCEL
              </button>
              <button
                type="button"
                data-testid="confirm_reset_button"
                onClick={() => {
                  onResetProgress();
                  setShowResetDialog(false);
                }}
                className="px-4 py-2 rounded-xl font-orbitron font-bold text-xs cursor-pointer"
                style={{
                  backgroundColor: hexWithAlpha(Colors.RacingRed, 0.2),
                  color: Colors.RacingRedBright,
                }}
              >
                RESET
              </button>
            </div>
          </div>
        </div>
      )}
    </RacingGridBackground>
  );
};

const SectionHeader: React.FC<{ title: string }> = ({ title }) => (
  <div className="flex items-center gap-1.5">
    <span
      className="h-[2.5px] w-3 rounded-full"
      style={{ backgroundColor: Colors.RacingRedBright }}
    />
    <span
      className="font-rajdhani font-bold uppercase"
      style={{ fontSize: '11px', letterSpacing: '1.4px', color: Colors.RacingRedBright }}
    >
      {title}
    </span>
  </div>
);

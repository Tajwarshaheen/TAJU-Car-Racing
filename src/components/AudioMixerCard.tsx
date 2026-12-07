import React from 'react';
import {
  Car,
  ListMusic,
  Music,
  Pause,
  Play,
  Sliders,
  Vibrate,
  Volume2,
  AudioWaveform,
  LucideIcon,
} from 'lucide-react';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  AUDIO_MIX_PRESET_META,
  AudioMixPreset,
  GameUiState,
  getBundledMusicTrackById,
} from '../types/racing';

interface AudioMixerCardProps {
  uiState: GameUiState;
  isMusicPreviewPlaying: boolean;
  onToggleMusicEngineMix: (enabled: boolean) => void;
  onSelectPreset: (preset: AudioMixPreset) => void;
  onMasterVolumeChange: (val: number) => void;
  onToggleMusic: (enabled: boolean) => void;
  onMusicVolumeChange: (val: number) => void;
  onToggleEngineSound: (enabled: boolean) => void;
  onEngineVolumeChange: (val: number) => void;
  onToggleSound: (enabled: boolean) => void;
  onSoundVolumeChange: (val: number) => void;
  onToggleVibration: (enabled: boolean) => void;
  onToggleMusicPreview: () => void;
  onOpenMusicPlayer: () => void;
}

export const AudioMixerCard: React.FC<AudioMixerCardProps> = ({
  uiState,
  isMusicPreviewPlaying,
  onToggleMusicEngineMix,
  onSelectPreset,
  onMasterVolumeChange,
  onToggleMusic,
  onMusicVolumeChange,
  onToggleEngineSound,
  onEngineVolumeChange,
  onToggleSound,
  onSoundVolumeChange,
  onToggleVibration,
  onToggleMusicPreview,
  onOpenMusicPlayer,
}) => {
  const settings = uiState.settings;
  const activeTrack = getBundledMusicTrackById(settings.selectedMusicTrackId);
  const trackTitle =
    settings.customMusicUri && settings.customMusicUri.trim().length > 0
      ? settings.customMusicTitle || 'Local Audio Track'
      : activeTrack.title;

  const presets = Object.values(AudioMixPreset);

  return (
    <div>
      <div className="flex items-center gap-1.5 mb-1.5">
        <span
          className="h-[2.5px] w-3 rounded-full"
          style={{ backgroundColor: Colors.RacingRedBright }}
        />
        <span
          className="font-rajdhani font-bold uppercase"
          style={{ fontSize: '11px', letterSpacing: '1.4px', color: Colors.RacingRedBright }}
        >
          AUDIO MIXER & HAPTICS
        </span>
      </div>

      <div
        className="rounded-[18px] border p-3.5 space-y-2.5 shadow-lg"
        style={{ backgroundColor: Colors.CarbonPanel, borderColor: Colors.MetallicRim }}
      >
        {/* Dedicated Music + Engine Mix Highlight Card */}
        <div
          className="rounded-[14px] border px-3 py-2.5 flex items-center justify-between gap-2"
          style={{
            backgroundColor: settings.musicEngineMixEnabled
              ? hexWithAlpha(Colors.TelemetryCyan, 0.12)
              : Colors.CarbonElevated,
            borderColor: settings.musicEngineMixEnabled
              ? hexWithAlpha(Colors.TelemetryCyan, 0.65)
              : Colors.CarbonStroke,
          }}
        >
          <div className="flex items-center min-w-0 flex-1">
            <AudioWaveform
              size={22}
              style={{
                color: settings.musicEngineMixEnabled ? Colors.TelemetryCyan : Colors.SteelMist,
              }}
              className="shrink-0"
            />
            <div className="ml-2.5 min-w-0">
              <div className="font-orbitron font-bold text-sm text-white truncate">
                Music + Engine Simultaneous Mix
              </div>
              <div
                className="font-rajdhani text-xs"
                style={{
                  color: settings.musicEngineMixEnabled ? Colors.TelemetryCyan : Colors.SteelMist,
                }}
              >
                {settings.musicEngineMixEnabled
                  ? 'Music & Engine play together while racing'
                  : 'Music mutes engine sound automatically'}
              </div>
            </div>
          </div>

          <TogglePill
            checked={settings.musicEngineMixEnabled}
            onChange={onToggleMusicEngineMix}
            activeColor={Colors.TelemetryCyan}
            thumbWhenActive={Colors.CarbonPanel}
            testId="setting_music_engine_mix_switch"
          />
        </div>

        {/* Audio Mixing Presets */}
        <div>
          <div className="font-orbitron font-bold text-sm text-white mb-2">
            Audio Mixing Presets
          </div>
          <div className="grid grid-cols-2 gap-2">
            {presets.map((preset) => {
              const meta = AUDIO_MIX_PRESET_META[preset];
              const selected = settings.audioMixPreset === preset;
              const isCustom = preset === AudioMixPreset.CUSTOM;
              const chipAccent = isCustom ? Colors.TelemetryCyan : Colors.RacingRed;
              return (
                <button
                  key={preset}
                  type="button"
                  data-testid={`preset_${preset.toLowerCase()}`}
                  onClick={() => onSelectPreset(preset)}
                  className="h-11 rounded-xl border px-3 font-orbitron font-semibold text-[11px] truncate transition-colors cursor-pointer"
                  style={{
                    backgroundColor: selected ? chipAccent : Colors.CarbonElevated,
                    borderColor: selected ? chipAccent : Colors.CarbonStroke,
                    color: selected
                      ? isCustom
                        ? Colors.CarbonPanel
                        : Colors.PureWhite
                      : Colors.SteelMist,
                  }}
                >
                  {meta.label}
                </button>
              );
            })}
          </div>
        </div>

        <hr className="border-white/10" />

        {/* 1. Master Volume */}
        <AudioSliderRow
          label="Master Volume"
          icon={Sliders}
          value={settings.masterVolume}
          enabled
          accentColor={Colors.TelemetryCyan}
          onChange={onMasterVolumeChange}
          testId="setting_master_volume_slider"
        />

        {/* 2. Background Music */}
        <AudioSwitchRow
          title="Background Music"
          icon={Music}
          checked={settings.musicEnabled}
          onChange={onToggleMusic}
          testId="setting_music_switch"
        />
        <AudioSliderRow
          label="Music Volume"
          value={settings.musicVolume}
          enabled={settings.musicEnabled}
          accentColor={Colors.RacingRed}
          onChange={onMusicVolumeChange}
          testId="setting_music_volume_slider"
        />

        {/* 3. Engine Sound */}
        <AudioSwitchRow
          title="Engine Sound"
          icon={Car}
          checked={settings.engineEnabled}
          onChange={onToggleEngineSound}
          testId="setting_engine_switch"
        />
        <AudioSliderRow
          label="Engine Volume"
          value={settings.engineVolume}
          enabled={settings.engineEnabled}
          accentColor={Colors.RacingRed}
          onChange={onEngineVolumeChange}
          testId="setting_engine_volume_slider"
        />

        {/* 4. Sound Effects */}
        <AudioSwitchRow
          title="Sound Effects"
          icon={Volume2}
          checked={settings.soundEnabled}
          onChange={onToggleSound}
          testId="setting_sound_switch"
        />
        <AudioSliderRow
          label="SFX Volume"
          value={settings.soundVolume}
          enabled={settings.soundEnabled}
          accentColor={Colors.RacingRed}
          onChange={onSoundVolumeChange}
          testId="setting_sound_volume_slider"
        />

        <hr className="border-white/10" />

        {/* Music Player Card */}
        <div
          className="rounded-[14px] border p-2.5 space-y-2"
          style={{
            backgroundColor: Colors.CarbonElevated,
            borderColor: Colors.MetallicRim,
          }}
        >
          <div className="flex items-center gap-2">
            <button
              type="button"
              data-testid="settings_music_preview_toggle"
              onClick={onToggleMusicPreview}
              aria-label={isMusicPreviewPlaying ? 'Pause Music Preview' : 'Play Music Preview'}
              className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-black/25 hover:bg-black/40 cursor-pointer"
            >
              {isMusicPreviewPlaying ? (
                <Pause size={20} style={{ color: Colors.EmeraldCheck }} />
              ) : (
                <Play size={20} style={{ color: Colors.TelemetryCyan }} />
              )}
            </button>
            <div className="min-w-0 flex-1">
              <div
                data-testid="settings_active_music_track"
                className="font-inter font-semibold text-sm text-white truncate"
              >
                {trackTitle}
              </div>
              <div
                className="font-rajdhani text-xs"
                style={{
                  color: isMusicPreviewPlaying ? Colors.EmeraldCheck : Colors.SteelMist,
                }}
              >
                {isMusicPreviewPlaying ? 'Preview playing' : 'Select synth or local audio'}
              </div>
            </div>
          </div>

          <button
            type="button"
            data-testid="open_music_player_button"
            onClick={onOpenMusicPlayer}
            className="w-full h-11 rounded-xl border flex items-center justify-center gap-1.5 font-orbitron font-semibold text-xs transition-colors hover:bg-cyan-400/10 cursor-pointer"
            style={{
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.65),
              color: Colors.TelemetryCyan,
            }}
          >
            <ListMusic size={16} />
            <span>OPEN MUSIC PLAYER</span>
          </button>
        </div>

        {/* Haptic Kerb Feedback */}
        <AudioSwitchRow
          title="Haptic Kerb Feedback"
          icon={Vibrate}
          checked={settings.vibrationEnabled}
          onChange={onToggleVibration}
          testId="setting_vibration_switch"
        />
      </div>
    </div>
  );
};

export const TogglePill: React.FC<{
  checked: boolean;
  onChange: (next: boolean) => void;
  activeColor?: string;
  thumbWhenActive?: string;
  testId?: string;
}> = ({
  checked,
  onChange,
  activeColor = Colors.RacingRed,
  thumbWhenActive = Colors.PureWhite,
  testId,
}) => {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      data-testid={testId}
      onClick={() => onChange(!checked)}
      className="relative inline-flex h-7 w-12 shrink-0 items-center rounded-full border transition-colors cursor-pointer"
      style={{
        backgroundColor: checked ? activeColor : Colors.CarbonElevated,
        borderColor: checked ? activeColor : Colors.CarbonStroke,
      }}
    >
      <span
        className="inline-block h-5 w-5 rounded-full transition-transform"
        style={{
          transform: checked ? 'translateX(24px)' : 'translateX(3px)',
          backgroundColor: checked ? thumbWhenActive : Colors.SteelMist,
        }}
      />
    </button>
  );
};

const AudioSwitchRow: React.FC<{
  title: string;
  icon: LucideIcon;
  checked: boolean;
  onChange: (val: boolean) => void;
  testId?: string;
}> = ({ title, icon: Icon, checked, onChange, testId }) => (
  <div className="flex items-center justify-between gap-2">
    <div className="flex items-center gap-2.5 min-w-0">
      <Icon size={18} style={{ color: Colors.SteelMist }} className="shrink-0" />
      <span className="font-inter text-sm text-white truncate">{title}</span>
    </div>
    <TogglePill checked={checked} onChange={onChange} testId={testId} />
  </div>
);

const AudioSliderRow: React.FC<{
  label: string;
  icon?: LucideIcon;
  value: number;
  enabled: boolean;
  accentColor: string;
  onChange: (val: number) => void;
  testId?: string;
}> = ({ label, icon: Icon, value, enabled, accentColor, onChange, testId }) => {
  return (
    <div className="w-full space-y-1">
      <div className="flex items-center justify-between text-xs">
        <div className="flex items-center gap-1.5">
          {Icon && (
            <Icon
              size={15}
              style={{
                color: enabled ? accentColor : hexWithAlpha(Colors.SteelMist, 0.45),
              }}
            />
          )}
          <span
            className="font-rajdhani font-semibold"
            style={{
              color: enabled ? Colors.SteelMist : hexWithAlpha(Colors.SteelMist, 0.45),
            }}
          >
            {label}
          </span>
        </div>
        <span
          data-testid={testId ? `${testId}_value` : undefined}
          className="font-orbitron font-bold"
          style={{
            color: enabled ? Colors.TelemetryCyan : hexWithAlpha(Colors.SteelMist, 0.45),
          }}
        >
          {Math.round(value * 100)}%
        </span>
      </div>
      <input
        type="range"
        min={0}
        max={1}
        step={0.01}
        disabled={!enabled}
        value={value}
        data-testid={testId}
        onChange={(e) => onChange(Number.parseFloat(e.target.value))}
        className="taju-slider w-full disabled:opacity-40"
        style={{ accentColor }}
      />
    </div>
  );
};

import React, { useRef } from 'react';
import {
  AudioLines,
  CheckCircle2,
  Circle,
  FolderOpen,
  Music,
  Pause,
  Play,
  X,
} from 'lucide-react';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  BUNDLED_MUSIC_TRACKS,
  GameSettings,
  getBundledMusicTrackById,
} from '../types/racing';

interface MusicPlayerDialogProps {
  settings: GameSettings;
  isMusicPreviewPlaying: boolean;
  onToggleMusicPreview: () => void;
  onSelectBundledTrack: (trackId: string) => void;
  onSelectCustomMusicFile: (uriString: string, displayName?: string | null) => void;
  onClearCustomMusicFile: () => void;
  onMusicVolumeChange: (volume: number) => void;
  onDismiss: () => void;
}

export const MusicPlayerDialog: React.FC<MusicPlayerDialogProps> = ({
  settings,
  isMusicPreviewPlaying,
  onToggleMusicPreview,
  onSelectBundledTrack,
  onSelectCustomMusicFile,
  onClearCustomMusicFile,
  onMusicVolumeChange,
  onDismiss,
}) => {
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const activeBundledTrack = getBundledMusicTrackById(settings.selectedMusicTrackId);
  const usingCustomTrack = Boolean(
    settings.customMusicUri && settings.customMusicUri.trim().length > 0
  );
  const nowPlayingTitle = usingCustomTrack
    ? settings.customMusicTitle || 'Local Audio Track'
    : activeBundledTrack.title;
  const nowPlayingSubtitle = usingCustomTrack
    ? 'Local Device Audio • Simultaneous Mix Ready'
    : activeBundledTrack.subtitle;

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const objectUrl = URL.createObjectURL(file);
    onSelectCustomMusicFile(objectUrl, file.name);
    e.target.value = '';
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm"
      onClick={onDismiss}
    >
      <div
        data-testid="music_player_dialog"
        onClick={(e) => e.stopPropagation()}
        className="w-full max-w-[620px] max-h-[85vh] overflow-y-auto rounded-[22px] border-[1.5px] p-4 space-y-3 shadow-2xl"
        style={{
          background: `linear-gradient(180deg, rgba(31,36,48,0.96), ${Colors.CarbonPanel})`,
          borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.7),
          boxShadow: `0 18px 40px ${hexWithAlpha(Colors.TelemetryCyan, 0.22)}`,
        }}
      >
        <input
          ref={fileInputRef}
          type="file"
          accept="audio/*"
          className="hidden"
          onChange={handleFileChange}
        />

        {/* Header */}
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Music size={22} style={{ color: Colors.TelemetryCyan }} />
            <h2 className="font-orbitron font-extrabold text-lg text-white">
              TAJU MUSIC PLAYER
            </h2>
          </div>
          <button
            type="button"
            data-testid="music_player_close_button"
            aria-label="Close Music Player"
            onClick={onDismiss}
            className="flex h-10 w-10 items-center justify-center rounded-xl hover:bg-white/10 cursor-pointer"
          >
            <X size={20} style={{ color: Colors.SteelMist }} />
          </button>
        </div>

        {/* Now-Playing Deck */}
        <div
          className="rounded-[15px] border px-3 py-2.5 flex items-center justify-between gap-2.5"
          style={{
            backgroundColor: Colors.PitCharcoal,
            borderColor: Colors.MetallicRim,
          }}
        >
          <div className="min-w-0 flex-1">
            <div
              className="font-rajdhani font-bold uppercase"
              style={{
                fontSize: '10px',
                letterSpacing: '1.1px',
                color: isMusicPreviewPlaying ? Colors.EmeraldCheck : Colors.TelemetryCyan,
              }}
            >
              {isMusicPreviewPlaying ? 'PLAYING NOW' : 'SELECTED TRACK'}
            </div>
            <div className="font-orbitron font-bold text-sm text-white truncate">
              {nowPlayingTitle}
            </div>
            <div className="font-inter text-xs truncate" style={{ color: Colors.SteelMist }}>
              {nowPlayingSubtitle}
            </div>
          </div>

          <button
            type="button"
            data-testid="music_player_play_pause_button"
            onClick={onToggleMusicPreview}
            className="h-11 px-4 rounded-xl flex items-center gap-1.5 font-orbitron font-bold text-xs cursor-pointer transition-transform active:scale-95"
            style={{
              backgroundColor: isMusicPreviewPlaying ? Colors.RacingRed : Colors.TelemetryCyan,
              color: isMusicPreviewPlaying ? Colors.PureWhite : Colors.CarbonPanel,
            }}
          >
            {isMusicPreviewPlaying ? <Pause size={16} /> : <Play size={16} />}
            <span>{isMusicPreviewPlaying ? 'PAUSE' : 'PLAY'}</span>
          </button>
        </div>

        {/* Inline Music Volume + Local File Picker */}
        <div className="flex flex-wrap sm:flex-nowrap items-center gap-3">
          <div className="flex-1 min-w-[180px] space-y-1">
            <div className="flex items-center justify-between text-xs">
              <span className="font-rajdhani font-semibold" style={{ color: Colors.SteelMist }}>
                Music Volume
              </span>
              <span className="font-orbitron font-bold" style={{ color: Colors.TelemetryCyan }}>
                {Math.round(settings.musicVolume * 100)}%
              </span>
            </div>
            <input
              type="range"
              min={0}
              max={1}
              step={0.01}
              value={settings.musicVolume}
              data-testid="music_player_volume_slider"
              onChange={(e) => onMusicVolumeChange(Number.parseFloat(e.target.value))}
              className="taju-slider w-full"
              style={{ accentColor: Colors.TelemetryCyan }}
            />
          </div>

          <button
            type="button"
            data-testid="music_player_pick_file_button"
            onClick={() => fileInputRef.current?.click()}
            className="h-11 px-3.5 rounded-xl border flex items-center gap-1.5 font-orbitron font-semibold text-xs shrink-0 hover:bg-cyan-400/10 cursor-pointer"
            style={{
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.6),
              color: Colors.TelemetryCyan,
            }}
          >
            <FolderOpen size={17} />
            <span>PICK LOCAL AUDIO</span>
          </button>
        </div>

        {usingCustomTrack && (
          <div
            className="rounded-xl border px-3 py-2 flex items-center justify-between gap-2"
            style={{
              backgroundColor: hexWithAlpha(Colors.TelemetryCyan, 0.14),
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.5),
            }}
          >
            <div className="flex items-center gap-2 min-w-0 flex-1">
              <AudioLines size={18} style={{ color: Colors.TelemetryCyan }} className="shrink-0" />
              <span className="font-inter text-sm text-white truncate">
                Custom: {nowPlayingTitle}
              </span>
            </div>
            <button
              type="button"
              data-testid="music_player_clear_custom_button"
              onClick={onClearCustomMusicFile}
              className="font-orbitron font-bold text-[11px] shrink-0 px-2 py-1 rounded-lg hover:bg-white/5 cursor-pointer"
              style={{ color: Colors.RacingRedBright }}
            >
              USE SYNTH
            </button>
          </div>
        )}

        {/* Bundled Synthwave Tracks */}
        <div
          className="font-rajdhani font-bold uppercase"
          style={{ fontSize: '11px', letterSpacing: '1.2px', color: Colors.RacingRedBright }}
        >
          BUNDLED SYNTHWAVE TRACKS
        </div>

        <div className="space-y-2">
          {BUNDLED_MUSIC_TRACKS.map((track) => {
            const isSelected = !usingCustomTrack && settings.selectedMusicTrackId === track.id;
            return (
              <button
                key={track.id}
                type="button"
                data-testid={`music_track_${track.id}`}
                onClick={() => onSelectBundledTrack(track.id)}
                className="w-full rounded-[13px] border px-3 py-2.5 flex items-center justify-between text-left transition-colors cursor-pointer"
                style={{
                  backgroundColor: isSelected
                    ? hexWithAlpha(Colors.RacingRed, 0.16)
                    : Colors.CarbonElevated,
                  borderColor: isSelected ? Colors.RacingRedBright : Colors.MetallicRim,
                }}
              >
                <div className="min-w-0 flex-1 pr-2">
                  <div className="font-orbitron font-semibold text-sm text-white truncate">
                    {track.title}
                  </div>
                  <div className="font-rajdhani text-xs" style={{ color: Colors.SteelMist }}>
                    {track.subtitle}
                  </div>
                </div>
                {isSelected ? (
                  <CheckCircle2 size={20} style={{ color: Colors.RacingRedBright }} />
                ) : (
                  <Circle size={20} style={{ color: Colors.SteelMist }} />
                )}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
};

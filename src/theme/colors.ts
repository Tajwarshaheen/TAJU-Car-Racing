export const Colors = {
  CarbonVoid: '#07080B',
  PitCharcoal: '#101219',
  CarbonPanel: '#161A23',
  CarbonElevated: '#1F2430',
  CarbonStroke: '#2E3546',
  MetallicRim: '#3E475C',
  CarbonGlass: 'rgba(20, 24, 34, 0.85)',
  ShowroomFloor: '#0B0D14',

  RacingRed: '#E10600',
  RacingRedBright: '#FF2E24',
  RacingRedDark: '#8C0300',

  CoinGold: '#FFB800',
  TelemetryCyan: '#00E5FF',
  EmeraldCheck: '#10B981',
  NitroViolet: '#A855F7',

  PureWhite: '#FFFFFF',
  SteelMist: '#B0B7C4',
  DimSteel: '#6E7687',
} as const;

export function parseHexRgb(hex: string): [number, number, number] {
  const trimmed = hex.trim();
  if (trimmed.startsWith('rgb')) {
    const match = trimmed.match(/(\d+)\s*,\s*(\d+)\s*,\s*(\d+)/);
    if (match) {
      return [Number(match[1]), Number(match[2]), Number(match[3])];
    }
  }
  const cleaned = trimmed.replace('#', '');
  const full = cleaned.length === 8 ? cleaned.slice(2) : cleaned;
  const num = parseInt(full, 16);
  if (Number.isNaN(num)) return [255, 255, 255];
  return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
}

export function hexWithAlpha(hex: string, alpha: number): string {
  const a = Math.max(0, Math.min(1, alpha));
  const [r, g, b] = parseHexRgb(hex);
  return `rgba(${r}, ${g}, ${b}, ${a.toFixed(3)})`;
}

export function lerpColor(startHex: string, endHex: string, fraction: number, alpha = 1): string {
  const t = Math.max(0, Math.min(1, fraction));
  const [r1, g1, b1] = parseHexRgb(startHex);
  const [r2, g2, b2] = parseHexRgb(endHex);
  const r = Math.round(r1 + (r2 - r1) * t);
  const g = Math.round(g1 + (g2 - g1) * t);
  const b = Math.round(b1 + (b2 - b1) * t);
  const a = Math.max(0, Math.min(1, alpha));
  return a >= 0.999 ? `rgb(${r}, ${g}, ${b})` : `rgba(${r}, ${g}, ${b}, ${a.toFixed(3)})`;
}

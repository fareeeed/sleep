import { AlarmSoundOption, ThemeMode } from '../types/sleep';

export interface ThemePalette {
  mode: ThemeMode;
  background: string;
  surface: string;
  surfaceElevated: string;
  surfaceHighlight: string;
  primary: string;
  secondary: string;
  text: string;
  textMuted: string;
  border: string;
  success: string;
  warning: string;
  danger: string;
  gradientStart: string;
  gradientEnd: string;
}

export const DARK_PALETTE: ThemePalette = {
  mode: 'dark',
  background: '#101426',
  surface: '#191E36',
  surfaceElevated: '#252044',
  surfaceHighlight: '#2F2A56',
  primary: '#A99BFF',
  secondary: '#91C8FF',
  text: '#F5F5FA',
  textMuted: '#9296A9',
  border: 'rgba(169, 155, 255, 0.16)',
  success: '#6EE7B7',
  warning: '#FCD34D',
  danger: '#FCA5A5',
  gradientStart: '#101426',
  gradientEnd: '#252044',
};

export const LIGHT_PALETTE: ThemePalette = {
  mode: 'light',
  background: '#F4F5FA',
  surface: '#FFFFFF',
  surfaceElevated: '#ECEEFF',
  surfaceHighlight: '#E0E2FF',
  primary: '#6D5AE6',
  secondary: '#3B82F6',
  text: '#14182E',
  textMuted: '#646A82',
  border: 'rgba(109, 90, 230, 0.16)',
  success: '#10B981',
  warning: '#D97706',
  danger: '#EF4444',
  gradientStart: '#F4F5FA',
  gradientEnd: '#E6E8FA',
};

export function getPalette(mode: ThemeMode): ThemePalette {
  return mode === 'dark' ? DARK_PALETTE : LIGHT_PALETTE;
}

export const ALARM_SOUNDS: AlarmSoundOption[] = [
  { id: 'gentle-chime', label: 'Gentle Chime', description: 'Soft harmonic bells' },
  { id: 'morning-breeze', label: 'Morning Breeze', description: 'Warm ambient pad' },
  { id: 'soft-harp', label: 'Soft Harp', description: 'Calm plucked notes' },
  { id: 'dawn-bell', label: 'Dawn Bell', description: 'Clear resonant tone' },
  { id: 'default', label: 'System Default', description: 'Device notification sound' },
];

export const DAY_LABELS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'] as const;

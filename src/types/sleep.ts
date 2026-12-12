export type ThemeMode = 'dark' | 'light';

export type TimeFormat = '24h' | '12h';

export type AlarmSoundId =
  | 'gentle-chime'
  | 'morning-breeze'
  | 'soft-harp'
  | 'dawn-bell'
  | 'default';

export interface AlarmSoundOption {
  id: AlarmSoundId;
  label: string;
  description: string;
}

export type DayOfWeek = 0 | 1 | 2 | 3 | 4 | 5 | 6; // 0 = Sun, 1 = Mon, ... 6 = Sat

export interface Alarm {
  id: string;
  hour: number; // 0-23
  minute: number; // 0-59
  label: string;
  enabled: boolean;
  repeatDays: DayOfWeek[];
  sound: AlarmSoundId;
  snoozeMinutes: number;
  cycles?: number;
  estimatedSleepMinutes?: number;
  plannedBedtimeMinutes?: number; // minutes from midnight (0-1439)
  notificationIds: string[];
  createdAt: string;
  updatedAt: string;
}

export interface SleepCycleOption {
  cycles: number; // 3, 4, 5, 6
  targetTime: Date;
  sleepStartTime: Date;
  bedtime: Date;
  wakeTime: Date;
  totalSleepMinutes: number;
  isRecommended: boolean;
  recommendation: string;
  stageSummary: string;
}

export interface UserPreferences {
  hasCompletedOnboarding: boolean;
  theme: ThemeMode;
  timeFormat: TimeFormat;
  defaultLatencyMinutes: number; // default 15
  defaultCycleMinutes: number; // default 90
  preferredCycles: number; // default 5
  preferredWakeHour: number; // default 7
  preferredWakeMinute: number; // default 0
  defaultAlarmSound: AlarmSoundId;
  defaultSnoozeMinutes: number; // default 9
}

export interface SleepPlanLog {
  id: string;
  dateISO: string; // YYYY-MM-DD
  bedtimeMinutes: number;
  wakeTimeMinutes: number;
  plannedSleepMinutes: number;
  cycles: number;
}

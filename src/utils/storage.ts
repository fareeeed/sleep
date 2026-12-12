import AsyncStorage from '@react-native-async-storage/async-storage';
import { Platform } from 'react-native';
import { Alarm, SleepPlanLog, UserPreferences } from '../types/sleep';

const isSSR = Platform.OS === 'web' && typeof window === 'undefined';

const KEYS = {
  PREFERENCES: '@sleepflow/preferences_v1',
  ALARMS: '@sleepflow/alarms_v1',
  SLEEP_LOGS: '@sleepflow/sleep_logs_v1',
} as const;

export const DEFAULT_PREFERENCES: UserPreferences = {
  hasCompletedOnboarding: false,
  theme: 'dark',
  timeFormat: '24h',
  defaultLatencyMinutes: 15,
  defaultCycleMinutes: 90,
  preferredCycles: 5,
  preferredWakeHour: 7,
  preferredWakeMinute: 0,
  defaultAlarmSound: 'gentle-chime',
  defaultSnoozeMinutes: 9,
};

export async function loadPreferences(): Promise<UserPreferences> {
  if (isSSR) return DEFAULT_PREFERENCES;
  try {
    const raw = await AsyncStorage.getItem(KEYS.PREFERENCES);
    if (!raw) return DEFAULT_PREFERENCES;
    const parsed = JSON.parse(raw) as Partial<UserPreferences>;
    return { ...DEFAULT_PREFERENCES, ...parsed };
  } catch {
    return DEFAULT_PREFERENCES;
  }
}

export async function savePreferences(prefs: UserPreferences): Promise<void> {
  if (isSSR) return;
  await AsyncStorage.setItem(KEYS.PREFERENCES, JSON.stringify(prefs));
}

export async function loadAlarms(): Promise<Alarm[]> {
  if (isSSR) return [];
  try {
    const raw = await AsyncStorage.getItem(KEYS.ALARMS);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as Alarm[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export async function saveAlarms(alarms: Alarm[]): Promise<void> {
  if (isSSR) return;
  await AsyncStorage.setItem(KEYS.ALARMS, JSON.stringify(alarms));
}

export async function loadSleepLogs(): Promise<SleepPlanLog[]> {
  if (isSSR) return [];
  try {
    const raw = await AsyncStorage.getItem(KEYS.SLEEP_LOGS);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as SleepPlanLog[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export async function saveSleepLogs(logs: SleepPlanLog[]): Promise<void> {
  if (isSSR) return;
  await AsyncStorage.setItem(KEYS.SLEEP_LOGS, JSON.stringify(logs));
}

export async function appendSleepLog(entry: SleepPlanLog): Promise<SleepPlanLog[]> {
  const existing = await loadSleepLogs();
  const filtered = existing.filter((item) => item.dateISO !== entry.dateISO);
  const updated = [entry, ...filtered].slice(0, 30);
  await saveSleepLogs(updated);
  return updated;
}

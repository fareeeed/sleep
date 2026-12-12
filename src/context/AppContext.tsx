import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { getPalette, ThemePalette } from '../constants/theme';
import { Alarm, SleepPlanLog, UserPreferences } from '../types/sleep';
import {
  cancelAlarmNotifications,
  getNotificationPermissionStatus,
  PermissionStatusResult,
  requestNotificationPermissions,
  scheduleAlarmNotifications,
} from '../utils/notifications';
import {
  appendSleepLog,
  DEFAULT_PREFERENCES,
  loadAlarms,
  loadPreferences,
  loadSleepLogs,
  saveAlarms,
  savePreferences,
} from '../utils/storage';

interface AppContextValue {
  isReady: boolean;
  preferences: UserPreferences;
  palette: ThemePalette;
  alarms: Alarm[];
  sleepLogs: SleepPlanLog[];
  permissionStatus: PermissionStatusResult;
  updatePreferences: (patch: Partial<UserPreferences>) => Promise<void>;
  addAlarm: (
    input: Omit<Alarm, 'id' | 'notificationIds' | 'createdAt' | 'updatedAt'>
  ) => Promise<Alarm>;
  updateAlarm: (id: string, patch: Partial<Alarm>) => Promise<void>;
  deleteAlarm: (id: string) => Promise<void>;
  toggleAlarm: (id: string) => Promise<void>;
  logSleepPlan: (entry: Omit<SleepPlanLog, 'id'>) => Promise<void>;
  requestPermissions: () => Promise<PermissionStatusResult>;
}

const AppContext = createContext<AppContextValue | null>(null);

export function AppProvider({ children }: { children: React.ReactNode }) {
  const [isReady, setIsReady] = useState(false);
  const [preferences, setPreferences] = useState<UserPreferences>(DEFAULT_PREFERENCES);
  const [alarms, setAlarms] = useState<Alarm[]>([]);
  const [sleepLogs, setSleepLogs] = useState<SleepPlanLog[]>([]);
  const [permissionStatus, setPermissionStatus] = useState<PermissionStatusResult>({
    granted: false,
    canAskAgain: true,
    status: 'undetermined',
  });

  useEffect(() => {
    let mounted = true;
    (async () => {
      try {
        const [loadedPrefs, loadedAlarms, loadedLogs, perm] = await Promise.all([
          loadPreferences(),
          loadAlarms(),
          loadSleepLogs(),
          getNotificationPermissionStatus(),
        ]);
        if (!mounted) return;
        setPreferences(loadedPrefs);
        setAlarms(loadedAlarms);
        setSleepLogs(loadedLogs);
        setPermissionStatus(perm);
      } catch {
        // Fallback to defaults if storage/permissions fail
      } finally {
        if (mounted) setIsReady(true);
      }
    })();
    return () => {
      mounted = false;
    };
  }, []);

  const palette = useMemo(() => getPalette(preferences.theme), [preferences.theme]);

  const updatePreferences = useCallback(async (patch: Partial<UserPreferences>) => {
    setPreferences((prev) => {
      const next = { ...prev, ...patch };
      savePreferences(next).catch(() => undefined);
      return next;
    });
  }, []);

  const requestPermissions = useCallback(async () => {
    const res = await requestNotificationPermissions();
    setPermissionStatus(res);
    return res;
  }, []);

  const addAlarm = useCallback(
    async (input: Omit<Alarm, 'id' | 'notificationIds' | 'createdAt' | 'updatedAt'>) => {
      const now = new Date().toISOString();
      const draft: Alarm = {
        ...input,
        id: `alarm_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
        notificationIds: [],
        createdAt: now,
        updatedAt: now,
      };

      const notificationIds = draft.enabled
        ? await scheduleAlarmNotifications(draft)
        : [];
      const created: Alarm = { ...draft, notificationIds };

      setAlarms((prev) => {
        const next = [created, ...prev].sort(
          (a, b) => a.hour * 60 + a.minute - (b.hour * 60 + b.minute)
        );
        saveAlarms(next).catch(() => undefined);
        return next;
      });

      return created;
    },
    []
  );

  const updateAlarm = useCallback(async (id: string, patch: Partial<Alarm>) => {
    let updatedAlarm: Alarm | null = null;
    setAlarms((prev) => {
      const next = prev.map((item) => {
        if (item.id !== id) return item;
        updatedAlarm = {
          ...item,
          ...patch,
          updatedAt: new Date().toISOString(),
        };
        return updatedAlarm;
      });
      return next;
    });

    if (updatedAlarm) {
      const target = updatedAlarm as Alarm;
      await cancelAlarmNotifications(target.notificationIds);
      const newIds = target.enabled ? await scheduleAlarmNotifications(target) : [];
      setAlarms((prev) => {
        const next = prev
          .map((item) => (item.id === id ? { ...item, notificationIds: newIds } : item))
          .sort((a, b) => a.hour * 60 + a.minute - (b.hour * 60 + b.minute));
        saveAlarms(next).catch(() => undefined);
        return next;
      });
    }
  }, []);

  const deleteAlarm = useCallback(async (id: string) => {
    let toCancel: string[] = [];
    setAlarms((prev) => {
      const target = prev.find((a) => a.id === id);
      if (target) toCancel = target.notificationIds;
      const next = prev.filter((a) => a.id !== id);
      saveAlarms(next).catch(() => undefined);
      return next;
    });
    await cancelAlarmNotifications(toCancel);
  }, []);

  const toggleAlarm = useCallback(
    async (id: string) => {
      const target = alarms.find((a) => a.id === id);
      if (!target) return;
      await updateAlarm(id, { enabled: !target.enabled });
    },
    [alarms, updateAlarm]
  );

  const logSleepPlan = useCallback(async (entry: Omit<SleepPlanLog, 'id'>) => {
    const fullEntry: SleepPlanLog = {
      ...entry,
      id: `log_${Date.now()}`,
    };
    const updated = await appendSleepLog(fullEntry);
    setSleepLogs(updated);
  }, []);

  const value = useMemo<AppContextValue>(
    () => ({
      isReady,
      preferences,
      palette,
      alarms,
      sleepLogs,
      permissionStatus,
      updatePreferences,
      addAlarm,
      updateAlarm,
      deleteAlarm,
      toggleAlarm,
      logSleepPlan,
      requestPermissions,
    }),
    [
      isReady,
      preferences,
      palette,
      alarms,
      sleepLogs,
      permissionStatus,
      updatePreferences,
      addAlarm,
      updateAlarm,
      deleteAlarm,
      toggleAlarm,
      logSleepPlan,
      requestPermissions,
    ]
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) {
    throw new Error('useApp must be used within AppProvider');
  }
  return ctx;
}

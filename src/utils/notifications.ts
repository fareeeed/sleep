import * as Notifications from 'expo-notifications';
import { Platform } from 'react-native';
import { Alarm } from '../types/sleep';
import { getNextOccurrence } from './sleepCalculator';

const ALARM_CHANNEL_ID = 'sleepflow-alarms';

if (Platform.OS !== 'web') {
  Notifications.setNotificationHandler({
    handleNotification: async () => ({
      shouldPlaySound: true,
      shouldSetBadge: false,
      shouldShowBanner: true,
      shouldShowList: true,
    }),
  });
}

export interface PermissionStatusResult {
  granted: boolean;
  canAskAgain: boolean;
  status: string;
}

export async function getNotificationPermissionStatus(): Promise<PermissionStatusResult> {
  if (Platform.OS === 'web') {
    return { granted: false, canAskAgain: false, status: 'unsupported-web' };
  }
  try {
    const settings = await Notifications.getPermissionsAsync();
    return {
      granted: settings.granted || settings.ios?.status === Notifications.IosAuthorizationStatus.PROVISIONAL,
      canAskAgain: settings.canAskAgain,
      status: settings.status,
    };
  } catch {
    return { granted: false, canAskAgain: true, status: 'undetermined' };
  }
}

export async function requestNotificationPermissions(): Promise<PermissionStatusResult> {
  if (Platform.OS === 'web') {
    return { granted: false, canAskAgain: false, status: 'unsupported-web' };
  }

  if (Platform.OS === 'android') {
    await Notifications.setNotificationChannelAsync(ALARM_CHANNEL_ID, {
      name: 'SleepFlow Alarms',
      importance: Notifications.AndroidImportance.MAX,
      vibrationPattern: [0, 300, 200, 300],
      sound: 'default',
      lockscreenVisibility: Notifications.AndroidNotificationVisibility.PUBLIC,
      bypassDnd: true,
    });
  }

  const result = await Notifications.requestPermissionsAsync({
    ios: {
      allowAlert: true,
      allowSound: true,
      allowBadge: false,
    },
  });

  return {
    granted: result.granted || result.ios?.status === Notifications.IosAuthorizationStatus.PROVISIONAL,
    canAskAgain: result.canAskAgain,
    status: result.status,
  };
}

export async function cancelAlarmNotifications(notificationIds: string[]): Promise<void> {
  if (Platform.OS === 'web' || notificationIds.length === 0) return;
  await Promise.all(
    notificationIds.map((id) =>
      Notifications.cancelScheduledNotificationAsync(id).catch(() => undefined)
    )
  );
}

/**
 * Schedules real platform notifications via expo-notifications.
 * - If repeatDays is empty, schedules a one-time notification for the next occurrence.
 * - If repeatDays has weekdays, schedules weekly repeating notifications for each selected day.
 */
export async function scheduleAlarmNotifications(alarm: Alarm): Promise<string[]> {
  if (Platform.OS === 'web' || !alarm.enabled) {
    return [];
  }

  const perm = await getNotificationPermissionStatus();
  if (!perm.granted) {
    return [];
  }

  const cycleNote = alarm.cycles
    ? ` • ${alarm.cycles} estimated cycles`
    : '';
  const body = `Time to wake up${cycleNote}.`;

  if (alarm.repeatDays.length === 0) {
    const triggerDate = getNextOccurrence(alarm.hour, alarm.minute);
    const id = await Notifications.scheduleNotificationAsync({
      content: {
        title: alarm.label || 'SleepFlow Alarm',
        body,
        sound: true,
        data: { alarmId: alarm.id, snoozeMinutes: alarm.snoozeMinutes },
      },
      trigger: {
        type: Notifications.SchedulableTriggerInputTypes.DATE,
        date: triggerDate,
        channelId: Platform.OS === 'android' ? ALARM_CHANNEL_ID : undefined,
      },
    });
    return [id];
  }

  const ids: string[] = [];
  for (const day of alarm.repeatDays) {
    // expo-notifications weekday: 1 = Sunday .. 7 = Saturday
    const weekday = day + 1;
    const id = await Notifications.scheduleNotificationAsync({
      content: {
        title: alarm.label || 'SleepFlow Alarm',
        body,
        sound: true,
        data: { alarmId: alarm.id, snoozeMinutes: alarm.snoozeMinutes },
      },
      trigger: {
        type: Notifications.SchedulableTriggerInputTypes.WEEKLY,
        weekday,
        hour: alarm.hour,
        minute: alarm.minute,
        channelId: Platform.OS === 'android' ? ALARM_CHANNEL_ID : undefined,
      },
    });
    ids.push(id);
  }

  return ids;
}

export async function scheduleSnoozeNotification(
  label: string,
  snoozeMinutes: number
): Promise<string | null> {
  if (Platform.OS === 'web') return null;
  const perm = await getNotificationPermissionStatus();
  if (!perm.granted) return null;

  const triggerDate = new Date(Date.now() + snoozeMinutes * 60_000);
  const id = await Notifications.scheduleNotificationAsync({
    content: {
      title: `${label || 'SleepFlow Alarm'} (Snoozed)`,
      body: `Snooze ended after ${snoozeMinutes} minutes.`,
      sound: true,
    },
    trigger: {
      type: Notifications.SchedulableTriggerInputTypes.DATE,
      date: triggerDate,
      channelId: Platform.OS === 'android' ? ALARM_CHANNEL_ID : undefined,
    },
  });
  return id;
}

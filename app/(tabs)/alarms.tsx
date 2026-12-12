import { LinearGradient } from 'expo-linear-gradient';
import { useRouter } from 'expo-router';
import React from 'react';
import {
  Alert,
  Platform,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  View,
} from 'react-native';
import { DAY_LABELS } from '../../src/constants/theme';
import { useApp } from '../../src/context/AppContext';
import { scheduleSnoozeNotification } from '../../src/utils/notifications';
import { formatMinutesAsTime } from '../../src/utils/sleepCalculator';

export default function AlarmsScreen() {
  const {
    palette,
    preferences,
    alarms,
    toggleAlarm,
    deleteAlarm,
    permissionStatus,
    requestPermissions,
  } = useApp();
  const router = useRouter();

  const handleDelete = (id: string, label: string) => {
    Alert.alert('Delete Alarm', `Remove "${label || 'SleepFlow Alarm'}"?`, [
      { text: 'Cancel', style: 'cancel' },
      {
        text: 'Delete',
        style: 'destructive',
        onPress: () => deleteAlarm(id),
      },
    ]);
  };

  const handleSnoozeTest = async (label: string, snoozeMinutes: number) => {
    const id = await scheduleSnoozeNotification(label, snoozeMinutes);
    if (id) {
      Alert.alert(
        'Snooze Scheduled',
        `Snooze reminder set for ${snoozeMinutes} minutes from now.`
      );
    } else {
      Alert.alert(
        'Notifications Required',
        'Enable notification permissions to schedule snooze reminders.'
      );
    }
  };

  return (
    <LinearGradient
      colors={[palette.gradientStart, palette.gradientEnd]}
      style={styles.flex}
    >
      <SafeAreaView style={styles.flex}>
        <ScrollView
          contentContainerStyle={styles.container}
          showsVerticalScrollIndicator={false}
        >
          <View style={styles.headerRow}>
            <View>
              <Text style={[styles.title, { color: palette.text }]}>Alarms</Text>
              <Text style={[styles.subtitle, { color: palette.textMuted }]}>
                {alarms.filter((a) => a.enabled).length} active scheduled
              </Text>
            </View>
            <Pressable
              onPress={() => router.push('/modal')}
              style={[styles.addBtn, { backgroundColor: palette.primary }]}
            >
              <Text style={styles.addBtnText}>+ Add Alarm</Text>
            </Pressable>
          </View>

          {/* Permission Banner */}
          {!permissionStatus.granted && Platform.OS !== 'web' ? (
            <Pressable
              onPress={requestPermissions}
              style={[
                styles.banner,
                {
                  backgroundColor: palette.surfaceElevated,
                  borderColor: palette.warning,
                },
              ]}
            >
              <Text style={[styles.bannerTitle, { color: palette.warning }]}>
                Notification permission needed
              </Text>
              <Text style={[styles.bannerText, { color: palette.textMuted }]}>
                Tap here to allow alarm notifications on your device.
              </Text>
            </Pressable>
          ) : null}

          {Platform.OS === 'web' ? (
            <View
              style={[
                styles.banner,
                {
                  backgroundColor: palette.surfaceElevated,
                  borderColor: palette.border,
                },
              ]}
            >
              <Text style={[styles.bannerTitle, { color: palette.secondary }]}>
                Web Preview Mode
              </Text>
              <Text style={[styles.bannerText, { color: palette.textMuted }]}>
                Native background alarms require iOS or Android. Your alarms are saved locally.
              </Text>
            </View>
          ) : null}

          {alarms.length === 0 ? (
            <View
              style={[
                styles.emptyState,
                {
                  backgroundColor: palette.surface,
                  borderColor: palette.border,
                },
              ]}
            >
              <Text style={styles.emptyEmoji}>⏰</Text>
              <Text style={[styles.emptyTitle, { color: palette.text }]}>
                No alarms yet
              </Text>
              <Text style={[styles.emptySub, { color: palette.textMuted }]}>
                Create an alarm manually or pick a wake-up time in the Sleep Calculator.
              </Text>
              <Pressable
                onPress={() => router.push('/modal')}
                style={[styles.emptyBtn, { backgroundColor: palette.primary }]}
              >
                <Text style={styles.emptyBtnText}>Create First Alarm</Text>
              </Pressable>
            </View>
          ) : (
            <View style={styles.list}>
              {alarms.map((alarm) => {
                const repeatText =
                  alarm.repeatDays.length === 0
                    ? 'Once'
                    : alarm.repeatDays.length === 7
                    ? 'Every day'
                    : alarm.repeatDays.map((d) => DAY_LABELS[d]).join(', ');

                return (
                  <Pressable
                    key={alarm.id}
                    onPress={() =>
                      router.push({
                        pathname: '/modal',
                        params: { id: alarm.id },
                      })
                    }
                    style={[
                      styles.alarmCard,
                      {
                        backgroundColor: palette.surface,
                        borderColor: alarm.enabled
                          ? palette.primary
                          : palette.border,
                        opacity: alarm.enabled ? 1 : 0.72,
                      },
                    ]}
                  >
                    <View style={styles.alarmTop}>
                      <View>
                        <Text style={[styles.alarmTime, { color: palette.text }]}>
                          {formatMinutesAsTime(
                            alarm.hour * 60 + alarm.minute,
                            preferences.timeFormat
                          )}
                        </Text>
                        <Text
                          style={[styles.alarmLabel, { color: palette.text }]}
                        >
                          {alarm.label || 'SleepFlow Alarm'}
                        </Text>
                        <Text
                          style={[
                            styles.alarmMeta,
                            { color: palette.textMuted },
                          ]}
                        >
                          {repeatText}
                          {alarm.cycles ? ` • ${alarm.cycles} cycles` : ''}
                        </Text>
                      </View>

                      <Switch
                        value={alarm.enabled}
                        onValueChange={() => toggleAlarm(alarm.id)}
                        trackColor={{
                          false: palette.surfaceElevated,
                          true: palette.primary,
                        }}
                        thumbColor="#FFFFFF"
                      />
                    </View>

                    <View style={styles.cardActions}>
                      <Pressable
                        onPress={() =>
                          handleSnoozeTest(alarm.label, alarm.snoozeMinutes)
                        }
                        style={[
                          styles.actionChip,
                          { backgroundColor: palette.surfaceElevated },
                        ]}
                      >
                        <Text
                          style={[
                            styles.actionChipText,
                            { color: palette.secondary },
                          ]}
                        >
                          Snooze ({alarm.snoozeMinutes}m)
                        </Text>
                      </Pressable>

                      <Pressable
                        onPress={() => handleDelete(alarm.id, alarm.label)}
                        style={[
                          styles.actionChip,
                          { backgroundColor: palette.surfaceElevated },
                        ]}
                      >
                        <Text
                          style={[
                            styles.actionChipText,
                            { color: palette.danger },
                          ]}
                        >
                          Delete
                        </Text>
                      </Pressable>
                    </View>
                  </Pressable>
                );
              })}
            </View>
          )}
        </ScrollView>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1 },
  container: {
    padding: 20,
    gap: 16,
    paddingBottom: 36,
  },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
  },
  subtitle: {
    fontSize: 13,
    marginTop: 2,
  },
  addBtn: {
    paddingHorizontal: 16,
    paddingVertical: 11,
    borderRadius: 14,
  },
  addBtnText: {
    color: '#101426',
    fontSize: 14,
    fontWeight: '700',
  },
  banner: {
    borderRadius: 16,
    borderWidth: 1,
    padding: 14,
    gap: 4,
  },
  bannerTitle: {
    fontSize: 14,
    fontWeight: '700',
  },
  bannerText: {
    fontSize: 12,
    lineHeight: 17,
  },
  emptyState: {
    borderRadius: 24,
    borderWidth: 1,
    padding: 28,
    alignItems: 'center',
    gap: 10,
    marginTop: 12,
  },
  emptyEmoji: {
    fontSize: 40,
  },
  emptyTitle: {
    fontSize: 18,
    fontWeight: '700',
  },
  emptySub: {
    fontSize: 13,
    textAlign: 'center',
    lineHeight: 19,
  },
  emptyBtn: {
    marginTop: 6,
    paddingHorizontal: 20,
    paddingVertical: 12,
    borderRadius: 14,
  },
  emptyBtnText: {
    color: '#101426',
    fontSize: 14,
    fontWeight: '700',
  },
  list: {
    gap: 12,
  },
  alarmCard: {
    borderRadius: 20,
    borderWidth: 1,
    padding: 18,
    gap: 12,
  },
  alarmTop: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  alarmTime: {
    fontSize: 32,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
  },
  alarmLabel: {
    fontSize: 15,
    fontWeight: '600',
    marginTop: 2,
  },
  alarmMeta: {
    fontSize: 12,
    marginTop: 2,
  },
  cardActions: {
    flexDirection: 'row',
    gap: 10,
  },
  actionChip: {
    paddingHorizontal: 12,
    paddingVertical: 7,
    borderRadius: 10,
  },
  actionChipText: {
    fontSize: 12,
    fontWeight: '700',
  },
});

import { LinearGradient } from 'expo-linear-gradient';
import { useRouter } from 'expo-router';
import React, { useMemo } from 'react';
import {
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { SleepCycleTimeline } from '../../src/components/SleepCycleTimeline';
import { useApp } from '../../src/context/AppContext';
import {
  calculateBedtimes,
  formatDuration,
  formatTime,
  getGreeting,
  getNextOccurrence,
} from '../../src/utils/sleepCalculator';

export default function HomeScreen() {
  const { palette, preferences, alarms } = useApp();
  const router = useRouter();
  const now = new Date();

  const dateLabel = now.toLocaleDateString(undefined, {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  });

  const nextAlarm = useMemo(() => {
    const enabled = alarms.filter((a) => a.enabled);
    if (enabled.length === 0) return null;
    return enabled
      .map((a) => ({
        alarm: a,
        nextDate: getNextOccurrence(a.hour, a.minute, now),
      }))
      .sort((a, b) => a.nextDate.getTime() - b.nextDate.getTime())[0];
  }, [alarms, now]);

  // Build a preview schedule for tonight based on next alarm or preferred wake time
  const previewSchedule = useMemo(() => {
    const targetHour = nextAlarm
      ? nextAlarm.alarm.hour
      : preferences.preferredWakeHour;
    const targetMinute = nextAlarm
      ? nextAlarm.alarm.minute
      : preferences.preferredWakeMinute;
    const wakeDate = getNextOccurrence(targetHour, targetMinute, now);
    const options = calculateBedtimes(
      wakeDate,
      preferences.defaultLatencyMinutes,
      preferences.defaultCycleMinutes
    );
    return (
      options.find((o) => o.cycles === preferences.preferredCycles) || options[2]
    );
  }, [nextAlarm, preferences, now]);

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
          {/* Header */}
          <View style={styles.header}>
            <Text style={[styles.dateText, { color: palette.textMuted }]}>
              {dateLabel}
            </Text>
            <Text style={[styles.greeting, { color: palette.text }]}>
              {getGreeting(now)}
            </Text>
          </View>

          {/* Primary CTA: Plan My Sleep */}
          <Pressable
            onPress={() => router.push('/(tabs)/calculator')}
            style={({ pressed }) => [
              styles.heroCard,
              {
                backgroundColor: palette.primary,
                opacity: pressed ? 0.92 : 1,
              },
            ]}
          >
            <View style={styles.heroTextCol}>
              <Text style={styles.heroEyebrow}>TONIGHT&apos;S SCHEDULE</Text>
              <Text style={styles.heroTitle}>Plan My Sleep</Text>
              <Text style={styles.heroSubtitle}>
                Calculate optimal bedtime or wake-up windows
              </Text>
            </View>
            <View style={styles.heroArrow}>
              <Text style={styles.heroArrowText}>→</Text>
            </View>
          </Pressable>

          {/* Next Scheduled Alarm */}
          <Pressable
            onPress={() => router.push('/(tabs)/alarms')}
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <View style={styles.cardHeader}>
              <Text style={[styles.cardTitle, { color: palette.textMuted }]}>
                NEXT SCHEDULED ALARM
              </Text>
              <Text style={[styles.linkText, { color: palette.primary }]}>
                Manage
              </Text>
            </View>

            {nextAlarm ? (
              <View style={styles.alarmRow}>
                <View>
                  <Text style={[styles.alarmTime, { color: palette.text }]}>
                    {formatTime(nextAlarm.nextDate, preferences.timeFormat)}
                  </Text>
                  <Text style={[styles.alarmLabel, { color: palette.textMuted }]}>
                    {nextAlarm.alarm.label || 'SleepFlow Alarm'}
                    {nextAlarm.alarm.cycles
                      ? ` • ${nextAlarm.alarm.cycles} cycles`
                      : ''}
                  </Text>
                </View>
                <View
                  style={[
                    styles.statusPill,
                    { backgroundColor: palette.surfaceHighlight },
                  ]}
                >
                  <Text style={[styles.statusText, { color: palette.success }]}>
                    Active
                  </Text>
                </View>
              </View>
            ) : (
              <View style={styles.emptyAlarm}>
                <Text style={[styles.emptyTitle, { color: palette.text }]}>
                  No active alarms
                </Text>
                <Text style={[styles.emptySub, { color: palette.textMuted }]}>
                  Tap to create an alarm or plan your sleep first.
                </Text>
              </View>
            )}
          </Pressable>

          {/* Today's Planned Sleep Duration */}
          <View style={styles.statsRow}>
            <View
              style={[
                styles.statCard,
                {
                  backgroundColor: palette.surface,
                  borderColor: palette.border,
                },
              ]}
            >
              <Text style={[styles.statLabel, { color: palette.textMuted }]}>
                PLANNED SLEEP
              </Text>
              <Text style={[styles.statValue, { color: palette.secondary }]}>
                {formatDuration(previewSchedule.totalSleepMinutes)}
              </Text>
              <Text style={[styles.statSub, { color: palette.textMuted }]}>
                {previewSchedule.cycles} est. cycles
              </Text>
            </View>

            <Pressable
              onPress={() => router.push('/(tabs)/calculator')}
              style={[
                styles.statCard,
                {
                  backgroundColor: palette.surface,
                  borderColor: palette.border,
                },
              ]}
            >
              <Text style={[styles.statLabel, { color: palette.textMuted }]}>
                SLEEP LATENCY
              </Text>
              <Text style={[styles.statValue, { color: palette.primary }]}>
                {preferences.defaultLatencyMinutes}m
              </Text>
              <Text style={[styles.statSub, { color: palette.textMuted }]}>
                Quick calculator →
              </Text>
            </Pressable>
          </View>

          {/* Small Sleep-Cycle Visualization */}
          <SleepCycleTimeline
            bedtime={previewSchedule.bedtime}
            sleepStartTime={previewSchedule.sleepStartTime}
            wakeTime={previewSchedule.wakeTime}
            cycles={previewSchedule.cycles}
            totalSleepMinutes={previewSchedule.totalSleepMinutes}
            compact
          />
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
    paddingBottom: 32,
  },
  header: {
    marginTop: 4,
    marginBottom: 4,
  },
  dateText: {
    fontSize: 13,
    fontWeight: '600',
    textTransform: 'uppercase',
    letterSpacing: 0.6,
  },
  greeting: {
    fontSize: 28,
    fontWeight: '700',
    marginTop: 4,
  },
  heroCard: {
    borderRadius: 24,
    padding: 22,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  heroTextCol: {
    flex: 1,
    paddingRight: 12,
  },
  heroEyebrow: {
    color: '#101426',
    fontSize: 11,
    fontWeight: '800',
    letterSpacing: 0.8,
    opacity: 0.75,
  },
  heroTitle: {
    color: '#101426',
    fontSize: 24,
    fontWeight: '800',
    marginTop: 4,
  },
  heroSubtitle: {
    color: '#101426',
    fontSize: 13,
    fontWeight: '500',
    marginTop: 4,
    opacity: 0.85,
  },
  heroArrow: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: 'rgba(16, 20, 38, 0.14)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  heroArrowText: {
    color: '#101426',
    fontSize: 20,
    fontWeight: '800',
  },
  card: {
    borderRadius: 20,
    borderWidth: 1,
    padding: 18,
    gap: 12,
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  cardTitle: {
    fontSize: 12,
    fontWeight: '700',
    letterSpacing: 0.6,
  },
  linkText: {
    fontSize: 13,
    fontWeight: '700',
  },
  alarmRow: {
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
    fontSize: 13,
    marginTop: 2,
  },
  statusPill: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 12,
  },
  statusText: {
    fontSize: 12,
    fontWeight: '700',
  },
  emptyAlarm: {
    paddingVertical: 4,
  },
  emptyTitle: {
    fontSize: 16,
    fontWeight: '600',
  },
  emptySub: {
    fontSize: 13,
    marginTop: 2,
  },
  statsRow: {
    flexDirection: 'row',
    gap: 12,
  },
  statCard: {
    flex: 1,
    borderRadius: 20,
    borderWidth: 1,
    padding: 16,
    gap: 4,
  },
  statLabel: {
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 0.5,
  },
  statValue: {
    fontSize: 24,
    fontWeight: '700',
    marginTop: 2,
  },
  statSub: {
    fontSize: 12,
  },
});

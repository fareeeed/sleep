import { LinearGradient } from 'expo-linear-gradient';
import React, { useMemo } from 'react';
import { SafeAreaView, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useApp } from '../../src/context/AppContext';
import {
  formatDuration,
  formatMinutesAsTime,
} from '../../src/utils/sleepCalculator';

const WEEKDAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

export default function InsightsScreen() {
  const { palette, preferences, alarms, sleepLogs } = useApp();

  const stats = useMemo(() => {
    const activeAlarms = alarms.filter((a) => a.enabled);
    const logs = sleepLogs;

    if (logs.length === 0) {
      const defaultDuration =
        preferences.preferredCycles * preferences.defaultCycleMinutes;
      const defaultWake =
        preferences.preferredWakeHour * 60 + preferences.preferredWakeMinute;
      const defaultBed =
        (defaultWake -
          defaultDuration -
          preferences.defaultLatencyMinutes +
          1440) %
        1440;

      return {
        hasLogs: false,
        avgDuration: defaultDuration,
        avgBedtime: defaultBed,
        avgWake: defaultWake,
        consistencyPct: 0,
        scheduledCount: activeAlarms.length,
      };
    }

    const avgDuration = Math.round(
      logs.reduce((acc, l) => acc + l.plannedSleepMinutes, 0) / logs.length
    );
    const avgBedtime = Math.round(
      logs.reduce((acc, l) => acc + l.bedtimeMinutes, 0) / logs.length
    );
    const avgWake = Math.round(
      logs.reduce((acc, l) => acc + l.wakeTimeMinutes, 0) / logs.length
    );

    const variance =
      logs.reduce(
        (acc, l) => acc + Math.abs(l.plannedSleepMinutes - avgDuration),
        0
      ) / logs.length;
    const consistencyPct = Math.max(
      0,
      Math.min(100, Math.round(100 - (variance / 120) * 100))
    );

    return {
      hasLogs: true,
      avgDuration,
      avgBedtime,
      avgWake,
      consistencyPct,
      scheduledCount: activeAlarms.length,
    };
  }, [alarms, sleepLogs, preferences]);

  const weeklyBars = useMemo(() => {
    return WEEKDAYS.map((day, idx) => {
      const log = sleepLogs[idx];
      const hours = log ? log.plannedSleepMinutes / 60 : 0;
      return { day, hours };
    });
  }, [sleepLogs]);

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
          <View>
            <Text style={[styles.title, { color: palette.text }]}>
              Sleep Insights
            </Text>
            <Text style={[styles.subtitle, { color: palette.textMuted }]}>
              Based on your planned schedules, not measured sleep tracking.
            </Text>
          </View>

          <View style={styles.grid}>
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
                AVG PLANNED SLEEP
              </Text>
              <Text style={[styles.statValue, { color: palette.primary }]}>
                {formatDuration(stats.avgDuration)}
              </Text>
            </View>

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
                ACTIVE ALARMS
              </Text>
              <Text style={[styles.statValue, { color: palette.secondary }]}>
                {stats.scheduledCount}
              </Text>
            </View>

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
                AVG BEDTIME
              </Text>
              <Text style={[styles.statValue, { color: palette.text }]}>
                {formatMinutesAsTime(stats.avgBedtime, preferences.timeFormat)}
              </Text>
            </View>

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
                AVG WAKE-UP
              </Text>
              <Text style={[styles.statValue, { color: palette.text }]}>
                {formatMinutesAsTime(stats.avgWake, preferences.timeFormat)}
              </Text>
            </View>
          </View>

          {/* Consistency Card */}
          <View
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <View style={styles.cardHeader}>
              <Text style={[styles.cardTitle, { color: palette.text }]}>
                Weekly Schedule Consistency
              </Text>
              <Text style={[styles.pctText, { color: palette.success }]}>
                {stats.hasLogs ? `${stats.consistencyPct}%` : '—'}
              </Text>
            </View>

            <View style={styles.chartRow}>
              {weeklyBars.map((bar) => {
                const heightPct = Math.min(100, Math.round((bar.hours / 10) * 100));
                return (
                  <View key={bar.day} style={styles.barCol}>
                    <View
                      style={[
                        styles.barTrack,
                        { backgroundColor: palette.surfaceElevated },
                      ]}
                    >
                      <View
                        style={[
                          styles.barFill,
                          {
                            height: `${heightPct}%`,
                            backgroundColor:
                              bar.hours > 0 ? palette.primary : 'transparent',
                          },
                        ]}
                      />
                    </View>
                    <Text style={[styles.barLabel, { color: palette.textMuted }]}>
                      {bar.day}
                    </Text>
                  </View>
                );
              })}
            </View>

            {!stats.hasLogs ? (
              <Text style={[styles.emptyNote, { color: palette.textMuted }]}>
                Set an alarm from the Sleep Calculator to start building your weekly planned sleep history.
              </Text>
            ) : null}
          </View>
        </ScrollView>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1 },
  container: {
    padding: 20,
    gap: 18,
    paddingBottom: 36,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
  },
  subtitle: {
    fontSize: 13,
    marginTop: 4,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 12,
  },
  statCard: {
    width: '48%',
    borderRadius: 20,
    borderWidth: 1,
    padding: 16,
    gap: 6,
  },
  statLabel: {
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 0.5,
  },
  statValue: {
    fontSize: 24,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
  },
  card: {
    borderRadius: 20,
    borderWidth: 1,
    padding: 18,
    gap: 16,
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  cardTitle: {
    fontSize: 16,
    fontWeight: '700',
  },
  pctText: {
    fontSize: 18,
    fontWeight: '700',
  },
  chartRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-end',
    height: 120,
    paddingTop: 8,
  },
  barCol: {
    alignItems: 'center',
    flex: 1,
    gap: 6,
  },
  barTrack: {
    width: 18,
    height: 92,
    borderRadius: 9,
    justifyContent: 'flex-end',
    overflow: 'hidden',
  },
  barFill: {
    width: '100%',
    borderRadius: 9,
  },
  barLabel: {
    fontSize: 11,
    fontWeight: '600',
  },
  emptyNote: {
    fontSize: 12,
    lineHeight: 17,
  },
});

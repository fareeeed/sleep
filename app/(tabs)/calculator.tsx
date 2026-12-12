import { LinearGradient } from 'expo-linear-gradient';
import { useRouter } from 'expo-router';
import React, { useMemo, useState } from 'react';
import {
  Alert,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { SleepCycleTimeline } from '../../src/components/SleepCycleTimeline';
import { TimePicker } from '../../src/components/TimePicker';
import { useApp } from '../../src/context/AppContext';
import { SleepCycleOption } from '../../src/types/sleep';
import {
  calculateBedtimes,
  calculateWakeUpTimes,
  formatDuration,
  formatTime,
  getNextOccurrence,
} from '../../src/utils/sleepCalculator';

type CalcMode = 'wake' | 'sleep';

const LATENCY_PRESETS = [5, 10, 15, 20, 30];

export default function CalculatorScreen() {
  const {
    palette,
    preferences,
    addAlarm,
    logSleepPlan,
    permissionStatus,
    requestPermissions,
  } = useApp();
  const router = useRouter();

  const now = new Date();
  const [mode, setMode] = useState<CalcMode>('wake');
  const [hour, setHour] = useState<number>(now.getHours());
  const [minute, setMinute] = useState<number>(
    Math.floor(now.getMinutes() / 5) * 5
  );
  const [latency, setLatency] = useState<number>(
    preferences.defaultLatencyMinutes
  );
  const [selectedCycles, setSelectedCycles] = useState<number>(5);

  const handleModeSwitch = (nextMode: CalcMode) => {
    setMode(nextMode);
    if (nextMode === 'wake') {
      const current = new Date();
      setHour(current.getHours());
      setMinute(Math.floor(current.getMinutes() / 5) * 5);
    } else {
      setHour(preferences.preferredWakeHour);
      setMinute(preferences.preferredWakeMinute);
    }
  };

  const results = useMemo<SleepCycleOption[]>(() => {
    const baseDate = getNextOccurrence(hour, minute);
    if (mode === 'wake') {
      return calculateWakeUpTimes(
        baseDate,
        latency,
        preferences.defaultCycleMinutes
      );
    }
    return calculateBedtimes(
      baseDate,
      latency,
      preferences.defaultCycleMinutes
    );
  }, [mode, hour, minute, latency, preferences.defaultCycleMinutes]);

  const activeOption = useMemo(
    () => results.find((r) => r.cycles === selectedCycles) || results[2],
    [results, selectedCycles]
  );

  const handleSetAlarm = async (option: SleepCycleOption) => {
    if (!permissionStatus.granted) {
      await requestPermissions();
    }

    const alarmHour = option.wakeTime.getHours();
    const alarmMinute = option.wakeTime.getMinutes();
    const bedtimeMinutes =
      option.bedtime.getHours() * 60 + option.bedtime.getMinutes();
    const wakeMinutes = alarmHour * 60 + alarmMinute;

    await addAlarm({
      hour: alarmHour,
      minute: alarmMinute,
      label: `SleepFlow (${option.cycles} cycles)`,
      enabled: true,
      repeatDays: [],
      sound: preferences.defaultAlarmSound,
      snoozeMinutes: preferences.defaultSnoozeMinutes,
      cycles: option.cycles,
      estimatedSleepMinutes: option.totalSleepMinutes,
      plannedBedtimeMinutes: bedtimeMinutes,
    });

    await logSleepPlan({
      dateISO: new Date().toISOString().slice(0, 10),
      bedtimeMinutes,
      wakeTimeMinutes: wakeMinutes,
      plannedSleepMinutes: option.totalSleepMinutes,
      cycles: option.cycles,
    });

    Alert.alert(
      'Alarm Scheduled',
      `Alarm set for ${formatTime(option.wakeTime, preferences.timeFormat)} (${option.cycles} estimated cycles).`,
      [
        { text: 'Stay Here', style: 'cancel' },
        { text: 'View Alarms', onPress: () => router.push('/(tabs)/alarms') },
      ]
    );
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
          <Text style={[styles.title, { color: palette.text }]}>
            Sleep Calculator
          </Text>

          {/* Mode Switcher */}
          <View
            style={[
              styles.segmented,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <Pressable
              onPress={() => handleModeSwitch('wake')}
              style={[
                styles.segmentBtn,
                mode === 'wake' && { backgroundColor: palette.primary },
              ]}
            >
              <Text
                style={[
                  styles.segmentText,
                  { color: mode === 'wake' ? '#101426' : palette.textMuted },
                ]}
              >
                When to wake up?
              </Text>
            </Pressable>
            <Pressable
              onPress={() => handleModeSwitch('sleep')}
              style={[
                styles.segmentBtn,
                mode === 'sleep' && { backgroundColor: palette.primary },
              ]}
            >
              <Text
                style={[
                  styles.segmentText,
                  { color: mode === 'sleep' ? '#101426' : palette.textMuted },
                ]}
              >
                When to sleep?
              </Text>
            </Pressable>
          </View>

          {/* Time Picker */}
          <TimePicker
            label={
              mode === 'wake' ? 'Planned Bedtime' : 'Desired Wake-Up Time'
            }
            hour={hour}
            minute={minute}
            onChange={(h, m) => {
              setHour(h);
              setMinute(m);
            }}
          />

          {/* Sleep Latency Selector */}
          <View style={styles.latencySection}>
            <Text style={[styles.sectionLabel, { color: palette.textMuted }]}>
              Time to fall asleep: {latency} min
            </Text>
            <View style={styles.chipRow}>
              {LATENCY_PRESETS.map((mins) => {
                const active = latency === mins;
                return (
                  <Pressable
                    key={mins}
                    onPress={() => setLatency(mins)}
                    style={[
                      styles.chip,
                      {
                        backgroundColor: active
                          ? palette.surfaceHighlight
                          : palette.surface,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        { color: active ? palette.primary : palette.textMuted },
                      ]}
                    >
                      {mins}m
                    </Text>
                  </Pressable>
                );
              })}
            </View>
          </View>

          {/* Interactive Timeline for Selected Option */}
          <SleepCycleTimeline
            bedtime={activeOption.bedtime}
            sleepStartTime={activeOption.sleepStartTime}
            wakeTime={activeOption.wakeTime}
            cycles={activeOption.cycles}
            totalSleepMinutes={activeOption.totalSleepMinutes}
          />

          {/* Results List */}
          <View style={styles.resultsHeader}>
            <Text style={[styles.resultsTitle, { color: palette.text }]}>
              {mode === 'wake'
                ? 'Recommended Wake-Up Times'
                : 'Recommended Bedtimes'}
            </Text>
            <Text style={[styles.resultsNote, { color: palette.textMuted }]}>
              Based on ~{preferences.defaultCycleMinutes}-minute cycle estimates
            </Text>
          </View>

          <View style={styles.cardsList}>
            {results.map((item) => {
              const isSelected = item.cycles === selectedCycles;
              return (
                <Pressable
                  key={item.cycles}
                  onPress={() => setSelectedCycles(item.cycles)}
                  style={[
                    styles.resultCard,
                    {
                      backgroundColor: isSelected
                        ? palette.surfaceHighlight
                        : palette.surface,
                      borderColor: isSelected
                        ? palette.primary
                        : item.isRecommended
                        ? palette.secondary
                        : palette.border,
                    },
                  ]}
                >
                  <View style={styles.resultTop}>
                    <View>
                      <Text style={[styles.resultTime, { color: palette.text }]}>
                        {formatTime(item.targetTime, preferences.timeFormat)}
                      </Text>
                      <Text
                        style={[styles.resultMeta, { color: palette.secondary }]}
                      >
                        {item.cycles} cycles •{' '}
                        {formatDuration(item.totalSleepMinutes)}
                      </Text>
                    </View>

                    {item.isRecommended ? (
                      <View
                        style={[
                          styles.badge,
                          { backgroundColor: 'rgba(145, 200, 255, 0.16)' },
                        ]}
                      >
                        <Text
                          style={[
                            styles.badgeText,
                            { color: palette.secondary },
                          ]}
                        >
                          Balanced Estimate
                        </Text>
                      </View>
                    ) : null}
                  </View>

                  <Text
                    style={[styles.resultDesc, { color: palette.textMuted }]}
                  >
                    {item.recommendation}
                  </Text>

                  {isSelected ? (
                    <Pressable
                      onPress={() => handleSetAlarm(item)}
                      style={[
                        styles.alarmBtn,
                        { backgroundColor: palette.primary },
                      ]}
                    >
                      <Text style={styles.alarmBtnText}>
                        Set Alarm for{' '}
                        {formatTime(item.wakeTime, preferences.timeFormat)}
                      </Text>
                    </Pressable>
                  ) : null}
                </Pressable>
              );
            })}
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
  segmented: {
    flexDirection: 'row',
    borderRadius: 16,
    borderWidth: 1,
    padding: 4,
    gap: 4,
  },
  segmentBtn: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 12,
    alignItems: 'center',
  },
  segmentText: {
    fontSize: 13,
    fontWeight: '700',
  },
  latencySection: {
    alignItems: 'center',
    gap: 10,
  },
  sectionLabel: {
    fontSize: 13,
    fontWeight: '600',
  },
  chipRow: {
    flexDirection: 'row',
    gap: 8,
  },
  chip: {
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 12,
    borderWidth: 1,
  },
  chipText: {
    fontSize: 13,
    fontWeight: '700',
  },
  resultsHeader: {
    gap: 2,
  },
  resultsTitle: {
    fontSize: 18,
    fontWeight: '700',
  },
  resultsNote: {
    fontSize: 12,
  },
  cardsList: {
    gap: 12,
  },
  resultCard: {
    borderRadius: 20,
    borderWidth: 1.5,
    padding: 16,
    gap: 10,
  },
  resultTop: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
  },
  resultTime: {
    fontSize: 28,
    fontWeight: '700',
    fontVariant: ['tabular-nums'],
  },
  resultMeta: {
    fontSize: 13,
    fontWeight: '600',
    marginTop: 2,
  },
  badge: {
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 10,
  },
  badgeText: {
    fontSize: 11,
    fontWeight: '700',
  },
  resultDesc: {
    fontSize: 13,
    lineHeight: 18,
  },
  alarmBtn: {
    marginTop: 4,
    paddingVertical: 13,
    borderRadius: 14,
    alignItems: 'center',
  },
  alarmBtnText: {
    color: '#101426',
    fontSize: 14,
    fontWeight: '700',
  },
});

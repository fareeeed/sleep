import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Svg, { Rect } from 'react-native-svg';
import { useApp } from '../context/AppContext';
import { formatDuration, formatTime } from '../utils/sleepCalculator';

interface SleepCycleTimelineProps {
  bedtime: Date;
  sleepStartTime: Date;
  wakeTime: Date;
  cycles: number;
  totalSleepMinutes: number;
  compact?: boolean;
}

const CYCLE_COLORS = [
  '#7C6FF6',
  '#91C8FF',
  '#A99BFF',
  '#6EE7B7',
  '#818CF8',
  '#C4B5FD',
];

export function SleepCycleTimeline({
  bedtime,
  sleepStartTime,
  wakeTime,
  cycles,
  totalSleepMinutes,
  compact = false,
}: SleepCycleTimelineProps) {
  const { palette, preferences } = useApp();
  const fmt = preferences.timeFormat;

  const segments = Array.from({ length: cycles }, (_, idx) => ({
    index: idx + 1,
    color: CYCLE_COLORS[idx % CYCLE_COLORS.length],
  }));

  const barWidth = 280;
  const gap = 4;
  const segmentWidth = (barWidth - gap * (cycles - 1)) / cycles;

  return (
    <View
      style={[
        styles.container,
        {
          backgroundColor: palette.surface,
          borderColor: palette.border,
          padding: compact ? 14 : 18,
        },
      ]}
    >
      <View style={styles.headerRow}>
        <Text style={[styles.title, { color: palette.text }]}>
          Estimated Sleep Timeline
        </Text>
        <Text style={[styles.durationBadge, { color: palette.secondary }]}>
          {formatDuration(totalSleepMinutes)} • {cycles} cycles
        </Text>
      </View>

      <View style={styles.svgWrapper}>
        <Svg width="100%" height={compact ? 22 : 28} viewBox={`0 0 ${barWidth} 28`}>
          {segments.map((seg, i) => (
            <Rect
              key={seg.index}
              x={i * (segmentWidth + gap)}
              y={4}
              width={segmentWidth}
              height={20}
              rx={6}
              fill={seg.color}
              opacity={0.9}
            />
          ))}
        </Svg>
      </View>

      <View style={styles.timesRow}>
        <View style={styles.timeCol}>
          <Text style={[styles.timeCaption, { color: palette.textMuted }]}>
            In Bed
          </Text>
          <Text style={[styles.timeValue, { color: palette.text }]}>
            {formatTime(bedtime, fmt)}
          </Text>
        </View>

        <View style={[styles.timeCol, styles.centerCol]}>
          <Text style={[styles.timeCaption, { color: palette.textMuted }]}>
            Est. Sleep
          </Text>
          <Text style={[styles.timeValue, { color: palette.primary }]}>
            {formatTime(sleepStartTime, fmt)}
          </Text>
        </View>

        <View style={[styles.timeCol, styles.rightCol]}>
          <Text style={[styles.timeCaption, { color: palette.textMuted }]}>
            Wake Up
          </Text>
          <Text style={[styles.timeValue, { color: palette.secondary }]}>
            {formatTime(wakeTime, fmt)}
          </Text>
        </View>
      </View>

      {!compact ? (
        <Text style={[styles.disclaimer, { color: palette.textMuted }]}>
          Illustrative estimate (~90m/cycle). Individual sleep stages vary and are not measured.
        </Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    borderRadius: 20,
    borderWidth: 1,
    gap: 12,
  },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  title: {
    fontSize: 15,
    fontWeight: '700',
  },
  durationBadge: {
    fontSize: 13,
    fontWeight: '600',
  },
  svgWrapper: {
    width: '100%',
    alignItems: 'center',
  },
  timesRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  timeCol: {
    flex: 1,
  },
  centerCol: {
    alignItems: 'center',
  },
  rightCol: {
    alignItems: 'flex-end',
  },
  timeCaption: {
    fontSize: 11,
    fontWeight: '600',
    textTransform: 'uppercase',
    letterSpacing: 0.4,
  },
  timeValue: {
    fontSize: 15,
    fontWeight: '700',
    marginTop: 2,
    fontVariant: ['tabular-nums'],
  },
  disclaimer: {
    fontSize: 11,
    lineHeight: 15,
  },
});

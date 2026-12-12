import * as Haptics from 'expo-haptics';
import React from 'react';
import { Platform, Pressable, StyleSheet, Text, View } from 'react-native';
import { useApp } from '../context/AppContext';
import { padZero } from '../utils/sleepCalculator';

interface TimePickerProps {
  hour: number; // 0-23
  minute: number; // 0-59
  onChange: (hour: number, minute: number) => void;
  label?: string;
}

export function TimePicker({ hour, minute, onChange, label }: TimePickerProps) {
  const { palette, preferences } = useApp();
  const is12h = preferences.timeFormat === '12h';

  const triggerHaptic = () => {
    if (Platform.OS !== 'web') {
      Haptics.selectionAsync().catch(() => undefined);
    }
  };

  const stepHour = (delta: number) => {
    triggerHaptic();
    const nextHour = (hour + delta + 24) % 24;
    onChange(nextHour, minute);
  };

  const stepMinute = (delta: number) => {
    triggerHaptic();
    const total = minute + delta;
    if (total >= 60) {
      onChange((hour + 1) % 24, total - 60);
    } else if (total < 0) {
      onChange((hour - 1 + 24) % 24, total + 60);
    } else {
      onChange(hour, total);
    }
  };

  const togglePeriod = () => {
    triggerHaptic();
    onChange((hour + 12) % 24, minute);
  };

  const displayHour = is12h
    ? hour % 12 === 0
      ? 12
      : hour % 12
    : hour;
  const period = hour >= 12 ? 'PM' : 'AM';

  return (
    <View style={styles.wrapper}>
      {label ? (
        <Text style={[styles.label, { color: palette.textMuted }]}>{label}</Text>
      ) : null}
      <View
        style={[
          styles.container,
          {
            backgroundColor: palette.surfaceElevated,
            borderColor: palette.border,
          },
        ]}
      >
        {/* Hours */}
        <View style={styles.column}>
          <Pressable
            onPress={() => stepHour(1)}
            style={({ pressed }) => [
              styles.stepBtn,
              {
                backgroundColor: pressed
                  ? palette.surfaceHighlight
                  : 'transparent',
              },
            ]}
            accessibilityLabel="Increase hour"
          >
            <Text style={[styles.chevron, { color: palette.primary }]}>▲</Text>
          </Pressable>
          <Text style={[styles.timeDigit, { color: palette.text }]}>
            {padZero(displayHour)}
          </Text>
          <Pressable
            onPress={() => stepHour(-1)}
            style={({ pressed }) => [
              styles.stepBtn,
              {
                backgroundColor: pressed
                  ? palette.surfaceHighlight
                  : 'transparent',
              },
            ]}
            accessibilityLabel="Decrease hour"
          >
            <Text style={[styles.chevron, { color: palette.primary }]}>▼</Text>
          </Pressable>
        </View>

        <Text style={[styles.colon, { color: palette.primary }]}>:</Text>

        {/* Minutes */}
        <View style={styles.column}>
          <Pressable
            onPress={() => stepMinute(5)}
            style={({ pressed }) => [
              styles.stepBtn,
              {
                backgroundColor: pressed
                  ? palette.surfaceHighlight
                  : 'transparent',
              },
            ]}
            accessibilityLabel="Increase minutes by 5"
          >
            <Text style={[styles.chevron, { color: palette.primary }]}>▲</Text>
          </Pressable>
          <Text style={[styles.timeDigit, { color: palette.text }]}>
            {padZero(minute)}
          </Text>
          <Pressable
            onPress={() => stepMinute(-5)}
            style={({ pressed }) => [
              styles.stepBtn,
              {
                backgroundColor: pressed
                  ? palette.surfaceHighlight
                  : 'transparent',
              },
            ]}
            accessibilityLabel="Decrease minutes by 5"
          >
            <Text style={[styles.chevron, { color: palette.primary }]}>▼</Text>
          </Pressable>
        </View>

        {is12h ? (
          <Pressable
            onPress={togglePeriod}
            style={[
              styles.periodBadge,
              {
                backgroundColor: palette.surfaceHighlight,
                borderColor: palette.border,
              },
            ]}
            accessibilityLabel="Toggle AM/PM"
          >
            <Text style={[styles.periodText, { color: palette.primary }]}>
              {period}
            </Text>
          </Pressable>
        ) : null}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  wrapper: {
    alignItems: 'center',
  },
  label: {
    fontSize: 13,
    fontWeight: '600',
    marginBottom: 8,
    letterSpacing: 0.4,
    textTransform: 'uppercase',
  },
  container: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: 24,
    borderWidth: 1,
    paddingHorizontal: 22,
    paddingVertical: 12,
    gap: 10,
  },
  column: {
    alignItems: 'center',
    width: 72,
  },
  stepBtn: {
    width: 56,
    height: 36,
    borderRadius: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
  chevron: {
    fontSize: 16,
    fontWeight: '700',
  },
  timeDigit: {
    fontSize: 44,
    fontWeight: '700',
    letterSpacing: 1,
    fontVariant: ['tabular-nums'],
  },
  colon: {
    fontSize: 38,
    fontWeight: '700',
    marginBottom: 4,
  },
  periodBadge: {
    marginLeft: 6,
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderRadius: 14,
    borderWidth: 1,
  },
  periodText: {
    fontSize: 16,
    fontWeight: '700',
  },
});

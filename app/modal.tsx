import { LinearGradient } from 'expo-linear-gradient';
import { useLocalSearchParams, useRouter } from 'expo-router';
import React, { useMemo, useState } from 'react';
import {
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { TimePicker } from '../src/components/TimePicker';
import { ALARM_SOUNDS, DAY_LABELS } from '../src/constants/theme';
import { useApp } from '../src/context/AppContext';
import { AlarmSoundId, DayOfWeek } from '../src/types/sleep';

const SNOOZE_OPTIONS = [5, 9, 10, 15];

export default function AlarmEditorModal() {
  const { id } = useLocalSearchParams<{ id?: string }>();
  const router = useRouter();
  const { palette, preferences, alarms, addAlarm, updateAlarm, requestPermissions, permissionStatus } =
    useApp();

  const existing = useMemo(
    () => alarms.find((a) => a.id === id),
    [alarms, id]
  );

  const [hour, setHour] = useState(
    existing ? existing.hour : preferences.preferredWakeHour
  );
  const [minute, setMinute] = useState(
    existing ? existing.minute : preferences.preferredWakeMinute
  );
  const [label, setLabel] = useState(
    existing ? existing.label : 'SleepFlow Alarm'
  );
  const [repeatDays, setRepeatDays] = useState<DayOfWeek[]>(
    existing ? existing.repeatDays : []
  );
  const [sound, setSound] = useState<AlarmSoundId>(
    existing ? existing.sound : preferences.defaultAlarmSound
  );
  const [snoozeMinutes, setSnoozeMinutes] = useState<number>(
    existing ? existing.snoozeMinutes : preferences.defaultSnoozeMinutes
  );

  const toggleDay = (day: DayOfWeek) => {
    setRepeatDays((prev) =>
      prev.includes(day)
        ? prev.filter((d) => d !== day)
        : [...prev, day].sort((a, b) => a - b)
    );
  };

  const handleSave = async () => {
    if (!permissionStatus.granted) {
      await requestPermissions();
    }

    if (existing) {
      await updateAlarm(existing.id, {
        hour,
        minute,
        label: label.trim() || 'SleepFlow Alarm',
        repeatDays,
        sound,
        snoozeMinutes,
        enabled: true,
      });
    } else {
      await addAlarm({
        hour,
        minute,
        label: label.trim() || 'SleepFlow Alarm',
        enabled: true,
        repeatDays,
        sound,
        snoozeMinutes,
      });
    }
    router.back();
  };

  return (
    <LinearGradient
      colors={[palette.gradientStart, palette.gradientEnd]}
      style={styles.flex}
    >
      <SafeAreaView style={styles.flex}>
        <View style={styles.topBar}>
          <Pressable onPress={() => router.back()} hitSlop={12}>
            <Text style={[styles.cancelText, { color: palette.textMuted }]}>
              Cancel
            </Text>
          </Pressable>
          <Text style={[styles.headerTitle, { color: palette.text }]}>
            {existing ? 'Edit Alarm' : 'New Alarm'}
          </Text>
          <Pressable onPress={handleSave} hitSlop={12}>
            <Text style={[styles.saveText, { color: palette.primary }]}>
              Save
            </Text>
          </Pressable>
        </View>

        <ScrollView
          contentContainerStyle={styles.container}
          showsVerticalScrollIndicator={false}
        >
          <TimePicker
            hour={hour}
            minute={minute}
            onChange={(h, m) => {
              setHour(h);
              setMinute(m);
            }}
          />

          <View style={styles.section}>
            <Text style={[styles.label, { color: palette.textMuted }]}>
              ALARM LABEL
            </Text>
            <TextInput
              value={label}
              onChangeText={setLabel}
              placeholder="SleepFlow Alarm"
              placeholderTextColor={palette.textMuted}
              style={[
                styles.input,
                {
                  backgroundColor: palette.surface,
                  borderColor: palette.border,
                  color: palette.text,
                },
              ]}
            />
          </View>

          <View style={styles.section}>
            <Text style={[styles.label, { color: palette.textMuted }]}>
              REPEAT DAYS
            </Text>
            <View style={styles.daysRow}>
              {DAY_LABELS.map((dayName, idx) => {
                const dayNum = idx as DayOfWeek;
                const active = repeatDays.includes(dayNum);
                return (
                  <Pressable
                    key={dayName}
                    onPress={() => toggleDay(dayNum)}
                    style={[
                      styles.dayChip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surface,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.dayText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {dayName[0]}
                    </Text>
                  </Pressable>
                );
              })}
            </View>
          </View>

          <View style={styles.section}>
            <Text style={[styles.label, { color: palette.textMuted }]}>
              ALARM SOUND
            </Text>
            <View style={styles.soundList}>
              {ALARM_SOUNDS.map((item) => {
                const active = sound === item.id;
                return (
                  <Pressable
                    key={item.id}
                    onPress={() => setSound(item.id)}
                    style={[
                      styles.soundRow,
                      {
                        backgroundColor: active
                          ? palette.surfaceHighlight
                          : palette.surface,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <View>
                      <Text style={[styles.soundTitle, { color: palette.text }]}>
                        {item.label}
                      </Text>
                      <Text
                        style={[styles.soundSub, { color: palette.textMuted }]}
                      >
                        {item.description}
                      </Text>
                    </View>
                    {active ? (
                      <Text style={{ color: palette.primary, fontWeight: '700' }}>
                        ✓
                      </Text>
                    ) : null}
                  </Pressable>
                );
              })}
            </View>
          </View>

          <View style={styles.section}>
            <Text style={[styles.label, { color: palette.textMuted }]}>
              SNOOZE DURATION
            </Text>
            <View style={styles.snoozeRow}>
              {SNOOZE_OPTIONS.map((mins) => {
                const active = snoozeMinutes === mins;
                return (
                  <Pressable
                    key={mins}
                    onPress={() => setSnoozeMinutes(mins)}
                    style={[
                      styles.snoozeChip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surface,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.snoozeText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {mins} min
                    </Text>
                  </Pressable>
                );
              })}
            </View>
          </View>
        </ScrollView>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1 },
  topBar: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 20,
    paddingVertical: 14,
  },
  cancelText: { fontSize: 16, fontWeight: '600' },
  headerTitle: { fontSize: 17, fontWeight: '700' },
  saveText: { fontSize: 16, fontWeight: '700' },
  container: {
    padding: 20,
    gap: 22,
    paddingBottom: 40,
  },
  section: { gap: 10 },
  label: {
    fontSize: 12,
    fontWeight: '700',
    letterSpacing: 0.6,
  },
  input: {
    borderRadius: 16,
    borderWidth: 1,
    paddingHorizontal: 16,
    paddingVertical: 14,
    fontSize: 15,
  },
  daysRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  dayChip: {
    width: 42,
    height: 42,
    borderRadius: 21,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  dayText: {
    fontSize: 14,
    fontWeight: '700',
  },
  soundList: {
    gap: 8,
  },
  soundRow: {
    borderRadius: 16,
    borderWidth: 1,
    padding: 14,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  soundTitle: { fontSize: 15, fontWeight: '600' },
  soundSub: { fontSize: 12, marginTop: 2 },
  snoozeRow: {
    flexDirection: 'row',
    gap: 10,
  },
  snoozeChip: {
    flex: 1,
    paddingVertical: 11,
    borderRadius: 14,
    borderWidth: 1,
    alignItems: 'center',
  },
  snoozeText: {
    fontSize: 13,
    fontWeight: '700',
  },
});

import { LinearGradient } from 'expo-linear-gradient';
import { useRouter } from 'expo-router';
import React from 'react';
import {
  Alert,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  View,
} from 'react-native';
import { ALARM_SOUNDS } from '../../src/constants/theme';
import { useApp } from '../../src/context/AppContext';

const LATENCY_OPTIONS = [10, 15, 20, 30];
const CYCLE_OPTIONS = [80, 85, 90, 95, 100];
const SNOOZE_OPTIONS = [5, 9, 10, 15];

export default function SettingsScreen() {
  const {
    palette,
    preferences,
    updatePreferences,
    permissionStatus,
    requestPermissions,
  } = useApp();
  const router = useRouter();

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
          <Text style={[styles.title, { color: palette.text }]}>Settings</Text>

          {/* Appearance */}
          <View
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <Text style={[styles.sectionTitle, { color: palette.textMuted }]}>
              APPEARANCE & TIME
            </Text>

            <View style={styles.row}>
              <View>
                <Text style={[styles.rowTitle, { color: palette.text }]}>
                  Dark Mode
                </Text>
                <Text style={[styles.rowSub, { color: palette.textMuted }]}>
                  Relaxing nighttime palette
                </Text>
              </View>
              <Switch
                value={preferences.theme === 'dark'}
                onValueChange={(val) =>
                  updatePreferences({ theme: val ? 'dark' : 'light' })
                }
                trackColor={{
                  false: palette.surfaceElevated,
                  true: palette.primary,
                }}
                thumbColor="#FFFFFF"
              />
            </View>

            <View style={styles.row}>
              <View>
                <Text style={[styles.rowTitle, { color: palette.text }]}>
                  24-Hour Format
                </Text>
                <Text style={[styles.rowSub, { color: palette.textMuted }]}>
                  Switch between 24h and 12h AM/PM
                </Text>
              </View>
              <Switch
                value={preferences.timeFormat === '24h'}
                onValueChange={(val) =>
                  updatePreferences({ timeFormat: val ? '24h' : '12h' })
                }
                trackColor={{
                  false: palette.surfaceElevated,
                  true: palette.primary,
                }}
                thumbColor="#FFFFFF"
              />
            </View>
          </View>

          {/* Sleep Defaults */}
          <View
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <Text style={[styles.sectionTitle, { color: palette.textMuted }]}>
              SLEEP CALCULATOR DEFAULTS
            </Text>

            <Text style={[styles.rowTitle, { color: palette.text }]}>
              Default Sleep Latency ({preferences.defaultLatencyMinutes} min)
            </Text>
            <View style={styles.chipRow}>
              {LATENCY_OPTIONS.map((mins) => {
                const active = preferences.defaultLatencyMinutes === mins;
                return (
                  <Pressable
                    key={mins}
                    onPress={() =>
                      updatePreferences({ defaultLatencyMinutes: mins })
                    }
                    style={[
                      styles.chip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surfaceElevated,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {mins}m
                    </Text>
                  </Pressable>
                );
              })}
            </View>

            <Text style={[styles.rowTitle, { color: palette.text, marginTop: 8 }]}>
              Default Cycle Duration ({preferences.defaultCycleMinutes} min)
            </Text>
            <View style={styles.chipRow}>
              {CYCLE_OPTIONS.map((mins) => {
                const active = preferences.defaultCycleMinutes === mins;
                return (
                  <Pressable
                    key={mins}
                    onPress={() =>
                      updatePreferences({ defaultCycleMinutes: mins })
                    }
                    style={[
                      styles.chip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surfaceElevated,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {mins}m
                    </Text>
                  </Pressable>
                );
              })}
            </View>
          </View>

          {/* Alarm Defaults */}
          <View
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <Text style={[styles.sectionTitle, { color: palette.textMuted }]}>
              ALARM DEFAULTS
            </Text>

            <Text style={[styles.rowTitle, { color: palette.text }]}>
              Default Snooze ({preferences.defaultSnoozeMinutes} min)
            </Text>
            <View style={styles.chipRow}>
              {SNOOZE_OPTIONS.map((mins) => {
                const active = preferences.defaultSnoozeMinutes === mins;
                return (
                  <Pressable
                    key={mins}
                    onPress={() =>
                      updatePreferences({ defaultSnoozeMinutes: mins })
                    }
                    style={[
                      styles.chip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surfaceElevated,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {mins}m
                    </Text>
                  </Pressable>
                );
              })}
            </View>

            <Text style={[styles.rowTitle, { color: palette.text, marginTop: 8 }]}>
              Default Sound
            </Text>
            <View style={styles.chipRow}>
              {ALARM_SOUNDS.map((s) => {
                const active = preferences.defaultAlarmSound === s.id;
                return (
                  <Pressable
                    key={s.id}
                    onPress={() =>
                      updatePreferences({ defaultAlarmSound: s.id })
                    }
                    style={[
                      styles.chip,
                      {
                        backgroundColor: active
                          ? palette.primary
                          : palette.surfaceElevated,
                        borderColor: active ? palette.primary : palette.border,
                      },
                    ]}
                  >
                    <Text
                      style={[
                        styles.chipText,
                        { color: active ? '#101426' : palette.text },
                      ]}
                    >
                      {s.label}
                    </Text>
                  </Pressable>
                );
              })}
            </View>
          </View>

          {/* Permissions & Info */}
          <View
            style={[
              styles.card,
              {
                backgroundColor: palette.surface,
                borderColor: palette.border,
              },
            ]}
          >
            <Text style={[styles.sectionTitle, { color: palette.textMuted }]}>
              PERMISSIONS & ABOUT
            </Text>

            <Pressable
              onPress={async () => {
                const res = await requestPermissions();
                Alert.alert(
                  'Notifications',
                  res.granted
                    ? 'Alarm notifications are enabled.'
                    : `Status: ${res.status}`
                );
              }}
              style={styles.linkRow}
            >
              <Text style={[styles.rowTitle, { color: palette.text }]}>
                Notification Permissions
              </Text>
              <Text style={[styles.linkValue, { color: palette.primary }]}>
                {permissionStatus.granted ? 'Granted' : 'Request'}
              </Text>
            </Pressable>

            <Pressable
              onPress={() => {
                updatePreferences({ hasCompletedOnboarding: false });
                router.replace('/onboarding');
              }}
              style={styles.linkRow}
            >
              <Text style={[styles.rowTitle, { color: palette.text }]}>
                Replay Onboarding
              </Text>
              <Text style={[styles.linkValue, { color: palette.primary }]}>
                Open
              </Text>
            </Pressable>

            <View style={styles.aboutBox}>
              <Text style={[styles.aboutTitle, { color: palette.text }]}>
                About SleepFlow
              </Text>
              <Text style={[styles.aboutText, { color: palette.textMuted }]}>
                SleepFlow helps you plan sleep schedules using ~90-minute cycle estimates. Sleep cycles vary by person and night; calculations are estimates, not medical advice.
              </Text>
              <Text style={[styles.aboutText, { color: palette.textMuted }]}>
                Privacy: All alarms, preferences, and sleep plans are stored locally on your device. No account or cloud sync is required.
              </Text>
            </View>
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
    gap: 16,
    paddingBottom: 36,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
  },
  card: {
    borderRadius: 20,
    borderWidth: 1,
    padding: 18,
    gap: 14,
  },
  sectionTitle: {
    fontSize: 11,
    fontWeight: '700',
    letterSpacing: 0.7,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  rowTitle: {
    fontSize: 15,
    fontWeight: '600',
  },
  rowSub: {
    fontSize: 12,
    marginTop: 2,
  },
  chipRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  chip: {
    paddingHorizontal: 13,
    paddingVertical: 8,
    borderRadius: 12,
    borderWidth: 1,
  },
  chipText: {
    fontSize: 13,
    fontWeight: '700',
  },
  linkRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 4,
  },
  linkValue: {
    fontSize: 14,
    fontWeight: '700',
  },
  aboutBox: {
    gap: 6,
    paddingTop: 6,
  },
  aboutTitle: {
    fontSize: 14,
    fontWeight: '700',
  },
  aboutText: {
    fontSize: 12,
    lineHeight: 18,
  },
});

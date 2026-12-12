import { LinearGradient } from 'expo-linear-gradient';
import { useRouter } from 'expo-router';
import React, { useState } from 'react';
import {
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { TimePicker } from '../src/components/TimePicker';
import { useApp } from '../src/context/AppContext';

const STEPS = [
  {
    title: 'Plan your sleep',
    subtitle:
      'Choose when you want to sleep or wake up. SleepFlow builds a calm schedule around your routine.',
    emoji: '🌙',
  },
  {
    title: 'Discover your estimated sleep cycles',
    subtitle:
      'Sleep cycles average around 90 minutes, though they vary between individuals and nights. We use them as helpful estimates.',
    emoji: '✨',
  },
  {
    title: 'Wake up with a smarter alarm',
    subtitle:
      'Set native alarms directly from your planned schedule with customizable latency and gentle reminders.',
    emoji: '⏰',
  },
];

const LATENCY_OPTIONS = [10, 15, 20, 30];
const DURATION_OPTIONS = [
  { cycles: 4, label: '6 hours (4 cycles)' },
  { cycles: 5, label: '7.5 hours (5 cycles)' },
  { cycles: 6, label: '9 hours (6 cycles)' },
];

export default function OnboardingScreen() {
  const { palette, preferences, updatePreferences, requestPermissions } = useApp();
  const router = useRouter();

  const [step, setStep] = useState(0);
  const [wakeHour, setWakeHour] = useState(preferences.preferredWakeHour);
  const [wakeMinute, setWakeMinute] = useState(preferences.preferredWakeMinute);
  const [latency, setLatency] = useState(preferences.defaultLatencyMinutes);
  const [preferredCycles, setPreferredCycles] = useState(preferences.preferredCycles);

  const handleFinish = async () => {
    await updatePreferences({
      hasCompletedOnboarding: true,
      preferredWakeHour: wakeHour,
      preferredWakeMinute: wakeMinute,
      defaultLatencyMinutes: latency,
      preferredCycles,
    });
    await requestPermissions();
    router.replace('/(tabs)');
  };

  const handleSkip = async () => {
    await updatePreferences({ hasCompletedOnboarding: true });
    router.replace('/(tabs)');
  };

  const current = STEPS[step];

  return (
    <LinearGradient
      colors={[palette.gradientStart, palette.gradientEnd]}
      style={styles.flex}
    >
      <SafeAreaView style={styles.flex}>
        <View style={styles.topBar}>
          <View style={styles.dots}>
            {STEPS.map((_, idx) => (
              <View
                key={idx}
                style={[
                  styles.dot,
                  {
                    backgroundColor:
                      idx === step ? palette.primary : palette.border,
                    width: idx === step ? 24 : 8,
                  },
                ]}
              />
            ))}
          </View>
          <Pressable onPress={handleSkip} hitSlop={12}>
            <Text style={[styles.skipText, { color: palette.textMuted }]}>
              Skip
            </Text>
          </Pressable>
        </View>

        <ScrollView
          contentContainerStyle={styles.content}
          showsVerticalScrollIndicator={false}
        >
          <View
            style={[
              styles.iconCircle,
              {
                backgroundColor: palette.surfaceElevated,
                borderColor: palette.border,
              },
            ]}
          >
            <Text style={styles.emoji}>{current.emoji}</Text>
          </View>

          <Text style={[styles.title, { color: palette.text }]}>
            {current.title}
          </Text>
          <Text style={[styles.subtitle, { color: palette.textMuted }]}>
            {current.subtitle}
          </Text>

          {step === 0 ? (
            <View style={styles.section}>
              <TimePicker
                label="Preferred Wake-Up Time (Optional)"
                hour={wakeHour}
                minute={wakeMinute}
                onChange={(h, m) => {
                  setWakeHour(h);
                  setWakeMinute(m);
                }}
              />
            </View>
          ) : null}

          {step === 1 ? (
            <View style={styles.section}>
              <Text style={[styles.sectionLabel, { color: palette.textMuted }]}>
                Typical time to fall asleep
              </Text>
              <View style={styles.chipRow}>
                {LATENCY_OPTIONS.map((mins) => {
                  const active = latency === mins;
                  return (
                    <Pressable
                      key={mins}
                      onPress={() => setLatency(mins)}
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
                        {mins} min
                      </Text>
                    </Pressable>
                  );
                })}
              </View>
            </View>
          ) : null}

          {step === 2 ? (
            <View style={styles.section}>
              <Text style={[styles.sectionLabel, { color: palette.textMuted }]}>
                Preferred sleep duration
              </Text>
              <View style={styles.optionList}>
                {DURATION_OPTIONS.map((opt) => {
                  const active = preferredCycles === opt.cycles;
                  return (
                    <Pressable
                      key={opt.cycles}
                      onPress={() => setPreferredCycles(opt.cycles)}
                      style={[
                        styles.optionCard,
                        {
                          backgroundColor: active
                            ? palette.surfaceHighlight
                            : palette.surfaceElevated,
                          borderColor: active ? palette.primary : palette.border,
                        },
                      ]}
                    >
                      <Text style={[styles.optionText, { color: palette.text }]}>
                        {opt.label}
                      </Text>
                      {opt.cycles === 5 ? (
                        <Text
                          style={[
                            styles.recommendedTag,
                            { color: palette.secondary },
                          ]}
                        >
                          Commonly recommended
                        </Text>
                      ) : null}
                    </Pressable>
                  );
                })}
              </View>
            </View>
          ) : null}
        </ScrollView>

        <View style={styles.footer}>
          {step > 0 ? (
            <Pressable
              onPress={() => setStep((s) => s - 1)}
              style={[
                styles.secondaryBtn,
                {
                  borderColor: palette.border,
                  backgroundColor: palette.surface,
                },
              ]}
            >
              <Text style={[styles.secondaryBtnText, { color: palette.text }]}>
                Back
              </Text>
            </Pressable>
          ) : (
            <View style={styles.spacer} />
          )}

          <Pressable
            onPress={() => {
              if (step < STEPS.length - 1) {
                setStep((s) => s + 1);
              } else {
                handleFinish();
              }
            }}
            style={[styles.primaryBtn, { backgroundColor: palette.primary }]}
          >
            <Text style={styles.primaryBtnText}>
              {step < STEPS.length - 1 ? 'Continue' : 'Get Started'}
            </Text>
          </Pressable>
        </View>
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
    paddingHorizontal: 24,
    paddingTop: 16,
  },
  dots: {
    flexDirection: 'row',
    gap: 6,
    alignItems: 'center',
  },
  dot: {
    height: 8,
    borderRadius: 4,
  },
  skipText: {
    fontSize: 15,
    fontWeight: '600',
  },
  content: {
    flexGrow: 1,
    paddingHorizontal: 24,
    paddingTop: 32,
    alignItems: 'center',
  },
  iconCircle: {
    width: 84,
    height: 84,
    borderRadius: 42,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 24,
  },
  emoji: {
    fontSize: 38,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
    textAlign: 'center',
    marginBottom: 12,
  },
  subtitle: {
    fontSize: 15,
    lineHeight: 22,
    textAlign: 'center',
    maxWidth: 320,
    marginBottom: 28,
  },
  section: {
    width: '100%',
    alignItems: 'center',
    marginTop: 8,
  },
  sectionLabel: {
    fontSize: 13,
    fontWeight: '600',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
    marginBottom: 14,
  },
  chipRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 10,
    justifyContent: 'center',
  },
  chip: {
    paddingHorizontal: 18,
    paddingVertical: 12,
    borderRadius: 16,
    borderWidth: 1,
  },
  chipText: {
    fontSize: 15,
    fontWeight: '700',
  },
  optionList: {
    width: '100%',
    gap: 12,
  },
  optionCard: {
    padding: 18,
    borderRadius: 18,
    borderWidth: 1,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  optionText: {
    fontSize: 16,
    fontWeight: '600',
  },
  recommendedTag: {
    fontSize: 12,
    fontWeight: '700',
  },
  footer: {
    flexDirection: 'row',
    paddingHorizontal: 24,
    paddingBottom: 24,
    paddingTop: 12,
    gap: 12,
  },
  spacer: { flex: 1 },
  secondaryBtn: {
    flex: 1,
    height: 54,
    borderRadius: 18,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  secondaryBtnText: {
    fontSize: 16,
    fontWeight: '600',
  },
  primaryBtn: {
    flex: 2,
    height: 54,
    borderRadius: 18,
    alignItems: 'center',
    justifyContent: 'center',
  },
  primaryBtnText: {
    color: '#101426',
    fontSize: 16,
    fontWeight: '700',
  },
});

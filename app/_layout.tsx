import { Stack, useRouter, useSegments } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import React, { useEffect } from 'react';
import { AppProvider, useApp } from '../src/context/AppContext';

function RootNavigator() {
  const { isReady, preferences } = useApp();
  const router = useRouter();
  const segments = useSegments();

  useEffect(() => {
    if (!isReady) return;
    const inOnboarding = segments[0] === 'onboarding';
    if (!preferences.hasCompletedOnboarding && !inOnboarding) {
      router.replace('/onboarding');
    } else if (preferences.hasCompletedOnboarding && inOnboarding) {
      router.replace('/(tabs)');
    }
  }, [isReady, preferences.hasCompletedOnboarding, segments, router]);

  return (
    <>
      <StatusBar style={preferences.theme === 'dark' ? 'light' : 'dark'} />
      <Stack screenOptions={{ headerShown: false }}>
        <Stack.Screen name="(tabs)" />
        <Stack.Screen name="onboarding" options={{ gestureEnabled: false }} />
        <Stack.Screen
          name="modal"
          options={{ presentation: 'modal', title: 'Alarm Editor' }}
        />
      </Stack>
    </>
  );
}

export default function RootLayout() {
  return (
    <AppProvider>
      <RootNavigator />
    </AppProvider>
  );
}

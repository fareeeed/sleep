import { SleepCycleOption, TimeFormat } from '../types/sleep';

export const CYCLE_COUNT_OPTIONS = [3, 4, 5, 6] as const;

export function padZero(value: number): string {
  return value.toString().padStart(2, '0');
}

export function formatTime(date: Date, format: TimeFormat = '24h'): string {
  const hours = date.getHours();
  const minutes = date.getMinutes();

  if (format === '24h') {
    return `${padZero(hours)}:${padZero(minutes)}`;
  }

  const period = hours >= 12 ? 'PM' : 'AM';
  const displayHour = hours % 12 === 0 ? 12 : hours % 12;
  return `${displayHour}:${padZero(minutes)} ${period}`;
}

export function formatMinutesAsTime(
  totalMinutes: number,
  format: TimeFormat = '24h'
): string {
  const normalized = ((totalMinutes % 1440) + 1440) % 1440;
  const hours = Math.floor(normalized / 60);
  const minutes = normalized % 60;
  const date = new Date();
  date.setHours(hours, minutes, 0, 0);
  return formatTime(date, format);
}

export function formatDuration(totalMinutes: number): string {
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  if (minutes === 0) {
    return `${hours}h`;
  }
  return `${hours}h ${minutes}m`;
}

export function getGreeting(now: Date = new Date()): string {
  const hour = now.getHours();
  if (hour < 5) return 'Rest well tonight';
  if (hour < 12) return 'Good morning';
  if (hour < 17) return 'Good afternoon';
  if (hour < 21) return 'Good evening';
  return 'Wind down for sleep';
}

export function getCycleRecommendation(cycles: number): {
  isRecommended: boolean;
  recommendation: string;
  stageSummary: string;
} {
  switch (cycles) {
    case 3:
      return {
        isRecommended: false,
        recommendation:
          'Short rest estimate. Useful for a brief recovery night, though most adults need more.',
        stageSummary: '3 estimated cycles (~4.5h)',
      };
    case 4:
      return {
        isRecommended: false,
        recommendation:
          'Moderate rest estimate. May work for shorter nights, but can leave you slightly tired.',
        stageSummary: '4 estimated cycles (~6h)',
      };
    case 5:
      return {
        isRecommended: true,
        recommendation:
          'Balanced estimate for many adults (~7.5h). Individual sleep needs vary.',
        stageSummary: '5 estimated cycles (~7.5h)',
      };
    case 6:
      return {
        isRecommended: false,
        recommendation:
          'Extended rest estimate (~9h). Helpful when catching up or if you naturally need more sleep.',
        stageSummary: '6 estimated cycles (~9h)',
      };
    default:
      return {
        isRecommended: cycles === 5,
        recommendation: 'Estimated sleep duration based on ~90-minute cycles.',
        stageSummary: `${cycles} estimated cycles`,
      };
  }
}

/**
 * Mode 1: "When should I wake up?"
 * Given planned bedtime, adds sleep latency to find estimated sleep start,
 * then adds 3, 4, 5, and 6 cycles (default 90m each).
 */
export function calculateWakeUpTimes(
  bedtime: Date,
  latencyMinutes: number = 15,
  cycleMinutes: number = 90
): SleepCycleOption[] {
  const sleepStartTime = new Date(bedtime.getTime() + latencyMinutes * 60_000);

  return CYCLE_COUNT_OPTIONS.map((cycles) => {
    const totalSleepMinutes = cycles * cycleMinutes;
    const wakeTime = new Date(
      sleepStartTime.getTime() + totalSleepMinutes * 60_000
    );
    const meta = getCycleRecommendation(cycles);

    return {
      cycles,
      targetTime: wakeTime,
      sleepStartTime,
      bedtime: new Date(bedtime.getTime()),
      wakeTime,
      totalSleepMinutes,
      isRecommended: meta.isRecommended,
      recommendation: meta.recommendation,
      stageSummary: meta.stageSummary,
    };
  });
}

/**
 * Mode 2: "When should I sleep?"
 * Given desired wake-up time, subtracts 3, 4, 5, and 6 cycles (default 90m each)
 * and subtracts sleep latency to find recommended bedtime.
 */
export function calculateBedtimes(
  wakeTime: Date,
  latencyMinutes: number = 15,
  cycleMinutes: number = 90
): SleepCycleOption[] {
  return CYCLE_COUNT_OPTIONS.map((cycles) => {
    const totalSleepMinutes = cycles * cycleMinutes;
    const sleepStartTime = new Date(
      wakeTime.getTime() - totalSleepMinutes * 60_000
    );
    const bedtime = new Date(
      sleepStartTime.getTime() - latencyMinutes * 60_000
    );
    const meta = getCycleRecommendation(cycles);

    return {
      cycles,
      targetTime: bedtime,
      sleepStartTime,
      bedtime,
      wakeTime: new Date(wakeTime.getTime()),
      totalSleepMinutes,
      isRecommended: meta.isRecommended,
      recommendation: meta.recommendation,
      stageSummary: meta.stageSummary,
    };
  });
}

/**
 * Returns the next occurrence Date for a given hour/minute.
 * If the time today has already passed, schedules for tomorrow.
 */
export function getNextOccurrence(
  hour: number,
  minute: number,
  from: Date = new Date()
): Date {
  const candidate = new Date(from.getTime());
  candidate.setHours(hour, minute, 0, 0);
  if (candidate.getTime() <= from.getTime()) {
    candidate.setDate(candidate.getDate() + 1);
  }
  return candidate;
}

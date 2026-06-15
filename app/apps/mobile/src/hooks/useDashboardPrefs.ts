import AsyncStorage from "@react-native-async-storage/async-storage";
import { useEffect, useState, useCallback } from "react";

const STORAGE_KEY = "consentra.dashboardPrefs.v1";

export interface DashboardPrefs {
  showOverview: boolean;
  showTodayActivities: boolean;
  showStreaks: boolean;
  showTodayEvents: boolean;
}

export const DEFAULT_PREFS: DashboardPrefs = {
  showOverview: true,
  showTodayActivities: true,
  showStreaks: true,
  showTodayEvents: true,
};

export const SECTION_META: { key: keyof DashboardPrefs; label: string; description: string }[] = [
  { key: "showOverview", label: "Today's Overview", description: "Completion, streak, focus stats" },
  { key: "showTodayActivities", label: "Today's Activities", description: "Your activities to complete" },
  { key: "showStreaks", label: "Active Streaks", description: "Your current streaks" },
  { key: "showTodayEvents", label: "Today's Events", description: "Events from your calendar" },
];

// Shared in-memory store so every screen using the hook stays in sync.
let currentPrefs: DashboardPrefs = { ...DEFAULT_PREFS };
let hydrated = false;
const listeners = new Set<(p: DashboardPrefs) => void>();

function emit() {
  for (const l of listeners) l(currentPrefs);
}

async function hydrate() {
  try {
    const raw = await AsyncStorage.getItem(STORAGE_KEY);
    if (raw) {
      currentPrefs = { ...DEFAULT_PREFS, ...JSON.parse(raw) };
    }
  } catch {
    // keep defaults
  } finally {
    hydrated = true;
    emit();
  }
}

export function useDashboardPrefs() {
  const [prefs, setPrefs] = useState<DashboardPrefs>(currentPrefs);
  const [loaded, setLoaded] = useState(hydrated);

  useEffect(() => {
    const listener = (p: DashboardPrefs) => {
      setPrefs({ ...p });
      setLoaded(true);
    };
    listeners.add(listener);

    if (!hydrated) {
      hydrate();
    } else {
      listener(currentPrefs);
    }

    return () => {
      listeners.delete(listener);
    };
  }, []);

  const toggle = useCallback((key: keyof DashboardPrefs) => {
    currentPrefs = { ...currentPrefs, [key]: !currentPrefs[key] };
    AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(currentPrefs)).catch(() => {});
    emit();
  }, []);

  return { prefs, loaded, toggle };
}

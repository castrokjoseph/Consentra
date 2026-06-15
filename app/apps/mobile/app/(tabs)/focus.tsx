import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "expo-router";
import { useEffect, useRef, useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  ScrollView,
  Alert,
  StyleSheet,
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { api } from "@/services/api";
import { syncReminderNotifications } from "@/services/notifications";

const POMODORO_MINUTES = 25;
const SHORT_BREAK = 5;

export default function Focus() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);

  const [secondsLeft, setSecondsLeft] = useState(POMODORO_MINUTES * 60);
  const [isRunning, setIsRunning] = useState(false);
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [mode, setMode] = useState<"focus" | "break">("focus");

  const { data: activeSession } = useQuery({
    queryKey: ["activeSession"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.sessions.getActive(token!);
      return response.data.data ?? null;
    },
  });

  useEffect(() => {
    if (activeSession?.id) {
      setSessionId(activeSession.id);
      setIsRunning(true);
    }
  }, [activeSession]);

  useEffect(() => {
    if (isRunning) {
      intervalRef.current = setInterval(() => {
        setSecondsLeft((s) => {
          if (s <= 1) {
            clearInterval(intervalRef.current!);
            setIsRunning(false);
            return 0;
          }
          return s - 1;
        });
      }, 1000);
    }
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
    };
  }, [isRunning]);

  const startMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      const response = await api.sessions.start(token!, {
        sessionType: mode === "focus" ? "pomodoro" : "break",
        plannedDurationMinutes: mode === "focus" ? POMODORO_MINUTES : SHORT_BREAK,
      });
      return response.data.data;
    },
    onSuccess: (session) => {
      setSessionId(session.id);
      setSecondsLeft((mode === "focus" ? POMODORO_MINUTES : SHORT_BREAK) * 60);
      setIsRunning(true);
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Could not start session");
    },
  });

  const completeMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      if (!sessionId) return;
      return api.sessions.complete(token!, sessionId);
    },
    onSuccess: () => {
      setSessionId(null);
      setIsRunning(false);
      setSecondsLeft(mode === "focus" ? POMODORO_MINUTES * 60 : SHORT_BREAK * 60);
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      queryClient.invalidateQueries({ queryKey: ["analytics"] });
      queryClient.invalidateQueries({ queryKey: ["activeSession"] });
      Alert.alert("Session Complete!", "Great focus work.");
    },
  });

  const cancelMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      if (!sessionId) return;
      return api.sessions.cancel(token!, sessionId);
    },
    onSuccess: () => {
      setSessionId(null);
      setIsRunning(false);
      setSecondsLeft(POMODORO_MINUTES * 60);
      queryClient.invalidateQueries({ queryKey: ["activeSession"] });
    },
  });

  const { data: reminders } = useQuery({
    queryKey: ["reminders"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.reminders.list(token!);
      return response.data.data ?? [];
    },
  });

  useEffect(() => {
    if (reminders) {
      syncReminderNotifications(reminders);
    }
  }, [reminders]);

  const createWellnessReminder = useMutation({
    mutationFn: async ({ type, title }: { type: string; title: string }) => {
      const token = await getToken();
      return api.reminders.create(token!, {
        title,
        reminderType: type,
        scheduledTime: "09:00:00",
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["reminders"] });
      Alert.alert("Reminder added", "Find it under Active Reminders below.");
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Could not add reminder");
    },
  });

  const formatTime = (total: number) => {
    const m = Math.floor(total / 60);
    const s = total % 60;
    return `${m.toString().padStart(2, "0")}:${s.toString().padStart(2, "0")}`;
  };

  const handleStart = () => {
    if (sessionId) return;
    startMutation.mutate();
  };

  const handleStop = () => {
    if (sessionId) {
      completeMutation.mutate();
    } else {
      setIsRunning(false);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>Focus Mode</Text>
        <Text style={styles.subtitle}>Pomodoro & wellness reminders</Text>
      </View>

      <View style={styles.timerCard}>
        <View style={styles.modeRow}>
          {(["focus", "break"] as const).map((m) => (
            <TouchableOpacity
              key={m}
              style={[styles.modeChip, mode === m && styles.modeChipActive]}
              onPress={() => {
                if (!isRunning) {
                  setMode(m);
                  setSecondsLeft((m === "focus" ? POMODORO_MINUTES : SHORT_BREAK) * 60);
                }
              }}
            >
              <Text style={[styles.modeText, mode === m && styles.modeTextActive]}>
                {m === "focus" ? "Focus" : "Break"}
              </Text>
            </TouchableOpacity>
          ))}
        </View>

        <Text style={styles.timer}>{formatTime(secondsLeft)}</Text>
        <Text style={styles.timerLabel}>
          {mode === "focus" ? `${POMODORO_MINUTES} min Pomodoro` : `${SHORT_BREAK} min break`}
        </Text>

        <View style={styles.timerActions}>
          {!isRunning && !sessionId ? (
            <TouchableOpacity style={styles.startBtn} onPress={handleStart} disabled={startMutation.isPending}>
              {startMutation.isPending ? (
                <ActivityIndicator color="#fff" />
              ) : (
                <Text style={styles.startBtnText}>Start Session</Text>
              )}
            </TouchableOpacity>
          ) : (
            <>
              <TouchableOpacity style={styles.startBtn} onPress={handleStop}>
                <Text style={styles.startBtnText}>Complete</Text>
              </TouchableOpacity>
              {sessionId && (
                <TouchableOpacity style={styles.cancelBtn} onPress={() => cancelMutation.mutate()}>
                  <Text style={styles.cancelBtnText}>Cancel</Text>
                </TouchableOpacity>
              )}
            </>
          )}
        </View>
      </View>

      <ScrollView style={styles.wellnessSection}>
        <Text style={styles.sectionTitle}>Wellness Quick Setup</Text>
        <View style={styles.wellnessGrid}>
          {[
            { type: "hydration", title: "Drink Water", icon: "water" as const, color: "#3B82F6" },
            { type: "stretch", title: "Stretch Break", icon: "body" as const, color: "#10B981" },
            { type: "break", title: "Take a Break", icon: "cafe" as const, color: "#F59E0B" },
          ].map((item) => (
            <TouchableOpacity
              key={item.type}
              style={styles.wellnessCard}
              onPress={() => createWellnessReminder.mutate({ type: item.type, title: item.title })}
            >
              <Ionicons name={item.icon} size={28} color={item.color} />
              <Text style={styles.wellnessTitle}>{item.title}</Text>
              <Text style={styles.wellnessHint}>Add reminder</Text>
            </TouchableOpacity>
          ))}
        </View>

        <View style={styles.remindersHeader}>
          <Text style={styles.sectionTitle}>Active Reminders</Text>
          <TouchableOpacity onPress={() => router.push("/reminders")}>
            <Text style={styles.manageLink}>Manage</Text>
          </TouchableOpacity>
        </View>
        {(reminders || []).length > 0 ? (
          reminders!.map((r: any) => (
            <View key={r.id} style={styles.reminderRow}>
              <Ionicons name="notifications" size={20} color="#6366F1" />
              <View style={styles.reminderInfo}>
                <Text style={styles.reminderTitle}>{r.title}</Text>
                <Text style={styles.reminderType}>{r.reminderType}</Text>
              </View>
            </View>
          ))
        ) : (
          <Text style={styles.emptyText}>No reminders yet. Tap a wellness card above.</Text>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#0F172A" },
  header: { padding: 16 },
  title: { color: "#F1F5F9", fontSize: 24, fontWeight: "bold" },
  subtitle: { color: "#64748B", marginTop: 4 },
  timerCard: {
    backgroundColor: "#1E293B",
    margin: 16,
    borderRadius: 24,
    padding: 32,
    alignItems: "center",
  },
  modeRow: { flexDirection: "row", gap: 8, marginBottom: 24 },
  modeChip: { paddingHorizontal: 16, paddingVertical: 8, borderRadius: 20, backgroundColor: "#0F172A" },
  modeChipActive: { backgroundColor: "#6366F1" },
  modeText: { color: "#64748B" },
  modeTextActive: { color: "#fff", fontWeight: "600" },
  timer: { color: "#F1F5F9", fontSize: 64, fontWeight: "200", fontVariant: ["tabular-nums"] },
  timerLabel: { color: "#64748B", marginTop: 8 },
  timerActions: { flexDirection: "row", gap: 12, marginTop: 32 },
  startBtn: { backgroundColor: "#6366F1", paddingHorizontal: 32, paddingVertical: 14, borderRadius: 12 },
  startBtnText: { color: "#fff", fontWeight: "600", fontSize: 16 },
  cancelBtn: { paddingHorizontal: 24, paddingVertical: 14, borderRadius: 12, borderWidth: 1, borderColor: "#334155" },
  cancelBtnText: { color: "#94A3B8" },
  wellnessSection: { paddingHorizontal: 16 },
  sectionTitle: { color: "#F1F5F9", fontSize: 18, fontWeight: "600", marginBottom: 12, marginTop: 8 },
  remindersHeader: { flexDirection: "row", alignItems: "center", justifyContent: "space-between", marginTop: 8 },
  manageLink: { color: "#6366F1", fontSize: 14, fontWeight: "500" },
  wellnessGrid: { flexDirection: "row", gap: 12, marginBottom: 24 },
  wellnessCard: {
    flex: 1,
    backgroundColor: "#1E293B",
    borderRadius: 16,
    padding: 16,
    alignItems: "center",
  },
  wellnessTitle: { color: "#F1F5F9", fontSize: 12, fontWeight: "600", marginTop: 8, textAlign: "center" },
  wellnessHint: { color: "#64748B", fontSize: 10, marginTop: 4 },
  reminderRow: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: "#1E293B",
    borderRadius: 12,
    padding: 14,
    marginBottom: 8,
    gap: 12,
  },
  reminderInfo: { flex: 1 },
  reminderTitle: { color: "#F1F5F9", fontWeight: "500" },
  reminderType: { color: "#64748B", fontSize: 12, textTransform: "capitalize" },
  emptyText: { color: "#64748B", textAlign: "center", paddingVertical: 16 },
});

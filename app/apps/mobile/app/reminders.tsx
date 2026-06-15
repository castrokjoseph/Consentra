import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ScrollView,
  Switch,
  Alert,
  Platform,
  StyleSheet,
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { useRouter } from "expo-router";
import DateTimePicker, { DateTimePickerEvent } from "@react-native-community/datetimepicker";
import { api } from "@/services/api";
import { syncReminderNotifications } from "@/services/notifications";

export default function Reminders() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();

  const [showForm, setShowForm] = useState(false);
  const [title, setTitle] = useState("");
  const [time, setTime] = useState(() => {
    const d = new Date();
    d.setMinutes(d.getMinutes() + 2);
    return d;
  });
  const [showPicker, setShowPicker] = useState(Platform.OS === "ios");

  const { data: reminders, isLoading } = useQuery({
    queryKey: ["reminders"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.reminders.list(token!);
      return response.data.data ?? [];
    },
  });

  // Keep local notifications in sync with the reminder list.
  useEffect(() => {
    if (reminders) {
      syncReminderNotifications(reminders);
    }
  }, [reminders]);

  const createMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      const scheduledTime = `${String(time.getHours()).padStart(2, "0")}:${String(time.getMinutes()).padStart(2, "0")}:00`;
      return api.reminders.create(token!, {
        title: title.trim(),
        reminderType: "recurring",
        scheduledTime,
      });
    },
    onSuccess: () => {
      setTitle("");
      setShowForm(false);
      queryClient.invalidateQueries({ queryKey: ["reminders"] });
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Could not create reminder");
    },
  });

  const onTimeChange = (event: DateTimePickerEvent, selected?: Date) => {
    if (Platform.OS === "android") {
      setShowPicker(false);
    }
    if (event.type === "set" && selected) {
      setTime(selected);
    }
  };

  const toggleMutation = useMutation({
    mutationFn: async ({ id, isActive }: { id: string; isActive: boolean }) => {
      const token = await getToken();
      return api.reminders.update(token!, id, { isActive });
    },
    onSettled: () => queryClient.invalidateQueries({ queryKey: ["reminders"] }),
    onError: (err: any) => {
      // 404 means it's already gone — just refresh silently.
      if (err.response?.status !== 404) {
        Alert.alert("Error", err.response?.data?.message || "Could not update reminder");
      }
    },
  });

  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      const token = await getToken();
      return api.reminders.delete(token!, id);
    },
    onSettled: () => queryClient.invalidateQueries({ queryKey: ["reminders"] }),
    onError: (err: any) => {
      if (err.response?.status !== 404) {
        Alert.alert("Error", err.response?.data?.message || "Could not delete reminder");
      }
    },
  });

  const formatTime = (t?: string | null) => {
    if (!t) return "Any time";
    const [h, m] = t.split(":");
    const hr = parseInt(h, 10);
    const period = hr >= 12 ? "PM" : "AM";
    const displayHr = hr % 12 === 0 ? 12 : hr % 12;
    return `${displayHr}:${m} ${period}`;
  };

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={24} color="#F1F5F9" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Reminders</Text>
        <View style={{ flexDirection: "row", gap: 16, alignItems: "center" }}>
          <TouchableOpacity onPress={() => router.push("/calendar")}>
            <Ionicons name="calendar-outline" size={24} color="#6366F1" />
          </TouchableOpacity>
          <TouchableOpacity onPress={() => setShowForm((v) => !v)}>
            <Ionicons name={showForm ? "close" : "add-circle"} size={26} color="#6366F1" />
          </TouchableOpacity>
        </View>
      </View>

      <ScrollView style={styles.content}>
        {showForm && (
          <View style={styles.formCard}>
            <Text style={styles.label}>Title</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. Drink water"
              placeholderTextColor="#64748B"
              value={title}
              onChangeText={setTitle}
            />

            <Text style={styles.label}>Time</Text>
            {Platform.OS === "android" && (
              <TouchableOpacity style={styles.timeButton} onPress={() => setShowPicker(true)}>
                <Ionicons name="time-outline" size={20} color="#6366F1" />
                <Text style={styles.timeButtonText}>
                  {time.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                </Text>
              </TouchableOpacity>
            )}
            {showPicker && (
              <View style={styles.pickerWrap}>
                <DateTimePicker
                  value={time}
                  mode="time"
                  is24Hour={false}
                  display={Platform.OS === "ios" ? "spinner" : "default"}
                  onChange={onTimeChange}
                  themeVariant="dark"
                />
              </View>
            )}

            <TouchableOpacity
              style={styles.saveBtn}
              onPress={() => title.trim() ? createMutation.mutate() : Alert.alert("Error", "Enter a title")}
              disabled={createMutation.isPending}
            >
              {createMutation.isPending ? (
                <ActivityIndicator color="#fff" />
              ) : (
                <Text style={styles.saveBtnText}>Add Reminder</Text>
              )}
            </TouchableOpacity>
          </View>
        )}

        {isLoading ? (
          <ActivityIndicator color="#6366F1" style={{ marginTop: 40 }} />
        ) : (reminders || []).length > 0 ? (
          reminders!.map((r: any) => (
            <View key={r.id} style={styles.reminderCard}>
              <View style={styles.reminderIcon}>
                <Ionicons name="notifications" size={20} color="#6366F1" />
              </View>
              <View style={styles.reminderInfo}>
                <Text style={styles.reminderTitle}>{r.title}</Text>
                <Text style={styles.reminderTime}>{formatTime(r.scheduledTime)}</Text>
              </View>
              <Switch
                value={r.isActive ?? true}
                onValueChange={(v) => toggleMutation.mutate({ id: r.id, isActive: v })}
                trackColor={{ false: "#334155", true: "#6366F1" }}
                thumbColor="#fff"
              />
              <TouchableOpacity onPress={() => deleteMutation.mutate(r.id)} style={{ marginLeft: 8 }}>
                <Ionicons name="trash-outline" size={20} color="#EF4444" />
              </TouchableOpacity>
            </View>
          ))
        ) : (
          <View style={styles.empty}>
            <Ionicons name="notifications-off-outline" size={48} color="#475569" />
            <Text style={styles.emptyText}>No reminders yet</Text>
            <Text style={styles.emptyHint}>Tap + to add one</Text>
          </View>
        )}

        <Text style={styles.footnote}>
          Reminders fire as local notifications on this device{Platform.OS === "ios" ? "" : " (allow notifications when prompted)"}.
        </Text>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#0F172A" },
  header: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    padding: 16,
  },
  headerTitle: { color: "#F1F5F9", fontSize: 18, fontWeight: "600" },
  content: { padding: 16 },
  formCard: { backgroundColor: "#1E293B", borderRadius: 16, padding: 16, marginBottom: 20 },
  label: { color: "#94A3B8", fontSize: 14, marginBottom: 8, marginTop: 8 },
  input: { backgroundColor: "#0F172A", borderRadius: 12, padding: 14, color: "#F1F5F9", fontSize: 16 },
  timeButton: {
    flexDirection: "row",
    alignItems: "center",
    gap: 8,
    backgroundColor: "#0F172A",
    borderRadius: 12,
    padding: 14,
  },
  timeButtonText: { color: "#F1F5F9", fontSize: 16 },
  pickerWrap: { backgroundColor: "#0F172A", borderRadius: 12, marginTop: 8, overflow: "hidden" },
  saveBtn: { backgroundColor: "#6366F1", borderRadius: 12, padding: 14, alignItems: "center", marginTop: 16 },
  saveBtnText: { color: "#fff", fontWeight: "600", fontSize: 16 },
  reminderCard: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: "#1E293B",
    borderRadius: 12,
    padding: 14,
    marginBottom: 8,
  },
  reminderIcon: {
    width: 40,
    height: 40,
    borderRadius: 20,
    backgroundColor: "#6366F120",
    alignItems: "center",
    justifyContent: "center",
    marginRight: 12,
  },
  reminderInfo: { flex: 1 },
  reminderTitle: { color: "#F1F5F9", fontWeight: "500", fontSize: 15 },
  reminderTime: { color: "#64748B", fontSize: 13, marginTop: 2 },
  empty: { alignItems: "center", paddingVertical: 48 },
  emptyText: { color: "#F1F5F9", fontSize: 16, marginTop: 12 },
  emptyHint: { color: "#64748B", fontSize: 13, marginTop: 4 },
  footnote: { color: "#475569", fontSize: 12, textAlign: "center", marginTop: 24, marginBottom: 40, paddingHorizontal: 16 },
});

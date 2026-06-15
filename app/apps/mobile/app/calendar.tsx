import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "expo-router";
import { useMemo, useState } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ScrollView,
  ActivityIndicator,
  Alert,
  StyleSheet,
  Dimensions,
  Platform,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import DateTimePicker, { DateTimePickerEvent } from "@react-native-community/datetimepicker";
import { api } from "@/services/api";
import { fetchEventsInRange, createDeviceEvent, DeviceEvent } from "@/services/calendar";

const WEEKDAYS = ["S", "M", "T", "W", "T", "F", "S"];
const { width } = Dimensions.get("window");
const CELL = Math.floor((width - 32) / 7);

function toDayKey(d: Date) {
  return `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`;
}

export default function CalendarScreen() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();

  const today = new Date();
  const [viewDate, setViewDate] = useState(new Date(today.getFullYear(), today.getMonth(), 1));
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [showForm, setShowForm] = useState(false);
  const [eventTitle, setEventTitle] = useState("");
  const [eventTime, setEventTime] = useState(() => {
    const d = new Date();
    d.setHours(d.getHours() + 1, 0, 0, 0);
    return d;
  });
  const [showPicker, setShowPicker] = useState(Platform.OS === "ios");

  const monthStart = new Date(viewDate.getFullYear(), viewDate.getMonth(), 1);
  const monthEnd = new Date(viewDate.getFullYear(), viewDate.getMonth() + 1, 0, 23, 59, 59);

  const { data: events, isLoading, error, refetch } = useQuery({
    queryKey: ["calendarEvents", viewDate.getFullYear(), viewDate.getMonth()],
    queryFn: () => fetchEventsInRange(monthStart, monthEnd),
    retry: false,
  });

  // Map of dayKey -> events that day
  const eventsByDay = useMemo(() => {
    const map: Record<string, DeviceEvent[]> = {};
    for (const e of events || []) {
      const key = toDayKey(new Date(e.startDate));
      (map[key] ||= []).push(e);
    }
    return map;
  }, [events]);

  const selectedEvents = eventsByDay[toDayKey(selectedDate)] || [];

  const addEvent = useMutation({
    mutationFn: async () => {
      const start = new Date(selectedDate);
      start.setHours(eventTime.getHours(), eventTime.getMinutes(), 0, 0);
      const end = new Date(start);
      end.setHours(end.getHours() + 1);
      return createDeviceEvent({ title: eventTitle.trim(), startDate: start, endDate: end });
    },
    onSuccess: () => {
      setEventTitle("");
      setShowForm(false);
      queryClient.invalidateQueries({ queryKey: ["calendarEvents"] });
      queryClient.invalidateQueries({ queryKey: ["upcomingEvents"] });
      Alert.alert("Event added", "It now appears in your device calendar.");
    },
    onError: (err: any) => {
      Alert.alert("Error", err.message || "Could not add event");
    },
  });

  const onTimeChange = (event: DateTimePickerEvent, selected?: Date) => {
    if (Platform.OS === "android") setShowPicker(false);
    if (event.type === "set" && selected) setEventTime(selected);
  };

  const createReminder = useMutation({
    mutationFn: async (event: DeviceEvent) => {
      const token = await getToken();
      const start = new Date(event.startDate);
      const scheduledTime = `${String(start.getHours()).padStart(2, "0")}:${String(start.getMinutes()).padStart(2, "0")}:00`;
      return api.reminders.create(token!, {
        title: event.title,
        message: event.location ? `At ${event.location}` : "From your calendar",
        reminderType: "calendar",
        scheduledTime,
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["reminders"] });
      Alert.alert("Reminder created", "Find it under Reminders. It repeats daily at the event time.");
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Could not create reminder");
    },
  });

  // Build calendar grid (leading blanks + days)
  const grid = useMemo(() => {
    const firstDay = new Date(viewDate.getFullYear(), viewDate.getMonth(), 1).getDay();
    const daysInMonth = new Date(viewDate.getFullYear(), viewDate.getMonth() + 1, 0).getDate();
    const cells: (Date | null)[] = [];
    for (let i = 0; i < firstDay; i++) cells.push(null);
    for (let d = 1; d <= daysInMonth; d++) {
      cells.push(new Date(viewDate.getFullYear(), viewDate.getMonth(), d));
    }
    return cells;
  }, [viewDate]);

  const changeMonth = (delta: number) => {
    setViewDate(new Date(viewDate.getFullYear(), viewDate.getMonth() + delta, 1));
  };

  const isSameDay = (a: Date, b: Date) =>
    a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();

  const monthLabel = viewDate.toLocaleDateString([], { month: "long", year: "numeric" });

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={24} color="#F1F5F9" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Calendar</Text>
        <View style={{ flexDirection: "row", gap: 16, alignItems: "center" }}>
          <TouchableOpacity onPress={() => refetch()}>
            <Ionicons name="refresh" size={22} color="#6366F1" />
          </TouchableOpacity>
          <TouchableOpacity onPress={() => setShowForm((v) => !v)}>
            <Ionicons name={showForm ? "close" : "add-circle"} size={24} color="#6366F1" />
          </TouchableOpacity>
        </View>
      </View>

      <ScrollView style={styles.content}>
        {/* Month navigation */}
        <View style={styles.monthNav}>
          <TouchableOpacity onPress={() => changeMonth(-1)} style={styles.navBtn}>
            <Ionicons name="chevron-back" size={22} color="#94A3B8" />
          </TouchableOpacity>
          <Text style={styles.monthLabel}>{monthLabel}</Text>
          <TouchableOpacity onPress={() => changeMonth(1)} style={styles.navBtn}>
            <Ionicons name="chevron-forward" size={22} color="#94A3B8" />
          </TouchableOpacity>
        </View>

        {/* Weekday row */}
        <View style={styles.weekRow}>
          {WEEKDAYS.map((d, i) => (
            <View key={i} style={[styles.cell, { width: CELL }]}>
              <Text style={styles.weekday}>{d}</Text>
            </View>
          ))}
        </View>

        {/* Day grid */}
        <View style={styles.grid}>
          {grid.map((date, i) => {
            if (!date) return <View key={i} style={[styles.cell, { width: CELL, height: CELL }]} />;
            const hasEvents = !!eventsByDay[toDayKey(date)];
            const selected = isSameDay(date, selectedDate);
            const isToday = isSameDay(date, today);
            return (
              <TouchableOpacity
                key={i}
                style={[styles.cell, { width: CELL, height: CELL }]}
                onPress={() => setSelectedDate(date)}
              >
                <View style={[styles.dayCircle, selected && styles.daySelected, isToday && !selected && styles.dayToday]}>
                  <Text style={[styles.dayText, selected && styles.dayTextSelected]}>{date.getDate()}</Text>
                </View>
                {hasEvents && <View style={[styles.eventDot, selected && styles.eventDotSelected]} />}
              </TouchableOpacity>
            );
          })}
        </View>

        {isLoading && <ActivityIndicator color="#6366F1" style={{ marginVertical: 20 }} />}

        {error && (
          <View style={styles.permissionBox}>
            <Ionicons name="calendar-outline" size={32} color="#475569" />
            <Text style={styles.permissionText}>Calendar access needed to show events</Text>
            <TouchableOpacity style={styles.retryBtn} onPress={() => refetch()}>
              <Text style={styles.retryText}>Grant Access</Text>
            </TouchableOpacity>
          </View>
        )}

        {/* Add event form */}
        {showForm && (
          <View style={styles.formCard}>
            <Text style={styles.formTitle}>
              Add event on {selectedDate.toLocaleDateString([], { month: "short", day: "numeric" })}
            </Text>
            <TextInput
              style={styles.input}
              placeholder="Event title"
              placeholderTextColor="#64748B"
              value={eventTitle}
              onChangeText={setEventTitle}
            />
            {Platform.OS === "android" && (
              <TouchableOpacity style={styles.timeButton} onPress={() => setShowPicker(true)}>
                <Ionicons name="time-outline" size={20} color="#6366F1" />
                <Text style={styles.timeButtonText}>
                  {eventTime.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                </Text>
              </TouchableOpacity>
            )}
            {showPicker && (
              <View style={styles.pickerWrap}>
                <DateTimePicker
                  value={eventTime}
                  mode="time"
                  display={Platform.OS === "ios" ? "spinner" : "default"}
                  onChange={onTimeChange}
                  themeVariant="dark"
                />
              </View>
            )}
            <TouchableOpacity
              style={styles.saveBtn}
              onPress={() => eventTitle.trim() ? addEvent.mutate() : Alert.alert("Error", "Enter a title")}
              disabled={addEvent.isPending}
            >
              {addEvent.isPending ? (
                <ActivityIndicator color="#fff" />
              ) : (
                <Text style={styles.saveBtnText}>Add to Calendar</Text>
              )}
            </TouchableOpacity>
          </View>
        )}

        {/* Selected day events */}
        <View style={styles.selectedSection}>
          <Text style={styles.selectedLabel}>
            {selectedDate.toLocaleDateString([], { weekday: "long", month: "long", day: "numeric" })}
          </Text>

          {selectedEvents.length > 0 ? (
            selectedEvents.map((event) => (
              <View key={event.id} style={styles.eventCard}>
                <View style={styles.eventTimeCol}>
                  <Text style={styles.eventTime}>
                    {event.allDay
                      ? "All day"
                      : new Date(event.startDate).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                  </Text>
                </View>
                <View style={styles.eventInfo}>
                  <Text style={styles.eventTitle} numberOfLines={1}>{event.title}</Text>
                  {event.location ? (
                    <Text style={styles.eventLocation} numberOfLines={1}>{event.location}</Text>
                  ) : null}
                </View>
                <TouchableOpacity
                  style={styles.addBtn}
                  onPress={() => createReminder.mutate(event)}
                  disabled={createReminder.isPending}
                >
                  <Ionicons name="notifications-outline" size={18} color="#6366F1" />
                </TouchableOpacity>
              </View>
            ))
          ) : (
            <View style={styles.noEvents}>
              <Text style={styles.noEventsText}>No events on this day</Text>
            </View>
          )}
        </View>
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
  content: { paddingHorizontal: 16 },
  monthNav: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    marginVertical: 12,
  },
  navBtn: { padding: 8 },
  monthLabel: { color: "#F1F5F9", fontSize: 18, fontWeight: "600" },
  weekRow: { flexDirection: "row" },
  weekday: { color: "#64748B", fontSize: 13, fontWeight: "500" },
  grid: { flexDirection: "row", flexWrap: "wrap" },
  cell: { alignItems: "center", justifyContent: "center" },
  dayCircle: {
    width: 36,
    height: 36,
    borderRadius: 18,
    alignItems: "center",
    justifyContent: "center",
  },
  daySelected: { backgroundColor: "#6366F1" },
  dayToday: { borderWidth: 1, borderColor: "#6366F1" },
  dayText: { color: "#E2E8F0", fontSize: 15 },
  dayTextSelected: { color: "#fff", fontWeight: "700" },
  eventDot: { width: 5, height: 5, borderRadius: 2.5, backgroundColor: "#6366F1", marginTop: 2 },
  eventDotSelected: { backgroundColor: "#fff" },
  permissionBox: { alignItems: "center", paddingVertical: 24 },
  permissionText: { color: "#94A3B8", fontSize: 14, marginTop: 8, textAlign: "center" },
  retryBtn: { backgroundColor: "#6366F1", borderRadius: 12, paddingHorizontal: 24, paddingVertical: 10, marginTop: 16 },
  retryText: { color: "#fff", fontWeight: "600" },
  formCard: { backgroundColor: "#1E293B", borderRadius: 16, padding: 16, marginTop: 16 },
  formTitle: { color: "#F1F5F9", fontSize: 15, fontWeight: "600", marginBottom: 12 },
  input: { backgroundColor: "#0F172A", borderRadius: 12, padding: 14, color: "#F1F5F9", fontSize: 16 },
  timeButton: {
    flexDirection: "row",
    alignItems: "center",
    gap: 8,
    backgroundColor: "#0F172A",
    borderRadius: 12,
    padding: 14,
    marginTop: 12,
  },
  timeButtonText: { color: "#F1F5F9", fontSize: 16 },
  pickerWrap: { backgroundColor: "#0F172A", borderRadius: 12, marginTop: 12, overflow: "hidden" },
  saveBtn: { backgroundColor: "#6366F1", borderRadius: 12, padding: 14, alignItems: "center", marginTop: 16 },
  saveBtnText: { color: "#fff", fontWeight: "600", fontSize: 16 },
  selectedSection: { marginTop: 16, marginBottom: 40 },
  selectedLabel: { color: "#F1F5F9", fontSize: 16, fontWeight: "600", marginBottom: 12 },
  eventCard: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: "#1E293B",
    borderRadius: 12,
    padding: 14,
    marginBottom: 8,
  },
  eventTimeCol: { width: 70 },
  eventTime: { color: "#6366F1", fontWeight: "600", fontSize: 13 },
  eventInfo: { flex: 1 },
  eventTitle: { color: "#F1F5F9", fontWeight: "500", fontSize: 15 },
  eventLocation: { color: "#64748B", fontSize: 12, marginTop: 2 },
  addBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: "#6366F120",
    alignItems: "center",
    justifyContent: "center",
  },
  noEvents: { backgroundColor: "#1E293B", borderRadius: 12, padding: 20, alignItems: "center" },
  noEventsText: { color: "#64748B", fontSize: 14 },
});

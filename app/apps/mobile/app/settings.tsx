import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "expo-router";
import {
  View,
  Text,
  TouchableOpacity,
  ScrollView,
  Switch,
  ActivityIndicator,
  StyleSheet,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { api, UpdateSettingsRequest } from "@/services/api";

export default function Settings() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();

  const { data: user, isLoading } = useQuery({
    queryKey: ["currentUser"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.users.me(token!);
      return response.data.data;
    },
  });

  const updateMutation = useMutation({
    mutationFn: async (data: UpdateSettingsRequest) => {
      const token = await getToken();
      return api.users.updateSettings(token!, data);
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["currentUser"] }),
  });

  const settings = user?.settings;

  if (isLoading) {
    return (
      <SafeAreaView style={styles.container}>
        <ActivityIndicator color="#6366F1" style={{ marginTop: 40 }} />
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={24} color="#F1F5F9" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Settings</Text>
        <View style={{ width: 24 }} />
      </View>

      <ScrollView style={styles.content}>
        <Text style={styles.sectionLabel}>Notifications</Text>
        <View style={styles.card}>
          <ToggleRow
            label="Enable Notifications"
            value={settings?.notificationEnabled ?? true}
            onValueChange={(v) => updateMutation.mutate({ notificationEnabled: v })}
          />
          <ToggleRow
            label="Weekly Reports"
            value={settings?.weeklyReportEnabled ?? true}
            onValueChange={(v) => updateMutation.mutate({ weeklyReportEnabled: v })}
          />
        </View>

        <Text style={styles.sectionLabel}>Appearance</Text>
        <View style={styles.card}>
          <View style={styles.row}>
            <Text style={styles.rowLabel}>Theme</Text>
            <View style={styles.themeChips}>
              {["system", "dark", "light"].map((t) => (
                <TouchableOpacity
                  key={t}
                  style={[styles.themeChip, settings?.theme === t && styles.themeChipActive]}
                  onPress={() => updateMutation.mutate({ theme: t })}
                >
                  <Text style={[styles.themeChipText, settings?.theme === t && styles.themeChipTextActive]}>
                    {t}
                  </Text>
                </TouchableOpacity>
              ))}
            </View>
          </View>
        </View>

        <Text style={styles.sectionLabel}>Goals</Text>
        <View style={styles.card}>
          <StepperRow
            label="Daily Focus Goal"
            value={settings?.dailyFocusGoalMinutes ?? 120}
            unit="min"
            step={30}
            min={30}
            onChange={(v) => updateMutation.mutate({ dailyFocusGoalMinutes: v })}
          />
          <StepperRow
            label="Hydration Goal"
            value={settings?.hydrationGoalMl ?? 3000}
            unit="ml"
            step={250}
            min={500}
            onChange={(v) => updateMutation.mutate({ hydrationGoalMl: v })}
          />
        </View>

        <Text style={styles.sectionLabel}>Privacy</Text>
        <View style={styles.card}>
          <ToggleRow
            label="Public Activities by Default"
            value={settings?.publicActivityDefault ?? false}
            onValueChange={(v) => updateMutation.mutate({ publicActivityDefault: v })}
          />
        </View>

        {updateMutation.isPending && (
          <Text style={styles.savingText}>Saving...</Text>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

function ToggleRow({
  label,
  value,
  onValueChange,
}: {
  label: string;
  value: boolean;
  onValueChange: (v: boolean) => void;
}) {
  return (
    <View style={styles.row}>
      <Text style={styles.rowLabel}>{label}</Text>
      <Switch
        value={value}
        onValueChange={onValueChange}
        trackColor={{ false: "#334155", true: "#6366F1" }}
        thumbColor="#fff"
      />
    </View>
  );
}

function StepperRow({
  label,
  value,
  unit,
  step,
  min,
  onChange,
}: {
  label: string;
  value: number;
  unit: string;
  step: number;
  min: number;
  onChange: (v: number) => void;
}) {
  return (
    <View style={styles.row}>
      <Text style={styles.rowLabel}>{label}</Text>
      <View style={styles.stepper}>
        <TouchableOpacity onPress={() => onChange(Math.max(min, value - step))}>
          <Ionicons name="remove-circle" size={28} color="#6366F1" />
        </TouchableOpacity>
        <Text style={styles.stepperValue}>
          {value} {unit}
        </Text>
        <TouchableOpacity onPress={() => onChange(value + step)}>
          <Ionicons name="add-circle" size={28} color="#6366F1" />
        </TouchableOpacity>
      </View>
    </View>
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
  sectionLabel: { color: "#64748B", fontSize: 13, textTransform: "uppercase", marginBottom: 8, marginTop: 16 },
  card: { backgroundColor: "#1E293B", borderRadius: 16, overflow: "hidden" },
  row: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: "#0F172A",
  },
  rowLabel: { color: "#F1F5F9", fontSize: 15, flex: 1 },
  themeChips: { flexDirection: "row", gap: 6 },
  themeChip: { paddingHorizontal: 12, paddingVertical: 6, borderRadius: 16, backgroundColor: "#0F172A" },
  themeChipActive: { backgroundColor: "#6366F1" },
  themeChipText: { color: "#94A3B8", fontSize: 13, textTransform: "capitalize" },
  themeChipTextActive: { color: "#fff" },
  stepper: { flexDirection: "row", alignItems: "center", gap: 12 },
  stepperValue: { color: "#F1F5F9", fontSize: 15, minWidth: 70, textAlign: "center" },
  savingText: { color: "#64748B", textAlign: "center", marginTop: 16 },
});

import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useLocalSearchParams, useRouter } from "expo-router";
import { useState } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ScrollView,
  ActivityIndicator,
  Alert,
  StyleSheet,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { api, apiClient } from "@/services/api";

export default function ActivityDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [newSubTitle, setNewSubTitle] = useState("");
  const [addingSub, setAddingSub] = useState(false);

  const { data: activity, isLoading } = useQuery({
    queryKey: ["activity", id],
    queryFn: async () => {
      const token = await getToken();
      const response = await apiClient.get(`/v1/activities/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      return response.data.data;
    },
    enabled: !!id,
  });

  const { data: subActivities } = useQuery({
    queryKey: ["subActivities", id],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.subActivities.list(token!, id!);
      return response.data.data;
    },
    enabled: !!id,
  });

  const logMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      return apiClient.post(
        `/v1/activities/${id}/log`,
        { completed: true },
        { headers: { Authorization: `Bearer ${token}` } }
      );
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      queryClient.invalidateQueries({ queryKey: ["activities"] });
      queryClient.invalidateQueries({ queryKey: ["activity", id] });
      queryClient.invalidateQueries({ queryKey: ["analytics"] });
      Alert.alert("Logged!", "Activity recorded for today");
      router.back();
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Failed to log activity");
    },
  });

  const deleteMutation = useMutation({
    mutationFn: async () => {
      const token = await getToken();
      return apiClient.delete(`/v1/activities/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["activities"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      router.back();
    },
  });

  const addSubMutation = useMutation({
    mutationFn: async (title: string) => {
      const token = await getToken();
      return api.subActivities.create(token!, id!, { title });
    },
    onSuccess: () => {
      setNewSubTitle("");
      setAddingSub(false);
      queryClient.invalidateQueries({ queryKey: ["subActivities", id] });
    },
    onError: (err: any) => {
      Alert.alert("Error", err.response?.data?.message || "Failed to add");
    },
  });

  const deleteSubMutation = useMutation({
    mutationFn: async (subId: string) => {
      const token = await getToken();
      return api.subActivities.delete(token!, id!, subId);
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["subActivities", id] }),
  });

  if (isLoading) {
    return (
      <SafeAreaView style={styles.container}>
        <ActivityIndicator color="#6366F1" style={{ marginTop: 40 }} />
      </SafeAreaView>
    );
  }

  if (!activity) {
    return (
      <SafeAreaView style={styles.container}>
        <Text style={styles.errorText}>Activity not found</Text>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={24} color="#F1F5F9" />
        </TouchableOpacity>
        <Text style={styles.headerTitle} numberOfLines={1}>{activity.title}</Text>
        <View style={styles.headerActions}>
          <TouchableOpacity onPress={() => router.push(`/activity/edit/${id}`)}>
            <Ionicons name="create-outline" size={22} color="#94A3B8" />
          </TouchableOpacity>
          <TouchableOpacity
            onPress={() =>
              Alert.alert("Delete Activity", "Are you sure?", [
                { text: "Cancel", style: "cancel" },
                { text: "Delete", style: "destructive", onPress: () => deleteMutation.mutate() },
              ])
            }
          >
            <Ionicons name="trash-outline" size={22} color="#EF4444" />
          </TouchableOpacity>
        </View>
      </View>

      <ScrollView style={styles.content}>
        <View style={[styles.iconBox, { backgroundColor: activity.color + "20" }]}>
          <Ionicons name="fitness" size={40} color={activity.color} />
        </View>

        {activity.description ? <Text style={styles.description}>{activity.description}</Text> : null}

        <View style={styles.statsRow}>
          <View style={styles.statBox}>
            <Ionicons name="flame" size={20} color="#F59E0B" />
            <Text style={styles.statValue}>{activity.streak?.currentStreak || 0}</Text>
            <Text style={styles.statLabel}>Day Streak</Text>
          </View>
          <View style={styles.statBox}>
            <Ionicons name="trophy" size={20} color="#6366F1" />
            <Text style={styles.statValue}>{activity.streak?.longestStreak || 0}</Text>
            <Text style={styles.statLabel}>Best Streak</Text>
          </View>
          <View style={styles.statBox}>
            <Ionicons name="repeat" size={20} color="#10B981" />
            <Text style={styles.statValue}>{activity.frequencyType}</Text>
            <Text style={styles.statLabel}>Frequency</Text>
          </View>
        </View>

        {/* Sub-activities */}
        <View style={styles.sectionHeader}>
          <Text style={styles.sectionTitle}>Sub-Activities</Text>
          <TouchableOpacity onPress={() => setAddingSub((v) => !v)}>
            <Ionicons name={addingSub ? "close" : "add-circle"} size={24} color="#6366F1" />
          </TouchableOpacity>
        </View>

        {addingSub && (
          <View style={styles.addSubRow}>
            <TextInput
              style={styles.subInput}
              placeholder="e.g. Chest Day"
              placeholderTextColor="#64748B"
              value={newSubTitle}
              onChangeText={setNewSubTitle}
              autoFocus
            />
            <TouchableOpacity
              style={styles.addSubBtn}
              onPress={() => newSubTitle.trim() && addSubMutation.mutate(newSubTitle.trim())}
              disabled={addSubMutation.isPending}
            >
              {addSubMutation.isPending ? (
                <ActivityIndicator color="#fff" size="small" />
              ) : (
                <Text style={styles.addSubBtnText}>Add</Text>
              )}
            </TouchableOpacity>
          </View>
        )}

        {(subActivities || []).length > 0 ? (
          subActivities!.map((sub: any) => (
            <View key={sub.id} style={styles.subRow}>
              <View style={[styles.subDot, { backgroundColor: sub.color || activity.color }]} />
              <Text style={styles.subTitle}>{sub.title}</Text>
              <TouchableOpacity onPress={() => deleteSubMutation.mutate(sub.id)}>
                <Ionicons name="close-circle" size={20} color="#475569" />
              </TouchableOpacity>
            </View>
          ))
        ) : (
          !addingSub && <Text style={styles.emptySubText}>No sub-activities yet</Text>
        )}

        <TouchableOpacity
          style={[styles.completeButton, { backgroundColor: activity.color }]}
          onPress={() => logMutation.mutate()}
          disabled={logMutation.isPending}
        >
          {logMutation.isPending ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <>
              <Ionicons name="checkmark-circle" size={24} color="#fff" />
              <Text style={styles.completeText}>Mark Complete Today</Text>
            </>
          )}
        </TouchableOpacity>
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
    gap: 12,
  },
  headerTitle: { color: "#F1F5F9", fontSize: 18, fontWeight: "600", flex: 1, textAlign: "center" },
  headerActions: { flexDirection: "row", gap: 16 },
  content: { padding: 16 },
  iconBox: {
    width: 80,
    height: 80,
    borderRadius: 20,
    alignItems: "center",
    justifyContent: "center",
    alignSelf: "center",
    marginBottom: 16,
  },
  description: { color: "#94A3B8", fontSize: 16, textAlign: "center", marginBottom: 24 },
  statsRow: { flexDirection: "row", gap: 12, marginBottom: 32 },
  statBox: { flex: 1, backgroundColor: "#1E293B", borderRadius: 12, padding: 16, alignItems: "center" },
  statValue: { color: "#F1F5F9", fontSize: 20, fontWeight: "bold", marginTop: 8 },
  statLabel: { color: "#64748B", fontSize: 12, marginTop: 4 },
  sectionHeader: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    marginBottom: 12,
  },
  sectionTitle: { color: "#F1F5F9", fontSize: 18, fontWeight: "600" },
  addSubRow: { flexDirection: "row", gap: 8, marginBottom: 12 },
  subInput: { flex: 1, backgroundColor: "#1E293B", borderRadius: 12, padding: 14, color: "#F1F5F9" },
  addSubBtn: { backgroundColor: "#6366F1", borderRadius: 12, paddingHorizontal: 20, justifyContent: "center" },
  addSubBtnText: { color: "#fff", fontWeight: "600" },
  subRow: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: "#1E293B",
    borderRadius: 12,
    padding: 14,
    marginBottom: 8,
    gap: 12,
  },
  subDot: { width: 10, height: 10, borderRadius: 5 },
  subTitle: { color: "#F1F5F9", flex: 1 },
  emptySubText: { color: "#64748B", marginBottom: 16 },
  completeButton: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "center",
    gap: 8,
    padding: 18,
    borderRadius: 16,
    marginTop: 24,
    marginBottom: 40,
  },
  completeText: { color: "#fff", fontSize: 18, fontWeight: "600" },
  errorText: { color: "#EF4444", textAlign: "center", marginTop: 40 },
});

import { useAuth } from "@clerk/expo";
import { useQuery } from "@tanstack/react-query";
import { View, Text, ScrollView, ActivityIndicator } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { api } from "@/services/api";

export default function Analytics() {
  const { getToken } = useAuth();

  const { data, isLoading } = useQuery({
    queryKey: ["analytics"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.analytics.get(token!);
      return response.data.data;
    },
  });

  if (isLoading) {
    return (
      <SafeAreaView className="flex-1 bg-background items-center justify-center">
        <ActivityIndicator color="#6366F1" size="large" />
      </SafeAreaView>
    );
  }

  const overview = data?.overview;
  const weekly = data?.weeklyConsistency || [];
  const focus = data?.focusStats;
  const wellness = data?.wellnessStats;

  return (
    <SafeAreaView className="flex-1 bg-background">
      <View className="px-4 py-4">
        <Text className="text-2xl font-bold text-text-primary">Analytics</Text>
      </View>

      <ScrollView className="flex-1 px-4">
        {/* Weekly Consistency */}
        <View className="bg-surface rounded-2xl p-4 mb-4">
          <Text className="text-lg font-semibold text-text-primary mb-4">
            Weekly Consistency
          </Text>
          <View className="flex-row justify-between">
            {weekly.map((day: any, index: number) => (
              <View key={index} className="items-center">
                <View
                  className={`w-8 h-8 rounded-full items-center justify-center ${
                    day.percentage >= 50 ? "bg-primary-500/20" : "bg-surface-elevated"
                  }`}
                >
                  {day.percentage >= 50 && (
                    <Ionicons name="checkmark" size={16} color="#6366F1" />
                  )}
                </View>
                <Text className="text-text-muted text-xs mt-2">{day.day?.[0]}</Text>
              </View>
            ))}
          </View>
          <Text className="text-text-secondary text-sm mt-4 text-center">
            {overview?.weeklyCompletionRate || 0}% completion this week
          </Text>
        </View>

        {/* Streaks Overview */}
        <View className="bg-surface rounded-2xl p-4 mb-4">
          <Text className="text-lg font-semibold text-text-primary mb-4">
            Streak Overview
          </Text>
          <View className="flex-row gap-4">
            <View className="flex-1 bg-background/50 rounded-xl p-4 items-center">
              <Ionicons name="flame" size={32} color="#F59E0B" />
              <Text className="text-3xl font-bold text-text-primary mt-2">
                {overview?.currentBestStreak || 0}
              </Text>
              <Text className="text-text-muted text-sm">Current Best</Text>
            </View>
            <View className="flex-1 bg-background/50 rounded-xl p-4 items-center">
              <Ionicons name="trophy" size={32} color="#6366F1" />
              <Text className="text-3xl font-bold text-text-primary mt-2">
                {overview?.allTimeBestStreak || 0}
              </Text>
              <Text className="text-text-muted text-sm">All-Time Best</Text>
            </View>
          </View>
        </View>

        {/* Focus Stats */}
        <View className="bg-surface rounded-2xl p-4 mb-4">
          <Text className="text-lg font-semibold text-text-primary mb-4">
            Focus This Week
          </Text>
          <View className="flex-row flex-wrap gap-4">
            <StatPill icon="time" label="Focus Minutes" value={`${focus?.totalFocusMinutes || 0}m`} />
            <StatPill icon="timer" label="Sessions" value={String(focus?.sessionsThisWeek || 0)} />
            <StatPill icon="cafe" label="Pomodoros" value={String(focus?.pomodoroSessions || 0)} />
            <StatPill icon="trending-up" label="Avg Session" value={`${focus?.averageSessionMinutes || 0}m`} />
          </View>
        </View>

        {/* Wellness */}
        <View className="bg-surface rounded-2xl p-4 mb-6">
          <Text className="text-lg font-semibold text-text-primary mb-4">
            Wellness
          </Text>
          <View className="flex-row gap-4">
            <View className="flex-1 bg-background/50 rounded-xl p-4 items-center">
              <Ionicons name="notifications" size={24} color="#3B82F6" />
              <Text className="text-xl font-bold text-text-primary mt-2">
                {wellness?.activeReminders || 0}
              </Text>
              <Text className="text-text-muted text-xs">Active Reminders</Text>
            </View>
            <View className="flex-1 bg-background/50 rounded-xl p-4 items-center">
              <Ionicons name="water" size={24} color="#10B981" />
              <Text className="text-xl font-bold text-text-primary mt-2">
                {wellness?.hydrationLogsThisWeek || 0}
              </Text>
              <Text className="text-text-muted text-xs">Wellness Logs</Text>
            </View>
          </View>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

function StatPill({ icon, label, value }: { icon: keyof typeof Ionicons.glyphMap; label: string; value: string }) {
  return (
    <View className="bg-background/50 rounded-xl p-3 flex-1 min-w-[45%]">
      <View className="flex-row items-center gap-2 mb-1">
        <Ionicons name={icon} size={16} color="#6366F1" />
        <Text className="text-text-muted text-xs">{label}</Text>
      </View>
      <Text className="text-text-primary font-bold text-lg">{value}</Text>
    </View>
  );
}

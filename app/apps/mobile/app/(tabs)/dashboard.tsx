import { useAuth } from "@clerk/expo";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { View, Text, ScrollView, RefreshControl, TouchableOpacity } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useCallback, useState } from "react";
import { Ionicons } from "@expo/vector-icons";
import { useRouter, useFocusEffect } from "expo-router";
import { apiClient } from "@/services/api";
import { useDashboardPrefs } from "@/hooks/useDashboardPrefs";
import { fetchEventsInRange } from "@/services/calendar";

export default function Dashboard() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [refreshing, setRefreshing] = useState(false);
  const { prefs } = useDashboardPrefs();

  const { data, isLoading, refetch } = useQuery({
    queryKey: ["dashboard"],
    queryFn: async () => {
      const token = await getToken();
      const response = await apiClient.get("/v1/dashboard", {
        headers: { Authorization: `Bearer ${token}` },
      });
      return response.data.data;
    },
  });

  const { data: upcomingEvents, refetch: refetchEvents } = useQuery({
    queryKey: ["upcomingEvents"],
    queryFn: async () => {
      const start = new Date();
      start.setHours(0, 0, 0, 0);
      const end = new Date();
      end.setDate(end.getDate() + 1);
      end.setHours(23, 59, 59, 999);
      try {
        return await fetchEventsInRange(start, end);
      } catch {
        return [];
      }
    },
    enabled: prefs.showTodayEvents,
  });

  // Refresh calendar events (and dashboard data) every time the screen regains focus.
  useFocusEffect(
    useCallback(() => {
      if (prefs.showTodayEvents) {
        refetchEvents();
      }
      refetch();
    }, [prefs.showTodayEvents])
  );

  const isSameCalendarDay = (a: Date, b: Date) =>
    a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();

  const todayDate = new Date();
  const tomorrowDate = new Date();
  tomorrowDate.setDate(tomorrowDate.getDate() + 1);

  const todayList = (upcomingEvents || []).filter((e: any) => isSameCalendarDay(new Date(e.startDate), todayDate));
  const tomorrowList = (upcomingEvents || []).filter((e: any) => isSameCalendarDay(new Date(e.startDate), tomorrowDate));

  const onRefresh = async () => {
    setRefreshing(true);
    await refetch();
    setRefreshing(false);
  };

  const dashboard = data;

  return (
    <SafeAreaView className="flex-1 bg-background">
      <ScrollView
        className="flex-1"
        contentContainerStyle={{ padding: 16 }}
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#6366F1" />
        }
      >
        {/* Header */}
        <View className="mb-6 flex-row items-start justify-between">
          <View>
            <Text className="text-2xl font-bold text-text-primary">
              Good {getGreeting()}
            </Text>
            <Text className="text-text-secondary mt-1">
              {new Date().toLocaleDateString("en-US", {
                weekday: "long",
                month: "long",
                day: "numeric",
              })}
            </Text>
          </View>
          <TouchableOpacity
            className="w-10 h-10 rounded-full bg-surface items-center justify-center"
            onPress={() => router.push("/customize-dashboard")}
          >
            <Ionicons name="options-outline" size={20} color="#94A3B8" />
          </TouchableOpacity>
        </View>

        {/* Overview Stats */}
        {prefs.showOverview && dashboard?.overview && (
          <View className="bg-surface rounded-2xl p-4 mb-6">
            <Text className="text-lg font-semibold text-text-primary mb-4">
              Today's Overview
            </Text>
            <View className="flex-row flex-wrap gap-4">
              <StatCard
                icon="checkmark-circle"
                label="Completed"
                value={`${dashboard.overview.completedToday}/${dashboard.overview.totalActivities}`}
                color="#10B981"
              />
              <StatCard
                icon="flame"
                label="Best Streak"
                value={`${dashboard.overview.longestStreak} days`}
                color="#F59E0B"
              />
              <StatCard
                icon="time"
                label="Focus Time"
                value={`${dashboard.overview.totalFocusMinutesToday || 0}m`}
                color="#6366F1"
              />
              <StatCard
                icon="trending-up"
                label="Weekly"
                value={`${Math.round(dashboard.overview.weeklyConsistency || 0)}%`}
                color="#EC4899"
              />
            </View>
          </View>
        )}

        {/* Upcoming Events (today & tomorrow) */}
        {prefs.showTodayEvents && (
          <View className="mb-6">
            <View className="flex-row items-center justify-between mb-4">
              <Text className="text-lg font-semibold text-text-primary">
                Upcoming Events
              </Text>
              <TouchableOpacity onPress={() => router.push("/calendar")}>
                <Text className="text-primary-400 text-sm font-medium">View Calendar</Text>
              </TouchableOpacity>
            </View>
            <View className="gap-2">
              <EventPreviewRow label="Today" events={todayList} onPress={() => router.push("/calendar")} />
              <EventPreviewRow label="Tomorrow" events={tomorrowList} onPress={() => router.push("/calendar")} />
            </View>
          </View>
        )}

        {/* Today's Activities */}
        {prefs.showTodayActivities && (
        <View className="mb-6">
          <Text className="text-lg font-semibold text-text-primary mb-4">
            Today's Activities
          </Text>
          {dashboard?.todayActivities?.length > 0 ? (
            <View className="gap-3">
              {dashboard.todayActivities.map((item: any) => (
                <ActivityCard
                  key={item.activity.id}
                  item={item}
                  onPress={() => router.push(`/activity/${item.activity.id}`)}
                  onQuickComplete={async () => {
                    const token = await getToken();
                    await apiClient.post(
                      `/v1/activities/${item.activity.id}/log`,
                      { completed: true },
                      { headers: { Authorization: `Bearer ${token}` } }
                    );
                    queryClient.invalidateQueries({ queryKey: ["dashboard"] });
                  }}
                />
              ))}
            </View>
          ) : (
            <View className="bg-surface rounded-2xl p-6 items-center">
              <Ionicons name="add-circle-outline" size={48} color="#64748B" />
              <Text className="text-text-secondary mt-2">No activities yet</Text>
              <Text className="text-text-muted text-sm">
                Create your first activity to get started
              </Text>
            </View>
          )}
        </View>
        )}

        {/* Top Streaks */}
        {prefs.showStreaks && dashboard?.topStreaks?.length > 0 && (
          <View className="mb-6">
            <Text className="text-lg font-semibold text-text-primary mb-4">
              Active Streaks
            </Text>
            <ScrollView horizontal showsHorizontalScrollIndicator={false}>
              <View className="flex-row gap-3">
                {dashboard.topStreaks.map((streak: any) => (
                  <View
                    key={streak.activityId}
                    className="bg-surface rounded-2xl p-4 w-36"
                  >
                    <View
                      className="w-10 h-10 rounded-xl items-center justify-center mb-2"
                      style={{ backgroundColor: streak.activityColor + "20" }}
                    >
                      <Ionicons name="flame" size={20} color={streak.activityColor} />
                    </View>
                    <Text className="text-text-primary font-medium" numberOfLines={1}>
                      {streak.activityTitle}
                    </Text>
                    <Text className="text-2xl font-bold text-primary-400">
                      {streak.currentStreak}
                    </Text>
                    <Text className="text-text-muted text-xs">day streak</Text>
                  </View>
                ))}
              </View>
            </ScrollView>
          </View>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

function EventPreviewRow({
  label,
  events,
  onPress,
}: {
  label: string;
  events: any[];
  onPress: () => void;
}) {
  const VISIBLE = 2;
  const visibleEvents = events.slice(0, VISIBLE);
  const moreCount = Math.max(0, events.length - VISIBLE);

  const formatTime = (e: any) =>
    e.allDay ? "All day" : new Date(e.startDate).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });

  return (
    <TouchableOpacity className="bg-surface rounded-2xl p-4 flex-row items-center" onPress={onPress}>
      <View className="w-16">
        <Text className="text-text-muted text-xs font-medium">{label}</Text>
        {events.length > 0 && (
          <Text className="text-primary-400 text-xs mt-1">{events.length} event{events.length > 1 ? "s" : ""}</Text>
        )}
      </View>
      <View className="w-px self-stretch bg-surface-elevated mr-3" />
      {events.length > 0 ? (
        <View className="flex-1">
          {visibleEvents.map((e: any) => (
            <View key={e.id} className="flex-row items-center justify-between mb-1">
              <Text className="text-text-primary font-medium flex-1 mr-2" numberOfLines={1}>
                {e.title}
              </Text>
              <Text className="text-text-muted text-xs">{formatTime(e)}</Text>
            </View>
          ))}
          {moreCount > 0 && (
            <Text className="text-primary-400 text-xs font-semibold mt-1">+{moreCount} more</Text>
          )}
        </View>
      ) : (
        <Text className="text-text-muted flex-1">No events</Text>
      )}
      <Ionicons name="chevron-forward" size={18} color="#64748B" style={{ marginLeft: 8 }} />
    </TouchableOpacity>
  );
}

function StatCard({
  icon,
  label,
  value,
  color,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  label: string;
  value: string;
  color: string;
}) {
  return (
    <View className="bg-background/50 rounded-xl p-3 flex-1 min-w-[45%]">
      <View className="flex-row items-center gap-2 mb-1">
        <Ionicons name={icon} size={16} color={color} />
        <Text className="text-text-muted text-xs">{label}</Text>
      </View>
      <Text className="text-text-primary font-bold text-lg">{value}</Text>
    </View>
  );
}

function ActivityCard({
  item,
  onPress,
  onQuickComplete,
}: {
  item: any;
  onPress: () => void;
  onQuickComplete: () => void;
}) {
  const { activity, completedToday, currentStreak } = item;

  return (
    <TouchableOpacity className="bg-surface rounded-2xl p-4 flex-row items-center" onPress={onPress}>
      <View
        className="w-12 h-12 rounded-xl items-center justify-center"
        style={{ backgroundColor: activity.color + "20" }}
      >
        <Ionicons name="fitness" size={24} color={activity.color} />
      </View>
      <View className="flex-1 ml-3">
        <Text className="text-text-primary font-medium">{activity.title}</Text>
        <Text className="text-text-muted text-sm">
          {currentStreak > 0 ? `${currentStreak} day streak` : "Start your streak"}
        </Text>
      </View>
      <TouchableOpacity
        onPress={(e) => {
          e.stopPropagation?.();
          if (!completedToday) onQuickComplete();
        }}
        className={`w-8 h-8 rounded-full items-center justify-center ${
          completedToday ? "bg-success/20" : "bg-surface-elevated"
        }`}
      >
        <Ionicons
          name={completedToday ? "checkmark" : "add"}
          size={20}
          color={completedToday ? "#10B981" : "#64748B"}
        />
      </TouchableOpacity>
    </TouchableOpacity>
  );
}

function getGreeting() {
  const hour = new Date().getHours();
  if (hour < 12) return "Morning";
  if (hour < 17) return "Afternoon";
  return "Evening";
}

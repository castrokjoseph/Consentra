import { useAuth } from "@clerk/expo";
import { useQuery } from "@tanstack/react-query";
import { View, Text, ScrollView, TouchableOpacity, RefreshControl } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { useState } from "react";
import { Ionicons } from "@expo/vector-icons";
import { useRouter } from "expo-router";
import { apiClient } from "@/services/api";

export default function Activities() {
  const { getToken } = useAuth();
  const router = useRouter();
  const [refreshing, setRefreshing] = useState(false);

  const { data, isLoading, refetch } = useQuery({
    queryKey: ["activities"],
    queryFn: async () => {
      const token = await getToken();
      const response = await apiClient.get("/v1/activities", {
        headers: { Authorization: `Bearer ${token}` },
      });
      return response.data.data;
    },
  });

  const onRefresh = async () => {
    setRefreshing(true);
    await refetch();
    setRefreshing(false);
  };

  const activities = data || [];

  return (
    <SafeAreaView className="flex-1 bg-background">
      {/* Header */}
      <View className="px-4 py-4 flex-row items-center justify-between">
        <Text className="text-2xl font-bold text-text-primary">Activities</Text>
        <TouchableOpacity
          className="bg-primary-500 w-10 h-10 rounded-full items-center justify-center"
          onPress={() => router.push("/activity/create")}
        >
          <Ionicons name="add" size={24} color="#fff" />
        </TouchableOpacity>
      </View>

      <ScrollView
        className="flex-1 px-4"
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#6366F1" />
        }
      >
        {activities.length > 0 ? (
          <View className="gap-3 pb-6">
            {activities.map((activity: any) => (
              <TouchableOpacity
                key={activity.id}
                className="bg-surface rounded-2xl p-4"
                onPress={() => router.push(`/activity/${activity.id}`)}
              >
                <View className="flex-row items-center">
                  <View
                    className="w-14 h-14 rounded-xl items-center justify-center"
                    style={{ backgroundColor: activity.color + "20" }}
                  >
                    <Ionicons name="fitness" size={28} color={activity.color} />
                  </View>
                  <View className="flex-1 ml-4">
                    <Text className="text-text-primary font-semibold text-lg">
                      {activity.title}
                    </Text>
                    {activity.description && (
                      <Text className="text-text-muted text-sm" numberOfLines={1}>
                        {activity.description}
                      </Text>
                    )}
                    <View className="flex-row items-center gap-3 mt-2">
                      {activity.category && (
                        <View className="bg-background/50 px-2 py-1 rounded">
                          <Text className="text-text-muted text-xs">
                            {activity.category}
                          </Text>
                        </View>
                      )}
                      <View className="flex-row items-center gap-1">
                        <Ionicons name="repeat" size={12} color="#64748B" />
                        <Text className="text-text-muted text-xs">
                          {activity.frequencyType}
                        </Text>
                      </View>
                    </View>
                  </View>
                  <View className="items-end">
                    {activity.streak && activity.streak.currentStreak > 0 && (
                      <View className="flex-row items-center gap-1">
                        <Ionicons name="flame" size={16} color="#F59E0B" />
                        <Text className="text-warning font-bold">
                          {activity.streak.currentStreak}
                        </Text>
                      </View>
                    )}
                    <Ionicons name="chevron-forward" size={20} color="#64748B" />
                  </View>
                </View>
              </TouchableOpacity>
            ))}
          </View>
        ) : (
          <View className="flex-1 items-center justify-center py-20">
            <Ionicons name="layers-outline" size={64} color="#64748B" />
            <Text className="text-text-primary text-lg font-medium mt-4">
              No activities yet
            </Text>
            <Text className="text-text-muted text-center mt-2 px-8">
              Create your first activity to start tracking your consistency
            </Text>
            <TouchableOpacity
              className="bg-primary-500 px-6 py-3 rounded-xl mt-6"
              onPress={() => router.push("/activity/create")}
            >
              <Text className="text-white font-semibold">Create Activity</Text>
            </TouchableOpacity>
          </View>
        )}
      </ScrollView>
    </SafeAreaView>
  );
}

import { useAuth, useUser } from "@clerk/expo";
import { useQuery } from "@tanstack/react-query";
import { View, Text, TouchableOpacity, ScrollView, Image, ActivityIndicator } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { useRouter } from "expo-router";
import { api } from "@/services/api";

export default function Profile() {
  const { signOut, getToken } = useAuth();
  const { user } = useUser();
  const router = useRouter();

  const { data: analytics } = useQuery({
    queryKey: ["analytics"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.analytics.get(token!);
      return response.data.data;
    },
  });

  const overview = analytics?.overview;

  const handleSignOut = async () => {
    await signOut();
    router.replace("/(auth)/sign-in");
  };

  return (
    <SafeAreaView className="flex-1 bg-background">
      <ScrollView className="flex-1 px-4">
        <View className="py-6 items-center">
          {user?.imageUrl ? (
            <Image source={{ uri: user.imageUrl }} className="w-24 h-24 rounded-full" />
          ) : (
            <View className="w-24 h-24 rounded-full bg-primary-500/20 items-center justify-center">
              <Ionicons name="person" size={48} color="#6366F1" />
            </View>
          )}
          <Text className="text-xl font-bold text-text-primary mt-4">
            {user?.fullName || user?.emailAddresses[0]?.emailAddress}
          </Text>
          <Text className="text-text-muted">
            {user?.emailAddresses[0]?.emailAddress}
          </Text>
        </View>

        <View className="bg-surface rounded-2xl p-4 mb-6">
          <View className="flex-row justify-around">
            <View className="items-center">
              <Text className="text-2xl font-bold text-primary-400">
                {overview?.totalActivities ?? "-"}
              </Text>
              <Text className="text-text-muted text-sm">Activities</Text>
            </View>
            <View className="w-px bg-surface-elevated" />
            <View className="items-center">
              <Text className="text-2xl font-bold text-primary-400">
                {overview ? `${Math.round(overview.weeklyCompletionRate)}%` : "-"}
              </Text>
              <Text className="text-text-muted text-sm">Consistency</Text>
            </View>
            <View className="w-px bg-surface-elevated" />
            <View className="items-center">
              <Text className="text-2xl font-bold text-primary-400">
                {overview?.allTimeBestStreak ?? "-"}
              </Text>
              <Text className="text-text-muted text-sm">Best Streak</Text>
            </View>
          </View>
        </View>

        <View className="bg-surface rounded-2xl overflow-hidden mb-6">
          <MenuItem icon="settings-outline" label="Settings" onPress={() => router.push("/settings")} />
          <MenuItem icon="notifications-outline" label="Reminders" onPress={() => router.push("/reminders")} />
          <MenuItem icon="calendar-outline" label="Calendar" onPress={() => router.push("/calendar")} />
          <MenuItem icon="color-palette-outline" label="Appearance" onPress={() => router.push("/settings")} />
          <MenuItem icon="help-circle-outline" label="Help & Support" onPress={() => {}} />
        </View>

        <TouchableOpacity
          className="bg-error/20 p-4 rounded-2xl flex-row items-center justify-center mb-6"
          onPress={handleSignOut}
        >
          <Ionicons name="log-out-outline" size={20} color="#EF4444" />
          <Text className="text-error font-semibold ml-2">Sign Out</Text>
        </TouchableOpacity>

        <Text className="text-text-muted text-center text-sm mb-6">Consentra v1.0.0</Text>
      </ScrollView>
    </SafeAreaView>
  );
}

function MenuItem({
  icon,
  label,
  onPress,
}: {
  icon: keyof typeof Ionicons.glyphMap;
  label: string;
  onPress: () => void;
}) {
  return (
    <TouchableOpacity className="flex-row items-center p-4 border-b border-surface-elevated" onPress={onPress}>
      <Ionicons name={icon} size={22} color="#94A3B8" />
      <Text className="text-text-primary flex-1 ml-3">{label}</Text>
      <Ionicons name="chevron-forward" size={20} color="#64748B" />
    </TouchableOpacity>
  );
}

import { useAuth } from "@clerk/expo";
import { useQuery } from "@tanstack/react-query";
import { Redirect } from "expo-router";
import { View, ActivityIndicator, Text } from "react-native";
import { api } from "@/services/api";

export default function Index() {
  const { isLoaded, isSignedIn, getToken } = useAuth();

  const { data: currentUser, isLoading: userLoading } = useQuery({
    queryKey: ["currentUser"],
    queryFn: async () => {
      const token = await getToken();
      const response = await api.users.me(token!);
      return response.data.data;
    },
    enabled: isLoaded && isSignedIn,
  });

  if (!isLoaded) {
    return (
      <View style={{ flex: 1, alignItems: "center", justifyContent: "center", backgroundColor: "#0F172A" }}>
        <ActivityIndicator size="large" color="#6366F1" />
        <Text style={{ color: "white", marginTop: 20, fontSize: 16 }}>Loading...</Text>
      </View>
    );
  }

  if (!isSignedIn) {
    return <Redirect href="/(auth)/sign-in" />;
  }

  if (userLoading) {
    return (
      <View style={{ flex: 1, alignItems: "center", justifyContent: "center", backgroundColor: "#0F172A" }}>
        <ActivityIndicator size="large" color="#6366F1" />
      </View>
    );
  }

  if (currentUser && !currentUser.onboardingCompleted) {
    return <Redirect href="/onboarding" />;
  }

  return <Redirect href="/(tabs)/dashboard" />;
}

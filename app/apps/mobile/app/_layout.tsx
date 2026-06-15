import "../global.css";
import { ClerkProvider } from "@clerk/expo";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Stack } from "expo-router";
import * as SplashScreen from "expo-splash-screen";
import { StatusBar } from "expo-status-bar";
import { useEffect } from "react";
import { Text, View } from "react-native";
import { GestureHandlerRootView } from "react-native-gesture-handler";
import { tokenCache } from "@/utils/tokenCache";

SplashScreen.preventAutoHideAsync();

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000 * 60 * 5,
      retry: 2,
    },
  },
});

const publishableKey = process.env.EXPO_PUBLIC_CLERK_PUBLISHABLE_KEY;

export default function RootLayout() {
  useEffect(() => {
    SplashScreen.hideAsync();
    console.log("Publishable key:", publishableKey ? `${publishableKey.substring(0, 20)}...` : "MISSING!");
  }, []);

  if (!publishableKey) {
    return (
      <View style={{ flex: 1, justifyContent: "center", alignItems: "center", backgroundColor: "#0F172A" }}>
        <Text style={{ color: "red", fontSize: 18, textAlign: "center", padding: 20 }}>
          ERROR: Missing EXPO_PUBLIC_CLERK_PUBLISHABLE_KEY
        </Text>
        <Text style={{ color: "white", fontSize: 14, textAlign: "center", padding: 20 }}>
          Check your .env.local file
        </Text>
      </View>
    );
  }

  return (
    <ClerkProvider publishableKey={publishableKey} tokenCache={tokenCache}>
      <QueryClientProvider client={queryClient}>
        <GestureHandlerRootView style={{ flex: 1 }}>
          <StatusBar style="light" />
          <Stack
            screenOptions={{
              headerShown: false,
              contentStyle: { backgroundColor: "#0F172A" },
            }}
          >
            <Stack.Screen name="index" />
            <Stack.Screen name="onboarding" />
            <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
            <Stack.Screen name="(auth)" options={{ headerShown: false }} />
            <Stack.Screen name="activity/create" options={{ presentation: "modal" }} />
            <Stack.Screen name="activity/edit/[id]" options={{ presentation: "modal" }} />
            <Stack.Screen name="activity/[id]" />
            <Stack.Screen name="settings" />
            <Stack.Screen name="reminders" />
            <Stack.Screen name="calendar" />
            <Stack.Screen name="customize-dashboard" />
          </Stack>
        </GestureHandlerRootView>
      </QueryClientProvider>
    </ClerkProvider>
  );
}

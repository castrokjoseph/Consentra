import { useAuth } from "@clerk/expo";
import { useQueryClient } from "@tanstack/react-query";
import { useRouter } from "expo-router";
import { useRef, useState } from "react";
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Dimensions,
  ScrollView,
  NativeSyntheticEvent,
  NativeScrollEvent,
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { api } from "@/services/api";

const { width } = Dimensions.get("window");

const SLIDES = [
  {
    icon: "leaf-outline" as const,
    color: "#10B981",
    title: "Build Consistency",
    description: "Track the activities that matter and turn intentional actions into lasting habits.",
  },
  {
    icon: "flame-outline" as const,
    color: "#F59E0B",
    title: "Grow Your Streaks",
    description: "Stay motivated by watching your streaks build day after day.",
  },
  {
    icon: "timer-outline" as const,
    color: "#6366F1",
    title: "Focus & Recover",
    description: "Use Pomodoro focus sessions and wellness reminders to stay balanced.",
  },
  {
    icon: "stats-chart-outline" as const,
    color: "#EC4899",
    title: "See Your Progress",
    description: "Understand your patterns with consistency analytics and insights.",
  },
];

export default function Onboarding() {
  const { getToken } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const scrollRef = useRef<ScrollView>(null);
  const [index, setIndex] = useState(0);
  const [finishing, setFinishing] = useState(false);

  const onScroll = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    const newIndex = Math.round(e.nativeEvent.contentOffset.x / width);
    setIndex(newIndex);
  };

  const handleNext = () => {
    if (index < SLIDES.length - 1) {
      scrollRef.current?.scrollTo({ x: width * (index + 1), animated: true });
    } else {
      finish();
    }
  };

  const finish = async () => {
    setFinishing(true);
    try {
      const token = await getToken();
      await api.users.completeOnboarding(token!);
      await queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      router.replace("/(tabs)/dashboard");
    } catch {
      router.replace("/(tabs)/dashboard");
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <TouchableOpacity style={styles.skip} onPress={finish}>
        <Text style={styles.skipText}>Skip</Text>
      </TouchableOpacity>

      <ScrollView
        ref={scrollRef}
        horizontal
        pagingEnabled
        showsHorizontalScrollIndicator={false}
        onScroll={onScroll}
        scrollEventThrottle={16}
      >
        {SLIDES.map((slide, i) => (
          <View key={i} style={[styles.slide, { width }]}>
            <View style={[styles.iconCircle, { backgroundColor: slide.color + "20" }]}>
              <Ionicons name={slide.icon} size={72} color={slide.color} />
            </View>
            <Text style={styles.title}>{slide.title}</Text>
            <Text style={styles.description}>{slide.description}</Text>
          </View>
        ))}
      </ScrollView>

      <View style={styles.footer}>
        <View style={styles.dots}>
          {SLIDES.map((_, i) => (
            <View key={i} style={[styles.dot, i === index && styles.dotActive]} />
          ))}
        </View>

        <TouchableOpacity style={styles.button} onPress={handleNext} disabled={finishing}>
          {finishing ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.buttonText}>
              {index === SLIDES.length - 1 ? "Get Started" : "Next"}
            </Text>
          )}
        </TouchableOpacity>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#0F172A" },
  skip: { alignSelf: "flex-end", padding: 16 },
  skipText: { color: "#64748B", fontSize: 16 },
  slide: { alignItems: "center", justifyContent: "center", paddingHorizontal: 32 },
  iconCircle: {
    width: 160,
    height: 160,
    borderRadius: 80,
    alignItems: "center",
    justifyContent: "center",
    marginBottom: 40,
  },
  title: { color: "#F1F5F9", fontSize: 28, fontWeight: "bold", textAlign: "center", marginBottom: 16 },
  description: { color: "#94A3B8", fontSize: 16, textAlign: "center", lineHeight: 24 },
  footer: { padding: 24 },
  dots: { flexDirection: "row", justifyContent: "center", gap: 8, marginBottom: 24 },
  dot: { width: 8, height: 8, borderRadius: 4, backgroundColor: "#334155" },
  dotActive: { width: 24, backgroundColor: "#6366F1" },
  button: {
    backgroundColor: "#6366F1",
    padding: 16,
    borderRadius: 12,
    alignItems: "center",
  },
  buttonText: { color: "#fff", fontWeight: "600", fontSize: 16 },
});

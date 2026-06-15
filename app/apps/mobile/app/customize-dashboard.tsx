import { View, Text, TouchableOpacity, ScrollView, Switch, StyleSheet } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { Ionicons } from "@expo/vector-icons";
import { useRouter } from "expo-router";
import { useDashboardPrefs, SECTION_META } from "@/hooks/useDashboardPrefs";

export default function CustomizeDashboard() {
  const router = useRouter();
  const { prefs, toggle } = useDashboardPrefs();

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity onPress={() => router.back()}>
          <Ionicons name="arrow-back" size={24} color="#F1F5F9" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Customize Dashboard</Text>
        <View style={{ width: 24 }} />
      </View>

      <ScrollView style={styles.content}>
        <Text style={styles.intro}>Choose which sections appear on your dashboard.</Text>
        <View style={styles.card}>
          {SECTION_META.map((section, i) => (
            <View key={section.key} style={[styles.row, i < SECTION_META.length - 1 && styles.rowBorder]}>
              <View style={styles.rowInfo}>
                <Text style={styles.rowLabel}>{section.label}</Text>
                <Text style={styles.rowDesc}>{section.description}</Text>
              </View>
              <Switch
                value={prefs[section.key]}
                onValueChange={() => toggle(section.key)}
                trackColor={{ false: "#334155", true: "#6366F1" }}
                thumbColor="#fff"
              />
            </View>
          ))}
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
  content: { padding: 16 },
  intro: { color: "#94A3B8", fontSize: 14, marginBottom: 16 },
  card: { backgroundColor: "#1E293B", borderRadius: 16, overflow: "hidden" },
  row: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    padding: 16,
  },
  rowBorder: { borderBottomWidth: 1, borderBottomColor: "#0F172A" },
  rowInfo: { flex: 1, paddingRight: 12 },
  rowLabel: { color: "#F1F5F9", fontSize: 15, fontWeight: "500" },
  rowDesc: { color: "#64748B", fontSize: 12, marginTop: 2 },
});

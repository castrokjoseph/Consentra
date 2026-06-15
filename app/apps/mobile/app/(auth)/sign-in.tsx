import { useClerk, useAuth } from "@clerk/expo";
import { Link, useRouter } from "expo-router";
import { useState, useEffect } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  Alert,
  StyleSheet,
  ScrollView,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";

export default function SignIn() {
  const clerk = useClerk();
  const auth = useAuth();
  const router = useRouter();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [debugInfo, setDebugInfo] = useState("Checking...");

  useEffect(() => {
    const info = `
Clerk object: ${clerk ? "EXISTS" : "NULL"}
Clerk.loaded: ${clerk?.loaded}
Auth.isLoaded: ${auth?.isLoaded}
Auth.isSignedIn: ${auth?.isSignedIn}
Auth.userId: ${auth?.userId}
    `.trim();
    setDebugInfo(info);
    console.log("DEBUG:", info);
  }, [clerk, auth]);

  const handleSignIn = async () => {
    Alert.alert("Pressed", `Clerk loaded: ${clerk?.loaded}`);
    
    if (!clerk?.loaded) {
      Alert.alert("Error", "Clerk not ready");
      return;
    }

    if (!email || !password) {
      Alert.alert("Error", "Enter email and password");
      return;
    }

    try {
      const signIn = clerk.client?.signIn;
      if (!signIn) {
        Alert.alert("Error", "SignIn not available");
        return;
      }

      const result = await signIn.create({
        identifier: email,
        password,
      });

      if (result.status === "complete") {
        await clerk.setActive({ session: result.createdSessionId });
        router.replace("/(tabs)/dashboard");
      } else {
        Alert.alert("Status", result.status);
      }
    } catch (err: any) {
      Alert.alert("Error", err.errors?.[0]?.message || err.message || "Failed");
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.title}>Sign In</Text>
        
        <View style={styles.debugBox}>
          <Text style={styles.debugTitle}>Debug Info:</Text>
          <Text style={styles.debugText}>{debugInfo}</Text>
        </View>

        <TextInput
          style={styles.input}
          placeholder="Email"
          placeholderTextColor="#888"
          value={email}
          onChangeText={setEmail}
          keyboardType="email-address"
          autoCapitalize="none"
        />

        <TextInput
          style={styles.input}
          placeholder="Password"
          placeholderTextColor="#888"
          value={password}
          onChangeText={setPassword}
          secureTextEntry
        />

        <TouchableOpacity style={styles.button} onPress={handleSignIn}>
          <Text style={styles.buttonText}>SIGN IN</Text>
        </TouchableOpacity>

        <Link href="/(auth)/sign-up" asChild>
          <TouchableOpacity style={styles.link}>
            <Text style={styles.linkText}>Don't have account? Sign Up</Text>
          </TouchableOpacity>
        </Link>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#0F172A",
  },
  content: {
    padding: 24,
    paddingTop: 40,
  },
  title: {
    fontSize: 32,
    fontWeight: "bold",
    color: "white",
    marginBottom: 24,
    textAlign: "center",
  },
  debugBox: {
    backgroundColor: "#1E3A5F",
    padding: 12,
    borderRadius: 8,
    marginBottom: 20,
  },
  debugTitle: {
    color: "#F59E0B",
    fontWeight: "bold",
    marginBottom: 8,
  },
  debugText: {
    color: "#00FF00",
    fontSize: 12,
    fontFamily: "monospace",
  },
  input: {
    backgroundColor: "#1E293B",
    padding: 16,
    borderRadius: 12,
    color: "white",
    fontSize: 16,
    marginBottom: 16,
  },
  button: {
    backgroundColor: "#3B82F6",
    padding: 16,
    borderRadius: 12,
    alignItems: "center",
    marginBottom: 16,
  },
  buttonText: {
    color: "white",
    fontWeight: "bold",
    fontSize: 18,
  },
  link: {
    alignItems: "center",
    padding: 10,
  },
  linkText: {
    color: "#60A5FA",
    fontSize: 16,
  },
});

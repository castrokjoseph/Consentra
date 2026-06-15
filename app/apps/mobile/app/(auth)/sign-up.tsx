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
  ActivityIndicator,
} from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";

export default function SignUp() {
  const clerk = useClerk();
  const auth = useAuth();
  const router = useRouter();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [code, setCode] = useState("");
  const [pendingVerification, setPendingVerification] = useState(false);
  const [loading, setLoading] = useState(false);
  const [debugInfo, setDebugInfo] = useState("Checking...");

  useEffect(() => {
    const info = `Clerk.loaded: ${clerk?.loaded} | Auth.isLoaded: ${auth?.isLoaded}`;
    setDebugInfo(info);
  }, [clerk, auth]);

  const handleSignUp = async () => {
    if (!clerk?.loaded) {
      Alert.alert("Error", "Clerk not ready yet. Please wait...");
      return;
    }

    if (!email || !password) {
      Alert.alert("Error", "Enter email and password");
      return;
    }

    setLoading(true);

    try {
      const signUp = clerk.client?.signUp;
      if (!signUp) {
        Alert.alert("Error", "SignUp not available");
        setLoading(false);
        return;
      }

      await signUp.create({
        emailAddress: email,
        password,
      });

      await signUp.prepareEmailAddressVerification({ strategy: "email_code" });
      setPendingVerification(true);
      Alert.alert("Success", "Check your email for verification code");
    } catch (err: any) {
      Alert.alert("Error", err.errors?.[0]?.longMessage || err.errors?.[0]?.message || err.message || "Sign up failed");
    } finally {
      setLoading(false);
    }
  };

  const handleVerify = async () => {
    if (!clerk?.loaded) {
      Alert.alert("Error", "Clerk not ready");
      return;
    }

    if (!code) {
      Alert.alert("Error", "Enter verification code");
      return;
    }

    setLoading(true);

    try {
      const signUp = clerk.client?.signUp;
      if (!signUp) {
        Alert.alert("Error", "SignUp not available");
        setLoading(false);
        return;
      }

      const result = await signUp.attemptEmailAddressVerification({ code });

      if (result.status === "complete") {
        await clerk.setActive({ session: result.createdSessionId });
        router.replace("/(tabs)/dashboard");
      } else {
        Alert.alert("Status", `Verification status: ${result.status}`);
      }
    } catch (err: any) {
      Alert.alert("Error", err.errors?.[0]?.message || err.message || "Verification failed");
    } finally {
      setLoading(false);
    }
  };

  if (pendingVerification) {
    return (
      <SafeAreaView style={styles.container}>
        <ScrollView contentContainerStyle={styles.content}>
          <Text style={styles.title}>Verify Email</Text>
          <Text style={styles.subtitle}>Enter the code sent to {email}</Text>

          <TextInput
            style={[styles.input, styles.codeInput]}
            placeholder="000000"
            placeholderTextColor="#888"
            value={code}
            onChangeText={setCode}
            keyboardType="number-pad"
            maxLength={6}
          />

          <TouchableOpacity 
            style={styles.button} 
            onPress={handleVerify}
            disabled={loading}
          >
            {loading ? (
              <ActivityIndicator color="#fff" />
            ) : (
              <Text style={styles.buttonText}>VERIFY</Text>
            )}
          </TouchableOpacity>
        </ScrollView>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.title}>Create Account</Text>
        
        <View style={styles.debugBox}>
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
          placeholder="Password (min 8 characters)"
          placeholderTextColor="#888"
          value={password}
          onChangeText={setPassword}
          secureTextEntry
        />

        <TouchableOpacity 
          style={styles.button} 
          onPress={handleSignUp}
          disabled={loading}
        >
          {loading ? (
            <ActivityIndicator color="#fff" />
          ) : (
            <Text style={styles.buttonText}>SIGN UP</Text>
          )}
        </TouchableOpacity>

        <Link href="/(auth)/sign-in" asChild>
          <TouchableOpacity style={styles.link}>
            <Text style={styles.linkText}>Already have account? Sign In</Text>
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
    marginBottom: 12,
    textAlign: "center",
  },
  subtitle: {
    fontSize: 16,
    color: "#94A3B8",
    marginBottom: 24,
    textAlign: "center",
  },
  debugBox: {
    backgroundColor: "#1E3A5F",
    padding: 10,
    borderRadius: 8,
    marginBottom: 20,
  },
  debugText: {
    color: "#00FF00",
    fontSize: 12,
    textAlign: "center",
  },
  input: {
    backgroundColor: "#1E293B",
    padding: 16,
    borderRadius: 12,
    color: "white",
    fontSize: 16,
    marginBottom: 16,
  },
  codeInput: {
    textAlign: "center",
    fontSize: 24,
    letterSpacing: 8,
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

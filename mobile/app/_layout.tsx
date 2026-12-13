import { GluestackUIProvider } from "@/components/ui/gluestack-ui-provider";
import '@/global.css';
import { Stack } from "expo-router";
import { SafeAreaProvider } from "react-native-safe-area-context";
import { AuthProvider, CartProvider, WishlistProvider } from "../context";
import * as Linking from 'expo-linking';
import { StripeProvider } from "@/utils/stripe";
import { isFirebaseConfigured } from "../firebaseConfig";
import { View, Text, StyleSheet } from "react-native";

export default function RootLayout() {
  const urlScheme = Linking.createURL('/');
  const stripeKey = process.env.EXPO_PUBLIC_STRIPE_PUBLISHABLE_KEY;
  const appContent = (
    <GluestackUIProvider mode="light">
      <AuthProvider>
        <CartProvider>
          <WishlistProvider>
            <Stack>
              <Stack.Screen name="(tabs)" options={{ headerShown: false }} />
              <Stack.Screen name="(auth)" options={{ headerShown: false }} />
              <Stack.Screen name="(auth)/login" options={{ headerShown: true, title: "Login" }} />
              <Stack.Screen name="(auth)/register" options={{ headerShown: true, title: "Register" }} />
              <Stack.Screen name="index" options={{ headerShown: false }} />
              <Stack.Screen name="product/[id]" options={{ headerShown: false }} />
              <Stack.Screen name="checkout" options={{ headerShown: false }} />
              <Stack.Screen name="orders/index" options={{ headerShown: true, title: "Orders" }} />
              <Stack.Screen name="orders/[id]" options={{ headerShown: true, title: "Order" }} />
            </Stack>
          </WishlistProvider>
        </CartProvider>
      </AuthProvider>
    </GluestackUIProvider>
  );

  return (
    <SafeAreaProvider>
      {!isFirebaseConfigured ? (
        <View style={styles.container}>
          <Text style={styles.title}>Amazon Clone</Text>
          <Text style={styles.message}>App installed successfully, but backend setup is incomplete.</Text>
          <Text style={styles.detail}>Firebase configuration is missing. Add the Firebase Android API key, App ID, Project ID, Auth Domain and Messaging Sender ID in the build environment, then rebuild to enable sign-in, products, cart and orders.</Text>
        </View>
      ) : stripeKey ? (
        <StripeProvider publishableKey={stripeKey} urlScheme={urlScheme}>
          {appContent}
        </StripeProvider>
      ) : (
        appContent
      )}
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#fff', alignItems: 'center', justifyContent: 'center', padding: 28 },
  title: { fontSize: 28, fontWeight: '700', color: '#111827', marginBottom: 16 },
  message: { fontSize: 17, fontWeight: '600', textAlign: 'center', color: '#111827', marginBottom: 12 },
  detail: { fontSize: 14, lineHeight: 22, textAlign: 'center', color: '#4B5563' },
});

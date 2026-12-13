import React, { createContext, useState, useContext, useEffect } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { User } from '../types';

interface AuthContextType {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password?: string) => Promise<void>;
  register: (userData: Partial<User>) => Promise<void>;
  logout: () => Promise<void>;
  updateUser: (data: Partial<User>) => Promise<void>;
}
const AuthContext = createContext<AuthContextType | undefined>(undefined);
const USER_KEY = '@amazon_demo_user';

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    AsyncStorage.getItem(USER_KEY).then(raw => {
      if (raw) setUser(JSON.parse(raw) as User);
    }).catch(() => {}).finally(() => setIsLoading(false));
  }, []);

  const persist = async (next: User | null) => {
    setUser(next);
    if (next) await AsyncStorage.setItem(USER_KEY, JSON.stringify(next));
    else await AsyncStorage.removeItem(USER_KEY);
  };

  const login = async (email: string, password?: string) => {
    if (!email.trim()) throw new Error('Email or mobile number is required');
    if (!password?.trim()) throw new Error('Password is required');
    const current = user?.email === email ? user : null;
    await persist(current || {
      id: 'demo-user',
      email: email.trim(),
      name: email.includes('@') ? email.split('@')[0] : 'Demo User',
      phone: email.includes('@') ? null : email.trim(),
      addresses: [],
    });
  };

  const register = async (userData: Partial<User>) => {
    if (!userData.email?.trim()) throw new Error('Email or mobile number is required');
    const next: User = {
      id: 'demo-user',
      email: userData.email.trim(),
      name: userData.name?.trim() || 'Demo User',
      phone: userData.phone || null,
      addresses: [],
    };
    await persist(next);
  };

  const logout = async () => { await persist(null); };
  const updateUser = async (data: Partial<User>) => {
    if (user) await persist({ ...user, ...data });
  };

  return <AuthContext.Provider value={{ user, isAuthenticated: !!user, isLoading, login, register, logout, updateUser }}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within an AuthProvider');
  return context;
};

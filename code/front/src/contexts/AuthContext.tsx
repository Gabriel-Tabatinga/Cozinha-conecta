'use client';

import React from 'react';
import { api } from '@/lib/api';
import { useRouter } from 'next/navigation';

type UserInfo = { name?: string; username: string; role: string };
type AuthContextType = {
  user: UserInfo | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
};

const AuthContext = React.createContext<AuthContextType>({
  user: null,
  loading: true,
  login: async () => {},
  logout: async () => {},
});

const LS_KEY = 'cc:user';

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = React.useState<UserInfo | null>(null);
  const [loading, setLoading] = React.useState(true);
  const router = useRouter();

  React.useEffect(() => {
    if (typeof window !== 'undefined') {
      const saved = localStorage.getItem(LS_KEY);
      if (saved) setUser(JSON.parse(saved));
    }
    setLoading(false);
  }, []);

  async function login(username: string, password: string) {
    const data = await api.post<{ token?: string; name?: string; username: string; role: string }, { username: string; password: string }>(
      '/auth/login',
      { username, password }
    );
    const u = { name: data.name, username: data.username, role: String(data.role) };
    setUser(u);
    if (typeof window !== 'undefined') localStorage.setItem(LS_KEY, JSON.stringify(u));
  }

  async function logout() {
    try {
      await api.post('/auth/logout');
    } finally {
      setUser(null);
      if (typeof window !== 'undefined') localStorage.removeItem(LS_KEY);
      router.push('/login');
    }
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return React.useContext(AuthContext);
}
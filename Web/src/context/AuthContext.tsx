import React, { createContext, useContext, useEffect, useState } from 'react';
import { adminApi } from '../api/adminApi';
import {
  clearStoredAuth,
  extractErrorMessage,
  getStoredTokens,
  setStoredTokens,
  STORAGE_KEYS,
} from '../api/client';
import type { UserMetadata } from '../types/api';

interface AuthContextValue {
  user: UserMetadata | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserMetadata | null>(() => {
    const raw = localStorage.getItem(STORAGE_KEYS.USER);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UserMetadata;
    } catch {
      return null;
    }
  });
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const { accessToken } = getStoredTokens();
    if (!accessToken) {
      setIsLoading(false);
      return;
    }

    adminApi
      .getMe()
      .then((res) => {
        if (res.data && res.data.role?.toUpperCase() === 'ADMIN') {
          setUser(res.data);
          localStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(res.data));
        } else {
          clearStoredAuth();
          setUser(null);
        }
      })
      .catch(() => {
        clearStoredAuth();
        setUser(null);
      })
      .finally(() => setIsLoading(false));

    const handleForceLogout = () => {
      setUser(null);
    };
    window.addEventListener('sfood-auth-logout', handleForceLogout);
    return () => window.removeEventListener('sfood-auth-logout', handleForceLogout);
  }, []);

  const login = async (email: string, password: string) => {
    try {
      const res = await adminApi.login(email, password);
      const data = res.data;
      if (!data?.accessToken || !data?.user) {
        throw new Error(res.message || 'Phản hồi đăng nhập không hợp lệ.');
      }
      if (data.user.role?.toUpperCase() !== 'ADMIN') {
        throw new Error(
          `Tài khoản này có quyền "${data.user.role}", không phải ADMIN. Vui lòng đăng nhập bằng tài khoản Quản trị viên.`
        );
      }
      setStoredTokens(data.accessToken, data.refreshToken);
      localStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(data.user));
      setUser(data.user);
    } catch (err) {
      throw new Error(extractErrorMessage(err));
    }
  };

  const logout = () => {
    clearStoredAuth();
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        isLoading,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}

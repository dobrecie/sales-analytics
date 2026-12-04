import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { SESSION_CHECK_EVENT, TOKEN_KEY, USER_KEY } from '../api/apiClient';
import { profileApi } from '../api/authApi';
import { queryKeys } from '../api/queryKeys';
import type { AuthResponse, SessionUser } from '../types';
import { AuthContext } from './AuthContext';

function readStoredUser(): SessionUser | null {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as SessionUser) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  // Читаем сессию синхронно при инициализации — без «мигания» редиректа на /login
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState<SessionUser | null>(readStoredUser);

  const login = useCallback((response: AuthResponse) => {
    const sessionUser: SessionUser = {
      id: response.userId,
      login: response.login,
      fullName: response.fullName,
      role: response.role,
      managerId: response.managerId,
    };
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(sessionUser));
    setToken(response.token);
    setUser(sessionUser);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setToken(null);
    setUser(null);
    queryClient.clear();
  }, [queryClient]);

  const updateUser = useCallback((patch: Partial<SessionUser>) => {
    setUser((prev) => {
      if (!prev) return prev;
      const next = { ...prev, ...patch };
      localStorage.setItem(USER_KEY, JSON.stringify(next));
      return next;
    });
  }, []);

  // Администратор может сменить пользователю роль/ФИО, пока тот в системе. Сверяем сессию с сервером
  // при возврате на вкладку, раз в минуту и после любого 403 — меню и доступные страницы обновятся сами.
  const { refetch: refetchProfile } = useQuery({
    queryKey: queryKeys.profile,
    queryFn: async () => {
      const profile = await profileApi.get();
      const stored = readStoredUser();
      if (
        stored &&
        (profile.role !== stored.role || profile.managerId !== stored.managerId || profile.fullName !== stored.fullName)
      ) {
        updateUser({ role: profile.role, managerId: profile.managerId, fullName: profile.fullName });
        void queryClient.invalidateQueries({ predicate: (q) => q.queryKey[0] !== queryKeys.profile[0] });
      }
      return profile;
    },
    enabled: !!token,
    refetchOnWindowFocus: true,
    refetchInterval: 60_000,
  });

  useEffect(() => {
    if (!token) return;
    const onCheck = () => void refetchProfile();
    window.addEventListener(SESSION_CHECK_EVENT, onCheck);
    return () => window.removeEventListener(SESSION_CHECK_EVENT, onCheck);
  }, [token, refetchProfile]);

  const value = useMemo(
    () => ({ user, token, login, logout, updateUser }),
    [user, token, login, logout, updateUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

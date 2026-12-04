import { createContext, useContext } from 'react';
import type { AuthResponse, SessionUser } from '../types';

export interface AuthContextType {
  user: SessionUser | null;
  token: string | null;
  login: (response: AuthResponse) => void;
  logout: () => void;
  updateUser: (patch: Partial<SessionUser>) => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}

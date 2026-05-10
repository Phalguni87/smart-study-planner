import { createContext, useContext, useMemo, useState } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem('study_token'));
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('study_user') || 'null'));

  const saveSession = (payload) => {
    localStorage.setItem('study_token', payload.token);
    localStorage.setItem('study_user', JSON.stringify(payload.user));
    setToken(payload.token);
    setUser(payload.user);
  };

  const login = async (credentials) => {
    const { data } = await api.post('/auth/login', credentials);
    saveSession(data);
  };

  const signup = async (values) => {
    const { data } = await api.post('/auth/signup', values);
    saveSession(data);
  };

  const logout = () => {
    localStorage.removeItem('study_token');
    localStorage.removeItem('study_user');
    setToken(null);
    setUser(null);
  };

  const value = useMemo(() => ({ token, user, login, signup, logout, isAuthenticated: Boolean(token) }), [token, user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);

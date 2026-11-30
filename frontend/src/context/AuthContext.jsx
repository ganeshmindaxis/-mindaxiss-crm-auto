import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      api.get('/auth/me')
        .then((res) => {
          if (res && res.data) {
            setUser(res.data);
          }
        })
        .catch(() => {
          localStorage.clear();
          setUser(null);
        })
        .finally(() => setLoading(false));
    } else {
      setLoading(false);
    }
  }, []);

  const login = async (arg1, arg2, arg3) => {
    let email, password, tenantSlug;
    if (typeof arg1 === 'object' && arg1 !== null) {
      email = arg1.email;
      password = arg1.password;
      tenantSlug = arg1.tenantSlug;
    } else {
      email = arg1;
      password = arg2;
      tenantSlug = arg3;
    }

    const params = tenantSlug ? `?slug=${encodeURIComponent(tenantSlug)}` : '';
    const res = await api.post(`/auth/login${params}`, { email, password });
    if (res && res.data) {
      localStorage.setItem('token', res.data.accessToken);
      if (res.data.refreshToken) {
        localStorage.setItem('refreshToken', res.data.refreshToken);
      }
      setUser(res.data);
      return { success: true, data: res.data };
    }
    return { success: false, message: res?.message || 'Login failed' };
  };

  const onboard = async (payload) => {
    const res = await api.post('/tenants/onboard', payload);
    if (res && res.data) {
      localStorage.setItem('token', res.data.accessToken);
      if (res.data.refreshToken) {
        localStorage.setItem('refreshToken', res.data.refreshToken);
      }
      setUser(res.data);
      return { success: true, data: res.data };
    }
    return { success: false, message: res?.message || 'Onboarding failed' };
  };

  const logout = () => {
    const refreshToken = localStorage.getItem('refreshToken');
    if (refreshToken) {
      api.post('/auth/logout', { refreshToken }).catch(() => {});
    }
    localStorage.clear();
    setUser(null);
    window.location.href = '/login';
  };

  const isAuthenticated = !!user || !!localStorage.getItem('token');

  return (
    <AuthContext.Provider value={{ user, isAuthenticated, loading, login, onboard, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);

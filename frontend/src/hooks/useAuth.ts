'use client';

import { useState, useEffect, useCallback } from 'react';
import { getMe, getAuthStatus } from '@/lib/api';

interface AuthState {
  isLogin: boolean;
  userId: number | null;
  nickname: string;
  loading: boolean;
}

export function useAuth() {
  const [auth, setAuth] = useState<AuthState>({
    isLogin: false,
    userId: null,
    nickname: '',
    loading: true,
  });

  const refresh = useCallback(async () => {
    const token = typeof window !== 'undefined'
      ? localStorage.getItem('tuku-token')
      : null;
    if (!token) {
      setAuth({ isLogin: false, userId: null, nickname: '', loading: false });
      return;
    }

    try {
      const res = await getMe();
      if (res.code === 200 && res.data) {
        setAuth({
          isLogin: res.data.isLogin,
          userId: res.data.userId,
          nickname: res.data.nickname || '',
          loading: false,
        });
      } else {
        localStorage.removeItem('tuku-token');
        setAuth({ isLogin: false, userId: null, nickname: '', loading: false });
      }
    } catch {
      // Token might be expired
      localStorage.removeItem('tuku-token');
      setAuth({ isLogin: false, userId: null, nickname: '', loading: false });
    }
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  return { ...auth, refresh };
}

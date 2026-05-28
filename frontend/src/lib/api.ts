import axios from 'axios';
import type {
  ApiResponse,
  AttractionEntity,
  GenerationRequest,
  GenerationStatus,
  ItineraryEntity,
  PageResult,
  TravelItinerary,
} from './types';

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/v1',
  timeout: 120000,
  headers: { 'Content-Type': 'application/json' },
});

// Inject token from localStorage
api.interceptors.request.use((config) => {
  if (typeof window !== 'undefined') {
    const token = localStorage.getItem('tuku-token');
    if (token) {
      config.headers['tuku-token'] = token;
    }
  }
  return config;
});

// Response unwrapper
api.interceptors.response.use(
  (res) => res,
  (err) => {
    // Show error message from backend
    const msg = err.response?.data?.message || err.message || '网络错误';
    if (typeof window !== 'undefined' && msg !== '请先登录') {
      import('antd').then(({ message }) => message.error(msg));
    }
    if (err.response?.status === 401) {
      if (typeof window !== 'undefined') {
        localStorage.removeItem('tuku-token');
        const currentPath = window.location.pathname + window.location.search;
        window.location.href = '/login?returnUrl=' + encodeURIComponent(currentPath);
      }
    }
    // For 403, just return the error - page should display the message
    return Promise.reject(err);
    return Promise.reject(err);
  }
);

// ============================================
// Auth
// ============================================
export async function phoneLogin(phone: string, smsCode: string) {
  const { data } = await api.post<ApiResponse<{ token: string; userId: number }>>(
    '/auth/phone-login',
    { phone, smsCode }
  );
  if (data.code === 200 && data.data?.token) {
    localStorage.setItem('tuku-token', data.data.token);
  }
  return data;
}

export async function register(phone: string, smsCode: string) {
  const { data } = await api.post<ApiResponse<{ token: string; userId: number }>>(
    '/auth/register',
    { phone, smsCode }
  );
  if (data.code === 200 && data.data?.token) {
    localStorage.setItem('tuku-token', data.data.token);
  }
  return data;
}

export async function getMe() {
  const { data } = await api.get<ApiResponse<{ userId: number; nickname: string; isLogin: boolean }>>(
    '/auth/me'
  );
  return data;
}

export async function getAuthStatus() {
  const { data } = await api.get<ApiResponse<{ isLogin: boolean }>>(
    '/auth/status'
  );
  return data;
}

export async function logout() {
  const { data } = await api.post<ApiResponse<any>>('/auth/logout');
  localStorage.removeItem('tuku-token');
  return data;
}

export async function retryItinerary(id: number) {
  const { data } = await api.post<ApiResponse<ItineraryEntity>>(`/itineraries/${id}/retry`);
  return data;
}

export async function favoriteItinerary(id: number) {
  const { data } = await api.post<ApiResponse<{ favorited: boolean }>>(`/itineraries/${id}/favorite`);
  return data;
}

export async function unfavoriteItinerary(id: number) {
  const { data } = await api.delete<ApiResponse<{ favorited: boolean }>>(`/itineraries/${id}/favorite`);
  return data;
}

export async function getFavoriteStatus(id: number) {
  const { data } = await api.get<ApiResponse<{ favorited: boolean }>>(`/itineraries/${id}/favorite/status`);
  return data;
}

export async function setPublic(id: number, isPublic: boolean) {
  const { data } = await api.put<ApiResponse<any>>(`/itineraries/${id}/public`, null, { params: { isPublic } });
  return data;
}

export async function deleteItinerary(id: number) {
  const { data } = await api.delete<ApiResponse<any>>(`/itineraries/${id}`);
  return data;
}

// ============================================
// Destinations
// ============================================
export async function getDestinations(page = 1, size = 20, city?: string) {
  const { data } = await api.get<ApiResponse<PageResult<AttractionEntity>>>(
    '/destinations',
    { params: { page, size, city } }
  );
  return data;
}

export async function getAttractionById(id: number) {
  const { data } = await api.get<ApiResponse<AttractionEntity>>(
    `/destinations/${id}`
  );
  return data;
}

export async function searchDestinations(q: string, page = 1, size = 20) {
  const { data } = await api.get<ApiResponse<PageResult<AttractionEntity>>>(
    '/destinations/search',
    { params: { q, page, size } }
  );
  return data;
}

// ============================================
// Itineraries
// ============================================
export async function generateItinerary(request: GenerationRequest) {
  const { data } = await api.post<ApiResponse<ItineraryEntity>>(
    '/itineraries/generate',
    request
  );
  return data;
}

export async function getItinerary(id: number) {
  const { data } = await api.get<ApiResponse<ItineraryEntity>>(
    `/itineraries/${id}`
  );
  return data;
}

export async function getItineraryHtml(id: number) {
  const { data } = await api.get<string>(`/itineraries/${id}/html`);
  return data;
}

export async function getGenerationStatus(id: number) {
  const { data } = await api.get<ApiResponse<GenerationStatus>>(
    `/itineraries/${id}/status`
  );
  return data;
}

export async function getPublicItineraries(page = 1, size = 12) {
  const { data } = await api.get<ApiResponse<PageResult<ItineraryEntity>>>(
    '/itineraries/public',
    { params: { page, size } }
  );
  return data;
}

export async function getMyItineraries(page = 1, size = 10) {
  const { data } = await api.get<ApiResponse<PageResult<ItineraryEntity>>>(
    '/itineraries/mine',
    { params: { page, size } }
  );
  return data;
}

// ============================================
// Maps / Weather / Images
// ============================================
export async function searchPoi(keywords: string, city = '全国', limit = 10) {
  const { data } = await api.get<ApiResponse<any[]>>('/maps/poi/search', {
    params: { keywords, city, limit },
  });
  return data;
}

export async function getWeatherForecast(cityCode: string, days = 7) {
  const { data } = await api.get<ApiResponse<any>>('/weather/forecast', {
    params: { cityCode, days },
  });
  return data;
}

export async function searchImages(
  query: string,
  count = 5,
  orientation = 'landscape'
) {
  const { data } = await api.get<ApiResponse<string[]>>('/images/search', {
    params: { query, count, orientation },
  });
  return data;
}

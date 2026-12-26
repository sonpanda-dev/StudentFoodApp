import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';

export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || 'https://sfood-backend.onrender.com'
).replace(/\/+$/, '');

const STORAGE_KEYS = {
  ACCESS_TOKEN: 'sfood_admin_access_token',
  REFRESH_TOKEN: 'sfood_admin_refresh_token',
  USER: 'sfood_admin_user',
};

// Dọn key cũ nếu trước đó người dùng từng chuyển sang localhost
try {
  localStorage.removeItem('sfood_admin_api_base_url');
} catch {
  // ignore storage errors
}

/**
 * Trong môi trường Vite Dev, đi qua reverse proxy same-origin (/api, /actuator).
 * Khi deploy Production, gọi trực tiếp API_BASE_URL trên Render.
 */
export function getEffectiveAxiosBaseUrl(): string {
  return import.meta.env.DEV ? '' : API_BASE_URL;
}

export function getStoredTokens() {
  return {
    accessToken: localStorage.getItem(STORAGE_KEYS.ACCESS_TOKEN),
    refreshToken: localStorage.getItem(STORAGE_KEYS.REFRESH_TOKEN),
  };
}

export function setStoredTokens(accessToken: string, refreshToken?: string) {
  localStorage.setItem(STORAGE_KEYS.ACCESS_TOKEN, accessToken);
  if (refreshToken) {
    localStorage.setItem(STORAGE_KEYS.REFRESH_TOKEN, refreshToken);
  }
}

export function clearStoredAuth() {
  localStorage.removeItem(STORAGE_KEYS.ACCESS_TOKEN);
  localStorage.removeItem(STORAGE_KEYS.REFRESH_TOKEN);
  localStorage.removeItem(STORAGE_KEYS.USER);
}

export const apiClient = axios.create({
  baseURL: getEffectiveAxiosBaseUrl(),
  timeout: 90000, // 90s để chờ Render Free cold-start khi cần
  headers: {
    'Content-Type': 'application/json',
  },
});

// Attach Bearer token
apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  config.baseURL = getEffectiveAxiosBaseUrl();
  const { accessToken } = getStoredTokens();
  if (accessToken && config.headers) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

// Auto refresh JWT on 401
let isRefreshing = false;
let pendingQueue: Array<{
  resolve: (token: string) => void;
  reject: (err: unknown) => void;
}> = [];

const processQueue = (error: unknown, token: string | null = null) => {
  pendingQueue.forEach((prom) => {
    if (error) prom.reject(error);
    else if (token) prom.resolve(token);
  });
  pendingQueue = [];
};

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };

    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      !originalRequest.url?.includes('/api/v1/auth/login') &&
      !originalRequest.url?.includes('/api/v1/auth/refresh-token')
    ) {
      const { refreshToken } = getStoredTokens();
      if (!refreshToken) {
        clearStoredAuth();
        window.dispatchEvent(new Event('sfood-auth-logout'));
        return Promise.reject(error);
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          pendingQueue.push({
            resolve: (newToken: string) => {
              if (originalRequest.headers) {
                originalRequest.headers.Authorization = `Bearer ${newToken}`;
              }
              resolve(apiClient(originalRequest));
            },
            reject,
          });
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const res = await axios.post(`${getEffectiveAxiosBaseUrl()}/api/v1/auth/refresh-token`, {
          refreshToken,
        });
        const newAccess = res.data?.data?.accessToken;
        const newRefresh = res.data?.data?.refreshToken;
        if (!newAccess) throw new Error('Refresh token failed');

        setStoredTokens(newAccess, newRefresh);
        processQueue(null, newAccess);

        if (originalRequest.headers) {
          originalRequest.headers.Authorization = `Bearer ${newAccess}`;
        }
        return apiClient(originalRequest);
      } catch (refreshError) {
        processQueue(refreshError, null);
        clearStoredAuth();
        window.dispatchEvent(new Event('sfood-auth-logout'));
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(error);
  }
);

export function extractErrorMessage(err: unknown, fallback = 'Đã xảy ra lỗi kết nối máy chủ.'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string; error?: string } | undefined;
    if (data?.message) return data.message;
    if (err.code === 'ECONNABORTED') {
      return 'Hết thời gian chờ (máy chủ đang khởi động lại, vui lòng thử lại sau vài giây).';
    }
    if (!err.response) {
      return 'Không thể kết nối đến máy chủ SFood. Vui lòng kiểm tra kết nối mạng và thử lại.';
    }
    return `Lỗi HTTP ${err.response.status}: ${data?.error || err.message}`;
  }
  if (err instanceof Error) return err.message;
  return fallback;
}

export { STORAGE_KEYS };

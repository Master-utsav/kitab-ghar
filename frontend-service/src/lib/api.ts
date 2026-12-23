import axios, { type AxiosError, type InternalAxiosRequestConfig } from "axios";
import type {
  ApiResponse,
  AuthResponse,
  BookDto,
  BookPayload,
  CreatePaymentPayload,
  LoginPayload,
  NewBookNotificationPayload,
  OtpMailPayload,
  PaymentDto,
  PaymentStatus,
  SignupPayload,
  UpdateUserPayload,
  UserDto,
  UserRole,
  WelcomeMailPayload,
} from "@/types/api";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL?.replace(/\/$/, "") ||
  "http://localhost:8080";

export const TOKEN_STORAGE_KEY = "kitabghar_access_token";
export const REFRESH_STORAGE_KEY = "kitabghar_refresh_token";

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (typeof window !== "undefined") {
    const token = localStorage.getItem(TOKEN_STORAGE_KEY);
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

let isRefreshing = false;
let pendingQueue: Array<{
  resolve: (token: string) => void;
  reject: (error: unknown) => void;
}> = [];

function processQueue(error: unknown, token: string | null) {
  pendingQueue.forEach((p) => {
    if (error || !token) {
      p.reject(error);
    } else {
      p.resolve(token);
    }
  });
  pendingQueue = [];
}

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & {
      _retry?: boolean;
    };

    const isAuthRoute =
      originalRequest?.url?.includes("/api/v1/user/auth/login") ||
      originalRequest?.url?.includes("/api/v1/user/auth/signup") ||
      originalRequest?.url?.includes("/api/v1/user/auth/refresh");

    if (
      error.response?.status === 401 &&
      !originalRequest?._retry &&
      !isAuthRoute &&
      typeof window !== "undefined"
    ) {
      const refreshToken = localStorage.getItem(REFRESH_STORAGE_KEY);
      if (!refreshToken) {
        return Promise.reject(error);
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          pendingQueue.push({
            resolve: (token) => {
              originalRequest.headers.Authorization = `Bearer ${token}`;
              resolve(api(originalRequest));
            },
            reject,
          });
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const { data } = await axios.post<ApiResponse<AuthResponse>>(
          `${API_BASE_URL}/api/v1/user/auth/refresh`,
          { refreshToken },
          { headers: { "Content-Type": "application/json" } }
        );
        const newAccess = data.object.accessToken;
        const newRefresh = data.object.refreshToken;
        localStorage.setItem(TOKEN_STORAGE_KEY, newAccess);
        localStorage.setItem(REFRESH_STORAGE_KEY, newRefresh);
        originalRequest.headers.Authorization = `Bearer ${newAccess}`;
        processQueue(null, newAccess);
        return api(originalRequest);
      } catch (refreshError) {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
        localStorage.removeItem(REFRESH_STORAGE_KEY);
        processQueue(refreshError, null);
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(error);
  }
);

// --- User & Auth Service ---
export const userApi = {
  signup: (payload: SignupPayload) =>
    api.post<ApiResponse<UserDto>>("/api/v1/user/auth/signup", payload),
  login: (payload: LoginPayload) =>
    api.post<ApiResponse<AuthResponse>>("/api/v1/user/auth/login", payload),
  refresh: (refreshToken: string) =>
    api.post<ApiResponse<AuthResponse>>("/api/v1/user/auth/refresh", {
      refreshToken,
    }),
  me: () => api.get<ApiResponse<UserDto>>("/api/v1/user/me"),
  getById: (userId: number) =>
    api.get<ApiResponse<UserDto>>(`/api/v1/user/${userId}`),
  update: (userId: number, payload: UpdateUserPayload) =>
    api.put<ApiResponse<UserDto>>(`/api/v1/user/${userId}`, payload),
  delete: (userId: number) =>
    api.delete<ApiResponse<void>>(`/api/v1/user/${userId}`),
  adminAll: () => api.get<ApiResponse<UserDto[]>>("/api/v1/user/admin/all"),
  adminUpdateRole: (userId: number, role: UserRole) =>
    api.patch<ApiResponse<UserDto>>(`/api/v1/user/admin/${userId}/role`, {
      role,
    }),
};

// --- OTP Service ---
export const otpApi = {
  send: (userId: number) =>
    api.post<ApiResponse<string>>("/api/v1/otp/send-otp", { userId }),
  verify: (userId: number, otp: string) =>
    api.post<ApiResponse<boolean>>("/api/v1/otp/verify-otp", { userId, otp }),
  adminCleanupExpired: () =>
    api.delete<ApiResponse<void>>("/api/v1/otp/admin/cleanup-expired"),
};

// --- Book Service ---
export const bookApi = {
  list: () => api.get<ApiResponse<BookDto[]>>("/api/v1/books"),
  getById: (bookId: number) =>
    api.get<ApiResponse<BookDto>>(`/api/v1/books/${bookId}`),
  byCategory: (category: string) =>
    api.get<ApiResponse<BookDto[]>>(
      `/api/v1/books/category/${encodeURIComponent(category)}`
    ),
  search: (title: string) =>
    api.get<ApiResponse<BookDto[]>>("/api/v1/books/search", {
      params: { title },
    }),
  create: (payload: BookPayload) =>
    api.post<ApiResponse<BookDto>>("/api/v1/books", payload),
  update: (bookId: number, payload: BookPayload) =>
    api.put<ApiResponse<BookDto>>(`/api/v1/books/${bookId}`, payload),
  updateStock: (bookId: number, quantity: number) =>
    api.patch<ApiResponse<BookDto>>(`/api/v1/books/${bookId}/stock`, null, {
      params: { quantity },
    }),
  delete: (bookId: number) =>
    api.delete<ApiResponse<void>>(`/api/v1/books/${bookId}`),
};

// --- Payment Service ---
export const paymentApi = {
  create: (payload: CreatePaymentPayload) =>
    api.post<ApiResponse<PaymentDto>>("/api/v1/payments", payload),
  my: () => api.get<ApiResponse<PaymentDto[]>>("/api/v1/payments/my"),
  getById: (paymentId: number) =>
    api.get<ApiResponse<PaymentDto>>(`/api/v1/payments/${paymentId}`),
  byOrder: (orderId: string) =>
    api.get<ApiResponse<PaymentDto[]>>(
      `/api/v1/payments/order/${encodeURIComponent(orderId)}`
    ),
  adminAll: () =>
    api.get<ApiResponse<PaymentDto[]>>("/api/v1/payments/admin/all"),
  adminUpdateStatus: (paymentId: number, status: PaymentStatus) =>
    api.patch<ApiResponse<PaymentDto>>(
      `/api/v1/payments/admin/${paymentId}/status`,
      { status }
    ),
};

// --- Mail Service ---
export const mailApi = {
  sendOtp: (payload: OtpMailPayload) =>
    api.post<ApiResponse<string>>("/mail/auth/send-otp", payload),
  sendWelcome: (payload: WelcomeMailPayload) =>
    api.post<ApiResponse<string>>("/mail/user/welcome", payload),
  sendNewBookNotification: (payload: NewBookNotificationPayload) =>
    api.post<ApiResponse<string>>("/mail/admin/new-book-notification", payload),
};

export type ResponseStatus = "SUCCESS" | "PENDING" | "ERROR";
export type UserRole = "ADMIN" | "USER";
export type AuthProvider = "LOCAL" | "GOOGLE" | "GITHUB";
export type PaymentStatus = "PENDING" | "COMPLETED" | "FAILED" | "REFUNDED";
export type PaymentMethod = "CARD" | "UPI" | "NET_BANKING" | "WALLET" | "COD";

export interface ApiResponse<T> {
  httpStatus: string;
  responseStatus: ResponseStatus;
  message: string;
  object: T;
}

export interface UserDto {
  userId: number;
  userName: string;
  email: string;
  role: UserRole;
  authProvider: AuthProvider;
  isEmailVerified: boolean;
  isDeleted: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserDto;
}

export interface SignupPayload {
  userName: string;
  email: string;
  password: string;
}

export interface LoginPayload {
  userNameOrEmail: string;
  password: string;
}

export interface UpdateUserPayload {
  userName?: string;
  email?: string;
  password?: string;
}

export interface BookDto {
  bookId: number;
  title: string;
  author: string;
  isbn: string;
  description?: string;
  category?: string;
  price: number;
  stockQuantity: number;
  coverImageUrl?: string;
  isDeleted?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface BookPayload {
  title: string;
  author: string;
  isbn: string;
  description?: string;
  category?: string;
  price: number;
  stockQuantity: number;
  coverImageUrl?: string;
}

export interface PaymentDto {
  paymentId: number;
  orderId: string;
  userId: number;
  bookId?: number;
  amount: number;
  currency: string;
  paymentMethod: PaymentMethod;
  status: PaymentStatus;
  transactionReference: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreatePaymentPayload {
  orderId: string;
  bookId?: number;
  amount: number;
  currency?: string;
  paymentMethod: PaymentMethod;
}

export interface OtpMailPayload {
  to: string;
  otp: string;
  userName?: string;
  subject?: string;
}

export interface WelcomeMailPayload {
  to: string;
  userName: string;
}

export interface NewBookNotificationPayload {
  to?: string;
  recipients?: string[];
  bookTitle: string;
  author: string;
  isbn?: string;
  price?: number;
  category?: string;
  addedBy?: string;
}

import { clsx, type ClassValue } from "clsx";
import { twMerge } from "tailwind-merge";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

export function formatCurrency(amount: number, currency = "INR") {
  try {
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency,
      maximumFractionDigits: 2,
    }).format(amount);
  } catch {
    return `${currency} ${Number(amount).toFixed(2)}`;
  }
}

export function formatDate(dateString?: string) {
  if (!dateString) return "—";
  try {
    return new Intl.DateTimeFormat("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    }).format(new Date(dateString));
  } catch {
    return dateString;
  }
}

export function extractErrorMessage(err: unknown, fallback = "Something went wrong") {
  if (typeof err === "object" && err !== null) {
    const maybeAxios = err as {
      response?: { data?: { message?: string; object?: Record<string, string> | null } };
      message?: string;
    };
    const data = maybeAxios.response?.data;
    if (data?.message) {
      if (data.object && typeof data.object === "object") {
        const details = Object.values(data.object).filter(Boolean).join(", ");
        if (details) return `${data.message}: ${details}`;
      }
      return data.message;
    }
    if (maybeAxios.message) return maybeAxios.message;
  }
  return fallback;
}

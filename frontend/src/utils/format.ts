import { format, isToday } from "date-fns";

const inr = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 2, minimumFractionDigits: 0 });
export const formatINR = (n: number) => inr.format(n);
export const formatTime = (iso: string) => format(new Date(iso), "h:mm a");
export const formatDate = (iso: string) => format(new Date(iso), "d MMM yyyy");
export const formatDateTime = (iso: string) => format(new Date(iso), "d MMM yyyy, h:mm a");
export const formatSmart = (iso: string) => (isToday(new Date(iso)) ? `Today, ${formatTime(iso)}` : formatDateTime(iso));
export function minutesSince(iso: string, now = Date.now()) {
  const m = Math.max(0, Math.floor((now - new Date(iso).getTime()) / 60000));
  return m < 60 ? `${m} min ago` : `${Math.floor(m / 60)}h ${m % 60}m ago`;
}
export const uid = (p: string) => `${p}-${Date.now().toString(36)}${Math.random().toString(36).slice(2, 7)}`;
export const initials = (name: string) => name.split(" ").map((s) => s[0] ?? "").join("").slice(0, 2).toUpperCase();

import type { Order, OrderStatus, Payment, PaymentStatus } from "@/types";

export const ORDER_FLOW: OrderStatus[] = ["PLACED", "ACCEPTED", "PREPARING", "READY", "SERVED"];

export function orderTotal(order: Order): number {
  return order.items
    .filter((i) => i.status === "ACTIVE")
    .reduce((sum, i) => sum + i.price * i.quantity, 0);
}

export function amountPaid(payments: Payment[], orderId: string): number {
  return payments.filter((p) => p.orderId === orderId).reduce((s, p) => s + p.amount, 0);
}

export function paymentStatusFor(total: number, paid: number): PaymentStatus {
  if (paid <= 0) return "UNPAID";
  if (paid >= total) return "PAID";
  return "PARTIALLY_PAID";
}

/** Returns an error message, or null when the amount can be recorded. */
export function validatePaymentAmount(amount: number, outstanding: number): string | null {
  if (!Number.isFinite(amount) || amount <= 0) return "Enter an amount greater than zero";
  if (amount > outstanding + 1e-9) return "Amount cannot exceed the outstanding balance";
  return null;
}

export const canCancel = (s: OrderStatus) => s === "PLACED" || s === "ACCEPTED";
export const canModifyItems = (s: OrderStatus) => s === "PLACED" || s === "ACCEPTED" || s === "PREPARING";
export const isActiveOrder = (s: OrderStatus) => s !== "SERVED" && s !== "CANCELLED";

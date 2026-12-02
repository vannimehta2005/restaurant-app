import type { OrderStatus, PaymentStatus, TableStatus } from "@/types";
import { cn } from "@/lib/utils";

const ORDER: Record<OrderStatus, string> = {
  PLACED: "bg-info-soft text-info",
  ACCEPTED: "bg-violet-soft text-violet",
  PREPARING: "bg-warning-soft text-warning",
  READY: "bg-success-soft text-success",
  SERVED: "bg-neutral-strong text-primary-foreground",
  CANCELLED: "bg-danger-soft text-destructive",
};
const PAYMENT: Record<PaymentStatus, string> = {
  UNPAID: "border-destructive/30 text-destructive",
  PARTIALLY_PAID: "border-warning/40 text-warning",
  PAID: "border-success/40 text-success",
};
const TABLE: Record<TableStatus, string> = {
  AVAILABLE: "bg-success-soft text-success",
  OCCUPIED: "bg-warning-soft text-warning",
  RESERVED: "bg-info-soft text-info",
};

const base = "inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-2.5 py-0.5 text-xs font-semibold tracking-wide";

export function OrderStatusBadge({ status, className }: { status: OrderStatus; className?: string }) {
  return <span className={cn(base, ORDER[status], className)}><span className="size-1.5 rounded-full bg-current" />{status}</span>;
}
export function PaymentStatusBadge({ status }: { status: PaymentStatus }) {
  return <span className={cn(base, "border bg-card", PAYMENT[status])}>{status.replace("_", " ")}</span>;
}
export function TableStatusBadge({ status }: { status: TableStatus }) {
  return <span className={cn(base, TABLE[status])}>{status}</span>;
}
export function RoleBadge({ role }: { role: string }) {
  return <span className={cn(base, "bg-secondary text-secondary-foreground")}>{role}</span>;
}

/*
 * Backend JSON  ->  the types the pages already use (src/types).
 * The backend uses numeric ids and its own field names; the pages use string ids.
 * All the renaming happens here, so no page needs to know about the backend's shapes.
 */
import type {
  Category, DiningTable, HistoryEvent, HistoryEventType, MenuItem, Order, OrderItem, Payment,
  PaymentMethod, Role, User,
} from "@/types";

// ---------- shapes sent by the Spring Boot backend ----------
export interface UserDto { userId: number; fullName: string; email: string; role: Role; phone: string | null; isActive: boolean; createdAt: string }
export interface WaiterOptionDto { userId: number; fullName: string }
export interface LoginResponseDto { token: string; tokenType: string; expiresInMinutes: number; user: UserDto }
export interface TableDto { tableId: number; tableNumber: string; capacity: number; tableStatus: DiningTable["status"] }
export interface CategoryDto { categoryId: number; categoryName: string; description: string | null; isActive: boolean }
export interface MenuItemDto { itemId: number; categoryId: number; itemName: string; description: string | null; price: number; isAvailable: boolean }
export interface OrderItemDto {
  orderItemId: number; menuItemId: number; itemName: string; quantity: number; unitPrice: number; itemTotal: number;
  specialInstructions: string | null; itemStatus: "ACTIVE" | "VOIDED"; voidReason: string | null; addedAt: string;
}
export interface OrderDto {
  orderId: number; orderNumber: string; tableId: number; tableNumber: string; createdById: number; createdByName: string;
  assignedChefId: number | null; assignedChefName: string | null; orderStatus: Order["status"];
  paymentStatus?: string; totalAmount: number; paidAmount?: number; outstandingAmount?: number; notes: string | null;
  placedAt: string; acceptedAt: string | null; preparingAt: string | null; readyAt: string | null;
  servedAt: string | null; cancelledAt: string | null; items: OrderItemDto[];
}
export interface OrderSummaryDto {
  orderId: number; orderNumber: string; tableId: number; tableNumber: string; createdByName: string;
  assignedChefName: string | null; orderStatus: Order["status"]; paymentStatus?: string; totalAmount: number;
  itemCount: number; notes: string | null; placedAt: string;
}
export interface PaymentDto {
  paymentId: number; orderId: number; amount: number; paymentMethod: PaymentMethod;
  transactionReference: string | null; recordedById: number; recordedByName: string; paymentTime: string;
}
export interface EventDto {
  eventId: number; eventType: string; oldValue: string | null; newValue: string | null; eventDescription: string;
  performedById: number; performedByName: string; eventTime: string;
}
export interface CollaboratorDto { userId: number; fullName: string }

// ---------- helpers ----------
const id = (n: number | string) => String(n);

/** "2026-12-02T14:18:22.123456" -> keep only 3 fraction digits so every browser can parse it. */
export const iso = (s: string): string => s.replace(/(\.\d{3})\d+/, "$1");
const isoOrNull = (s: string | null | undefined) => (s ? iso(s) : null);

/** Backend table numbers are text ("5"). The pages use a number. */
export function tableNumberOf(text: string): number {
  const n = parseInt(String(text).replace(/\D+/g, ""), 10);
  return Number.isFinite(n) ? n : 0;
}

// ---------- mappers ----------
export const toUser = (d: UserDto): User => ({
  id: id(d.userId), name: d.fullName, email: d.email, phone: d.phone ?? "", role: d.role,
  active: d.isActive, createdAt: iso(d.createdAt), password: "",
});

export const toTable = (d: TableDto): DiningTable => ({
  id: id(d.tableId), number: tableNumberOf(d.tableNumber), capacity: d.capacity, status: d.tableStatus,
});

export const toCategory = (d: CategoryDto): Category => ({
  id: id(d.categoryId), name: d.categoryName, description: d.description ?? "", active: d.isActive,
});

export const toMenuItem = (d: MenuItemDto): MenuItem => ({
  id: id(d.itemId), name: d.itemName, description: d.description ?? "", categoryId: id(d.categoryId),
  price: Number(d.price), available: d.isAvailable,
});

export const toOrderItem = (d: OrderItemDto): OrderItem => ({
  id: id(d.orderItemId), menuItemId: id(d.menuItemId), name: d.itemName, price: Number(d.unitPrice),
  quantity: d.quantity, instructions: d.specialInstructions ?? "", status: d.itemStatus,
  voidReason: d.voidReason, addedAt: iso(d.addedAt), addedBy: "",
});

export const toOrder = (d: OrderDto, collaboratorIds: string[]): Order => ({
  id: id(d.orderId), number: d.orderNumber, tableId: id(d.tableId), waiterId: id(d.createdById),
  chefId: d.assignedChefId == null ? null : id(d.assignedChefId), collaboratorIds,
  items: d.items.map(toOrderItem), notes: d.notes ?? "", status: d.orderStatus, createdAt: iso(d.placedAt),
  acceptedAt: isoOrNull(d.acceptedAt), preparingAt: isoOrNull(d.preparingAt), readyAt: isoOrNull(d.readyAt),
  servedAt: isoOrNull(d.servedAt), cancelledAt: isoOrNull(d.cancelledAt),
});

export const toPayment = (d: PaymentDto): Payment => ({
  id: id(d.paymentId), orderId: id(d.orderId), amount: Number(d.amount), method: d.paymentMethod,
  reference: d.transactionReference ?? "", createdAt: iso(d.paymentTime), recordedBy: id(d.recordedById),
});

function eventType(d: EventDto): HistoryEventType {
  switch (d.eventType) {
    case "ORDER_CREATED": return "CREATED";
    case "ORDER_ACCEPTED": return "ACCEPTED";
    case "STATUS_CHANGED": return d.newValue === "READY" ? "READY" : "PREPARING";
    case "ORDER_SERVED": return "SERVED";
    case "ORDER_CANCELLED": return "CANCELLED";
    case "ITEM_ADDED": return "ITEM_ADDED";
    case "ITEM_UPDATED": return "ITEM_UPDATED";
    case "ITEM_VOIDED": return "ITEM_VOIDED";
    case "PAYMENT_RECORDED": return "PAYMENT";
    case "COLLABORATOR_ADDED": return "COLLABORATOR_ADDED";
    case "COLLABORATOR_REMOVED": return "COLLABORATOR_REMOVED";
    default: return "ITEM_UPDATED";
  }
}

export const toEvent = (orderId: string, d: EventDto): HistoryEvent => ({
  id: id(d.eventId), orderId, type: eventType(d), description: d.eventDescription,
  userId: id(d.performedById), at: iso(d.eventTime),
});

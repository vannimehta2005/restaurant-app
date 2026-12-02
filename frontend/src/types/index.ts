// Domain types. Shapes mirror what a future Spring Boot API would return (DTOs).
export type Role = "MANAGER" | "WAITER" | "CHEF";
export type TableStatus = "AVAILABLE" | "OCCUPIED" | "RESERVED";
export type OrderStatus = "PLACED" | "ACCEPTED" | "PREPARING" | "READY" | "SERVED" | "CANCELLED";
export type PaymentStatus = "UNPAID" | "PARTIALLY_PAID" | "PAID";
export type PaymentMethod = "CASH" | "UPI" | "CARD" | "OTHER";
export type OrderItemStatus = "ACTIVE" | "VOIDED";

export interface User {
  id: string;
  name: string;
  email: string;
  phone: string;
  role: Role;
  active: boolean;
  createdAt: string;
  password: string; // mock only — never stored client-side once a backend exists
}

export interface DiningTable {
  id: string;
  number: number;
  capacity: number;
  status: TableStatus;
}

export interface Category {
  id: string;
  name: string;
  description: string;
  active: boolean;
}

export interface MenuItem {
  id: string;
  name: string;
  description: string;
  categoryId: string;
  price: number;
  available: boolean;
}

export interface OrderItem {
  id: string;
  menuItemId: string;
  name: string;
  price: number;
  quantity: number;
  instructions: string;
  status: OrderItemStatus;
  voidReason: string | null;
  addedAt: string;
  addedBy: string;
}

export interface Order {
  id: string;
  number: string;
  tableId: string;
  waiterId: string;
  chefId: string | null;
  collaboratorIds: string[];
  items: OrderItem[];
  notes: string;
  status: OrderStatus;
  createdAt: string;
  acceptedAt: string | null;
  preparingAt: string | null;
  readyAt: string | null;
  servedAt: string | null;
  cancelledAt: string | null;
}

export interface Payment {
  id: string;
  orderId: string;
  amount: number;
  method: PaymentMethod;
  reference: string;
  createdAt: string;
  recordedBy: string;
}

export type HistoryEventType =
  | "CREATED" | "ACCEPTED" | "PREPARING" | "READY" | "SERVED" | "ITEM_ADDED"
  | "ITEM_UPDATED" | "ITEM_VOIDED" | "PAYMENT" | "COLLABORATOR_ADDED" | "COLLABORATOR_REMOVED" | "CANCELLED";

export interface HistoryEvent {
  id: string;
  orderId: string;
  type: HistoryEventType;
  description: string;
  userId: string;
  at: string;
}

export interface CartLine {
  key: string;
  menuItemId: string;
  name: string;
  price: number;
  quantity: number;
  instructions: string;
}

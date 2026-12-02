import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import type { CartLine, Category, DiningTable, HistoryEvent, MenuItem, Order, Payment, PaymentMethod, Role, User } from "@/types";
import { api, errorMessage } from "@/api/client";
import {
  tableNumberOf, toCategory, toEvent, toMenuItem, toOrder, toPayment, toTable, toUser,
  type CategoryDto, type CollaboratorDto, type EventDto, type MenuItemDto, type OrderDto, type OrderSummaryDto,
  type PaymentDto, type TableDto, type UserDto, type WaiterOptionDto,
} from "@/api/mappers";
import { useAuth } from "./AuthContext";

/*
 * Single source of truth for every dashboard - now filled from the Spring Boot backend.
 *
 *  - The pages still read `state` (staff, tables, menu, orders, payments, history) exactly as before.
 *  - Every action (createOrder, acceptOrder, ...) now calls the REST API and returns a Promise.
 *    On success the data is reloaded, so every dashboard shows what the server really holds.
 *  - The server decides who may do what (e.g. only ONE chef can accept an order). The messages
 *    it sends back are shown to the user.
 *  - There is no live push, so the data is re-fetched every few seconds and when the tab is focused.
 *
 * What is loaded depends on the role (the backend only allows each role to see its own data):
 *   MANAGER: users, tables, menu, ALL orders (+ payments, history)
 *   WAITER : tables, waiter names, menu, own/collaborating orders (+ payments, history)
 *   CHEF   : menu, incoming (unassigned) orders and orders assigned to this chef
 */
export interface RestaurantState {
  staff: User[];
  tables: DiningTable[];
  categories: Category[];
  menuItems: MenuItem[];
  orders: Order[];
  payments: Payment[];
  history: HistoryEvent[];
  /** id -> name for people who appear in orders/history but are not in `staff` (e.g. a waiter sees chef names). */
  names: Record<string, string>;
}

export type ActionResult = { ok: true; id?: string } | { ok: false; error: string };

type StaffInput = Pick<User, "name" | "email" | "phone" | "role"> & { password?: string };

interface Ctx {
  state: RestaurantState | null;
  /** Set when the first load failed (for example the backend is not running). */
  loadError: string | null;
  refresh: (forceOrderIds?: string[]) => Promise<void>;
  addStaff: (input: StaffInput & { password: string }) => Promise<ActionResult>;
  updateStaff: (id: string, input: StaffInput) => Promise<ActionResult>;
  toggleStaff: (id: string) => Promise<ActionResult>;
  addTable: (number: number, capacity: number) => Promise<ActionResult>;
  updateTable: (id: string, number: number, capacity: number) => Promise<ActionResult>;
  setTableStatus: (id: string, status: DiningTable["status"]) => Promise<ActionResult>;
  deleteTable: (id: string) => Promise<ActionResult>;
  saveCategory: (c: Omit<Category, "id"> & { id?: string }) => Promise<ActionResult>;
  toggleCategory: (id: string) => Promise<ActionResult>;
  deleteCategory: (id: string) => Promise<ActionResult>;
  saveMenuItem: (m: Omit<MenuItem, "id"> & { id?: string }) => Promise<ActionResult>;
  toggleMenuItem: (id: string) => Promise<ActionResult>;
  createOrder: (tableId: string, lines: CartLine[], notes: string, userId: string) => Promise<ActionResult>;
  acceptOrder: (orderId: string, chefId: string) => Promise<ActionResult>;
  startPreparing: (orderId: string, chefId: string) => Promise<ActionResult>;
  markReady: (orderId: string, chefId: string) => Promise<ActionResult>;
  markServed: (orderId: string, userId: string) => Promise<ActionResult>;
  cancelOrder: (orderId: string, userId: string, reason: string) => Promise<ActionResult>;
  addItems: (orderId: string, lines: CartLine[], userId: string) => Promise<ActionResult>;
  voidItem: (orderId: string, itemId: string, reason: string, userId: string) => Promise<ActionResult>;
  addCollaborator: (orderId: string, waiterId: string, userId: string) => Promise<ActionResult>;
  removeCollaborator: (orderId: string, waiterId: string, userId: string) => Promise<ActionResult>;
  recordPayment: (orderId: string, amount: number, method: PaymentMethod, reference: string, userId: string) => Promise<ActionResult>;
}

const RestaurantContext = createContext<Ctx | null>(null);

const POLL_MS = 8000;
const PARALLEL = 6;

/** Everything we know about one order, so unchanged orders are not downloaded again on every refresh. */
interface OrderBundle {
  signature: string;
  order: Order;
  table: DiningTable;
  payments: Payment[];
  events: HistoryEvent[];
  names: Array<[string, string]>;
}

/** Runs `fn` over `items`, at most `limit` at a time. */
async function mapPool<T, R>(items: T[], limit: number, fn: (item: T) => Promise<R>): Promise<R[]> {
  const out: R[] = new Array(items.length);
  let next = 0;
  const worker = async () => {
    while (next < items.length) {
      const i = next++;
      out[i] = await fn(items[i] as T);
    }
  };
  await Promise.all(Array.from({ length: Math.min(limit, items.length) }, worker));
  return out;
}

const signatureOf = (s: OrderSummaryDto) =>
  [s.orderStatus, s.paymentStatus ?? "", s.totalAmount, s.itemCount, s.assignedChefName ?? "", s.notes ?? ""].join("|");

async function loadOrderBundle(role: Role, summary: OrderSummaryDto): Promise<OrderBundle> {
  const oid = summary.orderId;
  const detail = await api.get<OrderDto>(`/api/orders/${oid}`);
  const names: Array<[string, string]> = [[String(detail.createdById), detail.createdByName]];
  if (detail.assignedChefId != null && detail.assignedChefName) names.push([String(detail.assignedChefId), detail.assignedChefName]);

  let collaborators: CollaboratorDto[] = [];
  let payments: PaymentDto[] = [];
  let events: EventDto[] = [];
  if (role !== "CHEF") {
    [collaborators, payments, events] = await Promise.all([
      api.get<CollaboratorDto[]>(`/api/orders/${oid}/collaborators`),
      (detail.paidAmount ?? 0) > 0 ? api.get<PaymentDto[]>(`/api/orders/${oid}/payments`) : Promise.resolve([] as PaymentDto[]),
      api.get<EventDto[]>(`/api/orders/${oid}/history`),
    ]);
  }
  collaborators.forEach((c) => names.push([String(c.userId), c.fullName]));
  payments.forEach((p) => names.push([String(p.recordedById), p.recordedByName]));
  events.forEach((e) => names.push([String(e.performedById), e.performedByName]));

  const order = toOrder(detail, collaborators.map((c) => String(c.userId)));
  return {
    signature: signatureOf(summary),
    order,
    // Chefs may not list tables, so a minimal table is built from the order itself.
    table: { id: String(detail.tableId), number: tableNumberOf(detail.tableNumber), capacity: 0, status: "OCCUPIED" },
    payments: payments.map(toPayment),
    events: events.map((e) => toEvent(order.id, e)),
    names,
  };
}

const stubWaiter = (w: WaiterOptionDto): User => ({
  id: String(w.userId), name: w.fullName, email: "", phone: "", role: "WAITER", active: true, createdAt: "", password: "",
});

export function RestaurantProvider({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  const role = user?.role ?? null;
  const userId = user?.id ?? null;

  const [state, setState] = useState<RestaurantState | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);

  const stateRef = useRef<RestaurantState | null>(null);
  const cache = useRef(new Map<string, OrderBundle>());
  const session = useRef(0);          // changes when the signed-in user changes, so old responses are ignored
  const chain = useRef<Promise<void>>(Promise.resolve());
  const waiting = useRef(0);

  const loadAll = useCallback(async (r: Role, force: Set<string>, mySession: number) => {
    // 1. lists everyone needs
    const common = Promise.all([api.get<CategoryDto[]>("/api/categories"), api.get<MenuItemDto[]>("/api/menu-items")]);
    // 2. lists that depend on the role
    const staffP = r === "MANAGER" ? api.get<UserDto[]>("/api/users")
      : r === "WAITER" ? api.get<WaiterOptionDto[]>("/api/users/waiters") : Promise.resolve([]);
    const tablesP = r === "CHEF" ? Promise.resolve([] as TableDto[]) : api.get<TableDto[]>("/api/tables");
    const summariesP: Promise<OrderSummaryDto[]> =
      r === "MANAGER" ? api.get<OrderSummaryDto[]>("/api/orders")
        : r === "WAITER" ? api.get<OrderSummaryDto[]>("/api/orders/my-orders")
          : Promise.all([api.get<OrderSummaryDto[]>("/api/orders/unassigned"), api.get<OrderSummaryDto[]>("/api/orders/assigned-to-me")])
            .then(([a, b]) => [...a, ...b]);

    const [[cats, menu], staffRaw, tablesRaw, summariesRaw] = await Promise.all([common, staffP, tablesP, summariesP]);

    // the same order can appear in two lists
    const summaries = [...new Map(summariesRaw.map((s) => [String(s.orderId), s])).values()];

    // 3. download only the orders that are new or changed (or were just acted on)
    const todo = summaries.filter((s) => {
      const key = String(s.orderId);
      const hit = cache.current.get(key);
      return !hit || hit.signature !== signatureOf(s) || force.has(key);
    });
    const loaded = await mapPool(todo, PARALLEL, (s) => loadOrderBundle(r, s));
    if (mySession !== session.current) return; // user changed meanwhile

    loaded.forEach((b) => cache.current.set(b.order.id, b));
    const live = new Set(summaries.map((s) => String(s.orderId)));
    [...cache.current.keys()].forEach((k) => { if (!live.has(k)) cache.current.delete(k); });

    // 4. build the state the pages read
    const bundles = summaries.map((s) => cache.current.get(String(s.orderId))).filter((b): b is OrderBundle => !!b);
    const names: Record<string, string> = {};
    bundles.forEach((b) => b.names.forEach(([id, name]) => { names[id] = name; }));

    const staff: User[] = r === "MANAGER" ? (staffRaw as UserDto[]).map(toUser)
      : r === "WAITER" ? (staffRaw as WaiterOptionDto[]).map(stubWaiter) : [];
    staff.forEach((u) => { names[u.id] = u.name; });

    const tables: DiningTable[] = r === "CHEF"
      ? [...new Map(bundles.map((b) => [b.table.id, b.table])).values()]
      : tablesRaw.map(toTable);

    const orders = bundles.map((b) => b.order).sort((a, b) => a.createdAt.localeCompare(b.createdAt));
    const next: RestaurantState = {
      staff,
      tables: tables.sort((a, b) => a.number - b.number),
      categories: cats.map(toCategory),
      menuItems: menu.map(toMenuItem),
      orders,
      payments: bundles.flatMap((b) => b.payments),
      history: bundles.flatMap((b) => b.events).sort((a, b) => a.at.localeCompare(b.at)),
      names,
    };
    stateRef.current = next;
    setState(next);
    setLoadError(null);
  }, []);

  /** Reloads the data. Calls are queued so two reloads never overlap. */
  const refresh = useCallback((forceOrderIds: string[] = []) => {
    if (!role) return Promise.resolve();
    const mySession = session.current;
    waiting.current += 1;
    const run = chain.current
      .then(() => loadAll(role, new Set(forceOrderIds), mySession))
      .catch((e: unknown) => {
        // Keep showing the last good data; only the first load shows a full error.
        if (mySession === session.current && !stateRef.current) setLoadError(errorMessage(e));
      })
      .finally(() => { waiting.current -= 1; });
    chain.current = run;
    return run;
  }, [role, loadAll]);

  // Start loading when someone signs in, clear everything when they sign out.
  useEffect(() => {
    session.current += 1;
    cache.current.clear();
    stateRef.current = null;
    setState(null);
    setLoadError(null);
    if (!role) return;
    void refresh();
    const tick = () => { if (document.visibilityState === "visible" && waiting.current === 0) void refresh(); };
    const timer = window.setInterval(tick, POLL_MS);
    document.addEventListener("visibilitychange", tick);
    return () => { window.clearInterval(timer); document.removeEventListener("visibilitychange", tick); };
  }, [role, userId, refresh]);

  const value = useMemo<Ctx>(() => {
    /** Runs one API call, then reloads. Turns errors into { ok: false, error }. */
    const act = async (call: () => Promise<string | void>, force: string[] = []): Promise<ActionResult> => {
      try {
        const id = await call();
        await refresh(force);
        return id ? { ok: true, id } : { ok: true };
      } catch (e) {
        void refresh(force); // the server may know something we do not (e.g. another chef accepted first)
        return { ok: false, error: errorMessage(e) };
      }
    };
    const cur = () => stateRef.current;
    const num = (id: string) => Number(id);
    const itemBody = (l: CartLine) => ({ menuItemId: num(l.menuItemId), quantity: l.quantity, specialInstructions: l.instructions.trim() || undefined });

    return {
      state, loadError, refresh,

      addStaff: (i) => act(async () => {
        await api.post("/api/users", { fullName: i.name.trim(), email: i.email.trim(), password: i.password, role: i.role, phone: i.phone.trim() || undefined });
      }),
      updateStaff: (id, i) => act(async () => {
        await api.put(`/api/users/${id}`, { fullName: i.name.trim(), email: i.email.trim(), phone: i.phone.trim() || undefined, newPassword: i.password || undefined });
      }),
      toggleStaff: (id) => act(async () => {
        const u = cur()?.staff.find((x) => x.id === id);
        await api.patch(`/api/users/${id}/status`, { isActive: !(u?.active ?? true) });
      }),

      addTable: (n, c) => act(async () => { await api.post("/api/tables", { tableNumber: String(n), capacity: c }); }),
      updateTable: (id, n, c) => act(async () => { await api.put(`/api/tables/${id}`, { tableNumber: String(n), capacity: c }); }),
      setTableStatus: (id, s) => act(async () => { await api.patch(`/api/tables/${id}/status`, { tableStatus: s }); }),
      deleteTable: (id) => act(async () => { await api.delete(`/api/tables/${id}`); }),

      saveCategory: (c) => act(async () => {
        const body = { categoryName: c.name.trim(), description: c.description.trim() || undefined };
        if (c.id) {
          await api.put(`/api/categories/${c.id}`, body);
          const was = cur()?.categories.find((x) => x.id === c.id)?.active;
          if (was !== undefined && was !== c.active) await api.patch(`/api/categories/${c.id}/status`, { isActive: c.active });
        } else {
          const created = await api.post<CategoryDto>("/api/categories", body);
          if (!c.active) await api.patch(`/api/categories/${created.categoryId}/status`, { isActive: false });
        }
      }),
      toggleCategory: (id) => act(async () => {
        const cat = cur()?.categories.find((x) => x.id === id);
        await api.patch(`/api/categories/${id}/status`, { isActive: !(cat?.active ?? true) });
      }),
      deleteCategory: (id) => act(async () => { await api.delete(`/api/categories/${id}`); }),

      saveMenuItem: (m) => act(async () => {
        const body = { categoryId: num(m.categoryId), itemName: m.name.trim(), description: m.description.trim() || undefined, price: m.price };
        if (m.id) {
          await api.put(`/api/menu-items/${m.id}`, body);
          const was = cur()?.menuItems.find((x) => x.id === m.id)?.available;
          if (was !== undefined && was !== m.available) await api.patch(`/api/menu-items/${m.id}/availability`, { isAvailable: m.available });
        } else {
          const created = await api.post<MenuItemDto>("/api/menu-items", body);
          if (!m.available) await api.patch(`/api/menu-items/${created.itemId}/availability`, { isAvailable: false });
        }
      }),
      toggleMenuItem: (id) => act(async () => {
        const item = cur()?.menuItems.find((x) => x.id === id);
        await api.patch(`/api/menu-items/${id}/availability`, { isAvailable: !(item?.available ?? true) });
      }),

      createOrder: (tableId, lines, notes) => act(async () => {
        const o = await api.post<OrderDto>("/api/orders", { tableId: num(tableId), notes: notes.trim() || undefined, items: lines.map(itemBody) });
        return String(o.orderId); // the new order is not cached yet, so the reload below fetches it
      }),
      acceptOrder: (orderId) => act(async () => { await api.patch(`/api/orders/${orderId}/accept`); }, [orderId]),
      startPreparing: (orderId) => act(async () => { await api.patch(`/api/orders/${orderId}/status`, { orderStatus: "PREPARING" }); }, [orderId]),
      markReady: (orderId) => act(async () => { await api.patch(`/api/orders/${orderId}/status`, { orderStatus: "READY" }); }, [orderId]),
      markServed: (orderId) => act(async () => { await api.patch(`/api/orders/${orderId}/serve`); }, [orderId]),
      cancelOrder: (orderId, _u, reason) => act(async () => { await api.patch(`/api/orders/${orderId}/cancel`, { reason: reason.trim() || undefined }); }, [orderId]),
      addItems: (orderId, lines) => act(async () => {
        let added = 0;
        for (const l of lines) {
          try { await api.post(`/api/orders/${orderId}/items`, itemBody(l)); added += 1; }
          catch (e) {
            const prefix = added > 0 ? `${added} of ${lines.length} items were added. ` : "";
            throw new Error(`${prefix}${l.name}: ${errorMessage(e)}`);
          }
        }
      }, [orderId]),
      voidItem: (orderId, itemId, reason) => act(async () => { await api.patch(`/api/orders/${orderId}/items/${itemId}/void`, { reason: reason.trim() }); }, [orderId]),
      addCollaborator: (orderId, waiterId) => act(async () => { await api.post(`/api/orders/${orderId}/collaborators`, { userId: num(waiterId) }); }, [orderId]),
      removeCollaborator: (orderId, waiterId) => act(async () => { await api.delete(`/api/orders/${orderId}/collaborators/${waiterId}`); }, [orderId]),
      recordPayment: (orderId, amount, method, reference) => act(async () => {
        await api.post(`/api/orders/${orderId}/payments`, { amount, paymentMethod: method, transactionReference: reference.trim() || undefined });
      }, [orderId]),
    };
  }, [state, loadError, refresh]);

  return <RestaurantContext.Provider value={value}>{children}</RestaurantContext.Provider>;
}

export function useRestaurant() {
  const ctx = useContext(RestaurantContext);
  if (!ctx) throw new Error("useRestaurant must be used inside RestaurantProvider");
  return ctx;
}

/** For pages rendered inside a role layout, where data has already loaded. */
export function useRestaurantData() {
  const ctx = useRestaurant();
  if (!ctx.state) throw new Error("Restaurant data not loaded");
  return { ...ctx, state: ctx.state };
}

import { useMemo } from "react";
import { useRestaurantData } from "@/context/RestaurantContext";
import type { Order } from "@/types";
import { amountPaid, orderTotal, paymentStatusFor } from "@/utils/order";

/** Derived read helpers shared by every page (names, totals, payment status). */
export function useLookups() {
  const { state } = useRestaurantData();
  return useMemo(() => {
    const staffName = (id: string | null) => (id ? state.staff.find((u) => u.id === id)?.name ?? state.names[id] ?? "—" : "Unassigned");
    const tableNo = (id: string) => state.tables.find((t) => t.id === id)?.number ?? "?";
    const finance = (o: Order) => {
      const total = orderTotal(o);
      const paid = amountPaid(state.payments, o.id);
      return { total, paid, outstanding: Math.max(0, total - paid), status: paymentStatusFor(total, paid) };
    };
    const activeOrderForTable = (tableId: string) =>
      [...state.orders].reverse().find((o) => o.tableId === tableId && o.status !== "CANCELLED" && (o.status !== "SERVED" || finance(o).status !== "PAID"));
    const itemCount = (o: Order) => o.items.filter((i) => i.status === "ACTIVE").reduce((s, i) => s + i.quantity, 0);
    return { staffName, tableNo, finance, activeOrderForTable, itemCount };
  }, [state]);
}

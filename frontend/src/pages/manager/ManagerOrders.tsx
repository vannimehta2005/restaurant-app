import { useState } from "react";
import { useNavigate } from "@tanstack/react-router";
import { ClipboardList } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { OrderStatusBadge, PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order } from "@/types";
import { formatINR, formatSmart } from "@/utils/format";

const TABS = ["ALL", "PLACED", "ACCEPTED", "PREPARING", "READY", "SERVED", "CANCELLED"];

export function ManagerOrders() {
  const { state } = useRestaurantData();
  const { tableNo, staffName, finance } = useLookups();
  const navigate = useNavigate();
  const [tab, setTab] = useState("ALL");
  const [q, setQ] = useState("");
  const open = (o: Order) => navigate({ to: "/manager/orders/$orderId", params: { orderId: o.id } });
  const rows = state.orders
    .filter((o) => tab === "ALL" || o.status === tab)
    .filter((o) => { const s = q.trim().toLowerCase(); return !s || o.number.toLowerCase().includes(s) || `table ${tableNo(o.tableId)}`.includes(s) || staffName(o.waiterId).toLowerCase().includes(s) || staffName(o.chefId).toLowerCase().includes(s); })
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  return (
    <div className="space-y-6">
      <PageHeader title="Orders" description="Every order across the restaurant." />
      <Tabs value={tab} onValueChange={setTab}>
        <TabsList className="h-auto flex-wrap">{TABS.map((t) => <TabsTrigger key={t} value={t}>{t === "ALL" ? "All" : t[0] + t.slice(1).toLowerCase()} ({t === "ALL" ? state.orders.length : state.orders.filter((o) => o.status === t).length})</TabsTrigger>)}</TabsList>
      </Tabs>
      <SearchBar value={q} onChange={setQ} placeholder="Search order no., table, waiter or chef…" />
      <DataTable rows={rows} rowKey={(o) => o.id} onRowClick={open} empty={<EmptyState icon={ClipboardList} title="No orders found" />}
        columns={[
          { key: "n", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
          { key: "t", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
          { key: "w", header: "Waiter", cell: (o) => staffName(o.waiterId) },
          { key: "c", header: "Chef", cell: (o) => staffName(o.chefId) },
          { key: "a", header: "Amount", cell: (o) => formatINR(finance(o).total) },
          { key: "s", header: "Status", cell: (o) => <OrderStatusBadge status={o.status} /> },
          { key: "p", header: "Payment", cell: (o) => <PaymentStatusBadge status={finance(o).status} /> },
          { key: "at", header: "Time", cell: (o) => formatSmart(o.createdAt) },
          { key: "v", header: "", cell: (o) => <Button size="sm" variant="outline" onClick={(e) => { e.stopPropagation(); open(o); }}>View</Button> },
        ]} />
    </div>
  );
}

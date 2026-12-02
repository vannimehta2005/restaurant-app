import { useState } from "react";
import { Link, useNavigate } from "@tanstack/react-router";
import { ClipboardList } from "lucide-react";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { OrderStatusBadge, PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order } from "@/types";
import { formatINR, formatSmart } from "@/utils/format";

const STATUSES = ["PLACED", "ACCEPTED", "PREPARING", "READY", "SERVED", "CANCELLED"];

export function MyOrdersPage() {
  const { state } = useRestaurantData();
  const user = useCurrentUser();
  const { tableNo, finance, itemCount } = useLookups();
  const navigate = useNavigate();
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("ALL");
  const rows = state.orders
    .filter((o) => o.waiterId === user.id || o.collaboratorIds.includes(user.id))
    .filter((o) => status === "ALL" || o.status === status)
    .filter((o) => { const s = q.trim().toLowerCase(); return !s || o.number.toLowerCase().includes(s) || `table ${tableNo(o.tableId)}`.includes(s); })
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  const open = (o: Order) => navigate({ to: "/waiter/orders/$orderId", params: { orderId: o.id } });
  return (
    <div className="space-y-6">
      <PageHeader title="My Orders" description="Orders you created or collaborate on." actions={<Button asChild><Link to="/waiter/new-order">Create Order</Link></Button>} />
      <div className="flex flex-col gap-2 sm:flex-row">
        <div className="flex-1"><SearchBar value={q} onChange={setQ} placeholder="Search order no. or table…" /></div>
        <FilterDropdown label="Status" value={status} onChange={setStatus} options={[{ value: "ALL", label: "All statuses" }, ...STATUSES.map((s) => ({ value: s, label: s }))]} />
      </div>
      <DataTable rows={rows} rowKey={(o) => o.id} onRowClick={open}
        empty={<EmptyState icon={ClipboardList} title="No orders found" />}
        columns={[
          { key: "no", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
          { key: "table", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
          { key: "items", header: "Items", cell: (o) => itemCount(o) },
          { key: "total", header: "Total", cell: (o) => formatINR(finance(o).total) },
          { key: "status", header: "Status", cell: (o) => <OrderStatusBadge status={o.status} /> },
          { key: "pay", header: "Payment", cell: (o) => <PaymentStatusBadge status={finance(o).status} /> },
          { key: "at", header: "Created", cell: (o) => formatSmart(o.createdAt) },
          { key: "view", header: "", cell: (o) => <Button size="sm" variant="outline" onClick={(e) => { e.stopPropagation(); open(o); }}>View</Button> },
        ]} />
    </div>
  );
}

import { useState } from "react";
import { useNavigate } from "@tanstack/react-router";
import { Wallet } from "lucide-react";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/common/PageHeader";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order } from "@/types";
import { formatINR, formatSmart } from "@/utils/format";
import { PaymentModal } from "@/pages/shared/PaymentModal";

export function WaiterPayments() {
  const { state } = useRestaurantData();
  const { tableNo, finance } = useLookups();
  const navigate = useNavigate();
  const [payFor, setPayFor] = useState<Order | null>(null);
  const rows = state.orders.filter((o) => o.status === "SERVED").sort((a, b) => (b.servedAt ?? "").localeCompare(a.servedAt ?? ""));
  return (
    <div className="space-y-6">
      <PageHeader title="Payments" description="Served orders and their payment status." />
      <DataTable rows={rows} rowKey={(o) => o.id} onRowClick={(o) => navigate({ to: "/waiter/orders/$orderId", params: { orderId: o.id } })}
        empty={<EmptyState icon={Wallet} title="No served orders yet" />}
        columns={[
          { key: "n", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
          { key: "t", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
          { key: "tot", header: "Total", cell: (o) => formatINR(finance(o).total) },
          { key: "p", header: "Paid", cell: (o) => formatINR(finance(o).paid) },
          { key: "out", header: "Outstanding", cell: (o) => formatINR(finance(o).outstanding) },
          { key: "s", header: "Status", cell: (o) => <PaymentStatusBadge status={finance(o).status} /> },
          { key: "at", header: "Served", cell: (o) => (o.servedAt ? formatSmart(o.servedAt) : "—") },
          { key: "a", header: "", cell: (o) => finance(o).outstanding > 0 ? <Button size="sm" onClick={(e) => { e.stopPropagation(); setPayFor(o); }}>Record Payment</Button> : null },
        ]} />
      <PaymentModal order={payFor} open={!!payFor} onOpenChange={(o) => !o && setPayFor(null)} />
    </div>
  );
}

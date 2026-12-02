import { Link, useNavigate } from "@tanstack/react-router";
import { isToday } from "date-fns";
import { CheckCircle2, ChefHat, ClipboardList, Flame, PlusCircle, Utensils } from "lucide-react";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/common/PageHeader";
import { DashboardCard } from "@/components/common/DashboardCard";
import { Panel } from "@/components/common/Panel";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { OrderStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import { useLookups } from "@/hooks/use-lookups";
import { formatINR, formatSmart } from "@/utils/format";
import { isActiveOrder } from "@/utils/order";

export function WaiterDashboard() {
  const { state } = useRestaurantData();
  const user = useCurrentUser();
  const { tableNo, finance, activeOrderForTable } = useLookups();
  const navigate = useNavigate();
  const mine = state.orders.filter((o) => o.waiterId === user.id || o.collaboratorIds.includes(user.id));
  const count = (s: string) => mine.filter((o) => o.status === s).length;
  const recent = [...mine].sort((a, b) => b.createdAt.localeCompare(a.createdAt)).slice(0, 6);
  const occupied = state.tables.filter((t) => t.status === "OCCUPIED");
  return (
    <div className="space-y-6">
      <PageHeader title={`Hello, ${user.name.split(" ")[0]}`} description="Your floor at a glance."
        actions={<Button asChild><Link to="/waiter/new-order"><PlusCircle className="h-4 w-4" />Quick Create Order</Link></Button>} />
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        <DashboardCard label="My active orders" value={mine.filter((o) => isActiveOrder(o.status)).length} icon={ClipboardList} />
        <DashboardCard label="Waiting for kitchen" value={count("PLACED") + count("ACCEPTED")} icon={ChefHat} tone="info" />
        <DashboardCard label="Preparing" value={count("PREPARING")} icon={Flame} tone="warning" />
        <DashboardCard label="Ready to serve" value={count("READY")} icon={Utensils} tone="success" />
        <DashboardCard label="Served today" value={mine.filter((o) => o.status === "SERVED" && o.servedAt && isToday(new Date(o.servedAt))).length} icon={CheckCircle2} tone="neutral" />
      </div>
      <div className="grid gap-6 lg:grid-cols-3">
        <Panel title="Recent orders" className="lg:col-span-2">
          <DataTable rows={recent} rowKey={(o) => o.id} onRowClick={(o) => navigate({ to: "/waiter/orders/$orderId", params: { orderId: o.id } })}
            empty={<EmptyState icon={ClipboardList} title="No orders yet" />}
            columns={[
              { key: "n", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
              { key: "t", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
              { key: "tot", header: "Total", cell: (o) => formatINR(finance(o).total) },
              { key: "s", header: "Status", cell: (o) => <OrderStatusBadge status={o.status} /> },
              { key: "at", header: "Created", cell: (o) => formatSmart(o.createdAt) },
            ]} />
        </Panel>
        <Panel title="Occupied tables">
          {occupied.length === 0 ? <p className="text-sm text-muted-foreground">No occupied tables.</p> : (
            <div className="grid grid-cols-3 gap-2">
              {occupied.map((t) => { const o = activeOrderForTable(t.id); return (
                <button key={t.id} disabled={!o} onClick={() => o && navigate({ to: "/waiter/orders/$orderId", params: { orderId: o.id } })} className="rounded-lg border bg-warning-soft p-3 text-left">
                  <p className="font-semibold">T{t.number}</p><p className="text-xs text-muted-foreground">{o ? o.status : "—"}</p>
                </button>); })}
            </div>
          )}
        </Panel>
      </div>
    </div>
  );
}

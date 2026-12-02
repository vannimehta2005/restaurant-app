import { toast } from "sonner";
import { ChefHat, CheckCircle2, Flame, Inbox } from "lucide-react";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/common/PageHeader";
import { DashboardCard } from "@/components/common/DashboardCard";
import { EmptyState } from "@/components/common/EmptyState";
import { Instructions } from "@/components/common/Instructions";
import { OrderStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order } from "@/types";
import { minutesSince } from "@/utils/format";

type View = "dashboard" | "incoming" | "active" | "completed";

function useChefOrders() {
  const { state } = useRestaurantData();
  const me = useCurrentUser();
  const sort = (a: Order[]) => [...a].sort((x, y) => x.createdAt.localeCompare(y.createdAt));
  return {
    incoming: sort(state.orders.filter((o) => o.status === "PLACED" && !o.chefId)),
    active: sort(state.orders.filter((o) => o.chefId === me.id && (o.status === "ACCEPTED" || o.status === "PREPARING"))),
    completed: [...state.orders.filter((o) => o.chefId === me.id && (o.status === "READY" || o.status === "SERVED"))].sort((x, y) => (y.readyAt ?? "").localeCompare(x.readyAt ?? "")),
  };
}

function ChefOrderCard({ order }: { order: Order }) {
  const ctx = useRestaurantData();
  const me = useCurrentUser();
  const { tableNo, staffName } = useLookups();
  const act = async (pending: Promise<{ ok: boolean; error?: string }>, msg: string) => { const r = await pending; if (r.ok) toast.success(msg); else toast.error(r.error ?? "Failed"); };
  const mine = order.chefId === me.id;
  return (
    <div className="space-y-4 rounded-xl border bg-card p-5 shadow-sm">
      <div className="grid grid-cols-[minmax(0,1fr)_auto] items-start gap-3">
        <div className="min-w-0">
          <p className="text-2xl font-bold">Table {tableNo(order.tableId)}</p>
          <p className="text-sm text-muted-foreground">#{order.number} · {staffName(order.waiterId)} · {minutesSince(order.createdAt)}</p>
        </div>
        <OrderStatusBadge status={order.status} />
      </div>
      <ul className="space-y-3">
        {order.items.filter((i) => i.status === "ACTIVE").map((i) => (
          <li key={i.id} className="border-b pb-2 last:border-0">
            <p className="text-lg font-semibold"><span className="mr-2 text-primary">{i.quantity}×</span>{i.name}</p>
            {i.instructions && <Instructions text={i.instructions} size="lg" />}
          </li>
        ))}
      </ul>
      {order.notes && <Instructions text={`Order note: ${order.notes}`} size="lg" />}
      {order.status === "PLACED" && !order.chefId && <Button size="lg" className="w-full" onClick={() => act(ctx.acceptOrder(order.id, me.id), "Order accepted")}>Accept Order</Button>}
      {order.status === "PLACED" && order.chefId && !mine && <p className="text-sm text-muted-foreground">Taken by {staffName(order.chefId)}</p>}
      {mine && order.status === "ACCEPTED" && <Button size="lg" className="w-full" onClick={() => act(ctx.startPreparing(order.id, me.id), "Preparation started")}>Start Preparing</Button>}
      {mine && order.status === "PREPARING" && <Button size="lg" className="w-full" onClick={() => act(ctx.markReady(order.id, me.id), "Marked as ready")}>Mark as Ready</Button>}
      {order.status === "READY" && <p className="rounded-md bg-success-soft p-3 text-center font-medium text-success">Waiting for Waiter to Serve</p>}
      {order.status === "SERVED" && <p className="text-center text-sm text-muted-foreground">Served</p>}
    </div>
  );
}

function Grid({ orders, empty }: { orders: Order[]; empty: string }) {
  if (orders.length === 0) return <EmptyState icon={ChefHat} title={empty} />;
  return <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{orders.map((o) => <ChefOrderCard key={o.id} order={o} />)}</div>;
}

export function ChefPage({ view }: { view: View }) {
  const { incoming, active, completed } = useChefOrders();
  if (view === "incoming") return <div className="space-y-6"><PageHeader title="Incoming Orders" description="New orders waiting for a chef." /><Grid orders={incoming} empty="No incoming orders" /></div>;
  if (view === "active") return <div className="space-y-6"><PageHeader title="My Active Orders" description="Orders you're cooking." /><Grid orders={active} empty="Nothing on your station" /></div>;
  if (view === "completed") return <div className="space-y-6"><PageHeader title="Completed Orders" description="Orders you've finished." /><Grid orders={completed} empty="No completed orders yet" /></div>;
  return (
    <div className="space-y-6">
      <PageHeader title="Kitchen Dashboard" />
      <div className="grid gap-4 sm:grid-cols-3">
        <DashboardCard label="Incoming" value={incoming.length} icon={Inbox} tone="info" />
        <DashboardCard label="My active" value={active.length} icon={Flame} tone="warning" />
        <DashboardCard label="Completed" value={completed.length} icon={CheckCircle2} tone="success" />
      </div>
      <h2 className="text-lg font-semibold">My active orders</h2><Grid orders={active} empty="Nothing on your station" />
      <h2 className="text-lg font-semibold">Incoming</h2><Grid orders={incoming} empty="No incoming orders" />
    </div>
  );
}

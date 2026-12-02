import { useMemo } from "react";
import { useNavigate } from "@tanstack/react-router";
import { format, isToday, startOfDay, subDays } from "date-fns";
import { Bar, BarChart, CartesianGrid, Cell, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { CheckCircle2, ClipboardList, Flame, IndianRupee, Users, Wallet } from "lucide-react";
import { PageHeader } from "@/components/common/PageHeader";
import { DashboardCard } from "@/components/common/DashboardCard";
import { Panel } from "@/components/common/Panel";
import { DataTable } from "@/components/common/DataTable";
import { OrderStatusBadge, PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import { formatINR, formatSmart } from "@/utils/format";
import { isActiveOrder } from "@/utils/order";

const COLORS = ["var(--chart-1)", "var(--chart-2)", "var(--chart-3)", "var(--chart-4)", "var(--chart-5)", "var(--destructive)"];

export function ManagerDashboard() {
  const { state } = useRestaurantData();
  const { tableNo, staffName, finance } = useLookups();
  const navigate = useNavigate();
  const d = useMemo(() => {
    const orders = state.orders;
    const today = orders.filter((o) => isToday(new Date(o.createdAt)));
    const revenueToday = state.payments.filter((p) => isToday(new Date(p.createdAt))).reduce((s, p) => s + p.amount, 0);
    const pending = orders.filter((o) => o.status === "SERVED" && finance(o).outstanding > 0).length;
    const days = Array.from({ length: 7 }, (_, i) => startOfDay(subDays(new Date(), 6 - i)));
    const series = days.map((day) => {
      const key = day.toDateString();
      return {
        day: format(day, "EEE"),
        sales: state.payments.filter((p) => new Date(p.createdAt).toDateString() === key).reduce((s, p) => s + p.amount, 0),
        orders: orders.filter((o) => new Date(o.createdAt).toDateString() === key).length,
      };
    });
    const pop = new Map<string, number>();
    orders.filter((o) => o.status !== "CANCELLED").forEach((o) => o.items.filter((i) => i.status === "ACTIVE").forEach((i) => pop.set(i.name, (pop.get(i.name) ?? 0) + i.quantity)));
    const popular = [...pop].map(([name, qty]) => ({ name, qty })).sort((a, b) => b.qty - a.qty).slice(0, 6);
    const statusDist = ["PLACED", "ACCEPTED", "PREPARING", "READY", "SERVED", "CANCELLED"].map((s) => ({ name: s, value: orders.filter((o) => o.status === s).length })).filter((x) => x.value > 0);
    return {
      today: today.length, active: orders.filter((o) => isActiveOrder(o.status)).length,
      completed: today.filter((o) => o.status === "SERVED").length, revenueToday, pending,
      staff: state.staff.filter((u) => u.active).length, series, popular, statusDist,
      recent: [...orders].sort((a, b) => b.createdAt.localeCompare(a.createdAt)).slice(0, 8),
    };
  }, [state, finance]);
  return (
    <div className="space-y-6">
      <PageHeader title="Dashboard" description="How the restaurant is doing today." />
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6">
        <DashboardCard label="Orders today" value={d.today} icon={ClipboardList} />
        <DashboardCard label="Active orders" value={d.active} icon={Flame} tone="warning" />
        <DashboardCard label="Completed today" value={d.completed} icon={CheckCircle2} tone="success" />
        <DashboardCard label="Revenue today" value={formatINR(d.revenueToday)} icon={IndianRupee} tone="violet" />
        <DashboardCard label="Pending payments" value={d.pending} icon={Wallet} tone="info" />
        <DashboardCard label="Active staff" value={d.staff} icon={Users} tone="neutral" />
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <Panel title="Sales (last 7 days)">
          <div className="h-64"><ResponsiveContainer><BarChart data={d.series}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="day" /><YAxis /><Tooltip formatter={(v) => formatINR(Number(v))} /><Bar dataKey="sales" fill="var(--chart-1)" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer></div>
        </Panel>
        <Panel title="Orders over time">
          <div className="h-64"><ResponsiveContainer><LineChart data={d.series}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="day" /><YAxis allowDecimals={false} /><Tooltip /><Line type="monotone" dataKey="orders" stroke="var(--chart-2)" strokeWidth={2} /></LineChart></ResponsiveContainer></div>
        </Panel>
        <Panel title="Popular items">
          <div className="h-64"><ResponsiveContainer><BarChart data={d.popular} layout="vertical" margin={{ left: 40 }}><XAxis type="number" allowDecimals={false} /><YAxis type="category" dataKey="name" width={110} tick={{ fontSize: 12 }} /><Tooltip /><Bar dataKey="qty" fill="var(--chart-4)" radius={[0, 6, 6, 0]} /></BarChart></ResponsiveContainer></div>
        </Panel>
        <Panel title="Order status distribution">
          <div className="h-64"><ResponsiveContainer><PieChart><Pie data={d.statusDist} dataKey="value" nameKey="name" innerRadius={50} outerRadius={90} label>{d.statusDist.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}</Pie><Tooltip /></PieChart></ResponsiveContainer></div>
        </Panel>
      </div>
      <Panel title="Recent orders">
        <DataTable rows={d.recent} rowKey={(o) => o.id} onRowClick={(o) => navigate({ to: "/manager/orders/$orderId", params: { orderId: o.id } })}
          columns={[
            { key: "n", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
            { key: "t", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
            { key: "w", header: "Waiter", cell: (o) => staffName(o.waiterId) },
            { key: "tot", header: "Total", cell: (o) => formatINR(finance(o).total) },
            { key: "s", header: "Status", cell: (o) => <OrderStatusBadge status={o.status} /> },
            { key: "p", header: "Payment", cell: (o) => <PaymentStatusBadge status={finance(o).status} /> },
            { key: "at", header: "Created", cell: (o) => formatSmart(o.createdAt) },
          ]} />
      </Panel>
    </div>
  );
}

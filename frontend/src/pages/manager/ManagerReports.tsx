import { useMemo, useState } from "react";
import { eachDayOfInterval, endOfDay, format, startOfDay, startOfMonth, startOfWeek, subMonths } from "date-fns";
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { ClipboardList, IndianRupee, Receipt, Wallet } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { PageHeader } from "@/components/common/PageHeader";
import { DashboardCard } from "@/components/common/DashboardCard";
import { Panel } from "@/components/common/Panel";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import { formatINR } from "@/utils/format";

const COLORS = ["var(--chart-1)", "var(--chart-2)", "var(--chart-3)", "var(--chart-4)", "var(--chart-5)", "var(--destructive)"];
type Range = "today" | "week" | "month" | "custom";
const ymd = (d: Date) => format(d, "yyyy-MM-dd");

export function ManagerReports() {
  const { state } = useRestaurantData();
  const { finance } = useLookups();
  const [range, setRange] = useState<Range>("week");
  const [from, setFrom] = useState(ymd(startOfMonth(new Date())));
  const [to, setTo] = useState(ymd(new Date()));

  const r = useMemo(() => {
    const now = new Date();
    const start = range === "today" ? startOfDay(now) : range === "week" ? startOfWeek(now, { weekStartsOn: 1 }) : range === "month" ? startOfMonth(now) : startOfDay(new Date(from));
    const end = range === "custom" ? endOfDay(new Date(to)) : endOfDay(now);
    const inR = (iso: string) => { const t = new Date(iso).getTime(); return t >= start.getTime() && t <= end.getTime(); };
    const orders = state.orders.filter((o) => inR(o.createdAt));
    const payments = state.payments.filter((p) => inR(p.createdAt));
    const revenue = payments.reduce((s, p) => s + p.amount, 0);
    const billable = orders.filter((o) => o.status !== "CANCELLED");
    const billed = billable.reduce((s, o) => s + finance(o).total, 0);
    const outstanding = billable.filter((o) => o.status === "SERVED").reduce((s, o) => s + finance(o).outstanding, 0);
    const byMethod = ["CASH", "UPI", "CARD", "OTHER"].map((m) => ({ name: m, value: payments.filter((p) => p.method === m).reduce((s, p) => s + p.amount, 0) }));
    const days = start <= end ? eachDayOfInterval({ start, end }).slice(-62) : [];
    const daily = days.map((d) => ({ day: format(d, "d MMM"), sales: payments.filter((p) => new Date(p.createdAt).toDateString() === d.toDateString()).reduce((s, p) => s + p.amount, 0) }));
    const monthly = Array.from({ length: 6 }, (_, i) => startOfMonth(subMonths(now, 5 - i))).map((m) => ({
      month: format(m, "MMM yy"),
      sales: state.payments.filter((p) => { const d = new Date(p.createdAt); return d.getMonth() === m.getMonth() && d.getFullYear() === m.getFullYear(); }).reduce((s, p) => s + p.amount, 0),
    }));
    const pop = new Map<string, { qty: number; revenue: number }>();
    billable.forEach((o) => o.items.filter((i) => i.status === "ACTIVE").forEach((i) => { const c = pop.get(i.name) ?? { qty: 0, revenue: 0 }; pop.set(i.name, { qty: c.qty + i.quantity, revenue: c.revenue + i.price * i.quantity }); }));
    const top = [...pop].map(([name, v]) => ({ name, ...v })).sort((a, b) => b.qty - a.qty).slice(0, 8);
    const status = ["PLACED", "ACCEPTED", "PREPARING", "READY", "SERVED", "CANCELLED"].map((s) => ({ name: s, value: orders.filter((o) => o.status === s).length })).filter((x) => x.value > 0);
    return { orders: orders.length, revenue, aov: billable.length ? billed / billable.length : 0, outstanding, byMethod, daily, monthly, top, status };
  }, [state, finance, range, from, to]);

  return (
    <div className="space-y-6">
      <PageHeader title="Reports" description="Sales and order performance." />
      <div className="flex flex-wrap items-center gap-3">
        <Tabs value={range} onValueChange={(v) => setRange(v as Range)}>
          <TabsList><TabsTrigger value="today">Today</TabsTrigger><TabsTrigger value="week">This Week</TabsTrigger><TabsTrigger value="month">This Month</TabsTrigger><TabsTrigger value="custom">Custom</TabsTrigger></TabsList>
        </Tabs>
        {range === "custom" && (
          <div className="flex items-center gap-2">
            <Input type="date" aria-label="From" value={from} max={to} onChange={(e) => setFrom(e.target.value)} className="w-auto" />
            <span className="text-sm text-muted-foreground">to</span>
            <Input type="date" aria-label="To" value={to} min={from} onChange={(e) => setTo(e.target.value)} className="w-auto" />
          </div>
        )}
      </div>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <DashboardCard label="Revenue" value={formatINR(r.revenue)} icon={IndianRupee} tone="violet" />
        <DashboardCard label="Orders" value={r.orders} icon={ClipboardList} />
        <DashboardCard label="Average order value" value={formatINR(Math.round(r.aov))} icon={Receipt} tone="info" />
        <DashboardCard label="Outstanding" value={formatINR(r.outstanding)} icon={Wallet} tone="warning" />
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <Panel title="Daily sales">
          <div className="h-64"><ResponsiveContainer><BarChart data={r.daily}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="day" tick={{ fontSize: 11 }} /><YAxis /><Tooltip formatter={(v) => formatINR(Number(v))} /><Bar dataKey="sales" fill="var(--chart-1)" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer></div>
        </Panel>
        <Panel title="Monthly sales (last 6 months)">
          <div className="h-64"><ResponsiveContainer><BarChart data={r.monthly}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="month" /><YAxis /><Tooltip formatter={(v) => formatINR(Number(v))} /><Bar dataKey="sales" fill="var(--chart-2)" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer></div>
        </Panel>
        <Panel title="Payment summary">
          <ul className="space-y-2 text-sm">
            {r.byMethod.map((m) => <li key={m.name} className="flex justify-between border-b pb-2"><span>{m.name}</span><span className="font-medium">{formatINR(m.value)}</span></li>)}
            <li className="flex justify-between font-semibold"><span>Total collected</span><span>{formatINR(r.revenue)}</span></li>
          </ul>
        </Panel>
        <Panel title="Order status distribution">
          {r.status.length === 0 ? <p className="text-sm text-muted-foreground">No orders in this period.</p> : (
            <div className="h-64"><ResponsiveContainer><PieChart><Pie data={r.status} dataKey="value" nameKey="name" innerRadius={50} outerRadius={90} label>{r.status.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}</Pie><Tooltip /></PieChart></ResponsiveContainer></div>
          )}
        </Panel>
      </div>
      <Panel title="Top items">
        {r.top.length === 0 ? <p className="text-sm text-muted-foreground">No items sold in this period.</p> : (
          <table className="w-full text-sm">
            <thead><tr className="border-b text-left text-muted-foreground"><th className="py-2">Item</th><th className="py-2 text-right">Qty</th><th className="py-2 text-right">Revenue</th></tr></thead>
            <tbody>{r.top.map((t) => <tr key={t.name} className="border-b last:border-0"><td className="py-2">{t.name}</td><td className="py-2 text-right">{t.qty}</td><td className="py-2 text-right">{formatINR(t.revenue)}</td></tr>)}</tbody>
          </table>
        )}
      </Panel>
    </div>
  );
}

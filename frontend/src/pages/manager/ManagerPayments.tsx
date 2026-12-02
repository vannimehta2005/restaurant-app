import { useState } from "react";
import { Wallet } from "lucide-react";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { Modal } from "@/components/common/Modal";
import { PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order } from "@/types";
import { formatDateTime, formatINR } from "@/utils/format";

export function ManagerPayments() {
  const { state } = useRestaurantData();
  const { tableNo, staffName, finance } = useLookups();
  const [q, setQ] = useState("");
  const [sel, setSel] = useState<Order | null>(null);
  const paysFor = (id: string) => state.payments.filter((p) => p.orderId === id).sort((a, b) => a.createdAt.localeCompare(b.createdAt));
  const rows = state.orders
    .filter((o) => o.status === "SERVED" || paysFor(o.id).length > 0)
    .filter((o) => { const s = q.trim().toLowerCase(); return !s || o.number.toLowerCase().includes(s) || `table ${tableNo(o.tableId)}`.includes(s); })
    .sort((a, b) => (b.servedAt ?? b.createdAt).localeCompare(a.servedAt ?? a.createdAt));
  const last = (o: Order) => paysFor(o.id).at(-1);
  return (
    <div className="space-y-6">
      <PageHeader title="Payments" description="Billing status of served orders." />
      <SearchBar value={q} onChange={setQ} placeholder="Search order no. or table…" />
      <DataTable rows={rows} rowKey={(o) => o.id} onRowClick={setSel} empty={<EmptyState icon={Wallet} title="No payments yet" />}
        columns={[
          { key: "n", header: "Order", cell: (o) => <span className="font-medium">#{o.number}</span> },
          { key: "t", header: "Table", cell: (o) => `Table ${tableNo(o.tableId)}` },
          { key: "tot", header: "Total", cell: (o) => formatINR(finance(o).total) },
          { key: "p", header: "Paid", cell: (o) => formatINR(finance(o).paid) },
          { key: "out", header: "Outstanding", cell: (o) => formatINR(finance(o).outstanding) },
          { key: "s", header: "Status", cell: (o) => <PaymentStatusBadge status={finance(o).status} /> },
          { key: "m", header: "Method", cell: (o) => { const m = [...new Set(paysFor(o.id).map((p) => p.method))]; return m.length ? m.join(", ") : "—"; } },
          { key: "d", header: "Date", cell: (o) => { const p = last(o); return p ? formatDateTime(p.createdAt) : o.servedAt ? formatDateTime(o.servedAt) : "—"; } },
        ]} />
      <Modal open={!!sel} onOpenChange={(o) => !o && setSel(null)} title={`Payment details — #${sel?.number ?? ""}`}>
        {sel && (() => { const f = finance(sel); const ps = paysFor(sel.id); return (
          <div className="space-y-4 text-sm">
            <dl className="grid grid-cols-2 gap-2">
              <dt>Table</dt><dd className="text-right">{tableNo(sel.tableId)}</dd>
              <dt>Waiter</dt><dd className="text-right">{staffName(sel.waiterId)}</dd>
              <dt>Total</dt><dd className="text-right font-semibold">{formatINR(f.total)}</dd>
              <dt>Paid</dt><dd className="text-right">{formatINR(f.paid)}</dd>
              <dt>Outstanding</dt><dd className="text-right">{formatINR(f.outstanding)}</dd>
              <dt>Status</dt><dd className="text-right"><PaymentStatusBadge status={f.status} /></dd>
            </dl>
            <div>
              <p className="mb-2 font-semibold">Transactions</p>
              {ps.length === 0 ? <p className="text-muted-foreground">No payments recorded.</p> : (
                <ul className="space-y-2">{ps.map((p) => (
                  <li key={p.id} className="rounded-md border p-2">
                    <div className="flex justify-between"><span className="font-medium">{formatINR(p.amount)} · {p.method}</span><span className="text-muted-foreground">{formatDateTime(p.createdAt)}</span></div>
                    <p className="text-xs text-muted-foreground">By {staffName(p.recordedBy)}{p.reference ? ` · Ref: ${p.reference}` : ""}</p>
                  </li>))}</ul>
              )}
            </div>
          </div>); })()}
      </Modal>
    </div>
  );
}

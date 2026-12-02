import { useState } from "react";
import { Link } from "@tanstack/react-router";
import { toast } from "sonner";
import { Check, FileQuestion, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Badge } from "@/components/ui/badge";
import { PageHeader } from "@/components/common/PageHeader";
import { Panel } from "@/components/common/Panel";
import { Modal } from "@/components/common/Modal";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { EmptyState } from "@/components/common/EmptyState";
import { FormField } from "@/components/common/FormField";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { Instructions } from "@/components/common/Instructions";
import { OrderStatusBadge, PaymentStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData, type ActionResult } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import { useLookups } from "@/hooks/use-lookups";
import type { CartLine, Order } from "@/types";
import { formatINR, formatSmart } from "@/utils/format";
import { ORDER_FLOW, canCancel, canModifyItems } from "@/utils/order";
import { PaymentModal } from "./PaymentModal";
import { CartEditor, MenuBrowser, addToCart } from "./MenuPicker";

export function OrderDetailsPage({ orderId, role }: { orderId: string; role: "WAITER" | "MANAGER" }) {
  const { state } = useRestaurantData();
  const order = state.orders.find((o) => o.id === orderId);
  const back = role === "WAITER" ? "/waiter/orders" : "/manager";
  if (!order) return <EmptyState icon={FileQuestion} title="Order not found" action={<Button asChild variant="outline"><Link to={back}>Back</Link></Button>} />;
  return <Details order={order} waiter={role === "WAITER"} back={back} />;
}

function Details({ order, waiter, back }: { order: Order; waiter: boolean; back: string }) {
  const ctx = useRestaurantData();
  const { state } = ctx;
  const user = useCurrentUser();
  const { staffName, tableNo, finance } = useLookups();
  const fin = finance(order);
  const [modal, setModal] = useState<null | "serve" | "cancel" | "add" | "void" | "pay">(null);
  const [reason, setReason] = useState("");
  const [voidId, setVoidId] = useState<string | null>(null);
  const [lines, setLines] = useState<CartLine[]>([]);
  const [err, setErr] = useState<string | undefined>();
  const [collab, setCollab] = useState("");

  const close = () => { setModal(null); setReason(""); setErr(undefined); setLines([]); setVoidId(null); };
  const run = async (pending: Promise<ActionResult>, msg: string) => { const r = await pending; if (!r.ok) { toast.error(r.error); setErr(r.error); return false; } toast.success(msg); close(); return true; };

  const history = state.history.filter((h) => h.orderId === order.id).sort((a, b) => a.at.localeCompare(b.at));
  const stepIdx = ORDER_FLOW.indexOf(order.status);
  const stamps = [order.createdAt, order.acceptedAt, order.preparingAt, order.readyAt, order.servedAt];
  const otherWaiters = state.staff.filter((u) => u.role === "WAITER" && u.active && u.id !== order.waiterId && u.id !== user.id && !order.collaboratorIds.includes(u.id));
  const editable = waiter && canModifyItems(order.status);

  return (
    <div className="space-y-6">
      <PageHeader title={`Order #${order.number}`} description={`Table ${tableNo(order.tableId)} · ${formatSmart(order.createdAt)}`}
        actions={<div className="flex flex-wrap gap-2">
          <Button asChild variant="outline"><Link to={back}>Back</Link></Button>
          {waiter && order.status === "READY" && <Button onClick={() => setModal("serve")}>Mark as Served</Button>}
          {editable && <Button variant="outline" onClick={() => setModal("add")}>Add More Items</Button>}
          {waiter && canCancel(order.status) && <Button variant="destructive" onClick={() => setModal("cancel")}>Cancel Order</Button>}
          {waiter && order.status === "SERVED" && fin.outstanding > 0 && <Button onClick={() => setModal("pay")}>Record Payment</Button>}
        </div>} />

      {order.status === "CANCELLED" ? <div className="rounded-lg border border-destructive/30 bg-danger-soft p-4 font-medium text-destructive">This order was cancelled.</div> : (
        <Panel title="Progress">
          <ol className="grid grid-cols-5 gap-2">
            {ORDER_FLOW.map((s, i) => (
              <li key={s} className="flex flex-col items-center gap-1 text-center">
                <span className={`flex h-9 w-9 items-center justify-center rounded-full text-sm font-semibold ${i <= stepIdx ? "bg-primary text-primary-foreground" : "bg-secondary text-muted-foreground"}`}>{i <= stepIdx ? <Check className="h-4 w-4" /> : i + 1}</span>
                <span className="text-xs font-medium">{s}</span>
                <span className="text-[11px] text-muted-foreground">{stamps[i] ? formatSmart(stamps[i]!) : ""}</span>
              </li>
            ))}
          </ol>
        </Panel>
      )}

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-6 lg:col-span-2">
          <Panel title="Items">
            <div className="space-y-3">
              {order.items.map((i) => (
                <div key={i.id} className={`rounded-lg border p-3 ${i.status === "VOIDED" ? "opacity-60" : ""}`}>
                  <div className="grid grid-cols-[minmax(0,1fr)_auto] items-start gap-3">
                    <div className="min-w-0">
                      <p className={`font-medium ${i.status === "VOIDED" ? "line-through" : ""}`}>{i.name} × {i.quantity} {i.status === "VOIDED" && <Badge variant="destructive" className="ml-2">VOIDED</Badge>}</p>
                      <p className="text-sm text-muted-foreground">{formatINR(i.price)} each · {formatINR(i.price * i.quantity)}</p>
                      {i.instructions && <Instructions text={i.instructions} />}
                      {i.voidReason && <p className="text-sm text-destructive">Void reason: {i.voidReason}</p>}
                    </div>
                    {editable && i.status === "ACTIVE" && <Button size="sm" variant="ghost" className="text-destructive" onClick={() => { setVoidId(i.id); setModal("void"); }}>Void</Button>}
                  </div>
                </div>
              ))}
              {order.notes && <p className="text-sm"><span className="font-medium">Order notes:</span> {order.notes}</p>}
            </div>
          </Panel>
          <Panel title="Timeline">
            <ol className="space-y-3 border-l pl-4">
              {history.map((h) => (
                <li key={h.id}><p className="text-sm font-medium">{h.description}</p><p className="text-xs text-muted-foreground">{staffName(h.userId)} · {formatSmart(h.at)}</p></li>
              ))}
            </ol>
          </Panel>
        </div>
        <div className="space-y-6">
          <Panel title="Details">
            <dl className="space-y-2 text-sm">
              <div className="flex justify-between"><dt>Status</dt><dd><OrderStatusBadge status={order.status} /></dd></div>
              <div className="flex justify-between"><dt>Table</dt><dd>{tableNo(order.tableId)}</dd></div>
              <div className="flex justify-between"><dt>Waiter</dt><dd>{staffName(order.waiterId)}</dd></div>
              <div className="flex justify-between"><dt>Chef</dt><dd>{staffName(order.chefId)}</dd></div>
            </dl>
          </Panel>
          <Panel title="Totals">
            <dl className="space-y-2 text-sm">
              <div className="flex justify-between"><dt>Total</dt><dd className="font-semibold">{formatINR(fin.total)}</dd></div>
              <div className="flex justify-between"><dt>Paid</dt><dd>{formatINR(fin.paid)}</dd></div>
              <div className="flex justify-between"><dt>Outstanding</dt><dd>{formatINR(fin.outstanding)}</dd></div>
              <div className="flex justify-between"><dt>Payment</dt><dd><PaymentStatusBadge status={fin.status} /></dd></div>
            </dl>
          </Panel>
          <Panel title="Collaborators">
            <div className="space-y-2">
              {order.collaboratorIds.length === 0 && <p className="text-sm text-muted-foreground">None</p>}
              {order.collaboratorIds.map((id) => (
                <div key={id} className="flex items-center justify-between text-sm">
                  <span>{staffName(id)}</span>
                  {waiter && <Button size="icon" variant="ghost" aria-label="Remove collaborator" onClick={() => run(ctx.removeCollaborator(order.id, id, user.id), "Collaborator removed")}><X className="h-4 w-4" /></Button>}
                </div>
              ))}
              {waiter && otherWaiters.length > 0 && (
                <div className="flex gap-2 pt-2">
                  <FilterDropdown label="Waiter" value={collab} onChange={setCollab} options={otherWaiters.map((u) => ({ value: u.id, label: u.name }))} />
                  <Button size="sm" disabled={!collab} onClick={() => { void run(ctx.addCollaborator(order.id, collab, user.id), "Collaborator added").then((ok) => { if (ok) setCollab(""); }); }}>Add</Button>
                </div>
              )}
            </div>
          </Panel>
        </div>
      </div>

      <ConfirmDialog open={modal === "serve"} onOpenChange={(o) => !o && close()} title="Mark as served?" confirmLabel="Mark as Served" onConfirm={() => run(ctx.markServed(order.id, user.id), "Order served")} />

      <Modal open={modal === "cancel"} onOpenChange={(o) => !o && close()} title="Cancel order"
        footer={<Button variant="destructive" onClick={() => { if (!reason.trim()) { setErr("Reason is required"); return; } run(ctx.cancelOrder(order.id, user.id, reason), "Order cancelled"); }}>Cancel Order</Button>}>
        <FormField label="Reason" htmlFor="cancel-reason" error={err}><Textarea id="cancel-reason" value={reason} onChange={(e) => setReason(e.target.value)} /></FormField>
      </Modal>

      <Modal open={modal === "void"} onOpenChange={(o) => !o && close()} title="Void item"
        footer={<Button variant="destructive" onClick={() => { if (!reason.trim()) { setErr("Reason is required"); return; } if (voidId) run(ctx.voidItem(order.id, voidId, reason, user.id), "Item voided"); }}>Void Item</Button>}>
        <FormField label="Reason" htmlFor="void-reason" error={err}><Textarea id="void-reason" value={reason} onChange={(e) => setReason(e.target.value)} /></FormField>
      </Modal>

      <Modal open={modal === "add"} onOpenChange={(o) => !o && close()} title="Add more items" className="max-w-3xl"
        footer={<Button disabled={lines.length === 0} onClick={() => run(ctx.addItems(order.id, lines, user.id), "Items added")}>Add {lines.length} item(s)</Button>}>
        <div className="max-h-[60vh] space-y-4 overflow-y-auto">
          <MenuBrowser onAdd={(m) => setLines((l) => addToCart(l, m))} />
          <h3 className="font-semibold">New items</h3>
          <CartEditor lines={lines} onChange={setLines} />
        </div>
      </Modal>

      <PaymentModal order={order} open={modal === "pay"} onOpenChange={(o) => !o && close()} />
    </div>
  );
}

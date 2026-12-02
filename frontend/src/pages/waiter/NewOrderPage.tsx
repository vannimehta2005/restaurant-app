import { useState } from "react";
import { useNavigate } from "@tanstack/react-router";
import { toast } from "sonner";
import { Armchair } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { PageHeader } from "@/components/common/PageHeader";
import { Panel } from "@/components/common/Panel";
import { EmptyState } from "@/components/common/EmptyState";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { Instructions } from "@/components/common/Instructions";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import type { CartLine } from "@/types";
import { formatINR } from "@/utils/format";
import { CartEditor, MenuBrowser, addToCart, cartTotal } from "@/pages/shared/MenuPicker";

const STEPS = ["Table", "Menu", "Cart", "Summary"];

export function NewOrderPage({ initialTableId }: { initialTableId?: string | undefined }) {
  const { state, createOrder } = useRestaurantData();
  const user = useCurrentUser();
  const navigate = useNavigate();
  const preset = state.tables.find((t) => t.id === initialTableId && t.status === "AVAILABLE");
  const [step, setStep] = useState(preset ? 1 : 0);
  const [tableId, setTableId] = useState<string | null>(preset?.id ?? null);
  const [lines, setLines] = useState<CartLine[]>([]);
  const [notes, setNotes] = useState("");
  const [confirm, setConfirm] = useState(false);
  const tables = state.tables.filter((t) => t.status === "AVAILABLE").sort((a, b) => a.number - b.number);
  const table = state.tables.find((t) => t.id === tableId);
  const canNext = step === 0 ? !!tableId : step === 1 || step === 2 ? lines.length > 0 : true;

  const [busy, setBusy] = useState(false);
  const submit = async () => {
    if (!tableId || busy) return;
    setBusy(true);
    const r = await createOrder(tableId, lines, notes, user.id);
    setBusy(false);
    setConfirm(false);
    if (!r.ok) { toast.error(r.error); return; }
    toast.success("Order sent to the kitchen");
    navigate({ to: "/waiter/orders/$orderId", params: { orderId: r.id ?? "" } });
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Create Order" description="Pick a table, add dishes, review and send to the kitchen." />
      <ol className="flex flex-wrap gap-2">
        {STEPS.map((s, i) => (
          <li key={s} className={`rounded-full px-3 py-1 text-sm font-medium ${i === step ? "bg-primary text-primary-foreground" : i < step ? "bg-accent text-primary" : "bg-secondary text-muted-foreground"}`}>{i + 1}. {s}</li>
        ))}
      </ol>

      {step === 0 && (
        <Panel title="Choose an available table">
          {tables.length === 0 ? <EmptyState icon={Armchair} title="No tables available" description="All tables are occupied or reserved." /> : (
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-6">
              {tables.map((t) => (
                <button key={t.id} onClick={() => setTableId(t.id)} className={`rounded-lg border p-4 text-left transition-colors ${tableId === t.id ? "border-primary bg-accent" : "bg-card hover:border-primary/50"}`}>
                  <p className="text-lg font-semibold">Table {t.number}</p><p className="text-sm text-muted-foreground">{t.capacity} seats</p>
                </button>
              ))}
            </div>
          )}
        </Panel>
      )}
      {step === 1 && (
        <Panel title="Add dishes" action={<span className="text-sm text-muted-foreground">{lines.length} in cart</span>}>
          <MenuBrowser onAdd={(m) => { setLines((l) => addToCart(l, m)); toast.success(`${m.name} added`); }} />
        </Panel>
      )}
      {step === 2 && <Panel title="Cart"><CartEditor lines={lines} onChange={setLines} /></Panel>}
      {step === 3 && (
        <Panel title={`Summary — Table ${table?.number ?? "?"}`}>
          <div className="space-y-3">
            {lines.map((l) => (
              <div key={l.key} className="border-b pb-2">
                <div className="flex justify-between gap-3"><span>{l.name} × {l.quantity} <span className="text-muted-foreground">@ {formatINR(l.price)}</span></span><span className="font-medium">{formatINR(l.price * l.quantity)}</span></div>
                {l.instructions.trim() && <Instructions text={l.instructions} />}
              </div>
            ))}
            <div className="flex justify-between text-lg font-semibold"><span>Grand total</span><span>{formatINR(cartTotal(lines))}</span></div>
            <Textarea placeholder="Order notes (optional)" value={notes} onChange={(e) => setNotes(e.target.value)} />
          </div>
        </Panel>
      )}

      <div className="flex justify-between">
        <Button variant="outline" disabled={step === 0} onClick={() => setStep(step - 1)}>Back</Button>
        {step < 3 ? <Button disabled={!canNext} onClick={() => setStep(step + 1)}>Next</Button> : <Button disabled={lines.length === 0} onClick={() => setConfirm(true)}>Place Order</Button>}
      </div>
      <ConfirmDialog open={confirm} onOpenChange={setConfirm} title="Place this order?" description={`Table ${table?.number ?? "?"} · ${lines.length} items · ${formatINR(cartTotal(lines))}`} confirmLabel="Place Order" onConfirm={submit} />
    </div>
  );
}

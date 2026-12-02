import { useEffect, useState } from "react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Modal } from "@/components/common/Modal";
import { FormField } from "@/components/common/FormField";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useCurrentUser } from "@/context/AuthContext";
import { useLookups } from "@/hooks/use-lookups";
import type { Order, PaymentMethod } from "@/types";
import { formatINR } from "@/utils/format";
import { validatePaymentAmount } from "@/utils/order";

export function PaymentModal({ order, open, onOpenChange }: { order: Order | null; open: boolean; onOpenChange: (o: boolean) => void }) {
  const { recordPayment } = useRestaurantData();
  const user = useCurrentUser();
  const { finance } = useLookups();
  const outstanding = order ? finance(order).outstanding : 0;
  const [amount, setAmount] = useState("");
  const [method, setMethod] = useState<PaymentMethod>("CASH");
  const [reference, setReference] = useState("");
  const [err, setErr] = useState<string | undefined>();
  useEffect(() => { if (open) { setAmount(String(outstanding)); setMethod("CASH"); setReference(""); setErr(undefined); } }, [open]); // eslint-disable-line react-hooks/exhaustive-deps
  const [busy, setBusy] = useState(false);
  const submit = async () => {
    if (!order || busy) return;
    const a = Number(amount);
    const e = validatePaymentAmount(a, outstanding);
    if (e) { setErr(e); return; }
    setBusy(true);
    const r = await recordPayment(order.id, a, method, reference.trim(), user.id);
    setBusy(false);
    if (!r.ok) { setErr(r.error); toast.error(r.error); return; }
    toast.success("Payment recorded");
    onOpenChange(false);
  };
  return (
    <Modal open={open} onOpenChange={onOpenChange} title={`Record payment${order ? ` — #${order.number}` : ""}`} description={`Outstanding: ${formatINR(outstanding)}`}
      footer={<Button onClick={submit} disabled={busy}>{busy ? "Saving…" : "Record Payment"}</Button>}>
      <div className="space-y-3">
        <FormField label="Amount (₹)" htmlFor="pay-amount" error={err}><Input id="pay-amount" type="number" min={0} max={outstanding} value={amount} onChange={(e) => setAmount(e.target.value)} /></FormField>
        <FormField label="Method" htmlFor="pay-method"><FilterDropdown label="Method" value={method} onChange={(v) => setMethod(v as PaymentMethod)} options={["CASH", "UPI", "CARD", "OTHER"].map((m) => ({ value: m, label: m }))} /></FormField>
        <FormField label="Reference (optional)" htmlFor="pay-ref"><Input id="pay-ref" value={reference} onChange={(e) => setReference(e.target.value)} /></FormField>
      </div>
    </Modal>
  );
}

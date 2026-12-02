import { useState } from "react";
import { toast } from "sonner";
import { Plus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { PageHeader } from "@/components/common/PageHeader";
import { Modal } from "@/components/common/Modal";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { FormField } from "@/components/common/FormField";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { TableStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData, type ActionResult } from "@/context/RestaurantContext";
import type { DiningTable, TableStatus } from "@/types";

const TONE: Record<TableStatus, string> = { AVAILABLE: "border-success/40", OCCUPIED: "border-warning/40 bg-warning-soft", RESERVED: "border-info/40 bg-info-soft" };

export function ManagerTables() {
  const { state, addTable, updateTable, setTableStatus, deleteTable } = useRestaurantData();
  const [editing, setEditing] = useState<DiningTable | "new" | null>(null);
  const [num, setNum] = useState("");
  const [cap, setCap] = useState("");
  const [err, setErr] = useState<string | undefined>();
  const [del, setDel] = useState<DiningTable | null>(null);
  const [statusFor, setStatusFor] = useState<{ t: DiningTable; s: TableStatus } | null>(null);
  const done = async (pending: Promise<ActionResult>, msg: string) => { const r = await pending; if (r.ok) toast.success(msg); else toast.error(r.error); return r.ok; };

  const open = (t: DiningTable | "new") => { setErr(undefined); setNum(t === "new" ? "" : String(t.number)); setCap(t === "new" ? "4" : String(t.capacity)); setEditing(t); };
  const save = async () => {
    const n = Number(num), c = Number(cap);
    if (!Number.isInteger(n) || n <= 0) return setErr("Enter a valid table number");
    if (!Number.isInteger(c) || c <= 0) return setErr("Enter a valid capacity");
    const pending = editing === "new" ? addTable(n, c) : editing ? updateTable(editing.id, n, c) : null;
    if (!pending) return;
    const r = await pending;
    if (!r.ok) return setErr(r.error);
    toast.success(editing === "new" ? "Table added" : "Table updated");
    setEditing(null);
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Tables" description="Manage dining tables and their status." actions={<Button onClick={() => open("new")}><Plus className="h-4 w-4" />Add Table</Button>} />
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {[...state.tables].sort((a, b) => a.number - b.number).map((t) => (
          <div key={t.id} className={`space-y-3 rounded-xl border-2 bg-card p-4 ${TONE[t.status]}`}>
            <div className="grid grid-cols-[minmax(0,1fr)_auto] items-start gap-2">
              <div className="min-w-0"><p className="text-2xl font-bold">Table {t.number}</p><p className="text-sm text-muted-foreground">{t.capacity} seats</p></div>
              <TableStatusBadge status={t.status} />
            </div>
            <FilterDropdown label="Status" value={t.status} onChange={(v) => v !== t.status && setStatusFor({ t, s: v as TableStatus })}
              options={[{ value: "AVAILABLE", label: "Available" }, { value: "OCCUPIED", label: "Occupied" }, { value: "RESERVED", label: "Reserved" }]} />
            <div className="flex gap-2">
              <Button size="sm" variant="outline" className="flex-1" onClick={() => open(t)}>Edit</Button>
              <Button size="sm" variant="destructive" className="flex-1" disabled={t.status === "OCCUPIED"} title={t.status === "OCCUPIED" ? "Occupied tables cannot be deleted" : undefined} onClick={() => setDel(t)}>Delete</Button>
            </div>
          </div>
        ))}
      </div>

      <Modal open={!!editing} onOpenChange={(o) => !o && setEditing(null)} title={editing === "new" ? "Add table" : "Edit table"} footer={<Button onClick={save}>{editing === "new" ? "Add" : "Save"}</Button>}>
        <div className="space-y-3">
          {err && <p className="text-sm text-destructive">{err}</p>}
          <FormField label="Table number" htmlFor="t-num"><Input id="t-num" type="number" min={1} value={num} onChange={(e) => setNum(e.target.value)} /></FormField>
          <FormField label="Capacity" htmlFor="t-cap"><Input id="t-cap" type="number" min={1} value={cap} onChange={(e) => setCap(e.target.value)} /></FormField>
        </div>
      </Modal>
      <ConfirmDialog open={!!statusFor} onOpenChange={(o) => !o && setStatusFor(null)} title={`Mark Table ${statusFor?.t.number ?? ""} as ${statusFor?.s ?? ""}?`} confirmLabel="Change status"
        onConfirm={() => { if (statusFor) done(setTableStatus(statusFor.t.id, statusFor.s), "Status updated"); setStatusFor(null); }} />
      <ConfirmDialog open={!!del} onOpenChange={(o) => !o && setDel(null)} destructive title={`Delete Table ${del?.number ?? ""}?`} description="This cannot be undone." confirmLabel="Delete"
        onConfirm={() => { if (del) done(deleteTable(del.id), "Table deleted"); setDel(null); }} />
    </div>
  );
}

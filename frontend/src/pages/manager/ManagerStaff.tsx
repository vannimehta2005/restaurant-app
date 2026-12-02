import { useState } from "react";
import { toast } from "sonner";
import { Plus, Users } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { Modal } from "@/components/common/Modal";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { FormField } from "@/components/common/FormField";
import { RoleBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import type { User } from "@/types";
import { formatDate } from "@/utils/format";

type Form = { name: string; email: string; phone: string; role: "WAITER" | "CHEF"; password: string };
const blank: Form = { name: "", email: "", phone: "", role: "WAITER", password: "" };

export function ManagerStaff() {
  const { state, addStaff, updateStaff, toggleStaff } = useRestaurantData();
  const [q, setQ] = useState("");
  const [role, setRole] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [editing, setEditing] = useState<User | "new" | null>(null);
  const [form, setForm] = useState<Form>(blank);
  const [errors, setErrors] = useState<Partial<Record<keyof Form | "form", string>>>({});
  const [toggle, setToggle] = useState<User | null>(null);

  const rows = state.staff
    .filter((u) => role === "ALL" || u.role === role)
    .filter((u) => status === "ALL" || (status === "ACTIVE" ? u.active : !u.active))
    .filter((u) => { const s = q.trim().toLowerCase(); return !s || u.name.toLowerCase().includes(s) || u.email.toLowerCase().includes(s) || u.phone.includes(s); });

  const open = (u: User | "new") => {
    setErrors({});
    setForm(u === "new" ? blank : { name: u.name, email: u.email, phone: u.phone, role: u.role === "CHEF" ? "CHEF" : "WAITER", password: "" });
    setEditing(u);
  };
  const save = async () => {
    const e: typeof errors = {};
    if (!form.name.trim()) e.name = "Name is required";
    if (!/^\S+@\S+\.\S+$/.test(form.email.trim())) e.email = "Enter a valid email";
    if (!form.phone.trim()) e.phone = "Phone is required";
    if (editing === "new" && form.password.length < 8) e.password = "At least 8 characters";
    if (editing !== "new" && form.password && form.password.length < 8) e.password = "At least 8 characters";
    setErrors(e);
    if (Object.keys(e).length) return;
    const pending = editing === "new" ? addStaff(form) : editing ? updateStaff(editing.id, { ...form, role: editing.role === "MANAGER" ? "MANAGER" : form.role }) : null;
    if (!pending) return;
    const r = await pending;
    if (!r.ok) { setErrors({ form: r.error }); toast.error(r.error); return; }
    toast.success(editing === "new" ? "Staff member added" : "Staff member updated");
    setEditing(null);
  };
  const set = (k: keyof Form) => (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [k]: e.target.value });
  const isManager = editing !== "new" && editing?.role === "MANAGER";

  return (
    <div className="space-y-6">
      <PageHeader title="Staff Management" description="Waiters and chefs who use the system." actions={<Button onClick={() => open("new")}><Plus className="h-4 w-4" />Add Staff</Button>} />
      <div className="flex flex-col gap-2 sm:flex-row">
        <div className="flex-1"><SearchBar value={q} onChange={setQ} placeholder="Search name, email or phone…" /></div>
        <FilterDropdown label="Role" value={role} onChange={setRole} options={[{ value: "ALL", label: "All roles" }, { value: "MANAGER", label: "Manager" }, { value: "WAITER", label: "Waiter" }, { value: "CHEF", label: "Chef" }]} />
        <FilterDropdown label="Status" value={status} onChange={setStatus} options={[{ value: "ALL", label: "All statuses" }, { value: "ACTIVE", label: "Active" }, { value: "INACTIVE", label: "Inactive" }]} />
      </div>
      <DataTable rows={rows} rowKey={(u) => u.id} empty={<EmptyState icon={Users} title="No staff found" />}
        columns={[
          { key: "n", header: "Name", cell: (u) => <span className="font-medium">{u.name}</span> },
          { key: "e", header: "Email", cell: (u) => u.email },
          { key: "p", header: "Phone", cell: (u) => u.phone },
          { key: "r", header: "Role", cell: (u) => <RoleBadge role={u.role} /> },
          { key: "s", header: "Status", cell: (u) => <Badge variant={u.active ? "secondary" : "outline"}>{u.active ? "Active" : "Inactive"}</Badge> },
          { key: "c", header: "Joined", cell: (u) => formatDate(u.createdAt) },
          { key: "a", header: "", cell: (u) => (
            <div className="flex justify-end gap-2">
              <Button size="sm" variant="outline" onClick={() => open(u)}>Edit</Button>
              {u.role !== "MANAGER" && <Button size="sm" variant={u.active ? "destructive" : "default"} onClick={() => setToggle(u)}>{u.active ? "Deactivate" : "Activate"}</Button>}
            </div>) },
        ]} />

      <Modal open={!!editing} onOpenChange={(o) => !o && setEditing(null)} title={editing === "new" ? "Add staff member" : "Edit staff member"}
        footer={<Button onClick={save}>{editing === "new" ? "Add" : "Save"}</Button>}>
        <div className="space-y-3">
          {errors.form && <p className="text-sm text-destructive">{errors.form}</p>}
          <FormField label="Full name" htmlFor="s-name" error={errors.name}><Input id="s-name" value={form.name} onChange={set("name")} /></FormField>
          <FormField label="Email" htmlFor="s-email" error={errors.email}><Input id="s-email" type="email" value={form.email} onChange={set("email")} /></FormField>
          <FormField label="Phone" htmlFor="s-phone" error={errors.phone}><Input id="s-phone" value={form.phone} onChange={set("phone")} /></FormField>
          {editing === "new" && <FormField label="Role" htmlFor="s-role"><FilterDropdown label="Role" value={form.role} onChange={(v) => setForm({ ...form, role: v === "CHEF" ? "CHEF" : "WAITER" })} options={[{ value: "WAITER", label: "Waiter" }, { value: "CHEF", label: "Chef" }]} /></FormField>}
          <FormField label={editing === "new" ? "Password" : "New password (leave blank to keep)"} htmlFor="s-pass" error={errors.password}><Input id="s-pass" type="password" value={form.password} onChange={set("password")} /></FormField>
        </div>
      </Modal>

      <ConfirmDialog open={!!toggle} onOpenChange={(o) => !o && setToggle(null)} destructive={!!toggle?.active}
        title={toggle?.active ? `Deactivate ${toggle.name}?` : `Activate ${toggle?.name ?? ""}?`}
        description={toggle?.active ? "They will no longer be able to sign in." : "They will be able to sign in again."}
        confirmLabel={toggle?.active ? "Deactivate" : "Activate"}
        onConfirm={async () => { if (!toggle) return; const r = await toggleStaff(toggle.id); r.ok ? toast.success("Status updated") : toast.error(r.error); setToggle(null); }} />
    </div>
  );
}

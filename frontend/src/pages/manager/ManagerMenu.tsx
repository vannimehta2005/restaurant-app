import { useState } from "react";
import { toast } from "sonner";
import { Plus, UtensilsCrossed } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Switch } from "@/components/ui/switch";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { Modal } from "@/components/common/Modal";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { FormField } from "@/components/common/FormField";
import { useRestaurantData, type ActionResult } from "@/context/RestaurantContext";
import type { Category, MenuItem } from "@/types";
import { formatINR } from "@/utils/format";

const done = (r: ActionResult, msg: string) => { if (r.ok) toast.success(msg); else toast.error(r.error); return r.ok; };

export function ManagerMenu() {
  return (
    <div className="space-y-6">
      <PageHeader title="Menu Management" description="Categories and dishes shown to waiters." />
      <Tabs defaultValue="items">
        <TabsList><TabsTrigger value="items">Menu Items</TabsTrigger><TabsTrigger value="categories">Categories</TabsTrigger></TabsList>
        <TabsContent value="items" className="mt-4"><ItemsTab /></TabsContent>
        <TabsContent value="categories" className="mt-4"><CategoriesTab /></TabsContent>
      </Tabs>
    </div>
  );
}

function CategoriesTab() {
  const { state, saveCategory, toggleCategory, deleteCategory } = useRestaurantData();
  const [edit, setEdit] = useState<Category | "new" | null>(null);
  const [name, setName] = useState("");
  const [desc, setDesc] = useState("");
  const [err, setErr] = useState<string | undefined>();
  const [del, setDel] = useState<Category | null>(null);
  const open = (c: Category | "new") => { setErr(undefined); setName(c === "new" ? "" : c.name); setDesc(c === "new" ? "" : c.description); setEdit(c); };
  const save = async () => {
    if (!name.trim()) return setErr("Name is required");
    const base = { name: name.trim(), description: desc.trim(), active: edit === "new" || !edit ? true : edit.active };
    const r = await saveCategory(edit && edit !== "new" ? { ...base, id: edit.id } : base);
    if (!r.ok) return setErr(r.error);
    toast.success("Category saved"); setEdit(null);
  };
  return (
    <div className="space-y-4">
      <div className="flex justify-end"><Button onClick={() => open("new")}><Plus className="h-4 w-4" />Add Category</Button></div>
      <DataTable rows={state.categories} rowKey={(c) => c.id} empty={<EmptyState icon={UtensilsCrossed} title="No categories" />}
        columns={[
          { key: "n", header: "Name", cell: (c) => <span className="font-medium">{c.name}</span> },
          { key: "d", header: "Description", cell: (c) => <span className="text-muted-foreground">{c.description}</span> },
          { key: "i", header: "Items", cell: (c) => state.menuItems.filter((m) => m.categoryId === c.id).length },
          { key: "a", header: "Active", cell: (c) => <Switch checked={c.active} onCheckedChange={() => done(toggleCategory(c.id), "Category updated")} aria-label="Active" /> },
          { key: "x", header: "", cell: (c) => <div className="flex justify-end gap-2"><Button size="sm" variant="outline" onClick={() => open(c)}>Edit</Button><Button size="sm" variant="destructive" onClick={() => setDel(c)}>Delete</Button></div> },
        ]} />
      <Modal open={!!edit} onOpenChange={(o) => !o && setEdit(null)} title={edit === "new" ? "Add category" : "Edit category"} footer={<Button onClick={save}>Save</Button>}>
        <div className="space-y-3">
          <FormField label="Name" htmlFor="c-name" error={err}><Input id="c-name" value={name} onChange={(e) => setName(e.target.value)} /></FormField>
          <FormField label="Description" htmlFor="c-desc"><Textarea id="c-desc" value={desc} onChange={(e) => setDesc(e.target.value)} /></FormField>
        </div>
      </Modal>
      <ConfirmDialog open={!!del} onOpenChange={(o) => !o && setDel(null)} destructive title={`Delete ${del?.name ?? ""}?`} confirmLabel="Delete"
        onConfirm={() => { if (del) done(deleteCategory(del.id), "Category deleted"); setDel(null); }} />
    </div>
  );
}

type ItemForm = { name: string; description: string; categoryId: string; price: string; available: boolean };

function ItemsTab() {
  const { state, saveMenuItem, toggleMenuItem } = useRestaurantData();
  const [q, setQ] = useState("");
  const [cat, setCat] = useState("ALL");
  const [edit, setEdit] = useState<MenuItem | "new" | null>(null);
  const [f, setF] = useState<ItemForm>({ name: "", description: "", categoryId: "", price: "", available: true });
  const [err, setErr] = useState<string | undefined>();
  const catName = (id: string) => state.categories.find((c) => c.id === id)?.name ?? "—";
  const rows = state.menuItems.filter((m) => (cat === "ALL" || m.categoryId === cat) && m.name.toLowerCase().includes(q.trim().toLowerCase()));
  const open = (m: MenuItem | "new") => {
    setErr(undefined);
    setF(m === "new" ? { name: "", description: "", categoryId: state.categories[0]?.id ?? "", price: "", available: true }
      : { name: m.name, description: m.description, categoryId: m.categoryId, price: String(m.price), available: m.available });
    setEdit(m);
  };
  const save = async () => {
    const price = Number(f.price);
    if (!f.name.trim()) return setErr("Name is required");
    if (!f.categoryId) return setErr("Choose a category");
    if (!Number.isFinite(price) || price <= 0) return setErr("Enter a valid price");
    const base = { name: f.name.trim(), description: f.description.trim(), categoryId: f.categoryId, price, available: f.available };
    const r = await saveMenuItem(edit && edit !== "new" ? { ...base, id: edit.id } : base);
    if (!r.ok) return setErr(r.error);
    toast.success("Menu item saved"); setEdit(null);
  };
  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-2 sm:flex-row">
        <div className="flex-1"><SearchBar value={q} onChange={setQ} placeholder="Search dishes…" /></div>
        <FilterDropdown label="Category" value={cat} onChange={setCat} options={[{ value: "ALL", label: "All categories" }, ...state.categories.map((c) => ({ value: c.id, label: c.name }))]} />
        <Button onClick={() => open("new")}><Plus className="h-4 w-4" />Add Item</Button>
      </div>
      <DataTable rows={rows} rowKey={(m) => m.id} empty={<EmptyState icon={UtensilsCrossed} title="No menu items found" />}
        columns={[
          { key: "n", header: "Name", cell: (m) => <div><p className="font-medium">{m.name}</p><p className="text-xs text-muted-foreground">{m.description}</p></div> },
          { key: "c", header: "Category", cell: (m) => <Badge variant="outline">{catName(m.categoryId)}</Badge> },
          { key: "p", header: "Price", cell: (m) => formatINR(m.price) },
          { key: "a", header: "Available", cell: (m) => <Switch checked={m.available} onCheckedChange={() => done(toggleMenuItem(m.id), "Availability updated")} aria-label="Available" /> },
          { key: "x", header: "", cell: (m) => <Button size="sm" variant="outline" onClick={() => open(m)}>Edit</Button> },
        ]} />
      <Modal open={!!edit} onOpenChange={(o) => !o && setEdit(null)} title={edit === "new" ? "Add menu item" : "Edit menu item"} footer={<Button onClick={save}>Save</Button>}>
        <div className="space-y-3">
          {err && <p className="text-sm text-destructive">{err}</p>}
          <FormField label="Name" htmlFor="m-name"><Input id="m-name" value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} /></FormField>
          <FormField label="Description" htmlFor="m-desc"><Textarea id="m-desc" value={f.description} onChange={(e) => setF({ ...f, description: e.target.value })} /></FormField>
          <FormField label="Category" htmlFor="m-cat"><FilterDropdown label="Category" value={f.categoryId} onChange={(v) => setF({ ...f, categoryId: v })} options={state.categories.map((c) => ({ value: c.id, label: c.name }))} /></FormField>
          <FormField label="Price (₹)" htmlFor="m-price"><Input id="m-price" type="number" min={0} value={f.price} onChange={(e) => setF({ ...f, price: e.target.value })} /></FormField>
          <label className="flex items-center gap-2 text-sm"><Switch checked={f.available} onCheckedChange={(v) => setF({ ...f, available: v })} />Available</label>
        </div>
      </Modal>
    </div>
  );
}

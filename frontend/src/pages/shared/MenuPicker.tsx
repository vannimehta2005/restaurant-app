import { useMemo, useState } from "react";
import { Minus, Plus, Trash2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { SearchBar } from "@/components/common/SearchBar";
import { FilterDropdown } from "@/components/common/FilterDropdown";
import { useRestaurantData } from "@/context/RestaurantContext";
import type { CartLine, MenuItem } from "@/types";
import { formatINR, uid } from "@/utils/format";

export function MenuBrowser({ onAdd }: { onAdd: (m: MenuItem) => void }) {
  const { state } = useRestaurantData();
  const [q, setQ] = useState("");
  const [cat, setCat] = useState("ALL");
  const cats = state.categories.filter((c) => c.active);
  const groups = useMemo(() => cats
    .filter((c) => cat === "ALL" || c.id === cat)
    .map((c) => ({ c, items: state.menuItems.filter((m) => m.categoryId === c.id && m.available && m.name.toLowerCase().includes(q.trim().toLowerCase())) }))
    .filter((g) => g.items.length > 0), [cats, cat, q, state.menuItems]);
  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-2 sm:flex-row">
        <div className="flex-1"><SearchBar value={q} onChange={setQ} placeholder="Search menu…" /></div>
        <FilterDropdown label="Category" value={cat} onChange={setCat} options={[{ value: "ALL", label: "All categories" }, ...cats.map((c) => ({ value: c.id, label: c.name }))]} />
      </div>
      {groups.length === 0 && <p className="text-sm text-muted-foreground">No menu items match.</p>}
      {groups.map(({ c, items }) => (
        <div key={c.id}>
          <h3 className="mb-2 text-sm font-semibold uppercase tracking-wide text-muted-foreground">{c.name}</h3>
          <div className="grid gap-2 sm:grid-cols-2">
            {items.map((m) => (
              <div key={m.id} className="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-3 rounded-lg border bg-card p-3">
                <div className="min-w-0"><p className="truncate font-medium">{m.name}</p><p className="text-sm text-muted-foreground">{formatINR(m.price)}</p></div>
                <Button size="sm" onClick={() => onAdd(m)}><Plus className="h-4 w-4" />Add</Button>
              </div>
            ))}
          </div>
        </div>
      ))}
    </div>
  );
}

export const addToCart = (lines: CartLine[], m: MenuItem): CartLine[] =>
  [...lines, { key: uid("cl"), menuItemId: m.id, name: m.name, price: m.price, quantity: 1, instructions: "" }];

export function CartEditor({ lines, onChange }: { lines: CartLine[]; onChange: (l: CartLine[]) => void }) {
  const upd = (key: string, patch: Partial<CartLine>) => onChange(lines.map((l) => (l.key === key ? { ...l, ...patch } : l)));
  if (lines.length === 0) return <p className="text-sm text-muted-foreground">No items added yet.</p>;
  return (
    <div className="space-y-3">
      {lines.map((l) => (
        <div key={l.key} className="space-y-2 rounded-lg border bg-card p-3">
          <div className="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-3">
            <div className="min-w-0"><p className="truncate font-medium">{l.name}</p><p className="text-sm text-muted-foreground">{formatINR(l.price)} × {l.quantity} = {formatINR(l.price * l.quantity)}</p></div>
            <div className="flex shrink-0 items-center gap-1">
              <Button size="icon" variant="outline" aria-label="Decrease quantity" disabled={l.quantity <= 1} onClick={() => upd(l.key, { quantity: l.quantity - 1 })}><Minus className="h-4 w-4" /></Button>
              <span className="w-8 text-center font-semibold">{l.quantity}</span>
              <Button size="icon" variant="outline" aria-label="Increase quantity" onClick={() => upd(l.key, { quantity: l.quantity + 1 })}><Plus className="h-4 w-4" /></Button>
              <Button size="icon" variant="ghost" aria-label="Remove item" onClick={() => onChange(lines.filter((x) => x.key !== l.key))}><Trash2 className="h-4 w-4 text-destructive" /></Button>
            </div>
          </div>
          <Textarea rows={2} placeholder="Special instructions (e.g. less spicy, no onion)" value={l.instructions} onChange={(e) => upd(l.key, { instructions: e.target.value })} />
        </div>
      ))}
      <p className="text-right font-semibold">Total: {formatINR(cartTotal(lines))}</p>
    </div>
  );
}

export const cartTotal = (lines: CartLine[]) => lines.reduce((s, l) => s + l.price * l.quantity, 0);

import { useNavigate } from "@tanstack/react-router";
import { PageHeader } from "@/components/common/PageHeader";
import { TableStatusBadge } from "@/components/common/StatusBadge";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";

const TONE = { AVAILABLE: "border-success/40 hover:bg-success-soft", OCCUPIED: "border-warning/40 bg-warning-soft", RESERVED: "border-info/40 bg-info-soft" } as const;

export function WaiterTables() {
  const { state } = useRestaurantData();
  const { activeOrderForTable } = useLookups();
  const navigate = useNavigate();
  return (
    <div className="space-y-6">
      <PageHeader title="Tables" description="Tap an available table to start an order." />
      <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-5">
        {[...state.tables].sort((a, b) => a.number - b.number).map((t) => {
          const o = t.status === "OCCUPIED" ? activeOrderForTable(t.id) : undefined;
          const click = t.status === "AVAILABLE" ? () => navigate({ to: "/waiter/new-order", search: { table: t.id } })
            : o ? () => navigate({ to: "/waiter/orders/$orderId", params: { orderId: o.id } }) : undefined;
          return (
            <button key={t.id} disabled={!click} onClick={click} className={`space-y-2 rounded-xl border-2 bg-card p-4 text-left transition-colors disabled:cursor-default ${TONE[t.status]}`}>
              <p className="text-2xl font-bold">Table {t.number}</p>
              <p className="text-sm text-muted-foreground">{t.capacity} seats</p>
              <TableStatusBadge status={t.status} />
            </button>
          );
        })}
      </div>
    </div>
  );
}

import { useState } from "react";
import { History } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { PageHeader } from "@/components/common/PageHeader";
import { SearchBar } from "@/components/common/SearchBar";
import { DataTable } from "@/components/common/DataTable";
import { EmptyState } from "@/components/common/EmptyState";
import { useRestaurantData } from "@/context/RestaurantContext";
import { useLookups } from "@/hooks/use-lookups";
import { formatDateTime } from "@/utils/format";

export function ManagerHistory() {
  const { state } = useRestaurantData();
  const { staffName } = useLookups();
  const [q, setQ] = useState("");
  const orderNo = (id: string) => state.orders.find((o) => o.id === id)?.number ?? "—";
  const rows = [...state.history].sort((a, b) => b.at.localeCompare(a.at)).filter((h) => {
    const s = q.trim().toLowerCase();
    return !s || h.description.toLowerCase().includes(s) || h.type.toLowerCase().includes(s) || staffName(h.userId).toLowerCase().includes(s) || orderNo(h.orderId).toLowerCase().includes(s);
  });
  return (
    <div className="space-y-6">
      <PageHeader title="Order History" description="Every order event across the restaurant." />
      <SearchBar value={q} onChange={setQ} placeholder="Search event, user or order no.…" />
      <DataTable rows={rows} rowKey={(h) => h.id} empty={<EmptyState icon={History} title="No events found" />}
        columns={[
          { key: "t", header: "Event", cell: (h) => <Badge variant="outline">{h.type.replace("_", " ")}</Badge> },
          { key: "o", header: "Order", cell: (h) => <span className="font-medium">#{orderNo(h.orderId)}</span> },
          { key: "d", header: "Details", cell: (h) => h.description },
          { key: "u", header: "User", cell: (h) => staffName(h.userId) },
          { key: "at", header: "Date & time", cell: (h) => formatDateTime(h.at) },
        ]} />
    </div>
  );
}

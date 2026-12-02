import { createFileRoute } from "@tanstack/react-router";
import { WaiterTables } from "@/pages/waiter/WaiterTables";

export const Route = createFileRoute("/waiter/tables")({
  component: WaiterTables,
});

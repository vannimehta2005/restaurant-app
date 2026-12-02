import { createFileRoute } from "@tanstack/react-router";
import { ManagerTables } from "@/pages/manager/ManagerTables";

export const Route = createFileRoute("/manager/tables")({
  component: ManagerTables,
});

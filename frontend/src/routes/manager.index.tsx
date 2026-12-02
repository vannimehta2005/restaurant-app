import { createFileRoute } from "@tanstack/react-router";
import { ManagerDashboard } from "@/pages/manager/ManagerDashboard";

export const Route = createFileRoute("/manager/")({
  component: ManagerDashboard,
});

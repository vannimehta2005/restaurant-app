import { createFileRoute } from "@tanstack/react-router";
import { WaiterDashboard } from "@/pages/waiter/WaiterDashboard";

export const Route = createFileRoute("/waiter/")({
  component: WaiterDashboard,
});

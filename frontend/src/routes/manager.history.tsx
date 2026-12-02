import { createFileRoute } from "@tanstack/react-router";
import { ManagerHistory } from "@/pages/manager/ManagerHistory";

export const Route = createFileRoute("/manager/history")({
  component: ManagerHistory,
});

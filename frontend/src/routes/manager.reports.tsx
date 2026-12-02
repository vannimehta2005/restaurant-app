import { createFileRoute } from "@tanstack/react-router";
import { ManagerReports } from "@/pages/manager/ManagerReports";

export const Route = createFileRoute("/manager/reports")({
  component: ManagerReports,
});

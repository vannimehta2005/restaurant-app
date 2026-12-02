import { createFileRoute } from "@tanstack/react-router";
import { ManagerStaff } from "@/pages/manager/ManagerStaff";

export const Route = createFileRoute("/manager/staff")({
  component: ManagerStaff,
});

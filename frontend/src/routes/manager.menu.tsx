import { createFileRoute } from "@tanstack/react-router";
import { ManagerMenu } from "@/pages/manager/ManagerMenu";

export const Route = createFileRoute("/manager/menu")({
  component: ManagerMenu,
});

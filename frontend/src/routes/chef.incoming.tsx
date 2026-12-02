import { createFileRoute } from "@tanstack/react-router";
import { ChefPage } from "@/pages/chef/ChefPages";

export const Route = createFileRoute("/chef/incoming")({
  component: () => <ChefPage view="incoming" />,
});

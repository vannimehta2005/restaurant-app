import { Outlet, useNavigate } from "@tanstack/react-router";
import { useEffect, useState } from "react";
import { Bell } from "lucide-react";
import { SidebarInset, SidebarProvider, SidebarTrigger } from "@/components/ui/sidebar";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { useAuth, homeFor } from "@/context/AuthContext";
import { useRestaurant } from "@/context/RestaurantContext";
import { ConfirmDialog } from "@/components/common/ConfirmDialog";
import { PageSkeleton } from "@/components/common/PageSkeleton";
import { initials, minutesSince } from "@/utils/format";
import type { Role } from "@/types";
import { AppSidebar } from "./AppSidebar";

/** Role-protected shell: sidebar, top bar and the page outlet. */
export function AppLayout({ role }: { role: Role }) {
  const { user, ready, logout } = useAuth();
  const { state, loadError, refresh } = useRestaurant();
  const navigate = useNavigate();
  const [confirmLogout, setConfirmLogout] = useState(false);

  useEffect(() => {
    if (!ready) return;
    if (!user) void navigate({ to: "/" });
    else if (user.role !== role) void navigate({ to: homeFor(user.role) });
  }, [ready, user, role, navigate]);

  if (!ready || !user || user.role !== role) return <PageSkeleton />;
  if (!state) {
    if (!loadError) return <PageSkeleton />;
    return (
      <div className="flex min-h-screen items-center justify-center bg-background px-4">
        <div className="max-w-md space-y-4 text-center">
          <h1 className="text-xl font-semibold">Could not load data</h1>
          <p className="text-sm text-muted-foreground">{loadError}</p>
          <div className="flex justify-center gap-2">
            <button className="rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground" onClick={() => void refresh()}>Try again</button>
            <button className="rounded-md border px-4 py-2 text-sm font-medium" onClick={() => { logout(); void navigate({ to: "/" }); }}>Sign out</button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <SidebarProvider>
      <div className="flex min-h-screen w-full">
        <AppSidebar role={role} onLogout={() => setConfirmLogout(true)} />
        <SidebarInset className="bg-background">
          <header className="sticky top-0 z-20 flex h-14 items-center gap-3 border-b bg-background/90 px-4 backdrop-blur">
            <SidebarTrigger />
            <div className="ml-auto flex items-center gap-2">
              <Notifications role={role} userId={user.id} />
              <div className="flex items-center gap-2.5 rounded-full border bg-card py-1 pl-1 pr-3">
                <span className="grid size-7 place-items-center rounded-full bg-primary text-xs font-semibold text-primary-foreground">{initials(user.name)}</span>
                <div className="hidden leading-tight sm:block">
                  <p className="text-sm font-medium">{user.name}</p>
                  <p className="text-[11px] uppercase tracking-wider text-muted-foreground">{user.role}</p>
                </div>
              </div>
            </div>
          </header>
          <main className="mx-auto w-full max-w-[1400px] flex-1 p-4 sm:p-6">
            <Outlet />
          </main>
        </SidebarInset>
      </div>
      <ConfirmDialog open={confirmLogout} onOpenChange={setConfirmLogout} title="Log out?" description="You'll return to the sign-in screen."
        confirmLabel="Log out" onConfirm={() => { logout(); void navigate({ to: "/" }); }} />
    </SidebarProvider>
  );
}

function Notifications({ role, userId }: { role: Role; userId: string }) {
  const { state } = useRestaurant();
  if (!state) return null;
  const tableNo = (id: string) => state.tables.find((t) => t.id === id)?.number ?? "?";
  const list = state.orders.filter((o) =>
    role === "CHEF" ? o.status === "PLACED"
      : role === "WAITER" ? o.status === "READY" && (o.waiterId === userId || o.collaboratorIds.includes(userId))
      : o.status === "PLACED" || o.status === "READY");
  return (
    <Popover>
      <PopoverTrigger className="relative grid size-9 place-items-center rounded-full border bg-card hover:bg-accent" aria-label="Notifications">
        <Bell className="size-4" />
        {list.length > 0 && <span className="absolute -right-0.5 -top-0.5 grid size-4 place-items-center rounded-full bg-primary text-[10px] font-bold text-primary-foreground">{list.length}</span>}
      </PopoverTrigger>
      <PopoverContent align="end" className="w-72 p-0">
        <p className="border-b px-3 py-2 text-sm font-semibold">Notifications</p>
        {list.length === 0 ? <p className="px-3 py-6 text-center text-sm text-muted-foreground">You're all caught up</p> : (
          <ul className="max-h-72 overflow-y-auto">
            {list.map((o) => (
              <li key={o.id} className="border-b px-3 py-2 text-sm last:border-0">
                <span className="font-medium">{o.number}</span> · Table {tableNo(o.tableId)}
                <p className="text-xs text-muted-foreground">{o.status === "READY" ? "Ready to serve" : "Waiting for a chef"} · {minutesSince(o.createdAt)}</p>
              </li>
            ))}
          </ul>
        )}
      </PopoverContent>
    </Popover>
  );
}

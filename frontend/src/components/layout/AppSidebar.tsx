import { Link, useRouterState } from "@tanstack/react-router";
import { LogOut } from "lucide-react";
import {
  Sidebar, SidebarContent, SidebarFooter, SidebarGroup, SidebarGroupContent, SidebarGroupLabel, SidebarHeader,
  SidebarMenu, SidebarMenuButton, SidebarMenuItem, useSidebar,
} from "@/components/ui/sidebar";
import { BRAND } from "@/config/brand";
import type { Role } from "@/types";
import { NAV } from "./nav";

export function AppSidebar({ role, onLogout }: { role: Role; onLogout: () => void }) {
  const path = useRouterState({ select: (r) => r.location.pathname });
  const { state, setOpenMobile } = useSidebar();
  const collapsed = state === "collapsed";
  const items = NAV[role];
  const isActive = (url: string, exact?: boolean) => (exact ? path === url || path === `${url}/` : path.startsWith(url));

  return (
    <Sidebar collapsible="icon">
      <SidebarHeader>
        <div className="flex items-center gap-2.5 px-1 py-2">
          <span className="grid size-8 shrink-0 place-items-center rounded-lg bg-sidebar-primary font-display text-base font-bold text-sidebar-primary-foreground">S</span>
          {!collapsed && (
            <div className="min-w-0 leading-tight">
              <p className="truncate font-display text-base font-semibold text-sidebar-accent-foreground">{BRAND.name}</p>
              <p className="truncate text-[11px] uppercase tracking-widest text-sidebar-foreground/60">{role.toLowerCase()} console</p>
            </div>
          )}
        </div>
      </SidebarHeader>
      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupLabel>Navigation</SidebarGroupLabel>
          <SidebarGroupContent>
            <SidebarMenu>
              {items.map((item) => (
                <SidebarMenuItem key={item.url}>
                  <SidebarMenuButton asChild isActive={isActive(item.url, item.exact)} tooltip={item.title} size="lg"
                    className="h-10 data-[active=true]:bg-sidebar-primary data-[active=true]:text-sidebar-primary-foreground">
                    <Link to={item.url} onClick={() => setOpenMobile(false)}>
                      <item.icon className="size-4" />
                      <span>{item.title}</span>
                    </Link>
                  </SidebarMenuButton>
                </SidebarMenuItem>
              ))}
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>
      <SidebarFooter>
        <SidebarMenu>
          <SidebarMenuItem>
            <SidebarMenuButton onClick={onLogout} tooltip="Logout" className="h-10">
              <LogOut className="size-4" /><span>Logout</span>
            </SidebarMenuButton>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
    </Sidebar>
  );
}

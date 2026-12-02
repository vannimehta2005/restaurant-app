import { createFileRoute, useNavigate } from "@tanstack/react-router";
import { useEffect, useState, type FormEvent } from "react";
import { Eye, EyeOff, Loader2 } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { FormField } from "@/components/common/FormField";
import { homeFor, useAuth } from "@/context/AuthContext";
import { BRAND } from "@/config/brand";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: `Sign in — ${BRAND.name}` },
      { name: "description", content: "Staff sign-in for managers, waiters and chefs." },
      { property: "og:title", content: `Sign in — ${BRAND.name}` },
      { property: "og:description", content: "Staff sign-in for managers, waiters and chefs." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: LoginPage,
});

function LoginPage() {
  const { login, user, ready } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [show, setShow] = useState(false);
  const [errors, setErrors] = useState<{ email?: string; password?: string; form?: string }>({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (ready && user) void navigate({ to: homeFor(user.role) });
  }, [ready, user, navigate]);

  const doLogin = async (e: string, p: string) => {
    if (busy) return;
    const next: typeof errors = {};
    if (!e.trim()) next.email = "Email is required";
    else if (!/^\S+@\S+\.\S+$/.test(e.trim())) next.email = "Enter a valid email address";
    if (!p) next.password = "Password is required";
    setErrors(next);
    if (Object.keys(next).length) return;
    setBusy(true);
    const r = await login(e, p);
    setBusy(false);
    if (!r.ok) { setErrors({ form: r.error }); toast.error(r.error); return; }
    toast.success("Welcome back");
    void navigate({ to: homeFor(r.role) });
  };

  const onSubmit = (ev: FormEvent) => { ev.preventDefault(); void doLogin(email, password); };

  return (
    <div className="grid min-h-screen lg:grid-cols-[1.1fr_1fr]">
      <aside className="relative hidden flex-col justify-between bg-sidebar p-12 text-sidebar-foreground lg:flex">
        <div className="flex items-center gap-3">
          <span className="grid size-10 place-items-center rounded-xl bg-sidebar-primary font-display text-xl font-bold text-sidebar-primary-foreground">S</span>
          <span className="font-display text-xl font-semibold text-sidebar-accent-foreground">{BRAND.name}</span>
        </div>
        <div className="max-w-md">
          <p className="font-display text-4xl font-semibold leading-tight text-sidebar-accent-foreground">From the table to the tandoor, every order in one place.</p>
          <p className="mt-4 text-sidebar-foreground/70">Take orders, run the kitchen queue and settle bills — the whole team works from the same live board.</p>
        </div>
        <p className="text-xs text-sidebar-foreground/50">Staff access only</p>
      </aside>

      <main className="flex items-center justify-center p-6">
        <div className="w-full max-w-md">
          <h1 className="font-display text-3xl font-semibold">Staff sign in</h1>
          <p className="mt-1 text-sm text-muted-foreground">Use your work email. Accounts are created by the manager.</p>

          <form onSubmit={onSubmit} noValidate className="mt-8 space-y-4">
            <FormField label="Email" htmlFor="email" error={errors.email}>
              <Input id="email" type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@saffronsage.in" aria-invalid={!!errors.email} />
            </FormField>
            <FormField label="Password" htmlFor="password" error={errors.password}>
              <div className="relative">
                <Input id="password" type={show ? "text" : "password"} autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} className="pr-10" aria-invalid={!!errors.password} />
                <button type="button" onClick={() => setShow((s) => !s)} className="absolute right-2 top-1/2 -translate-y-1/2 rounded p-1 text-muted-foreground hover:text-foreground" aria-label={show ? "Hide password" : "Show password"}>
                  {show ? <EyeOff className="size-4" /> : <Eye className="size-4" />}
                </button>
              </div>
            </FormField>
            {errors.form && <p role="alert" className="rounded-md bg-danger-soft px-3 py-2 text-sm font-medium text-destructive">{errors.form}</p>}
            <Button type="submit" className="h-11 w-full" disabled={busy || !ready}>
              {busy && <Loader2 className="size-4 animate-spin" />} Sign in
            </Button>
          </form>

        </div>
      </main>
    </div>
  );
}

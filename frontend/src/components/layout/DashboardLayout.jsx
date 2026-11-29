import { useState } from "react";
import {
  Bell,
  ChevronDown,
  ClipboardCheck,
  FileCheck2,
  FileText,
  LayoutDashboard,
  LogOut,
  Menu,
  ShieldCheck,
  UsersRound,
  X,
} from "lucide-react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import useAuth from "../../hooks/useAuth.js";

const navigation = [
  { label: "Dashboard", to: "/dashboard", icon: LayoutDashboard },
  { label: "Policies", to: "/policies", icon: FileCheck2 },
  { label: "Claims", to: "/claims", icon: FileText },
  { label: "Approvals", to: "/approvals", icon: ClipboardCheck },
];

function NavigationLinks({ isAdmin, onNavigate }) {
  const links = isAdmin
    ? [...navigation, { label: "Users", to: "/users", icon: UsersRound }]
    : navigation;

  return (
    <nav aria-label="Main navigation" className="space-y-1">
      {links.map(({ label, to, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          onClick={onNavigate}
          className={({ isActive }) =>
            `group flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${
              isActive
                ? "bg-blue-600 text-white shadow-sm shadow-blue-900/20"
                : "text-slate-500 hover:bg-slate-100 hover:text-slate-900"
            }`
          }
        >
          <Icon aria-hidden="true" size={18} />
          {label}
        </NavLink>
      ))}
    </nav>
  );
}

function Sidebar({ isAdmin, onLogout, onNavigate }) {
  return (
    <div className="flex h-full flex-col">
      <div className="flex h-[76px] items-center gap-3 border-b border-slate-200 px-6">
        <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-700 text-white shadow-sm">
          <ShieldCheck aria-hidden="true" size={22} />
        </span>
        <div>
          <p className="text-sm font-bold tracking-[0.12em] text-slate-900">CLAIMSCARE</p>
          <p className="mt-0.5 text-[11px] font-medium tracking-wide text-slate-400">CLAIMS PLATFORM</p>
        </div>
      </div>

      <div className="px-4 pt-7">
        <p className="mb-3 px-3 text-[10px] font-bold uppercase tracking-[0.16em] text-slate-400">
          Workspace
        </p>
        <NavigationLinks isAdmin={isAdmin} onNavigate={onNavigate} />
      </div>

      <div className="mt-auto border-t border-slate-200 p-4">
        <button
          className="flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-slate-500 transition hover:bg-rose-50 hover:text-rose-700"
          onClick={onLogout}
          type="button"
        >
          <LogOut aria-hidden="true" size={18} />
          Log out
        </button>
        <div className="mt-4 rounded-xl bg-slate-50 p-3">
          <p className="text-xs font-semibold text-slate-700">ClaimsCare workspace</p>
          <p className="mt-1 text-[11px] leading-5 text-slate-500">
            Claims and policy operations in one place.
          </p>
        </div>
      </div>
    </div>
  );
}

export default function DashboardLayout() {
  const { user, profileError, logout } = useAuth();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const location = useLocation();
  const navigate = useNavigate();
  const activeSection = [...navigation, { label: "Users", to: "/users" }]
    .find((item) => item.to === location.pathname)?.label ?? "Dashboard";
  const isAdmin = user?.role?.toUpperCase() === "ADMIN";
  const displayName = user?.name || "Account";
  const initials = displayName === "Account"
    ? "CC"
    : displayName.split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase();

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-[252px] border-r border-slate-200 bg-white lg:block">
        <Sidebar isAdmin={isAdmin} onLogout={handleLogout} />
      </aside>

      {mobileMenuOpen && (
        <div className="fixed inset-0 z-50 lg:hidden">
          <button
            aria-label="Close navigation"
            className="absolute inset-0 bg-slate-950/30"
            onClick={() => setMobileMenuOpen(false)}
            type="button"
          />
          <aside className="relative h-full w-[280px] bg-white shadow-xl">
            <button
              aria-label="Close menu"
              className="absolute right-4 top-5 z-10 rounded-lg p-2 text-slate-500 hover:bg-slate-100"
              onClick={() => setMobileMenuOpen(false)}
              type="button"
            >
              <X size={18} />
            </button>
            <Sidebar
              isAdmin={isAdmin}
              onLogout={handleLogout}
              onNavigate={() => setMobileMenuOpen(false)}
            />
          </aside>
        </div>
      )}

      <div className="lg:pl-[252px]">
        <header className="sticky top-0 z-20 flex h-[76px] items-center justify-between border-b border-slate-200 bg-white/95 px-4 backdrop-blur sm:px-7 lg:px-9">
          <div className="flex min-w-0 items-center gap-3">
            <button
              aria-label={mobileMenuOpen ? "Close menu" : "Open menu"}
              className="rounded-lg p-2 text-slate-500 hover:bg-slate-100 lg:hidden"
              onClick={() => setMobileMenuOpen((open) => !open)}
              type="button"
            >
              <Menu size={20} />
            </button>
            <div className="min-w-0">
              <div className="hidden items-center gap-2 text-xs text-slate-400 sm:flex">
                <span>Workspace</span>
                <span aria-hidden="true">/</span>
                <span className="font-medium text-slate-600">{activeSection}</span>
              </div>
              <h1 className="truncate text-lg font-semibold tracking-tight text-slate-900 sm:mt-1 sm:text-xl">
                {activeSection}
              </h1>
            </div>
          </div>

          <div className="flex items-center gap-2 sm:gap-4">
            <button
              aria-label="Notifications"
              className="relative rounded-xl p-2.5 text-slate-500 transition hover:bg-slate-100 hover:text-slate-800"
              title="Notifications"
              type="button"
            >
              <Bell aria-hidden="true" size={19} />
            </button>
            <div className="h-8 w-px bg-slate-200" />
            <details className="relative">
              <summary className="flex cursor-pointer list-none items-center gap-2 rounded-xl p-1.5 pr-2 transition hover:bg-slate-50 sm:gap-3">
                <span className="flex h-9 w-9 items-center justify-center rounded-full bg-blue-100 text-xs font-bold text-blue-800">
                  {initials}
                </span>
                <span className="hidden max-w-[190px] text-left sm:block">
                  <span className="block truncate text-sm font-semibold text-slate-800">
                    {displayName}
                  </span>
                  <span className="mt-0.5 block truncate text-xs text-slate-500">
                    {user?.email || "Profile unavailable"}
                    {user?.role ? ` · ${user.role}` : ""}
                  </span>
                </span>
                <ChevronDown aria-hidden="true" className="hidden text-slate-400 sm:block" size={15} />
              </summary>
              <div className="absolute right-0 top-full mt-2 w-64 rounded-xl border border-slate-200 bg-white p-2 shadow-lg shadow-slate-900/10">
                <div className="border-b border-slate-100 px-3 py-2">
                  <p className="truncate text-sm font-semibold text-slate-800">{displayName}</p>
                  <p className="mt-1 truncate text-xs text-slate-500">{user?.email || "Profile unavailable"}</p>
                  {user?.role && (
                    <p className="mt-2 inline-flex rounded-full bg-blue-50 px-2 py-1 text-[11px] font-semibold text-blue-700">
                      {user.role}
                    </p>
                  )}
                  {profileError && (
                    <p className="mt-2 text-xs text-amber-700">
                      {profileError}
                    </p>
                  )}
                </div>
                <button
                  className="mt-1 flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-slate-600 hover:bg-rose-50 hover:text-rose-700"
                  onClick={handleLogout}
                  type="button"
                >
                  <LogOut aria-hidden="true" size={16} />
                  Log out
                </button>
              </div>
            </details>
          </div>
        </header>

        <main className="mx-auto w-full max-w-[1600px] px-4 py-6 sm:px-7 sm:py-8 lg:px-9">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

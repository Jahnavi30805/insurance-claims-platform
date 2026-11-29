import { useEffect, useMemo, useState } from "react";
import {
  Activity,
  CheckCircle2,
  FileCheck2,
  FileText,
  ShieldCheck,
  XCircle,
  Clock3,
} from "lucide-react";
import StatCard from "../../components/common/StatCard.jsx";
import ClaimsStatusChart from "../../components/dashboard/ClaimsStatusChart.jsx";
import MonthlyClaimsChart from "../../components/dashboard/MonthlyClaimsChart.jsx";
import PolicyDistributionChart from "../../components/dashboard/PolicyDistributionChart.jsx";
import RecentClaimsTable from "../../components/dashboard/RecentClaimsTable.jsx";
import { getApiErrorMessage } from "../../services/api.js";
import { getApprovals, getClaims, getPolicies } from "../../services/dashboardApi.js";

function ChartPanel({ title, description, children }) {
  return (
    <section className="rounded-2xl border border-slate-200/80 bg-white p-5 shadow-sm shadow-slate-200/50 sm:p-6">
      <div className="mb-5">
        <h2 className="text-base font-semibold text-slate-900">{title}</h2>
        <p className="mt-1 text-xs text-slate-500">{description}</p>
      </div>
      {children}
    </section>
  );
}

function statusCount(items, statusField, expected) {
  return items.filter((item) => String(item[statusField] || "").toUpperCase() === expected).length;
}

export default function Dashboard() {
  const [snapshot, setSnapshot] = useState({
    policies: { data: [], loading: true, error: null },
    claims: { data: [], loading: true, error: null },
    approvals: { data: [], loading: true, error: null },
  });

  useEffect(() => {
    let active = true;
    const requests = {
      policies: getPolicies,
      claims: getClaims,
      approvals: getApprovals,
    };

    Object.entries(requests).forEach(([key, request]) => {
      request()
        .then((data) => {
          if (active) {
            setSnapshot((current) => ({
              ...current,
              [key]: { data, loading: false, error: null },
            }));
          }
        })
        .catch((error) => {
          if (active) {
            setSnapshot((current) => ({
              ...current,
              [key]: {
                data: [],
                loading: false,
                error: getApiErrorMessage(
                  error,
                  `${key[0].toUpperCase()}${key.slice(1)}`,
                ),
              },
            }));
          }
        });
    });

    return () => {
      active = false;
    };
  }, []);

  const { policies, claims, approvals } = snapshot;
  const stats = useMemo(() => [
    {
      label: "Total policies",
      value: policies.loading || policies.error ? null : policies.data.length,
      detail: policies.error || "Policies in the portfolio",
      icon: ShieldCheck,
      tone: "blue",
      loading: policies.loading,
    },
    {
      label: "Active policies",
      value: policies.loading || policies.error ? null : statusCount(policies.data, "status", "ACTIVE"),
      detail: policies.error || "Based on current policy status",
      icon: FileCheck2,
      tone: "green",
      loading: policies.loading,
    },
    {
      label: "Total claims",
      value: claims.loading || claims.error ? null : claims.data.length,
      detail: claims.error || "Claims in the system",
      icon: FileText,
      tone: "violet",
      loading: claims.loading,
    },
    {
      label: "Pending claims",
      value: claims.loading || claims.error ? null : statusCount(claims.data, "status", "PENDING"),
      detail: claims.error || "Awaiting a decision",
      icon: Clock3,
      tone: "amber",
      loading: claims.loading,
    },
    {
      label: "Approved claims",
      value: approvals.loading || approvals.error ? null : statusCount(approvals.data, "decision", "APPROVED"),
      detail: approvals.error || "Recorded approval decisions",
      icon: CheckCircle2,
      tone: "green",
      loading: approvals.loading,
    },
    {
      label: "Rejected claims",
      value: approvals.loading || approvals.error ? null : statusCount(approvals.data, "decision", "REJECTED"),
      detail: approvals.error || "Recorded rejection decisions",
      icon: XCircle,
      tone: "red",
      loading: approvals.loading,
    },
  ], [policies, claims, approvals]);

  const today = new Intl.DateTimeFormat(undefined, {
    weekday: "long",
    month: "long",
    day: "numeric",
    year: "numeric",
  }).format(new Date());

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-end">
        <div>
          <p className="text-sm font-medium text-blue-700">Overview</p>
          <h2 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900 sm:text-[28px]">
            Claims at a glance
          </h2>
          <p className="mt-2 text-sm text-slate-500">A live view of policies, claims, and decisions.</p>
        </div>
        <p className="text-xs font-medium text-slate-400">{today}</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {stats.map((stat) => (
          <StatCard key={stat.label} {...stat} />
        ))}
      </div>

      <div className="grid gap-5 xl:grid-cols-2">
        <ChartPanel title="Claims by status" description="Distribution from the claims service">
          <ClaimsStatusChart
            claims={claims.data}
            error={claims.error}
            loading={claims.loading}
          />
        </ChartPanel>
        <ChartPanel title="Monthly claims overview" description="Submission volume over time">
          <MonthlyClaimsChart error={claims.error} />
        </ChartPanel>
      </div>

      <div className="grid gap-5 xl:grid-cols-[0.85fr_1.15fr]">
        <ChartPanel title="Policy distribution" description="Portfolio mix by policy type">
          <PolicyDistributionChart
            policies={policies.data}
            error={policies.error}
            loading={policies.loading}
          />
        </ChartPanel>
        <div className="min-w-0">
          <div className="mb-4 flex items-center gap-2 text-xs text-slate-500">
            <Activity aria-hidden="true" className="text-blue-600" size={15} />
            All statistics are calculated from the latest API responses.
          </div>
          <RecentClaimsTable
            claims={claims.data}
            error={claims.error}
            loading={claims.loading}
          />
        </div>
      </div>
    </div>
  );
}

export default function PolicyDistributionChart({ policies, loading, error }) {
  if (loading) return <ChartMessage>Loading policy data…</ChartMessage>;
  if (error) return <ChartMessage tone="error">{error}</ChartMessage>;
  if (!policies.length) return <ChartMessage>No policies to display yet.</ChartMessage>;

  const counts = policies.reduce((result, policy) => {
    const type = (policy.policyType || "Unspecified").trim();
    result[type] = (result[type] || 0) + 1;
    return result;
  }, {});
  const items = Object.entries(counts).sort((left, right) => right[1] - left[1]);
  const total = policies.length;

  return (
    <div className="space-y-5 py-2">
      {items.map(([type, count], index) => {
        const percentage = (count / total) * 100;
        const colors = ["bg-blue-600", "bg-violet-500", "bg-cyan-500", "bg-emerald-500", "bg-amber-500"];
        return (
          <div key={type}>
            <div className="mb-2 flex items-center justify-between gap-3">
              <div className="flex min-w-0 items-center gap-2">
                <span className={`h-2.5 w-2.5 shrink-0 rounded-full ${colors[index % colors.length]}`} />
                <span className="truncate text-sm font-medium text-slate-700">{type}</span>
              </div>
              <span className="shrink-0 text-xs font-medium text-slate-500">
                {count.toLocaleString()} · {percentage.toFixed(0)}%
              </span>
            </div>
            <div
              aria-label={`${type}: ${count} policies`}
              className="h-2 overflow-hidden rounded-full bg-slate-100"
              role="img"
            >
              <div
                className={`h-full rounded-full ${colors[index % colors.length]}`}
                style={{ width: `${percentage}%` }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}

function ChartMessage({ children, tone }) {
  return (
    <div className={`flex min-h-48 items-center justify-center rounded-xl border border-dashed px-5 text-center text-sm ${
      tone === "error" ? "border-rose-200 bg-rose-50/50 text-rose-700" : "border-slate-200 bg-slate-50/60 text-slate-500"
    }`}>
      {children}
    </div>
  );
}

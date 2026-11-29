const colors = [
  { name: "Pending", color: "bg-amber-500" },
  { name: "Approved", color: "bg-emerald-500" },
  { name: "Rejected", color: "bg-rose-500" },
  { name: "Other", color: "bg-slate-400" },
];

export default function ClaimsStatusChart({ claims, loading, error }) {
  if (loading) {
    return <ChartMessage>Loading claim status data…</ChartMessage>;
  }

  if (error) {
    return <ChartMessage tone="error">{error}</ChartMessage>;
  }

  if (!claims.length) {
    return <ChartMessage>No claims to display yet.</ChartMessage>;
  }

  const counts = claims.reduce((result, claim) => {
    const status = (claim.status || "OTHER").toUpperCase();
    result[status] = (result[status] || 0) + 1;
    return result;
  }, {});
  const total = claims.length;
  const items = Object.entries(counts).sort(([left], [right]) => left.localeCompare(right));
  const palette = {
    PENDING: "#f59e0b",
    APPROVED: "#10b981",
    REJECTED: "#f43f5e",
  };
  const segments = items.reduce((result, [status, count]) => {
    const previous = result.length ? result[result.length - 1].end : 0;
    const end = previous + (count / total) * 100;
    result.push({ status, count, start: previous, end, color: palette[status] || "#94a3b8" });
    return result;
  }, []);

  return (
    <div className="flex flex-col items-center gap-7 py-3 sm:flex-row sm:justify-center sm:gap-12">
      <div className="relative h-40 w-40 shrink-0">
        <svg aria-label="Claims by status" className="h-full w-full -rotate-90" role="img" viewBox="0 0 42 42">
          <circle className="fill-none stroke-slate-100" cx="21" cy="21" r="15.915" strokeWidth="7" />
          {segments.map((segment) => (
            <circle
              key={segment.status}
              className="fill-none"
              cx="21"
              cy="21"
              r="15.915"
              stroke={segment.color}
              strokeDasharray={`${segment.end - segment.start} ${100 - (segment.end - segment.start)}`}
              strokeDashoffset={-segment.start}
              strokeWidth="7"
            />
          ))}
        </svg>
        <div className="absolute inset-0 flex flex-col items-center justify-center">
          <span className="text-2xl font-semibold tracking-tight text-slate-900">{total.toLocaleString()}</span>
          <span className="mt-0.5 text-xs text-slate-500">Total claims</span>
        </div>
      </div>
      <div className="grid w-full max-w-xs grid-cols-2 gap-x-6 gap-y-4">
        {items.map(([status, count]) => {
          const color = colors.find((item) => item.name.toUpperCase() === status)?.color || "bg-slate-400";
          return (
            <div key={status} className="flex items-center gap-2">
              <span className={`h-2.5 w-2.5 rounded-full ${color}`} />
              <div className="min-w-0">
                <p className="truncate text-xs capitalize text-slate-500">{status.toLowerCase()}</p>
                <p className="text-sm font-semibold text-slate-800">{count.toLocaleString()}</p>
              </div>
            </div>
          );
        })}
      </div>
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

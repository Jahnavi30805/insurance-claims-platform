export default function MonthlyClaimsChart({ error }) {
  return (
    <div className={`flex min-h-48 flex-col items-center justify-center rounded-xl border border-dashed px-5 text-center ${
      error
        ? "border-rose-200 bg-rose-50/50 text-rose-700"
        : "border-slate-200 bg-slate-50/60 text-slate-500"
    }`}>
      <p className="text-sm font-semibold">
      {error || "Monthly history is unavailable."}
      </p>
    {!error && (
      <p className="mt-2 max-w-sm text-xs leading-5">
        The claims API does not include a submission date, so monthly totals cannot be calculated from current records.
      </p>
    )}
    </div>
  );
}

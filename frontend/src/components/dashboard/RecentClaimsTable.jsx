import { useState } from "react";
import { ArrowDown, ArrowUp, ArrowUpDown, Search, X } from "lucide-react";

const statusStyles = {
  PENDING: "bg-amber-50 text-amber-700 ring-amber-600/15",
  APPROVED: "bg-emerald-50 text-emerald-700 ring-emerald-600/15",
  REJECTED: "bg-rose-50 text-rose-700 ring-rose-600/15",
};

const sortableColumns = [
  { key: "id", label: "Claim ID" },
  { key: "claimNumber", label: "Claim number" },
  { key: "policyNumber", label: "Policy number" },
  { key: "claimAmount", label: "Claim amount" },
  { key: "status", label: "Status" },
];

function displayAmount(value) {
  if (typeof value !== "number" || !Number.isFinite(value)) return "—";

  return new Intl.NumberFormat(undefined, {
    maximumFractionDigits: 2,
  }).format(value);
}

export default function RecentClaimsTable({ claims, loading, error }) {
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [sort, setSort] = useState({ key: "id", direction: "desc" });
  const [selectedClaim, setSelectedClaim] = useState(null);
  const statuses = [...new Set(claims.map((claim) => claim.status).filter(Boolean))].sort();

  const query = search.trim().toLowerCase();
  const rows = [...claims]
      .filter((claim) => statusFilter === "ALL" || claim.status === statusFilter)
      .filter((claim) => {
        if (!query) return true;
        return [
          claim.id,
          claim.claimNumber,
          claim.policyNumber,
          claim.claimantName,
          claim.status,
        ].some((value) => String(value ?? "").toLowerCase().includes(query));
      })
      .sort((left, right) => {
        const leftValue = left[sort.key] ?? "";
        const rightValue = right[sort.key] ?? "";
        const order = typeof leftValue === "number" && typeof rightValue === "number"
          ? leftValue - rightValue
          : String(leftValue).localeCompare(String(rightValue), undefined, { numeric: true });
        return sort.direction === "asc" ? order : -order;
      })
      .slice(0, 8);

  const toggleSort = (key) => {
    setSort((current) => ({
      key,
      direction: current.key === key && current.direction === "asc" ? "desc" : "asc",
    }));
  };

  return (
    <>
      <section className="overflow-hidden rounded-2xl border border-slate-200/80 bg-white shadow-sm shadow-slate-200/50">
        <div className="flex flex-col gap-3 border-b border-slate-100 p-4 sm:flex-row sm:items-center sm:justify-between sm:px-5">
          <div>
            <h2 className="text-base font-semibold text-slate-900">Recent claims</h2>
            <p className="mt-1 text-xs text-slate-500">The latest claims available from the claims service</p>
          </div>
          <div className="flex flex-col gap-2 sm:flex-row">
            <label className="relative block">
              <Search aria-hidden="true" className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
              <span className="sr-only">Search claims</span>
              <input
                className="h-10 w-full rounded-lg border border-slate-200 bg-white pl-9 pr-3 text-sm outline-none transition placeholder:text-slate-400 focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10 sm:w-56"
                onChange={(event) => setSearch(event.target.value)}
                placeholder="Search claims"
                type="search"
                value={search}
              />
            </label>
            <label className="sr-only" htmlFor="claim-status-filter">Filter by status</label>
            <select
              className="h-10 rounded-lg border border-slate-200 bg-white px-3 text-sm text-slate-700 outline-none focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10"
              id="claim-status-filter"
              onChange={(event) => setStatusFilter(event.target.value)}
              value={statusFilter}
            >
              <option value="ALL">All statuses</option>
              {statuses.map((status) => <option key={status} value={status}>{status}</option>)}
            </select>
          </div>
        </div>

        {error ? (
          <div className="p-10 text-center">
            <p className="text-sm font-semibold text-rose-700">Claims could not be loaded</p>
            <p className="mt-1 text-sm text-slate-500">{error}</p>
          </div>
        ) : loading ? (
          <div aria-live="polite" className="space-y-3 p-5">
            <p className="text-sm text-slate-500">Loading claims…</p>
            {[1, 2, 3].map((row) => (
              <div className="h-10 animate-pulse rounded-lg bg-slate-100" key={row} />
            ))}
          </div>
        ) : claims.length === 0 ? (
          <div className="p-10 text-center">
            <p className="text-sm font-semibold text-slate-800">No claims yet</p>
            <p className="mt-1 text-sm text-slate-500">Claims will appear here when the service has records.</p>
          </div>
        ) : rows.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500">No claims match these filters.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[880px] border-collapse text-left">
              <thead className="bg-slate-50/80">
                <tr>
                  {sortableColumns.map(({ key, label }) => (
                    <th className="px-5 py-3 text-[11px] font-semibold uppercase tracking-wide text-slate-500" key={key}>
                      <button
                        className="inline-flex items-center gap-1.5 hover:text-slate-900"
                        onClick={() => toggleSort(key)}
                        type="button"
                      >
                        {label}
                        {sort.key === key
                          ? sort.direction === "asc" ? <ArrowUp size={13} /> : <ArrowDown size={13} />
                          : <ArrowUpDown className="opacity-40" size={13} />}
                      </button>
                    </th>
                  ))}
                  <th className="px-5 py-3 text-[11px] font-semibold uppercase tracking-wide text-slate-500">Submitted</th>
                  <th className="px-5 py-3 text-right text-[11px] font-semibold uppercase tracking-wide text-slate-500">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {rows.map((claim, index) => {
                  const status = (claim.status || "UNKNOWN").toUpperCase();
                  return (
                    <tr className="transition hover:bg-slate-50/80" key={claim.id ?? claim.claimNumber ?? index}>
                      <td className="px-5 py-4 text-sm font-medium text-slate-600">{claim.id ?? "—"}</td>
                      <td className="px-5 py-4 text-sm font-semibold text-slate-900">{claim.claimNumber || "—"}</td>
                      <td className="px-5 py-4 text-sm text-slate-600">{claim.policyNumber || "—"}</td>
                      <td className="px-5 py-4 text-sm font-medium text-slate-800">{displayAmount(claim.claimAmount)}</td>
                      <td className="px-5 py-4">
                        <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${statusStyles[status] || "bg-slate-100 text-slate-600 ring-slate-500/10"}`}>
                          {status}
                        </span>
                      </td>
                      <td className="px-5 py-4 text-sm text-slate-400" title="Submission date is not provided by the claims API">—</td>
                      <td className="px-5 py-4 text-right">
                        <button
                          className="rounded-lg px-3 py-1.5 text-xs font-semibold text-blue-700 transition hover:bg-blue-50"
                          onClick={() => setSelectedClaim(claim)}
                          type="button"
                        >
                          View details
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
        {!error && !loading && claims.length > 0 && (
          <div className="border-t border-slate-100 px-5 py-3 text-xs text-slate-500">
            Showing {rows.length} of {claims.length.toLocaleString()} claims
          </div>
        )}
      </section>

      {selectedClaim && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/40 p-4" onClick={() => setSelectedClaim(null)} role="presentation">
          <section
            aria-labelledby="claim-detail-title"
            aria-modal="true"
            className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl"
            onClick={(event) => event.stopPropagation()}
            role="dialog"
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-blue-700">Claim details</p>
                <h3 className="mt-1 text-xl font-semibold text-slate-900" id="claim-detail-title">
                  {selectedClaim.claimNumber || "Claim"}
                </h3>
              </div>
              <button
                aria-label="Close claim details"
                className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700"
                onClick={() => setSelectedClaim(null)}
                type="button"
              >
                <X size={18} />
              </button>
            </div>
            <dl className="mt-6 grid grid-cols-2 gap-x-5 gap-y-4 text-sm">
              <Detail label="Claim ID" value={selectedClaim.id} />
              <Detail label="Policy number" value={selectedClaim.policyNumber} />
              <Detail label="Claimant" value={selectedClaim.claimantName} />
              <Detail label="Amount" value={displayAmount(selectedClaim.claimAmount)} />
              <Detail label="Status" value={selectedClaim.status} />
              <Detail label="Submitted" value="Unavailable from API" />
              <div className="col-span-2">
                <dt className="text-xs font-medium text-slate-500">Description</dt>
                <dd className="mt-1 text-slate-800">{selectedClaim.description || "No description provided."}</dd>
              </div>
            </dl>
          </section>
        </div>
      )}
    </>
  );
}

function Detail({ label, value }) {
  return (
    <div>
      <dt className="text-xs font-medium text-slate-500">{label}</dt>
      <dd className="mt-1 font-medium text-slate-800">{value ?? "—"}</dd>
    </div>
  );
}

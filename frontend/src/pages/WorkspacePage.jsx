import { ArrowRight, Construction } from "lucide-react";
import { Link } from "react-router-dom";

export default function WorkspacePage({ section }) {
  return (
    <section className="flex min-h-[420px] flex-col items-center justify-center rounded-2xl border border-slate-200/80 bg-white px-6 py-12 text-center shadow-sm shadow-slate-200/50">
      <span className="flex h-14 w-14 items-center justify-center rounded-2xl bg-blue-50 text-blue-700">
        <Construction aria-hidden="true" size={25} />
      </span>
      <p className="mt-5 text-xs font-semibold uppercase tracking-[0.16em] text-blue-700">Workspace</p>
      <h2 className="mt-2 text-2xl font-semibold tracking-tight text-slate-900">{section}</h2>
      <p className="mt-2 max-w-md text-sm leading-6 text-slate-500">
        This section is ready for future workflows. The dashboard currently provides the live portfolio overview.
      </p>
      <Link
        className="mt-6 inline-flex items-center gap-2 rounded-xl bg-blue-700 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-800"
        to="/dashboard"
      >
        Back to dashboard
        <ArrowRight aria-hidden="true" size={16} />
      </Link>
    </section>
  );
}

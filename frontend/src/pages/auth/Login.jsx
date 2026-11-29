import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowRight, LockKeyhole, Mail, ShieldCheck, UserRound } from "lucide-react";
import useAuth from "../../hooks/useAuth.js";
import api from "../../services/api.js";

function Login() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [isSignup, setIsSignup] = useState(false);
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("POLICYHOLDER");
  const [message, setMessage] = useState("");

  const handleLogin = async (event) => {
    event.preventDefault();

    try {
      const response = await api.post("/auth/login", { email, password });
      login(response.data);
      navigate("/dashboard", { replace: true });
    } catch (error) {
      console.error(error);

      if (error.response) {
        setMessage(
          `Login failed: ${error.response.status} ${error.response.statusText}`,
        );
      } else {
        setMessage("Login failed: Cannot connect to server");
      }
    }
  };

  const handleSignup = async (event) => {
    event.preventDefault();

    try {
      await api.post("/auth/register", { name, email, password, role });
      setMessage("Registration successful! You can now login.");
      setIsSignup(false);
      setName("");
      setEmail("");
      setPassword("");
    } catch (error) {
      console.error(error);

      if (error.response) {
        setMessage(
          `Registration failed: ${error.response.status} ${error.response.statusText}`,
        );
      } else {
        setMessage("Registration failed: Cannot connect to server");
      }
    }
  };

  const switchMode = () => {
    setIsSignup(!isSignup);
    setMessage("");
  };

  return (
    <main className="relative flex min-h-screen items-center justify-center overflow-hidden bg-slate-950 px-4 py-12 sm:px-6">
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,_var(--tw-gradient-stops))] from-blue-900/35 via-slate-950 to-slate-950" />
      <div className="relative grid w-full max-w-5xl overflow-hidden rounded-3xl border border-white/10 bg-white shadow-2xl shadow-black/30 lg:grid-cols-[1.05fr_0.95fr]">
        <section className="hidden flex-col justify-between bg-gradient-to-br from-blue-700 via-blue-800 to-indigo-950 p-10 text-white lg:flex xl:p-14">
          <div className="flex items-center gap-3">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-white/15">
              <ShieldCheck aria-hidden="true" size={25} />
            </span>
            <span className="text-sm font-semibold tracking-wide">
              CLAIMSCARE
            </span>
          </div>
          <div className="max-w-md">
            <p className="mb-4 text-sm font-semibold uppercase tracking-[0.2em] text-blue-200">
              Insurance claims, made clearer
            </p>
            <h1 className="text-4xl font-semibold leading-tight tracking-tight xl:text-5xl">
              A smoother path from claim to care.
            </h1>
            <p className="mt-5 text-base leading-7 text-blue-100/80">
              Sign in to manage your insurance claims and keep every step
              organized in one place.
            </p>
          </div>
          <p className="text-sm text-blue-200/75">
            Secure access for policyholders and claims teams.
          </p>
        </section>

        <section className="px-6 py-10 sm:px-10 sm:py-12">
          <div className="mx-auto max-w-md">
            <div className="mb-9 flex items-center gap-3 lg:hidden">
              <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-700 text-white">
                <ShieldCheck aria-hidden="true" size={25} />
              </span>
              <span className="text-sm font-bold tracking-wide text-slate-900">
                CLAIMSCARE
              </span>
            </div>

            <p className="text-sm font-semibold text-blue-700">
              {isSignup ? "CREATE YOUR ACCOUNT" : "WELCOME BACK"}
            </p>
            <h2 className="mt-2 text-3xl font-semibold tracking-tight text-slate-900">
              {isSignup ? "Get started" : "Sign in"}
            </h2>
            <p className="mt-2 text-sm leading-6 text-slate-500">
              {isSignup
                ? "Create an account to access the claims platform."
                : "Enter your details to access your account."}
            </p>

            <form
              className="mt-8 space-y-5"
              onSubmit={isSignup ? handleSignup : handleLogin}
            >
              {isSignup && (
                <label className="block">
                  <span className="mb-2 block text-sm font-medium text-slate-700">
                    Full name
                  </span>
                  <span className="relative block">
                    <UserRound
                      aria-hidden="true"
                      className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"
                      size={18}
                    />
                    <input
                      autoComplete="name"
                      className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 text-sm text-slate-900 outline-none transition placeholder:text-slate-400 focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10"
                      placeholder="Your name"
                      required
                      type="text"
                      value={name}
                      onChange={(event) => setName(event.target.value)}
                    />
                  </span>
                </label>
              )}

              <label className="block">
                <span className="mb-2 block text-sm font-medium text-slate-700">
                  Email address
                </span>
                <span className="relative block">
                  <Mail
                    aria-hidden="true"
                    className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"
                    size={18}
                  />
                  <input
                    autoComplete="email"
                    className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 text-sm text-slate-900 outline-none transition placeholder:text-slate-400 focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10"
                    placeholder="you@example.com"
                    required
                    type="email"
                    value={email}
                    onChange={(event) => setEmail(event.target.value)}
                  />
                </span>
              </label>

              <label className="block">
                <span className="mb-2 block text-sm font-medium text-slate-700">
                  Password
                </span>
                <span className="relative block">
                  <LockKeyhole
                    aria-hidden="true"
                    className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"
                    size={18}
                  />
                  <input
                    autoComplete={isSignup ? "new-password" : "current-password"}
                    className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 text-sm text-slate-900 outline-none transition placeholder:text-slate-400 focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10"
                    placeholder="Enter your password"
                    required
                    type="password"
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                  />
                </span>
              </label>

              {isSignup && (
                <label className="block">
                  <span className="mb-2 block text-sm font-medium text-slate-700">
                    Account type
                  </span>
                  <select
                    className="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-4 focus:ring-blue-500/10"
                    value={role}
                    onChange={(event) => setRole(event.target.value)}
                  >
                    <option value="POLICYHOLDER">Policyholder</option>
                    <option value="ADJUSTER">Adjuster</option>
                    <option value="ADMIN">Admin</option>
                  </select>
                </label>
              )}

              <button
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-blue-700 px-4 py-3.5 text-sm font-semibold text-white shadow-lg shadow-blue-700/20 transition hover:bg-blue-800 focus:outline-none focus:ring-4 focus:ring-blue-500/25"
                type="submit"
              >
                {isSignup ? "Create account" : "Sign in"}
                <ArrowRight aria-hidden="true" size={17} />
              </button>
            </form>

            {message && (
              <p
                aria-live="polite"
                className="mt-5 rounded-xl bg-slate-50 px-4 py-3 text-sm text-slate-700"
              >
                {message}
              </p>
            )}

            <p className="mt-7 text-center text-sm text-slate-500">
              {isSignup ? "Already have an account?" : "New to ClaimsCare?"}{" "}
              <button
                className="font-semibold text-blue-700 hover:text-blue-800"
                onClick={switchMode}
                type="button"
              >
                {isSignup ? "Sign in" : "Create account"}
              </button>
            </p>
          </div>
        </section>
      </div>
    </main>
  );
}

export default Login;

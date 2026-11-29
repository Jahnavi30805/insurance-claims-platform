import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext.jsx";
import useAuth from "./hooks/useAuth.js";
import Dashboard from "./pages/dashboard/Dashboard.jsx";
import Login from "./pages/auth/Login.jsx";
import DashboardLayout from "./components/layout/DashboardLayout.jsx";
import WorkspacePage from "./pages/WorkspacePage.jsx";

function ProtectedRoutes() {
  const { token, user } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={token ? <Navigate to="/dashboard" replace /> : <Login />}
      />
      <Route element={token ? <Outlet /> : <Navigate to="/login" replace />}>
        <Route element={<DashboardLayout />}>
          <Route index element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/policies" element={<WorkspacePage section="Policies" />} />
          <Route path="/claims" element={<WorkspacePage section="Claims" />} />
          <Route path="/approvals" element={<WorkspacePage section="Approvals" />} />
          <Route
            path="/users"
            element={
              user?.role?.toUpperCase() === "ADMIN"
                ? <WorkspacePage section="Users" />
                : <Navigate to="/dashboard" replace />
            }
          />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to={token ? "/dashboard" : "/login"} replace />} />
    </Routes>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ProtectedRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;

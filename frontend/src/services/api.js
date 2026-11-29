
import axios from "axios";

const api = axios.create({
  baseURL: "/api",
  headers: {
    "Content-Type": "application/json",
  },
});

export function getApiErrorMessage(error, resource) {
  const status = error?.response?.status;

  if (status === 401) {
    return "Your session has expired. Sign in again.";
  }

  if (status === 403) {
    return `You do not have permission to access ${resource}.`;
  }

  if (Number.isInteger(status) && status >= 500) {
    return `${resource} service is unavailable (HTTP ${status}).`;
  }

  if (Number.isInteger(status)) {
    return `${resource} request failed (HTTP ${status}).`;
  }

  if (error?.request) {
    return `Cannot reach ${resource} service. Check that the backend is running.`;
  }

  return error instanceof Error ? error.message : `Unable to load ${resource}.`;
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && localStorage.getItem("token")) {
      localStorage.removeItem("token");
      window.dispatchEvent(new Event("auth:expired"));
    }

    return Promise.reject(error);
  },
);

export default api;

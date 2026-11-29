import api from "./api.js";

async function getList(path) {
  const { data } = await api.get(path);

  if (!Array.isArray(data)) {
    throw new Error(`Unexpected response from ${path}`);
  }

  return data;
}

export function getPolicies() {
  return getList("/policies");
}

export function getClaims() {
  return getList("/claims");
}

export function getApprovals() {
  return getList("/approvals");
}

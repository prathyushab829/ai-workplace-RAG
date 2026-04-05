export type WorkRequest = {
  id: string;
  title: string;
  description: string;
  location?: string;
  status: string;
  createdAt: string;
  summary?: string;
  category?: string;
  priority?: string;
};

const BASE = "http://localhost:8080";

export async function createRequest(payload: {title: string; description: string; location?: string}) {
  const res = await fetch(`${BASE}/api/requests`, {
    method: "POST",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify(payload),
  });
  if (!res.ok) throw new Error("Failed to create request");
  return (await res.json()) as WorkRequest;
}

export async function listRequests(params: {status?: string; priority?: string; category?: string}) {
  const qs = new URLSearchParams();
  if (params.status) qs.set("status", params.status);
  if (params.priority) qs.set("priority", params.priority);
  if (params.category) qs.set("category", params.category);

  const res = await fetch(`${BASE}/api/requests?${qs.toString()}`);
  if (!res.ok) throw new Error("Failed to list requests");
  return (await res.json()) as WorkRequest[];
}

export async function updateStatus(id: string, status: string) {
  const res = await fetch(`${BASE}/api/requests/${id}`, {
    method: "PATCH",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({status}),
  });
  if (!res.ok) throw new Error("Failed to update status");
  return (await res.json()) as WorkRequest;
}
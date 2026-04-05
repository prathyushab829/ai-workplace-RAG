import { useEffect, useState } from "react";
import { createRequest, listRequests, updateStatus, WorkRequest } from "./api";
import RequestForm from "./components/RequestForm";
import Filters from "./components/Filters";
import RequestList from "./components/RequestList";

export default function App() {
  const [items, setItems] = useState<WorkRequest[]>([]);
  const [filters, setFilters] = useState<{status?: string; priority?: string; category?: string}>({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function refresh() {
    setLoading(true);
    setError(null);
    try {
      const data = await listRequests(filters);
      setItems(data);
    } catch (e: any) {
      setError(e.message ?? "Error");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { refresh(); }, [filters.status, filters.priority, filters.category]);

  async function onCreate(payload: {title: string; description: string; location?: string}) {
    await createRequest(payload);
    await refresh();
  }

  async function onStatusChange(id: string, status: string) {
    await updateStatus(id, status);
    await refresh();
  }

  return (
    <div style={{ maxWidth: 980, margin: "0 auto", padding: 16, fontFamily: "system-ui" }}>
      <h1>AI Workplace Ops Assistant</h1>
      <p style={{ marginTop: -8, opacity: 0.8 }}>
        Submit a request → AI summarizes, categorizes, prioritizes, and suggests next actions.
      </p>

      <div style={{ display: "grid", gap: 16, gridTemplateColumns: "1fr 1fr" }}>
        <div>
          <h2>Create Request</h2>
          <RequestForm onCreate={onCreate} />
        </div>
        <div>
          <h2>Filters</h2>
          <Filters value={filters} onChange={setFilters} />
        </div>
      </div>

      <div style={{ marginTop: 24 }}>
        <h2>Requests</h2>
        {error && <div style={{ color: "crimson" }}>{error}</div>}
        {loading ? <div>Loading…</div> : <RequestList items={items} onStatusChange={onStatusChange} />}
      </div>
    </div>
  );
}
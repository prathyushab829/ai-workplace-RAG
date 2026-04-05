import { WorkRequest } from "../api";

export default function RequestList({
  items,
  onStatusChange,
}: {
  items: WorkRequest[];
  onStatusChange: (id: string, status: string) => Promise<void>;
}) {
  return (
    <div style={{ display: "grid", gap: 12 }}>
      {items.map((r) => (
        <div key={r.id} style={{ border: "1px solid #333", borderRadius: 8, padding: 12 }}>
          <div style={{ display: "flex", justifyContent: "space-between", gap: 12 }}>
            <div>
              <div style={{ fontWeight: 700 }}>{r.title}</div>
              <div style={{ opacity: 0.8, fontSize: 13 }}>{r.location ?? "—"} • {new Date(r.createdAt).toLocaleString()}</div>
            </div>
            <select value={r.status} onChange={(e) => onStatusChange(r.id, e.target.value)}>
              <option value="Open">Open</option>
              <option value="In Progress">In Progress</option>
              <option value="Done">Done</option>
            </select>
          </div>

          <div style={{ marginTop: 8, opacity: 0.9 }}>{r.description}</div>

          <div style={{ marginTop: 10 }}>
            <div><b>AI Summary:</b> {r.summary ?? "—"}</div>
            <div style={{ display: "flex", gap: 12, marginTop: 6, opacity: 0.9 }}>
              <div><b>Category:</b> {r.category ?? "—"}</div>
              <div><b>Priority:</b> {r.priority ?? "—"}</div>
            </div>
          </div>
        </div>
      ))}
      {items.length === 0 && <div style={{ opacity: 0.7 }}>No requests yet.</div>}
    </div>
  );
}
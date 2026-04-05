export default function Filters({
  value,
  onChange,
}: {
  value: {status?: string; priority?: string; category?: string};
  onChange: (v: {status?: string; priority?: string; category?: string}) => void;
}) {
  return (
    <div style={{ display: "grid", gap: 8 }}>
      <select value={value.status ?? ""} onChange={(e) => onChange({ ...value, status: e.target.value || undefined })}>
        <option value="">Any status</option>
        <option value="Open">Open</option>
        <option value="In Progress">In Progress</option>
        <option value="Done">Done</option>
      </select>

      <select value={value.priority ?? ""} onChange={(e) => onChange({ ...value, priority: e.target.value || undefined })}>
        <option value="">Any priority</option>
        <option value="Low">Low</option>
        <option value="Medium">Medium</option>
        <option value="High">High</option>
      </select>

      <select value={value.category ?? ""} onChange={(e) => onChange({ ...value, category: e.target.value || undefined })}>
        <option value="">Any category</option>
        <option value="IT">IT</option>
        <option value="Facilities">Facilities</option>
        <option value="HR">HR</option>
        <option value="Security">Security</option>
        <option value="Other">Other</option>
      </select>
    </div>
  );
}
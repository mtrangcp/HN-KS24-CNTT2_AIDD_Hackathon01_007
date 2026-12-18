async function request(path, options) {
  const response = await fetch("/api" + path, options);
  const data = await response.json().catch(() => null);
  if (!response.ok || data === null) {
    throw new Error(data?.error || "Phản hồi không hợp lệ (" + response.status + ")");
  }
  return data;
}

function post(path, payload) {
  return request(path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
}

export const fetchHealth = () => request("/health");
export const fetchDoctors = () => request("/doctors");
export const createAppointment = (payload) => post("/appointments", payload);
export const updateAppointment = (id, action, payload) => post("/appointments/" + id + "/" + action, payload);
export const fetchHistory = (id) => request("/appointments/" + id + "/history");

export function fetchAppointments(filters, signal) {
  const query = new URLSearchParams(Object.entries(filters).filter(([, value]) => value));
  return request("/appointments?" + query, { signal });
}

export function fetchDoctorReport(range, signal) {
  return request("/reports/doctors?" + new URLSearchParams(range), { signal });
}

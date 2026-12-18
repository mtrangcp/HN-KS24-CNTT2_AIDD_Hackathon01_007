import { useEffect, useRef, useState } from "react";
import {
  createAppointment, fetchAppointments, fetchDoctorReport, fetchDoctors, fetchHealth,
  fetchHistory, updateAppointment,
} from "./api/appointmentsApi";

const SLOTS = ["08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
  "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"];
const STATUS = { BOOKED: "Đã đặt", CHECKED_IN: "Đã đến", COMPLETED: "Khám xong", CANCELLED: "Đã huỷ" };
const SPECIALTY = { GENERAL: "Đa khoa", PEDIATRICS: "Nhi khoa", DERMATOLOGY: "Da liễu" };
const ACTION = { "check-in": "Check-in", reschedule: "Đổi lịch", complete: "Hoàn tất", history: "Lịch sử" };
const COLUMNS = ["ID", "Bác sĩ", "Bệnh nhân", "Ngày hẹn", "Giờ", "Giờ đến", "Phí khám", "Trạng thái", "Thao tác"];
const money = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" });

export default function App() {
  const [today, setToday] = useState("");
  const [doctors, setDoctors] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [form, setForm] = useState({ doctorId: "", patientName: "", appointmentDate: "", startTime: "08:00" });
  const [filters, setFilters] = useState({ status: "", patient: "", specialty: "" });
  const [range, setRange] = useState({ from: "", to: "" });
  const [reportQuery, setReportQuery] = useState(null);
  const [report, setReport] = useState(null);
  const [banner, setBanner] = useState(null);
  const [panel, setPanel] = useState(null);
  const [values, setValues] = useState({});
  const [history, setHistory] = useState(null);
  const [busy, setBusy] = useState(false);
  const [revision, setRevision] = useState(0);
  const panelRef = useRef(null);

  function showError(error) {
    setBanner({ type: "err", text: error.message });
  }

  useEffect(() => {
    let active = true;
    Promise.all([fetchHealth(), fetchDoctors()]).then(([health, directory]) => {
      if (!active) return;
      setToday(health.today);
      setDoctors(directory.doctors);
      setForm((current) => ({
        ...current, doctorId: String(directory.doctors[0]?.id ?? ""), appointmentDate: health.today,
      }));
      setRange({ from: health.today, to: health.today });
    }).catch((error) => { if (active) showError(error); });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    fetchAppointments(filters, controller.signal).then((data) => setAppointments(data.appointments))
      .catch((error) => { if (!controller.signal.aborted) showError(error); });
    return () => controller.abort();
  }, [filters, revision]);

  useEffect(() => {
    if (!reportQuery) return;
    const controller = new AbortController();
    fetchDoctorReport(reportQuery, controller.signal).then(setReport)
      .catch((error) => { if (!controller.signal.aborted) showError(error); });
    return () => controller.abort();
  }, [reportQuery, revision]);

  useEffect(() => {
    panelRef.current?.scrollIntoView({ block: "nearest" });
  }, [panel]);

  async function save(work) {
    setBusy(true);
    setBanner(null);
    try {
      await work();
      setRevision((previous) => previous + 1);
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  function handleCreate(event) {
    event.preventDefault();
    save(async () => {
      const { appointment } = await createAppointment({ ...form, doctorId: Number(form.doctorId) });
      setForm((current) => ({ ...current, patientName: "" }));
      setBanner({ type: "ok", text: "Đã đặt lịch #" + appointment.id });
    });
  }

  async function openPanel(action, appointment) {
    setPanel({ action, appointment });
    setValues({ arrivalTime: "", newDate: "", newStartTime: appointment.startTime, serviceFee: "", discountCode: "" });
    setBanner(null);
    if (action !== "history") return;
    setHistory(null);
    setBusy(true);
    try {
      const data = await fetchHistory(appointment.id);
      setHistory(data.history);
    } catch (error) {
      setHistory([]);
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  function handleAction(event) {
    event.preventDefault();
    const { action, appointment } = panel;
    save(async () => {
      const body = {
        "check-in": { arrivalTime: values.arrivalTime },
        reschedule: { newDate: values.newDate, newStartTime: values.newStartTime },
        complete: {
          serviceFee: values.serviceFee === "" ? undefined : Number(values.serviceFee),
          discountCode: values.discountCode,
        },
      }[action];
      const result = await updateAppointment(appointment.id, action, body);
      if (action === "reschedule") {
        setHistory(result.history);
        setPanel({ action: "history", appointment: result.appointment });
        setBanner({ type: "ok", text: "Đã đổi lịch #" + appointment.id + ". Phí " + money.format(result.fee) });
        return;
      }
      const text = action === "complete"
        ? "Đã hoàn tất #" + appointment.id + ". Giảm " + money.format(result.appointment.discountAmount)
          + ", tổng thu " + money.format(result.appointment.totalAmount)
        : "Đã check-in #" + appointment.id + " lúc " + result.appointment.arrivalTime;
      setBanner({ type: "ok", text });
      setPanel(null);
    });
  }

  function handleReport(event) {
    event.preventDefault();
    setBanner(null);
    setReport(null);
    setReportQuery({ ...range });
  }

  const formValue = (field) => (event) => setForm({ ...form, [field]: event.target.value });
  const filterValue = (field) => (event) => setFilters({ ...filters, [field]: event.target.value });
  const panelValue = (field) => (event) => setValues({ ...values, [field]: event.target.value });

  return (
    <main>
      <h1>ClinicQ</h1>
      <div className="meta">Quản lý lịch khám · Ngày hệ thống: {today || "…"}</div>
      {banner && <div className={"banner " + banner.type} role={banner.type === "err" ? "alert" : "status"}>{banner.text}</div>}

      <section className="card">
        <h2>Đặt lịch khám</h2>
        <form className="form-grid" onSubmit={handleCreate}>
          <label>Bác sĩ
            <select value={form.doctorId} onChange={formValue("doctorId")} required>
              <option value="">Chọn bác sĩ</option>
              {doctors.map((doctor) => <option key={doctor.id} value={doctor.id}>
                {doctor.name} · {SPECIALTY[doctor.specialty]} · {money.format(doctor.consultationFee)}
              </option>)}
            </select>
          </label>
          <label>Tên bệnh nhân
            <input value={form.patientName} onChange={formValue("patientName")} maxLength={100} required />
          </label>
          <label>Ngày hẹn
            <input type="date" value={form.appointmentDate} onChange={formValue("appointmentDate")} min={today || undefined} required />
          </label>
          <label>Giờ bắt đầu <SlotSelect value={form.startTime} onChange={formValue("startTime")} /></label>
          <button type="submit" disabled={busy || !doctors.length}>Đặt lịch</button>
        </form>
      </section>

      <section className="card">
        <h2>Danh sách lịch khám</h2>
        <div className="filter-row">
          <label>Trạng thái
            <SelectFilter value={filters.status} onChange={filterValue("status")} options={STATUS} all="Tất cả trạng thái" />
          </label>
          <label>Chuyên khoa
            <SelectFilter value={filters.specialty} onChange={filterValue("specialty")} options={SPECIALTY} all="Tất cả chuyên khoa" />
          </label>
          <label>Tìm tên bệnh nhân <input value={filters.patient} onChange={filterValue("patient")} /></label>
        </div>
        <Table columns={COLUMNS}>
          {!appointments.length && <tr><td colSpan="9">Không có lịch khám phù hợp.</td></tr>}
          {appointments.map((item) => (
            <tr key={item.id}>
              <td>{item.id}</td><td>{item.doctor.name}</td><td>{item.patientName}</td>
              <td>{item.appointmentDate}</td><td>{item.startTime}</td><td>{item.arrivalTime || "—"}</td>
              <td>{money.format(item.consultationFee)}</td><td>{STATUS[item.status]}</td>
              <td><div className="row-actions">
                {actionsFor(item.status).map((action) => (
                  <button key={action} type="button" className="secondary" disabled={busy}
                    aria-label={ACTION[action] + " #" + item.id + " " + item.patientName}
                    onClick={() => openPanel(action, item)}>{ACTION[action]}</button>
                ))}
              </div></td>
            </tr>
          ))}
        </Table>

        {panel && (
          <section ref={panelRef} className="action-panel" aria-label={ACTION[panel.action]}>
            <div className="action-heading">
              <h3>{ACTION[panel.action]} #{panel.appointment.id} · {panel.appointment.patientName}</h3>
              <button type="button" disabled={busy} className="secondary" onClick={() => setPanel(null)}>Đóng</button>
            </div>
            {panel.action === "history" ? <History entries={history} appointment={panel.appointment} /> : (
              <form className="filter-row" onSubmit={handleAction}>
                {panel.action === "check-in" && (
                  <label>Giờ đến <input type="time" value={values.arrivalTime} onChange={panelValue("arrivalTime")} required /></label>
                )}
                {panel.action === "reschedule" && <>
                  <label>Ngày mới <input type="date" value={values.newDate} onChange={panelValue("newDate")} required /></label>
                  <label>Giờ mới <SlotSelect value={values.newStartTime} onChange={panelValue("newStartTime")} /></label>
                </>}
                {panel.action === "complete" && <>
                  <label>Phí dịch vụ (VND)
                    <input type="number" min="0" step="1" value={values.serviceFee} onChange={panelValue("serviceFee")} />
                  </label>
                  <label>Mã giảm giá <input value={values.discountCode} onChange={panelValue("discountCode")} /></label>
                </>}
                <button type="submit" disabled={busy}>Xác nhận {ACTION[panel.action]}</button>
              </form>
            )}
          </section>
        )}
      </section>

      <section className="card">
        <h2>Báo cáo theo bác sĩ</h2>
        <form className="filter-row" onSubmit={handleReport}>
          <label>Từ ngày <input type="date" value={range.from}
            onChange={(event) => setRange({ ...range, from: event.target.value })} required /></label>
          <label>Đến ngày <input type="date" value={range.to}
            onChange={(event) => setRange({ ...range, to: event.target.value })} required /></label>
          <button type="submit">Xem báo cáo</button>
        </form>
        {report && <DoctorReport report={report} />}
      </section>
    </main>
  );
}

function actionsFor(status) {
  if (status === "BOOKED") return ["check-in", "reschedule", "history"];
  if (status === "CHECKED_IN") return ["complete", "history"];
  return ["history"];
}

function SlotSelect({ value, onChange }) {
  return <select value={value} onChange={onChange} required>
    {SLOTS.map((time) => <option key={time} value={time}>{time}</option>)}
  </select>;
}

function SelectFilter({ value, onChange, options, all }) {
  return <select value={value} onChange={onChange}>
    <option value="">{all}</option>
    {Object.entries(options).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
  </select>;
}

function Table({ columns, children }) {
  return <div className="table-scroll">
    <table>
      <thead><tr>{columns.map((column) => <th key={column} scope="col">{column}</th>)}</tr></thead>
      <tbody>{children}</tbody>
    </table>
  </div>;
}

function History({ entries, appointment }) {
  if (!entries) return <p>Đang tải lịch sử…</p>;
  return <>
    <p>{appointment.rescheduleCount} lần đổi · Tổng phí {money.format(appointment.rescheduleFee)}</p>
    {!entries.length ? <p>Chưa có chi tiết lịch sử đổi lịch.</p> : (
      <Table columns={["Ngày giờ cũ", "Ngày giờ mới", "Phí", "Ngày thực hiện"]}>
        {entries.map((entry) => <tr key={entry.id}>
          <td>{entry.oldDate} {entry.oldStartTime}</td><td>{entry.newDate} {entry.newStartTime}</td>
          <td>{money.format(entry.fee)}</td><td>{entry.performedOn}</td>
        </tr>)}
      </Table>
    )}
  </>;
}

function DoctorReport({ report }) {
  return <>
    <p>{report.from} đến {report.to}</p>
    <Table columns={["ID", "Bác sĩ", "Chuyên khoa", "Khám xong", "Đã huỷ", "Doanh thu"]}>
      {report.doctors.map((doctor) => <tr key={doctor.doctorId}>
        <td>{doctor.doctorId}</td><td>{doctor.doctorName}</td><td>{SPECIALTY[doctor.specialty]}</td>
        <td>{doctor.completedCount}</td><td>{doctor.cancelledCount}</td><td>{money.format(doctor.revenue)}</td>
      </tr>)}
    </Table>
  </>;
}

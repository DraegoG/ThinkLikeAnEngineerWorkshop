import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
const PATIENT_PATH = '/patient';
const DOCTOR_PATH = '/doctor';

function formatCurrentDate() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function App() {
  const [doctors, setDoctors] = useState([]);
  const [patientDoctorId, setPatientDoctorId] = useState('1');
  const [doctorDashboardId, setDoctorDashboardId] = useState('1');
  const [slots, setSlots] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [selectedSlotId, setSelectedSlotId] = useState(null);
  const [message, setMessage] = useState('Choose a doctor and select a slot.');
  const [patientName, setPatientName] = useState('Rahul Sharma');
  const [patientEmail, setPatientEmail] = useState('rahul@example.com');
  const [path, setPath] = useState(window.location.pathname);
  const currentDate = formatCurrentDate();

  useEffect(() => {
    if (path === '/') {
      window.history.replaceState({}, '', PATIENT_PATH);
      setPath(PATIENT_PATH);
    }
  }, [path]);

  useEffect(() => {
    const handlePopState = () => setPath(window.location.pathname || PATIENT_PATH);
    window.addEventListener('popstate', handlePopState);
    return () => window.removeEventListener('popstate', handlePopState);
  }, []);

  useEffect(() => {
    fetch(`${API}/doctors`)
      .then((r) => r.json())
      .then((data) => {
        setDoctors(data);
        if (data.length > 0) {
          const firstDoctorId = String(data[0].id);
          setPatientDoctorId((current) => current || firstDoctorId);
          setDoctorDashboardId((current) => current || firstDoctorId);
        }
      });
  }, []);

  useEffect(() => {
    if (patientDoctorId) {
      refreshPatientView(patientDoctorId, patientEmail);
    }
  }, [patientDoctorId, patientEmail]);

  useEffect(() => {
    if (doctorDashboardId) {
      refreshDoctorAppointments(doctorDashboardId);
    }
  }, [doctorDashboardId]);

  function navigate(nextPath) {
    if (nextPath !== path) {
      window.history.pushState({}, '', nextPath);
      setPath(nextPath);
    }
  }

  function refreshPatientView(nextDoctorId = patientDoctorId, nextPatientEmail = patientEmail) {
    Promise.all([
      fetch(`${API}/doctors/${nextDoctorId}/slots?date=${currentDate}`).then((r) => r.json()),
      fetch(`${API}/patients/current-selection?patientEmail=${encodeURIComponent(nextPatientEmail)}`).then(async (r) => {
        const text = await r.text();
        return text ? JSON.parse(text) : null;
      })
    ]).then(([slotData, selection]) => {
      setSlots(slotData);
      if (selection?.slotId) {
        setPatientDoctorId(String(selection.doctorId));
        setSelectedSlotId(selection.slotId);
      } else {
        setSelectedSlotId((current) => (slotData.some((slot) => slot.id === current && slot.available) ? current : null));
      }
    });
  }

  function refreshDoctorAppointments(nextDoctorId = doctorDashboardId) {
    fetch(`${API}/doctors/${nextDoctorId}/appointments`)
      .then((r) => r.json())
      .then(setAppointments);
  }

  async function bookSelectedSlot() {
    if (!selectedSlotId) {
      setMessage('Select one slot before booking.');
      return;
    }

    const response = await fetch(`${API}/appointments`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        patientName,
        patientEmail,
        doctorId: Number(patientDoctorId),
        slotId: selectedSlotId
      })
    });
    const body = await response.json();
    if (!response.ok) {
      setMessage(`${body.code}: ${body.message}`);
    } else {
      setMessage(`Appointment #${body.id} booked with ${body.doctorName}`);
      setPatientDoctorId(String(body.doctorId));
      setSelectedSlotId(body.slotId ?? selectedSlotId);
      refreshPatientView(String(body.doctorId), patientEmail);
      refreshDoctorAppointments();
    }
  }

  async function updateStatus(id, status) {
    await fetch(`${API}/appointments/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status })
    });
    refreshDoctorAppointments();
  }

  function toggleSlot(slotId) {
    setSelectedSlotId((current) => (current === slotId ? null : slotId));
  }

  const patientDoctor = doctors.find((d) => d.id === Number(patientDoctorId));
  const dashboardDoctor = doctors.find((d) => d.id === Number(doctorDashboardId));
  const isPatientView = path !== DOCTOR_PATH;

  return (
    <main>
      <header className="page-header">
        <div>
          <p className="eyebrow">Workshop Demo</p>
          <h1>Patient Appointment Scheduling</h1>
        </div>
        <nav className="view-switcher" aria-label="Dashboard selector">
          <button
            type="button"
            className={isPatientView ? 'nav-button active' : 'nav-button'}
            onClick={() => navigate(PATIENT_PATH)}
          >
            Patient experience
          </button>
          <button
            type="button"
            className={!isPatientView ? 'nav-button active' : 'nav-button'}
            onClick={() => navigate(DOCTOR_PATH)}
          >
            Doctor dashboard
          </button>
        </nav>
      </header>

      {isPatientView ? (
        <section className="single-column">
          <div className="card">
            <h2>Patient Experience</h2>
            <label>
              Patient name
              <input value={patientName} onChange={(e) => setPatientName(e.target.value)} />
            </label>
            <label>
              Email
              <input value={patientEmail} onChange={(e) => setPatientEmail(e.target.value)} />
            </label>
            <label>
              Doctor
              <select value={patientDoctorId} onChange={(e) => setPatientDoctorId(e.target.value)}>
                {doctors.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.name} - {d.specialization}
                  </option>
                ))}
              </select>
            </label>
            <h3>Available slots for {patientDoctor?.name}</h3>
            <div className="slot-list" role="radiogroup" aria-label="Available appointment slots">
              {slots.map((slot) => {
                const checked = selectedSlotId === slot.id;
                return (
                  <label
                    key={slot.id}
                    className={checked ? 'slot-option selected' : 'slot-option'}
                    aria-disabled={!slot.available && !checked}
                  >
                    <input
                      type="radio"
                      name="appointment-slot"
                      checked={checked}
                      readOnly
                      disabled={!slot.available && !checked}
                      onClick={() => toggleSlot(slot.id)}
                    />
                    <span>
                      {new Date(slot.startTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      {!slot.available && !checked ? ' (Booked)' : ''}
                    </span>
                  </label>
                );
              })}
              {slots.length === 0 && <p>No slots for this date.</p>}
            </div>
            <button type="button" className="primary-action" onClick={bookSelectedSlot}>
              Book selected slot
            </button>
            <p className="message">{message}</p>
          </div>
        </section>
      ) : (
        <section className="single-column">
          <div className="card">
            <h2>Doctor Dashboard</h2>
            <label>
              Doctor
              <select value={doctorDashboardId} onChange={(e) => setDoctorDashboardId(e.target.value)}>
                {doctors.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.name} - {d.specialization}
                  </option>
                ))}
              </select>
            </label>
            <p>Appointments for {dashboardDoctor?.name}</p>
            <table>
              <thead>
                <tr>
                  <th>Time</th>
                  <th>Patient</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {appointments.map((a) => (
                  <tr key={a.id}>
                    <td>{new Date(a.startTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</td>
                    <td>{a.patientName}</td>
                    <td>
                      <span className="pill">{a.status}</span>
                    </td>
                    <td>
                      <button type="button" onClick={() => updateStatus(a.id, 'COMPLETED')}>
                        Complete
                      </button>
                      <button type="button" onClick={() => updateStatus(a.id, 'NO_SHOW')}>
                        No show
                      </button>
                    </td>
                  </tr>
                ))}
                {appointments.length === 0 && (
                  <tr>
                    <td colSpan="4" className="empty-state">
                      No appointments for this doctor yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);

import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
const demoDate = '2026-08-20';

function App() {
  const [doctors, setDoctors] = useState([]);
  const [doctorId, setDoctorId] = useState(1);
  const [slots, setSlots] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [message, setMessage] = useState('Choose a doctor and book a slot.');
  const [patientName, setPatientName] = useState('Rahul Sharma');
  const [patientEmail, setPatientEmail] = useState('rahul@example.com');

  useEffect(() => { fetch(`${API}/doctors`).then(r => r.json()).then(setDoctors); }, []);
  useEffect(() => { refresh(); }, [doctorId]);

  function refresh() {
    fetch(`${API}/doctors/${doctorId}/slots?date=${demoDate}`).then(r => r.json()).then(setSlots);
    fetch(`${API}/doctors/${doctorId}/appointments`).then(r => r.json()).then(setAppointments);
  }

  async function book(slotId) {
    const response = await fetch(`${API}/appointments`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ patientName, patientEmail, doctorId, slotId })
    });
    const body = await response.json();
    if (!response.ok) {
      setMessage(`${body.code}: ${body.message}`);
    } else {
      setMessage(`Appointment #${body.id} booked with ${body.doctorName}`);
      refresh();
    }
  }

  async function updateStatus(id, status) {
    await fetch(`${API}/appointments/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status })
    });
    refresh();
  }

  const doctor = doctors.find(d => d.id === Number(doctorId));

  return <main>
    <header>
      <p className="eyebrow">Workshop Demo</p>
      <h1>Patient Appointment Scheduling</h1>
      <p>Requirement to production: React + Spring Boot + Java 21</p>
    </header>

    <section className="grid">
      <div className="card">
        <h2>Patient Experience</h2>
        <label>Patient name <input value={patientName} onChange={e => setPatientName(e.target.value)} /></label>
        <label>Email <input value={patientEmail} onChange={e => setPatientEmail(e.target.value)} /></label>
        <label>Doctor
          <select value={doctorId} onChange={e => setDoctorId(e.target.value)}>
            {doctors.map(d => <option key={d.id} value={d.id}>{d.name} - {d.specialization}</option>)}
          </select>
        </label>
        <h3>Available slots for {doctor?.name}</h3>
        <div className="slots">
          {slots.map(s => <button key={s.id} onClick={() => book(s.id)}>{new Date(s.startTime).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}</button>)}
          {slots.length === 0 && <p>No available slots.</p>}
        </div>
        <p className="message">{message}</p>
      </div>

      <div className="card">
        <h2>Doctor Dashboard</h2>
        <p>Appointments for {doctor?.name}</p>
        <table>
          <thead><tr><th>Time</th><th>Patient</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
          {appointments.map(a => <tr key={a.id}>
            <td>{new Date(a.startTime).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}</td>
            <td>{a.patientName}</td>
            <td><span className="pill">{a.status}</span></td>
            <td>
              <button onClick={() => updateStatus(a.id, 'COMPLETED')}>Complete</button>
              <button onClick={() => updateStatus(a.id, 'NO_SHOW')}>No show</button>
            </td>
          </tr>)}
          </tbody>
        </table>
      </div>
    </section>
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);

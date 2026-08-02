import { useState, useEffect } from 'react';
import type { FormEvent } from 'react';
import {
    getAllAppointments,
    createAppointment,
    cancelAppointment,
    completeAppointment,
} from '../../api/appointmentApi';
import { getAllPatients } from '../../api/patientApi';
import { getAllDoctors } from '../../api/doctorApi';
import type { AppointmentResponse, AppointmentRequest } from '../../types/appointment';
import type { PatientResponse } from '../../types/patient';
import type { DoctorResponse } from '../../types/doctor';
import { useAuth } from '../../context/AuthContext';
import '../../styles/shared.css';
import './AppointmentsPage.css';

const emptyForm: AppointmentRequest = {
    patientId: 0,
    doctorId: 0,
    appointmentDateTime: '',
    reasonForVisit: '',
};

export default function AppointmentsPage() {
    const [appointments, setAppointments] = useState<AppointmentResponse[]>([]);
    const [patients, setPatients] = useState<PatientResponse[]>([]);
    const [doctors, setDoctors] = useState<DoctorResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState<AppointmentRequest>(emptyForm);
    const [submitting, setSubmitting] = useState(false);

    const { user } = useAuth();

    useEffect(() => {
        loadAppointments();
        loadDropdownData();
    }, []);

    const loadAppointments = async () => {
        setLoading(true);
        setError('');
        try {
            const data = await getAllAppointments();
            setAppointments(data);
        } catch (err) {
            setError('Failed to load appointments');
        } finally {
            setLoading(false);
        }
    };

    const loadDropdownData = async () => {
        try {
            const patientData = await getAllPatients();
            setPatients(patientData);
            const doctorData = await getAllDoctors(0, 100);
            setDoctors(doctorData.content);
        } catch (err) {
            // Dropdowns just stay empty if this fails — the list above still works
        }
    };

    const handleChange = (field: keyof AppointmentRequest, value: string) => {
        const isIdField = field === 'patientId' || field === 'doctorId';
        setFormData({
            ...formData,
            [field]: isIdField ? Number(value) : value,
        });
    };

    const extractErrorMessage = (err: any, fallback: string): string => {
        const validationErrors = err?.response?.data?.validationErrors;
        const message = err?.response?.data?.message;
        if (validationErrors && validationErrors.length > 0) return validationErrors.join(', ');
        if (message) return message;
        return fallback;
    };

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setSubmitting(true);
        setError('');
        try {
            await createAppointment(formData);
            setFormData(emptyForm);
            setShowForm(false);
            loadAppointments();
        } catch (err) {
            setError(extractErrorMessage(err, 'Failed to book appointment — check the details and try again'));
        } finally {
            setSubmitting(false);
        }
    };

    const handleCancel = async (id: number) => {
        if (!window.confirm('Cancel this appointment?')) return;
        try {
            await cancelAppointment(id);
            loadAppointments();
        } catch (err) {
            setError(extractErrorMessage(err, 'Failed to cancel appointment'));
        }
    };

    const handleComplete = async (id: number) => {
        try {
            await completeAppointment(id);
            loadAppointments();
        } catch (err) {
            setError(extractErrorMessage(err, 'Failed to mark appointment complete'));
        }
    };

    const statusClass = (status: string) => `status-badge status-${status.toLowerCase()}`;

    return (
        <div className="patients-page">
            <div className="page-header">
                <h1>Appointments</h1>
                <button className="btn-primary" onClick={() => setShowForm(!showForm)}>
                    {showForm ? 'Cancel' : '+ Book Appointment'}
                </button>
            </div>

            {error && <p className="page-error">{error}</p>}

            {showForm && (
                <form className="patient-form" onSubmit={handleSubmit}>
                    <div className="form-row">
                        <select
                            value={formData.patientId || ''}
                            onChange={(e) => handleChange('patientId', e.target.value)}
                            required
                        >
                            <option value="" disabled>Select patient</option>
                            {patients.map((p) => (
                                <option key={p.id} value={p.id}>{p.firstName} {p.lastName}</option>
                            ))}
                        </select>

                        <select
                            value={formData.doctorId || ''}
                            onChange={(e) => handleChange('doctorId', e.target.value)}
                            required
                        >
                            <option value="" disabled>Select doctor</option>
                            {doctors.map((d) => (
                                <option key={d.id} value={d.id}>Dr. {d.firstName} {d.lastName} ({d.specialization})</option>
                            ))}
                        </select>
                    </div>

                    <div className="form-row">
                        <input
                            type="datetime-local"
                            value={formData.appointmentDateTime}
                            onChange={(e) => handleChange('appointmentDateTime', e.target.value)}
                            required
                        />
                        <input
                            placeholder="Reason for visit (optional)"
                            value={formData.reasonForVisit}
                            onChange={(e) => handleChange('reasonForVisit', e.target.value)}
                        />
                    </div>

                    <button type="submit" className="btn-primary" disabled={submitting}>
                        {submitting ? 'Booking...' : 'Book Appointment'}
                    </button>
                </form>
            )}

            {loading ? (
                <p>Loading appointments...</p>
            ) : appointments.length === 0 ? (
                <p className="empty-state">No appointments yet.</p>
            ) : (
                <table className="data-table">
                    <thead>
                    <tr>
                        <th>Patient</th>
                        <th>Doctor</th>
                        <th>Date/Time</th>
                        <th>Status</th>
                        <th>Reason</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {appointments.map((appt) => (
                        <tr key={appt.id}>
                            <td>{appt.patientName}</td>
                            <td>Dr. {appt.doctorName}</td>
                            <td>{new Date(appt.appointmentDateTime).toLocaleString()}</td>
                            <td><span className={statusClass(appt.status)}>{appt.status}</span></td>
                            <td>{appt.reasonForVisit || '-'}</td>
                            <td className="action-buttons">
                                {appt.status === 'SCHEDULED' || appt.status === 'RESCHEDULED' ? (
                                    <>
                                        {(user?.role === 'ADMIN' || user?.role === 'DOCTOR') && (
                                            <button className="btn-secondary-sm" onClick={() => handleComplete(appt.id)}>
                                                Complete
                                            </button>
                                        )}
                                        <button className="btn-danger-sm" onClick={() => handleCancel(appt.id)}>
                                            Cancel
                                        </button>
                                    </>
                                ) : (
                                    <span className="no-actions">-</span>
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </div>
    );
}


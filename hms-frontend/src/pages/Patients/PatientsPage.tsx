import { useState, useEffect } from 'react';
import type { FormEvent } from 'react';
import { getAllPatients, createPatient, deletePatient } from '../../api/patientApi';
import type { PatientResponse, PatientRequest } from '../../types/patient';
import { useAuth } from '../../context/AuthContext';
import './PatientsPage.css';
import '../../styles/shared.css';

const emptyForm: PatientRequest = {
    firstName: '',
    lastName: '',
    dateOfBirth: '',
    gender: '',
    phone: '',
    email: '',
    address: '',
    bloodGroup: '',
};

export default function PatientsPage() {
    const [patients, setPatients] = useState<PatientResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState<PatientRequest>(emptyForm);
    const [submitting, setSubmitting] = useState(false);

    const { user } = useAuth();

    useEffect(() => {
        loadPatients();
    }, []);

    const loadPatients = async () => {
        setLoading(true);
        setError('');
        try {
            const data = await getAllPatients();
            setPatients(data);
        } catch (err) {
            setError('Failed to load patients');
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (field: keyof PatientRequest, value: string) => {
        setFormData({ ...formData, [field]: value });
    };

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setSubmitting(true);
        setError('');
        try {
            await createPatient(formData);
            setFormData(emptyForm);
            setShowForm(false);
            loadPatients();
        } catch (err: any) {
            const validationErrors = err?.response?.data?.validationErrors;
            const message = err?.response?.data?.message;

            if (validationErrors && validationErrors.length > 0) {
                setError(validationErrors.join(', '));
            } else if (message) {
                setError(message);
            } else {
                setError('Failed to create patient — check the details and try again');
            }
        } finally {
            setSubmitting(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (!window.confirm('Delete this patient? This cannot be undone.')) return;
        try {
            await deletePatient(id);
            loadPatients();
        } catch (err) {
            setError('Failed to delete patient');
        }
    };

    return (
        <div className="patients-page">
            <div className="page-header">
                <h1>Patients</h1>
                <button className="btn-primary" onClick={() => setShowForm(!showForm)}>
                    {showForm ? 'Cancel' : '+ Add Patient'}
                </button>
            </div>

            {error && <p className="page-error">{error}</p>}

            {showForm && (
                <form className="patient-form" onSubmit={handleSubmit}>
                    <div className="form-row">
                        <input
                            placeholder="First name"
                            value={formData.firstName}
                            onChange={(e) => handleChange('firstName', e.target.value)}
                            required
                        />
                        <input
                            placeholder="Last name"
                            value={formData.lastName}
                            onChange={(e) => handleChange('lastName', e.target.value)}
                            required
                        />
                    </div>
                    <div className="form-row">
                        <input
                            type="date"
                            value={formData.dateOfBirth}
                            onChange={(e) => handleChange('dateOfBirth', e.target.value)}
                            required
                        />
                        <input
                            placeholder="Gender"
                            value={formData.gender}
                            onChange={(e) => handleChange('gender', e.target.value)}
                            required
                        />
                    </div>
                    <div className="form-row">
                        <input
                            placeholder="Phone (10 digits)"
                            value={formData.phone}
                            onChange={(e) => handleChange('phone', e.target.value)}
                            required
                        />
                        <input
                            type="email"
                            placeholder="Email"
                            value={formData.email}
                            onChange={(e) => handleChange('email', e.target.value)}
                            required
                        />
                    </div>
                    <div className="form-row">
                        <input
                            placeholder="Address (optional)"
                            value={formData.address}
                            onChange={(e) => handleChange('address', e.target.value)}
                        />
                        <input
                            placeholder="Blood group (optional)"
                            value={formData.bloodGroup}
                            onChange={(e) => handleChange('bloodGroup', e.target.value)}
                        />
                    </div>
                    <button type="submit" className="btn-primary" disabled={submitting}>
                        {submitting ? 'Saving...' : 'Save Patient'}
                    </button>
                </form>
            )}

            {loading ? (
                <p>Loading patients...</p>
            ) : patients.length === 0 ? (
                <p className="empty-state">No patients yet.</p>
            ) : (
                <table className="data-table">
                    <thead>
                    <tr>
                        <th>Name</th>
                        <th>Phone</th>
                        <th>Email</th>
                        <th>Blood Group</th>
                        {user?.role === 'ADMIN' && <th>Actions</th>}
                    </tr>
                    </thead>
                    <tbody>
                    {patients.map((patient) => (
                        <tr key={patient.id}>
                            <td>{patient.firstName} {patient.lastName}</td>
                            <td>{patient.phone}</td>
                            <td>{patient.email}</td>
                            <td>{patient.bloodGroup || '-'}</td>
                            {user?.role === 'ADMIN' && (
                                <td>
                                    <button className="btn-danger-sm" onClick={() => handleDelete(patient.id)}>
                                        Delete
                                    </button>
                                </td>
                            )}
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </div>
    );
}
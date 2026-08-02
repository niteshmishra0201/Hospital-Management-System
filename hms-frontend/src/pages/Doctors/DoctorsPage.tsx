import { useState, useEffect } from 'react';
import type { FormEvent } from 'react';
import { getAllDoctors, createDoctor, deleteDoctor } from '../../api/doctorApi';
import type { DoctorResponse, DoctorRequest } from '../../types/doctor';
import { useAuth } from '../../context/AuthContext';
import './DoctorsPage.css';
import '../../styles/shared.css';

const emptyForm: DoctorRequest = {
    firstName: '',
    lastName: '',
    specialization: '',
    qualification: '',
    phone: '',
    email: '',
    yearsOfExperience: undefined,
    consultationFee: undefined,
};

export default function DoctorsPage() {
    const [doctors, setDoctors] = useState<DoctorResponse[]>([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState<DoctorRequest>(emptyForm);
    const [submitting, setSubmitting] = useState(false);

    const { user } = useAuth();

    useEffect(() => {
        loadDoctors();
    }, [page]);

    const loadDoctors = async () => {
        setLoading(true);
        setError('');
        try {
            const data = await getAllDoctors(page, 10);
            setDoctors(data.content);
            setTotalPages(data.totalPages);
        } catch (err) {
            setError('Failed to load doctors');
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (field: keyof DoctorRequest, value: string) => {
        const isNumberField = field === 'yearsOfExperience' || field === 'consultationFee';
        setFormData({
            ...formData,
            [field]: isNumberField ? (value === '' ? undefined : Number(value)) : value,
        });
    };

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setSubmitting(true);
        setError('');
        try {
            await createDoctor(formData);
            setFormData(emptyForm);
            setShowForm(false);
            loadDoctors();
        } catch (err: any) {
            const validationErrors = err?.response?.data?.validationErrors;
            const message = err?.response?.data?.message;
            if (validationErrors && validationErrors.length > 0) {
                setError(validationErrors.join(', '));
            } else if (message) {
                setError(message);
            } else {
                setError('Failed to create doctor — check the details and try again');
            }
        } finally {
            setSubmitting(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (!window.confirm('Delete this doctor? This cannot be undone.')) return;
        try {
            await deleteDoctor(id);
            loadDoctors();
        } catch (err) {
            setError('Failed to delete doctor');
        }
    };

    return (
        <div className="patients-page">
            <div className="page-header">
                <h1>Doctors</h1>
                <button className="btn-primary" onClick={() => setShowForm(!showForm)}>
                    {showForm ? 'Cancel' : '+ Add Doctor'}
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
                            placeholder="Specialization"
                            value={formData.specialization}
                            onChange={(e) => handleChange('specialization', e.target.value)}
                            required
                        />
                        <input
                            placeholder="Qualification"
                            value={formData.qualification}
                            onChange={(e) => handleChange('qualification', e.target.value)}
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
                            type="number"
                            placeholder="Years of experience"
                            value={formData.yearsOfExperience ?? ''}
                            onChange={(e) => handleChange('yearsOfExperience', e.target.value)}
                        />
                        <input
                            type="number"
                            placeholder="Consultation fee"
                            value={formData.consultationFee ?? ''}
                            onChange={(e) => handleChange('consultationFee', e.target.value)}
                        />
                    </div>
                    <button type="submit" className="btn-primary" disabled={submitting}>
                        {submitting ? 'Saving...' : 'Save Doctor'}
                    </button>
                </form>
            )}

            {loading ? (
                <p>Loading doctors...</p>
            ) : doctors.length === 0 ? (
                <p className="empty-state">No doctors yet.</p>
            ) : (
                <>
                    <table className="data-table">
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Specialization</th>
                            <th>Phone</th>
                            <th>Fee</th>
                            {user?.role === 'ADMIN' && <th>Actions</th>}
                        </tr>
                        </thead>
                        <tbody>
                        {doctors.map((doctor) => (
                            <tr key={doctor.id}>
                                <td>Dr. {doctor.firstName} {doctor.lastName}</td>
                                <td>{doctor.specialization}</td>
                                <td>{doctor.phone}</td>
                                <td>{doctor.consultationFee != null ? `₹${doctor.consultationFee}` : '-'}</td>
                                {user?.role === 'ADMIN' && (
                                    <td>
                                        <button className="btn-danger-sm" onClick={() => handleDelete(doctor.id)}>
                                            Delete
                                        </button>
                                    </td>
                                )}
                            </tr>
                        ))}
                        </tbody>
                    </table>

                    <div className="pagination">
                        <button
                            className="btn-secondary-sm"
                            disabled={page === 0}
                            onClick={() => setPage(page - 1)}
                        >
                            Previous
                        </button>
                        <span className="pagination-info">
              Page {page + 1} of {totalPages}
            </span>
                        <button
                            className="btn-secondary-sm"
                            disabled={page + 1 >= totalPages}
                            onClick={() => setPage(page + 1)}
                        >
                            Next
                        </button>
                    </div>
                </>
            )}
        </div>
    );
}
import { useState, useEffect } from 'react';
import type { FormEvent } from 'react';
import { getAllBills, createBill, markBillAsPaid } from '../../api/billApi';
import { getAllAppointments } from '../../api/appointmentApi';
import type { BillResponse } from '../../types/bill';
import type { AppointmentResponse } from '../../types/appointment';
import '../../styles/shared.css';
import './BillingPage.css';

export default function BillingPage() {
    const [bills, setBills] = useState<BillResponse[]>([]);
    const [completedAppointments, setCompletedAppointments] = useState<AppointmentResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [selectedAppointmentId, setSelectedAppointmentId] = useState<number | ''>('');
    const [submitting, setSubmitting] = useState(false);
    const [payingBillId, setPayingBillId] = useState<number | null>(null);
    const [paymentMethod, setPaymentMethod] = useState('Card');

    useEffect(() => {
        loadBills();
        loadCompletedAppointments();
    }, []);

    const loadBills = async () => {
        setLoading(true);
        setError('');
        try {
            const data = await getAllBills();
            setBills(data);
        } catch (err) {
            setError('Failed to load bills');
        } finally {
            setLoading(false);
        }
    };

    const loadCompletedAppointments = async () => {
        try {
            const data = await getAllAppointments(undefined, undefined, 'COMPLETED');
            setCompletedAppointments(data);
        } catch (err) {
            // dropdown just stays empty if this fails
        }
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
        if (selectedAppointmentId === '') return;

        setSubmitting(true);
        setError('');
        try {
            await createBill({ appointmentId: selectedAppointmentId });
            setSelectedAppointmentId('');
            setShowForm(false);
            loadBills();
        } catch (err) {
            setError(extractErrorMessage(err, 'Failed to create bill'));
        } finally {
            setSubmitting(false);
        }
    };

    const handleMarkPaid = async (billId: number) => {
        setError('');
        try {
            await markBillAsPaid(billId, { paymentMethod });
            setPayingBillId(null);
            loadBills();
        } catch (err) {
            setError(extractErrorMessage(err, 'Failed to record payment'));
        }
    };

    const statusClass = (status: string) => `status-badge status-${status.toLowerCase()}`;

    return (
        <div className="patients-page">
            <div className="page-header">
                <h1>Billing</h1>
                <button className="btn-primary" onClick={() => setShowForm(!showForm)}>
                    {showForm ? 'Cancel' : '+ Create Bill'}
                </button>
            </div>

            {error && <p className="page-error">{error}</p>}

            {showForm && (
                <form className="patient-form" onSubmit={handleSubmit}>
                    <div className="form-row">
                        <select
                            value={selectedAppointmentId}
                            onChange={(e) => setSelectedAppointmentId(e.target.value === '' ? '' : Number(e.target.value))}
                            required
                        >
                            <option value="" disabled>Select a completed appointment</option>
                            {completedAppointments.map((appt) => (
                                <option key={appt.id} value={appt.id}>
                                    {appt.patientName} — Dr. {appt.doctorName} ({new Date(appt.appointmentDateTime).toLocaleDateString()})
                                </option>
                            ))}
                        </select>
                    </div>
                    {completedAppointments.length === 0 && (
                        <p className="form-hint">No completed appointments available to bill yet.</p>
                    )}
                    <button type="submit" className="btn-primary" disabled={submitting || selectedAppointmentId === ''}>
                        {submitting ? 'Creating...' : 'Create Bill'}
                    </button>
                </form>
            )}

            {loading ? (
                <p>Loading bills...</p>
            ) : bills.length === 0 ? (
                <p className="empty-state">No bills yet.</p>
            ) : (
                <table className="data-table">
                    <thead>
                    <tr>
                        <th>Patient</th>
                        <th>Amount</th>
                        <th>Status</th>
                        <th>Issued</th>
                        <th>Paid On</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {bills.map((bill) => (
                        <tr key={bill.id}>
                            <td>{bill.patientName}</td>
                            <td>₹{bill.amount}</td>
                            <td><span className={statusClass(bill.paymentStatus)}>{bill.paymentStatus}</span></td>
                            <td>{new Date(bill.issuedDate).toLocaleDateString()}</td>
                            <td>{bill.paidDate ? new Date(bill.paidDate).toLocaleDateString() : '-'}</td>
                            <td>
                                {bill.paymentStatus === 'PENDING' ? (
                                    payingBillId === bill.id ? (
                                        <div className="pay-inline">
                                            <select value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                                                <option value="Card">Card</option>
                                                <option value="Cash">Cash</option>
                                                <option value="UPI">UPI</option>
                                            </select>
                                            <button className="btn-primary-sm" onClick={() => handleMarkPaid(bill.id)}>
                                                Confirm
                                            </button>
                                            <button className="btn-secondary-sm" onClick={() => setPayingBillId(null)}>
                                                Cancel
                                            </button>
                                        </div>
                                    ) : (
                                        <button className="btn-secondary-sm" onClick={() => setPayingBillId(bill.id)}>
                                            Mark Paid
                                        </button>
                                    )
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
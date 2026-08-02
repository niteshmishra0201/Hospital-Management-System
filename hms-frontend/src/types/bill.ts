export type PaymentStatus = 'PENDING' | 'PAID' | 'PARTIALLY_PAID' | 'REFUNDED';

export interface BillRequest {
    appointmentId: number;
}

export interface PaymentRequest {
    paymentMethod: string;
}

export interface BillResponse {
    id: number;
    appointmentId: number;
    patientId: number;
    patientName: string;
    amount: number;
    paymentStatus: PaymentStatus;
    paymentMethod?: string;
    issuedDate: string;
    paidDate?: string;
}
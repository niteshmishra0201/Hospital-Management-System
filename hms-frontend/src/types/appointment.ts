export type AppointmentStatus = 'SCHEDULED' | 'RESCHEDULED' | 'COMPLETED' | 'CANCELLED';

export interface AppointmentRequest {
    patientId: number;
    doctorId: number;
    appointmentDateTime: string;
    reasonForVisit?: string;
}

export interface AppointmentResponse {
    id: number;
    patientId: number;
    patientName: string;
    doctorId: number;
    doctorName: string;
    appointmentDateTime: string;
    status: AppointmentStatus;
    reasonForVisit?: string;
    createdAt: string;
    updatedAt: string;
}
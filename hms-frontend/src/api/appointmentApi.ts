import axiosClient from './axiosClient';
import type { AppointmentRequest, AppointmentResponse, AppointmentStatus } from '../types/appointment';

export const getAllAppointments = async (
    doctorId?: number,
    patientId?: number,
    status?: AppointmentStatus
): Promise<AppointmentResponse[]> => {
    const response = await axiosClient.get<AppointmentResponse[]>('/appointment', {
        params: { doctorId, patientId, status },
    });
    return response.data;
};

export const getAppointmentById = async (id: number): Promise<AppointmentResponse> => {
    const response = await axiosClient.get<AppointmentResponse>(`/appointment/${id}`);
    return response.data;
};

export const createAppointment = async (data: AppointmentRequest): Promise<AppointmentResponse> => {
    const response = await axiosClient.post<AppointmentResponse>('/appointment', data);
    return response.data;
};

export const rescheduleAppointment = async (
    id: number,
    data: AppointmentRequest
): Promise<AppointmentResponse> => {
    const response = await axiosClient.put<AppointmentResponse>(`/appointment/${id}`, data);
    return response.data;
};

export const cancelAppointment = async (id: number): Promise<AppointmentResponse> => {
    const response = await axiosClient.delete<AppointmentResponse>(`/appointment/${id}`);
    return response.data;
};

export const completeAppointment = async (id: number): Promise<AppointmentResponse> => {
    const response = await axiosClient.patch<AppointmentResponse>(`/appointment/${id}/complete`);
    return response.data;
};
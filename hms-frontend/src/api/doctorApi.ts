import axiosClient from './axiosClient';
import type { DoctorRequest, DoctorResponse } from '../types/doctor';
import type { Page } from '../types/pagination';

export const getAllDoctors = async (
    page = 0,
    size = 10,
    specialization?: string
): Promise<Page<DoctorResponse>> => {
    const response = await axiosClient.get<Page<DoctorResponse>>('/doctor', {
        params: { page, size, specialization },
    });
    return response.data;
};

export const getDoctorById = async (id: number): Promise<DoctorResponse> => {
    const response = await axiosClient.get<DoctorResponse>(`/doctor/${id}`);
    return response.data;
};

export const createDoctor = async (data: DoctorRequest): Promise<DoctorResponse> => {
    const response = await axiosClient.post<DoctorResponse>('/doctor', data);
    return response.data;
};

export const updateDoctor = async (id: number, data: DoctorRequest): Promise<DoctorResponse> => {
    const response = await axiosClient.put<DoctorResponse>(`/doctor/${id}`, data);
    return response.data;
};

export const deleteDoctor = async (id: number): Promise<void> => {
    await axiosClient.delete(`/doctor/${id}`);
};
import axiosClient from './axiosClient';
import type { PatientRequest, PatientResponse } from '../types/patient';

export const getAllPatients = async (): Promise<PatientResponse[]> => {
    const response = await axiosClient.get<PatientResponse[]>('/patient');
    return response.data;
};

export const getPatientById = async (id: number): Promise<PatientResponse> => {
    const response = await axiosClient.get<PatientResponse>(`/patient/${id}`);
    return response.data;
};

export const createPatient = async (data: PatientRequest): Promise<PatientResponse> => {
    const response = await axiosClient.post<PatientResponse>('/patient', data);
    return response.data;
};

export const updatePatient = async (id: number, data: PatientRequest): Promise<PatientResponse> => {
    const response = await axiosClient.put<PatientResponse>(`/patient/${id}`, data);
    return response.data;
};

export const deletePatient = async (id: number): Promise<void> => {
    await axiosClient.delete(`/patient/${id}`);
};

export const getPatientRecords = async (id: number) => {
    const response = await axiosClient.get(`/patient/${id}/records`);
    return response.data;
};
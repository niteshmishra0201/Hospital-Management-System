import axiosClient from './axiosClient';
import type { BillRequest, BillResponse, PaymentRequest } from '../types/bill';

export const getAllBills = async (patientId?: number): Promise<BillResponse[]> => {
    const response = await axiosClient.get<BillResponse[]>('/bill', {
        params: { patientId },
    });
    return response.data;
};

export const getBillById = async (id: number): Promise<BillResponse> => {
    const response = await axiosClient.get<BillResponse>(`/bill/${id}`);
    return response.data;
};

export const createBill = async (data: BillRequest): Promise<BillResponse> => {
    const response = await axiosClient.post<BillResponse>('/bill', data);
    return response.data;
};

export const markBillAsPaid = async (id: number, data: PaymentRequest): Promise<BillResponse> => {
    const response = await axiosClient.patch<BillResponse>(`/bill/${id}/pay`, data);
    return response.data;
};
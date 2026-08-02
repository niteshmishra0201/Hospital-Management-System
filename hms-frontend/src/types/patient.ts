export interface PatientRequest {
    firstName: string;
    lastName: string;
    dateOfBirth: string;
    gender: string;
    phone: string;
    email: string;
    address?: string;
    bloodGroup?: string;
}

export interface PatientResponse {
    id: number;
    firstName: string;
    lastName: string;
    dateOfBirth: string;
    gender: string;
    phone: string;
    email: string;
    address?: string;
    bloodGroup?: string;
    createdAt: string;
    updatedAt: string;
}
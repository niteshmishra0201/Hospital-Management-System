export interface DoctorRequest {
    firstName: string;
    lastName: string;
    specialization: string;
    qualification: string;
    phone: string;
    email: string;
    yearsOfExperience?: number;
    consultationFee?: number;
}

export interface DoctorResponse {
    id: number;
    firstName: string;
    lastName: string;
    specialization: string;
    qualification: string;
    phone: string;
    email: string;
    yearsOfExperience?: number;
    consultationFee?: number;
    createdAt: string;
    updatedAt: string;
}
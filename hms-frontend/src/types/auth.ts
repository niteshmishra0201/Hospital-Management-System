export type Role = 'ADMIN' | 'DOCTOR' | 'PATIENT';

export interface LoginRequest {
    username: string;
    password: string;
}

export interface RegisterRequest {
    username: string;
    password: string;
    role: Role;
    linkedPatientId?: number;
    linkedDoctorId?: number;
}

export interface AuthResponse {
    userId: number;
    username: string;
    role: Role;
    token: string;
}
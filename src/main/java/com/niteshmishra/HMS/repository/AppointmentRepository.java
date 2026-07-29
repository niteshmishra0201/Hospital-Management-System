package com.niteshmishra.HMS.repository;

import com.niteshmishra.HMS.entity.Appointment;
import com.niteshmishra.HMS.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.doctor.id = :doctorId
            AND a.status NOT IN ('CANCELLED', 'COMPLETED')
            AND a.appointmentDateTime BETWEEN :windowStart AND :windowEnd
            """)
    List<Appointment> findConflictingAppointments(
            @Param("doctorId") Long doctorId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd
    );
}
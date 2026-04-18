package com.trainbooking.api.repository;

import com.trainbooking.api.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.sourceStation.id = :sourceId AND s.destinationStation.id = :destId AND s.departureTime BETWEEN :startDate AND :endDate")
    List<Schedule> searchSchedules(
        @Param("sourceId") Long sourceId,
        @Param("destId") Long destId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}

package com.trainbooking.api.service;

import com.trainbooking.api.dto.request.ScheduleRequest;
import com.trainbooking.api.model.Schedule;
import com.trainbooking.api.model.Station;
import com.trainbooking.api.model.Train;
import com.trainbooking.api.repository.ScheduleRepository;
import com.trainbooking.api.repository.StationRepository;
import com.trainbooking.api.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private StationRepository stationRepository;

    public Schedule addSchedule(ScheduleRequest request) {
        Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(() -> new RuntimeException("Train not found"));
        Station source = stationRepository.findById(request.getSourceStationId())
                .orElseThrow(() -> new RuntimeException("Source station not found"));
        Station dest = stationRepository.findById(request.getDestinationStationId())
                .orElseThrow(() -> new RuntimeException("Destination station not found"));

        Schedule schedule = new Schedule();
        schedule.setTrain(train);
        schedule.setSourceStation(source);
        schedule.setDestinationStation(dest);
        schedule.setDepartureTime(request.getDepartureTime());
        schedule.setArrivalTime(request.getArrivalTime());
        schedule.setFare(request.getFare());
        schedule.setAvailableSeats(request.getAvailableSeats() != null ? request.getAvailableSeats() : train.getTotalSeats());

        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public Optional<Schedule> getScheduleById(Long id) {
        return scheduleRepository.findById(id);
    }

    public List<Schedule> searchSchedules(Long sourceId, Long destId, LocalDateTime date) {
        // Search schedules for the specific day
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = date.toLocalDate().atTime(23, 59, 59);
        return scheduleRepository.searchSchedules(sourceId, destId, startOfDay, endOfDay);
    }

    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
}

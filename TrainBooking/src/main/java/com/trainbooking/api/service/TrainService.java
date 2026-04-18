package com.trainbooking.api.service;

import com.trainbooking.api.model.Train;
import com.trainbooking.api.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TrainService {

    @Autowired
    private TrainRepository trainRepository;

    public Train addTrain(Train train) {
        return trainRepository.save(train);
    }

    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    public Optional<Train> getTrainById(Long id) {
        return trainRepository.findById(id);
    }

    public void deleteTrain(Long id) {
        trainRepository.deleteById(id);
    }

    public Train updateTrain(Long id, Train trainDetails) {
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found"));
        train.setName(trainDetails.getName());
        train.setTrainNumber(trainDetails.getTrainNumber());
        train.setTotalSeats(trainDetails.getTotalSeats());
        return trainRepository.save(train);
    }
}

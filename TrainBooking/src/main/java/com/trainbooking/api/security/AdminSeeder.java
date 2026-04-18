package com.trainbooking.api.security;

import com.trainbooking.api.model.Role;
import com.trainbooking.api.model.Schedule;
import com.trainbooking.api.model.Station;
import com.trainbooking.api.model.Train;
import com.trainbooking.api.model.User;
import com.trainbooking.api.repository.ScheduleRepository;
import com.trainbooking.api.repository.StationRepository;
import com.trainbooking.api.repository.TrainRepository;
import com.trainbooking.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@trainbooking.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ROLE_ADMIN);
            
            userRepository.save(admin);
            System.out.println("Default Admin created -> Username: admin | Password: admin123");
        }

        if (trainRepository.count() == 0) {
            System.out.println("Seeding initial Trains, Stations, and Schedules...");

            // Add Stations
            Station s1 = new Station(); s1.setName("New York Penn"); s1.setCode("NYP"); s1.setCity("New York");
            Station s2 = new Station(); s2.setName("Washington Union"); s2.setCode("WAS"); s2.setCity("Washington DC");
            Station s3 = new Station(); s3.setName("Boston South"); s3.setCode("BOS"); s3.setCity("Boston");
            Station s4 = new Station(); s4.setName("Philadelphia 30th"); s4.setCode("PHL"); s4.setCity("Philadelphia");
            Station s5 = new Station(); s5.setName("Chicago Union"); s5.setCode("CHI"); s5.setCity("Chicago");
            stationRepository.saveAll(java.util.List.of(s1, s2, s3, s4, s5));

            // Add Trains
            Train t1 = new Train(); t1.setName("Acela Express"); t1.setTrainNumber("2150"); t1.setTotalSeats(300);
            Train t2 = new Train(); t2.setName("Northeast Regional"); t2.setTrainNumber("190"); t2.setTotalSeats(450);
            Train t3 = new Train(); t3.setName("Lakeshore Limited"); t3.setTrainNumber("48"); t3.setTotalSeats(400);
            Train t4 = new Train(); t4.setName("Silver Meteor"); t4.setTrainNumber("97"); t4.setTotalSeats(350);
            Train t5 = new Train(); t5.setName("Capitol Limited"); t5.setTrainNumber("29"); t5.setTotalSeats(250);
            trainRepository.saveAll(java.util.List.of(t1, t2, t3, t4, t5));

            // Add Schedules
            Schedule sc1 = new Schedule(); sc1.setTrain(t1); sc1.setSourceStation(s1); sc1.setDestinationStation(s2);
            sc1.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0));
            sc1.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(30).withSecond(0).withNano(0));
            sc1.setFare(150.0); sc1.setAvailableSeats(300);

            Schedule sc2 = new Schedule(); sc2.setTrain(t2); sc2.setSourceStation(s2); sc2.setDestinationStation(s1);
            sc2.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0));
            sc2.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(13).withMinute(0).withSecond(0).withNano(0));
            sc2.setFare(80.0); sc2.setAvailableSeats(450);

            Schedule sc3 = new Schedule(); sc3.setTrain(t3); sc3.setSourceStation(s1); sc3.setDestinationStation(s5);
            sc3.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(15).withMinute(30).withSecond(0).withNano(0));
            sc3.setArrivalTime(LocalDateTime.now().plusDays(3).withHour(9).withMinute(45).withSecond(0).withNano(0));
            sc3.setFare(200.0); sc3.setAvailableSeats(400);

            Schedule sc4 = new Schedule(); sc4.setTrain(t4); sc4.setSourceStation(s1); sc4.setDestinationStation(s4);
            sc4.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(15).withSecond(0).withNano(0));
            sc4.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(11).withMinute(45).withSecond(0).withNano(0));
            sc4.setFare(60.0); sc4.setAvailableSeats(350);

            Schedule sc5 = new Schedule(); sc5.setTrain(t5); sc5.setSourceStation(s2); sc5.setDestinationStation(s5);
            sc5.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(16).withMinute(5).withSecond(0).withNano(0));
            sc5.setArrivalTime(LocalDateTime.now().plusDays(3).withHour(8).withMinute(45).withSecond(0).withNano(0));
            sc5.setFare(180.0); sc5.setAvailableSeats(250);

            scheduleRepository.saveAll(java.util.List.of(sc1, sc2, sc3, sc4, sc5));
            System.out.println("Default Trains, Stations, and Schedules created.");
        }
    }
}

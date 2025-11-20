package com.gym.gymapp.service;

import com.gym.gymapp.dto.TrainingCreateRequest;
import com.gym.gymapp.dto.TrainingDto;
import com.gym.gymapp.entity.*;
import com.gym.gymapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingTypeRepository trainingTypeRepository;

    public TrainingDto create(TrainingCreateRequest request) {
        Trainee trainee = traineeRepository.findById(request.getTraineeId()).orElseThrow();
        Trainer trainer = trainerRepository.findById(request.getTrainerId()).orElseThrow();
        TrainingType type = trainingTypeRepository.findById(request.getTrainingTypeId()).orElseThrow();

        Training training = Training.builder()
                .trainee(trainee)
                .trainer(trainer)
                .trainingName(request.getTrainingName())
                .trainingType(type)
                .trainingDate(LocalDate.parse(request.getTrainingDate()))
                .trainingDuration(request.getTrainingDuration())
                .build();

        trainingRepository.save(training);
        return toDto(training);
    }

    public TrainingDto getById(Long id) {
        return trainingRepository.findById(id).map(this::toDto).orElse(null);
    }

    public List<TrainingDto> getAll() {
        return trainingRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private TrainingDto toDto(Training t) {
        TrainingDto dto = new TrainingDto();
        dto.setId(t.getId());
        dto.setTrainerUsername(t.getTrainer().getUser().getUsername());
        dto.setTraineeUsername(t.getTrainee().getUser().getUsername());
        dto.setTrainingName(t.getTrainingName());
        dto.setTrainingType(t.getTrainingType().getTrainingTypeName());
        dto.setTrainingDate(String.valueOf(t.getTrainingDate()));
        dto.setTrainingDuration(t.getTrainingDuration());
        return dto;
    }
}

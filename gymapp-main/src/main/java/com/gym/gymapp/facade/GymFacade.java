package com.gym.gymapp.facade;

import com.gym.gymapp.dto.*;
import com.gym.gymapp.service.TraineeService;
import com.gym.gymapp.service.TrainerService;
import com.gym.gymapp.service.TrainingService;
import com.gym.gymapp.service.TrainingTypeService;
import com.gym.gymapp.integration.TrainerWorkloadClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GymFacade {

    private final TrainerWorkloadClient trainerWorkloadClient;

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    /* ===== Trainer ===== */
    public TrainerDto createTrainer(TrainerCreateRequest request) {
        return trainerService.create(request);
    }

    public TrainerDto getTrainerById(Long id) {
        return trainerService.getById(id);
    }

    public List<TrainerDto> getAllTrainers() {
        return trainerService.getAll();
    }

    /* ===== Trainee ===== */
    public TraineeDto createTrainee(TraineeCreateRequest request) {
        return traineeService.create(request);
    }

    public TraineeDto getTraineeById(Long id) {
        return traineeService.getById(id);
    }

    public List<TraineeDto> getAllTrainees() {
        return traineeService.getAll();
    }

    /* ===== Training ===== */
    public TrainingDto createTraining(TrainingCreateRequest request, String authHeader) {
        TrainingDto dto = trainingService.create(request);
        trainerWorkloadClient.sendTrainingAdded(dto, authHeader);
        return dto;
    }

    public TrainingDto getTrainingById(Long id) {
        return trainingService.getById(id);
    }

    public List<TrainingDto> getAllTrainings() {
        return trainingService.getAll();
    }

    /* ===== Training Type ===== */
    public TrainingTypeDto createTrainingType(TrainingTypeCreateRequest request) {
        return trainingTypeService.create(request);
    }

    public List<TrainingTypeDto> getAllTrainingTypes() {
        return trainingTypeService.getAll();
    }

    public void deleteTraining(Long id, String authHeader) {

    }
}

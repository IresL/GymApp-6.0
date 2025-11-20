package com.gym.gymapp.service;

import com.gym.gymapp.dto.TrainerCreateRequest;
import com.gym.gymapp.dto.TrainerDto;
import com.gym.gymapp.entity.Trainer;
import com.gym.gymapp.entity.User;
import com.gym.gymapp.repository.TrainerRepository;
import com.gym.gymapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TrainerDto create(TrainerCreateRequest request) {
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(generateUsername(request))
                .passwordHash(passwordEncoder.encode("default123"))
                .active(true)
                .build();

        userRepository.save(user);

        Trainer trainer = Trainer.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .build();

        trainerRepository.save(trainer);
        return toDto(trainer);
    }

    public TrainerDto getById(Long id) {
        return trainerRepository.findById(id).map(this::toDto).orElse(null);
    }

    public List<TrainerDto> getAll() {
        return trainerRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private TrainerDto toDto(Trainer trainer) {
        TrainerDto dto = new TrainerDto();
        dto.setId(trainer.getId());
        dto.setUsername(trainer.getUser().getUsername());
        dto.setSpecialization(trainer.getSpecialization());
        return dto;
    }

    private String generateUsername(TrainerCreateRequest req) {
        return (req.getFirstName() + "." + req.getLastName()).toLowerCase();
    }
}

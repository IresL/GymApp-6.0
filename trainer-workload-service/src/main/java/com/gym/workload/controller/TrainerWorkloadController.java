package com.gym.workload.controller;

import com.gym.workload.dto.TrainerMonthlySummaryResponse;
import com.gym.workload.dto.TrainerWorkloadRequest;
import com.gym.workload.service.TrainerWorkloadService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workload")
@RequiredArgsConstructor
public class TrainerWorkloadController {

    private static final Logger log = LoggerFactory.getLogger(TrainerWorkloadController.class);

    private final TrainerWorkloadService workloadService;

    @PostMapping
    public ResponseEntity<Void> postWorkload(@RequestBody TrainerWorkloadRequest request) {
        log.info("Received workload update for trainer {}", request.getTrainerUsername());
        workloadService.applyWorkload(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{trainerUsername}/monthly")
    public ResponseEntity<Integer> getMonthlyWorkload(
            @PathVariable String trainerUsername,
            @RequestParam int year,
            @RequestParam int month) {

        int total = workloadService.getMonthlyTotal(trainerUsername, year, month);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/{trainerUsername}/summary")
    public ResponseEntity<TrainerMonthlySummaryResponse> getSummary(
            @PathVariable String trainerUsername) {

        return ResponseEntity.ok(workloadService.getSummary(trainerUsername));
    }
}

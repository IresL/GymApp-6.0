package com.gym.gymapp.integration;

import com.gym.gymapp.dto.TrainingDto;
import java.time.LocalDate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class TrainerWorkloadClient {

    private static final Logger log = LoggerFactory.getLogger(TrainerWorkloadClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public TrainerWorkloadClient(RestTemplate restTemplate,
                                 @Value("${workload-service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @CircuitBreaker(name = "workloadService", fallbackMethod = "fallback")
    public void sendTrainingAdded(TrainingDto training, String authHeader) {
        send(training, authHeader, TrainerWorkloadRequest.ActionType.ADD);
    }

    @CircuitBreaker(name = "workloadService", fallbackMethod = "fallback")
    public void sendTrainingDeleted(TrainingDto training, String authHeader) {
        send(training, authHeader, TrainerWorkloadRequest.ActionType.DELETE);
    }

    private void send(TrainingDto training, String authHeader, TrainerWorkloadRequest.ActionType action) {
        if (training == null || training.getTrainerUsername() == null) {
            return;
        }

        TrainerWorkloadRequest payload = new TrainerWorkloadRequest();
        payload.setTrainerUsername(training.getTrainerUsername());
        payload.setTrainerFirstName(null); // შეიძლება მოგვიანებით გაეშალოს TrainerDto-ით
        payload.setTrainerLastName(null);
        payload.setActive(true);
        payload.setTrainingDate(LocalDate.parse(training.getTrainingDate()));
        payload.setTrainingDuration(training.getTrainingDuration());
        payload.setActionType(action);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authHeader != null) {
            headers.set(HttpHeaders.AUTHORIZATION, authHeader);
        }
        String txId = MDC.get("transactionId");
        if (txId != null) {
            headers.set("X-Transaction-Id", txId);
        }

        HttpEntity<TrainerWorkloadRequest> entity = new HttpEntity<>(payload, headers);

        String url = baseUrl + "/api/workload";
        log.info("Calling workload service at {} for trainer {}", url, training.getTrainerUsername());
        restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
    }

    @SuppressWarnings("unused")
    private void fallback(TrainingDto training, String authHeader, Throwable ex) {
        log.warn("Workload service call failed for trainer {}: {}", 
                 training != null ? training.getTrainerUsername() : "null",
                 ex.getMessage());
    }
}

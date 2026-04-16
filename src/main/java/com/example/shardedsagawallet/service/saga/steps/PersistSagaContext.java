package com.example.shardedsagawallet.service.saga.steps;

import com.example.shardedsagawallet.entity.SagaInstance;
import com.example.shardedsagawallet.repository.SagaInstanceRepository;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class PersistSagaContext {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final ObjectMapper objectMapper;

    public void persistSagaContext(SagaContext context) {
        // Get sagaInstanceId from context
        Long sagaInstanceId = context.getLong("sagaInstanceId");

        // Check if sagaInstanceId is present
        if (sagaInstanceId == null) {
            log.warn("sagaInstanceId is null, skipping persistence");
            return; // don't try to persist
        }

        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(() -> new RuntimeException("Saga instance not found"));

        try {
            // Convert context to JSON
            String updatedContextJson = objectMapper.writeValueAsString(context);

            // Save updated context
            sagaInstance.setContext(updatedContextJson);
            sagaInstanceRepository.save(sagaInstance);

            log.info("SagaContext persisted successfully for sagaInstanceId {}", sagaInstanceId);

        } catch (Exception e) {
            log.error("Failed to persist SagaContext for sagaInstanceId {}", sagaInstanceId, e);
        }
    }
}

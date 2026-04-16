package com.example.shardedsagawallet.service.saga.steps;

import com.example.shardedsagawallet.entity.SagaInstance;
import com.example.shardedsagawallet.entity.SagaStatus;
import com.example.shardedsagawallet.entity.SagaStep;
import com.example.shardedsagawallet.entity.StepStatus;
import com.example.shardedsagawallet.repository.SagaInstanceRepository;
import com.example.shardedsagawallet.repository.SagaStepRepository;
import com.example.shardedsagawallet.service.saga.SagaContext;
import com.example.shardedsagawallet.service.saga.SagaStepInterface;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class SagaOrchestratorImpl  implements SagaOrchestrator{
    private final ObjectMapper objectMapper;
    private  final SagaInstanceRepository sagaInstanceRepository;

    private final SagaStepRepository sagaStepRepository;

    private final SagaStepFactory sagaStepFactory;


    @Transactional
    @Override
    public Long startSaga(SagaContext context) {

        try{
            String contextJson=objectMapper.writeValueAsString(context);
            SagaInstance sagaInstance=SagaInstance.builder()
                    .context(contextJson)
                    .status(SagaStatus.STARTED)
                    .build();

            sagaInstance=sagaInstanceRepository.save(sagaInstance);

            log.info("Started saga with id{}",sagaInstance.getId());
            return sagaInstance.getId()
;
        }
        catch (Exception e){

            log.info("Error starting with saga");
            throw new RuntimeException("Error starting saga",e);

        }


    }

    @Override
    @Transactional
    public boolean executeStep(Long sagaInstanceId, String stepName) {
        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(() -> new RuntimeException("Saga instance not found"));

        SagaStepInterface step = sagaStepFactory.getSagaStep(stepName);
        if (step == null) {
            log.error("Saga step not found for step name {}", stepName);
            throw new RuntimeException("Saga step not found");
        }

       SagaStep sagaStepDB=sagaStepRepository.findBySagaInstanceIdAndStepNameAndStatus(sagaInstanceId,stepName,StepStatus.PENDING)
               .orElse(SagaStep.builder().sagaInstanceId(sagaInstanceId)
                       .status(StepStatus.PENDING).stepName(stepName).build());
        if (sagaStepDB.getId() == null) {
            sagaStepRepository.save(sagaStepDB);
        }

        try {
            SagaContext sagaContext = objectMapper.readValue(sagaInstance.getContext(), SagaContext.class);
            sagaStepDB.markAsRunning();
            sagaStepRepository.save(sagaStepDB);

            boolean success = step.execute(sagaContext);

            if (success) {
                sagaStepDB.markAsCompleted();
                sagaStepRepository.save(sagaStepDB);

                sagaInstance.setCurrentStep(stepName);
                sagaInstance.markAsRunning();
                sagaInstanceRepository.save(sagaInstance);
                System.out.print("step executed is ");
                System.out.print(stepName);

                log.info("Step {} executed successfully", stepName);
                return true;
            } else {
                sagaStepDB.markAsFailed();
                sagaStepRepository.save(sagaStepDB);
                System.out.print("step failed is ");
                System.out.print(stepName);
                log.error("Step {} failed", stepName);
                return false;
            }
        } catch (Exception e) {
            sagaStepDB.markAsFailed();
            sagaStepRepository.save(sagaStepDB);
            log.error("Failed to execute step {}", stepName);
            return false;
        }
    }




    @Transactional
    @Override
    public boolean compensateStep(Long sagaInstanceId, String stepName) {
        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(() -> new RuntimeException("Saga instance not found"));

        SagaStepInterface step = sagaStepFactory.getSagaStep(stepName);
        if (step == null) {
            log.error("Saga step not found for step name {}", stepName);
            throw new RuntimeException("Saga step not found");
        }

        SagaStep sagaStepDB=sagaStepRepository.findBySagaInstanceIdAndStepNameAndStatus(sagaInstanceId,stepName,StepStatus.COMPLETED)
                .orElse(null);
        if (sagaStepDB.getId() == null) {
            log.info(
                    "Saga step not found in DB"
            );

        }

        try {
            SagaContext sagaContext = objectMapper.readValue(sagaInstance.getContext(), SagaContext.class);
            sagaStepDB.markAsCompensating();
            sagaStepRepository.save(sagaStepDB);

            boolean compensate = step.compensate(sagaContext);

            if (compensate) {
                sagaStepDB.markAsCompensated();
                sagaStepRepository.save(sagaStepDB);



                log.info("Step {} compensated sccessfully", stepName);
                return true;
            } else {
                sagaStepDB.markAsFailed();
                sagaStepRepository.save(sagaStepDB);
                log.error("Step {} failed", stepName);
                return false;
            }
        } catch (Exception e) {
            sagaStepDB.markAsFailed();
            sagaStepRepository.save(sagaStepDB);
            log.error("Failed to execute step {}", stepName);
            return false;
        }
    }

    @Transactional
    @Override
    public SagaInstance getSagaInstance(Long sagaInstanceId) {
        return sagaInstanceRepository.findById(sagaInstanceId).orElseThrow(()->
                new RuntimeException("saga instance not found"));
    }

    @Transactional
    @Override
    public void compensateSaga(Long sagaInstanceId) {

        SagaInstance sagaInstance=sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()->new RuntimeException("SagaInstance not found"));

        sagaInstance.markAsCompensating();
        sagaInstanceRepository.save(sagaInstance);

        List<SagaStep> completedSteps=sagaStepRepository.findCompletedStepsBySagaInstanceId(sagaInstanceId
        );

        boolean allCompensated=true;
        for(SagaStep completed:completedSteps){
            boolean compensated=this.compensateStep(sagaInstanceId,completed.getStepName());
            if(!compensated){
                allCompensated=false;
            }

        }

        if(allCompensated){
            sagaInstance.markAsCompensated();
            sagaInstanceRepository.save(sagaInstance);
            log.info("Saga compensated{}",sagaInstanceId);

        }else{
            log.info("Saga failed to compensate");
        }

    }

    @Transactional
    @Override
    public void failSaga(Long sagaInstanceId) {
        SagaInstance sagaInstance=sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()->new RuntimeException("Sagainstance not found"));

        sagaInstance.setStatus(SagaStatus.FAILED);
        sagaInstanceRepository.save(sagaInstance);

        compensateSaga(sagaInstanceId);


    }

    @Transactional
    @Override
    public void completeSaga(Long sagaInstanceId) {
        SagaInstance sagaInstance=sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()->new RuntimeException("Sagainstance not found"));

        sagaInstance.setStatus(SagaStatus.COMPLETED);
        sagaInstanceRepository.save(sagaInstance);

    }
}

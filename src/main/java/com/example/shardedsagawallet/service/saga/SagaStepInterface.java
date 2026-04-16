package com.example.shardedsagawallet.service.saga;

public interface SagaStepInterface {

    public boolean execute(SagaContext context);

    boolean compensate(SagaContext context);

    String getStepName();
}

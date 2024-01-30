package com.biit.drools.baseform.core.controllers.kafka.payloads;

import com.biit.kafka.events.EventPayload;

public class DroolsVariablePayload implements EventPayload {

    private String variableName;

    private String variableValue;

    public DroolsVariablePayload() {
        super();
    }

    public DroolsVariablePayload(String variableName, String variableValue) {
        this();
        this.variableName = variableName;
        this.variableValue = variableValue;
    }


    public String getVariableName() {
        return variableName;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public String getVariableValue() {
        return variableValue != null ? variableValue : "";
    }

    public void setVariableValue(String variableValue) {
        this.variableValue = variableValue;
    }
}

package com.biit.drools.baseform.core.controllers.kafka.payloads;

import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.kafka.events.EventPayload;

public class DroolsSubmittedFormPayload implements EventPayload {

    private String xmlDrools;

    public DroolsSubmittedFormPayload(DroolsSubmittedForm droolsSubmittedForm) {
        setXmlDrools(droolsSubmittedForm.generateXML());
    }

    public String getXmlDrools() {
        return xmlDrools;
    }

    public void setXmlDrools(String xmlDrools) {
        this.xmlDrools = xmlDrools;
    }
}

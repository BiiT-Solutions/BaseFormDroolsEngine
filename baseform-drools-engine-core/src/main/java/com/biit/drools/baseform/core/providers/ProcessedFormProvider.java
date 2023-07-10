package com.biit.drools.baseform.core.providers;

import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.providers.CrudProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProcessedFormProvider extends CrudProvider<ProcessedForm, Long, ProcessedFormRepository> {

    @Autowired
    public ProcessedFormProvider(ProcessedFormRepository repository) {
        super(repository);
    }

}

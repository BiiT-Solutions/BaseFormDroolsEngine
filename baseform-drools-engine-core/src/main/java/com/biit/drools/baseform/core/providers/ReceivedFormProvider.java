package com.biit.drools.baseform.core.providers;

import com.biit.drools.baseform.persistence.entities.ReceivedForm;
import com.biit.drools.baseform.persistence.repositories.ReceivedFormRepository;
import com.biit.server.providers.CrudProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReceivedFormProvider extends CrudProvider<ReceivedForm, Long, ReceivedFormRepository> {

    @Autowired
    public ReceivedFormProvider(ReceivedFormRepository repository) {
        super(repository);
    }

}

package com.biit.drools.baseform.core.providers;

import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.drools.baseform.persistence.repositories.ProcessedFormRepository;
import com.biit.server.providers.ElementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProcessedFormProvider extends ElementProvider<ProcessedForm, Long, ProcessedFormRepository> {

    @Autowired
    public ProcessedFormProvider(ProcessedFormRepository repository) {
        super(repository);
    }

    public List<ProcessedForm> findBy(String name, Integer version, Long organizationId, String createdBy,
                                      LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        return getRepository().findBy(name, version, organizationId, createdBy, lowerTimeBoundary, upperTimeBoundary);
    }

    public Optional<ProcessedForm> findLatest(String name, Integer version, String createdBy, Long organizationId) {
        final List<ProcessedForm> results = getRepository().findLatest(name, version, createdBy, organizationId,
                PageRequest.of(0, 1, Sort.Direction.DESC, "createdAt"));
        if (results.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }
}

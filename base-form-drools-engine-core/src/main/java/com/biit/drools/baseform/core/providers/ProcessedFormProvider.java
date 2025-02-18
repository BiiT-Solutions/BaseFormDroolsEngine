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

import static com.biit.database.encryption.KeyProperty.getEncryptionKey;

@Service
public class ProcessedFormProvider extends ElementProvider<ProcessedForm, Long, ProcessedFormRepository> {

    @Autowired
    public ProcessedFormProvider(ProcessedFormRepository repository) {
        super(repository);
    }

    public List<ProcessedForm> findBy(String name, Integer version, String organization, String createdBy,
                                      LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary) {
        final List<ProcessedForm> results;
        if (getEncryptionKey() != null && !getEncryptionKey().isBlank()) {
            results = getRepository().findByHash(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary);
        } else {
            results = getRepository().findBy(name, version, organization, createdBy, lowerTimeBoundary, upperTimeBoundary);
        }
        results.forEach(this::populateHash);
        return results;
    }

    public Optional<ProcessedForm> findLatest(String name, Integer version, String createdBy, String organization) {
        final List<ProcessedForm> results;
        if (getEncryptionKey() != null && !getEncryptionKey().isBlank()) {
            results = getRepository().findLatestByHash(name, version, createdBy, organization,
                    PageRequest.of(0, 1, Sort.Direction.DESC, "createdAt"));
        } else {
            results = getRepository().findLatest(name, version, createdBy, organization,
                    PageRequest.of(0, 1, Sort.Direction.DESC, "createdAt"));
        }
        if (results.isEmpty()) {
            return Optional.empty();
        }
        populateHash(results.get(0));
        return Optional.of(results.get(0));
    }

    private void populateHash(ProcessedForm processedForm) {
        processedForm.setCreatedByHash(processedForm.getCreatedBy());
    }
}

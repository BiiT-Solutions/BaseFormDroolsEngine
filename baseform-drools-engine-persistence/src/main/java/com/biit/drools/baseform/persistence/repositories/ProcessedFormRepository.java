package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface ProcessedFormRepository extends JpaRepository<ProcessedForm, Long> {


}


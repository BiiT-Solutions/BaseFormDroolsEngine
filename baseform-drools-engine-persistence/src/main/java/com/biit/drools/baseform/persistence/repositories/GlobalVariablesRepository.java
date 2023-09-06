package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import com.biit.server.persistence.repositories.ElementRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GlobalVariablesRepository extends ElementRepository<GlobalVariables, Long> {

    Optional<GlobalVariables> findByFormNameAndFormVersion(String formName, int formVersion);

}

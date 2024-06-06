package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.Rules;
import com.biit.server.persistence.repositories.ElementRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RulesRepository extends ElementRepository<Rules, Long> {

    Optional<Rules> findByFormNameAndFormVersionAndOrganizationId(String formName, int formVersion, Long organizationId);

}

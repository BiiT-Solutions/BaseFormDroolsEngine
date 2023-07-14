package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.Rules;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RulesRepository extends JpaRepository<Rules, Long> {

    Optional<Rules> findByFormNameAndFormVersionAndOrganizationId(String formName, int formVersion, Long organizationId);

}

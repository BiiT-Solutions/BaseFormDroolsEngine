package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.GlobalVariables;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GlobalVariablesRepository extends JpaRepository<GlobalVariables, Long> {

    Optional<GlobalVariables> findByFormNameAndFormVersion(String formName, int formVersion);

}

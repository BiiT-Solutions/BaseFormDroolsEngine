package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.Rules;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RulesRepository extends JpaRepository<Rules, Long> {

    @Query("SELECT r FROM Rules r JOIN r.formVersions v where v = :formVersion and r.formName = :formName")
    Optional<Rules> findByNameAndVersionIn(@Param("formName") String formName, @Param("formVersion") int formVersion);

}

package com.biit.drools.baseform.persistence.repositories;

import com.biit.drools.baseform.persistence.entities.ProcessedForm;
import com.biit.server.persistence.repositories.ElementRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProcessedFormRepository extends ElementRepository<ProcessedForm, Long> {

    /**
     * Find all forms that matches the search parameters. If startTime and endTime is defined, will search any appointment inside this range.
     *
     * @param formName              the organization of the parameters (can be null for any organization).
     * @param formVersion           who must resolve the appointment (can be null for any organizer).
     * @param organization    the status of the appointment (can be null for any status).
     * @param createdBy         the type of the appointment (can be null for any type).
     * @param lowerTimeBoundary the lower limit on time for searching an appointment  (can be null for no limit).
     * @param upperTimeBoundary the upper limit on time for searching an appointment  (can be null for no limit).
     * @return a list of appointments.
     */
    @Query("""
            SELECT a FROM ProcessedForm a WHERE
            (:formName IS NULL OR a.formName = :formName) AND
            (:formVersion IS NULL OR a.formVersion = :formVersion) AND
            (:organization IS NULL OR a.organization = :organization) AND
            (:createdBy IS NULL OR a.createdBy = :createdBy) AND
            ((:lowerTimeBoundary IS NULL OR a.createdAt >= :lowerTimeBoundary) AND
            (:upperTimeBoundary IS NULL OR a.createdAt <= :upperTimeBoundary))
            ORDER BY a.createdAt DESC
            """)
    List<ProcessedForm> findBy(String formName, Integer formVersion, String organization, String createdBy,
                               LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary);


    /**
     * Find all forms that matches the search parameters. If startTime and endTime is defined, will search any appointment inside this range.
     *
     * @param formName              the organization of the parameters (can be null for any organization).
     * @param formVersion           who must resolve the appointment (can be null for any organizer).
     * @param organization    the status of the appointment (can be null for any status).
     * @param createdBy         the type of the appointment (can be null for any type).
     * @param lowerTimeBoundary the lower limit on time for searching an appointment  (can be null for no limit).
     * @param upperTimeBoundary the upper limit on time for searching an appointment  (can be null for no limit).
     * @return a list of appointments.
     */
    @Query("""
            SELECT a FROM ProcessedForm a WHERE
            (:formName IS NULL OR a.formName = :formName) AND
            (:formVersion IS NULL OR a.formVersion = :formVersion) AND
            (:organization IS NULL OR a.organization = :organization) AND
            (:createdBy IS NULL OR a.createdByHash = :createdBy) AND
            ((:lowerTimeBoundary IS NULL OR a.createdAt >= :lowerTimeBoundary) AND
            (:upperTimeBoundary IS NULL OR a.createdAt <= :upperTimeBoundary))
            ORDER BY a.createdAt DESC
            """)
    List<ProcessedForm> findByHash(String formName, Integer formVersion, String organization, String createdBy,
                               LocalDateTime lowerTimeBoundary, LocalDateTime upperTimeBoundary);

    /**
     * Find all forms that matches the search parameters. If startTime and endTime is defined, will search any appointment inside this range.
     *
     * @param formName           the organization of the parameters (can be null for any organization).
     * @param formVersion        who must resolve the appointment (can be null for any organizer).
     * @param organization the status of the appointment (can be null for any status).
     * @param createdBy      the type of the appointment (can be null for any type).
     * @return a list of appointments.
     */
    @Query("""
            SELECT a FROM ProcessedForm a WHERE
            (:formName IS NULL OR a.formName = :formName) AND
            (:formVersion IS NULL OR a.formVersion = :formVersion) AND
            (:organization IS NULL OR a.organization = :organization) AND
            (:createdBy IS NULL OR a.createdBy = :createdBy)
            ORDER BY a.createdAt DESC
            """)
    List<ProcessedForm> findLatest(String formName, Integer formVersion, String createdBy, String organization, Pageable pageable);


    /**
     * Find all forms that matches the search parameters. If startTime and endTime is defined, will search any appointment inside this range.
     *
     * @param formName           the organization of the parameters (can be null for any organization).
     * @param formVersion        who must resolve the appointment (can be null for any organizer).
     * @param organization the status of the appointment (can be null for any status).
     * @param createdBy      the type of the appointment (can be null for any type).
     * @return a list of appointments.
     */
    @Query("""
            SELECT a FROM ProcessedForm a WHERE
            (:formName IS NULL OR a.formName = :formName) AND
            (:formVersion IS NULL OR a.formVersion = :formVersion) AND
            (:organization IS NULL OR a.organization = :organization) AND
            (:createdBy IS NULL OR a.createdByHash = :createdBy)
            ORDER BY a.createdAt DESC
            """)
    List<ProcessedForm> findLatestByHash(String formName, Integer formVersion, String createdBy, String organization, Pageable pageable);
}


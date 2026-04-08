package com.flowstate.repository;

import com.flowstate.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Workflow} entities.
 * Inherits CRUD and pagination operations from {@link JpaRepository}.
 */
@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, String> {
}

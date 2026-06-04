package com.projectgate.server.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Spring Data JPA repository for {@link Project}. {@link JpaSpecificationExecutor}
 * adds dynamic filtering support used to translate the front-end's filter model.
 */
public interface ProjectRepository
        extends JpaRepository<Project, Integer>, JpaSpecificationExecutor<Project> {
}

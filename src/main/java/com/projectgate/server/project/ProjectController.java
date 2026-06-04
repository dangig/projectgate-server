package com.projectgate.server.project;

import com.projectgate.server.project.dto.PaginationInput;
import com.projectgate.server.project.dto.ProjectFilterInput;
import com.projectgate.server.project.dto.ProjectInput;
import com.projectgate.server.project.dto.ProjectSortInput;
import com.projectgate.server.project.dto.ProjectUpdateInput;
import com.projectgate.server.project.dto.ProjectsPage;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * GraphQL entry points for the {@code projects} schema. The schema is served at
 * {@code /projects} (see {@code spring.graphql.path} in application.properties).
 */
@Controller
public class ProjectController {

    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @QueryMapping
    public ProjectsPage projects(@Argument PaginationInput pagination,
                                 @Argument List<ProjectSortInput> sort,
                                 @Argument List<ProjectFilterInput> filter) {
        return service.getMany(pagination, sort, filter);
    }

    @QueryMapping
    public Project project(@Argument Integer id) {
        return service.getOne(id);
    }

    @MutationMapping
    public Project createProject(@Argument ProjectInput input) {
        return service.create(input);
    }

    @MutationMapping
    public Project updateProject(@Argument Integer id, @Argument ProjectUpdateInput input) {
        return service.update(id, input);
    }

    @MutationMapping
    public Boolean deleteProject(@Argument Integer id) {
        return service.delete(id);
    }
}

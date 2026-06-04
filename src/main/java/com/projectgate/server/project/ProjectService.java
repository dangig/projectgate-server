package com.projectgate.server.project;

import com.projectgate.server.project.dto.PaginationInput;
import com.projectgate.server.project.dto.ProjectFilterInput;
import com.projectgate.server.project.dto.ProjectInput;
import com.projectgate.server.project.dto.ProjectSortInput;
import com.projectgate.server.project.dto.ProjectUpdateInput;
import com.projectgate.server.project.dto.ProjectsPage;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for projects. Translates the front-end's pagination, sort, and
 * filter models (forwarded verbatim from the MUI DataGrid) into Spring Data
 * {@link Pageable} / {@link Sort} / {@link Specification} queries.
 */
@Service
public class ProjectService {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final ProjectRepository repository;

    public ProjectService(ProjectRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ProjectsPage getMany(PaginationInput pagination,
                                List<ProjectSortInput> sort,
                                List<ProjectFilterInput> filter) {
        int page = pagination != null && pagination.page() != null ? pagination.page() : 0;
        int pageSize = pagination != null && pagination.pageSize() != null
                ? pagination.pageSize()
                : DEFAULT_PAGE_SIZE;

        Pageable pageable = PageRequest.of(page, pageSize, buildSort(sort));
        Page<Project> result = repository.findAll(buildSpecification(filter), pageable);

        return new ProjectsPage(result.getContent(), (int) result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Project getOne(Integer id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Project create(ProjectInput input) {
        Project project = new Project();
        project.setName(input.name());
        project.setGate(input.gate());
        project.setStartDate(input.startDate());
        project.setDepartment(input.department());
        project.setApproved(input.approved() != null ? input.approved() : Boolean.FALSE);
        project.setComments(input.comments() != null ? input.comments() : "");
        return repository.save(project);
    }

    @Transactional
    public Project update(Integer id, ProjectUpdateInput input) {
        Project project = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));

        if (input.name() != null) {
            project.setName(input.name());
        }
        if (input.gate() != null) {
            project.setGate(input.gate());
        }
        if (input.startDate() != null) {
            project.setStartDate(input.startDate());
        }
        if (input.department() != null) {
            project.setDepartment(input.department());
        }
        if (input.approved() != null) {
            project.setApproved(input.approved());
        }
        if (input.comments() != null) {
            project.setComments(input.comments());
        }
        return repository.save(project);
    }

    @Transactional
    public boolean delete(Integer id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    private Sort buildSort(List<ProjectSortInput> sortInputs) {
        if (sortInputs == null || sortInputs.isEmpty()) {
            return Sort.unsorted();
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (ProjectSortInput item : sortInputs) {
            if (item.field() == null || item.sort() == null) {
                continue;
            }
            Sort.Direction direction = "desc".equalsIgnoreCase(item.sort())
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            orders.add(new Sort.Order(direction, item.field()));
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }

    private Specification<Project> buildSpecification(List<ProjectFilterInput> filters) {
        return (root, query, cb) -> {
            if (filters == null || filters.isEmpty()) {
                return cb.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>();
            for (ProjectFilterInput filter : filters) {
                if (filter.field() == null || filter.value() == null) {
                    continue;
                }
                Path<?> path;
                try {
                    path = root.get(filter.field());
                } catch (IllegalArgumentException ex) {
                    // Unknown field name -> ignore this filter item.
                    continue;
                }
                Predicate predicate = toPredicate(cb, path, filter.operator(), filter.value());
                if (predicate != null) {
                    predicates.add(predicate);
                }
            }
            return predicates.isEmpty()
                    ? cb.conjunction()
                    : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @SuppressWarnings("unchecked")
    private Predicate toPredicate(jakarta.persistence.criteria.CriteriaBuilder cb,
                                  Path<?> path,
                                  String operator,
                                  String value) {
        Class<?> type = path.getJavaType();
        String op = operator != null ? operator : "contains";

        if (String.class.equals(type)) {
            Expression<String> lower = cb.lower(path.as(String.class));
            String needle = value.toLowerCase();
            return switch (op) {
                case "equals" -> cb.equal(lower, needle);
                case "startsWith" -> cb.like(lower, needle + "%");
                case "endsWith" -> cb.like(lower, "%" + needle);
                default -> cb.like(lower, "%" + needle + "%"); // "contains" and fallback
            };
        }

        if (Integer.class.equals(type) || int.class.equals(type)) {
            int number;
            try {
                number = Integer.parseInt(value.trim());
            } catch (NumberFormatException ex) {
                return null;
            }
            Path<Integer> intPath = (Path<Integer>) path;
            return switch (op) {
                case ">" -> cb.greaterThan(intPath, number);
                case "<" -> cb.lessThan(intPath, number);
                default -> cb.equal(intPath, number); // "equals" and fallback
            };
        }

        if (Boolean.class.equals(type) || boolean.class.equals(type)) {
            Path<Boolean> boolPath = (Path<Boolean>) path;
            return cb.equal(boolPath, Boolean.parseBoolean(value));
        }

        return null;
    }
}

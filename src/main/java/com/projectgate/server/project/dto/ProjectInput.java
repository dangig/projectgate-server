package com.projectgate.server.project.dto;

/** Matches the GraphQL {@code ProjectInput} used by the createProject mutation. */
public record ProjectInput(
        String name,
        Integer gate,
        String startDate,
        String department,
        Boolean approved,
        String comments) {
}

package com.projectgate.server.project.dto;

/**
 * Matches the GraphQL {@code ProjectUpdateInput} used by the updateProject
 * mutation. Every field is nullable; only non-null fields are applied.
 */
public record ProjectUpdateInput(
        String name,
        Integer gate,
        String startDate,
        String department,
        Boolean approved,
        String comments) {
}

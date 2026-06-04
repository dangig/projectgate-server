package com.projectgate.server.project.dto;

/** Matches the GraphQL {@code ProjectSortInput}. {@code sort} is "asc" or "desc". */
public record ProjectSortInput(String field, String sort) {
}

package com.projectgate.server.project.dto;

/** Matches the GraphQL {@code PaginationInput}. Zero-based page index. */
public record PaginationInput(Integer page, Integer pageSize) {
}

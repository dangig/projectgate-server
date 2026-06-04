package com.projectgate.server.project.dto;

/**
 * Matches the GraphQL {@code ProjectFilterInput}. {@code operator} carries the
 * MUI DataGrid operator ("contains", "equals", "startsWith", "endsWith", ">",
 * "<"); {@code value} is always sent as a string by the front-end.
 */
public record ProjectFilterInput(String field, String operator, String value) {
}

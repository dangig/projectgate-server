package com.projectgate.server.project.dto;

import com.projectgate.server.project.Project;

import java.util.List;

/** Matches the GraphQL {@code ProjectsPage} returned by the projects query. */
public record ProjectsPage(List<Project> items, int itemCount) {
}

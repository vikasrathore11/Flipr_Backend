package com.real_turst.services;


import com.real_turst.entity.Project;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ProjectsService {

    Project createProject(Project project, MultipartFile image);

    List<Project> getAllProjects();

    Optional<Project> getProjectById(String id);

    Project updateProject(String id, Project project, MultipartFile image);

    void deleteProject(String id);

}

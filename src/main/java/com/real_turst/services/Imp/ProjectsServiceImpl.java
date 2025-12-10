package com.real_turst.services.Imp;

import com.real_turst.Repository.ProjectRepository;
import com.real_turst.entity.Project;
import com.real_turst.services.Imp.FileStorageService;
import com.real_turst.services.ProjectsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectsServiceImpl implements ProjectsService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public Project createProject(Project project, MultipartFile image) {
        try {
            String imageUrl = fileStorageService.saveFile(image);
            project.setImageUrl(imageUrl);
            System.out.println(imageUrl);
        } catch (Exception e) {
            throw new RuntimeException("Image upload failed!");
        }

        return projectRepository.save(project);
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Optional<Project> getProjectById(String id) {
        return projectRepository.findById(id);
    }

    @Override
    public Project updateProject(String id, Project project, MultipartFile image) {
        return projectRepository.findById(id).map(existingProject -> {
            existingProject.setName(project.getName());
            existingProject.setDescription(project.getDescription());

            try {
                if(image != null && !image.isEmpty()) {
                    String newImageUrl = fileStorageService.saveFile(image);
                    existingProject.setImageUrl(newImageUrl);
                }
            } catch (Exception e) {
                throw new RuntimeException("Image update failed!");
            }

            return projectRepository.save(existingProject);
        }).orElseThrow(() -> new RuntimeException("Project not found with id: " + id));
    }

    @Override
    public void deleteProject(String id) {
        projectRepository.deleteById(id);
    }
}

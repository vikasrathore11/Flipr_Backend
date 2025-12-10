package com.real_turst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real_turst.entity.Client;
import com.real_turst.entity.Contact;
import com.real_turst.entity.Project;
import com.real_turst.entity.Subscriber;
import com.real_turst.services.ClientService;
import com.real_turst.services.ContactService;
import com.real_turst.services.ProjectsService;
import com.real_turst.services.SubscriberService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5174")
@RestController
@RequestMapping("/api")
public class LandingPageController {

    @Autowired
    private ProjectsService projectsService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ContactService contactService;

    @Autowired
    private SubscriberService subscriberService;

    @PostMapping("/landing/contacts")
    public ResponseEntity<Map<String, String>> createContact(@RequestBody Contact contact) {
        contactService.createContact(contact);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Contact successfully submitted!");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getAllProjects() {
        List<Project> projects = projectsService.getAllProjects();

        projects.forEach(project -> {
            if (project.getImageUrl() != null) {
                project.setImageUrl("http://localhost:8080" + project.getImageUrl());
            }
        });

        return new ResponseEntity<>(projects, HttpStatus.OK);
    }


    @PostMapping(value = "/projects", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Project> createProject(
            @RequestPart("project") String projectJson,
            @RequestPart("image") MultipartFile image) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        Project project = mapper.readValue(projectJson, Project.class);

        Project saved = projectsService.createProject(project, image);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }


    @GetMapping("/clients")
    public ResponseEntity<List<Client>> getAllClients(HttpServletRequest request) {

        List<Client> clients = clientService.getAllClients();

        if (clients.isEmpty()) {
            return new ResponseEntity<>(clients, HttpStatus.NO_CONTENT);
        }
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();

        clients.forEach(client -> {
            if (client.getImageUrl() != null && !client.getImageUrl().isEmpty()) {
                client.setImageUrl(baseUrl + "/uploads/" + client.getImageUrl());
            }
        });
        return new ResponseEntity<>(clients, HttpStatus.OK);
    }

    @PostMapping("/contacts")
    public ResponseEntity<Contact> saveContact(@RequestBody Contact contact) {
        Contact savedContact = contactService.createContact(contact);
        return new ResponseEntity<>(savedContact, HttpStatus.CREATED);
    }

    @PostMapping("/subscribers")
    public ResponseEntity<Map<String, Object>> subscribe(@RequestBody Subscriber subscriber) {
        Subscriber savedSubscriber = subscriberService.createSubscriber(subscriber);

        // Response map
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Subscription successful!");
        response.put("subscriber", savedSubscriber);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

}

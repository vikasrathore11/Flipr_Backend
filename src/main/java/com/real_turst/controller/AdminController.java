package com.real_turst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real_turst.Repository.ProjectRepository;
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

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:5174")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ProjectsService projectsService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ContactService contactService;

    @Autowired
    private SubscriberService subscriberService;

    @Autowired
    private ProjectRepository projectRepository;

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


    @PutMapping(value = "/projects/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProject(
            @PathVariable String id,
            @RequestPart("project") String projectJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        Optional<Project> existingProject = projectsService.getProjectById(id);

        if (existingProject.isEmpty()) {
            return new ResponseEntity<>("Project not found at given Id", HttpStatus.NOT_FOUND);
        }

        ObjectMapper mapper = new ObjectMapper();
        Project project;
        try {
            project = mapper.readValue(projectJson, Project.class);
        } catch (Exception e) {
            return new ResponseEntity<>("Invalid project JSON format", HttpStatus.BAD_REQUEST);
        }

        Project updatedProject = projectsService.updateProject(id, project, image);

        return new ResponseEntity<>(updatedProject, HttpStatus.OK);
    }


    @DeleteMapping("/projects/{id}")
    public ResponseEntity<String> deleteProject(@PathVariable String id) {
        Optional<Project> projectOptional = projectsService.getProjectById(id);

        if (projectOptional.isEmpty()) {
            return new ResponseEntity<>("Project not found with id: " + id, HttpStatus.NOT_FOUND);
        }

        Project project = projectOptional.get();
        String imageUrl = project.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {

            if (imageUrl.startsWith("/")) {
                imageUrl = imageUrl.substring(1);
            }

            String absolutePath = System.getProperty("user.dir") + File.separator + imageUrl;

            File imageFile = new File(absolutePath);
            System.out.println("Deleting File: " + absolutePath);

            if (imageFile.exists()) {
                imageFile.delete();
            }
        }

        projectsService.deleteProject(id);

        return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
    }









    // Clients CRUD

    @PutMapping(value = "/clients/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<Client> updateClient(
            @PathVariable String id,
            @RequestPart("client") String clientJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        ObjectMapper mapper = new ObjectMapper();
        Client client;

        try {
            client = mapper.readValue(clientJson, Client.class);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }

        Client updated = clientService.updateClient(id, client, image);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }


    @GetMapping("/clients")
    public ResponseEntity<List<Client>> getAllClients(HttpServletRequest request) {

        List<Client> clients = clientService.getAllClients();

        if (clients.isEmpty()) {
            return new ResponseEntity<>(clients, HttpStatus.NO_CONTENT);
        }

        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();

        // Update client  ka  image path
        clients.forEach(client -> {
            if (client.getImageUrl() != null && !client.getImageUrl().isEmpty()) {
                client.setImageUrl(baseUrl + "/uploads/clients/" + client.getImageUrl());
            }
        });

        return new ResponseEntity<>(clients, HttpStatus.OK);
    }


    @PostMapping(value = "/clients", consumes = {"multipart/form-data"})
    public ResponseEntity<Client> createClient(
            @RequestPart("client") String clientJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        // Convert JSON to Object
        ObjectMapper mapper = new ObjectMapper();
        Client client;

        try {
            client = mapper.readValue(clientJson, Client.class);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }

        Client saved = clientService.createClient(client, image);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }



    @DeleteMapping("/clients/{id}")
    public ResponseEntity<String> deleteClient(@PathVariable String id) {
        Optional<Client> existingClient = clientService.getClientById(id);

        if (existingClient.isEmpty()) {
            return new ResponseEntity<>("Client not found with id: " + id, HttpStatus.NOT_FOUND);
        }

        Client client = existingClient.get();
        String imageUrl = client.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {

            if (imageUrl.startsWith("/")) {
                imageUrl = imageUrl.substring(1);
            }

            String absolutePath = System.getProperty("user.dir") + File.separator + imageUrl;

            File file = new File(absolutePath);
            System.out.println("Deleting Image : " + absolutePath);

            if (file.exists()) {
                file.delete();
            }
        }

        clientService.deleteClient(id);
        return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
    }


    // Contacts
    @GetMapping("/contacts")
    public ResponseEntity<List<Contact>> getAllContacts() {
        List<Contact> contacts = contactService.getAllContacts();
        if (contacts.isEmpty()) {
            return new ResponseEntity<>(contacts, HttpStatus.NO_CONTENT); // 204 if empty
        }
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }


    @PostMapping("/contacts")
    public ResponseEntity<Map<String, String>> createContact(@RequestBody Contact contact) {
        contactService.createContact(contact);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Contact successfully submitted!");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping("/contacts/{id}")
    public ResponseEntity<?> updateContact(@PathVariable String id, @RequestBody Contact contact) {
        Optional<Contact> existingContact = contactService.getContactById(id);
        if (existingContact.isEmpty()) {
            return new ResponseEntity<>("Contact not found with id: " + id, HttpStatus.NOT_FOUND);
        }
        Contact updatedContact = contactService.updateContact(id, contact);
        return new ResponseEntity<>(updatedContact, HttpStatus.OK);
    }

    @DeleteMapping("/contacts/{id}")
    public ResponseEntity<String> deleteContact(@PathVariable String id) {
        Optional<Contact> existingContact = contactService.getContactById(id);
        if (existingContact.isEmpty()) {
            return new ResponseEntity<>("Contact not found with id: " + id, HttpStatus.NOT_FOUND);
        }
        contactService.deleteContact(id);
        return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
    }


    // Subscribers
    @GetMapping("/subscribers")
    public ResponseEntity<?> getAllSubscribers() {
        List<Subscriber> subscribers = subscriberService.getAllSubscribers();
        if (subscribers.isEmpty()) {
            return new ResponseEntity<>("No subscribers exist", HttpStatus.OK); // body ke saath
        }
        return new ResponseEntity<>(subscribers, HttpStatus.OK);
    }


    @PostMapping("/subscribers")
    public ResponseEntity<Subscriber> createSubscriber(@RequestBody Subscriber subscriber) {
        return new ResponseEntity<>(subscriberService.createSubscriber(subscriber), HttpStatus.CREATED);
    }

    @PutMapping("/subscribers/{id}")
    public ResponseEntity<?> updateSubscriber(@PathVariable String id, @RequestBody Subscriber subscriber) {
        Optional<Subscriber> existingSubscriber = subscriberService.getSubscriberById(id);
        if (existingSubscriber.isEmpty()) {
            return new ResponseEntity<>("Subscriber not found with id: " + id, HttpStatus.NOT_FOUND);
        }
        Subscriber updatedSubscriber = subscriberService.updateSubscriber(id, subscriber);
        return new ResponseEntity<>(updatedSubscriber, HttpStatus.OK);
    }


    @DeleteMapping("/subscribers/{id}")
    public ResponseEntity<String> deleteSubscriber(@PathVariable String id) {
        Optional<Subscriber> existingSubscriber = subscriberService.getSubscriberById(id);
        if (existingSubscriber.isEmpty()) {
            return new ResponseEntity<>("Subscriber not found with id: " + id, HttpStatus.NOT_FOUND);
        }
        subscriberService.deleteSubscriber(id);
        return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
    }

}

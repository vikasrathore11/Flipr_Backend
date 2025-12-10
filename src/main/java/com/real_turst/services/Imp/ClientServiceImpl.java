package com.real_turst.services.Imp;

import com.real_turst.entity.Client;
import com.real_turst.Repository.ClientRepository;
import com.real_turst.services.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public Client createClient(Client client, MultipartFile image) {
        if (image != null && !image.isEmpty()) {
            try {
                // 1. Trim spac
                String fileName = image.getOriginalFilename().trim();

                // 2. Replace spaces with underscore
                fileName = fileName.replaceAll("\\s+", "_");

                // 3. Add timestamp for uniqueness
                fileName = System.currentTimeMillis() + "_" + fileName;

                // 4. Save file
                Path uploadPath = Paths.get("uploads/" + fileName);
                Files.copy(image.getInputStream(), uploadPath, StandardCopyOption.REPLACE_EXISTING);

                // 5. Set sanitized filename to client
                client.setImageUrl(fileName);
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to store client image.");
            }
        }

        return clientRepository.save(client);
    }


    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Override
    public Optional<Client> getClientById(String id) {
        return clientRepository.findById(id);
    }

    @Override
    public Client updateClient(String id, Client client, MultipartFile image) {
        return clientRepository.findById(id).map(existingClient -> {
            try {
                if (image != null && !image.isEmpty()) {
                    String newImageUrl = fileStorageService.saveFile(image);
                    existingClient.setImageUrl(newImageUrl);
                }
                existingClient.setName(client.getName());
                existingClient.setDescription(client.getDescription());
                return clientRepository.save(existingClient);
            } catch (Exception e) {
                throw new RuntimeException("Image update failed!");
            }
        }).orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }

    @Override
    public void deleteClient(String id) {
        clientRepository.deleteById(id);
    }
}

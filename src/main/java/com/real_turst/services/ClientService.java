package com.real_turst.services;

import com.real_turst.entity.Client;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ClientService {

        Client createClient(Client client, MultipartFile image);
        List<Client> getAllClients();
        Optional<Client> getClientById(String id);
        Client updateClient(String id, Client client, MultipartFile image);
        void deleteClient(String id);


}

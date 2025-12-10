package com.real_turst.services;

import com.real_turst.entity.Contact;
import java.util.List;
import java.util.Optional;

public interface ContactService {

    // Create a new contact
    Contact createContact(Contact contact);

    // Get all contacts
    List<Contact> getAllContacts();

    // Get contact by ID
    Optional<Contact> getContactById(String id);

    // Update contact
    Contact updateContact(String id, Contact contact);

    // Delete contact by ID
    void deleteContact(String id);
}

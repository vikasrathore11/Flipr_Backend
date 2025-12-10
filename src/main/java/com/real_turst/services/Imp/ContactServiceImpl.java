package com.real_turst.services.Imp;

import com.real_turst.entity.Contact;
import com.real_turst.Repository.ContactRepository;
import com.real_turst.services.ContactService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContactServiceImpl implements ContactService {

    @Autowired
    private ContactRepository contactRepository;

    @Override
    public Contact createContact(Contact contact) {
        // Save new contact (UUID ID auto-generated)
        return contactRepository.save(contact);
    }

    @Override
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @Override
    public Optional<Contact> getContactById(String id) {
        return contactRepository.findById(id);
    }

    @Override
    public Contact updateContact(String id, Contact contact) {
        return contactRepository.findById(id).map(existingContact -> {
            existingContact.setFullName(contact.getFullName());
            existingContact.setEmail(contact.getEmail());
            existingContact.setPhone(contact.getPhone());
            existingContact.setCity(contact.getCity());
            return contactRepository.save(existingContact);
        }).orElseThrow(() -> new RuntimeException("Contact not found with id: " + id));
    }

    @Override
    public void deleteContact(String id) {
        contactRepository.deleteById(id);
    }
}

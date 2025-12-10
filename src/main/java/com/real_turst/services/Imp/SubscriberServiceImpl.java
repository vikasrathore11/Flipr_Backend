package com.real_turst.services.Imp;

import com.real_turst.entity.Subscriber;
import com.real_turst.Repository.SubscriberRepository;
import com.real_turst.services.SubscriberService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubscriberServiceImpl implements SubscriberService {

    @Autowired
    private SubscriberRepository subscriberRepository;

    @Override
    public Subscriber createSubscriber(Subscriber subscriber) {
        // Save new subscriber (UUID ID auto-generated)
        return subscriberRepository.save(subscriber);
    }

    @Override
    public List<Subscriber> getAllSubscribers() {
        return subscriberRepository.findAll();
    }

    @Override
    public Optional<Subscriber> getSubscriberById(String id) {
        return subscriberRepository.findById(id);
    }

    @Override
    public Subscriber updateSubscriber(String id, Subscriber subscriber) {
        return subscriberRepository.findById(id).map(existingSubscriber -> {
            existingSubscriber.setEmail(subscriber.getEmail());
            return subscriberRepository.save(existingSubscriber);
        }).orElseThrow(() -> new RuntimeException("Subscriber not found with id: " + id));
    }

    @Override
    public void deleteSubscriber(String id) {
        subscriberRepository.deleteById(id);
    }
}

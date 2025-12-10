package com.real_turst.services;

import com.real_turst.entity.Subscriber;
import java.util.List;
import java.util.Optional;

public interface SubscriberService {

    // Subscribe a new email
    Subscriber createSubscriber(Subscriber subscriber);

    // Get all subscribers
    List<Subscriber> getAllSubscribers();

    // Get subscriber by ID
    Optional<Subscriber> getSubscriberById(String id);

    // Update subscriber (email)
    Subscriber updateSubscriber(String id, Subscriber subscriber);

    // Delete subscriber by ID
    void deleteSubscriber(String id);
}

package com.real_turst.Repository;

import com.real_turst.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriberRepository extends JpaRepository<Subscriber, String> {
}

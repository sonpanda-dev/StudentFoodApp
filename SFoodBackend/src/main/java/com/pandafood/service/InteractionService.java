package com.pandafood.service;

import com.pandafood.entity.Interaction;
import com.pandafood.entity.User;
import com.pandafood.repository.InteractionRepository;
import com.pandafood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InteractionService {

    private final InteractionRepository interactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public Interaction recordInteraction(String userId, String refId, String refType, String interactionType) {
        Optional<Interaction> existing = interactionRepository.findByUserUserIdAndRefIdAndRefTypeAndInteractionType(userId, refId, refType, interactionType);
        if (existing.isPresent()) {
            return existing.get();
        }

        User user = userRepository.findById(userId).orElse(null);
        Interaction interaction = Interaction.builder()
                .interactionId(UUID.randomUUID().toString())
                .user(user)
                .refId(refId)
                .refType(refType)
                .interactionType(interactionType)
                .createdAt(Instant.now())
                .build();

        return interactionRepository.save(interaction);
    }

    @Transactional
    public void removeInteraction(String userId, String refId, String refType, String interactionType) {
        interactionRepository.deleteByUserUserIdAndRefIdAndRefTypeAndInteractionType(userId, refId, refType, interactionType);
    }

    @Transactional(readOnly = true)
    public boolean hasInteracted(String userId, String refId, String refType, String interactionType) {
        return interactionRepository.existsByUserUserIdAndRefIdAndRefTypeAndInteractionType(userId, refId, refType, interactionType);
    }

    @Transactional(readOnly = true)
    public long countInteractions(String refId, String refType, String interactionType) {
        return interactionRepository.countByRefIdAndRefTypeAndInteractionType(refId, refType, interactionType);
    }
}

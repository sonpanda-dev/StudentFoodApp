package com.example.studentfood.data.repository;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.InteractionEntity;
import com.example.studentfood.domain.repository.UserEventsRepository;

import java.util.UUID;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class UserEventsRepositoryImpl implements UserEventsRepository {
    private final AppDatabase database;

    public UserEventsRepositoryImpl(AppDatabase database) {
        this.database = database;
    }

    @Override
    public Completable trackAction(String userId, String placeId, int actionType) {
        return Completable.fromAction(() -> {
            String typeStr;
            switch (actionType) {
                case 1: typeStr = "VIEW"; break;
                case 2: typeStr = "LIKE"; break;
                case 3: typeStr = "SAVE"; break;
                default: typeStr = "VIEW";
            }
            
            InteractionEntity interaction = new InteractionEntity();
            interaction.setInteractionId(UUID.randomUUID().toString());
            interaction.setUserId(userId);
            interaction.setRefId(placeId);
            interaction.setRefType("PLACE");
            interaction.setInteractionType(typeStr);
            
            database.interactionDao().insert(interaction);
        }).subscribeOn(Schedulers.io());
    }
}

package com.example.studentfood.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.studentfood.data.local.db.AppDatabase;
import com.example.studentfood.data.local.entity.InteractionEntity;
import com.example.studentfood.domain.model.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * UserEventsRepository: Handles social interactions (Likes, Favorites, Views).
 */
public class UserEventsRepository {
    private static volatile UserEventsRepository instance;
    private final AppDatabase database;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    private UserEventsRepository(Context context) {
        this.database = AppDatabase.getInstance(context);
        this.executorService = Executors.newFixedThreadPool(2);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static UserEventsRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (UserEventsRepository.class) {
                if (instance == null) instance = new UserEventsRepository(context);
            }
        }
        return instance;
    }

    public interface EventCallback<T> {
        void onSuccess(T result);
        void onError(String msg);
    }

    public void trackAction(String userId, String placeId, int actionType) {
        executorService.execute(() -> {
            // actionType: 1-VIEW, 2-LIKE, 3-FAVORITE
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
        });
    }

    public void checkIsFavorited(String userId, String placeId, EventCallback<Boolean> cb) {
        executorService.execute(() -> {
            boolean isFav = database.favoriteDao().isFavorited(userId, placeId, "PLACE");
            mainHandler.post(() -> cb.onSuccess(isFav));
        });
    }

    public void getRecentHistory(String userId, EventCallback<List<Place>> cb) {
        // This is a simplified implementation. Real implementation would join with places table.
        executorService.execute(() -> {
            // Placeholder for getting recently viewed places. 
            // In a real app, we'd query interactions and then fetch corresponding places.
            mainHandler.post(() -> cb.onSuccess(new ArrayList<>()));
        });
    }
}

package com.example.studentfood.data.manager;

import android.content.Context;

import com.example.studentfood.data.repository.FavoriteRepository;
import com.example.studentfood.domain.model.Favorite;
import com.example.studentfood.domain.model.Place;
import com.example.studentfood.domain.model.User;

/**
 * Manager class for handling favorite place operations (ROOM VERSION)
 */
public class FavoriteManager {

    private static FavoriteRepository getRepo(Context context) {
        return new FavoriteRepository(context);
    }

    private static User getCurrentUser(Context context) {
        return UserManager.getUser(context);
    }

    /**
     * Check favorite (SYNC - Room allow main-thread query if configured, otherwise move to async)
     */
    public static boolean isFavorite(Context context, Place place) {
        if (context == null || place == null) return false;

        User user = getCurrentUser(context);
        if (user == null) return false;

        FavoriteRepository repo = getRepo(context);
        return repo.isFavoritedSync(
                user.getUserId(),
                place.getPlaceId(),
                Favorite.TargetType.PLACE.name()
        );
    }

    /**
     * Toggle favorite for Place
     * @return true = added, false = removed
     */
    public static boolean toggleFavorite(Context context, Place place) {
        if (context == null || place == null) return false;

        User user = getCurrentUser(context);
        if (user == null) return false;

        FavoriteRepository repo = getRepo(context);

        String userId = user.getUserId();
        String placeId = place.getPlaceId();

        boolean isFav = repo.isFavoritedSync(
                userId,
                placeId,
                Favorite.TargetType.PLACE.name()
        );

        if (isFav) {
            repo.deleteToggle(userId, placeId, Favorite.TargetType.PLACE.name());
            return false;
        }

        Favorite fav = new Favorite();
        fav.setFavoriteId(userId + "_" + placeId);
        fav.setUserId(userId);
        fav.setTargetId(placeId);
        fav.setTargetType(Favorite.TargetType.PLACE);
        fav.setCreatedAt(System.currentTimeMillis());
        fav.setSynced(false);

        repo.insert(fav);

        return true;
    }
}
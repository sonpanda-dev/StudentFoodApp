package com.example.studentfood.domain.repository.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.studentfood.domain.model.common.LocationHistory;
import java.util.List;

/**
 * Repository interface for managing location search history.
 */
public interface LocationHistoryRepository {
    void saveLocation(@Nullable String address, double latitude, double longitude);
    
    @NonNull
    List<String> getHistoryAddresses();
    
    @Nullable
    LocationHistory getLocation(@Nullable String address);
    
    void removeLocation(@Nullable String address);
    
    void clearHistory();
    
    int getHistorySize();
}

package com.example.studentfood.data.repository.common;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.studentfood.data.local.LocationHistoryLocalDataSource;
import com.example.studentfood.domain.model.common.LocationHistory;
import com.example.studentfood.domain.repository.common.LocationHistoryRepository;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class LocationHistoryRepositoryImpl implements LocationHistoryRepository {
    private final LocationHistoryLocalDataSource localDataSource;

    @Inject
    public LocationHistoryRepositoryImpl(@ApplicationContext Context context) {
        this.localDataSource = new LocationHistoryLocalDataSource(context);
    }

    @Override
    public void saveLocation(@Nullable String address, double latitude, double longitude) {
        localDataSource.saveLocation(address, latitude, longitude);
    }

    @NonNull
    @Override
    public List<String> getHistoryAddresses() {
        return localDataSource.getHistoryAddresses();
    }

    @Nullable
    @Override
    public LocationHistory getLocation(@Nullable String address) {
        return localDataSource.getLocation(address);
    }

    @Override
    public void removeLocation(@Nullable String address) {
        localDataSource.removeLocation(address);
    }

    @Override
    public void clearHistory() {
        localDataSource.clearHistory();
    }

    @Override
    public int getHistorySize() {
        return localDataSource.getHistorySize();
    }
}

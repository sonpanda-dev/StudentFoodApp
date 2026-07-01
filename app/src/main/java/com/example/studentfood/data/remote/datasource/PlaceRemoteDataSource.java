package com.example.studentfood.data.remote.datasource;

import com.example.studentfood.data.remote.api.OverPassApiService;
import com.example.studentfood.data.remote.dto.OverpassResponse;

import retrofit2.Call;
import retrofit2.Callback;

/**
 * RemoteDataSource for Place module (OSM / Overpass API)
 */
public class PlaceRemoteDataSource {

    private final OverPassApiService apiService;

    public PlaceRemoteDataSource(OverPassApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Fetch POIs from Overpass API
     */
    public Call<OverpassResponse> fetchPois(String query) {
        return apiService.getPoisByQuery(query);
    }
}
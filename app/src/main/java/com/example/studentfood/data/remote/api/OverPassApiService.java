package com.example.studentfood.data.remote.api;

import com.example.studentfood.data.remote.dto.OverpassResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Overpass API Service (OSM - Place module)
 * Used for fetching POIs from OpenStreetMap via Overpass API
 */
public interface OverPassApiService {

    /**
     * Query POIs from Overpass API
     *
     * @param query Overpass QL query string
     * @return raw DTO response from OSM
     */
    @FormUrlEncoded
    @POST("api/interpreter")
    Call<OverpassResponse> getPoisByQuery(
            @Field("data") String query
    );
}
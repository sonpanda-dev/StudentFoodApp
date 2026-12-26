package com.example.studentfood.di;

import android.content.Context;

import com.example.studentfood.core.location.GeocodingHelper;
import com.example.studentfood.data.local.LocationDataSource;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {

    @Provides
    @Singleton
    public static Gson provideGson() {
        return new GsonBuilder().create();
    }

    @Provides
    @Singleton
    public static LocationDataSource provideLocationDataSource(@ApplicationContext Context context) {
        return new LocationDataSource(context);
    }

    @Provides
    @Singleton
    public static GeocodingHelper provideGeocodingHelper(@ApplicationContext Context context) {
        return new GeocodingHelper(context);
    }
}

package com.example.studentfood.di;

import com.example.studentfood.data.remote.datasource.R2StorageDataSource;
import com.example.studentfood.domain.service.VideoStorageService;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class VideoStorageModule {

    @Binds
    @Singleton
    public abstract VideoStorageService bindVideoStorageService(R2StorageDataSource impl);
}

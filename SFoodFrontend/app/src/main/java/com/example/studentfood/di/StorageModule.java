package com.example.studentfood.di;

import com.example.studentfood.data.remote.datasource.BackendStorageDataSource;
import com.example.studentfood.data.remote.datasource.StorageDataSource;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class StorageModule {

    // Ảnh (avatar, quán ăn, menu, bài viết) -> Upload qua Backend lên Cloudinary
    @Binds
    @Singleton
    public abstract StorageDataSource bindStorageDataSource(BackendStorageDataSource impl);
}

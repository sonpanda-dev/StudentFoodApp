package com.example.studentfood.di;

import com.example.studentfood.data.repository.auth.AuthRepositoryImpl;
import com.example.studentfood.domain.repository.auth.AuthRepository;
import com.google.firebase.auth.FirebaseAuth;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class AuthModule {

    // PROVIDES FIREBASE
    @Provides
    @Singleton
    public static FirebaseAuth provideFirebaseAuth() {
        return FirebaseAuth.getInstance();
    }

    // BINDS REPOSITORY (Interface -> Implementation)
    @Binds
    @Singleton
    public abstract AuthRepository bindAuthRepository(AuthRepositoryImpl authRepositoryImpl);
}

package com.example.studentfood.data.repository.user;

import com.example.studentfood.core.common.AppSchedulers;
import com.example.studentfood.data.remote.datasource.StudentRemoteDataSource;
import com.example.studentfood.domain.model.user.StudentProfile;
import com.example.studentfood.domain.repository.user.StudentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class StudentRepositoryImpl implements StudentRepository {

    private final StudentRemoteDataSource remoteDataSource;
    private final Map<String, StudentProfile> studentCache = new ConcurrentHashMap<>();

    @Inject
    public StudentRepositoryImpl(StudentRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    // ============================================================
    // PROFILE READ
    // ============================================================

    @Override
    public Single<StudentProfile> getStudentProfile(String userId) {
        return remoteDataSource.getStudentProfile(userId)
                .doOnSuccess(profile -> {
                    if (profile != null && profile.userId != null) {
                        studentCache.put(profile.userId, profile);
                    }
                })
                .onErrorResumeNext(e -> {
                    StudentProfile cached = userId != null ? studentCache.get(userId) : null;
                    if (cached != null) {
                        return Single.just(cached);
                    }
                    return Single.error(e);
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<StudentProfile>> getLeaderboard(int limit) {
        return remoteDataSource.getLeaderboard(limit)
                .doOnSuccess(list -> {
                    if (list != null) {
                        for (StudentProfile p : list) {
                            if (p != null && p.userId != null) {
                                studentCache.put(p.userId, p);
                            }
                        }
                    }
                })
                .onErrorReturn(e -> {
                    List<StudentProfile> list = new ArrayList<>(studentCache.values());
                    list.sort((s1, s2) -> Integer.compare(s2.rewardPoints, s1.rewardPoints));
                    if (list.size() > limit) {
                        return list.subList(0, limit);
                    }
                    return list;
                })
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Single<List<StudentProfile>> getByUniversity(String university) {
        return Single.fromCallable(() -> {
            List<StudentProfile> result = new ArrayList<>();
            if (university == null) {
                return result;
            }
            for (StudentProfile profile : studentCache.values()) {
                if (profile != null && university.equalsIgnoreCase(profile.university)) {
                    result.add(profile);
                }
            }
            return result;
        }).subscribeOn(AppSchedulers.io());
    }

    // ============================================================
    // REWARD POINTS
    // ============================================================

    @Override
    public Completable addPoints(String userId, int points) {
        return remoteDataSource.updatePoints(userId, points)
                .doOnComplete(() -> {
                    if (userId != null) {
                        StudentProfile cached = studentCache.get(userId);
                        if (cached != null) {
                            cached.rewardPoints += points;
                        }
                    }
                })
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable subtractPoints(String userId, int points) {
        return remoteDataSource.updatePoints(userId, -points)
                .doOnComplete(() -> {
                    if (userId != null) {
                        StudentProfile cached = studentCache.get(userId);
                        if (cached != null) {
                            cached.rewardPoints = Math.max(0, cached.rewardPoints - points);
                        }
                    }
                })
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable updatePoints(String userId, int points) {
        return remoteDataSource.updatePoints(userId, points)
                .doOnComplete(() -> {
                    if (userId != null) {
                        StudentProfile cached = studentCache.get(userId);
                        if (cached != null) {
                            cached.rewardPoints = points;
                        }
                    }
                })
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    // ============================================================
    // UPDATE PROFILE
    // ============================================================

    @Override
    public Completable updateUniversity(String userId, String university) {
        return remoteDataSource.updateUniversity(userId, university)
                .doOnComplete(() -> {
                    if (userId != null) {
                        StudentProfile cached = studentCache.get(userId);
                        if (cached != null) {
                            cached.university = university;
                        }
                    }
                })
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }

    @Override
    public Completable updateProfile(StudentProfile studentProfile) {
        if (studentProfile == null) {
            return Completable.complete();
        }
        return remoteDataSource.updateProfile(studentProfile)
                .doOnComplete(() -> {
                    if (studentProfile.userId != null) {
                        studentCache.put(studentProfile.userId, studentProfile);
                    }
                })
                .onErrorComplete()
                .subscribeOn(AppSchedulers.io());
    }
}

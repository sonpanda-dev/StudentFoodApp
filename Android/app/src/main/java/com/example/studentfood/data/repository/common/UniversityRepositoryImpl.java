package com.example.studentfood.data.repository.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.studentfood.data.remote.datasource.UniversityRemoteDataSource;
import com.example.studentfood.domain.model.user.University;
import com.example.studentfood.domain.repository.common.UniversityRepository;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

@Singleton
public class UniversityRepositoryImpl implements UniversityRepository {

    private static final String TAG = "UniversityRepositoryImpl";
    private static final String PREFS_NAME = "university_cache";
    private static final String KEY_CACHED_UNIVERSITIES = "cached_universities";
    private static final String KEY_CACHE_TIMESTAMP = "cache_timestamp";
    private static final long CACHE_DURATION_MS = 24 * 60 * 60 * 1000L; // 24 hours

    private final UniversityRemoteDataSource remoteDataSource;
    private final SharedPreferences preferences;
    private List<University> cachedUniversities;

    @Inject
    public UniversityRepositoryImpl(UniversityRemoteDataSource remoteDataSource, @ApplicationContext Context context) {
        this.remoteDataSource = remoteDataSource;
        this.preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.cachedUniversities = new ArrayList<>();
        loadFromPrefs();
    }

    @Override
    public Single<List<University>> getAllActiveUniversities() {
        // Kiểm tra cache còn hiệu lực không và không rỗng
        if (isCacheValid() && !cachedUniversities.isEmpty()) {
            return Single.just(cachedUniversities);
        }

        // Tải từ Backend REST API; nếu lỗi mạng thì dùng cache cũ (nếu có)
        return remoteDataSource.getAllActiveUniversities()
                .map(universities -> {
                    if (universities == null || universities.isEmpty()) {
                        throw new Exception("Không có dữ liệu trường trên Backend");
                    }
                    cachedUniversities = universities;
                    saveToPrefs(universities);
                    return universities;
                })
                .onErrorResumeNext(throwable -> {
                    if (cachedUniversities != null && !cachedUniversities.isEmpty()) {
                        Log.w(TAG, "Lỗi tải trường từ Backend (" + throwable.getMessage() + "), dùng tạm cache đã lưu");
                        return Single.just(cachedUniversities);
                    }
                    return Single.error(throwable);
                });
    }

    @Override
    public Single<List<University>> searchUniversities(String query) {
        // Ưu tiên tìm kiếm trong cache trước
        if (!cachedUniversities.isEmpty()) {
            return Single.just(searchInCache(query));
        }

        // Nếu cache rỗng, tải từ Backend rồi tìm kiếm
        return getAllActiveUniversities()
                .map(universities -> searchInCache(query));
    }

    @Override
    public Single<University> getUniversityById(String universityId) {
        if (universityId == null || universityId.trim().isEmpty()) {
            return Single.error(new IllegalArgumentException("University ID không được để trống"));
        }
        String target = universityId.trim();

        // Tìm trong cache trước (theo ID trước, rồi theo ShortName)
        for (University university : cachedUniversities) {
            if (university.id != null && university.id.equalsIgnoreCase(target)) {
                return Single.just(university);
            }
        }
        for (University university : cachedUniversities) {
            if (university.shortName != null && university.shortName.equalsIgnoreCase(target)) {
                return Single.just(university);
            }
        }

        // Nếu không có trong cache, tải từ Remote API
        return remoteDataSource.getUniversityById(target)
                .onErrorResumeNext(err -> getUniversityByShortName(target))
                .doOnSuccess(university -> {
                    // Thêm vào cache
                    if (university != null && !cachedUniversities.contains(university)) {
                        cachedUniversities.add(university);
                        saveToPrefs(cachedUniversities);
                    }
                });
    }

    @Override
    public Single<University> getUniversityByShortName(String shortName) {
        // Tìm trong cache trước
        for (University university : cachedUniversities) {
            if (university.shortName != null &&
                university.shortName.equalsIgnoreCase(shortName)) {
                return Single.just(university);
            }
        }

        // Tải danh sách và tìm kiếm
        return getAllActiveUniversities()
                .map(list -> {
                    for (University u : list) {
                        if (u.shortName != null && u.shortName.equalsIgnoreCase(shortName)) {
                            return u;
                        }
                    }
                    throw new Exception("Không tìm thấy trường: " + shortName);
                });
    }

    @Override
    public Single<Integer> incrementUniversityCounter(String universityId, String prefix) {
        return Single.just((int) (System.currentTimeMillis() % 1000));
    }

    @Override
    public Single<Boolean> isUsernameTaken(String username) {
        return Single.just(false);
    }

    @Override
    public Completable cacheUniversities(List<University> universities) {
        return Completable.fromAction(() -> {
            cachedUniversities = universities;
            saveToPrefs(universities);
        });
    }

    @Override
    public Single<List<University>> getCachedUniversities() {
        if (cachedUniversities.isEmpty()) {
            return Single.error(new Exception("Cache rỗng"));
        }
        return Single.just(cachedUniversities);
    }

    // ================== PRIVATE METHODS ==================

    private List<University> searchInCache(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(cachedUniversities);
        }

        List<University> results = new ArrayList<>();
        for (University university : cachedUniversities) {
            if (university.matchesSearch(query)) {
                results.add(university);
            }
        }
        return results;
    }

    private boolean isCacheValid() {
        long cacheTime = preferences.getLong(KEY_CACHE_TIMESTAMP, 0);
        long now = System.currentTimeMillis();
        boolean notExpired = (now - cacheTime) < CACHE_DURATION_MS;
        if (!notExpired || cachedUniversities == null || cachedUniversities.isEmpty()) {
            return false;
        }
        for (University u : cachedUniversities) {
            if (u != null && u.id != null && !u.id.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void saveToPrefs(List<University> universities) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (University university : universities) {
                JSONObject json = universityToJson(university);
                jsonArray.put(json);
            }

            SharedPreferences.Editor editor = preferences.edit();
            editor.putString(KEY_CACHED_UNIVERSITIES, jsonArray.toString());
            editor.putLong(KEY_CACHE_TIMESTAMP, System.currentTimeMillis());
            editor.apply();

            Log.d(TAG, "Đã cache " + universities.size() + " trường đại học");
        } catch (JSONException e) {
            Log.e(TAG, "Lỗi lưu cache: " + e.getMessage());
        }
    }

    private void loadFromPrefs() {
        try {
            String jsonString = preferences.getString(KEY_CACHED_UNIVERSITIES, null);
            if (jsonString != null && !jsonString.isEmpty()) {
                JSONArray jsonArray = new JSONArray(jsonString);
                cachedUniversities = new ArrayList<>();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject json = jsonArray.getJSONObject(i);
                    University university = jsonToUniversity(json);
                    if (university != null) {
                        cachedUniversities.add(university);
                    }
                }
                Log.d(TAG, "Đã load " + cachedUniversities.size() + " trường từ cache");
            }
        } catch (JSONException e) {
            Log.e(TAG, "Lỗi load cache: " + e.getMessage());
            cachedUniversities = new ArrayList<>();
        }
    }

    private JSONObject universityToJson(University university) throws JSONException {
        JSONObject json = new JSONObject();
        if (university.id != null && !university.id.trim().isEmpty()) {
            json.put("id", university.id.trim());
        }
        json.put("name", university.name);
        json.put("shortName", university.shortName);
        json.put("province", university.province);
        json.put("logoUrl", university.logoUrl);
        if (university.latitude != null) {
            json.put("latitude", university.latitude);
        }
        if (university.longitude != null) {
            json.put("longitude", university.longitude);
        }
        if (university.address != null) {
            json.put("address", university.address);
        }
        if (university.website != null) {
            json.put("website", university.website);
        }
        json.put("active", university.isActive());

        JSONArray aliasesArray = new JSONArray();
        if (university.aliases != null) {
            for (String alias : university.aliases) {
                aliasesArray.put(alias);
            }
        }
        json.put("aliases", aliasesArray);

        JSONArray keywordsArray = new JSONArray();
        if (university.searchKeywords != null) {
            for (String keyword : university.searchKeywords) {
                keywordsArray.put(keyword);
            }
        }
        json.put("searchKeywords", keywordsArray);

        return json;
    }

    private University jsonToUniversity(JSONObject json) throws JSONException {
        University university = new University();
        String id = json.optString("id");
        if (id != null && !id.trim().isEmpty() && !"null".equalsIgnoreCase(id)) {
            university.id = id.trim();
        }
        university.name = json.optString("name");
        university.shortName = json.optString("shortName");
        university.province = json.optString("province");
        university.logoUrl = json.optString("logoUrl");
        if (json.has("latitude") && !json.isNull("latitude")) {
            university.latitude = json.optDouble("latitude");
        }
        if (json.has("longitude") && !json.isNull("longitude")) {
            university.longitude = json.optDouble("longitude");
        }
        if (json.has("address") && !json.isNull("address")) {
            university.address = json.optString("address");
        }
        if (json.has("website") && !json.isNull("website")) {
            university.website = json.optString("website");
        }
        university.setActive(json.optBoolean("active", true));

        JSONArray aliasesArray = json.optJSONArray("aliases");
        if (aliasesArray != null) {
            List<String> aliases = new ArrayList<>();
            for (int i = 0; i < aliasesArray.length(); i++) {
                aliases.add(aliasesArray.getString(i));
            }
            university.setAliases(aliases);
        }

        JSONArray keywordsArray = json.optJSONArray("searchKeywords");
        if (keywordsArray != null) {
            List<String> keywords = new ArrayList<>();
            for (int i = 0; i < keywordsArray.length(); i++) {
                keywords.add(keywordsArray.getString(i));
            }
            university.setSearchKeywords(keywords);
        }

        return university;
    }
}

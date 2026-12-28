package com.example.studentfood.di;

import com.example.studentfood.BuildConfig;
import com.example.studentfood.core.common.Constants;
import com.example.studentfood.core.network.AuthInterceptor;
import com.example.studentfood.core.network.TokenAuthenticator;
import com.example.studentfood.data.remote.api.AdminApiService;
import com.example.studentfood.data.remote.api.AiBackendApiService;
import com.example.studentfood.data.remote.api.AuthApiService;
import com.example.studentfood.data.remote.api.BannerApiService;
import com.example.studentfood.data.remote.api.CategoryApiService;
import com.example.studentfood.data.remote.api.ChatApiService;
import com.example.studentfood.data.remote.api.CheckInApiService;
import com.example.studentfood.data.remote.api.CommunityApiService;
import com.example.studentfood.data.remote.api.CompareApiService;
import com.example.studentfood.data.remote.api.FavoriteApiService;
import com.example.studentfood.data.remote.api.FollowApiService;
import com.example.studentfood.data.remote.api.FoodBuddyApiService;
import com.example.studentfood.data.remote.api.FriendApiService;
import com.example.studentfood.data.remote.api.InteractionApiService;
import com.example.studentfood.data.remote.api.LeaderboardApiService;
import com.example.studentfood.data.remote.api.LocationBackendApiService;
import com.example.studentfood.data.remote.api.MediaApiService;
import com.example.studentfood.data.remote.api.MenuApiService;
import com.example.studentfood.data.remote.api.NotificationApiService;
import com.example.studentfood.data.remote.api.OwnerApiService;
import com.example.studentfood.data.remote.api.PlaceClaimApiService;
import com.example.studentfood.data.remote.api.PlaceContributionApiService;
import com.example.studentfood.data.remote.api.PlaceEditSuggestionApiService;
import com.example.studentfood.data.remote.api.PlaceHighlightApiService;
import com.example.studentfood.data.remote.api.PlaceSuggestionApiService;
import com.example.studentfood.data.remote.api.PromotionApiService;
import com.example.studentfood.data.remote.api.ReportApiService;
import com.example.studentfood.data.remote.api.RestaurantApiService;
import com.example.studentfood.data.remote.api.ReviewApiService;
import com.example.studentfood.data.remote.api.SearchHistoryApiService;
import com.example.studentfood.data.remote.api.StudentApiService;
import com.example.studentfood.data.remote.api.TagApiService;
import com.example.studentfood.data.remote.api.TrendingApiService;
import com.example.studentfood.data.remote.api.UniversityApiService;
import com.example.studentfood.data.remote.api.UserApiService;
import com.example.studentfood.data.remote.api.WeatherApiService;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.inject.Named;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Module cung cấp toàn bộ tầng network cho ứng dụng StudentFood.
 */
@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    @Provides
    @Singleton
    public HttpLoggingInterceptor provideLoggingInterceptor() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            logging.setLevel(HttpLoggingInterceptor.Level.NONE);
        }
        return logging;
    }

    @Provides
    @Singleton
    public OkHttpClient provideOkHttpClient(HttpLoggingInterceptor loggingInterceptor) {
        return new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .build();
    }

    // =========================================================================
    // StudentFOOD SPRING BOOT BACKEND CLIENT & SERVICES
    // =========================================================================

    @Provides
    @Singleton
    @Named("Studentfood")
    public OkHttpClient provideStudentFoodOkHttpClient(
            HttpLoggingInterceptor loggingInterceptor,
            AuthInterceptor authInterceptor,
            TokenAuthenticator tokenAuthenticator
    ) {
        final AtomicReference<String> activeHost = new AtomicReference<>();
        final boolean emulator = isEmulator();
        final String[] fallbackCandidates = emulator
                ? new String[]{"10.0.2.2", "127.0.0.1"}
                : new String[]{"127.0.0.1", "192.168.0.101", "192.168.0.102", "192.168.1.226"};

        return new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(chain -> executeWithHostFallback(
                        chain, activeHost, fallbackCandidates
                ))
                .addInterceptor(authInterceptor)
                .authenticator(tokenAuthenticator)
                .addInterceptor(loggingInterceptor)
                .build();
    }

    private static okhttp3.Response executeWithHostFallback(
            okhttp3.Interceptor.Chain chain,
            AtomicReference<String> activeHost,
            String[] candidates
    ) throws IOException {
        okhttp3.Request originalRequest = chain.request();
        String originalHost = originalRequest.url().host();
        if (!isLocalDevHost(originalHost)) {
            return chain.proceed(originalRequest);
        }

        String cachedHost = activeHost.get();
        String initialHost = cachedHost != null ? cachedHost : originalHost;
        okhttp3.Request initialRequest = replaceHost(originalRequest, initialHost);

        try {
            okhttp3.Response response = chain.proceed(initialRequest);
            activeHost.compareAndSet(null, initialHost);
            return response;
        } catch (IOException originalException) {
            if (initialRequest.body() != null && initialRequest.body().isOneShot()) {
                throw originalException;
            }
            activeHost.compareAndSet(initialHost, null);

            for (String candidateHost : candidates) {
                if (candidateHost.equals(initialHost)) {
                    continue;
                }
                try {
                    okhttp3.Request candidateReq = replaceHost(originalRequest, candidateHost);
                    okhttp3.Response response = chain.proceed(candidateReq);
                    activeHost.set(candidateHost);
                    return response;
                } catch (IOException ignored) {
                    // Thử host tiếp theo trong danh sách fallback
                }
            }
            throw originalException;
        }
    }

    private static okhttp3.Request replaceHost(okhttp3.Request request, String targetHost) {
        if (targetHost.equals(request.url().host())) {
            return request;
        }
        okhttp3.HttpUrl updatedUrl = request.url().newBuilder().host(targetHost).build();
        return request.newBuilder().url(updatedUrl).build();
    }

    private static boolean isLocalDevHost(String host) {
        return "127.0.0.1".equals(host)
                || "localhost".equalsIgnoreCase(host)
                || "10.0.2.2".equals(host)
                || (host != null && host.startsWith("192.168."));
    }

    private static boolean isEmulator() {
        return android.os.Build.FINGERPRINT.startsWith("generic")
                || android.os.Build.MODEL.contains("google_sdk")
                || android.os.Build.MODEL.contains("Emulator")
                || android.os.Build.HARDWARE.contains("goldfish")
                || android.os.Build.HARDWARE.contains("ranchu");
    }

    @Provides
    @Singleton
    @Named("Studentfood")
    public Retrofit provideStudentFoodRetrofit(@Named("Studentfood") OkHttpClient okHttpClient) {
        return new Retrofit.Builder()
                .baseUrl(Constants.BACKEND_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
    }

    @Provides
    @Singleton
    public AuthApiService provideAuthApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(AuthApiService.class);
    }

    @Provides
    @Singleton
    public RestaurantApiService provideRestaurantApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(RestaurantApiService.class);
    }

    @Provides
    @Singleton
    public ReviewApiService provideReviewApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(ReviewApiService.class);
    }

    @Provides
    @Singleton
    public NotificationApiService provideNotificationApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(NotificationApiService.class);
    }

    @Provides
    @Singleton
    public UniversityApiService provideUniversityApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(UniversityApiService.class);
    }

    @Provides
    @Singleton
    public UserApiService provideUserApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(UserApiService.class);
    }

    @Provides
    @Singleton
    public CategoryApiService provideCategoryApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(CategoryApiService.class);
    }

    @Provides
    @Singleton
    public MenuApiService provideMenuApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(MenuApiService.class);
    }

    @Provides
    @Singleton
    public PromotionApiService providePromotionApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PromotionApiService.class);
    }

    @Provides
    @Singleton
    public CommunityApiService provideCommunityApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(CommunityApiService.class);
    }

    @Provides
    @Singleton
    public FoodBuddyApiService provideFoodBuddyApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(FoodBuddyApiService.class);
    }

    @Provides
    @Singleton
    public ChatApiService provideChatApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(ChatApiService.class);
    }

    @Provides
    @Singleton
    public LeaderboardApiService provideLeaderboardApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(LeaderboardApiService.class);
    }

    @Provides
    @Singleton
    public AiBackendApiService provideAiBackendApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(AiBackendApiService.class);
    }

    @Provides
    @Singleton
    public LocationBackendApiService provideLocationBackendApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(LocationBackendApiService.class);
    }

    @Provides
    @Singleton
    public PlaceClaimApiService providePlaceClaimApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PlaceClaimApiService.class);
    }

    @Provides
    @Singleton
    public PlaceContributionApiService providePlaceContributionApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PlaceContributionApiService.class);
    }

    @Provides
    @Singleton
    public PlaceSuggestionApiService providePlaceSuggestionApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PlaceSuggestionApiService.class);
    }

    @Provides
    @Singleton
    public ReportApiService provideReportApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(ReportApiService.class);
    }

    @Provides
    @Singleton
    public OwnerApiService provideOwnerApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(OwnerApiService.class);
    }

    @Provides
    @Singleton
    public AdminApiService provideAdminApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(AdminApiService.class);
    }

    @Provides
    @Singleton
    public WeatherApiService provideWeatherApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(WeatherApiService.class);
    }

    @Provides
    @Singleton
    public MediaApiService provideMediaApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(MediaApiService.class);
    }

    @Provides
    @Singleton
    public PlaceHighlightApiService providePlaceHighlightApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PlaceHighlightApiService.class);
    }

    @Provides
    @Singleton
    public CheckInApiService provideCheckInApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(CheckInApiService.class);
    }

    @Provides
    @Singleton
    public FollowApiService provideFollowApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(FollowApiService.class);
    }

    @Provides
    @Singleton
    public StudentApiService provideStudentApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(StudentApiService.class);
    }

    @Provides
    @Singleton
    public InteractionApiService provideInteractionApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(InteractionApiService.class);
    }

    @Provides
    @Singleton
    public BannerApiService provideBannerApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(BannerApiService.class);
    }

    @Provides
    @Singleton
    public TagApiService provideTagApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(TagApiService.class);
    }

    @Provides
    @Singleton
    public FavoriteApiService provideFavoriteApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(FavoriteApiService.class);
    }

    @Provides
    @Singleton
    public FriendApiService provideFriendApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(FriendApiService.class);
    }

    @Provides
    @Singleton
    public SearchHistoryApiService provideSearchHistoryApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(SearchHistoryApiService.class);
    }

    @Provides
    @Singleton
    public PlaceEditSuggestionApiService providePlaceEditSuggestionApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(PlaceEditSuggestionApiService.class);
    }

    @Provides
    @Singleton
    public TrendingApiService provideTrendingApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(TrendingApiService.class);
    }

    @Provides
    @Singleton
    public CompareApiService provideCompareApiService(@Named("Studentfood") Retrofit retrofit) {
        return retrofit.create(CompareApiService.class);
    }
}
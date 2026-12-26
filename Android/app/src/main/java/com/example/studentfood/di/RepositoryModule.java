package com.example.studentfood.di;

import com.example.studentfood.data.repository.admin.AdminDashboardRepositoryImpl;
import com.example.studentfood.data.repository.auth.SessionRepositoryImpl;
import com.example.studentfood.data.repository.chat.ChatRepositoryImpl;
import com.example.studentfood.data.repository.common.AppStateRepositoryImpl;
import com.example.studentfood.data.repository.common.BannerRepositoryImpl;
import com.example.studentfood.data.repository.common.CategoryRepositoryImpl;
import com.example.studentfood.data.repository.common.FavoriteRepositoryImpl;
import com.example.studentfood.data.repository.common.GeminiRepositoryImpl;
import com.example.studentfood.data.repository.common.ImageRepositoryImpl;
import com.example.studentfood.data.repository.common.LocationHistoryRepositoryImpl;
import com.example.studentfood.data.repository.common.LocationRepositoryImpl;
import com.example.studentfood.data.repository.common.NotificationRepositoryImpl;
import com.example.studentfood.data.repository.common.PromotionRepositoryImpl;
import com.example.studentfood.data.repository.common.SearchHistoryRepositoryImpl;
import com.example.studentfood.data.repository.common.TrendingRepositoryImpl;
import com.example.studentfood.data.repository.common.UniversityRepositoryImpl;
import com.example.studentfood.data.repository.common.WeatherRepositoryImpl;
import com.example.studentfood.data.repository.community.CommentRepositoryImpl;
import com.example.studentfood.data.repository.community.CommunityGroupRepositoryImpl;
import com.example.studentfood.data.repository.community.FoodieSquadRepositoryImpl;
import com.example.studentfood.data.repository.community.PostRepositoryImpl;
import com.example.studentfood.data.repository.menu.MenuItemRepositoryImpl;
import com.example.studentfood.data.repository.place.CheckInRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceClaimRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceContributionRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceDetailRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceHighlightRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceReportRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceRepositoryImpl;
import com.example.studentfood.data.repository.place.PlaceSuggestionRepositoryImpl;
import com.example.studentfood.data.repository.review.ReviewRepositoryImpl;
import com.example.studentfood.data.repository.user.FollowRepositoryImpl;
import com.example.studentfood.data.repository.user.FriendRepositoryImpl;
import com.example.studentfood.data.repository.user.OwnerRepositoryImpl;
import com.example.studentfood.data.repository.user.StudentRepositoryImpl;
import com.example.studentfood.data.repository.user.UserEventsRepositoryImpl;
import com.example.studentfood.data.repository.user.UserRepositoryImpl;
import com.example.studentfood.domain.repository.admin.AdminDashboardRepository;
import com.example.studentfood.domain.repository.auth.SessionRepository;
import com.example.studentfood.domain.repository.chat.ChatRepository;
import com.example.studentfood.domain.repository.common.AppStateRepository;
import com.example.studentfood.domain.repository.common.BannerRepository;
import com.example.studentfood.domain.repository.common.CategoryRepository;
import com.example.studentfood.domain.repository.common.FavoriteRepository;
import com.example.studentfood.domain.repository.common.GeminiRepository;
import com.example.studentfood.domain.repository.common.ImageRepository;
import com.example.studentfood.domain.repository.common.LocationHistoryRepository;
import com.example.studentfood.domain.repository.common.LocationRepository;
import com.example.studentfood.domain.repository.common.NotificationRepository;
import com.example.studentfood.domain.repository.common.PromotionRepository;
import com.example.studentfood.domain.repository.common.SearchHistoryRepository;
import com.example.studentfood.domain.repository.common.TrendingRepository;
import com.example.studentfood.domain.repository.common.UniversityRepository;
import com.example.studentfood.domain.repository.common.WeatherRepository;
import com.example.studentfood.domain.repository.community.CommentRepository;
import com.example.studentfood.domain.repository.community.CommunityGroupRepository;
import com.example.studentfood.domain.repository.community.FoodieSquadRepository;
import com.example.studentfood.domain.repository.community.PostRepository;
import com.example.studentfood.domain.repository.menu.MenuItemRepository;
import com.example.studentfood.domain.repository.place.CheckInRepository;
import com.example.studentfood.domain.repository.place.PlaceClaimRepository;
import com.example.studentfood.domain.repository.place.PlaceContributionRepository;
import com.example.studentfood.domain.repository.place.PlaceDetailRepository;
import com.example.studentfood.domain.repository.place.PlaceHighlightRepository;
import com.example.studentfood.domain.repository.place.PlaceReportRepository;
import com.example.studentfood.domain.repository.place.PlaceRepository;
import com.example.studentfood.domain.repository.place.PlaceSuggestionRepository;
import com.example.studentfood.domain.repository.review.ReviewRepository;
import com.example.studentfood.domain.repository.user.FollowRepository;
import com.example.studentfood.domain.repository.user.FriendRepository;
import com.example.studentfood.domain.repository.user.OwnerRepository;
import com.example.studentfood.domain.repository.user.StudentRepository;
import com.example.studentfood.domain.repository.user.UserEventsRepository;
import com.example.studentfood.domain.repository.user.UserRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {

    @Binds
    @Singleton
    public abstract AppStateRepository bindAppStateRepository(AppStateRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract UserRepository bindUserRepository(UserRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract GeminiRepository bindGeminiRepository(GeminiRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract UserEventsRepository bindUserEventsRepository(UserEventsRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceReportRepository bindPlaceReportRepository(PlaceReportRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceSuggestionRepository bindPlaceSuggestionRepository(PlaceSuggestionRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract NotificationRepository bindNotificationRepository(NotificationRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract AdminDashboardRepository bindAdminDashboardRepository(AdminDashboardRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract CategoryRepository bindCategoryRepository(CategoryRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract ChatRepository bindChatRepository(ChatRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract CheckInRepository bindCheckInRepository(CheckInRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract CommentRepository bindCommentRepository(CommentRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract CommunityGroupRepository bindCommunityGroupRepository(CommunityGroupRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract FavoriteRepository bindFavoriteRepository(FavoriteRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract FriendRepository bindFriendRepository(FriendRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract FoodieSquadRepository bindFoodieSquadRepository(FoodieSquadRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract FollowRepository bindFollowRepository(FollowRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract ImageRepository bindImageRepository(ImageRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract LocationHistoryRepository bindLocationHistoryRepository(LocationHistoryRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract LocationRepository bindLocationRepository(LocationRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract MenuItemRepository bindMenuItemRepository(MenuItemRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceRepository bindPlaceRepository(PlaceRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceContributionRepository bindPlaceContributionRepository(PlaceContributionRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract OwnerRepository bindOwnerRepository(OwnerRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceClaimRepository bindPlaceClaimRepository(PlaceClaimRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceDetailRepository bindPlaceDetailRepository(PlaceDetailRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PlaceHighlightRepository bindPlaceHighlightRepository(PlaceHighlightRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PostRepository bindPostRepository(PostRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract ReviewRepository bindReviewRepository(ReviewRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract SearchHistoryRepository bindSearchHistoryRepository(SearchHistoryRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract StudentRepository bindStudentRepository(StudentRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract SessionRepository bindSessionRepository(SessionRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract WeatherRepository bindWeatherRepository(WeatherRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract UniversityRepository bindUniversityRepository(UniversityRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PromotionRepository bindPromotionRepository(PromotionRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract BannerRepository bindBannerRepository(BannerRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract TrendingRepository bindTrendingRepository(TrendingRepositoryImpl implementation);
}
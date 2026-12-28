import { apiClient } from './client';
import type { ApiResponse, PageResponse, PlaceSuggestion } from '../types/api';
import type {
  AiChatResponse,
  AiHistoryEntry,
  AiPlaceRecommendation,
  BannerItem,
  CampusTerritoryResponse,
  CategoryItem,
  ChatMessage,
  ChatPreview,
  CheckInItem,
  CommentItem,
  CommunityPost,
  DishComparisonSummary,
  FavoriteRecord,
  FollowItem,
  FoodBuddyChatInfo,
  FoodBuddyInterestItem,
  FoodBuddyItem,
  FoodieMeetup,
  FoodieSquad,
  FriendItem,
  LeaderboardOverview,
  LeaderboardPlace,
  LeaderboardPost,
  LeaderboardReview,
  LeaderboardUniversity,
  LeaderboardUser,
  MapPlacePreview,
  MenuContributionItem,
  PlaceContributionItem,
  PlaceHighlightItem,
  PlaceReviewSummary,
  PointsSummary,
  PointTransaction,
  PopularCompareDish,
  PromotionItem,
  PublicUserDetail,
  RestaurantDetail,
  RestaurantSummary,
  ReviewItem,
  SearchHistoryRecord,
  SquadMember,
  StudentMenuResponse,
  StudentNotification,
  StudentReportItem,
  TagItem,
  TrendingDish,
  UniversityItem,
  WeatherData,
  WeatherRecommendationResponse,
} from '../types/student';

export const studentApi = {
  // ===== Auth & Account =====
  async checkEmail(email: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ email: string; isValidFormat: boolean; isExists: boolean }>
    >('/api/v1/auth/check-email', { email });
    return data.data;
  },

  async sendRegisterOtp(email: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ email: string; expiresInSeconds: number; resendAfterSeconds: number }>
    >('/api/v1/auth/register/send-otp', { email });
    return data.data;
  },

  async verifyOtp(email: string, otp: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ verificationToken: string; expiresInSeconds: number }>
    >('/api/v1/auth/verify-otp', { email, otp });
    return data.data;
  },

  async register(payload: {
    verificationToken: string;
    email: string;
    password: string;
    confirmPassword: string;
    fullName: string;
    username?: string;
    role: 'STUDENT' | 'OWNER';
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<Record<string, unknown>>>(
      '/api/v1/auth/register',
      payload
    );
    return data.data;
  },

  async forgotPassword(email: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ email: string; expiresInSeconds: number; resendAfterSeconds: number }>
    >('/api/v1/auth/forgot-password', { email });
    return data.data;
  },

  async resetPassword(payload: {
    email: string;
    otp: string;
    newPassword: string;
    confirmNewPassword: string;
  }) {
    await apiClient.post('/api/v1/auth/reset-password', payload);
  },

  async changePassword(payload: {
    oldPassword: string;
    newPassword: string;
    confirmNewPassword: string;
  }) {
    await apiClient.post('/api/v1/auth/change-password', payload);
  },

  async logoutAll() {
    const { data } = await apiClient.post<ApiResponse<{ revokedSessions: number }>>(
      '/api/v1/auth/logout-all'
    );
    return data.data;
  },

  // ===== Master Data =====
  async getUniversities(params?: { province?: string; keyword?: string }) {
    const { data } = await apiClient.get<ApiResponse<UniversityItem[]>>('/api/v1/universities', {
      params,
    });
    return data.data || [];
  },

  async getUniversity(id: string) {
    const { data } = await apiClient.get<ApiResponse<UniversityItem>>(`/api/v1/universities/${id}`);
    return data.data;
  },

  async getUniversityMemberCount(id: string) {
    const { data } = await apiClient.get<
      ApiResponse<{ universityId: string; memberCount: number }>
    >(`/api/v1/universities/${id}/member-count`);
    return data.data?.memberCount ?? 0;
  },

  async getCategories() {
    const { data } = await apiClient.get<ApiResponse<CategoryItem[]>>('/api/v1/categories');
    return data.data || [];
  },

  async getTags(params?: { type?: string; groupType?: string }) {
    const { data } = await apiClient.get<ApiResponse<TagItem[]>>('/api/v1/tags', { params });
    return data.data || [];
  },

  async getBanners(categoryId?: string) {
    const { data } = await apiClient.get<ApiResponse<BannerItem[]>>('/api/v1/banners', {
      params: categoryId ? { categoryId } : undefined,
    });
    return data.data || [];
  },

  // ===== Places & Discovery =====
  async searchPlaces(params: {
    q?: string;
    type?: string;
    minPrice?: number;
    maxPrice?: number;
    minRating?: number;
    universityId?: string;
    openNow?: boolean;
    amenity?: string;
    amenities?: string;
    latitude?: number;
    longitude?: number;
    radiusKm?: number;
    timeSlot?: string;
    mealNeed?: string;
    groupSize?: string;
    studentPreset?: string;
    sortBy?: string;
    page?: number;
    size?: number;
  }) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<RestaurantSummary>>>(
      '/api/v1/restaurants/search',
      { params }
    );
    return data.data;
  },

  async getNearbyPlaces(params: {
    latitude?: number;
    longitude?: number;
    radius?: number;
    type?: string;
    universityId?: string;
    minPrice?: number;
    maxPrice?: number;
    openNow?: boolean;
    sortBy?: string;
    page?: number;
    size?: number;
  }) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<RestaurantSummary>>>(
      '/api/v1/restaurants/nearby',
      { params }
    );
    return data.data;
  },

  async getMapPlacePreview(
    placeId: string,
    params?: { latitude?: number; longitude?: number }
  ) {
    const { data } = await apiClient.get<ApiResponse<MapPlacePreview>>(
      `/api/v1/restaurants/${placeId}/map-preview`,
      { params }
    );
    return data.data;
  },

  async getPlacesByUniversity(universityId: string, page = 0, size = 12, cuisine?: string) {
    const { data } = await apiClient.get<
      ApiResponse<{
        university: UniversityItem;
        restaurants: PageResponse<RestaurantSummary>;
      }>
    >(`/api/v1/restaurants/by-university/${universityId}`, {
      params: { page, size, ...(cuisine ? { cuisine } : {}) },
    });
    return data.data;
  },

  async getTrendingPlaces(limit = 10) {
    const { data } = await apiClient.get<ApiResponse<RestaurantSummary[]>>(
      '/api/v1/restaurants/trending',
      { params: { limit } }
    );
    return data.data || [];
  },

  async getRandomPlace(params?: {
    latitude?: number;
    longitude?: number;
    maxPrice?: number;
    universityId?: string;
    openNow?: boolean;
    type?: string;
  }) {
    const { data } = await apiClient.get<ApiResponse<RestaurantSummary>>(
      '/api/v1/restaurants/random',
      { params }
    );
    return data.data;
  },

  async getPlaceDetail(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<RestaurantDetail>>(
      `/api/v1/restaurants/${placeId}`
    );
    return data.data;
  },

  async toggleFavoritePlace(placeId: string, currentlyFavorited: boolean) {
    if (currentlyFavorited) {
      const { data } = await apiClient.delete<ApiResponse<{ placeId: string; isFavorited: boolean }>>(
        `/api/v1/restaurants/${placeId}/favorite`
      );
      return data.data;
    }
    const { data } = await apiClient.post<ApiResponse<{ placeId: string; isFavorited: boolean }>>(
      `/api/v1/restaurants/${placeId}/favorite`
    );
    return data.data;
  },

  async getFavoritePlaces(page = 0, size = 20) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<RestaurantSummary>>>(
      '/api/v1/restaurants/favorites',
      { params: { page, size } }
    );
    return data.data;
  },

  async reportLiveStatus(
    placeId: string,
    status: 'SELLING_NOW' | 'SOLD_OUT' | 'CLOSED_TODAY'
  ) {
    const { data } = await apiClient.post<
      ApiResponse<{
        placeId: string;
        liveStatus: string;
        liveStatusUpdatedAt?: string;
        liveStatusReporterName?: string;
        isOpenNow?: boolean;
        rewardPointsAdded?: number;
      }>
    >(`/api/v1/restaurants/${placeId}/live-status`, { status });
    return data.data;
  },

  async createStreetFood(payload: {
    name: string;
    latitude: number;
    longitude: number;
    spotType?: 'STREET_STALL' | 'MOBILE_CART';
    landmarkHint?: string;
    address?: string;
    timeSlots?: string[];
    openingHours?: string;
    minPrice?: number;
    maxPrice?: number;
    cuisine?: string;
    description?: string;
    photoUrl?: string;
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<RestaurantSummary>>(
      '/api/v1/restaurants/street-food',
      payload
    );
    return data.data;
  },

  async getPlaceTags(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<TagItem[]>>(`/api/v1/places/${placeId}/tags`);
    return data.data || [];
  },

  async votePlaceTag(placeId: string, tagId: string) {
    const { data } = await apiClient.post<ApiResponse<TagItem>>(
      `/api/v1/places/${placeId}/tags/${tagId}/vote`
    );
    return data.data;
  },

  // ===== Menu & Menu Contributions =====
  async getPlaceMenu(placeId: string, includeUnavailable = false) {
    const { data } = await apiClient.get<ApiResponse<StudentMenuResponse>>(
      `/api/v1/restaurants/${placeId}/menu`,
      { params: { includeUnavailable } }
    );
    return data.data;
  },

  async toggleRecommendMenuItem(itemId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{
        itemId: string;
        isRecommended: boolean;
        recommendCount: number;
        isSignature: boolean;
      }>
    >(`/api/v1/menu-items/${itemId}/recommend`);
    return data.data;
  },

  async contributeMenuItem(
    placeId: string,
    payload: {
      categoryName: string;
      dishName: string;
      price: number;
      description?: string;
      photoUrl?: string;
    }
  ) {
    const { data } = await apiClient.post<ApiResponse<MenuContributionItem>>(
      `/api/v1/restaurants/${placeId}/menu-contributions`,
      payload
    );
    return data.data;
  },

  // ===== Highlights, Contributions, Check-ins & Campus Territory =====
  async getPlaceHighlights(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<PlaceHighlightItem[]>>(
      `/api/v1/restaurants/${placeId}/highlights`
    );
    return data.data || [];
  },

  async getPlaceContributions(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<PlaceContributionItem[]>>(
      `/api/v1/restaurants/${placeId}/contributions`
    );
    return data.data || [];
  },

  async contributePlacePhoto(
    placeId: string,
    payload: { imageUrl: string; caption?: string; isCover?: boolean }
  ) {
    const { data } = await apiClient.post<ApiResponse<PlaceContributionItem>>(
      `/api/v1/restaurants/${placeId}/contributions`,
      payload
    );
    return data.data;
  },

  async checkInPlace(
    placeId: string,
    payload?: { note?: string; photoUrl?: string; placeName?: string; latitude?: number; longitude?: number }
  ) {
    const { data } = await apiClient.post<ApiResponse<CheckInItem>>(
      `/api/v1/restaurants/${placeId}/check-in`,
      payload || {}
    );
    return data.data;
  },

  async getUserCheckIns(userId: string) {
    const { data } = await apiClient.get<ApiResponse<CheckInItem[]>>(
      `/api/v1/check-ins/user/${userId}`
    );
    return data.data || [];
  },

  async getCampusTerritory(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<CampusTerritoryResponse>>(
      `/api/v1/restaurants/${placeId}/campus-territory`
    );
    return data.data;
  },

  // ===== Reviews & Comments =====
  async getPlaceReviews(
    placeId: string,
    params?: {
      rating?: number;
      sortBy?: string;
      verifiedOnly?: boolean;
      universityId?: string;
      withMedia?: boolean;
      withPrice?: boolean;
      page?: number;
      size?: number;
    }
  ) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<ReviewItem>>>(
      `/api/v1/restaurants/${placeId}/reviews`,
      { params }
    );
    return data.data;
  },

  async getPlaceReviewSummary(placeId: string) {
    const { data } = await apiClient.get<ApiResponse<PlaceReviewSummary>>(
      `/api/v1/restaurants/${placeId}/reviews/summary`
    );
    return data.data;
  },

  async getRecentReviews(limit = 15) {
    const { data } = await apiClient.get<ApiResponse<ReviewItem[]>>('/api/v1/reviews/recent', {
      params: { limit },
    });
    return data.data || [];
  },

  async createReview(
    placeId: string,
    payload: {
      rating: number;
      title?: string;
      content: string;
      tags?: string;
      mediaUrls?: string[];
      tasteRating?: number;
      portionRating?: number;
      hygieneRating?: number;
      priceRating?: number;
      spaceRating?: number;
      serviceRating?: number;
      spentAmount?: number;
      orderedItems?: string[];
      diningMode?: string;
      visitTimeSlot?: string;
      visitedAt?: string;
    }
  ) {
    const { data } = await apiClient.post<ApiResponse<ReviewItem & { rewardPointsAdded?: number }>>(
      `/api/v1/restaurants/${placeId}/reviews`,
      payload
    );
    return data.data;
  },

  async updateReview(
    reviewId: string,
    payload: {
      rating: number;
      title?: string;
      content: string;
      tags?: string;
      mediaUrls?: string[];
      tasteRating?: number;
      portionRating?: number;
      hygieneRating?: number;
      priceRating?: number;
      spaceRating?: number;
      serviceRating?: number;
      spentAmount?: number;
      orderedItems?: string[];
      diningMode?: string;
      visitTimeSlot?: string;
      visitedAt?: string;
    }
  ) {
    const { data } = await apiClient.put<ApiResponse<ReviewItem>>(
      `/api/v1/reviews/${reviewId}`,
      payload
    );
    return data.data;
  },

  async deleteReview(reviewId: string) {
    await apiClient.delete(`/api/v1/reviews/${reviewId}`);
  },

  async toggleLikeReview(reviewId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ reviewId: string; isLiked: boolean; likeCount: number }>
    >(`/api/v1/reviews/${reviewId}/like`);
    return data.data;
  },

  async toggleHelpfulReview(reviewId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ reviewId: string; isHelpful: boolean; helpfulCount: number }>
    >(`/api/v1/reviews/${reviewId}/helpful`);
    return data.data;
  },

  async toggleSaveReview(reviewId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ reviewId: string; isSaved: boolean; saveCount: number }>
    >(`/api/v1/reviews/${reviewId}/save`);
    return data.data;
  },

  async getReviewComments(reviewId: string) {
    const { data } = await apiClient.get<ApiResponse<CommentItem[]>>(
      `/api/v1/reviews/${reviewId}/comments`
    );
    return data.data || [];
  },

  async addReviewComment(
    reviewId: string,
    payload: { content: string; parentCommentId?: string; replyToUserId?: string }
  ) {
    const { data } = await apiClient.post<ApiResponse<CommentItem>>(
      `/api/v1/reviews/${reviewId}/comments`,
      payload
    );
    return data.data;
  },

  async deleteComment(commentId: string) {
    await apiClient.delete(`/api/v1/comments/${commentId}`);
  },

  // ===== Promotions / Deals =====
  async getPlacePromotions(placeId: string, activeOnly = true) {
    const { data } = await apiClient.get<ApiResponse<PromotionItem[]>>(
      `/api/v1/restaurants/${placeId}/promotions`,
      { params: { activeOnly } }
    );
    return data.data || [];
  },

  async getActivePromotions(params?: { universityId?: string; limit?: number }) {
    const { data } = await apiClient.get<ApiResponse<PromotionItem[]>>('/api/v1/promotions/active', {
      params,
    });
    return Array.isArray(data.data) ? data.data : [];
  },

  async createStudentPromotion(
    placeId: string,
    payload: {
      title: string;
      description?: string;
      dealTag?: string;
      conditionText?: string;
      promoCode?: string;
      discountType?: string;
      discountValue?: number;
      minOrderValue?: number;
      endDate?: string;
    }
  ) {
    const { data } = await apiClient.post<ApiResponse<PromotionItem>>(
      `/api/v1/restaurants/${placeId}/promotions`,
      payload
    );
    return data.data;
  },

  async toggleSavePromotion(promoId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ promoId: string; isSaved: boolean; saveCount: number }>
    >(`/api/v1/promotions/${promoId}/save`);
    return data.data;
  },

  async votePromotion(promoId: string, voteType: 'STILL_VALID' | 'EXPIRED') {
    const { data } = await apiClient.post<
      ApiResponse<{
        promoId: string;
        myVote: 'STILL_VALID' | 'EXPIRED' | null;
        confirmCount: number;
        reportExpiredCount: number;
        isActive: boolean;
      }>
    >(`/api/v1/promotions/${promoId}/vote`, { voteType });
    return data.data;
  },

  async getMyPromotions() {
    const { data } = await apiClient.get<ApiResponse<PromotionItem[]>>('/api/v1/promotions/my');
    return data.data || [];
  },

  // ===== Weather & AI Assistant =====
  async getCurrentWeather(latitude: number, longitude: number) {
    const { data } = await apiClient.get<ApiResponse<WeatherData>>('/api/v1/weather/current', {
      params: { latitude, longitude },
    });
    return data.data;
  },

  async getWeatherRecommend(latitude: number, longitude: number, limit = 8) {
    const { data } = await apiClient.get<ApiResponse<WeatherRecommendationResponse>>(
      '/api/v1/restaurants/weather-recommend',
      { params: { latitude, longitude, limit } }
    );
    return data.data;
  },

  async getAiPrompts() {
    const { data } = await apiClient.get<ApiResponse<string[]>>('/api/v1/ai/prompts');
    return data.data || [];
  },

  async getAiTopRecommendations(universityId?: string) {
    const { data } = await apiClient.get<ApiResponse<AiPlaceRecommendation[]>>(
      '/api/v1/ai/recommendations/top',
      { params: universityId ? { universityId } : undefined }
    );
    return data.data || [];
  },

  async getAiChatHistory(sessionId?: string) {
    const { data } = await apiClient.get<ApiResponse<AiHistoryEntry[]>>('/api/v1/ai/chat/history', {
      params: sessionId ? { sessionId } : undefined,
    });
    return data.data || [];
  },

  async sendAiChat(payload: {
    message: string;
    universityId?: string;
    sessionId?: string;
    budget?: number;
    conversationHistory?: Array<{ messageType: 'USER' | 'AI'; content: string }>;
  }) {
    const { data } = await apiClient.post<ApiResponse<AiChatResponse>>('/api/v1/ai/chat', payload);
    return data.data;
  },

  async clearAiChatHistory() {
    await apiClient.delete('/api/v1/ai/chat/history');
  },

  // ===== Trending & Leaderboards =====
  async getTrendingDishes(universityId?: string, limit = 12) {
    const { data } = await apiClient.get<ApiResponse<TrendingDish[]>>('/api/v1/trending/dishes', {
      params: { ...(universityId ? { universityId } : {}), limit },
    });
    return data.data || [];
  },

  async getLeaderboardOverview(limit = 5) {
    const { data } = await apiClient.get<ApiResponse<LeaderboardOverview>>('/api/v1/leaderboard', {
      params: { limit },
    });
    return data.data;
  },

  async getLeaderboardUsers(limit = 20) {
    const { data } = await apiClient.get<ApiResponse<LeaderboardUser[]>>('/api/v1/leaderboard/users', {
      params: { limit },
    });
    return data.data || [];
  },

  async getLeaderboardPlaces(limit = 20, universityId?: string) {
    const { data } = await apiClient.get<ApiResponse<LeaderboardPlace[]>>(
      '/api/v1/leaderboard/places',
      { params: { limit, ...(universityId ? { universityId } : {}) } }
    );
    return data.data || [];
  },

  async getLeaderboardReviews(limit = 20) {
    const { data } = await apiClient.get<ApiResponse<LeaderboardReview[]>>(
      '/api/v1/leaderboard/reviews',
      { params: { limit } }
    );
    return data.data || [];
  },

  async getLeaderboardPosts(limit = 20) {
    const { data } = await apiClient.get<ApiResponse<LeaderboardPost[]>>('/api/v1/leaderboard/posts', {
      params: { limit },
    });
    return data.data || [];
  },

  async getLeaderboardUniversities(limit = 20, mode: 'TOTAL' | 'PER_CAPITA' = 'TOTAL') {
    const { data } = await apiClient.get<ApiResponse<LeaderboardUniversity[]>>(
      '/api/v1/leaderboard/universities',
      { params: { limit, mode } }
    );
    return data.data || [];
  },

  // ===== Community Posts & Videos =====
  async getCommunityPosts(params?: {
    page?: number;
    size?: number;
    universityId?: string;
    placeId?: string;
    sortBy?: 'LATEST' | 'TRENDING';
  }) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<CommunityPost>>>(
      '/api/v1/community/posts',
      { params }
    );
    return data.data;
  },

  async getCommunityVideos(params?: { page?: number; size?: number; universityId?: string }) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<CommunityPost>>>(
      '/api/v1/community/videos',
      { params }
    );
    return data.data;
  },

  async getUserPosts(userId: string, page = 0, size = 12) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<CommunityPost>>>(
      `/api/v1/community/users/${userId}/posts`,
      { params: { page, size } }
    );
    return data.data;
  },

  async getSavedPosts(page = 0, size = 20) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<CommunityPost>>>(
      '/api/v1/community/posts/saved',
      { params: { page, size } }
    );
    return data.data;
  },

  async createPost(payload: {
    title?: string;
    content?: string;
    images?: string[];
    videoUrl?: string;
    placeId?: string;
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<CommunityPost>>(
      '/api/v1/community/posts',
      payload
    );
    return data.data;
  },

  async updatePost(
    postId: string,
    payload: {
      title?: string;
      content: string;
      images?: string[];
      placeId?: string;
      universityId?: string;
    }
  ) {
    const { data } = await apiClient.put<ApiResponse<CommunityPost>>(
      `/api/v1/community/posts/${postId}`,
      payload
    );
    return data.data;
  },

  async deletePost(postId: string) {
    await apiClient.delete(`/api/v1/community/posts/${postId}`);
  },

  async createVideoPost(payload: {
    title: string;
    content?: string;
    videoUrl: string;
    thumbnailUrl?: string;
    placeId?: string;
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<CommunityPost>>(
      '/api/v1/community/videos',
      payload
    );
    return data.data;
  },

  async toggleLikePost(postId: string) {
    const { data } = await apiClient.post<ApiResponse<{ isLiked?: boolean; likeCount?: number }>>(
      `/api/v1/community/posts/${postId}/like`
    );
    return data.data;
  },

  async toggleSavePost(postId: string) {
    const { data } = await apiClient.post<ApiResponse<{ isSaved?: boolean; saveCount?: number }>>(
      `/api/v1/community/posts/${postId}/save`
    );
    return data.data;
  },

  async sharePost(postId: string) {
    const { data } = await apiClient.post<ApiResponse<{ shareUrl?: string; shareCount?: number }>>(
      `/api/v1/community/posts/${postId}/share`
    );
    return data.data;
  },

  async getPostComments(postId: string) {
    const { data } = await apiClient.get<ApiResponse<CommentItem[]>>(
      `/api/v1/community/posts/${postId}/comments`
    );
    return data.data || [];
  },

  async addPostComment(
    postId: string,
    payload: { content: string; parentCommentId?: string; replyToUserId?: string }
  ) {
    const { data } = await apiClient.post<ApiResponse<CommentItem>>(
      `/api/v1/community/posts/${postId}/comments`,
      payload
    );
    return data.data;
  },

  // ===== Food Buddy & Foodie Squads =====
  async getFoodBuddies(params?: {
    page?: number;
    size?: number;
    universityId?: string;
    mealType?: string;
  }) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<FoodBuddyItem>>>(
      '/api/v1/social/food-buddy',
      { params }
    );
    return data.data;
  },

  async createFoodBuddy(payload: {
    mealType: 'LUNCH' | 'DINNER' | 'SNACK' | 'COFFEE';
    message: string;
    location?: string;
    placeId?: string;
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<FoodBuddyItem>>(
      '/api/v1/social/food-buddy',
      payload
    );
    return data.data;
  },

  async toggleFoodBuddyInterest(requestId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ isInterested?: boolean; interestedCount?: number }>
    >(`/api/v1/social/food-buddy/${requestId}/interest`);
    return data.data;
  },

  async getFoodBuddyInterests(requestId: string) {
    const { data } = await apiClient.get<ApiResponse<FoodBuddyInterestItem[]>>(
      `/api/v1/social/food-buddy/${requestId}/interests`
    );
    return data.data || [];
  },

  async decideFoodBuddyInterest(
    requestId: string,
    userId: string,
    status: 'ACCEPTED' | 'DECLINED'
  ) {
    const { data } = await apiClient.patch<ApiResponse<Record<string, unknown>>>(
      `/api/v1/social/food-buddy/${requestId}/interests/${userId}`,
      null,
      { params: { status } }
    );
    return data.data;
  },

  async updateFoodBuddyStatus(requestId: string, status: 'MATCHED' | 'CANCELLED') {
    const { data } = await apiClient.put<ApiResponse<FoodBuddyItem>>(
      `/api/v1/social/food-buddy/${requestId}/status`,
      { status }
    );
    return data.data;
  },

  async deleteFoodBuddy(requestId: string) {
    await apiClient.delete(`/api/v1/social/food-buddy/${requestId}`);
  },

  async getFoodBuddyChatInfo(requestId: string) {
    const { data } = await apiClient.get<ApiResponse<FoodBuddyChatInfo>>(
      `/api/v1/social/food-buddy/${requestId}/chat/info`
    );
    return data.data;
  },

  async getFoodBuddyChatMessages(requestId: string, page = 0, size = 50) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<ChatMessage>>>(
      `/api/v1/social/food-buddy/${requestId}/chat/messages`,
      { params: { page, size } }
    );
    return data.data;
  },

  async sendFoodBuddyChatMessage(requestId: string, content: string, type = 'TEXT') {
    const { data } = await apiClient.post<ApiResponse<ChatMessage>>(
      `/api/v1/social/food-buddy/${requestId}/chat/messages`,
      { content, type }
    );
    return data.data;
  },

  async getSquads(params?: { page?: number; size?: number; universityId?: string; keyword?: string }) {
    const { data } = await apiClient.get<ApiResponse<FoodieSquad[]>>('/api/v1/social/squads', {
      params,
    });
    return data.data || [];
  },

  async getSquadDetail(squadId: string) {
    const { data } = await apiClient.get<ApiResponse<FoodieSquad>>(
      `/api/v1/social/squads/${squadId}`
    );
    return data.data;
  },

  async createSquad(payload: {
    name: string;
    description?: string;
    emoji?: string;
    category?: string;
    location?: string;
    universityId?: string;
  }) {
    const { data } = await apiClient.post<ApiResponse<FoodieSquad>>(
      '/api/v1/social/squads',
      payload
    );
    return data.data;
  },

  async toggleJoinSquad(squadId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{ isJoined?: boolean; memberCount?: number }>
    >(`/api/v1/social/squads/${squadId}/join`);
    return data.data;
  },

  async getSquadMembers(squadId: string) {
    const { data } = await apiClient.get<ApiResponse<SquadMember[]>>(
      `/api/v1/social/squads/${squadId}/members`
    );
    return data.data || [];
  },

  async getSquadMeetups(squadId: string) {
    const { data } = await apiClient.get<ApiResponse<FoodieMeetup[]>>(
      `/api/v1/social/squads/${squadId}/meetups`
    );
    return data.data || [];
  },

  async createSquadMeetup(
    squadId: string,
    payload: { title: string; placeId?: string; dateTime: string; targetMembers?: number }
  ) {
    const { data } = await apiClient.post<ApiResponse<FoodieMeetup>>(
      `/api/v1/social/squads/${squadId}/meetups`,
      payload
    );
    return data.data;
  },

  async toggleJoinMeetup(meetupId: string) {
    const { data } = await apiClient.post<
      ApiResponse<{
        joined: boolean;
        currentParticipants: number;
        targetMembers: number;
        status: string;
      }>
    >(`/api/v1/social/meetups/${meetupId}/join`);
    return data.data;
  },

  // ===== Friends, Follow & Chat =====
  async getFriends() {
    const { data } = await apiClient.get<ApiResponse<FriendItem[]>>('/api/v1/friends');
    return data.data || [];
  },

  async getFriendRequests() {
    const { data } = await apiClient.get<ApiResponse<FriendItem[]>>('/api/v1/friends/requests');
    return data.data || [];
  },

  async getFriendStatus(otherUserId: string) {
    const { data } = await apiClient.get<ApiResponse<{ status: string; friendStatus?: string }>>(
      `/api/v1/friends/status/${otherUserId}`
    );
    return data.data?.status || data.data?.friendStatus || 'NONE';
  },

  async sendFriendRequest(targetUserId: string) {
    const { data } = await apiClient.post<ApiResponse<{ status: string }>>(
      `/api/v1/friends/request/${targetUserId}`
    );
    return data.data;
  },

  async acceptFriendRequest(requesterId: string) {
    const { data } = await apiClient.post<ApiResponse<FriendItem>>(
      `/api/v1/friends/accept/${requesterId}`
    );
    return data.data;
  },

  async removeFriend(otherUserId: string) {
    await apiClient.delete(`/api/v1/friends/${otherUserId}`);
  },

  async followUser(userId: string) {
    const { data } = await apiClient.post<ApiResponse<FollowItem>>(`/api/v1/users/${userId}/follow`);
    return data.data;
  },

  async unfollowUser(userId: string) {
    await apiClient.delete(`/api/v1/users/${userId}/follow`);
  },

  async isFollowingUser(userId: string) {
    const { data } = await apiClient.get<ApiResponse<boolean>>(
      `/api/v1/users/${userId}/is-following`
    );
    return Boolean(data.data);
  },

  async getFollowCounts(userId: string) {
    const { data } = await apiClient.get<
      ApiResponse<{ followingCount: number; followersCount: number }>
    >(`/api/v1/users/${userId}/follow-counts`);
    return data.data || { followingCount: 0, followersCount: 0 };
  },

  async getConversations() {
    const { data } = await apiClient.get<ApiResponse<ChatPreview[]>>('/api/v1/chat/conversations');
    return data.data || [];
  },

  async createOrGetConversation(recipientId: string) {
    const { data } = await apiClient.post<ApiResponse<ChatPreview>>('/api/v1/chat/conversations', {
      recipientId,
    });
    return data.data;
  },

  async getConversationMessages(conversationId: string, page = 0, size = 40) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<ChatMessage>>>(
      `/api/v1/chat/conversations/${conversationId}/messages`,
      { params: { page, size } }
    );
    return data.data;
  },

  async sendConversationMessage(conversationId: string, content: string, type = 'TEXT') {
    const { data } = await apiClient.post<ApiResponse<ChatMessage>>(
      `/api/v1/chat/conversations/${conversationId}/messages`,
      { content, type }
    );
    return data.data;
  },

  async markConversationRead(conversationId: string) {
    await apiClient.put(`/api/v1/chat/conversations/${conversationId}/read`);
  },

  async deleteConversation(conversationId: string) {
    await apiClient.delete(`/api/v1/chat/conversations/${conversationId}`);
  },

  async getSquadMessages(squadId: string, page = 0, size = 40) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<ChatMessage>>>(
      `/api/v1/chat/squads/${squadId}/messages`,
      { params: { page, size } }
    );
    return data.data;
  },

  async sendSquadMessage(squadId: string, content: string, type = 'TEXT') {
    const { data } = await apiClient.post<ApiResponse<ChatMessage>>(
      `/api/v1/chat/squads/${squadId}/messages`,
      { content, type }
    );
    return data.data;
  },

  // ===== Favorites, Search History & Notifications =====
  async toggleFavorite(
    targetId: string,
    targetType: 'PLACE' | 'ITEM_FOOD' | 'POST' | 'REVIEW' | 'VIDEO'
  ) {
    const { data } = await apiClient.post<
      ApiResponse<{ targetId: string; targetType: string; isFavorited: boolean }>
    >('/api/v1/favorites/toggle', { targetId, targetType });
    return data.data;
  },

  async getFavorites(targetType: string, page = 0, size = 30) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<FavoriteRecord>>>(
      '/api/v1/favorites',
      { params: { targetType, page, size } }
    );
    return data.data;
  },

  async getSearchHistory(limit = 15) {
    const { data } = await apiClient.get<ApiResponse<SearchHistoryRecord[]>>(
      '/api/v1/search-history',
      { params: { limit } }
    );
    return data.data || [];
  },

  async addSearchHistory(keyword: string, placeId?: string) {
    const { data } = await apiClient.post<ApiResponse<SearchHistoryRecord>>(
      '/api/v1/search-history',
      { keyword, placeId }
    );
    return data.data;
  },

  async deleteSearchHistoryItem(historyId: number) {
    await apiClient.delete(`/api/v1/search-history/${historyId}`);
  },

  async clearSearchHistory() {
    await apiClient.delete('/api/v1/search-history');
  },

  async getNotifications(page = 0, size = 20) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<StudentNotification>>>(
      '/api/v1/notifications',
      { params: { page, size } }
    );
    return data.data;
  },

  async getUnreadNotificationCount() {
    const { data } = await apiClient.get<ApiResponse<{ unreadCount: number }>>(
      '/api/v1/notifications/unread-count'
    );
    return data.data?.unreadCount ?? 0;
  },

  async markNotificationRead(notificationId: string) {
    await apiClient.patch(`/api/v1/notifications/${notificationId}/read`);
  },

  async markAllNotificationsRead() {
    await apiClient.patch('/api/v1/notifications/read-all');
  },

  async deleteNotification(notificationId: string) {
    await apiClient.delete(`/api/v1/notifications/${notificationId}`);
  },

  // ===== User Profile, Gamification, Suggestions & Reports =====
  async getPublicUser(userId: string) {
    const { data } = await apiClient.get<ApiResponse<PublicUserDetail>>(`/api/v1/users/${userId}`);
    return data.data;
  },

  async updateProfile(
    userId: string,
    payload: {
      fullName?: string;
      username?: string;
      avatarUrl?: string;
      bio?: string;
      gender?: string;
      birthDate?: string;
      universityId?: string;
    }
  ) {
    const { data } = await apiClient.put<ApiResponse<PublicUserDetail>>(
      `/api/v1/users/${userId}`,
      payload
    );
    return data.data;
  },

  async getPointsSummary(userId: string) {
    const { data } = await apiClient.get<ApiResponse<PointsSummary>>(
      `/api/v1/students/${userId}/points-summary`
    );
    return data.data;
  },

  async getPointTransactions(userId: string, page = 0, size = 20) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<PointTransaction>>>(
      `/api/v1/students/${userId}/point-transactions`,
      { params: { page, size } }
    );
    return data.data;
  },

  async equipTitle(userId: string, titleId: string) {
    const { data } = await apiClient.put<ApiResponse<PointsSummary>>(
      `/api/v1/students/${userId}/equip-title`,
      { titleId }
    );
    return data.data;
  },

  async suggestPlace(payload: {
    placeName: string;
    placeType?: string;
    address: string;
    latitude: number;
    longitude: number;
    phone?: string;
    website?: string;
    openingHours?: string;
    priceRange?: string;
    cuisine?: string;
    description?: string;
    images?: string[];
    features?: string[];
  }) {
    const { data } = await apiClient.post<ApiResponse<PlaceSuggestion>>(
      '/api/v1/places/suggestions',
      payload
    );
    return data.data;
  },

  async getMySuggestions(page = 0, size = 15) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<PlaceSuggestion>>>(
      '/api/v1/places/suggestions/my',
      { params: { page, size } }
    );
    return data.data;
  },

  async suggestPlaceEdit(
    placeId: string,
    payload: {
      newPlaceName?: string;
      newAddress?: string;
      newPhone?: string;
      newOpeningHours?: string;
      newPriceRange?: string;
      newDescription?: string;
      editReason?: string;
    }
  ) {
    const { data } = await apiClient.post<ApiResponse<Record<string, unknown>>>(
      `/api/v1/places/${placeId}/edit-suggestions`,
      payload
    );
    return data.data;
  },

  async createReport(payload: {
    targetType: 'PLACE' | 'USER' | 'POST' | 'REVIEW' | 'COMMENT';
    targetId: string;
    reportType: string;
    reportTypeCustom?: string;
    description?: string;
    evidenceImages?: string[];
  }) {
    const { data } = await apiClient.post<ApiResponse<StudentReportItem>>(
      '/api/v1/reports',
      payload
    );
    return data.data;
  },

  async getMyReports(page = 0, size = 15) {
    const { data } = await apiClient.get<ApiResponse<PageResponse<StudentReportItem>>>(
      '/api/v1/reports/my-reports',
      { params: { page, size } }
    );
    return data.data;
  },

  // ===== Dish Price & Portion Comparison =====
  async compareDishes(params: {
    q: string;
    latitude?: number;
    longitude?: number;
    radiusKm?: number;
    universityId?: string;
    sortBy?: string;
  }) {
    const { data } = await apiClient.get<ApiResponse<DishComparisonSummary>>(
      '/api/v1/compare/dishes',
      { params }
    );
    return data.data;
  },

  async getPopularCompareDishes(universityId?: string) {
    const { data } = await apiClient.get<ApiResponse<PopularCompareDish[]>>(
      '/api/v1/compare/popular-dishes',
      { params: { universityId: universityId || undefined } }
    );
    return data.data || [];
  },

  // ===== Media Upload =====
  async uploadMedia(file: File, folder = 'student') {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('folder', folder);
    const { data } = await apiClient.post<ApiResponse<{ url: string }>>(
      '/api/v1/media/upload',
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    );
    if (!data.data?.url) throw new Error('Không nhận được đường dẫn tệp sau khi tải lên.');
    return data.data.url;
  },
};

import { apiClient, getEffectiveAxiosBaseUrl } from './client';
import axios from 'axios';
import type {
  AdminUser,
  ApiResponse,
  ContentStats,
  GenericRecord,
  LoginResponse,
  OverviewStats,
  PageResponse,
  PlaceClaim,
  PlaceSuggestion,
  RecentActivity,
  UserMetadata,
  ViolationReport,
} from '../types/api';

export const adminApi = {
  // Health Check (không cần auth)
  checkHealth: async () => {
    const res = await axios.get(`${getEffectiveAxiosBaseUrl()}/actuator/health`, {
      timeout: 65000,
    });
    return res.data as { status: string };
  },

  // Auth
  login: async (email: string, password: string) => {
    const res = await apiClient.post<ApiResponse<LoginResponse>>('/api/v1/auth/login', {
      email,
      password,
    });
    return res.data;
  },

  loginGoogle: async (payload: {
    idToken?: string;
    accessToken?: string;
    role?: 'STUDENT' | 'OWNER';
    deviceName?: string;
  }) => {
    const res = await apiClient.post<ApiResponse<LoginResponse>>('/api/v1/auth/google', payload);
    return res.data;
  },

  loginFacebook: async (payload: {
    accessToken: string;
    role?: 'STUDENT' | 'OWNER';
    deviceName?: string;
  }) => {
    const res = await apiClient.post<ApiResponse<LoginResponse>>('/api/v1/auth/facebook', payload);
    return res.data;
  },

  getMe: async () => {
    const res = await apiClient.get<ApiResponse<UserMetadata>>('/api/v1/auth/me');
    return res.data;
  },

  // Dashboard
  getOverview: async () => {
    const res = await apiClient.get<ApiResponse<OverviewStats>>('/api/v1/admin/dashboard/overview');
    return res.data.data;
  },

  getContentStats: async () => {
    const res = await apiClient.get<ApiResponse<ContentStats>>('/api/v1/admin/dashboard/content-stats');
    return res.data.data;
  },

  getRecentActivities: async (limit = 8) => {
    const res = await apiClient.get<ApiResponse<RecentActivity[]>>(
      '/api/v1/admin/dashboard/recent-activities',
      { params: { limit } }
    );
    return res.data.data;
  },

  getChartData: async (days = 7) => {
    const res = await apiClient.get<ApiResponse<number[]>>('/api/v1/admin/dashboard/chart-data', {
      params: { days },
    });
    return res.data.data;
  },

  // Place Suggestions (Đề xuất quán vỉa hè / quán mới)
  getSuggestions: async (status?: string, page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<PlaceSuggestion>>>(
      '/api/v1/admin/suggestions',
      { params: { status: status && status !== 'ALL' ? status : undefined, page, size } }
    );
    return res.data.data;
  },

  reviewSuggestion: async (placeId: string, status: 'APPROVED' | 'REJECTED', reviewNote = '') => {
    const res = await apiClient.patch<ApiResponse<PlaceSuggestion>>(
      `/api/v1/admin/suggestions/${placeId}/review`,
      { status, reviewNote }
    );
    return res.data;
  },

  // Owner Claims (Hồ sơ xác nhận chủ quán)
  getClaims: async (status?: string, page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<PlaceClaim>>>('/api/v1/admin/claims', {
      params: { status: status && status !== 'ALL' ? status : undefined, page, size },
    });
    return res.data.data;
  },

  approveClaim: async (claimId: number) => {
    const res = await apiClient.put<ApiResponse<PlaceClaim>>(
      `/api/v1/admin/claims/${claimId}/approve`
    );
    return res.data;
  },

  rejectClaim: async (claimId: number, reason: string) => {
    const res = await apiClient.put<ApiResponse<PlaceClaim>>(
      `/api/v1/admin/claims/${claimId}/reject`,
      { reason }
    );
    return res.data;
  },

  // Reports (Báo cáo vi phạm)
  getReports: async (status?: string, targetType?: string, page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<ViolationReport>>>(
      '/api/v1/admin/reports',
      {
        params: {
          status: status && status !== 'ALL' ? status : undefined,
          targetType: targetType && targetType !== 'ALL' ? targetType : undefined,
          page,
          size,
        },
      }
    );
    return res.data.data;
  },

  resolveReport: async (
    reportId: number,
    action: 'RESOLVED' | 'REJECTED',
    adminNote: string,
    resolutionAction?: string
  ) => {
    const res = await apiClient.put<ApiResponse<ViolationReport>>(
      `/api/v1/admin/reports/${reportId}/resolve`,
      { action, adminNote, resolutionAction }
    );
    return res.data;
  },

  // Promotions (Ưu đãi sinh viên)
  getPromotions: async (status = 'PENDING', search = '', page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<GenericRecord>>>(
      '/api/v1/admin/promotions',
      { params: { status, search: search || undefined, page, size } }
    );
    return res.data.data;
  },

  approvePromotion: async (promoId: string) => {
    const res = await apiClient.put<ApiResponse<GenericRecord>>(
      `/api/v1/admin/promotions/${promoId}/approve`
    );
    return res.data;
  },

  rejectPromotion: async (promoId: string, reason: string) => {
    const res = await apiClient.put<ApiResponse<GenericRecord>>(
      `/api/v1/admin/promotions/${promoId}/reject`,
      { reason }
    );
    return res.data;
  },

  deletePromotion: async (promoId: string) => {
    await apiClient.delete(`/api/v1/admin/promotions/${promoId}`);
  },

  // Users (Người dùng)
  getUsers: async (search = '', role = '', status = '', page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<AdminUser>>>('/api/v1/admin/users', {
      params: {
        search: search || undefined,
        role: role && role !== 'ALL' ? role : undefined,
        status: status && status !== 'ALL' ? status : undefined,
        page,
        size,
      },
    });
    return res.data.data;
  },

  updateUserStatus: async (userId: string, status: 'ACTIVE' | 'BANNED', reason = '') => {
    const res = await apiClient.put<ApiResponse<AdminUser>>(
      `/api/v1/admin/users/${userId}/status`,
      { status, reason }
    );
    return res.data;
  },

  // Places (Quán ăn)
  getPlaces: async (search = '', status = 'ALL', page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<GenericRecord>>>(
      '/api/v1/admin/places',
      {
        params: {
          search: search || undefined,
          status: status && status !== 'ALL' ? status : undefined,
          page,
          size,
        },
      }
    );
    return res.data.data;
  },

  updatePlaceStatus: async (placeId: string, active: boolean) => {
    const res = await apiClient.patch<ApiResponse<GenericRecord>>(
      `/api/v1/admin/places/${placeId}/status`,
      { active, isActive: active }
    );
    return res.data;
  },

  // Reviews (Đánh giá)
  getReviews: async (search = '', status = 'ALL', rating = 0, page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<GenericRecord>>>(
      '/api/v1/admin/reviews',
      {
        params: {
          search: search || undefined,
          status: status && status !== 'ALL' ? status : undefined,
          rating: rating > 0 ? rating : undefined,
          page,
          size,
        },
      }
    );
    return res.data.data;
  },

  updateReviewStatus: async (reviewId: string, active: boolean, reason?: string) => {
    const res = await apiClient.put<ApiResponse<GenericRecord>>(
      `/api/v1/admin/reviews/${reviewId}/status`,
      { active, reason }
    );
    return res.data;
  },

  deleteReview: async (reviewId: string) => {
    await apiClient.delete(`/api/v1/admin/reviews/${reviewId}`);
  },

  // Community Posts
  getCommunityPosts: async (search = '', status = 'ALL', page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<GenericRecord>>>(
      '/api/v1/admin/community/posts',
      {
        params: {
          search: search || undefined,
          status: status && status !== 'ALL' ? status : undefined,
          page,
          size,
        },
      }
    );
    return res.data.data;
  },

  updateCommunityPostStatus: async (postId: string, active: boolean, reason?: string) => {
    const res = await apiClient.put<ApiResponse<GenericRecord>>(
      `/api/v1/admin/community/posts/${postId}/status`,
      { active, reason }
    );
    return res.data;
  },

  deleteCommunityPost: async (postId: string) => {
    await apiClient.delete(`/api/v1/admin/community/posts/${postId}`);
  },

  // Master Data: Banners
  getBanners: async () => {
    const res = await apiClient.get<ApiResponse<GenericRecord[]>>('/api/v1/admin/banners');
    return res.data.data;
  },
  createBanner: async (body: GenericRecord) => {
    const res = await apiClient.post<ApiResponse<GenericRecord>>('/api/v1/admin/banners', body);
    return res.data;
  },
  updateBannerStatus: async (bannerId: string, active: boolean) => {
    const res = await apiClient.patch<ApiResponse<GenericRecord>>(
      `/api/v1/admin/banners/${bannerId}/status`,
      { active, isActive: active }
    );
    return res.data;
  },
  deleteBanner: async (bannerId: string) => {
    await apiClient.delete(`/api/v1/admin/banners/${bannerId}`);
  },

  // Master Data: Categories
  getCategories: async () => {
    const res = await apiClient.get<ApiResponse<GenericRecord[]>>('/api/v1/admin/categories');
    return res.data.data;
  },
  createCategory: async (body: GenericRecord) => {
    const res = await apiClient.post<ApiResponse<GenericRecord>>('/api/v1/admin/categories', body);
    return res.data;
  },
  updateCategoryStatus: async (id: string, active: boolean) => {
    const res = await apiClient.patch<ApiResponse<GenericRecord>>(
      `/api/v1/admin/categories/${id}/status`,
      { active, isActive: active }
    );
    return res.data;
  },
  deleteCategory: async (id: string) => {
    await apiClient.delete(`/api/v1/admin/categories/${id}`);
  },

  // Master Data: Universities
  getUniversities: async (search = '', status = 'ALL') => {
    const res = await apiClient.get<ApiResponse<GenericRecord[]>>('/api/v1/admin/universities', {
      params: { search: search || undefined, status },
    });
    return res.data.data;
  },
  createUniversity: async (body: GenericRecord) => {
    const res = await apiClient.post<ApiResponse<GenericRecord>>(
      '/api/v1/admin/universities',
      body
    );
    return res.data;
  },
  updateUniversityStatus: async (id: string, active: boolean) => {
    const res = await apiClient.patch<ApiResponse<GenericRecord>>(
      `/api/v1/admin/universities/${id}/status`,
      { active }
    );
    return res.data;
  },
  deleteUniversity: async (id: string) => {
    await apiClient.delete(`/api/v1/admin/universities/${id}`);
  },

  // Master Data: Tags
  getTags: async (search = '', status = 'ALL') => {
    const res = await apiClient.get<ApiResponse<GenericRecord[]>>('/api/v1/admin/tags', {
      params: { search: search || undefined, status },
    });
    return res.data.data;
  },
  createTag: async (body: GenericRecord) => {
    const res = await apiClient.post<ApiResponse<GenericRecord>>('/api/v1/admin/tags', body);
    return res.data;
  },
  updateTagStatus: async (id: string, active: boolean) => {
    const res = await apiClient.patch<ApiResponse<GenericRecord>>(
      `/api/v1/admin/tags/${id}/status`,
      { active }
    );
    return res.data;
  },
  deleteTag: async (id: string) => {
    await apiClient.delete(`/api/v1/admin/tags/${id}`);
  },

  // Notifications Broadcast
  getNotifications: async (page = 0, size = 20) => {
    const res = await apiClient.get<ApiResponse<PageResponse<GenericRecord>>>(
      '/api/v1/admin/notifications',
      { params: { page, size } }
    );
    return res.data.data;
  },
  broadcastNotification: async (body: {
    title: string;
    content: string;
    targetRole?: string;
    userId?: string;
  }) => {
    const res = await apiClient.post<ApiResponse<{ sentCount?: number }>>(
      '/api/v1/admin/notifications/broadcast',
      body
    );
    return res.data;
  },
  deleteNotification: async (id: string) => {
    await apiClient.delete(`/api/v1/admin/notifications/${id}`);
  },
};

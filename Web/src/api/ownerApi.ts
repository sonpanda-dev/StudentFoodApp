import { apiClient } from './client';
import type { ApiResponse, PageResponse, PlaceClaim } from '../types/api';
import type {
  LocationChangeRequestItem,
  MenuItemSummary,
  OwnerDashboardOverview,
  OwnerProfile,
  OwnerPromotion,
  OwnerRestaurant,
  OwnerReview,
  PlaceHighlight,
  RestaurantMenu,
  RestaurantSearchItem,
} from '../types/owner';

export const ownerApi = {
  // Dashboard & Place
  getDashboardOverview: async () => {
    const res = await apiClient.get<ApiResponse<OwnerDashboardOverview>>(
      '/api/v1/owner/dashboard/overview'
    );
    return res.data.data;
  },

  getOwnerPlace: async () => {
    const res = await apiClient.get<ApiResponse<OwnerRestaurant>>('/api/v1/owner/place');
    return res.data.data;
  },

  updateOwnerPlace: async (body: {
    name?: string;
    phoneNumber?: string;
    website?: string;
    address?: string;
    latitude?: number;
    longitude?: number;
    landmarkHint?: string;
    openingHours?: string;
    timeSlots?: string;
    liveStatus?: string;
    type?: string;
    spotType?: string;
    description?: string;
    studentDiscountNote?: string;
    groupFriendly?: boolean;
    studyFriendly?: boolean;
    cuisine?: string;
    avatarUrl?: string;
    coverUrl?: string;
    photos?: string[];
    amenities?: string[];
    bestForTags?: string[];
  }) => {
    const res = await apiClient.put<ApiResponse<OwnerRestaurant>>('/api/v1/owner/place', body);
    return res.data;
  },

  // Place Highlights (Tin nổi bật của quán)
  getHighlights: async (placeId: string) => {
    const res = await apiClient.get<ApiResponse<PlaceHighlight[]>>(
      `/api/v1/restaurants/${placeId}/highlights`
    );
    return res.data.data || [];
  },

  createHighlight: async (
    placeId: string,
    body: {
      title: string;
      content?: string;
      coverImageUrl?: string;
      mediaUrl?: string;
      sortOrder?: number;
    }
  ) => {
    const res = await apiClient.post<ApiResponse<PlaceHighlight>>(
      `/api/v1/restaurants/${placeId}/highlights`,
      body
    );
    return res.data.data;
  },

  deleteHighlight: async (highlightId: string) => {
    await apiClient.delete(`/api/v1/highlights/${highlightId}`);
  },

  requestDeletePlace: async (reason?: string) => {
    const res = await apiClient.post<ApiResponse<null>>('/api/v1/owner/place/request-delete', {
      reason,
    });
    return res.data;
  },

  cancelDeletePlaceRequest: async () => {
    const res = await apiClient.delete<ApiResponse<null>>('/api/v1/owner/place/request-delete');
    return res.data;
  },

  // Location Change Request (Gửi Admin duyệt đổi địa chỉ)
  getLatestLocationChangeRequest: async () => {
    const res = await apiClient.get<ApiResponse<LocationChangeRequestItem | null>>(
      '/api/v1/owner/place/location-change-request'
    );
    return res.data.data;
  },

  submitLocationChangeRequest: async (body: {
    address: string;
    latitude: number;
    longitude: number;
    reason?: string;
    proofImages?: string[];
  }) => {
    const res = await apiClient.post<ApiResponse<LocationChangeRequestItem>>(
      '/api/v1/owner/place/location-change-request',
      body
    );
    return res.data;
  },

  cancelLocationChangeRequest: async () => {
    const res = await apiClient.delete<ApiResponse<null>>(
      '/api/v1/owner/place/location-change-request'
    );
    return res.data;
  },

  // Owner Profile
  getOwnerProfile: async () => {
    const res = await apiClient.get<ApiResponse<OwnerProfile>>('/api/v1/owner/profile');
    return res.data.data;
  },

  updateOwnerProfile: async (body: { phone?: string; businessLicense?: string }) => {
    const res = await apiClient.put<ApiResponse<OwnerProfile>>('/api/v1/owner/profile', body);
    return res.data;
  },

  // Reviews & Replies
  getOwnerReviews: async (replied?: boolean, page = 0, size = 15) => {
    const res = await apiClient.get<ApiResponse<PageResponse<OwnerReview>>>(
      '/api/v1/owner/dashboard/reviews',
      {
        params: {
          replied: replied === undefined ? undefined : replied,
          page,
          size,
        },
      }
    );
    return res.data.data;
  },

  replyToReview: async (reviewId: string, reply: string) => {
    const res = await apiClient.post<ApiResponse<OwnerReview>>(
      `/api/v1/owner/dashboard/reviews/${reviewId}/reply`,
      { reply }
    );
    return res.data;
  },

  // Menu Management
  getMenu: async (placeId: string, includeUnavailable = true) => {
    const res = await apiClient.get<ApiResponse<RestaurantMenu>>(
      `/api/v1/restaurants/${placeId}/menu`,
      { params: { includeUnavailable } }
    );
    return res.data.data;
  },

  createMenuCategory: async (placeId: string, name: string, sortOrder = 0) => {
    const res = await apiClient.post<ApiResponse<unknown>>(
      `/api/v1/restaurants/${placeId}/menu-categories`,
      { name, sortOrder }
    );
    return res.data;
  },

  updateMenuCategory: async (categoryId: string, name: string, sortOrder = 0) => {
    const res = await apiClient.put<ApiResponse<unknown>>(
      `/api/v1/menu-categories/${categoryId}`,
      { name, sortOrder }
    );
    return res.data;
  },

  deleteMenuCategory: async (categoryId: string) => {
    await apiClient.delete(`/api/v1/menu-categories/${categoryId}`);
  },

  createMenuItem: async (
    placeId: string,
    body: {
      categoryId?: string | null;
      name: string;
      description?: string;
      price: number;
      originalPrice?: number | null;
      imageUrl?: string;
      isAvailable?: boolean;
      isSignature?: boolean;
      sortOrder?: number;
    }
  ) => {
    const res = await apiClient.post<ApiResponse<MenuItemSummary>>(
      `/api/v1/restaurants/${placeId}/menu-items`,
      body
    );
    return res.data;
  },

  updateMenuItem: async (
    itemId: string,
    body: {
      categoryId?: string | null;
      name?: string;
      description?: string;
      price?: number;
      originalPrice?: number | null;
      imageUrl?: string;
      isAvailable?: boolean;
      isSignature?: boolean;
      sortOrder?: number;
    }
  ) => {
    const res = await apiClient.put<ApiResponse<MenuItemSummary>>(
      `/api/v1/menu-items/${itemId}`,
      body
    );
    return res.data;
  },

  toggleMenuItemAvailability: async (itemId: string, isAvailable: boolean) => {
    const res = await apiClient.patch<ApiResponse<MenuItemSummary>>(
      `/api/v1/menu-items/${itemId}/availability`,
      { isAvailable }
    );
    return res.data;
  },

  deleteMenuItem: async (itemId: string) => {
    await apiClient.delete(`/api/v1/menu-items/${itemId}`);
  },

  // Promotions (Student Deals)
  getPromotions: async (placeId: string, activeOnly = false) => {
    const res = await apiClient.get<ApiResponse<OwnerPromotion[]>>(
      `/api/v1/restaurants/${placeId}/promotions`,
      { params: { activeOnly } }
    );
    return res.data.data;
  },

  createPromotion: async (
    placeId: string,
    body: {
      title: string;
      description?: string;
      dealTag?: string;
      conditionText?: string;
      promoCode?: string;
      discountType?: string;
      discountValue?: number;
      minOrderValue?: number;
      quantity?: number;
      startDate?: string;
      endDate?: string;
    }
  ) => {
    const res = await apiClient.post<ApiResponse<OwnerPromotion>>(
      `/api/v1/restaurants/${placeId}/promotions`,
      body
    );
    return res.data;
  },

  updatePromotionStatus: async (promoId: string, isActive: boolean) => {
    const res = await apiClient.patch<ApiResponse<OwnerPromotion>>(
      `/api/v1/promotions/${promoId}/status`,
      { isActive }
    );
    return res.data;
  },

  deletePromotion: async (promoId: string) => {
    await apiClient.delete(`/api/v1/promotions/${promoId}`);
  },

  // Place Claims
  searchPlaces: async (q: string, page = 0, size = 15) => {
    const res = await apiClient.get<ApiResponse<PageResponse<RestaurantSearchItem>>>(
      '/api/v1/restaurants/search',
      { params: { q: q || undefined, page, size } }
    );
    return res.data.data;
  },

  getMyClaims: async (page = 0, size = 15) => {
    const res = await apiClient.get<ApiResponse<PageResponse<PlaceClaim>>>(
      '/api/v1/owner/claims',
      { params: { page, size } }
    );
    return res.data.data;
  },

  submitClaim: async (body: {
    placeId: string;
    placeName?: string;
    address?: string;
    phone?: string;
    proofImages?: string[];
    note?: string;
  }) => {
    const res = await apiClient.post<ApiResponse<PlaceClaim>>('/api/v1/owner/claims', body);
    return res.data;
  },

  resubmitClaim: async (
    claimId: number,
    body: {
      placeId: string;
      phone?: string;
      proofImages?: string[];
      note?: string;
    }
  ) => {
    const res = await apiClient.put<ApiResponse<PlaceClaim>>(
      `/api/v1/owner/claims/${claimId}/resubmit`,
      body
    );
    return res.data;
  },

  cancelClaim: async (claimId: number) => {
    await apiClient.delete(`/api/v1/owner/claims/${claimId}`);
  },

  // Upload Image to Cloudinary via Backend
  uploadImage: async (file: File, folder = 'owner') => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('folder', folder);
    const res = await apiClient.post<ApiResponse<{ url: string }>>('/api/v1/media/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return res.data.data.url;
  },
};

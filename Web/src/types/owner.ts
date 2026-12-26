export interface OwnerDashboardOverview {
  placeId: string;
  placeName: string;
  address?: string;
  avatarUrl?: string;
  coverPhotoUrl?: string;
  openNow?: boolean;
  isOpenNow?: boolean;
  ratingAverage?: number;
  totalReviews?: number;
  ratingDistribution?: Record<string, number>;
  totalMenuItems?: number;
  availableMenuItems?: number;
  outOfStockMenuItems?: number;
  activeVouchersCount?: number;
  totalFavoritesCount?: number;
  claimStatus?: string;
}

export interface OwnerRestaurant {
  placeId: string;
  name: string;
  address?: string;
  latitude?: number;
  longitude?: number;
  phoneNumber?: string;
  website?: string;
  priceMin?: number;
  priceMax?: number;
  avgPricePerPerson?: number;
  openingHours?: string;
  type?: string;
  spotType?: string;
  landmarkHint?: string;
  timeSlots?: string;
  liveStatus?: string;
  categories?: string;
  avatarUrl?: string;
  coverUrl?: string;
  photos?: string;
  amenities?: string;
  studentDiscountNote?: string;
  groupFriendly?: boolean;
  studyFriendly?: boolean;
  bestForTags?: string;
  ratingAverage?: number;
  reviewCount?: number;
  checkInCount?: number;
  verified?: boolean;
  description?: string;
  cuisine?: string;
}

export interface PlaceHighlight {
  id: string;
  highlightId?: string;
  placeId?: string;
  title: string;
  content?: string;
  coverImageUrl?: string;
  imageUrl?: string;
  mediaUrl?: string;
  mediaType?: 'IMAGE' | 'VIDEO' | string;
  sortOrder?: number;
  isActive?: boolean;
  createdAt?: number;
  updatedAt?: number;
}

export interface LocationChangeRequestItem {
  claimId: number;
  placeId?: string;
  placeName?: string;
  oldAddress?: string;
  newAddress?: string;
  latitude?: number;
  longitude?: number;
  reason?: string;
  proofImages?: string[];
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | string;
  rejectReason?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface OwnerProfile {
  userId: string;
  fullName?: string;
  email?: string;
  phone?: string;
  businessLicense?: string;
  verified?: boolean;
  placeId?: string;
  placeName?: string;
  ratingAverage?: number;
  reviewCount?: number;
}

export interface OwnerReview {
  reviewId: string;
  userId: string;
  userName?: string;
  userAvatar?: string;
  rating: number;
  content?: string;
  mediaUrls?: string[];
  createdAt?: string;
  ownerReply?: string;
  ownerReplyAt?: string;
  replied?: boolean;
  isReplied?: boolean;
}

export interface MenuItemSummary {
  itemId: string;
  name: string;
  description?: string;
  price: number;
  originalPrice?: number;
  discountPercent?: number;
  imageUrl?: string;
  soldCount?: number;
  recommendCount?: number;
  isSignature?: boolean;
  isRecommended?: boolean;
  isAvailable?: boolean;
  sortOrder?: number;
}

export interface MenuCategoryWithItems {
  categoryId: string;
  name: string;
  sortOrder?: number;
  items: MenuItemSummary[];
}

export interface RestaurantMenu {
  placeId: string;
  placeName: string;
  totalCategories?: number;
  totalItems?: number;
  categories: MenuCategoryWithItems[];
  uncategorizedItems: MenuItemSummary[];
}

export interface OwnerPromotion {
  promoId: string;
  placeId: string;
  placeName?: string;
  title: string;
  description?: string;
  dealTag?: string;
  conditionText?: string;
  promoCode?: string;
  discountType?: string;
  discountValue?: number;
  minOrderValue?: number;
  quantity?: number;
  usedCount?: number;
  remainingCount?: number;
  confirmCount?: number;
  reportExpiredCount?: number;
  saveCount?: number;
  startDate?: string;
  endDate?: string;
  isActive?: boolean;
  approvalStatus?: string;
  rejectionReason?: string;
  createdAt?: string;
}

export interface RestaurantSearchItem {
  placeId: string;
  name: string;
  address?: string;
  coverImage?: string;
  thumbnailUrl?: string;
  ratingAverage?: number;
  reviewCount?: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errorCode?: string;
  timestamp?: string;
}

export interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface UserMetadata {
  userId: string;
  username?: string;
  email: string;
  fullName: string;
  avatarUrl?: string;
  role: 'STUDENT' | 'OWNER' | 'ADMIN' | string;
  status: string;
  universityId?: string;
  universityName?: string;
  universityShortName?: string;
  gender?: string;
  birthDate?: string;
  bio?: string;
  rewardPoints?: number;
  totalReviews?: number;
  reviewerBadge?: string;
}

export interface LoginResponse {
  tokenType: string;
  accessToken: string;
  accessTokenExpiresIn: number;
  refreshToken: string;
  refreshTokenExpiresIn: number;
  user: UserMetadata;
}

export interface OverviewStats {
  totalUsers: number;
  totalOwners: number;
  totalPlaces: number;
  usersGrowth: string;
  ownersGrowth: string;
  placesGrowth: string;
}

export interface ContentStats {
  totalReviews: number;
  totalPosts: number;
  totalComments: number;
  activeUsers: number;
}

export interface RecentActivity {
  id?: string;
  title?: string;
  description?: string;
  type?: string;
  action?: string;
  actorName?: string;
  timestamp?: string;
  createdAt?: string;
  [key: string]: unknown;
}

export interface PlaceSuggestion {
  placeId: string;
  suggestionId?: number;
  suggestedBy?: string;
  suggesterName?: string;
  placeName: string;
  placeType?: string;
  address?: string;
  latitude?: number;
  longitude?: number;
  phone?: string;
  openingHours?: string;
  priceRange?: string;
  cuisine?: string;
  description?: string;
  images?: string[];
  features?: string[];
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | string;
  reviewedBy?: string;
  reviewNote?: string;
  createdAt?: string;
}

export interface PlaceClaim {
  claimId: number;
  ownerId: string;
  ownerName?: string;
  placeId: string;
  placeName?: string;
  address?: string;
  phone?: string;
  proofImage?: string;
  proofImages?: string[];
  note?: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | string;
  reviewedBy?: string;
  rejectReason?: string;
  createdAt?: string;
}

export interface ViolationReport {
  reportId: number;
  targetType: string;
  targetId: string;
  targetName?: string;
  reportedByUserId?: string;
  reporterName?: string;
  reportType?: string;
  reportTypeCustom?: string;
  description?: string;
  evidenceImages?: string[];
  status: 'PENDING' | 'REVIEWING' | 'RESOLVED' | 'REJECTED' | string;
  adminNote?: string;
  resolutionAction?: string;
  createdAt?: string;
}

export interface AdminUser {
  userId: string;
  username?: string;
  email: string;
  fullName: string;
  avatarUrl?: string;
  role: 'STUDENT' | 'OWNER' | 'ADMIN' | string;
  status: 'ACTIVE' | 'BANNED' | 'PENDING' | string;
  universityName?: string;
  lastAccessAt?: string;
  createdAt?: string;
}

export interface GenericRecord {
  [key: string]: unknown;
}

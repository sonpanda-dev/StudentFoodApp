// ============================================================================
// Student Web App TypeScript Contracts — Strictly aligned with SFoodBackend
// ============================================================================

export interface UniversityItem {
  id: string;
  name: string;
  shortName: string;
  province?: string;
  logoUrl?: string;
  latitude?: number;
  longitude?: number;
  address?: string;
  memberCount?: number;
  active?: boolean;
}

export interface CategoryItem {
  categoryId: string;
  name: string;
  icon?: string;
  iconUrl?: string;
  sortOrder?: number;
  displayOrder?: number;
  active?: boolean;
}

export interface TagItem {
  tagId: string;
  code?: string;
  name: string;
  groupType?: string; // SPACE | FACILITY | VIBE
  icon?: string;
  type?: string;
  sortOrder?: number;
  isActive?: boolean;
  placeId?: string;
  voteCount?: number;
}

export interface BannerItem {
  bannerId: string;
  title: string;
  subtitle?: string;
  imageUrl?: string;
  actionType?: string;
  actionTarget?: string;
  targetUrl?: string;
  categoryId?: string;
  sortOrder?: number;
  isActive?: boolean;
  startDate?: string;
  endDate?: string;
}

export interface ActiveDealSummary {
  promoId: string;
  title: string;
  dealTag?: string;
  conditionText?: string;
  discountType?: string;
  discountValue?: number;
  minOrderValue?: number;
  confirmCount?: number;
  reportExpiredCount?: number;
  endDate?: string;
}

export interface PlaceTagSummary {
  tagId: string;
  name: string;
  groupType?: string;
  voteCount?: number;
}

export interface FeaturedDishSummary {
  itemId: string;
  name: string;
  price?: number;
  photoUrl?: string;
  isSignature?: boolean;
  recommendCount?: number;
}

export interface ReviewSnippetSummary {
  reviewId: string;
  authorName: string;
  authorAvatarUrl?: string;
  universityShortName?: string;
  rating?: number;
  spentAmount?: number;
  portionRating?: number;
  tasteRating?: number;
  diningMode?: string;
  content?: string;
  photoUrl?: string;
  verifiedCheckin?: boolean;
  createdAt?: string;
}

export interface MapPlacePreview {
  placeId: string;
  name: string;
  address?: string;
  district?: string;
  landmarkHint?: string;
  spotType?: string;
  cuisine?: string;
  universityId?: string;
  universityShortName?: string;
  latitude?: number;
  longitude?: number;
  distanceKm?: number;
  priceMin?: number;
  priceMax?: number;
  avgPricePerPerson?: number;
  avgSpentFromReviews?: number;
  rating?: number;
  totalReviews?: number;
  openingHours?: string;
  openTime?: string;
  closeTime?: string;
  is24h?: boolean;
  isOpenNow?: boolean | null;
  hasReliableHours?: boolean;
  openStatus?: 'OPEN' | 'CLOSED' | 'UNKNOWN' | string;
  openStatusLabel?: string;
  liveStatus?: string;
  liveStatusUpdatedAt?: string;
  liveStatusReporterName?: string;
  coverPhotoUrl?: string;
  foodPhotos: string[];
  featuredDishes: FeaturedDishSummary[];
  recentReviews: ReviewSnippetSummary[];
  activeDeal?: ActiveDealSummary | null;
}

export interface RestaurantSummary {
  placeId: string;
  name: string;
  address?: string;
  district?: string;
  ward?: string;
  city?: string;
  latitude?: number;
  longitude?: number;
  distanceKm?: number;
  type?: string;
  cuisine?: string;
  priceMin?: number;
  priceMax?: number;
  avgPricePerPerson?: number;
  rating?: number;
  totalReviews?: number;
  coverPhotoUrl?: string;
  avatarUrl?: string;
  coverUrl?: string;
  isOpenNow?: boolean;
  hasReliableHours?: boolean;
  openStatus?: 'OPEN' | 'CLOSED' | 'UNKNOWN' | string;
  openStatusLabel?: string;
  openingHours?: string;
  isVerified?: boolean;
  isPartner?: boolean;
  verificationStatus?: string;
  checkInCount?: number;
  viewCount?: number;
  favoriteCount?: number;
  amenities?: string[];
  studentDiscountNote?: string;
  bestForTags?: string[];
  universityId?: string;
  universityShortName?: string;
  categoryIds?: string[];
  categoryNames?: string[];
  tags?: PlaceTagSummary[];
  groupFriendly?: boolean;
  studyFriendly?: boolean;
  openTime?: string;
  closeTime?: string;
  is24h?: boolean;
  spotType?: string;
  landmarkHint?: string;
  timeSlots?: string[];
  liveStatus?: string;
  liveStatusUpdatedAt?: string;
  liveStatusReporterName?: string;
  activeDeal?: ActiveDealSummary | null;
  featuredDishes?: FeaturedDishSummary[];
  recentReviewSnippets?: ReviewSnippetSummary[];
}

export interface RestaurantDetail {
  placeId: string;
  name: string;
  address?: string;
  district?: string;
  ward?: string;
  city?: string;
  phoneNumber?: string;
  website?: string;
  latitude?: number;
  longitude?: number;
  ratingAverage?: number;
  reviewCount?: number;
  priceMin?: number;
  priceMax?: number;
  avgPricePerPerson?: number;
  openingHours?: string;
  isOpenNow?: boolean;
  type?: string;
  cuisine?: string;
  description?: string;
  verificationStatus?: string;
  checkInCount?: number;
  viewCount?: number;
  favoriteCount?: number;
  avatarUrl?: string;
  coverUrl?: string;
  amenities?: string[];
  studentDiscountNote?: string;
  bestForTags?: string[];
  universityId?: string;
  universityShortName?: string;
  photos?: string[];
  owner?: {
    ownerId: string;
    fullName: string;
    isVerified?: boolean;
  } | null;
  isFavorited?: boolean;
  activePromotions?: Array<{
    promoId: string;
    code?: string;
    title: string;
    discountValue?: number;
  }>;
  featuredMenuItems?: Array<{
    itemId: string;
    name: string;
    price?: number;
    photoUrl?: string;
    recommendCount?: number;
    isSignature?: boolean;
  }>;
  categoryIds?: string[];
  categoryNames?: string[];
  tags?: PlaceTagSummary[];
  groupFriendly?: boolean;
  studyFriendly?: boolean;
  openTime?: string;
  closeTime?: string;
  is24h?: boolean;
  spotType?: string;
  landmarkHint?: string;
  timeSlots?: string[];
  liveStatus?: string;
  liveStatusUpdatedAt?: string;
  liveStatusReporterName?: string;
  activeDeal?: ActiveDealSummary | null;
  featuredDishes?: FeaturedDishSummary[];
  recentReviewSnippets?: ReviewSnippetSummary[];
}

export interface WeatherData {
  temperature: number;
  humidity?: number;
  condition?: string;
  description?: string;
  cityName?: string;
}

export interface WeatherFoodSuggestionItem {
  itemId?: string;
  itemName?: string;
  price?: number;
  photoUrl?: string;
  placeId: string;
  restaurantName: string;
  distanceKm?: number;
}

export interface WeatherRecommendationResponse {
  weather: WeatherData;
  profile: 'MORNING' | 'COLD_OR_WET' | 'HOT' | 'NEUTRAL' | string;
  recommendationMessage: string;
  suggestions: WeatherFoodSuggestionItem[];
}

export interface StudentMenuItem {
  itemId: string;
  name: string;
  description?: string;
  price?: number;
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

export interface StudentMenuResponse {
  placeId: string;
  placeName?: string;
  totalCategories?: number;
  totalItems?: number;
  categories: Array<{
    categoryId: string;
    name: string;
    sortOrder?: number;
    items: StudentMenuItem[];
  }>;
  uncategorizedItems?: StudentMenuItem[];
}

export interface MenuContributionItem {
  contributionId: string;
  placeId: string;
  placeName?: string;
  categoryName?: string;
  dishName: string;
  price?: number;
  description?: string;
  photoUrl?: string;
  status?: string;
  contributorId?: string;
  contributorName?: string;
  rewardPointsAdded?: number;
  createdAt?: string;
}

export interface PlaceHighlightItem {
  id?: string;
  highlightId?: string;
  placeId: string;
  title: string;
  content?: string;
  coverImageUrl?: string;
  imageUrl?: string;
  mediaUrl?: string;
  mediaType?: 'VIDEO' | 'IMAGE' | string | null;
  sortOrder?: number;
  isActive?: boolean;
  createdAt?: number | string;
}

export interface PlaceContributionItem {
  contributionId: string;
  placeId: string;
  imageUrl: string;
  caption?: string;
  isCover?: boolean;
  status?: string;
  contributorId?: string;
  contributorName?: string;
  rewardPointsAdded?: number;
  createdAt?: string;
}

export interface CampusUniStat {
  universityId: string;
  name: string;
  shortName: string;
  logoUrl?: string;
  checkInCount: number;
  reviewCount: number;
  activityScore: number;
  runnerUpShortName?: string | null;
  pointsToFlip?: number;
}

export interface CampusTerritoryResponse {
  placeId: string;
  windowDays?: number;
  dominantUniversity?: CampusUniStat | null;
  campusBreakdown: CampusUniStat[];
}

export interface CheckInItem {
  checkinId: string;
  placeId: string;
  userId: string;
  userName?: string;
  userAvatar?: string;
  placeName?: string;
  note?: string;
  photoUrl?: string;
  latitude?: number;
  longitude?: number;
  createdAt?: string;
}

export interface ReviewItem {
  reviewId: string;
  placeId: string;
  placeName?: string;
  placeAddress?: string;
  author?: {
    userId: string;
    fullName: string;
    avatarUrl?: string;
    universityName?: string;
    reviewerBadge?: string;
    totalReviews?: number;
  };
  rating: number;
  tasteRating?: number;
  portionRating?: number;
  hygieneRating?: number;
  priceRating?: number;
  spaceRating?: number;
  serviceRating?: number;
  spentAmount?: number;
  orderedItems?: string[];
  diningMode?: 'DINE_IN' | 'TAKEAWAY' | 'DELIVERY' | string;
  visitTimeSlot?: 'MORNING' | 'NOON' | 'EVENING' | 'LATE_NIGHT' | string;
  visitedAt?: string;
  title?: string;
  content: string;
  tags?: string | string[];
  mediaUrls?: string[];
  likeCount?: number;
  saveCount?: number;
  shareCount?: number;
  helpfulCount?: number;
  commentCount?: number;
  isLiked?: boolean;
  isSaved?: boolean;
  isHelpful?: boolean;
  isVerifiedCheckin?: boolean;
  trustScore?: number;
  trustLevel?: 'HIGH' | 'MEDIUM' | 'STANDARD' | string;
  trustBadges?: string[];
  reportCount?: number;
  isReportedByMe?: boolean;
  ownerReply?: string;
  ownerReplyAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface PlaceReviewSummary {
  placeId: string;
  avgRating: number;
  totalReviews: number;
  avgTasteRating?: number;
  avgPortionRating?: number;
  avgHygieneRating?: number;
  avgPriceRating?: number;
  avgSpaceRating?: number;
  avgServiceRating?: number;
  avgSpentAmount?: number;
  verifiedCheckinCount?: number;
  withPhotoCount?: number;
  structuredReviewCount?: number;
  ratingDistribution?: Record<string, number>;
}

export interface CommentItem {
  commentId: string;
  targetId?: string;
  author?: {
    userId: string;
    fullName: string;
    avatarUrl?: string;
  };
  content: string;
  depth?: number;
  replyToUserId?: string;
  replyToUserName?: string;
  likeCount?: number;
  createdAt?: string;
  replies?: CommentItem[];
}

export interface PromotionItem {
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
  isSaved?: boolean;
  myVote?: 'STILL_VALID' | 'EXPIRED' | null;
  createdByName?: string;
  createdByRole?: string;
  startDate?: string;
  endDate?: string;
  isActive?: boolean;
  approvalStatus?: string;
  rejectionReason?: string;
  createdAt?: string;
}

export interface CommunityPost {
  postId: string;
  userId: string;
  authorName: string;
  authorAvatar?: string;
  userBadge?: string;
  title?: string;
  content?: string;
  images?: string[];
  videoUrl?: string;
  thumbnailUrl?: string;
  placeId?: string;
  locationName?: string;
  universityId?: string;
  universityName?: string;
  universityShortName?: string;
  likeCount?: number;
  commentCount?: number;
  shareCount?: number;
  saveCount?: number;
  isLiked?: boolean;
  isSaved?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface FoodBuddyItem {
  requestId: string;
  userId: string;
  userName: string;
  userAvatar?: string;
  universityId?: string;
  universityName?: string;
  universityShortName?: string;
  mealType: 'LUNCH' | 'DINNER' | 'SNACK' | 'COFFEE' | string;
  message: string;
  location?: string;
  placeId?: string;
  status: string;
  interestedCount?: number;
  interested?: boolean;
  myInterestStatus?: string | null;
  pendingCount?: number;
  acceptedCount?: number;
  tempConversationId?: string;
  canAccessGroupChat?: boolean;
  interestedUserIds?: string[];
  createdAt?: string;
}

export interface FoodBuddyInterestItem {
  requestId: string;
  userId: string;
  fullName: string;
  avatarUrl?: string;
  universityName?: string;
  status: 'PENDING' | 'ACCEPTED' | 'DECLINED' | string;
  createdAt?: string;
}

export interface FoodBuddyChatInfo {
  conversationId: string;
  requestId: string;
  title?: string;
  mealType?: string;
  location?: string;
  message?: string;
  status?: string;
  hostId: string;
  hostName: string;
  isHost?: boolean;
  isClosed?: boolean;
  memberCount?: number;
  members: Array<{
    userId: string;
    fullName: string;
    avatarUrl?: string;
    role: 'HOST' | 'MEMBER' | string;
  }>;
}

export interface SquadMember {
  userId: string;
  fullName: string;
  avatarUrl?: string;
  universityName?: string;
  role: 'LEADER' | 'MEMBER' | string;
  joinedAt?: string;
}

export interface FoodieMeetup {
  meetupId: string;
  squadId: string;
  squadName?: string;
  title: string;
  creatorId: string;
  creatorName?: string;
  creatorAvatar?: string;
  placeId?: string;
  placeName?: string;
  placeAddress?: string;
  dateTime: string;
  targetMembers: number;
  currentParticipants: number;
  joined?: boolean;
  status?: string;
  participants?: SquadMember[];
  createdAt?: string;
}

export interface FoodieSquad {
  squadId: string;
  name: string;
  emoji?: string;
  description?: string;
  category?: string;
  location?: string;
  universityId?: string;
  universityShortName?: string;
  memberCount: number;
  maxMembers?: number;
  joined?: boolean;
  creatorId?: string;
  creatorName?: string;
  createdAt?: string;
  rules?: string;
  members?: SquadMember[];
  recentMeetups?: FoodieMeetup[];
}

export interface ChatPreview {
  conversationId: string;
  partnerId: string;
  partnerName: string;
  partnerAvatar?: string;
  partnerUniversity?: string;
  lastMessage?: string;
  lastMessageTimestamp?: number | null;
  unreadCount?: number;
}

export interface ChatMessage {
  messageId: string;
  conversationId: string;
  senderId: string;
  senderName?: string;
  senderAvatar?: string;
  receiverId?: string;
  content: string;
  type?: 'TEXT' | 'IMAGE' | 'LOCATION' | 'PLACE_SHARE' | string;
  read?: boolean;
  createdAt?: string;
}

export interface FriendItem {
  userId: string;
  friendId: string;
  friendName: string;
  friendAvatarUrl?: string;
  status: string;
  establishedAt?: number | string;
}

export interface FollowItem {
  followId: string;
  followerId: string;
  followingId: string;
  followerName?: string;
  followerAvatar?: string;
  followingName?: string;
  followingAvatar?: string;
  createdAt?: string;
}

export interface AiPlaceRecommendation {
  placeId: string;
  placeName: string;
  shortDescription?: string;
  imageUrl?: string;
  rating?: number;
  totalReviews?: number;
  priceRange?: string;
  cuisine?: string;
  address?: string;
  reason?: string;
  latitude?: number;
  longitude?: number;
}

export interface AiChatResponse {
  sessionId?: string;
  message: string;
  recommendations?: AiPlaceRecommendation[];
}

export interface AiHistoryEntry {
  role: 'user' | 'assistant';
  content: string;
  createdAt?: string;
  recommendations?: AiPlaceRecommendation[];
}

export interface TrendingDish {
  itemId: string;
  name: string;
  placeId: string;
  placeName: string;
  price?: number;
  imageUrl?: string;
  recommendCount?: number;
  soldCount?: number;
  mentionCount?: number;
}

export interface DishComparisonItem {
  placeId: string;
  placeName: string;
  placeAddress?: string;
  district?: string;
  placeCoverUrl?: string;
  isOpenNow?: boolean;
  distanceKm?: number | null;
  dishId?: string | null;
  matchedDishName: string;
  dishImageUrl?: string | null;
  recordedPrice: number;
  priceMin?: number;
  priceMax?: number;
  priceSource: 'MENU_ITEM' | 'STUDENT_REVIEW' | 'PLACE_RANGE' | string;
  priceSourceLabel: string;
  priceUpdatedAt?: string | null;
  priceFreshness: 'FRESH' | 'RECENT' | 'NEEDS_UPDATE' | string;
  priceDiffPercent: number;
  isLowestRecorded: boolean;
  avgPortionRating?: number | null;
  portionTier: 'LARGE' | 'MEDIUM' | 'SMALL' | 'UNRATED' | string;
  portionLabel: string;
  portionReviewCount: number;
  avgTasteRating?: number | null;
  avgPriceRating?: number | null;
  placeRating?: number | null;
  totalReviews: number;
  valueForMoneyScore: number;
  valueTier: 'EXCELLENT' | 'GOOD' | 'FAIR' | 'LOW' | string;
  valueLabel: string;
  valueBreakdownNote: string;
}

export interface DishComparisonSummary {
  query: string;
  sampleCount: number;
  averagePrice?: number | null;
  lowestRecordedPrice?: number | null;
  lowestRecordedPlaceId?: string | null;
  lowestRecordedPlaceName?: string | null;
  lowestRecordedUpdatedAt?: string | null;
  highestRecordedPrice?: number | null;
  latestPriceUpdatedAt?: string | null;
  placesWithPortionReviews: number;
  dominantPortionLabel?: string | null;
  bestValuePlaceId?: string | null;
  bestValuePlaceName?: string | null;
  bestValueScore?: number | null;
  hasSufficientDataForLowestClaim: boolean;
  dataConfidenceNote: string;
  items: DishComparisonItem[];
}

export interface PopularCompareDish {
  keyword: string;
  label: string;
  placeCount: number;
  avgPrice?: number | null;
  minPrice?: number | null;
  latestUpdatedAt?: string | null;
}

export interface LeaderboardUser {
  rank: number;
  userId: string;
  userName: string;
  avatarUrl?: string;
  university?: string;
  score: number;
  reviewCount?: number;
  weeklyReviewCount?: number;
  averageReviewRating?: number;
  likeCount?: number;
  approvedPhotoCount?: number;
  checkInCount?: number;
  streak?: number;
}

export interface LeaderboardPlace {
  rank: number;
  restaurantId: string;
  restaurantName: string;
  imageUrl?: string;
  score: number;
  averageRating?: number;
  reviewCount?: number;
  weeklyReviewCount?: number;
  favoriteCount?: number;
  viewCount?: number;
  universityNearby?: string;
  distanceDisplay?: string;
  universityId?: string;
  address?: string;
}

export interface LeaderboardReview {
  rank: number;
  reviewId: string;
  restaurantId: string;
  restaurantName: string;
  userId: string;
  userName: string;
  userAvatar?: string;
  score: number;
  rating: number;
  content: string;
  likeCount?: number;
  commentCount?: number;
  createdAt?: string;
}

export interface LeaderboardPost {
  rank: number;
  postId: string;
  userId: string;
  userName: string;
  userAvatar?: string;
  title?: string;
  content?: string;
  score: number;
  likeCount?: number;
  commentCount?: number;
  createdAt?: string;
}

export interface LeaderboardUniversity {
  rank: number;
  universityId: string;
  name: string;
  shortName: string;
  logoUrl?: string;
  score: number;
  weeklyScore?: number;
  perCapitaScore?: number;
  studentCount?: number;
  placeCount?: number;
  weeklyReviewCount?: number;
  weeklyCheckInCount?: number;
  weeklyPostCount?: number;
  approvedContributionCount?: number;
  mvpUserName?: string;
  gapToNextRank?: number;
  rankingMode?: string;
  description?: string;
}

export interface LeaderboardOverview {
  users: LeaderboardUser[];
  places: LeaderboardPlace[];
  reviews: LeaderboardReview[];
  posts: LeaderboardPost[];
  universities: LeaderboardUniversity[];
}

export interface StudentNotification {
  notificationId: string;
  userId: string;
  senderId?: string;
  title: string;
  content: string;
  type?: string;
  refId?: string;
  refType?: string;
  actionType?: string;
  read?: boolean;
  sendDate?: string;
  createdAt?: string;
  avatarUrl?: string;
}

export interface PointTitleItem {
  titleId: string;
  code: string;
  name: string;
  description?: string;
  minPoints: number;
  badgeIcon?: string;
  badgeColor?: string;
  sortOrder?: number;
  unlocked?: boolean;
  isEquipped?: boolean;
  isHighest?: boolean;
  pointsRemaining?: number;
}

export interface PointTransaction {
  transactionId: string;
  userId: string;
  pointsDelta: number;
  balanceAfter?: number;
  actionType?: string;
  description?: string;
  refId?: string;
  createdAt?: string;
}

export interface PointsSummary {
  userId: string;
  rewardPoints: number;
  totalReviews?: number;
  reviewerBadge?: string;
  currentTitle?: PointTitleItem | null;
  highestTitle?: PointTitleItem | null;
  nextTitle?: PointTitleItem | null;
  pointsToNextTitle?: number;
  progressPercent?: number;
  titles?: PointTitleItem[];
  recentTransactions?: PointTransaction[];
  earnRules?: Array<{ action: string; points: number }>;
}

export interface PublicUserDetail {
  userId: string;
  username?: string;
  email?: string;
  fullName: string;
  avatarUrl?: string;
  bio?: string;
  gender?: string;
  birthDate?: string;
  role?: string;
  status?: string;
  universityId?: string;
  universityName?: string;
  universityShortName?: string;
  rewardPoints?: number;
  totalReviews?: number;
  reviewerBadge?: string;
  createdAt?: string;
}

export interface FavoriteRecord {
  favoriteId: string;
  userId: string;
  targetId: string;
  targetType: 'PLACE' | 'ITEM_FOOD' | 'POST' | 'REVIEW' | 'VIDEO' | string;
  createdAt?: string;
}

export interface SearchHistoryRecord {
  historyId: number;
  userId: string;
  keyword: string;
  placeId?: string;
  createdAt?: number | string;
}

export interface StudentReportItem {
  reportId: number;
  targetType: string;
  targetId: string;
  targetName?: string;
  reportType?: string;
  reportTypeCustom?: string;
  description?: string;
  evidenceImages?: string[];
  status: string;
  adminNote?: string;
  createdAt?: string;
}

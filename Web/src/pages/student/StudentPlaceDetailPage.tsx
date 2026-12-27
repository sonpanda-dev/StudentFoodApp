import React, { useEffect, useId, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Bookmark,
  Camera,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Clock,
  Copy,
  Edit3,
  ExternalLink,
  Flag,
  Globe,
  GraduationCap,
  Heart,
  ImagePlus,
  Loader2,
  MapPin,
  MessageSquare,
  Navigation,
  Phone,
  Play,
  Plus,
  Radio,
  Send,
  Share2,
  Sparkles,
  Star,
  Tag,
  ThumbsDown,
  ThumbsUp,
  Trash2,
  Utensils,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type {
  CampusTerritoryResponse,
  CommentItem,
  PlaceContributionItem,
  PlaceHighlightItem,
  PlaceReviewSummary,
  PromotionItem,
  RestaurantDetail,
  ReviewItem,
  StudentMenuResponse,
  TagItem,
} from '../../types/student';
import {
  AccessibleModal,
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  Pagination,
  useToast,
} from '../../components/UiPrimitives';
import { formatPriceRange, formatVnd, getLiveStatusBadge } from '../../components/student/PlaceCard';

const REPORT_REASONS = [
  { value: 'CLOSED', label: 'Quán đã đóng cửa vĩnh viễn' },
  { value: 'WRONG_LOCATION', label: 'Sai địa chỉ / vị trí bản đồ' },
  { value: 'WRONG_NAME', label: 'Sai tên quán hoặc thông tin liên hệ' },
  { value: 'INCORRECT_INFO', label: 'Sai giá, giờ mở cửa hoặc thực đơn' },
  { value: 'DUPLICATE', label: 'Quán bị trùng lặp trên hệ thống' },
  { value: 'OTHER', label: 'Lý do khác' },
];

const FALLBACK_REVIEW_TAGS = [
  'Ngon',
  'Rẻ',
  'Sạch sẽ',
  'Phục vụ nhanh',
  'Đông khách',
  'Gần trường',
  'Không gian đẹp',
  'Đáng thử',
];

const MENU_CATEGORY_PRESETS = ['Món chính', 'Đồ uống', 'Ăn vặt', 'Combo sinh viên', 'Tráng miệng'];

export const StudentPlaceDetailPage: React.FC = () => {
  const { placeId = '' } = useParams();
  const { user, isAuthenticated } = useAuth();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [place, setPlace] = useState<RestaurantDetail | null>(null);
  const [menu, setMenu] = useState<StudentMenuResponse | null>(null);
  const [promotions, setPromotions] = useState<PromotionItem[]>([]);
  const [highlights, setHighlights] = useState<PlaceHighlightItem[]>([]);
  const [contributions, setContributions] = useState<PlaceContributionItem[]>([]);
  const [territory, setTerritory] = useState<CampusTerritoryResponse | null>(null);
  const [placeTags, setPlaceTags] = useState<TagItem[]>([]);
  const [allTags, setAllTags] = useState<TagItem[]>([]);
  const [reviewSummary, setReviewSummary] = useState<PlaceReviewSummary | null>(null);

  // Reviews list & filters
  const [reviews, setReviews] = useState<ReviewItem[]>([]);
  const [reviewPage, setReviewPage] = useState(0);
  const [reviewTotalPages, setReviewTotalPages] = useState(0);
  const [reviewTotalElements, setReviewTotalElements] = useState(0);
  const [reviewStar, setReviewStar] = useState<number | undefined>(undefined);
  const [reviewWithMedia, setReviewWithMedia] = useState(false);
  const [reviewSort, setReviewSort] = useState('newest');
  const [reviewsLoading, setReviewsLoading] = useState(false);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeSection, setActiveSection] = useState<'overview' | 'menu' | 'deals' | 'reviews' | 'photos'>('overview');

  // Gallery / Lightbox / Story viewer
  const [photoIdx, setPhotoIdx] = useState(0);
  const [lightboxUrl, setLightboxUrl] = useState<string | null>(null);
  const [activeStory, setActiveStory] = useState<PlaceHighlightItem | null>(null);

  // Selected menu category tab
  const [selectedMenuCat, setSelectedMenuCat] = useState<string>('ALL');

  // Action busy flags
  const [favBusy, setFavBusy] = useState(false);
  const [checkInBusy, setCheckInBusy] = useState(false);
  const [liveStatusBusy, setLiveStatusBusy] = useState(false);

  // Modals: Write/Edit Review
  const [reviewModalOpen, setReviewModalOpen] = useState(false);
  const [editingReview, setEditingReview] = useState<ReviewItem | null>(null);
  const [revRating, setRevRating] = useState(5);
  const [revTaste, setRevTaste] = useState(5);
  const [revPrice, setRevPrice] = useState(5);
  const [revSpace, setRevSpace] = useState(4);
  const [revService, setRevService] = useState(5);
  const [revSpent, setRevSpent] = useState('');
  const [revTitle, setRevTitle] = useState('');
  const [revContent, setRevContent] = useState('');
  const [revTags, setRevTags] = useState<string[]>([]);
  const [revMedia, setRevMedia] = useState<string[]>([]);
  const [revUploading, setRevUploading] = useState(false);
  const [revSubmitting, setRevSubmitting] = useState(false);
  const [deleteReviewTarget, setDeleteReviewTarget] = useState<ReviewItem | null>(null);

  // Review Comments modal
  const [commentReview, setCommentReview] = useState<ReviewItem | null>(null);
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [commentSending, setCommentSending] = useState(false);

  // Contribute Menu Item modal
  const [menuModalOpen, setMenuModalOpen] = useState(false);
  const [dishCat, setDishCat] = useState('Món chính');
  const [dishName, setDishName] = useState('');
  const [dishPrice, setDishPrice] = useState('');
  const [dishDesc, setDishDesc] = useState('');
  const [dishPhoto, setDishPhoto] = useState('');
  const [dishSaving, setDishSaving] = useState(false);

  // Contribute Photo modal
  const [photoModalOpen, setPhotoModalOpen] = useState(false);
  const [contribPhotoUrl, setContribPhotoUrl] = useState('');
  const [contribCaption, setContribCaption] = useState('');
  const [contribUploading, setContribUploading] = useState(false);
  const [contribSaving, setContribSaving] = useState(false);

  // Contribute Student Deal modal
  const [dealModalOpen, setDealModalOpen] = useState(false);
  const [dealTitle, setDealTitle] = useState('');
  const [dealCode, setDealCode] = useState('');
  const [dealCondition, setDealCondition] = useState('');
  const [dealDiscountType, setDealDiscountType] = useState('PERCENT');
  const [dealDiscountVal, setDealDiscountVal] = useState('');
  const [dealEndDate, setDealEndDate] = useState('');
  const [dealSaving, setDealSaving] = useState(false);

  // Report Place modal
  const [reportModalOpen, setReportModalOpen] = useState(false);
  const [reportReason, setReportReason] = useState('INCORRECT_INFO');
  const [reportDesc, setReportDesc] = useState('');
  const [reportImages, setReportImages] = useState<string[]>([]);
  const [reportSaving, setReportSaving] = useState(false);

  // Suggest Edit modal
  const [editModalOpen, setEditModalOpen] = useState(false);
  const [editName, setEditName] = useState('');
  const [editAddress, setEditAddress] = useState('');
  const [editHours, setEditHours] = useState('');
  const [editPhone, setEditPhone] = useState('');
  const [editReason, setEditReason] = useState('');
  const [editSaving, setEditSaving] = useState(false);

  const revUploadId = useId();
  const photoUploadId = useId();
  const reportUploadId = useId();

  const requireLogin = () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent(`/student/place/${placeId}`)}`);
      return false;
    }
    return true;
  };

  const loadAll = async () => {
    if (!placeId) return;
    setLoading(true);
    setError('');
    try {
      const [
        detail,
        menuRes,
        promoRes,
        hlRes,
        contribRes,
        terrRes,
        pTags,
        revSum,
        globalTags,
      ] = await Promise.all([
        studentApi.getPlaceDetail(placeId),
        studentApi.getPlaceMenu(placeId).catch(() => null),
        studentApi.getPlacePromotions(placeId, true).catch(() => []),
        studentApi.getPlaceHighlights(placeId).catch(() => []),
        studentApi.getPlaceContributions(placeId).catch(() => []),
        studentApi.getCampusTerritory(placeId).catch(() => null),
        studentApi.getPlaceTags(placeId).catch(() => []),
        studentApi.getPlaceReviewSummary(placeId).catch(() => null),
        studentApi.getTags().catch(() => []),
      ]);
      setPlace(detail);
      setMenu(menuRes);
      setPromotions(promoRes);
      setHighlights(hlRes.filter((h) => h.isActive !== false));
      setContributions(contribRes);
      setTerritory(terrRes);
      setPlaceTags(pTags);
      setReviewSummary(revSum);
      setAllTags(globalTags);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const loadReviews = async () => {
    if (!placeId) return;
    setReviewsLoading(true);
    try {
      const res = await studentApi.getPlaceReviews(placeId, {
        rating: reviewStar,
        withMedia: reviewWithMedia || undefined,
        sortBy: reviewSort,
        page: reviewPage,
        size: 10,
      });
      setReviews(res?.content || []);
      setReviewTotalPages(res?.totalPages || 0);
      setReviewTotalElements(res?.totalElements || 0);
    } catch {
      // ignore
    } finally {
      setReviewsLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [placeId]);

  useEffect(() => {
    loadReviews();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [placeId, reviewStar, reviewWithMedia, reviewSort, reviewPage]);

  const galleryPhotos = useMemo(() => {
    const urls: string[] = [];
    if (place?.coverUrl) urls.push(place.coverUrl);
    if (place?.photos) {
      place.photos.forEach((p) => {
        if (p && !urls.includes(p)) urls.push(p);
      });
    }
    contributions.forEach((c) => {
      if (c.imageUrl && !urls.includes(c.imageUrl)) urls.push(c.imageUrl);
    });
    if (urls.length === 0 && place?.avatarUrl) urls.push(place.avatarUrl);
    return urls;
  }, [place, contributions]);

  const handleToggleFavorite = async () => {
    if (!place || !requireLogin()) return;
    setFavBusy(true);
    try {
      const res = await studentApi.toggleFavoritePlace(place.placeId, Boolean(place.isFavorited));
      setPlace((prev) =>
        prev
          ? {
              ...prev,
              isFavorited: Boolean(res?.isFavorited),
              favoriteCount: Math.max(
                0,
                (prev.favoriteCount || 0) + (res?.isFavorited ? 1 : -1)
              ),
            }
          : prev
      );
      showSuccess(res?.isFavorited ? 'Đã lưu quán vào mục Đã lưu.' : 'Đã bỏ lưu quán ăn.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setFavBusy(false);
    }
  };

  const handleCheckIn = async () => {
    if (!place || !requireLogin()) return;
    setCheckInBusy(true);
    try {
      await studentApi.checkInPlace(place.placeId, {
        placeName: place.name,
        latitude: place.latitude,
        longitude: place.longitude,
      });
      setPlace((prev) =>
        prev ? { ...prev, checkInCount: (prev.checkInCount || 0) + 1 } : prev
      );
      const terr = await studentApi.getCampusTerritory(place.placeId).catch(() => null);
      if (terr) setTerritory(terr);
      showSuccess(`Check-in tại "${place.name}" thành công! Đã cộng điểm lãnh địa trường.`);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCheckInBusy(false);
    }
  };

  const handleLiveStatus = async (status: 'SELLING_NOW' | 'SOLD_OUT' | 'CLOSED_TODAY') => {
    if (!place || !requireLogin()) return;
    setLiveStatusBusy(true);
    try {
      const res = await studentApi.reportLiveStatus(place.placeId, status);
      setPlace((prev) =>
        prev
          ? {
              ...prev,
              liveStatus: res?.liveStatus || status,
              liveStatusReporterName: res?.liveStatusReporterName,
              isOpenNow: res?.isOpenNow ?? prev.isOpenNow,
            }
          : prev
      );
      showSuccess(`Đã báo cáo tình trạng bán trực tiếp (+${res?.rewardPointsAdded || 3} điểm)!`);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLiveStatusBusy(false);
    }
  };

  const handleVoteTag = async (tagId: string) => {
    if (!place || !requireLogin()) return;
    try {
      await studentApi.votePlaceTag(place.placeId, tagId);
      const refreshed = await studentApi.getPlaceTags(place.placeId);
      setPlaceTags(refreshed);
      showSuccess('Đã ghi nhận bình chọn nhãn không gian!');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleRecommendDish = async (itemId: string) => {
    if (!requireLogin()) return;
    try {
      const res = await studentApi.toggleRecommendMenuItem(itemId);
      setMenu((prev) => {
        if (!prev) return prev;
        const patch = (list: typeof prev.categories[number]['items']) =>
          list.map((it) =>
            it.itemId === itemId
              ? {
                  ...it,
                  isRecommended: res?.isRecommended,
                  recommendCount: res?.recommendCount,
                  isSignature: res?.isSignature,
                }
              : it
          );
        return {
          ...prev,
          categories: prev.categories.map((c) => ({ ...c, items: patch(c.items) })),
          uncategorizedItems: prev.uncategorizedItems ? patch(prev.uncategorizedItems) : [],
        };
      });
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleSaveDeal = async (promoId: string) => {
    if (!requireLogin()) return;
    try {
      const res = await studentApi.toggleSavePromotion(promoId);
      setPromotions((prev) =>
        prev.map((p) =>
          p.promoId === promoId
            ? { ...p, isSaved: res?.isSaved, saveCount: res?.saveCount }
            : p
        )
      );
      showSuccess(res?.isSaved ? 'Đã lưu ưu đãi vào ví của bạn.' : 'Đã bỏ lưu ưu đãi.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleVoteDeal = async (promoId: string, voteType: 'STILL_VALID' | 'EXPIRED') => {
    if (!requireLogin()) return;
    try {
      const res = await studentApi.votePromotion(promoId, voteType);
      setPromotions((prev) =>
        prev.map((p) =>
          p.promoId === promoId
            ? {
                ...p,
                myVote: res?.myVote,
                confirmCount: res?.confirmCount,
                reportExpiredCount: res?.reportExpiredCount,
                isActive: res?.isActive,
              }
            : p
        )
      );
      showSuccess('Cảm ơn bạn đã xác thực trạng thái ưu đãi!');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleShare = () => {
    const url = window.location.href;
    if (navigator.share) {
      navigator.share({ title: place?.name || 'SFood', url }).catch(() => {});
    } else {
      navigator.clipboard?.writeText(url).then(
        () => showSuccess('Đã sao chép liên kết quán ăn!'),
        () => showError('Không thể sao chép liên kết.')
      );
    }
  };

  // Review helpers
  const openWriteReview = (existing?: ReviewItem) => {
    if (!requireLogin()) return;
    if (existing) {
      setEditingReview(existing);
      setRevRating(existing.rating || 5);
      setRevTaste(existing.tasteRating || 5);
      setRevPrice(existing.priceRating || 5);
      setRevSpace(existing.spaceRating || 4);
      setRevService(existing.serviceRating || 5);
      setRevSpent(existing.spentAmount ? String(existing.spentAmount) : '');
      setRevTitle(existing.title || '');
      setRevContent(existing.content || '');
      setRevTags(existing.tags || []);
      setRevMedia(existing.mediaUrls || []);
    } else {
      setEditingReview(null);
      setRevRating(5);
      setRevTaste(5);
      setRevPrice(5);
      setRevSpace(4);
      setRevService(5);
      setRevSpent('');
      setRevTitle('');
      setRevContent('');
      setRevTags([]);
      setRevMedia([]);
    }
    setReviewModalOpen(true);
  };

  const handleUploadReviewMedia = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;
    const allowed = files.slice(0, Math.max(0, 6 - revMedia.length));
    setRevUploading(true);
    try {
      for (const f of allowed) {
        const url = await studentApi.uploadMedia(f, 'reviews');
        setRevMedia((prev) => [...prev, url]);
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setRevUploading(false);
      e.target.value = '';
    }
  };

  const handleSubmitReview = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place || revContent.trim().length < 5) {
      showError('Nội dung đánh giá cần tối thiểu 5 ký tự.');
      return;
    }
    setRevSubmitting(true);
    try {
      const payload = {
        rating: revRating,
        tasteRating: revTaste,
        priceRating: revPrice,
        spaceRating: revSpace,
        serviceRating: revService,
        spentAmount: revSpent ? Number(revSpent) : undefined,
        title: revTitle.trim() || undefined,
        content: revContent.trim(),
        tags: revTags,
        mediaUrls: revMedia,
      };
      if (editingReview) {
        await studentApi.updateReview(editingReview.reviewId, payload);
        showSuccess('Đã cập nhật đánh giá của bạn.');
      } else {
        const res = await studentApi.createReview(place.placeId, payload);
        showSuccess(
          `Đăng đánh giá thành công!${
            res?.rewardPointsAdded ? ` (+${res.rewardPointsAdded} điểm thưởng)` : ''
          }`
        );
      }
      setReviewModalOpen(false);
      setReviewPage(0);
      await Promise.all([loadReviews(), loadAll()]);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setRevSubmitting(false);
    }
  };

  const handleDeleteReview = async () => {
    if (!deleteReviewTarget) return;
    try {
      await studentApi.deleteReview(deleteReviewTarget.reviewId);
      setDeleteReviewTarget(null);
      showSuccess('Đã xóa đánh giá.');
      await Promise.all([loadReviews(), loadAll()]);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleOpenComments = async (rev: ReviewItem) => {
    setCommentReview(rev);
    setCommentsLoading(true);
    try {
      setComments(await studentApi.getReviewComments(rev.reviewId));
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCommentsLoading(false);
    }
  };

  const handleSendComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!commentReview || !commentText.trim() || !requireLogin()) return;
    setCommentSending(true);
    try {
      await studentApi.addReviewComment(commentReview.reviewId, { content: commentText.trim() });
      setCommentText('');
      setComments(await studentApi.getReviewComments(commentReview.reviewId));
      loadReviews();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCommentSending(false);
    }
  };

  const handleReviewAction = async (rev: ReviewItem, action: 'like' | 'helpful' | 'save') => {
    if (!requireLogin()) return;
    try {
      if (action === 'like') {
        const res = await studentApi.toggleLikeReview(rev.reviewId);
        setReviews((prev) =>
          prev.map((r) =>
            r.reviewId === rev.reviewId
              ? { ...r, isLiked: res?.isLiked, likeCount: res?.likeCount }
              : r
          )
        );
      } else if (action === 'helpful') {
        const res = await studentApi.toggleHelpfulReview(rev.reviewId);
        setReviews((prev) =>
          prev.map((r) =>
            r.reviewId === rev.reviewId
              ? { ...r, isHelpful: res?.isHelpful, helpfulCount: res?.helpfulCount }
              : r
          )
        );
      } else {
        const res = await studentApi.toggleSaveReview(rev.reviewId);
        setReviews((prev) =>
          prev.map((r) =>
            r.reviewId === rev.reviewId
              ? { ...r, isSaved: res?.isSaved, saveCount: res?.saveCount }
              : r
          )
        );
        showSuccess(res?.isSaved ? 'Đã lưu bài đánh giá.' : 'Đã bỏ lưu đánh giá.');
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleSubmitMenuContribution = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place || !dishName.trim() || !dishPrice) return;
    setDishSaving(true);
    try {
      await studentApi.contributeMenuItem(place.placeId, {
        categoryName: dishCat,
        dishName: dishName.trim(),
        price: Number(dishPrice),
        description: dishDesc.trim() || undefined,
        photoUrl: dishPhoto || undefined,
      });
      setMenuModalOpen(false);
      setDishName('');
      setDishPrice('');
      setDishDesc('');
      setDishPhoto('');
      showSuccess('Cảm ơn bạn đã đóng góp món ăn! Chủ quán/Admin sẽ duyệt sớm.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setDishSaving(false);
    }
  };

  const handleSubmitPhotoContribution = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place || !contribPhotoUrl) return;
    setContribSaving(true);
    try {
      await studentApi.contributePlacePhoto(place.placeId, {
        imageUrl: contribPhotoUrl,
        caption: contribCaption.trim() || undefined,
      });
      setPhotoModalOpen(false);
      setContribPhotoUrl('');
      setContribCaption('');
      showSuccess('Đã gửi ảnh đóng góp thành công!');
      setContributions(await studentApi.getPlaceContributions(place.placeId));
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setContribSaving(false);
    }
  };

  const handleSubmitDeal = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place || !dealTitle.trim()) return;
    setDealSaving(true);
    try {
      await studentApi.createStudentPromotion(place.placeId, {
        title: dealTitle.trim(),
        promoCode: dealCode.trim() || undefined,
        conditionText: dealCondition.trim() || undefined,
        discountType: dealDiscountType,
        discountValue: dealDiscountVal ? Number(dealDiscountVal) : 0,
        endDate: dealEndDate || undefined,
      });
      setDealModalOpen(false);
      setDealTitle('');
      setDealCode('');
      setDealCondition('');
      setDealDiscountVal('');
      setDealEndDate('');
      showSuccess('Đã chia sẻ ưu đãi sinh viên thành công!');
      setPromotions(await studentApi.getPlacePromotions(place.placeId, true));
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setDealSaving(false);
    }
  };

  const handleSubmitReport = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place) return;
    setReportSaving(true);
    try {
      await studentApi.createReport({
        targetType: 'PLACE',
        targetId: place.placeId,
        reportType: reportReason,
        description: reportDesc.trim() || undefined,
        evidenceImages: reportImages,
      });
      setReportModalOpen(false);
      setReportDesc('');
      setReportImages([]);
      showSuccess('Đã gửi báo cáo sai phạm tới Quản trị viên.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setReportSaving(false);
    }
  };

  const handleSubmitEditSuggestion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!place) return;
    setEditSaving(true);
    try {
      await studentApi.suggestPlaceEdit(place.placeId, {
        newPlaceName: editName.trim() || undefined,
        newAddress: editAddress.trim() || undefined,
        newOpeningHours: editHours.trim() || undefined,
        newPhone: editPhone.trim() || undefined,
        editReason: editReason.trim() || undefined,
      });
      setEditModalOpen(false);
      showSuccess('Đã gửi đề xuất chỉnh sửa thông tin quán!');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setEditSaving(false);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thông tin chi tiết quán ăn..." />;
  if (error || !place) {
    return (
      <div className="space-y-4">
        <button
          type="button"
          onClick={() => navigate(-1)}
          className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-primary hover:underline"
        >
          <ArrowLeft aria-hidden="true" className="w-4 h-4" /> Quay lại
        </button>
        <AdminErrorBanner message={error || 'Không tìm thấy quán ăn này.'} onRetry={loadAll} />
      </div>
    );
  }

  const status = getLiveStatusBadge(place);
  const reviewTagPool =
    allTags.length > 0 ? allTags.map((t) => t.name) : FALLBACK_REVIEW_TAGS;
  const allMenuCategories = menu?.categories || [];

  return (
    <div className="space-y-5">
      {/* Top breadcrumb & actions */}
      <div className="flex flex-wrap items-center justify-between gap-2">
        <button
          type="button"
          onClick={() => navigate(-1)}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 transition"
        >
          <ArrowLeft aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Quay lại
        </button>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            disabled={favBusy}
            onClick={handleToggleFavorite}
            aria-pressed={Boolean(place.isFavorited)}
            className={`inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full border text-xs font-bold transition ${
              place.isFavorited
                ? 'bg-red-600 border-red-600 text-white'
                : 'bg-sf-surface border-sf-card-border text-sf-on-surface hover:border-sf-primary/50'
            }`}
          >
            <Heart
              aria-hidden="true"
              className={`w-3.5 h-3.5 ${place.isFavorited ? 'fill-white' : ''}`}
            />
            {place.isFavorited ? 'Đã lưu' : 'Lưu quán'}
          </button>

          <button
            type="button"
            disabled={checkInBusy}
            onClick={handleCheckIn}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold hover:opacity-90 disabled:opacity-50 transition tabular-nums"
          >
            {checkInBusy ? (
              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
            ) : (
              <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
            )}
            Check-in ({place.checkInCount || 0})
          </button>

          {place.latitude != null && place.longitude != null && (
            <a
              href={`https://www.google.com/maps/dir/?api=1&destination=${place.latitude},${place.longitude}`}
              target="_blank"
              rel="noreferrer"
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-primary hover:border-sf-primary/50 transition"
            >
              <Navigation aria-hidden="true" className="w-3.5 h-3.5" /> Chỉ đường
            </a>
          )}

          <button
            type="button"
            onClick={handleShare}
            aria-label="Chia sẻ quán"
            className="p-2 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface hover:border-sf-primary/50 transition"
          >
            <Share2 aria-hidden="true" className="w-4 h-4" />
          </button>

          <button
            type="button"
            onClick={() => {
              if (!requireLogin()) return;
              setEditName(place.name);
              setEditAddress(place.address || '');
              setEditHours(place.openingHours || '');
              setEditPhone(place.phoneNumber || '');
              setEditReason('');
              setEditModalOpen(true);
            }}
            title="Đề xuất sửa thông tin"
            className="p-2 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-primary transition"
          >
            <Edit3 aria-hidden="true" className="w-4 h-4" />
          </button>

          <button
            type="button"
            onClick={() => {
              if (!requireLogin()) return;
              setReportModalOpen(true);
            }}
            title="Báo cáo quán ăn"
            className="p-2 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-status-closed transition"
          >
            <Flag aria-hidden="true" className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* =====================================================================
          MOBILE GALLERY CAROUSEL (< 1024px — kept 100% intact)
         ===================================================================== */}
      <div className="lg:hidden space-y-2.5">
        <div className="relative h-64 sm:h-80 rounded-[26px] overflow-hidden border border-sf-card-border bg-sf-surface-variant">
          {galleryPhotos.length > 0 ? (
            <button
              type="button"
              onClick={() => setLightboxUrl(galleryPhotos[photoIdx])}
              className="w-full h-full block"
              aria-label="Xem ảnh toàn màn hình"
            >
              <img
                src={galleryPhotos[photoIdx]}
                alt={place.name}
                fetchPriority="high"
                className="w-full h-full object-cover"
              />
            </button>
          ) : (
            <div className="w-full h-full flex items-center justify-center text-sf-on-surface-variant/40">
              <Utensils aria-hidden="true" className="w-12 h-12" />
            </div>
          )}

          {galleryPhotos.length > 1 && (
            <>
              <button
                type="button"
                aria-label="Ảnh trước"
                onClick={() =>
                  setPhotoIdx((i) => (i - 1 + galleryPhotos.length) % galleryPhotos.length)
                }
                className="absolute left-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/50 text-white flex items-center justify-center hover:bg-black/70"
              >
                <ChevronLeft aria-hidden="true" className="w-5 h-5" />
              </button>
              <button
                type="button"
                aria-label="Ảnh tiếp theo"
                onClick={() => setPhotoIdx((i) => (i + 1) % galleryPhotos.length)}
                className="absolute right-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/50 text-white flex items-center justify-center hover:bg-black/70"
              >
                <ChevronRight aria-hidden="true" className="w-5 h-5" />
              </button>
              <span className="absolute bottom-3 right-3 px-2.5 py-1 rounded-full bg-black/60 text-white text-[11px] font-bold tabular-nums">
                {photoIdx + 1} / {galleryPhotos.length}
              </span>
            </>
          )}
        </div>

        {galleryPhotos.length > 1 && (
          <div className="flex gap-2 overflow-x-auto pb-1">
            {galleryPhotos.slice(0, 12).map((u, i) => (
              <button
                key={i}
                type="button"
                onClick={() => setPhotoIdx(i)}
                className={`shrink-0 w-16 h-12 rounded-xl overflow-hidden border-2 transition ${
                  i === photoIdx ? 'border-sf-primary' : 'border-transparent opacity-70 hover:opacity-100'
                }`}
              >
                <img src={u} alt="" loading="lazy" className="w-full h-full object-cover" />
              </button>
            ))}
          </div>
        )}
      </div>

      {/* =====================================================================
          DESKTOP AIRBNB-STYLE 5-PHOTO BENTO GALLERY (lg+)
         ===================================================================== */}
      <section aria-label="Bộ sưu tập ảnh quán ăn" className="hidden lg:block">
        {galleryPhotos.length === 0 ? (
          <div className="h-[260px] rounded-[28px] border border-sf-outline-variant/65 bg-sf-surface-variant flex flex-col items-center justify-center gap-2 text-sf-on-surface-variant/60">
            <Utensils aria-hidden="true" className="w-12 h-12" />
            <span className="text-xs font-bold">Chưa có ảnh quán ăn</span>
          </div>
        ) : galleryPhotos.length === 1 ? (
          <button
            type="button"
            onClick={() => setLightboxUrl(galleryPhotos[0])}
            aria-label="Xem ảnh toàn màn hình"
            className="w-full h-[390px] rounded-[28px] overflow-hidden border border-sf-outline-variant/65 bg-sf-surface-variant block group shadow-sm"
          >
            <img
              src={galleryPhotos[0]}
              alt={place.name}
              fetchPriority="high"
              className="w-full h-full object-cover group-hover:scale-[1.02] transition duration-300"
            />
          </button>
        ) : galleryPhotos.length === 2 ? (
          <div className="grid grid-cols-2 gap-2.5 h-[390px] rounded-[28px] overflow-hidden border border-sf-outline-variant/65 shadow-sm">
            {galleryPhotos.slice(0, 2).map((u, idx) => (
              <button
                key={idx}
                type="button"
                onClick={() => setLightboxUrl(u)}
                aria-label={`Xem ảnh ${idx + 1} toàn màn hình`}
                className="relative w-full h-full overflow-hidden group bg-sf-surface-variant"
              >
                <img
                  src={u}
                  alt={`${place.name} - ảnh ${idx + 1}`}
                  fetchPriority={idx === 0 ? 'high' : 'auto'}
                  className="w-full h-full object-cover group-hover:scale-[1.03] transition duration-300"
                />
              </button>
            ))}
          </div>
        ) : (
          <div className="relative grid grid-cols-4 grid-rows-2 gap-2.5 h-[400px] rounded-[28px] overflow-hidden border border-sf-outline-variant/65 shadow-sm bg-sf-surface-variant">
            {/* Primary Large Tile (Left 2 cols x 2 rows) */}
            <button
              type="button"
              onClick={() => setLightboxUrl(galleryPhotos[0])}
              aria-label="Xem ảnh chính toàn màn hình"
              className="col-span-2 row-span-2 relative w-full h-full overflow-hidden group"
            >
              <img
                src={galleryPhotos[0]}
                alt={place.name}
                fetchPriority="high"
                className="w-full h-full object-cover group-hover:scale-[1.03] transition duration-300"
              />
            </button>

            {/* Right 2x2 Sub-grid (up to 4 thumbnails) */}
            {galleryPhotos.slice(1, 5).map((u, idx, arr) => {
              const isLast = idx === arr.length - 1;
              const extraCount = galleryPhotos.length - 5;
              const spanClass =
                arr.length === 2
                  ? 'col-span-2 row-span-1'
                  : arr.length === 3 && idx === 2
                  ? 'col-span-2 row-span-1'
                  : 'col-span-1 row-span-1';

              return (
                <button
                  key={idx}
                  type="button"
                  onClick={() => setLightboxUrl(u)}
                  aria-label={`Xem ảnh ${idx + 2} toàn màn hình`}
                  className={`${spanClass} relative w-full h-full overflow-hidden group`}
                >
                  <img
                    src={u}
                    alt={`${place.name} - ảnh ${idx + 2}`}
                    loading="lazy"
                    className="w-full h-full object-cover group-hover:scale-[1.04] transition duration-300"
                  />
                  {isLast && extraCount > 0 && (
                    <span className="absolute inset-0 bg-black/45 text-white text-sm font-extrabold flex items-center justify-center">
                      +{extraCount} ảnh nữa
                    </span>
                  )}
                </button>
              );
            })}

            <button
              type="button"
              onClick={() => setActiveSection('photos')}
              className="absolute bottom-4 right-4 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-white/95 text-[#161816] text-xs font-extrabold shadow-md hover:bg-white transition"
            >
              <Camera aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Tất cả {galleryPhotos.length} ảnh
            </button>
          </div>
        )}
      </section>

      {/* =====================================================================
          12-COLUMN EDITORIAL WORKSPACE:
          Mobile: Core Info Card on top (order-1), Tabs & Content below (order-2)
          Desktop (lg+): Left 8 cols Tabs/Content (order-1), Right 4 cols Sticky Info Card (order-2)
         ===================================================================== */}
      <div className="flex flex-col lg:grid lg:grid-cols-12 gap-5 lg:gap-6 items-start">
        {/* Core Info Card (Top on Mobile, Sticky Right 4-Col Sidebar on Desktop) */}
        <AdminCard className="w-full order-1 lg:order-2 lg:col-span-4 lg:sticky lg:top-[88px] p-5 sm:p-6 space-y-4">
          <div className="flex flex-wrap items-center gap-2">
            <span
              className="px-2.5 py-0.5 rounded-full text-xs font-bold"
              style={{ backgroundColor: status.bg, color: status.color }}
            >
              {status.label}
            </span>
            {place.type && (
              <span className="px-2.5 py-0.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-primary">
                {place.type}
              </span>
            )}
            {place.universityShortName && (
              <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold">
                <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                Gần {place.universityShortName}
              </span>
            )}
          </div>

          <div className="flex items-start justify-between gap-2">
            <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface leading-tight">
              {place.name}
            </h1>
            {place.owner?.isVerified && (
              <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-primary/10 text-sf-primary text-[11px] font-bold shrink-0">
                <CheckCircle2 aria-hidden="true" className="w-3.5 h-3.5" /> Chính chủ
              </span>
            )}
          </div>

          {/* Rating & Price Row */}
          <div className="flex flex-wrap items-center gap-4 text-sm tabular-nums">
            <button
              type="button"
              onClick={() => setActiveSection('reviews')}
              className="inline-flex items-center gap-1.5 font-extrabold text-amber-700 dark:text-amber-400 hover:underline"
            >
              <Star aria-hidden="true" className="w-4 h-4 fill-amber-400 text-amber-500" />
              {Number(place.ratingAverage || 0).toFixed(1)}
              <span className="text-xs font-medium text-sf-on-surface-variant">
                ({place.reviewCount || 0} đánh giá)
              </span>
            </button>
            <span className="font-extrabold text-sf-primary">
              {formatPriceRange(place.priceMin, place.priceMax, place.avgPricePerPerson)}
            </span>
          </div>

          {/* Info rows */}
          <div className="space-y-2 text-xs text-sf-on-surface">
            <p className="flex items-start gap-2">
              <MapPin aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0 mt-0.5" />
              <span>{place.address || place.landmarkHint || 'Đang cập nhật địa chỉ'}</span>
            </p>
            {place.openingHours && (
              <p className="flex items-center gap-2">
                <Clock aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <span>{place.openingHours}</span>
              </p>
            )}
            {place.phoneNumber && (
              <p className="flex items-center gap-2">
                <Phone aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <a href={`tel:${place.phoneNumber}`} className="font-bold text-sf-primary hover:underline tabular-nums">
                  {place.phoneNumber}
                </a>
              </p>
            )}
            {place.website && (
              <p className="flex items-center gap-2">
                <Globe aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <a
                  href={place.website.startsWith('http') ? place.website : `https://${place.website}`}
                  target="_blank"
                  rel="noreferrer"
                  className="font-semibold text-sf-primary hover:underline inline-flex items-center gap-1 truncate"
                >
                  {place.website} <ExternalLink aria-hidden="true" className="w-3 h-3" />
                </a>
              </p>
            )}
          </div>

          {place.description && (
            <p className="text-xs text-sf-on-surface-variant leading-relaxed bg-sf-soft/50 rounded-2xl p-3.5">
              {place.description}
            </p>
          )}

          {/* Amenities */}
          {place.amenities && place.amenities.length > 0 && (
            <div className="flex flex-wrap gap-1.5">
              {place.amenities.map((am) => (
                <span
                  key={am}
                  className="px-2.5 py-1 rounded-full bg-sf-surface-variant/70 text-sf-on-surface text-[11px] font-semibold"
                >
                  {am}
                </span>
              ))}
            </div>
          )}

          {/* Desktop Quick Primary CTAs inside Sticky Sidebar */}
          <div className="hidden lg:grid lg:grid-cols-2 gap-2.5 pt-1">
            <button
              type="button"
              disabled={checkInBusy}
              onClick={handleCheckIn}
              className="h-11 rounded-2xl sf-gradient-btn text-white text-xs font-extrabold flex items-center justify-center gap-1.5 shadow-sm hover:opacity-95 disabled:opacity-50 transition tabular-nums"
            >
              {checkInBusy ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <MapPin aria-hidden="true" className="w-4 h-4" />
              )}
              Check-in ({place.checkInCount || 0})
            </button>
            {place.latitude != null && place.longitude != null ? (
              <a
                href={`https://www.google.com/maps/dir/?api=1&destination=${place.latitude},${place.longitude}`}
                target="_blank"
                rel="noreferrer"
                className="h-11 rounded-2xl border-2 border-sf-primary text-sf-primary text-xs font-extrabold flex items-center justify-center gap-1.5 hover:bg-sf-soft transition"
              >
                <Navigation aria-hidden="true" className="w-4 h-4" /> Chỉ đường
              </a>
            ) : (
              <button
                type="button"
                onClick={() => openWriteReview()}
                className="h-11 rounded-2xl border-2 border-sf-primary text-sf-primary text-xs font-extrabold flex items-center justify-center gap-1.5 hover:bg-sf-soft transition"
              >
                <Star aria-hidden="true" className="w-4 h-4" /> Viết đánh giá
              </button>
            )}
          </div>

          {/* Crowdsourced Live Status */}
          <div className="pt-2 border-t border-sf-outline-variant/60 space-y-2">
            <p className="text-[11px] font-bold text-sf-on-surface-variant flex items-center gap-1.5">
              <Radio aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Cập nhật nhanh tình trạng mở bán (+3đ):
            </p>
            <div className="flex flex-wrap gap-1.5">
              <button
                type="button"
                disabled={liveStatusBusy}
                onClick={() => handleLiveStatus('SELLING_NOW')}
                className="px-3 py-1 rounded-full text-[11px] font-bold disabled:opacity-50"
                style={{
                  backgroundColor: 'var(--sf-status-open-container)',
                  color: 'var(--sf-status-open)',
                }}
              >
                Đang bán
              </button>
              <button
                type="button"
                disabled={liveStatusBusy}
                onClick={() => handleLiveStatus('SOLD_OUT')}
                className="px-3 py-1 rounded-full text-[11px] font-bold disabled:opacity-50"
                style={{
                  backgroundColor: 'var(--sf-status-pending-container)',
                  color: 'var(--sf-status-pending)',
                }}
              >
                Hết món
              </button>
              <button
                type="button"
                disabled={liveStatusBusy}
                onClick={() => handleLiveStatus('CLOSED_TODAY')}
                className="px-3 py-1 rounded-full text-[11px] font-bold disabled:opacity-50"
                style={{
                  backgroundColor: 'var(--sf-status-closed-container)',
                  color: 'var(--sf-status-closed)',
                }}
              >
                Nghỉ hôm nay
              </button>
            </div>
          </div>
        </AdminCard>

        {/* Left 8-Col Editorial Column (Below Info Card on Mobile, Left Main Column on Desktop) */}
        <div className="w-full order-2 lg:order-1 lg:col-span-8 space-y-5 min-w-0">

      {/* Highlights / Stories Strip */}
      {highlights.length > 0 && (
        <section className="space-y-2.5">
          <h2 className="text-sm font-bold text-sf-on-surface flex items-center gap-1.5">
            <Sparkles aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Tin nổi bật của quán
          </h2>
          <div className="flex gap-3 overflow-x-auto pb-1">
            {highlights.map((hl, i) => {
              const thumb = hl.coverImageUrl || hl.imageUrl || hl.mediaUrl;
              const isVideo = hl.mediaType === 'VIDEO';
              return (
                <button
                  key={hl.id || hl.highlightId || i}
                  type="button"
                  onClick={() => setActiveStory(hl)}
                  className="shrink-0 w-28 space-y-1.5 text-center group"
                >
                  <div className="relative w-28 h-36 rounded-2xl overflow-hidden border-2 border-sf-primary p-0.5 bg-sf-surface">
                    {thumb ? (
                      <img
                        src={thumb}
                        alt={hl.title}
                        loading="lazy"
                        className="w-full h-full object-cover rounded-[13px] group-hover:scale-105 transition"
                      />
                    ) : (
                      <div className="w-full h-full rounded-[13px] bg-sf-soft flex items-center justify-center text-sf-primary">
                        <Sparkles aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    {isVideo && (
                      <span className="absolute inset-0 flex items-center justify-center bg-black/25">
                        <span className="w-8 h-8 rounded-full bg-white/90 text-sf-primary flex items-center justify-center">
                          <Play aria-hidden="true" className="w-4 h-4 fill-current" />
                        </span>
                      </span>
                    )}
                  </div>
                  <p className="text-[11px] font-bold text-sf-on-surface line-clamp-1">{hl.title}</p>
                </button>
              );
            })}
          </div>
        </section>
      )}

      {/* Section Tabs */}
      <div
        role="tablist"
        aria-label="Mục chi tiết quán ăn"
        className="flex items-center gap-2 overflow-x-auto pb-1"
      >
        {[
          { key: 'overview', label: 'Tổng quan & Lãnh địa' },
          { key: 'menu', label: `Thực đơn (${menu?.totalItems || 0})` },
          { key: 'deals', label: `Ưu đãi SV (${promotions.length})` },
          { key: 'reviews', label: `Đánh giá (${reviewTotalElements || place.reviewCount || 0})` },
          { key: 'photos', label: `Ảnh cộng đồng (${contributions.length})` },
        ].map((t) => (
          <button
            key={t.key}
            type="button"
            role="tab"
            aria-selected={activeSection === t.key}
            onClick={() => setActiveSection(t.key as typeof activeSection)}
            className={`shrink-0 px-4 py-2 rounded-full text-xs font-bold transition tabular-nums ${
              activeSection === t.key
                ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {/* TAB 1: OVERVIEW, CAMPUS TERRITORY & TAG VOTING */}
      {activeSection === 'overview' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          {/* Campus Territory */}
          <AdminCard className="p-5 space-y-4">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <GraduationCap aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                <h2 className="text-base font-bold text-sf-on-surface">Lãnh địa trường học</h2>
              </div>
              <button
                type="button"
                disabled={checkInBusy}
                onClick={handleCheckIn}
                className="px-3 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90"
              >
                Check-in đóng góp
              </button>
            </div>

            {territory?.dominantUniversity ? (
              <div className="space-y-3">
                <div className="rounded-2xl bg-sf-primary-container/50 p-4 space-y-1">
                  <p className="text-[11px] font-bold uppercase text-sf-primary">
                    Trường đang chiếm lĩnh quán này (30 ngày qua)
                  </p>
                  <p className="text-base font-extrabold text-sf-on-surface">
                    {territory.dominantUniversity.shortName} — {territory.dominantUniversity.name}
                  </p>
                  <p className="text-xs text-sf-on-surface-variant tabular-nums">
                    {territory.dominantUniversity.checkInCount} check-in ·{' '}
                    {territory.dominantUniversity.reviewCount} đánh giá ·{' '}
                    <strong>{territory.dominantUniversity.activityScore} điểm</strong>
                    {territory.dominantUniversity.runnerUpShortName &&
                      territory.dominantUniversity.pointsToFlip != null && (
                        <>
                          {' '}
                          (Cần +{territory.dominantUniversity.pointsToFlip} điểm để{' '}
                          {territory.dominantUniversity.runnerUpShortName} lật ngược!)
                        </>
                      )}
                  </p>
                </div>

                {territory.campusBreakdown.length > 0 && (
                  <div className="space-y-2">
                    {territory.campusBreakdown.slice(0, 5).map((cb) => {
                      const maxScore = Math.max(
                        1,
                        ...territory.campusBreakdown.map((x) => x.activityScore || 0)
                      );
                      const pct = Math.round(((cb.activityScore || 0) / maxScore) * 100);
                      return (
                        <div key={cb.universityId} className="space-y-1">
                          <div className="flex justify-between text-xs">
                            <span className="font-bold text-sf-on-surface">{cb.shortName || cb.name}</span>
                            <span className="text-sf-on-surface-variant tabular-nums">
                              {cb.activityScore} điểm
                            </span>
                          </div>
                          <div className="h-2 rounded-full bg-sf-surface-variant overflow-hidden">
                            <div
                              className="h-full rounded-full bg-sf-primary"
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            ) : (
              <p className="text-xs text-sf-on-surface-variant py-4">
                Chưa có trường đại học nào chiếm lĩnh quán này. Hãy là người đầu tiên Check-in!
              </p>
            )}
          </AdminCard>

          {/* Tag Voting */}
          <AdminCard className="p-5 space-y-4">
            <div>
              <h2 className="text-base font-bold text-sf-on-surface">
                Đặc điểm không gian (Sinh viên bình chọn)
              </h2>
              <p className="text-xs text-sf-on-surface-variant mt-0.5">
                Bấm vào thẻ để xác nhận đặc điểm đúng với trải nghiệm thực tế của bạn
              </p>
            </div>
            {placeTags.length === 0 && allTags.length === 0 ? (
              <p className="text-xs text-sf-on-surface-variant">Chưa có nhãn bình chọn nào.</p>
            ) : (
              <div className="flex flex-wrap gap-2">
                {(placeTags.length > 0 ? placeTags : allTags.slice(0, 12)).map((t) => (
                  <button
                    key={t.tagId}
                    type="button"
                    onClick={() => handleVoteTag(t.tagId)}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary hover:text-sf-primary transition tabular-nums"
                  >
                    <span>{t.name}</span>
                    <span className="px-1.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px]">
                      +{t.voteCount || 0}
                    </span>
                  </button>
                ))}
              </div>
            )}
          </AdminCard>
        </div>
      )}

      {/* TAB 2: MENU */}
      {activeSection === 'menu' && (
        <AdminCard className="p-5 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-base font-bold text-sf-on-surface">Thực đơn quán ăn</h2>
              <p className="text-xs text-sf-on-surface-variant">
                Bấm đề cử món ngon nhất để gắn nhãn &ldquo;Món tủ&rdquo; cho sinh viên khác
              </p>
            </div>
            <button
              type="button"
              onClick={() => {
                if (requireLogin()) setMenuModalOpen(true);
              }}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90"
            >
              <Plus aria-hidden="true" className="w-3.5 h-3.5" /> Đóng góp món ăn
            </button>
          </div>

          {allMenuCategories.length > 1 && (
            <div className="flex gap-2 overflow-x-auto pb-1">
              <button
                type="button"
                onClick={() => setSelectedMenuCat('ALL')}
                className={`shrink-0 px-3 py-1.5 rounded-full text-xs font-bold ${
                  selectedMenuCat === 'ALL'
                    ? 'bg-sf-primary text-sf-on-primary'
                    : 'bg-sf-soft text-sf-on-surface-variant'
                }`}
              >
                Tất cả
              </button>
              {allMenuCategories.map((c) => (
                <button
                  key={c.categoryId}
                  type="button"
                  onClick={() => setSelectedMenuCat(c.categoryId)}
                  className={`shrink-0 px-3 py-1.5 rounded-full text-xs font-bold ${
                    selectedMenuCat === c.categoryId
                      ? 'bg-sf-primary text-sf-on-primary'
                      : 'bg-sf-soft text-sf-on-surface-variant'
                  }`}
                >
                  {c.name} ({c.items.length})
                </button>
              ))}
            </div>
          )}

          {(!menu || (allMenuCategories.length === 0 && !(menu.uncategorizedItems?.length))) ? (
            <EmptyState
              title="Chưa có thực đơn chi tiết"
              subtitle="Hãy đóng góp món bạn đã ăn để cộng đồng sinh viên cùng tham khảo giá nhé!"
            />
          ) : (
            <div className="space-y-6">
              {allMenuCategories
                .filter((c) => selectedMenuCat === 'ALL' || c.categoryId === selectedMenuCat)
                .map((cat) => (
                  <div key={cat.categoryId} className="space-y-3">
                    <h3 className="text-sm font-bold text-sf-primary">{cat.name}</h3>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                      {cat.items.map((item) => (
                        <div
                          key={item.itemId}
                          className="p-3 rounded-2xl border border-sf-card-border bg-sf-soft/35 flex items-center gap-3"
                        >
                          {item.imageUrl ? (
                            <img
                              src={item.imageUrl}
                              alt={item.name}
                              loading="lazy"
                              className="w-16 h-16 rounded-xl object-cover shrink-0 border border-sf-outline-variant/50"
                            />
                          ) : (
                            <div className="w-16 h-16 rounded-xl bg-sf-surface-variant text-sf-on-surface-variant/50 flex items-center justify-center shrink-0">
                              <Utensils aria-hidden="true" className="w-5 h-5" />
                            </div>
                          )}
                          <div className="min-w-0 flex-1 space-y-1">
                            <div className="flex items-center gap-1.5">
                              <p className="text-sm font-bold text-sf-on-surface truncate">
                                {item.name}
                              </p>
                              {item.isSignature && (
                                <span className="px-2 py-0.5 rounded-full bg-amber-500/15 text-amber-700 dark:text-amber-400 text-[10px] font-bold shrink-0">
                                  Món tủ
                                </span>
                              )}
                            </div>
                            {item.description && (
                              <p className="text-xs text-sf-on-surface-variant line-clamp-1">
                                {item.description}
                              </p>
                            )}
                            <div className="flex items-center justify-between pt-0.5">
                              <div className="flex items-baseline gap-2 tabular-nums">
                                <span className="text-sm font-extrabold text-sf-primary">
                                  {item.price ? formatVnd(item.price) : 'Liên hệ'}
                                </span>
                                {item.originalPrice && item.price && item.originalPrice > item.price && (
                                  <span className="text-[11px] line-through text-sf-on-surface-variant">
                                    {formatVnd(item.originalPrice)}
                                  </span>
                                )}
                              </div>
                              <button
                                type="button"
                                aria-pressed={Boolean(item.isRecommended)}
                                onClick={() => handleRecommendDish(item.itemId)}
                                className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold transition tabular-nums ${
                                  item.isRecommended
                                    ? 'bg-sf-primary text-sf-on-primary'
                                    : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant hover:text-sf-primary'
                                }`}
                              >
                                <ThumbsUp aria-hidden="true" className="w-3 h-3" />
                                {item.recommendCount || 0}
                              </button>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
            </div>
          )}
        </AdminCard>
      )}

      {/* TAB 3: STUDENT DEALS */}
      {activeSection === 'deals' && (
        <AdminCard className="p-5 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-base font-bold text-sf-on-surface">
                Ưu đãi &amp; Khuyến mãi sinh viên
              </h2>
              <p className="text-xs text-sf-on-surface-variant">
                Xác thực ưu đãi còn hạn để giúp cộng đồng sinh viên tránh bị hớ
              </p>
            </div>
            <button
              type="button"
              onClick={() => {
                if (requireLogin()) setDealModalOpen(true);
              }}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90"
            >
              <Plus aria-hidden="true" className="w-3.5 h-3.5" /> Chia sẻ ưu đãi
            </button>
          </div>

          {promotions.length === 0 ? (
            <EmptyState
              title="Quán hiện chưa có ưu đãi nào"
              subtitle="Nếu bạn thấy quán đang có ưu đãi sinh viên tại quầy, hãy chia sẻ ngay!"
            />
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {promotions.map((deal) => (
                <div
                  key={deal.promoId}
                  className="p-4 rounded-2xl border border-sf-card-border bg-sf-soft/45 space-y-3"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div className="space-y-1">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <span className="px-2.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold">
                          {deal.discountType === 'PERCENT' || deal.discountType === 'PERCENTAGE'
                            ? `Giảm ${deal.discountValue || 0}%`
                            : deal.discountValue
                            ? `Giảm ${formatVnd(deal.discountValue)}`
                            : deal.dealTag || 'Ưu đãi SV'}
                        </span>
                        <span className="text-[11px] font-semibold text-sf-on-surface-variant">
                          {deal.createdByRole === 'OWNER' ? 'Chủ quán đăng' : 'Cộng đồng chia sẻ'}
                        </span>
                      </div>
                      <h3 className="text-sm font-bold text-sf-on-surface">{deal.title}</h3>
                      {deal.conditionText && (
                        <p className="text-xs text-sf-on-surface-variant">{deal.conditionText}</p>
                      )}
                      {deal.endDate && (
                        <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          Hết hạn: {formatDateTime(deal.endDate)}
                        </p>
                      )}
                    </div>
                    <button
                      type="button"
                      aria-label={deal.isSaved ? 'Bỏ lưu ưu đãi' : 'Lưu ưu đãi'}
                      aria-pressed={Boolean(deal.isSaved)}
                      onClick={() => handleSaveDeal(deal.promoId)}
                      className={`p-2 rounded-full border transition shrink-0 ${
                        deal.isSaved
                          ? 'bg-sf-primary border-sf-primary text-sf-on-primary'
                          : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                      }`}
                    >
                      <Bookmark aria-hidden="true" className="w-4 h-4" />
                    </button>
                  </div>

                  <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/50">
                    {deal.promoCode ? (
                      <button
                        type="button"
                        onClick={() => {
                          navigator.clipboard?.writeText(deal.promoCode || '');
                          showSuccess(`Đã sao chép mã "${deal.promoCode}"`);
                        }}
                        className="inline-flex items-center gap-1 px-3 py-1 rounded-lg bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-primary"
                      >
                        <Copy aria-hidden="true" className="w-3.5 h-3.5" /> {deal.promoCode}
                      </button>
                    ) : (
                      <span className="text-[11px] text-sf-on-surface-variant">Không cần mã</span>
                    )}

                    <div className="flex items-center gap-1.5 tabular-nums">
                      <button
                        type="button"
                        onClick={() => handleVoteDeal(deal.promoId, 'STILL_VALID')}
                        className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold transition ${
                          deal.myVote === 'STILL_VALID'
                            ? 'bg-sf-primary text-sf-on-primary'
                            : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
                        }`}
                      >
                        <ThumbsUp aria-hidden="true" className="w-3 h-3" /> Còn ({deal.confirmCount || 0})
                      </button>
                      <button
                        type="button"
                        onClick={() => handleVoteDeal(deal.promoId, 'EXPIRED')}
                        className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold transition ${
                          deal.myVote === 'EXPIRED'
                            ? 'bg-red-700 text-white'
                            : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
                        }`}
                      >
                        <ThumbsDown aria-hidden="true" className="w-3 h-3" /> Hết ({deal.reportExpiredCount || 0})
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </AdminCard>
      )}

      {/* TAB 4: REVIEWS & COMMENTS */}
      {activeSection === 'reviews' && (
        <div className="space-y-4">
          {/* Summary + Write CTA */}
          <AdminCard className="p-5 flex flex-col md:flex-row md:items-center justify-between gap-5">
            <div className="flex flex-wrap items-center gap-6">
              <div className="text-center">
                <p className="text-4xl font-extrabold text-sf-on-surface tabular-nums">
                  {Number(reviewSummary?.avgRating ?? place.ratingAverage ?? 0).toFixed(1)}
                </p>
                <p className="text-xs text-sf-on-surface-variant tabular-nums">
                  {reviewSummary?.totalReviews ?? place.reviewCount ?? 0} đánh giá
                </p>
              </div>
              {reviewSummary && (
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs tabular-nums">
                  <div className="px-3 py-2 rounded-xl bg-sf-soft">
                    <p className="text-sf-on-surface-variant">Hương vị</p>
                    <p className="font-bold text-sf-on-surface">
                      {Number(reviewSummary.avgTasteRating || 0).toFixed(1)}/5
                    </p>
                  </div>
                  <div className="px-3 py-2 rounded-xl bg-sf-soft">
                    <p className="text-sf-on-surface-variant">Giá cả</p>
                    <p className="font-bold text-sf-on-surface">
                      {Number(reviewSummary.avgPriceRating || 0).toFixed(1)}/5
                    </p>
                  </div>
                  <div className="px-3 py-2 rounded-xl bg-sf-soft">
                    <p className="text-sf-on-surface-variant">Không gian</p>
                    <p className="font-bold text-sf-on-surface">
                      {Number(reviewSummary.avgSpaceRating || 0).toFixed(1)}/5
                    </p>
                  </div>
                  <div className="px-3 py-2 rounded-xl bg-sf-soft">
                    <p className="text-sf-on-surface-variant">Phục vụ</p>
                    <p className="font-bold text-sf-on-surface">
                      {Number(reviewSummary.avgServiceRating || 0).toFixed(1)}/5
                    </p>
                  </div>
                </div>
              )}
            </div>

            <button
              type="button"
              onClick={() => openWriteReview()}
              className="px-5 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold shrink-0"
            >
              Viết đánh giá (+điểm thưởng)
            </button>
          </AdminCard>

          {/* Filters */}
          <div className="flex flex-wrap items-center gap-2">
            {[undefined, 5, 4, 3, 2, 1].map((s) => (
              <button
                key={String(s)}
                type="button"
                onClick={() => {
                  setReviewStar(s);
                  setReviewPage(0);
                }}
                className={`px-3 py-1.5 rounded-full text-xs font-bold tabular-nums transition ${
                  reviewStar === s
                    ? 'bg-sf-primary text-sf-on-primary'
                    : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant'
                }`}
              >
                {s == null ? 'Tất cả sao' : `${s} ★`}
              </button>
            ))}
            <button
              type="button"
              onClick={() => {
                setReviewWithMedia((v) => !v);
                setReviewPage(0);
              }}
              className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
                reviewWithMedia
                  ? 'bg-sf-primary text-sf-on-primary'
                  : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant'
              }`}
            >
              Có hình ảnh/video
            </button>
            <select
              aria-label="Sắp xếp đánh giá"
              value={reviewSort}
              onChange={(e) => {
                setReviewSort(e.target.value);
                setReviewPage(0);
              }}
              className="ml-auto px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-xs font-bold"
            >
              <option value="newest">Mới nhất</option>
              <option value="highest">Điểm cao nhất</option>
              <option value="helpful">Hữu ích nhất</option>
            </select>
          </div>

          <AdminCard className="overflow-hidden">
            {reviewsLoading ? (
              <LoadingSpinner label="Đang tải đánh giá..." />
            ) : reviews.length === 0 ? (
              <EmptyState
                title="Chưa có đánh giá nào"
                subtitle="Hãy là người đầu tiên review quán này cho sinh viên nhé!"
              />
            ) : (
              <div className="divide-y divide-sf-outline-variant/60">
                {reviews.map((rev) => {
                  const isMine = user?.userId && rev.author?.userId === user.userId;
                  return (
                    <div key={rev.reviewId} className="p-5 space-y-3">
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div className="flex items-center gap-3">
                          {rev.author?.avatarUrl ? (
                            <img
                              src={rev.author.avatarUrl}
                              alt={rev.author.fullName}
                              loading="lazy"
                              className="w-10 h-10 rounded-full object-cover border border-sf-card-border"
                            />
                          ) : (
                            <div className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center">
                              {(rev.author?.fullName || 'S').charAt(0).toUpperCase()}
                            </div>
                          )}
                          <div>
                            <div className="flex items-center gap-2">
                              {rev.author?.userId ? (
                                <Link
                                  to={`/student/user/${rev.author.userId}`}
                                  className="text-sm font-bold text-sf-on-surface hover:text-sf-primary"
                                >
                                  {rev.author.fullName}
                                </Link>
                              ) : (
                                <span className="text-sm font-bold text-sf-on-surface">Sinh viên</span>
                              )}
                              {rev.author?.reviewerBadge && (
                                <span className="px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold">
                                  {rev.author.reviewerBadge}
                                </span>
                              )}
                            </div>
                            <div className="flex items-center gap-2 text-[11px] text-sf-on-surface-variant tabular-nums">
                              <span className="inline-flex items-center gap-0.5 font-bold text-amber-700 dark:text-amber-400">
                                <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                                {rev.rating}/5
                              </span>
                              <span>· {formatDateTime(rev.createdAt)}</span>
                              {rev.spentAmount ? <span>· Chi ~{formatVnd(rev.spentAmount)}</span> : null}
                            </div>
                          </div>
                        </div>

                        {isMine && (
                          <div className="flex items-center gap-1.5">
                            <button
                              type="button"
                              onClick={() => openWriteReview(rev)}
                              className="px-2.5 py-1 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold"
                            >
                              Sửa
                            </button>
                            <button
                              type="button"
                              onClick={() => setDeleteReviewTarget(rev)}
                              className="px-2.5 py-1 rounded-full text-[11px] font-bold"
                              style={{ color: 'var(--sf-status-closed)' }}
                            >
                              Xóa
                            </button>
                          </div>
                        )}
                      </div>

                      {rev.title && <p className="text-sm font-bold text-sf-on-surface">{rev.title}</p>}
                      <p className="text-sm text-sf-on-surface leading-relaxed whitespace-pre-wrap">
                        {rev.content}
                      </p>

                      {rev.tags && rev.tags.length > 0 && (
                        <div className="flex flex-wrap gap-1.5">
                          {rev.tags.map((t) => (
                            <span
                              key={t}
                              className="px-2.5 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-semibold"
                            >
                              #{t}
                            </span>
                          ))}
                        </div>
                      )}

                      {rev.mediaUrls && rev.mediaUrls.length > 0 && (
                        <div className="flex flex-wrap gap-2">
                          {rev.mediaUrls.map((url, idx) => (
                            <button
                              key={idx}
                              type="button"
                              onClick={() => setLightboxUrl(url)}
                              className="rounded-xl overflow-hidden border border-sf-outline-variant"
                            >
                              <img
                                src={url}
                                alt={`Ảnh đánh giá ${idx + 1}`}
                                loading="lazy"
                                className="w-20 h-20 object-cover hover:opacity-90"
                              />
                            </button>
                          ))}
                        </div>
                      )}

                      {rev.ownerReply && (
                        <div className="rounded-2xl bg-sf-soft/80 border border-sf-card-border px-4 py-3 text-xs space-y-1">
                          <div className="flex items-center justify-between">
                            <span className="font-bold text-sf-primary">Phản hồi từ Chủ quán</span>
                            {rev.ownerReplyAt && (
                              <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                                {formatDateTime(rev.ownerReplyAt)}
                              </span>
                            )}
                          </div>
                          <p className="text-sf-on-surface">{rev.ownerReply}</p>
                        </div>
                      )}

                      <div className="flex flex-wrap items-center gap-2 pt-1 text-xs tabular-nums">
                        <button
                          type="button"
                          onClick={() => handleReviewAction(rev, 'like')}
                          className={`inline-flex items-center gap-1 px-3 py-1 rounded-full border font-semibold transition ${
                            rev.isLiked
                              ? 'bg-red-600 border-red-600 text-white'
                              : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                          }`}
                        >
                          <Heart aria-hidden="true" className="w-3.5 h-3.5" /> {rev.likeCount || 0}
                        </button>
                        <button
                          type="button"
                          onClick={() => handleReviewAction(rev, 'helpful')}
                          className={`inline-flex items-center gap-1 px-3 py-1 rounded-full border font-semibold transition ${
                            rev.isHelpful
                              ? 'bg-sf-primary border-sf-primary text-sf-on-primary'
                              : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                          }`}
                        >
                          <ThumbsUp aria-hidden="true" className="w-3.5 h-3.5" /> Hữu ích ({rev.helpfulCount || 0})
                        </button>
                        <button
                          type="button"
                          onClick={() => handleOpenComments(rev)}
                          className="inline-flex items-center gap-1 px-3 py-1 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant font-semibold hover:text-sf-primary"
                        >
                          <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" /> Bình luận (
                          {rev.commentCount || 0})
                        </button>
                        <button
                          type="button"
                          onClick={() => handleReviewAction(rev, 'save')}
                          className={`inline-flex items-center gap-1 px-3 py-1 rounded-full border font-semibold transition ${
                            rev.isSaved
                              ? 'bg-sf-primary-container border-sf-primary/40 text-sf-on-primary-container'
                              : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                          }`}
                        >
                          <Bookmark aria-hidden="true" className="w-3.5 h-3.5" /> Lưu
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
            <Pagination
              page={reviewPage}
              totalPages={reviewTotalPages}
              totalElements={reviewTotalElements}
              onPageChange={setReviewPage}
            />
          </AdminCard>
        </div>
      )}

      {/* TAB 5: COMMUNITY PHOTOS */}
      {activeSection === 'photos' && (
        <AdminCard className="p-5 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-base font-bold text-sf-on-surface">Ảnh chụp từ cộng đồng</h2>
              <p className="text-xs text-sf-on-surface-variant">
                Ảnh thực tế món ăn, bảng giá menu và không gian quán
              </p>
            </div>
            <button
              type="button"
              onClick={() => {
                if (requireLogin()) setPhotoModalOpen(true);
              }}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90"
            >
              <Camera aria-hidden="true" className="w-3.5 h-3.5" /> Đóng góp ảnh
            </button>
          </div>

          {contributions.length === 0 ? (
            <EmptyState
              title="Chưa có ảnh cộng đồng"
              subtitle="Chia sẻ ảnh chụp món ăn hoặc menu thực tế của quán để tích điểm thưởng!"
            />
          ) : (
            <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
              {contributions.map((c) => (
                <button
                  key={c.contributionId}
                  type="button"
                  onClick={() => setLightboxUrl(c.imageUrl)}
                  className="group rounded-2xl overflow-hidden border border-sf-card-border bg-sf-surface text-left"
                >
                  <img
                    src={c.imageUrl}
                    alt={c.caption || place.name}
                    loading="lazy"
                    className="w-full h-36 object-cover group-hover:scale-105 transition"
                  />
                  <div className="p-2.5">
                    <p className="text-xs font-semibold text-sf-on-surface line-clamp-1">
                      {c.caption || 'Ảnh thực tế tại quán'}
                    </p>
                    <p className="text-[10px] text-sf-on-surface-variant">
                      {c.contributorName || 'Sinh viên'}
                    </p>
                  </div>
                </button>
              ))}
            </div>
          )}
        </AdminCard>
      )}
        </div>
      </div>

      {/* ===== MODALS ===== */}

      {/* Lightbox */}
      <AccessibleModal
        open={Boolean(lightboxUrl)}
        onClose={() => setLightboxUrl(null)}
        title="Xem ảnh chi tiết"
        maxWidthClass="max-w-3xl"
      >
        {lightboxUrl && (
          <img
            src={lightboxUrl}
            alt="Ảnh phóng to"
            className="w-full max-h-[72dvh] object-contain rounded-2xl bg-black/5"
          />
        )}
      </AccessibleModal>

      {/* Highlight Story Viewer */}
      <AccessibleModal
        open={Boolean(activeStory)}
        onClose={() => setActiveStory(null)}
        title={activeStory?.title || 'Tin nổi bật'}
        maxWidthClass="max-w-lg"
      >
        {activeStory && (
          <div className="space-y-3">
            {activeStory.mediaType === 'VIDEO' && activeStory.mediaUrl ? (
              <video
                src={activeStory.mediaUrl}
                controls
                autoPlay
                className="w-full max-h-[60dvh] rounded-2xl bg-black"
              />
            ) : (activeStory.mediaUrl || activeStory.imageUrl || activeStory.coverImageUrl) ? (
              <img
                src={activeStory.mediaUrl || activeStory.imageUrl || activeStory.coverImageUrl}
                alt={activeStory.title}
                className="w-full max-h-[60dvh] object-contain rounded-2xl bg-sf-surface-variant"
              />
            ) : null}
            {activeStory.content && (
              <p className="text-sm text-sf-on-surface leading-relaxed">{activeStory.content}</p>
            )}
          </div>
        )}
      </AccessibleModal>

      {/* Write / Edit Review Modal */}
      <AccessibleModal
        open={reviewModalOpen}
        onClose={() => {
          if (!revSubmitting) setReviewModalOpen(false);
        }}
        title={editingReview ? 'Chỉnh sửa đánh giá' : `Đánh giá ${place.name}`}
        maxWidthClass="max-w-xl"
      >
        <form onSubmit={handleSubmitReview} className="space-y-4">
          {/* Overall Stars */}
          <div className="flex items-center justify-between gap-3">
            <span className="text-xs font-bold text-sf-on-surface">Đánh giá chung:</span>
            <div className="flex items-center gap-1">
              {[1, 2, 3, 4, 5].map((s) => (
                <button
                  key={s}
                  type="button"
                  aria-label={`${s} sao`}
                  onClick={() => setRevRating(s)}
                  className="p-1"
                >
                  <Star
                    aria-hidden="true"
                    className={`w-7 h-7 transition ${
                      s <= revRating
                        ? 'fill-amber-400 text-amber-500'
                        : 'text-sf-outline-variant'
                    }`}
                  />
                </button>
              ))}
            </div>
          </div>

          {/* Sub-ratings */}
          <div className="grid grid-cols-2 gap-2.5 text-xs">
            {[
              { label: 'Hương vị', val: revTaste, set: setRevTaste },
              { label: 'Giá cả', val: revPrice, set: setRevPrice },
              { label: 'Không gian', val: revSpace, set: setRevSpace },
              { label: 'Phục vụ', val: revService, set: setRevService },
            ].map((item) => (
              <div
                key={item.label}
                className="flex items-center justify-between px-3 py-2 rounded-xl bg-sf-soft/60"
              >
                <span className="font-semibold text-sf-on-surface">{item.label}</span>
                <select
                  aria-label={`Điểm ${item.label}`}
                  value={item.val}
                  onChange={(e) => item.set(Number(e.target.value))}
                  className="bg-sf-surface border border-sf-outline-variant rounded-lg px-2 py-0.5 text-xs font-bold"
                >
                  {[5, 4, 3, 2, 1].map((n) => (
                    <option key={n} value={n}>
                      {n} ★
                    </option>
                  ))}
                </select>
              </div>
            ))}
          </div>

          {/* Dynamic Tag chips */}
          <div className="space-y-1.5">
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Nhãn cảm nhận nhanh:
            </span>
            <div className="flex flex-wrap gap-1.5">
              {reviewTagPool.slice(0, 12).map((tag) => {
                const active = revTags.includes(tag);
                return (
                  <button
                    key={tag}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setRevTags((prev) =>
                        prev.includes(tag) ? prev.filter((x) => x !== tag) : [...prev, tag]
                      )
                    }
                    className={`px-2.5 py-1 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-soft text-sf-on-surface-variant'
                    }`}
                  >
                    #{tag}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <input aria-label="Nhập thông tin"
              value={revTitle}
              onChange={(e) => setRevTitle(e.target.value)}
              placeholder="Tiêu đề ngắn (tùy chọn)"
              className="px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
            />
            <input aria-label="Nhập thông tin"
              type="number"
              min={0}
              step={1000}
              value={revSpent}
              onChange={(e) => setRevSpent(e.target.value)}
              placeholder="Chi phí trung bình / người (VNĐ)"
              className="px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums"
            />
          </div>

          <textarea aria-label="Nhập thông tin"
            required
            minLength={5}
            rows={4}
            value={revContent}
            onChange={(e) => setRevContent(e.target.value)}
            placeholder="Chia sẻ trải nghiệm thực tế về đồ ăn, giá cả, thái độ phục vụ (tối thiểu 5 ký tự)..."
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          />

          {/* Media upload */}
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold text-sf-on-surface-variant">
                Ảnh / Video thực tế ({revMedia.length}/6)
              </span>
              {revMedia.length < 6 && (
                <label
                  htmlFor={revUploadId}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer"
                >
                  {revUploading ? (
                    <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
                  )}
                  Thêm ảnh
                  <input
                    id={revUploadId}
                    type="file"
                    accept="image/*,video/*"
                    multiple
                    disabled={revUploading}
                    onChange={handleUploadReviewMedia}
                    className="sr-only"
                  />
                </label>
              )}
            </div>
            {revMedia.length > 0 && (
              <div className="flex flex-wrap gap-2">
                {revMedia.map((u, idx) => (
                  <div key={idx} className="relative">
                    <img
                      src={u}
                      alt=""
                      className="w-16 h-16 rounded-xl object-cover border border-sf-outline-variant"
                    />
                    <button
                      type="button"
                      aria-label="Xóa ảnh"
                      onClick={() => setRevMedia((prev) => prev.filter((_, i) => i !== idx))}
                      className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-red-700 text-white flex items-center justify-center"
                    >
                      <X aria-hidden="true" className="w-3 h-3" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setReviewModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={revSubmitting}
              className="inline-flex items-center gap-1.5 px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {revSubmitting && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
              {editingReview ? 'Lưu chỉnh sửa' : 'Đăng đánh giá'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Review Comments Modal */}
      <AccessibleModal
        open={Boolean(commentReview)}
        onClose={() => setCommentReview(null)}
        title="Bình luận đánh giá"
        maxWidthClass="max-w-lg"
      >
        <div className="space-y-4">
          {commentsLoading ? (
            <LoadingSpinner label="Đang tải bình luận..." />
          ) : comments.length === 0 ? (
            <p className="text-xs text-sf-on-surface-variant text-center py-6">
              Chưa có bình luận nào. Hãy để lại bình luận đầu tiên!
            </p>
          ) : (
            <div className="space-y-3 max-h-[300px] overflow-y-auto pr-1">
              {comments.map((cm) => (
                <div
                  key={cm.commentId}
                  className="p-3 rounded-2xl bg-sf-soft/60 border border-sf-card-border space-y-1"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-bold text-sf-on-surface">
                      {cm.author?.fullName || 'Sinh viên'}
                    </span>
                    <div className="flex items-center gap-2">
                      <span className="text-[10px] text-sf-on-surface-variant tabular-nums">
                        {formatDateTime(cm.createdAt)}
                      </span>
                      {user?.userId && cm.author?.userId === user.userId && (
                        <button
                          type="button"
                          aria-label="Xóa bình luận"
                          onClick={async () => {
                            try {
                              await studentApi.deleteComment(cm.commentId);
                              if (commentReview) {
                                setComments(await studentApi.getReviewComments(commentReview.reviewId));
                              }
                            } catch (err) {
                              showError(extractErrorMessage(err));
                            }
                          }}
                          className="text-sf-on-surface-variant hover:text-sf-status-closed"
                        >
                          <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                        </button>
                      )}
                    </div>
                  </div>
                  <p className="text-xs text-sf-on-surface">{cm.content}</p>
                </div>
              ))}
            </div>
          )}

          <form onSubmit={handleSendComment} className="flex items-center gap-2 pt-2 border-t border-sf-outline-variant/60">
            <input aria-label="Nhập thông tin"
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
              placeholder="Viết bình luận..."
              className="flex-1 px-3.5 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
            />
            <button
              type="submit"
              disabled={commentSending || !commentText.trim()}
              aria-label="Gửi bình luận"
              className="w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary flex items-center justify-center disabled:opacity-50"
            >
              {commentSending ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <Send aria-hidden="true" className="w-4 h-4" />
              )}
            </button>
          </form>
        </div>
      </AccessibleModal>

      {/* Contribute Menu Item Modal */}
      <AccessibleModal
        open={menuModalOpen}
        onClose={() => setMenuModalOpen(false)}
        title="Đóng góp món ăn vào thực đơn"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSubmitMenuContribution} className="space-y-3.5">
          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
              Nhóm món
            </label>
            <select aria-label="Nhóm món ăn"
              value={dishCat}
              onChange={(e) => setDishCat(e.target.value)}
              className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            >
              {MENU_CATEGORY_PRESETS.map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
          </div>
          <input aria-label="Nhập thông tin"
            required
            value={dishName}
            onChange={(e) => setDishName(e.target.value)}
            placeholder="Tên món ăn (VD: Cơm sườn bì chả) *"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            required
            type="number"
            min={1000}
            step={1000}
            value={dishPrice}
            onChange={(e) => setDishPrice(e.target.value)}
            placeholder="Giá bán (VNĐ) *"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface tabular-nums"
          />
          <textarea aria-label="Nhập thông tin"
            rows={2}
            value={dishDesc}
            onChange={(e) => setDishDesc(e.target.value)}
            placeholder="Mô tả ngắn (tùy chọn)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setMenuModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={dishSaving}
              className="px-5 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
            >
              {dishSaving ? 'Đang gửi...' : 'Gửi đóng góp'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Contribute Photo Modal */}
      <AccessibleModal
        open={photoModalOpen}
        onClose={() => setPhotoModalOpen(false)}
        title="Đóng góp ảnh thực tế"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSubmitPhotoContribution} className="space-y-4">
          <label
            htmlFor={photoUploadId}
            className="w-full py-6 rounded-2xl border-2 border-dashed border-sf-card-border bg-sf-soft/40 flex flex-col items-center justify-center gap-2 cursor-pointer hover:border-sf-primary transition"
          >
            {contribUploading ? (
              <Loader2 aria-hidden="true" className="w-6 h-6 animate-spin text-sf-primary" />
            ) : (
              <Camera aria-hidden="true" className="w-6 h-6 text-sf-primary" />
            )}
            <span className="text-xs font-bold text-sf-on-surface">
              {contribUploading ? 'Đang tải ảnh lên...' : 'Chọn ảnh từ thiết bị'}
            </span>
            <input
              id={photoUploadId}
              type="file"
              accept="image/*"
              disabled={contribUploading}
              onChange={async (e) => {
                const file = e.target.files?.[0];
                if (!file) return;
                setContribUploading(true);
                try {
                  setContribPhotoUrl(await studentApi.uploadMedia(file, 'contributions'));
                } catch (err) {
                  showError(extractErrorMessage(err));
                } finally {
                  setContribUploading(false);
                  e.target.value = '';
                }
              }}
              className="sr-only"
            />
          </label>
          {contribPhotoUrl && (
            <img
              src={contribPhotoUrl}
              alt="Ảnh xem trước"
              className="w-full h-44 object-cover rounded-2xl border border-sf-outline-variant"
            />
          )}
          <input aria-label="Nhập thông tin"
            value={contribCaption}
            onChange={(e) => setContribCaption(e.target.value)}
            placeholder="Mô tả ảnh (VD: Bảng giá menu mới 2026)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setPhotoModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={contribSaving || !contribPhotoUrl}
              className="px-5 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
            >
              {contribSaving ? 'Đang gửi...' : 'Gửi ảnh'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Share Deal Modal */}
      <AccessibleModal
        open={dealModalOpen}
        onClose={() => setDealModalOpen(false)}
        title="Chia sẻ ưu đãi sinh viên tại quán"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSubmitDeal} className="space-y-3.5">
          <input aria-label="Nhập thông tin"
            required
            value={dealTitle}
            onChange={(e) => setDealTitle(e.target.value)}
            placeholder="Tiêu đề ưu đãi (VD: Giảm 10% khi đưa thẻ sinh viên) *"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="grid grid-cols-2 gap-2.5">
            <select aria-label="Loại ưu đãi"
              value={dealDiscountType}
              onChange={(e) => setDealDiscountType(e.target.value)}
              className="px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            >
              <option value="PERCENT">Giảm theo %</option>
              <option value="FIXED">Giảm tiền (VNĐ)</option>
              <option value="FREEBIE">Tặng kèm</option>
              <option value="INFO">Thông tin chung</option>
            </select>
            <input aria-label="Nhập thông tin"
              type="number"
              min={0}
              value={dealDiscountVal}
              onChange={(e) => setDealDiscountVal(e.target.value)}
              placeholder="Giá trị giảm"
              className="px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface tabular-nums"
            />
          </div>
          <input aria-label="Nhập thông tin"
            value={dealCode}
            onChange={(e) => setDealCode(e.target.value)}
            placeholder="Mã ưu đãi nếu có (VD: SFOODSV)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            value={dealCondition}
            onChange={(e) => setDealCondition(e.target.value)}
            placeholder="Điều kiện áp dụng (VD: Xuất trình thẻ sinh viên)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Ngày hết hạn ưu đãi"
            type="date"
            value={dealEndDate}
            onChange={(e) => setDealEndDate(e.target.value)}
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setDealModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={dealSaving}
              className="px-5 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
            >
              {dealSaving ? 'Đang gửi...' : 'Đăng ưu đãi'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Suggest Edit Modal */}
      <AccessibleModal
        open={editModalOpen}
        onClose={() => setEditModalOpen(false)}
        title="Đề xuất chỉnh sửa thông tin quán"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSubmitEditSuggestion} className="space-y-3">
          <input aria-label="Nhập thông tin"
            value={editName}
            onChange={(e) => setEditName(e.target.value)}
            placeholder="Tên quán mới"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            value={editAddress}
            onChange={(e) => setEditAddress(e.target.value)}
            placeholder="Địa chỉ chính xác"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            value={editHours}
            onChange={(e) => setEditHours(e.target.value)}
            placeholder="Giờ mở cửa (VD: 07:00 - 22:00)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            value={editPhone}
            onChange={(e) => setEditPhone(e.target.value)}
            placeholder="Số điện thoại quán"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <textarea aria-label="Nhập thông tin"
            rows={2}
            value={editReason}
            onChange={(e) => setEditReason(e.target.value)}
            placeholder="Lý do chỉnh sửa..."
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setEditModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={editSaving}
              className="px-5 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
            >
              {editSaving ? 'Đang gửi...' : 'Gửi đề xuất'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Report Place Modal */}
      <AccessibleModal
        open={reportModalOpen}
        onClose={() => setReportModalOpen(false)}
        title="Báo cáo quán ăn"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSubmitReport} className="space-y-3.5">
          <div className="space-y-1.5">
            {REPORT_REASONS.map((r) => (
              <label
                key={r.value}
                className="flex items-center gap-2.5 p-2.5 rounded-xl border border-sf-outline-variant/70 cursor-pointer hover:bg-sf-soft/50 text-xs font-semibold"
              >
                <input
                  type="radio"
                  name="reportReason"
                  value={r.value}
                  checked={reportReason === r.value}
                  onChange={() => setReportReason(r.value)}
                />
                <span>{r.label}</span>
              </label>
            ))}
          </div>
          <textarea aria-label="Nhập thông tin"
            rows={3}
            value={reportDesc}
            onChange={(e) => setReportDesc(e.target.value)}
            placeholder="Mô tả chi tiết để Quản trị viên xác minh..."
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex items-center justify-between">
            <span className="text-xs text-sf-on-surface-variant">
              Ảnh minh chứng ({reportImages.length}/5)
            </span>
            <label
              htmlFor={reportUploadId}
              className="px-3 py-1 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary cursor-pointer"
            >
              Tải ảnh
              <input
                id={reportUploadId}
                type="file"
                accept="image/*"
                onChange={async (e) => {
                  const f = e.target.files?.[0];
                  if (!f) return;
                  try {
                    const u = await studentApi.uploadMedia(f, 'reports');
                    setReportImages((prev) => [...prev.slice(0, 4), u]);
                  } catch (err) {
                    showError(extractErrorMessage(err));
                  } finally {
                    e.target.value = '';
                  }
                }}
                className="sr-only"
              />
            </label>
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setReportModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={reportSaving}
              className="px-5 py-2 rounded-full bg-red-700 text-white text-xs font-bold disabled:opacity-50"
            >
              {reportSaving ? 'Đang gửi...' : 'Gửi báo cáo'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      <ConfirmDialog
        open={Boolean(deleteReviewTarget)}
        title="Xóa bài đánh giá?"
        message="Bạn có chắc muốn xóa bài đánh giá này không?"
        confirmLabel="Xóa"
        variant="danger"
        onConfirm={handleDeleteReview}
        onCancel={() => setDeleteReviewTarget(null)}
      />
    </div>
  );
};

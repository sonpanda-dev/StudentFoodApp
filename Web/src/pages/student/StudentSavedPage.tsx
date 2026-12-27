import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Bookmark,
  Copy,
  Film,
  MessageSquare,
  Star,
  Tag,
  ThumbsDown,
  ThumbsUp,
  Trash2,
  Utensils,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type {
  CommunityPost,
  FavoriteRecord,
  PromotionItem,
  RestaurantSummary,
} from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  useToast,
} from '../../components/UiPrimitives';
import { formatVnd, StudentGuestLoginCard, StudentPlaceCard } from '../../components/student/PlaceCard';

type SavedFilter = 'all' | 'places' | 'deals' | 'posts' | 'videos' | 'reviews' | 'foods';

const FILTERS: Array<{ key: SavedFilter; label: string }> = [
  { key: 'all', label: 'Tất cả' },
  { key: 'places', label: 'Quán ăn' },
  { key: 'deals', label: 'Ưu đãi SV' },
  { key: 'posts', label: 'Bài viết' },
  { key: 'videos', label: 'Video' },
  { key: 'reviews', label: 'Đánh giá' },
  { key: 'foods', label: 'Món ăn' },
];

export const StudentSavedPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { showSuccess, showError } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();

  const initialFilter = (searchParams.get('filter') as SavedFilter) || 'all';
  const [filter, setFilter] = useState<SavedFilter>(
    FILTERS.some((f) => f.key === initialFilter) ? initialFilter : 'all'
  );

  const [places, setPlaces] = useState<RestaurantSummary[]>([]);
  const [deals, setDeals] = useState<PromotionItem[]>([]);
  const [posts, setPosts] = useState<CommunityPost[]>([]);
  const [savedVideos, setSavedVideos] = useState<FavoriteRecord[]>([]);
  const [savedReviews, setSavedReviews] = useState<FavoriteRecord[]>([]);
  const [savedFoods, setSavedFoods] = useState<FavoriteRecord[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    if (!isAuthenticated) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const [placePage, myDeals, postPage, vidPage, revPage, foodPage] = await Promise.all([
        studentApi.getFavoritePlaces(0, 30).catch(() => null),
        studentApi.getMyPromotions().catch(() => []),
        studentApi.getSavedPosts(0, 30).catch(() => null),
        studentApi.getFavorites('VIDEO', 0, 30).catch(() => null),
        studentApi.getFavorites('REVIEW', 0, 30).catch(() => null),
        studentApi.getFavorites('ITEM_FOOD', 0, 30).catch(() => null),
      ]);
      setPlaces(placePage?.content || []);
      setDeals(myDeals);
      setPosts(postPage?.content || []);
      setSavedVideos(vidPage?.content || []);
      setSavedReviews(revPage?.content || []);
      setSavedFoods(foodPage?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  const changeFilter = (next: SavedFilter) => {
    setFilter(next);
    setSearchParams(next === 'all' ? {} : { filter: next }, { replace: true });
  };

  const handleUnsavePlace = async (place: RestaurantSummary) => {
    try {
      await studentApi.toggleFavoritePlace(place.placeId, true);
      setPlaces((prev) => prev.filter((p) => p.placeId !== place.placeId));
      showSuccess(`Đã bỏ lưu quán "${place.name}".`);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleUnsaveDeal = async (promoId: string) => {
    try {
      await studentApi.toggleSavePromotion(promoId);
      setDeals((prev) => prev.filter((d) => d.promoId !== promoId));
      showSuccess('Đã bỏ lưu ưu đãi.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleVoteDeal = async (promoId: string, voteType: 'STILL_VALID' | 'EXPIRED') => {
    try {
      const res = await studentApi.votePromotion(promoId, voteType);
      setDeals((prev) =>
        prev.map((d) =>
          d.promoId === promoId
            ? {
                ...d,
                myVote: res?.myVote,
                confirmCount: res?.confirmCount,
                reportExpiredCount: res?.reportExpiredCount,
              }
            : d
        )
      );
      showSuccess('Đã cập nhật đánh giá trạng thái ưu đãi.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleUnsavePost = async (postId: string) => {
    try {
      await studentApi.toggleSavePost(postId);
      setPosts((prev) => prev.filter((p) => p.postId !== postId));
      showSuccess('Đã bỏ lưu bài viết.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleRemoveGenericFav = async (
    targetId: string,
    targetType: 'VIDEO' | 'REVIEW' | 'ITEM_FOOD'
  ) => {
    try {
      await studentApi.toggleFavorite(targetId, targetType);
      if (targetType === 'VIDEO') {
        setSavedVideos((prev) => prev.filter((x) => x.targetId !== targetId));
      } else if (targetType === 'REVIEW') {
        setSavedReviews((prev) => prev.filter((x) => x.targetId !== targetId));
      } else {
        setSavedFoods((prev) => prev.filter((x) => x.targetId !== targetId));
      }
      showSuccess('Đã bỏ lưu mục này.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  if (!isAuthenticated) {
    return (
      <StudentGuestLoginCard
        title="Đăng nhập để xem bộ sưu tập Đã lưu"
        description="Lưu lại quán ruột, mã ưu đãi sinh viên, món ăn ngon, bài viết và video review yêu thích của bạn."
        redirect="/student/saved"
      />
    );
  }

  const totalSaved =
    places.length +
    deals.length +
    posts.length +
    savedVideos.length +
    savedReviews.length +
    savedFoods.length;

  const showPlaces = filter === 'all' || filter === 'places';
  const showDeals = filter === 'all' || filter === 'deals';
  const showPosts = filter === 'all' || filter === 'posts';
  const showVideos = filter === 'all' || filter === 'videos';
  const showReviews = filter === 'all' || filter === 'reviews';
  const showFoods = filter === 'all' || filter === 'foods';

  return (
    <div className="space-y-5">
      <PageHeader
        title="Đã lưu của bạn"
        subtitle={`Quán ăn ruột, ưu đãi sinh viên, bài viết và món ăn đã đánh dấu (${totalSaved} mục)`}
        onRefresh={load}
      />

      <div
        role="tablist"
        aria-label="Lọc mục đã lưu"
        className="flex items-center gap-2 overflow-x-auto pb-1"
      >
        {FILTERS.map((f) => (
          <button
            key={f.key}
            type="button"
            role="tab"
            aria-selected={filter === f.key}
            onClick={() => changeFilter(f.key)}
            className={`shrink-0 px-4 py-2 rounded-full text-xs font-bold transition ${
              filter === f.key
                ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface'
            }`}
          >
            {f.label}
          </button>
        ))}
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      {loading ? (
        <LoadingSpinner label="Đang tải danh sách đã lưu..." />
      ) : totalSaved === 0 ? (
        <EmptyState
          title="Bộ sưu tập Đã lưu đang trống"
          subtitle="Bấm biểu tượng trái tim hoặc lưu trên quán ăn, ưu đãi hay bài viết để xem lại nhanh tại đây."
          action={
            <Link
              to="/student/explore"
              className="px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
            >
              Khám phá quán ngay
            </Link>
          }
        />
      ) : (
        <div className="space-y-7">
          {/* Saved Places */}
          {showPlaces && (places.length > 0 || filter === 'places') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface">
                Quán ăn yêu thích ({places.length})
              </h2>
              {places.length === 0 ? (
                <EmptyState title="Chưa lưu quán ăn nào" />
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                  {places.map((p) => (
                    <StudentPlaceCard
                      key={p.placeId}
                      place={p}
                      isFavorited
                      onFavoriteToggle={handleUnsavePlace}
                    />
                  ))}
                </div>
              )}
            </section>
          )}

          {/* Saved Deals */}
          {showDeals && (deals.length > 0 || filter === 'deals') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <Tag aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Ưu đãi sinh viên đã lưu ({deals.length})
              </h2>
              {deals.length === 0 ? (
                <EmptyState title="Chưa lưu ưu đãi nào" />
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3.5">
                  {deals.map((d) => (
                    <AdminCard key={d.promoId} className="p-4 flex flex-col justify-between gap-3">
                      <div className="space-y-1.5">
                        <div className="flex items-start justify-between gap-2">
                          <span className="px-2.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold">
                            {d.discountType === 'PERCENT' || d.discountType === 'PERCENTAGE'
                              ? `Giảm ${d.discountValue || 0}%`
                              : d.discountValue
                              ? `Giảm ${formatVnd(d.discountValue)}`
                              : d.dealTag || 'Ưu đãi SV'}
                          </span>
                          <button
                            type="button"
                            aria-label="Bỏ lưu ưu đãi"
                            onClick={() => handleUnsaveDeal(d.promoId)}
                            className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                          >
                            <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                          </button>
                        </div>
                        <Link
                          to={`/student/place/${d.placeId}`}
                          className="block text-sm font-bold text-sf-on-surface hover:text-sf-primary"
                        >
                          {d.title}
                        </Link>
                        {d.placeName && (
                          <p className="text-xs font-semibold text-sf-primary">{d.placeName}</p>
                        )}
                        {d.conditionText && (
                          <p className="text-xs text-sf-on-surface-variant">{d.conditionText}</p>
                        )}
                      </div>

                      <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/50">
                        {d.promoCode ? (
                          <button
                            type="button"
                            onClick={() => {
                              navigator.clipboard?.writeText(d.promoCode || '');
                              showSuccess(`Đã sao chép mã "${d.promoCode}"`);
                            }}
                            className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-sf-soft text-sf-primary text-[11px] font-bold"
                          >
                            <Copy aria-hidden="true" className="w-3 h-3" /> {d.promoCode}
                          </button>
                        ) : (
                          <Link
                            to={`/student/place/${d.placeId}`}
                            className="text-xs font-bold text-sf-primary hover:underline"
                          >
                            Xem quán →
                          </Link>
                        )}
                        <div className="flex items-center gap-1 tabular-nums">
                          <button
                            type="button"
                            onClick={() => handleVoteDeal(d.promoId, 'STILL_VALID')}
                            className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-[11px] font-bold ${
                              d.myVote === 'STILL_VALID'
                                ? 'bg-sf-primary text-sf-on-primary'
                                : 'bg-sf-surface-variant text-sf-on-surface-variant'
                            }`}
                          >
                            <ThumbsUp aria-hidden="true" className="w-3 h-3" /> {d.confirmCount || 0}
                          </button>
                          <button
                            type="button"
                            onClick={() => handleVoteDeal(d.promoId, 'EXPIRED')}
                            className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-[11px] font-bold ${
                              d.myVote === 'EXPIRED'
                                ? 'bg-red-700 text-white'
                                : 'bg-sf-surface-variant text-sf-on-surface-variant'
                            }`}
                          >
                            <ThumbsDown aria-hidden="true" className="w-3 h-3" />{' '}
                            {d.reportExpiredCount || 0}
                          </button>
                        </div>
                      </div>
                    </AdminCard>
                  ))}
                </div>
              )}
            </section>
          )}

          {/* Saved Posts */}
          {showPosts && (posts.length > 0 || filter === 'posts') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <MessageSquare aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Bài viết cộng đồng đã lưu ({posts.length})
              </h2>
              {posts.length === 0 ? (
                <EmptyState title="Chưa lưu bài viết nào" />
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
                  {posts.map((p) => (
                    <AdminCard key={p.postId} className="p-4 space-y-2">
                      <div className="flex items-start justify-between gap-2">
                        <div>
                          <p className="text-xs font-bold text-sf-primary">{p.authorName}</p>
                          <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            {formatDateTime(p.createdAt)}
                          </p>
                        </div>
                        <button
                          type="button"
                          aria-label="Bỏ lưu bài viết"
                          onClick={() => handleUnsavePost(p.postId)}
                          className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                        >
                          <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                        </button>
                      </div>
                      {p.title && <h3 className="text-sm font-bold text-sf-on-surface">{p.title}</h3>}
                      {p.content && (
                        <p className="text-xs text-sf-on-surface-variant line-clamp-3">{p.content}</p>
                      )}
                      <Link
                        to="/student/community"
                        className="inline-block text-xs font-bold text-sf-primary hover:underline"
                      >
                        Mở trong Cộng đồng →
                      </Link>
                    </AdminCard>
                  ))}
                </div>
              )}
            </section>
          )}

          {/* Saved Videos, Reviews, Foods generic favorites */}
          {showVideos && (savedVideos.length > 0 || filter === 'videos') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <Film aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Video ngắn đã lưu ({savedVideos.length})
              </h2>
              {savedVideos.length === 0 ? (
                <EmptyState title="Chưa lưu video nào" />
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                  {savedVideos.map((v) => (
                    <AdminCard key={v.favoriteId} className="p-3.5 flex items-center justify-between gap-3">
                      <Link
                        to="/student/community?tab=videos"
                        className="flex items-center gap-2.5 min-w-0"
                      >
                        <Film aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                        <div className="min-w-0">
                          <p className="text-xs font-bold text-sf-on-surface truncate">
                            Video #{v.targetId.slice(0, 8)}
                          </p>
                          <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            Đã lưu {formatDateTime(v.createdAt)}
                          </p>
                        </div>
                      </Link>
                      <button
                        type="button"
                        aria-label="Bỏ lưu video"
                        onClick={() => handleRemoveGenericFav(v.targetId, 'VIDEO')}
                        className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                      >
                        <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                    </AdminCard>
                  ))}
                </div>
              )}
            </section>
          )}

          {showReviews && (savedReviews.length > 0 || filter === 'reviews') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <Star aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Đánh giá đã lưu ({savedReviews.length})
              </h2>
              {savedReviews.length === 0 ? (
                <EmptyState title="Chưa lưu đánh giá nào" />
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                  {savedReviews.map((r) => (
                    <AdminCard key={r.favoriteId} className="p-3.5 flex items-center justify-between gap-3">
                      <div className="flex items-center gap-2.5 min-w-0">
                        <Bookmark aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                        <div className="min-w-0">
                          <p className="text-xs font-bold text-sf-on-surface truncate">
                            Đánh giá #{r.targetId.slice(0, 8)}
                          </p>
                          <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            Đã lưu {formatDateTime(r.createdAt)}
                          </p>
                        </div>
                      </div>
                      <button
                        type="button"
                        aria-label="Bỏ lưu đánh giá"
                        onClick={() => handleRemoveGenericFav(r.targetId, 'REVIEW')}
                        className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                      >
                        <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                    </AdminCard>
                  ))}
                </div>
              )}
            </section>
          )}

          {showFoods && (savedFoods.length > 0 || filter === 'foods') && (
            <section className="space-y-3">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <Utensils aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Món ăn đã lưu ({savedFoods.length})
              </h2>
              {savedFoods.length === 0 ? (
                <EmptyState title="Chưa lưu món ăn nào" />
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                  {savedFoods.map((f) => (
                    <AdminCard key={f.favoriteId} className="p-3.5 flex items-center justify-between gap-3">
                      <div className="flex items-center gap-2.5 min-w-0">
                        <Utensils aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                        <div className="min-w-0">
                          <p className="text-xs font-bold text-sf-on-surface truncate">
                            Món ăn #{f.targetId.slice(0, 8)}
                          </p>
                          <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            Đã lưu {formatDateTime(f.createdAt)}
                          </p>
                        </div>
                      </div>
                      <button
                        type="button"
                        aria-label="Bỏ lưu món ăn"
                        onClick={() => handleRemoveGenericFav(f.targetId, 'ITEM_FOOD')}
                        className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                      >
                        <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                    </AdminCard>
                  ))}
                </div>
              )}
            </section>
          )}
        </div>
      )}
    </div>
  );
};

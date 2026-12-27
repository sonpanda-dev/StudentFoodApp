import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Bookmark,
  Copy,
  Film,
  MessageSquare,
  RefreshCw,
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
  formatDateTime,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import {
  AndroidSectionHeader,
  formatVnd,
  StudentGuestLoginCard,
  StudentPlaceCard,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';

type SavedFilter = 'all' | 'places' | 'deals' | 'foods' | 'posts' | 'videos' | 'reviews';

const FILTERS: Array<{ key: SavedFilter; label: string }> = [
  { key: 'all', label: 'Tất cả' },
  { key: 'places', label: 'Quán ăn' },
  { key: 'deals', label: 'Ưu đãi' },
  { key: 'foods', label: 'Món ăn' },
  { key: 'posts', label: 'Bài viết' },
  { key: 'videos', label: 'Video' },
  { key: 'reviews', label: 'Đánh giá' },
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
      showSuccess('Đã bỏ lưu quán ăn.');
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
      showSuccess('Đã cập nhật trạng thái ưu đãi.');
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
        title="Đăng nhập để xem mục Đã lưu"
        description="Lưu lại quán ăn, ưu đãi, món ăn, bài viết và video yêu thích để xem lại nhanh."
        redirect="/student/saved"
      />
    );
  }

  const counts = {
    all:
      places.length +
      deals.length +
      posts.length +
      savedVideos.length +
      savedReviews.length +
      savedFoods.length,
    places: places.length,
    deals: deals.length,
    foods: savedFoods.length,
    posts: posts.length,
    videos: savedVideos.length,
    reviews: savedReviews.length,
  };

  const isActiveFilterEmpty = counts[filter] === 0;

  return (
    <div className="space-y-4 lg:space-y-6">
      {/* Header: Clean Android Title on Mobile, Editorial Header Bar on Desktop */}
      <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
        <div>
          <h1 className="text-2xl lg:text-3xl font-extrabold text-sf-on-surface tracking-tight">
            Đã lưu
          </h1>
          <p className="hidden lg:block text-sm text-sf-on-surface-variant mt-0.5">
            Bộ sưu tập quán ngon, mã ưu đãi và bài review sinh viên bạn đã đánh dấu ({counts.all} mục).
          </p>
        </div>

        <button
          type="button"
          onClick={load}
          disabled={loading}
          className="hidden lg:inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-surface border border-sf-outline-variant/85 text-xs font-bold text-sf-on-surface hover:border-sf-primary/60 hover:text-sf-primary transition disabled:opacity-50"
        >
          <RefreshCw aria-hidden="true" className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
          Làm mới
        </button>
      </div>

      {/* Horizontal Scrollable Pill Filter Row (exact saved.png on Mobile, count badges on Desktop) */}
      <div
        role="tablist"
        aria-label="Lọc mục đã lưu"
        className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1"
      >
        {FILTERS.map((f) => {
          const active = filter === f.key;
          return (
            <button
              key={f.key}
              type="button"
              role="tab"
              aria-selected={active}
              onClick={() => changeFilter(f.key)}
              className={`shrink-0 px-4 py-2 rounded-full text-xs font-bold transition tabular-nums ${
                active
                  ? 'bg-sf-primary text-white shadow-sm'
                  : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/40'
              }`}
            >
              {f.label}
              <span className={`hidden lg:inline ml-1.5 ${active ? 'text-white/85' : 'text-sf-on-surface-variant'}`}>
                ({counts[f.key]})
              </span>
            </button>
          );
        })}
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      {loading ? (
        <LoadingSpinner label="Đang tải mục đã lưu..." />
      ) : isActiveFilterEmpty ? (
        /* Exact Android Empty State from saved.png! */
        <div className="min-h-[55dvh] flex flex-col items-center justify-center text-center px-6 space-y-3">
          <div className="w-16 h-16 rounded-full bg-sf-soft text-sf-on-primary-container flex items-center justify-center">
            <Bookmark aria-hidden="true" className="w-7 h-7" />
          </div>
          <h2 className="text-base font-extrabold text-sf-on-surface">Chưa có mục nào được lưu</h2>
          <p className="text-xs text-sf-on-surface-variant max-w-xs leading-relaxed">
            Nhấn biểu tượng lưu trên quán ăn, món ăn, bài viết hoặc video để xem lại nhanh tại đây.
          </p>
        </div>
      ) : (
        <div className="space-y-6 lg:space-y-8">
          {(filter === 'all' || filter === 'places') && places.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Quán ăn (${places.length})`} />
              {/* Mobile & Tablet (< 1024px): Horizontal Android cards */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3 lg:hidden">
                {places.map((p) => (
                  <StudentPlaceHorizontalCard key={p.placeId} place={p} />
                ))}
              </div>
              {/* Desktop (lg+): 3–4 Column Visual Photo Cards */}
              <div className="hidden lg:grid lg:grid-cols-3 xl:grid-cols-4 gap-5">
                {places.map((p) => (
                  <StudentPlaceCard
                    key={p.placeId}
                    place={p}
                    isFavorited={true}
                    onFavoriteToggle={handleUnsavePlace}
                  />
                ))}
              </div>
            </section>
          )}

          {(filter === 'all' || filter === 'deals') && deals.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Ưu đãi (${deals.length})`} />
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                {deals.map((d) => (
                  <AdminCard key={d.promoId} className="p-4 flex flex-col justify-between gap-3 hover:border-sf-primary/40 transition">
                    <div className="space-y-1">
                      <div className="flex items-start justify-between gap-2">
                        <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary text-white text-[11px] font-bold">
                          <Tag aria-hidden="true" className="w-3 h-3" />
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
                          className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary"
                        >
                          <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                        </button>
                      </div>
                      <Link
                        to={`/student/place/${d.placeId}`}
                        className="block text-sm font-extrabold text-sf-on-surface hover:text-sf-primary"
                      >
                        {d.title}
                      </Link>
                      {d.placeName && (
                        <p className="text-xs font-bold text-sf-primary">{d.placeName}</p>
                      )}
                    </div>
                    <div className="flex items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/50">
                      {d.promoCode ? (
                        <button
                          type="button"
                          onClick={() => {
                            navigator.clipboard?.writeText(d.promoCode || '');
                            showSuccess(`Đã sao chép mã "${d.promoCode}"`);
                          }}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-sf-soft text-sf-primary text-xs font-bold"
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
                          className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold ${
                            d.myVote === 'STILL_VALID'
                              ? 'bg-sf-primary text-white'
                              : 'bg-sf-surface-variant text-sf-on-surface'
                          }`}
                        >
                          <ThumbsUp aria-hidden="true" className="w-3 h-3" /> {d.confirmCount || 0}
                        </button>
                        <button
                          type="button"
                          onClick={() => handleVoteDeal(d.promoId, 'EXPIRED')}
                          className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-bold ${
                            d.myVote === 'EXPIRED'
                              ? 'bg-red-700 text-white'
                              : 'bg-sf-surface-variant text-sf-on-surface'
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
            </section>
          )}

          {(filter === 'all' || filter === 'posts') && posts.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Bài viết (${posts.length})`} />
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                {posts.map((p) => (
                  <AdminCard key={p.postId} className="p-4 space-y-2 hover:border-sf-primary/40 transition">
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
                        className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary"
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
                      className="inline-flex items-center gap-1 text-xs font-bold text-sf-primary hover:underline"
                    >
                      <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" /> Mở bài viết →
                    </Link>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}

          {(filter === 'all' || filter === 'foods') && savedFoods.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Món ăn (${savedFoods.length})`} />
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
                          {formatDateTime(f.createdAt)}
                        </p>
                      </div>
                    </div>
                    <button
                      type="button"
                      aria-label="Bỏ lưu món ăn"
                      onClick={() => handleRemoveGenericFav(f.targetId, 'ITEM_FOOD')}
                      className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary"
                    >
                      <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}

          {(filter === 'all' || filter === 'videos') && savedVideos.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Video (${savedVideos.length})`} />
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                {savedVideos.map((v) => (
                  <AdminCard key={v.favoriteId} className="p-3.5 flex items-center justify-between gap-3">
                    <Link to="/student/community?tab=videos" className="flex items-center gap-2.5 min-w-0">
                      <Film aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                      <span className="text-xs font-bold text-sf-on-surface truncate">
                        Video #{v.targetId.slice(0, 8)}
                      </span>
                    </Link>
                    <button
                      type="button"
                      aria-label="Bỏ lưu video"
                      onClick={() => handleRemoveGenericFav(v.targetId, 'VIDEO')}
                      className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary"
                    >
                      <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}

          {(filter === 'all' || filter === 'reviews') && savedReviews.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Đánh giá (${savedReviews.length})`} />
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                {savedReviews.map((r) => (
                  <AdminCard key={r.favoriteId} className="p-3.5 flex items-center justify-between gap-3">
                    <div className="flex items-center gap-2.5 min-w-0">
                      <Star aria-hidden="true" className="w-4 h-4 text-amber-500 shrink-0" />
                      <span className="text-xs font-bold text-sf-on-surface truncate">
                        Đánh giá #{r.targetId.slice(0, 8)}
                      </span>
                    </div>
                    <button
                      type="button"
                      aria-label="Bỏ lưu đánh giá"
                      onClick={() => handleRemoveGenericFav(r.targetId, 'REVIEW')}
                      className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary"
                    >
                      <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}
        </div>
      )}
    </div>
  );
};

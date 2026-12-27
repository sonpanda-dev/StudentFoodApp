import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowRight,
  BadgePercent,
  FileCheck2,
  Heart,
  MapPin,
  MessageSquareReply,
  RefreshCw,
  Star,
  Store,
  UtensilsCrossed,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type { OwnerDashboardOverview, OwnerReview } from '../../types/owner';
import {
  AdminCard,
  AdminErrorBanner,
  formatDateTime,
  LoadingSpinner,
  SectionTitle,
  StatusBadge,
} from '../../components/UiPrimitives';

export const OwnerDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [overview, setOverview] = useState<OwnerDashboardOverview | null>(null);
  const [unrepliedReviews, setUnrepliedReviews] = useState<OwnerReview[]>([]);
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const ov = await ownerApi.getDashboardOverview();
      setOverview(ov);
      const revPage = await ownerApi.getOwnerReviews(false, 0, 5).catch(() => null);
      setUnrepliedReviews(revPage?.content || []);
    } catch (err) {
      const msg = extractErrorMessage(err);
      if (
        msg.toLowerCase().includes('chưa') ||
        msg.toLowerCase().includes('không tìm thấy') ||
        msg.includes('404') ||
        msg.includes('403')
      ) {
        setNoPlace(true);
      } else {
        setError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) return <LoadingSpinner label="Đang tải tổng quan quán ăn..." />;

  if (noPlace || !overview) {
    return (
      <div className="max-w-xl mx-auto py-8">
        <AdminCard className="p-8 text-center space-y-4">
          <div
            aria-hidden="true"
            className="w-16 h-16 rounded-full bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center mx-auto"
          >
            <Store className="w-8 h-8" />
          </div>
          <h1 className="text-xl font-bold text-sf-on-surface">
            Bạn chưa liên kết quán ăn nào
          </h1>
          <p className="text-sm text-sf-on-surface-variant leading-relaxed">
            Để quản lý thực đơn, tạo ưu đãi sinh viên và phản hồi đánh giá trên Cổng Chủ Quán, hãy
            nộp hồ sơ nhận quyền sở hữu quán ăn (Place Claim) để Quản trị viên xác minh.
          </p>
          <div className="pt-2">
            <Link
              to="/owner/claims"
              className="inline-flex items-center gap-2 px-6 py-3 rounded-full sf-gradient-btn text-white text-sm font-bold transition"
            >
              <FileCheck2 aria-hidden="true" className="w-4 h-4" />
              Nộp hồ sơ nhận quyền quán ngay
            </Link>
          </div>
        </AdminCard>
      </div>
    );
  }

  const isOpen = overview.isOpenNow ?? overview.openNow ?? true;
  const totalReviews = overview.totalReviews ?? 0;
  const ratingAvg = Number(overview.ratingAverage ?? 0);
  const distribution = overview.ratingDistribution || {};
  const maxDistCount = Math.max(
    1,
    ...[5, 4, 3, 2, 1].map((s) => Number(distribution[String(s)] ?? 0))
  );

  return (
    <div className="space-y-6">
      {/* Greeting header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <div
            aria-hidden="true"
            className="w-12 h-12 rounded-full bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0"
          >
            <Store className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-lg sm:text-xl font-bold text-sf-on-surface leading-tight">
              Xin chào, {user?.fullName || 'Chủ quán'}
            </h1>
            <div className="flex flex-wrap items-center gap-2 mt-1">
              <span className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                Owner • SFood
              </span>
              <span className="text-xs text-sf-on-surface-variant">
                Quản lý hoạt động quán ăn của bạn
              </span>
            </div>
          </div>
        </div>
        <button
          type="button"
          onClick={load}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface hover:bg-sf-surface-variant transition"
        >
          <RefreshCw aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          Làm mới
        </button>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      {overview.claimStatus === 'DELETE_PENDING' && (
        <div
          role="status"
          className="flex flex-wrap items-center justify-between gap-3 rounded-2xl px-4 py-3 text-xs font-semibold border"
          style={{
            backgroundColor: 'var(--sf-status-closing-container)',
            color: 'var(--sf-status-closing)',
            borderColor: 'color-mix(in srgb, var(--sf-status-closing) 25%, transparent)',
          }}
        >
          <div className="flex items-center gap-2">
            <AlertTriangle aria-hidden="true" className="w-4 h-4 shrink-0" />
            <span>Quán của bạn đang có yêu cầu ngừng kinh doanh chờ Quản trị viên phê duyệt.</span>
          </div>
          <Link to="/owner/place" className="underline font-bold">
            Quản lý yêu cầu
          </Link>
        </div>
      )}

      {/* Restaurant Hero Banner Card */}
      <div className="relative rounded-[22px] overflow-hidden sf-hero-gradient text-white sf-theme-transition">
        {overview.coverPhotoUrl && (
          <>
            <img
              src={overview.coverPhotoUrl}
              alt={overview.placeName}
              fetchPriority="high"
              className="absolute inset-0 w-full h-full object-cover"
            />
            <div className="absolute inset-0 bg-gradient-to-r from-black/80 via-black/60 to-black/35" />
          </>
        )}
        <div className="relative z-10 p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-center gap-4 min-w-0">
            {overview.avatarUrl ? (
              <img
                src={overview.avatarUrl}
                alt={overview.placeName}
                width={64}
                height={64}
                className="w-16 h-16 rounded-full object-cover border-2 border-white/80 shadow shrink-0 bg-white/15"
              />
            ) : (
              <div
                aria-hidden="true"
                className="w-16 h-16 rounded-full bg-white/20 border-2 border-white/40 flex items-center justify-center shrink-0"
              >
                <Store className="w-8 h-8 text-white" />
              </div>
            )}
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-2">
                <h2 className="text-lg sm:text-xl font-extrabold text-white truncate">
                  {overview.placeName}
                </h2>
                <span className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-white/20 backdrop-blur-sm text-white">
                  {isOpen ? '● Đang mở cửa' : '● Đã đóng cửa'}
                </span>
              </div>
              {overview.address && (
                <p className="text-xs text-white/90 mt-1 flex items-center gap-1.5 line-clamp-1">
                  <MapPin aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                  <span>{overview.address}</span>
                </p>
              )}
            </div>
          </div>
          <Link
            to="/owner/place"
            className="inline-flex items-center gap-1.5 px-4 py-2 min-h-[36px] rounded-full bg-white/20 hover:bg-white/30 backdrop-blur-sm text-white text-xs font-bold shrink-0 self-start sm:self-center transition"
          >
            Chỉnh sửa quán <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
          </Link>
        </div>
      </div>

      {/* KPI 4 Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-3.5">
        <AdminCard className="p-5">
          <div className="flex items-center justify-between">
            <div
              aria-hidden="true"
              className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-amber-600 dark:text-amber-400 flex items-center justify-center"
            >
              <Star className="w-5 h-5 fill-amber-400" />
            </div>
            <span className="text-xs font-semibold text-sf-on-surface-variant tabular-nums">
              {totalReviews} đánh giá
            </span>
          </div>
          <p className="text-2xl font-extrabold text-sf-on-surface mt-4 tabular-nums">
            {ratingAvg.toFixed(1)}{' '}
            <span className="text-sm font-medium text-sf-on-surface-variant">/ 5.0</span>
          </p>
          <p className="text-xs text-sf-on-surface-variant mt-1">Điểm đánh giá trung bình</p>
        </AdminCard>

        <AdminCard className="p-5">
          <div className="flex items-center justify-between">
            <div
              aria-hidden="true"
              className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center"
            >
              <UtensilsCrossed className="w-5 h-5" />
            </div>
            {(overview.outOfStockMenuItems ?? 0) > 0 && (
              <span
                className="px-2 py-0.5 rounded-full text-[11px] font-bold tabular-nums"
                style={{
                  backgroundColor: 'var(--sf-status-closing-container)',
                  color: 'var(--sf-status-closing)',
                }}
              >
                {overview.outOfStockMenuItems} hết món
              </span>
            )}
          </div>
          <p className="text-2xl font-extrabold text-sf-on-surface mt-4 tabular-nums">
            {overview.availableMenuItems ?? 0}
            <span className="text-sm font-medium text-sf-on-surface-variant">
              {' '}
              / {overview.totalMenuItems ?? 0} món
            </span>
          </p>
          <p className="text-xs text-sf-on-surface-variant mt-1">Món đang bán trong thực đơn</p>
        </AdminCard>

        <AdminCard className="p-5">
          <div className="flex items-center justify-between">
            <div
              aria-hidden="true"
              className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center"
            >
              <BadgePercent className="w-5 h-5" />
            </div>
            <StatusBadge value="ACTIVE" />
          </div>
          <p className="text-2xl font-extrabold text-sf-on-surface mt-4 tabular-nums">
            {overview.activeVouchersCount ?? 0}
          </p>
          <p className="text-xs text-sf-on-surface-variant mt-1">Ưu đãi sinh viên đang chạy</p>
        </AdminCard>

        <AdminCard className="p-5">
          <div className="flex items-center justify-between">
            <div
              aria-hidden="true"
              className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-rose-600 dark:text-rose-400 flex items-center justify-center"
            >
              <Heart className="w-5 h-5 fill-current" />
            </div>
          </div>
          <p className="text-2xl font-extrabold text-sf-on-surface mt-4 tabular-nums">
            {(overview.totalFavoritesCount ?? 0).toLocaleString('vi-VN')}
          </p>
          <p className="text-xs text-sf-on-surface-variant mt-1">Sinh viên đã yêu thích quán</p>
        </AdminCard>
      </div>

      {/* Quick Action Hub */}
      <div className="space-y-3">
        <SectionTitle title="Quản lý nhanh" />
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          {[
            { to: '/owner/place', title: 'Thông tin quán', desc: 'Ảnh, giờ mở cửa, tiện ích', icon: Store },
            { to: '/owner/menu', title: 'Quản lý thực đơn', desc: 'Thêm món, bật/tắt hết món', icon: UtensilsCrossed },
            { to: '/owner/promotions', title: 'Ưu đãi sinh viên', desc: 'Tạo deal & voucher thu hút SV', icon: BadgePercent },
            { to: '/owner/reviews', title: 'Phản hồi đánh giá', desc: 'Trả lời nhận xét khách hàng', icon: MessageSquareReply },
          ].map((item) => {
            const Icon = item.icon;
            return (
              <Link key={item.to} to={item.to} className="group block">
                <AdminCard className="p-4 hover:border-sf-primary/60 transition flex items-center gap-3">
                  <div
                    aria-hidden="true"
                    className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0"
                  >
                    <Icon className="w-5 h-5" />
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-bold text-sf-on-surface group-hover:text-sf-primary transition truncate">
                      {item.title}
                    </p>
                    <p className="text-[11px] text-sf-on-surface-variant truncate">{item.desc}</p>
                  </div>
                </AdminCard>
              </Link>
            );
          })}
        </div>
      </div>

      {/* Rating Distribution + Pending Reviews */}
      <div className="grid grid-cols-1 lg:grid-cols-5 gap-5">
        <AdminCard className="lg:col-span-2 p-5 sm:p-6">
          <SectionTitle title="Phân bố đánh giá" subtitle={`Tổng ${totalReviews} lượt đánh giá`} />
          <div className="mt-5 space-y-3">
            {[5, 4, 3, 2, 1].map((star) => {
              const count = Number(distribution[String(star)] ?? 0);
              const ratio = maxDistCount > 0 ? count / maxDistCount : 0;
              return (
                <div key={star} className="flex items-center gap-3 text-xs tabular-nums">
                  <span className="w-10 font-bold text-sf-on-surface inline-flex items-center gap-1">
                    {star} <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                  </span>
                  <div
                    role="progressbar"
                    aria-label={`${star} sao: ${count} lượt đánh giá`}
                    aria-valuenow={count}
                    aria-valuemin={0}
                    aria-valuemax={maxDistCount}
                    className="flex-1 h-2.5 rounded-full bg-sf-surface-variant overflow-hidden"
                  >
                    <div
                      className="h-full w-full rounded-full bg-sf-primary origin-left transition-transform duration-500"
                      style={{ transform: `scaleX(${ratio})` }}
                    />
                  </div>
                  <span className="w-8 text-right font-semibold text-sf-on-surface-variant">
                    {count}
                  </span>
                </div>
              );
            })}
          </div>
        </AdminCard>

        <AdminCard className="lg:col-span-3 p-5 sm:p-6">
          <SectionTitle
            title="Đánh giá mới chưa phản hồi"
            action={
              <Link
                to="/owner/reviews"
                className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-1"
              >
                Xem tất cả <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
              </Link>
            }
          />
          <div className="mt-4">
            {unrepliedReviews.length === 0 ? (
              <p className="text-xs text-sf-on-surface-variant py-10 text-center">
                Tuyệt vời! Bạn đã phản hồi tất cả đánh giá của khách hàng.
              </p>
            ) : (
              <div className="divide-y divide-sf-outline-variant/50">
                {unrepliedReviews.map((rev) => (
                  <div
                    key={rev.reviewId}
                    className="py-3 first:pt-0 last:pb-0 flex items-start justify-between gap-3"
                  >
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="text-xs font-bold text-sf-on-surface">
                          {rev.userName || 'Sinh viên'}
                        </span>
                        <span className="inline-flex items-center gap-0.5 text-xs font-bold text-amber-700 dark:text-amber-400 tabular-nums">
                          <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />{' '}
                          {rev.rating}
                        </span>
                        <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(rev.createdAt)}
                        </span>
                      </div>
                      <p className="text-xs text-sf-on-surface-variant mt-1 line-clamp-2">
                        {rev.content || '(Không có bình luận)'}
                      </p>
                    </div>
                    <Link
                      to={`/owner/reviews?reply=${encodeURIComponent(rev.reviewId)}`}
                      className="px-3 py-1.5 min-h-[30px] inline-flex items-center rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold shrink-0 hover:opacity-85 transition"
                    >
                      Trả lời
                    </Link>
                  </div>
                ))}
              </div>
            )}
          </div>
        </AdminCard>
      </div>
    </div>
  );
};

import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Award,
  Flame,
  GraduationCap,
  Heart,
  MapPin,
  MessageSquare,
  Star,
  Store,
  Trophy,
  User,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useStudent } from '../../context/StudentContext';
import type {
  LeaderboardPlace,
  LeaderboardPost,
  LeaderboardReview,
  LeaderboardUniversity,
  LeaderboardUser,
} from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
} from '../../components/UiPrimitives';

type LbTab = 'places' | 'users' | 'reviews' | 'posts' | 'universities';

const TABS = [
  { value: 'places', label: 'Địa điểm' },
  { value: 'users', label: 'Sinh viên' },
  { value: 'reviews', label: 'Đánh giá' },
  { value: 'posts', label: 'Bài viết' },
  { value: 'universities', label: 'Trường học' },
];

export const StudentLeaderboardPage: React.FC = () => {
  const { universities } = useStudent();
  const [tab, setTab] = useState<LbTab>('places');
  const [uniFilter, setUniFilter] = useState('');
  const [uniMode, setUniMode] = useState<'TOTAL' | 'PER_CAPITA'>('TOTAL');

  const [places, setPlaces] = useState<LeaderboardPlace[]>([]);
  const [users, setUsers] = useState<LeaderboardUser[]>([]);
  const [reviews, setReviews] = useState<LeaderboardReview[]>([]);
  const [posts, setPosts] = useState<LeaderboardPost[]>([]);
  const [schools, setSchools] = useState<LeaderboardUniversity[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      if (tab === 'places') {
        setPlaces(await studentApi.getLeaderboardPlaces(20, uniFilter || undefined));
      } else if (tab === 'users') {
        setUsers(await studentApi.getLeaderboardUsers(20));
      } else if (tab === 'reviews') {
        setReviews(await studentApi.getLeaderboardReviews(20));
      } else if (tab === 'posts') {
        setPosts(await studentApi.getLeaderboardPosts(20));
      } else {
        setSchools(await studentApi.getLeaderboardUniversities(20, uniMode));
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab, uniFilter, uniMode]);

  const rankBadgeStyle = (rank: number) => {
    if (rank === 1) return 'bg-amber-500 text-white';
    if (rank === 2) return 'bg-slate-400 text-white';
    if (rank === 3) return 'bg-amber-700 text-white';
    return 'bg-sf-surface-variant text-sf-on-surface-variant';
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Bảng xếp hạng Tuần SFood"
        subtitle="Vinh danh quán ăn nổi bật, sinh viên đóng góp tích cực, bài viết hay và trường đại học sôi nổi nhất"
        onRefresh={load}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
          ariaLabel="Chọn nhóm bảng xếp hạng"
          options={TABS}
          selected={tab}
          onSelect={(v) => setTab(v as LbTab)}
        />

        {tab === 'places' && universities.length > 0 && (
          <select
            aria-label="Lọc quán theo trường đại học"
            value={uniFilter}
            onChange={(e) => setUniFilter(e.target.value)}
            className="px-3.5 py-2 text-xs font-bold rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          >
            <option value="">Tất cả các trường</option>
            {universities.map((u) => (
              <option key={u.id} value={u.id}>
                {u.shortName || u.name}
              </option>
            ))}
          </select>
        )}

        {tab === 'universities' && (
          <div className="inline-flex rounded-full bg-sf-surface-variant p-1">
            <button
              type="button"
              onClick={() => setUniMode('TOTAL')}
              className={`px-3 py-1 rounded-full text-xs font-bold transition ${
                uniMode === 'TOTAL'
                  ? 'bg-sf-surface text-sf-primary shadow-sm'
                  : 'text-sf-on-surface-variant'
              }`}
            >
              Tổng điểm tuần
            </button>
            <button
              type="button"
              onClick={() => setUniMode('PER_CAPITA')}
              className={`px-3 py-1 rounded-full text-xs font-bold transition ${
                uniMode === 'PER_CAPITA'
                  ? 'bg-sf-surface text-sf-primary shadow-sm'
                  : 'text-sf-on-surface-variant'
              }`}
            >
              Bình quân / SV
            </button>
          </div>
        )}
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner label="Đang tải bảng xếp hạng..." />
        ) : tab === 'places' ? (
          places.length === 0 ? (
            <EmptyState title="Chưa có dữ liệu xếp hạng quán ăn" />
          ) : (
            <div className="divide-y divide-sf-outline-variant/60">
              {places.map((p) => (
                <Link
                  key={p.restaurantId}
                  to={`/student/place/${p.restaurantId}`}
                  className="p-4 flex items-center justify-between gap-4 hover:bg-sf-soft/40 transition"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <span
                      className={`w-8 h-8 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${rankBadgeStyle(
                        p.rank
                      )}`}
                    >
                      {p.rank}
                    </span>
                    {p.imageUrl ? (
                      <img
                        src={p.imageUrl}
                        alt={p.restaurantName}
                        loading="lazy"
                        className="w-12 h-12 rounded-xl object-cover shrink-0 border border-sf-outline-variant/60"
                      />
                    ) : (
                      <div className="w-12 h-12 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                        <Store aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    <div className="min-w-0">
                      <p className="text-sm font-bold text-sf-on-surface truncate">
                        {p.restaurantName}
                      </p>
                      <p className="text-xs text-sf-on-surface-variant truncate flex items-center gap-1">
                        <MapPin aria-hidden="true" className="w-3 h-3 shrink-0" />
                        {p.address || p.universityNearby || 'Quán ngon sinh viên'}
                      </p>
                      <div className="flex flex-wrap items-center gap-2 mt-1 text-[11px] tabular-nums">
                        <span className="inline-flex items-center gap-0.5 font-bold text-amber-700 dark:text-amber-400">
                          <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                          {Number(p.averageRating || 0).toFixed(1)} ({p.reviewCount || 0})
                        </span>
                        {p.weeklyReviewCount != null && (
                          <span className="text-sf-on-surface-variant">
                            +{p.weeklyReviewCount} review tuần
                          </span>
                        )}
                      </div>
                    </div>
                  </div>
                  <div className="text-right shrink-0 tabular-nums">
                    <p className="text-sm font-extrabold text-sf-primary">{Math.round(p.score)}</p>
                    <p className="text-[10px] text-sf-on-surface-variant uppercase font-bold">điểm</p>
                  </div>
                </Link>
              ))}
            </div>
          )
        ) : tab === 'users' ? (
          users.length === 0 ? (
            <EmptyState title="Chưa có dữ liệu bảng xếp hạng sinh viên" />
          ) : (
            <div className="divide-y divide-sf-outline-variant/60">
              {users.map((u) => (
                <Link
                  key={u.userId}
                  to={`/student/user/${u.userId}`}
                  className="p-4 flex items-center justify-between gap-4 hover:bg-sf-soft/40 transition"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <span
                      className={`w-8 h-8 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${rankBadgeStyle(
                        u.rank
                      )}`}
                    >
                      {u.rank}
                    </span>
                    {u.avatarUrl ? (
                      <img
                        src={u.avatarUrl}
                        alt={u.userName}
                        loading="lazy"
                        className="w-11 h-11 rounded-full object-cover shrink-0 border border-sf-card-border"
                      />
                    ) : (
                      <div className="w-11 h-11 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0">
                        <User aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    <div className="min-w-0">
                      <p className="text-sm font-bold text-sf-on-surface truncate">{u.userName}</p>
                      <p className="text-xs text-sf-on-surface-variant truncate">
                        {u.university || 'Cộng đồng SFood'}
                      </p>
                      <div className="flex flex-wrap items-center gap-2 mt-1 text-[11px] text-sf-on-surface-variant tabular-nums">
                        <span>{u.reviewCount || 0} review</span>
                        <span>· {u.checkInCount || 0} check-in</span>
                        {u.streak ? (
                          <span className="inline-flex items-center gap-0.5 font-bold text-sf-primary">
                            <Flame aria-hidden="true" className="w-3 h-3" /> {u.streak} ngày
                          </span>
                        ) : null}
                      </div>
                    </div>
                  </div>
                  <div className="text-right shrink-0 tabular-nums">
                    <p className="text-sm font-extrabold text-sf-primary">{Math.round(u.score)}</p>
                    <p className="text-[10px] text-sf-on-surface-variant uppercase font-bold">điểm</p>
                  </div>
                </Link>
              ))}
            </div>
          )
        ) : tab === 'reviews' ? (
          reviews.length === 0 ? (
            <EmptyState title="Chưa có đánh giá nổi bật tuần này" />
          ) : (
            <div className="divide-y divide-sf-outline-variant/60">
              {reviews.map((r) => (
                <div key={r.reviewId} className="p-4 flex items-start gap-3">
                  <span
                    className={`w-7 h-7 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 mt-0.5 tabular-nums ${rankBadgeStyle(
                      r.rank
                    )}`}
                  >
                    {r.rank}
                  </span>
                  <div className="min-w-0 flex-1 space-y-1.5">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="flex items-center gap-2 min-w-0">
                        <Link
                          to={`/student/user/${r.userId}`}
                          className="text-xs font-bold text-sf-on-surface hover:text-sf-primary truncate"
                        >
                          {r.userName}
                        </Link>
                        <span className="text-xs text-sf-on-surface-variant">đánh giá</span>
                        <Link
                          to={`/student/place/${r.restaurantId}`}
                          className="text-xs font-bold text-sf-primary hover:underline truncate"
                        >
                          {r.restaurantName}
                        </Link>
                      </div>
                      <span className="inline-flex items-center gap-0.5 text-xs font-bold text-amber-700 dark:text-amber-400 tabular-nums">
                        <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
                        {r.rating}/5
                      </span>
                    </div>
                    <p className="text-xs sm:text-sm text-sf-on-surface leading-relaxed line-clamp-3">
                      {r.content}
                    </p>
                    <div className="flex items-center gap-4 text-[11px] text-sf-on-surface-variant tabular-nums">
                      <span className="inline-flex items-center gap-1">
                        <Heart aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />{' '}
                        {r.likeCount || 0} thích
                      </span>
                      <span className="inline-flex items-center gap-1">
                        <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" />{' '}
                        {r.commentCount || 0} bình luận
                      </span>
                      <span>{formatDateTime(r.createdAt)}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )
        ) : tab === 'posts' ? (
          posts.length === 0 ? (
            <EmptyState title="Chưa có bài viết nổi bật tuần này" />
          ) : (
            <div className="divide-y divide-sf-outline-variant/60">
              {posts.map((p) => (
                <div key={p.postId} className="p-4 flex items-start gap-3">
                  <span
                    className={`w-7 h-7 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 mt-0.5 tabular-nums ${rankBadgeStyle(
                      p.rank
                    )}`}
                  >
                    {p.rank}
                  </span>
                  <div className="min-w-0 flex-1 space-y-1.5">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <Link
                        to={`/student/user/${p.userId}`}
                        className="text-xs font-bold text-sf-primary hover:underline"
                      >
                        {p.userName}
                      </Link>
                      <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                        {formatDateTime(p.createdAt)}
                      </span>
                    </div>
                    {p.title && <p className="text-sm font-bold text-sf-on-surface">{p.title}</p>}
                    {p.content && (
                      <p className="text-xs text-sf-on-surface-variant line-clamp-3">{p.content}</p>
                    )}
                    <div className="flex items-center gap-4 text-[11px] text-sf-on-surface-variant tabular-nums">
                      <span className="inline-flex items-center gap-1">
                        <Heart aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />{' '}
                        {p.likeCount || 0}
                      </span>
                      <span className="inline-flex items-center gap-1">
                        <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" />{' '}
                        {p.commentCount || 0}
                      </span>
                      <Link
                        to="/student/community"
                        className="font-bold text-sf-primary hover:underline"
                      >
                        Xem cộng đồng →
                      </Link>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )
        ) : schools.length === 0 ? (
          <EmptyState title="Chưa có dữ liệu xếp hạng trường đại học" />
        ) : (
          <div className="divide-y divide-sf-outline-variant/60">
            {schools.map((s) => (
              <div key={s.universityId} className="p-4 flex items-center justify-between gap-4">
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className={`w-8 h-8 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${rankBadgeStyle(
                      s.rank
                    )}`}
                  >
                    {s.rank}
                  </span>
                  {s.logoUrl ? (
                    <img
                      src={s.logoUrl}
                      alt={s.name}
                      loading="lazy"
                      className="w-11 h-11 rounded-xl object-cover shrink-0 border border-sf-card-border"
                    />
                  ) : (
                    <div className="w-11 h-11 rounded-xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0">
                      <GraduationCap aria-hidden="true" className="w-5 h-5" />
                    </div>
                  )}
                  <div className="min-w-0">
                    <p className="text-sm font-bold text-sf-on-surface truncate">
                      {s.shortName ? `${s.shortName} — ` : ''}
                      {s.name}
                    </p>
                    <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                      {s.studentCount || 0} sinh viên · {s.placeCount || 0} quán quanh trường ·{' '}
                      {s.weeklyReviewCount || 0} review tuần
                    </p>
                    {s.mvpUserName && (
                      <p className="text-[11px] text-sf-primary font-semibold flex items-center gap-1 mt-0.5">
                        <Award aria-hidden="true" className="w-3 h-3" /> MVP tuần: {s.mvpUserName}
                      </p>
                    )}
                  </div>
                </div>
                <div className="text-right shrink-0 tabular-nums">
                  <p className="text-sm font-extrabold text-sf-primary flex items-center justify-end gap-1">
                    <Trophy aria-hidden="true" className="w-3.5 h-3.5" />
                    {uniMode === 'PER_CAPITA'
                      ? Number(s.perCapitaScore ?? s.score).toFixed(1)
                      : Math.round(s.weeklyScore ?? s.score)}
                  </p>
                  <p className="text-[10px] text-sf-on-surface-variant font-bold uppercase">
                    {uniMode === 'PER_CAPITA' ? 'điểm / SV' : 'điểm tuần'}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </AdminCard>
    </div>
  );
};

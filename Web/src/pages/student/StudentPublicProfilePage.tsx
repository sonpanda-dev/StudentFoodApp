import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Award,
  GraduationCap,
  MapPin,
  MessageCircle,
  UserCheck,
  UserMinus,
  UserPlus,
  Users,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type { CheckInItem, CommunityPost, PublicUserDetail } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';

export const StudentPublicProfilePage: React.FC = () => {
  const { userId = '' } = useParams();
  const { user, isAuthenticated } = useAuth();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [profile, setProfile] = useState<PublicUserDetail | null>(null);
  const [followCounts, setFollowCounts] = useState({ followersCount: 0, followingCount: 0 });
  const [isFollowing, setIsFollowing] = useState(false);
  const [friendStatus, setFriendStatus] = useState<string>('NONE');
  const [posts, setPosts] = useState<CommunityPost[]>([]);
  const [checkIns, setCheckIns] = useState<CheckInItem[]>([]);
  const [tab, setTab] = useState<'posts' | 'checkins'>('posts');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const isSelf = Boolean(user?.userId && user.userId === userId);

  const load = async () => {
    if (!userId) return;
    setLoading(true);
    setError('');
    try {
      const [pub, counts, userPosts, userCheckIns, following, fStatus] = await Promise.all([
        studentApi.getPublicUser(userId),
        studentApi.getFollowCounts(userId).catch(() => ({ followersCount: 0, followingCount: 0 })),
        studentApi.getUserPosts(userId, 0, 12).catch(() => null),
        studentApi.getUserCheckIns(userId).catch(() => []),
        isAuthenticated && !isSelf
          ? studentApi.isFollowingUser(userId).catch(() => false)
          : Promise.resolve(false),
        isAuthenticated && !isSelf
          ? studentApi.getFriendStatus(userId).catch(() => 'NONE')
          : Promise.resolve('NONE'),
      ]);
      setProfile(pub);
      setFollowCounts(counts);
      setPosts(userPosts?.content || []);
      setCheckIns(userCheckIns);
      setIsFollowing(following);
      setFriendStatus(fStatus);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId, isAuthenticated]);

  const handleToggleFollow = async () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent(`/student/user/${userId}`)}`);
      return;
    }
    setBusy(true);
    try {
      if (isFollowing) {
        await studentApi.unfollowUser(userId);
        setIsFollowing(false);
        setFollowCounts((c) => ({ ...c, followersCount: Math.max(0, c.followersCount - 1) }));
        showSuccess('Đã hủy theo dõi.');
      } else {
        await studentApi.followUser(userId);
        setIsFollowing(true);
        setFollowCounts((c) => ({ ...c, followersCount: c.followersCount + 1 }));
        showSuccess(`Đã theo dõi ${profile?.fullName || 'người dùng'}.`);
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const handleFriendAction = async () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent(`/student/user/${userId}`)}`);
      return;
    }
    setBusy(true);
    try {
      if (friendStatus === 'NONE') {
        const res = await studentApi.sendFriendRequest(userId);
        setFriendStatus(res?.status || 'REQUEST_SENT');
        showSuccess('Đã gửi lời mời kết bạn!');
      } else if (friendStatus === 'REQUEST_RECEIVED') {
        await studentApi.acceptFriendRequest(userId);
        setFriendStatus('FRIENDS');
        showSuccess('Đã chấp nhận kết bạn!');
      } else {
        await studentApi.removeFriend(userId);
        setFriendStatus('NONE');
        showSuccess('Đã hủy kết bạn / lời mời.');
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải hồ sơ sinh viên..." />;
  if (error || !profile) {
    return <AdminErrorBanner message={error || 'Không tìm thấy người dùng này.'} onRetry={load} />;
  }

  return (
    <div className="space-y-5">
      <button
        type="button"
        onClick={() => navigate(-1)}
        className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-primary hover:underline"
      >
        <ArrowLeft aria-hidden="true" className="w-4 h-4" /> Quay lại
      </button>

      <AdminCard className="p-6 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-center gap-4">
            {profile.avatarUrl ? (
              <img
                src={profile.avatarUrl}
                alt={profile.fullName}
                className="w-16 h-16 sm:w-20 sm:h-20 rounded-full object-cover border-2 border-sf-primary/40 shrink-0"
              />
            ) : (
              <div className="w-16 h-16 sm:w-20 sm:h-20 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xl font-extrabold flex items-center justify-center shrink-0">
                {(profile.fullName || 'S').charAt(0).toUpperCase()}
              </div>
            )}
            <div className="space-y-1">
              <div className="flex flex-wrap items-center gap-2">
                <h1 className="text-xl font-extrabold text-sf-on-surface">{profile.fullName}</h1>
                {profile.reviewerBadge && (
                  <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold">
                    <Award aria-hidden="true" className="w-3.5 h-3.5" /> {profile.reviewerBadge}
                  </span>
                )}
              </div>
              {profile.username && (
                <p className="text-xs text-sf-on-surface-variant">@{profile.username}</p>
              )}
              {profile.universityName && (
                <p className="text-xs font-semibold text-sf-primary flex items-center gap-1">
                  <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                  {profile.universityName}
                </p>
              )}
              {profile.bio && (
                <p className="text-xs text-sf-on-surface-variant max-w-lg">{profile.bio}</p>
              )}
            </div>
          </div>

          {!isSelf && (
            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                disabled={busy}
                onClick={handleFriendAction}
                className={`inline-flex items-center gap-1.5 px-4 py-2 rounded-full text-xs font-bold transition ${
                  friendStatus === 'FRIENDS'
                    ? 'bg-sf-surface-variant text-sf-on-surface'
                    : 'bg-sf-primary text-sf-on-primary'
                }`}
              >
                {friendStatus === 'FRIENDS' ? (
                  <>
                    <UserCheck aria-hidden="true" className="w-3.5 h-3.5" /> Bạn bè
                  </>
                ) : friendStatus === 'REQUEST_SENT' ? (
                  <>
                    <UserMinus aria-hidden="true" className="w-3.5 h-3.5" /> Hủy lời mời
                  </>
                ) : friendStatus === 'REQUEST_RECEIVED' ? (
                  <>
                    <UserPlus aria-hidden="true" className="w-3.5 h-3.5" /> Chấp nhận kết bạn
                  </>
                ) : (
                  <>
                    <UserPlus aria-hidden="true" className="w-3.5 h-3.5" /> Kết bạn
                  </>
                )}
              </button>

              <button
                type="button"
                disabled={busy}
                onClick={handleToggleFollow}
                className={`inline-flex items-center gap-1.5 px-4 py-2 rounded-full border text-xs font-bold transition ${
                  isFollowing
                    ? 'border-sf-primary bg-sf-soft text-sf-primary'
                    : 'border-sf-card-border bg-sf-surface text-sf-on-surface'
                }`}
              >
                <Users aria-hidden="true" className="w-3.5 h-3.5" />
                {isFollowing ? 'Đang theo dõi' : 'Theo dõi'}
              </button>

              <Link
                to={`/student/chat?user=${encodeURIComponent(userId)}`}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold"
              >
                <MessageCircle aria-hidden="true" className="w-3.5 h-3.5" /> Nhắn tin
              </Link>
            </div>
          )}
        </div>

        {/* Stats row */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-2 border-t border-sf-outline-variant/60 text-center tabular-nums">
          <div className="p-2.5 rounded-xl bg-sf-soft/60">
            <p className="text-lg font-extrabold text-sf-primary">{profile.rewardPoints || 0}</p>
            <p className="text-[11px] text-sf-on-surface-variant">Điểm thưởng</p>
          </div>
          <div className="p-2.5 rounded-xl bg-sf-soft/60">
            <p className="text-lg font-extrabold text-sf-on-surface">{profile.totalReviews || 0}</p>
            <p className="text-[11px] text-sf-on-surface-variant">Đánh giá</p>
          </div>
          <div className="p-2.5 rounded-xl bg-sf-soft/60">
            <p className="text-lg font-extrabold text-sf-on-surface">{followCounts.followersCount}</p>
            <p className="text-[11px] text-sf-on-surface-variant">Người theo dõi</p>
          </div>
          <div className="p-2.5 rounded-xl bg-sf-soft/60">
            <p className="text-lg font-extrabold text-sf-on-surface">{followCounts.followingCount}</p>
            <p className="text-[11px] text-sf-on-surface-variant">Đang theo dõi</p>
          </div>
        </div>
      </AdminCard>

      {/* Tabs */}
      <div className="flex gap-2">
        <button
          type="button"
          onClick={() => setTab('posts')}
          className={`px-4 py-2 rounded-full text-xs font-bold ${
            tab === 'posts'
              ? 'bg-sf-primary text-sf-on-primary'
              : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant'
          }`}
        >
          Bài viết ({posts.length})
        </button>
        <button
          type="button"
          onClick={() => setTab('checkins')}
          className={`px-4 py-2 rounded-full text-xs font-bold ${
            tab === 'checkins'
              ? 'bg-sf-primary text-sf-on-primary'
              : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant'
          }`}
        >
          Check-in ({checkIns.length})
        </button>
      </div>

      {tab === 'posts' ? (
        posts.length === 0 ? (
          <EmptyState title="Chưa có bài viết công khai nào" />
        ) : (
          <div className="space-y-3">
            {posts.map((p) => (
              <AdminCard key={p.postId} className="p-4 space-y-2">
                {p.title && <h2 className="text-sm font-bold text-sf-on-surface">{p.title}</h2>}
                {p.content && <p className="text-xs sm:text-sm text-sf-on-surface">{p.content}</p>}
                <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                  {formatDateTime(p.createdAt)} · {p.likeCount || 0} thích · {p.commentCount || 0}{' '}
                  bình luận
                </p>
              </AdminCard>
            ))}
          </div>
        )
      ) : checkIns.length === 0 ? (
        <EmptyState title="Chưa có lịch sử check-in" />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {checkIns.map((ck) => (
            <Link
              key={ck.checkinId}
              to={`/student/place/${ck.placeId}`}
              className="p-4 rounded-2xl bg-sf-surface border border-sf-card-border hover:border-sf-primary/50 flex items-center gap-3 transition"
            >
              <div className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                <MapPin aria-hidden="true" className="w-5 h-5" />
              </div>
              <div className="min-w-0">
                <p className="text-sm font-bold text-sf-on-surface truncate">
                  {ck.placeName || ck.placeId}
                </p>
                <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                  Check-in lúc {formatDateTime(ck.createdAt)}
                </p>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
};

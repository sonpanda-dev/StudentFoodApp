import React, { useEffect, useId, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import {
  Bookmark,
  Calendar,
  Check,
  Compass,
  Download,
  Film,
  GraduationCap,
  Heart,
  ImagePlus,
  Loader2,
  MapPin,
  MessageCircle,
  MessageSquare,
  Plus,
  Send,
  Share2,
  Trash2,
  Trophy,
  UserCheck,
  UserPlus,
  Users,
  Utensils,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type {
  CommentItem,
  CommunityPost,
  FoodBuddyInterestItem,
  FoodBuddyItem,
  FoodieMeetup,
  FoodieSquad,
  FriendItem,
  RestaurantSummary,
  SquadMember,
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
import { StudentGuestLoginCard, StudentPlaceCard } from '../../components/student/PlaceCard';

type CommTab = 'feed' | 'videos' | 'group' | 'campus' | 'friends';

const COMM_TABS: Array<{ key: CommTab; label: string }> = [
  { key: 'feed', label: 'Bảng tin' },
  { key: 'videos', label: 'Video ngắn' },
  { key: 'group', label: 'Nhóm trường' },
  { key: 'campus', label: 'Quanh trường' },
  { key: 'friends', label: 'Bạn bè & Hội nhóm' },
];

const MEAL_LABELS: Record<string, string> = {
  LUNCH: 'Ăn trưa',
  DINNER: 'Ăn tối',
  COFFEE: 'Cà phê / Học bài',
  SNACK: 'Ăn vặt',
};

export const StudentCommunityPage: React.FC = () => {
  const { user, isAuthenticated } = useAuth();
  const { selectedUniversity, openUniPicker } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const initialTab = (searchParams.get('tab') as CommTab) || 'feed';
  const [tab, setTab] = useState<CommTab>(
    COMM_TABS.some((t) => t.key === initialTab) ? initialTab : 'feed'
  );

  // Feed / Group posts
  const [posts, setPosts] = useState<CommunityPost[]>([]);
  const [postSort, setPostSort] = useState<'LATEST' | 'TRENDING'>('LATEST');
  const [postPage, setPostPage] = useState(0);
  const [postTotalPages, setPostTotalPages] = useState(0);
  const [postTotalElements, setPostTotalElements] = useState(0);
  const [uniMembers, setUniMembers] = useState<number>(0);

  // Videos
  const [videos, setVideos] = useState<CommunityPost[]>([]);

  // Campus Nearby
  const [campusPlaces, setCampusPlaces] = useState<RestaurantSummary[]>([]);

  // Friends, Food Buddy, Squads
  const [buddies, setBuddies] = useState<FoodBuddyItem[]>([]);
  const [squads, setSquads] = useState<FoodieSquad[]>([]);
  const [friends, setFriends] = useState<FriendItem[]>([]);
  const [friendRequests, setFriendRequests] = useState<FriendItem[]>([]);
  const [squadSearch, setSquadSearch] = useState('');

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Create Post modal
  const [postModalOpen, setPostModalOpen] = useState(false);
  const [editingPost, setEditingPost] = useState<CommunityPost | null>(null);
  const [pTitle, setPTitle] = useState('');
  const [pContent, setPContent] = useState('');
  const [pImages, setPImages] = useState<string[]>([]);
  const [pUploading, setPUploading] = useState(false);
  const [pSaving, setPSaving] = useState(false);
  const [deletePostTarget, setDeletePostTarget] = useState<CommunityPost | null>(null);

  // Create Video modal
  const [videoModalOpen, setVideoModalOpen] = useState(false);
  const [vTitle, setVTitle] = useState('');
  const [vContent, setVContent] = useState('');
  const [vUrl, setVUrl] = useState('');
  const [vUploading, setVUploading] = useState(false);
  const [vSaving, setVSaving] = useState(false);

  // Post Comments modal
  const [commentPost, setCommentPost] = useState<CommunityPost | null>(null);
  const [comments, setComments] = useState<CommentItem[]>([]);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [commentSending, setCommentSending] = useState(false);

  // Create Food Buddy modal
  const [buddyModalOpen, setBuddyModalOpen] = useState(false);
  const [bMeal, setBMeal] = useState<'LUNCH' | 'DINNER' | 'COFFEE' | 'SNACK'>('LUNCH');
  const [bMessage, setBMessage] = useState('');
  const [bLocation, setBLocation] = useState('');
  const [bSaving, setBSaving] = useState(false);

  // Food Buddy Approval modal
  const [manageBuddy, setManageBuddy] = useState<FoodBuddyItem | null>(null);
  const [buddyInterests, setBuddyInterests] = useState<FoodBuddyInterestItem[]>([]);
  const [buddyInterestsLoading, setBuddyInterestsLoading] = useState(false);

  // Create Squad modal
  const [squadModalOpen, setSquadModalOpen] = useState(false);
  const [sqName, setSqName] = useState('');
  const [sqDesc, setSqDesc] = useState('');
  const [sqCategory, setSqCategory] = useState('Ẩm thực sinh viên');
  const [sqLocation, setSqLocation] = useState('');
  const [sqSaving, setSqSaving] = useState(false);

  // Squad Detail Modal (Meetups + Members + Chat)
  const [activeSquad, setActiveSquad] = useState<FoodieSquad | null>(null);
  const [squadTab, setSquadTab] = useState<'meetups' | 'members'>('meetups');
  const [squadMeetups, setSquadMeetups] = useState<FoodieMeetup[]>([]);
  const [squadMembers, setSquadMembers] = useState<SquadMember[]>([]);
  const [squadDetailLoading, setSquadDetailLoading] = useState(false);
  const [meetupTitle, setMeetupTitle] = useState('');
  const [meetupDate, setMeetupDate] = useState('');
  const [meetupTarget, setMeetupTarget] = useState('4');
  const [meetupSaving, setMeetupSaving] = useState(false);

  const postImgUploadId = useId();
  const videoUploadId = useId();

  const changeTab = (next: CommTab) => {
    setTab(next);
    setPostPage(0);
    setSearchParams({ tab: next }, { replace: true });
  };

  const loadTabData = async () => {
    if (!isAuthenticated) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      if (tab === 'feed') {
        const res = await studentApi.getCommunityPosts({
          page: postPage,
          size: 10,
          sortBy: postSort,
        });
        setPosts(res?.content || []);
        setPostTotalPages(res?.totalPages || 0);
        setPostTotalElements(res?.totalElements || 0);
      } else if (tab === 'group') {
        if (selectedUniversity?.id) {
          const [res, count] = await Promise.all([
            studentApi.getCommunityPosts({
              page: postPage,
              size: 10,
              universityId: selectedUniversity.id,
              sortBy: postSort,
            }),
            studentApi.getUniversityMemberCount(selectedUniversity.id).catch(() => 0),
          ]);
          setPosts(res?.content || []);
          setPostTotalPages(res?.totalPages || 0);
          setPostTotalElements(res?.totalElements || 0);
          setUniMembers(count);
        } else {
          setPosts([]);
        }
      } else if (tab === 'videos') {
        const res = await studentApi.getCommunityVideos({
          page: 0,
          size: 15,
          universityId: selectedUniversity?.id,
        });
        setVideos(res?.content || []);
      } else if (tab === 'campus') {
        if (selectedUniversity?.id) {
          const res = await studentApi.getPlacesByUniversity(selectedUniversity.id, 0, 18);
          setCampusPlaces(res?.restaurants?.content || []);
        } else {
          setCampusPlaces([]);
        }
      } else if (tab === 'friends') {
        const [buddyPage, squadList, friendList, reqList] = await Promise.all([
          studentApi
            .getFoodBuddies({ page: 0, size: 15, universityId: selectedUniversity?.id })
            .catch(() => null),
          studentApi
            .getSquads({
              universityId: selectedUniversity?.id,
              keyword: squadSearch.trim() || undefined,
            })
            .catch(() => []),
          studentApi.getFriends().catch(() => []),
          studentApi.getFriendRequests().catch(() => []),
        ]);
        setBuddies(buddyPage?.content || []);
        setSquads(squadList);
        setFriends(friendList);
        setFriendRequests(reqList);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTabData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab, postPage, postSort, selectedUniversity?.id, isAuthenticated]);

  // Post actions
  const handleLikePost = async (post: CommunityPost) => {
    try {
      const res = await studentApi.toggleLikePost(post.postId);
      const patch = (list: CommunityPost[]) =>
        list.map((p) =>
          p.postId === post.postId
            ? { ...p, isLiked: res?.isLiked, likeCount: res?.likeCount }
            : p
        );
      setPosts(patch);
      setVideos(patch);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleSavePost = async (post: CommunityPost) => {
    try {
      const res = await studentApi.toggleSavePost(post.postId);
      const patch = (list: CommunityPost[]) =>
        list.map((p) =>
          p.postId === post.postId
            ? { ...p, isSaved: res?.isSaved, saveCount: res?.saveCount }
            : p
        );
      setPosts(patch);
      setVideos(patch);
      showSuccess(res?.isSaved ? 'Đã lưu bài viết.' : 'Đã bỏ lưu bài viết.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleSharePost = async (post: CommunityPost) => {
    try {
      const res = await studentApi.sharePost(post.postId).catch(() => null);
      const url = res?.shareUrl || `${window.location.origin}/student/community?tab=feed`;
      navigator.clipboard?.writeText(url);
      showSuccess('Đã sao chép đường dẫn bài viết!');
    } catch {
      showSuccess('Đã sao chép đường dẫn bài viết!');
    }
  };

  const openCreatePost = (existing?: CommunityPost) => {
    if (existing) {
      setEditingPost(existing);
      setPTitle(existing.title || '');
      setPContent(existing.content || '');
      setPImages(existing.images || []);
    } else {
      setEditingPost(null);
      setPTitle('');
      setPContent('');
      setPImages([]);
    }
    setPostModalOpen(true);
  };

  const handleSavePostForm = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!pContent.trim() && pImages.length === 0) {
      showError('Vui lòng nhập nội dung hoặc thêm ảnh cho bài viết.');
      return;
    }
    setPSaving(true);
    try {
      if (editingPost) {
        await studentApi.updatePost(editingPost.postId, {
          title: pTitle.trim() || undefined,
          content: pContent.trim(),
          images: pImages,
          universityId: selectedUniversity?.id,
        });
        showSuccess('Đã cập nhật bài viết.');
      } else {
        await studentApi.createPost({
          title: pTitle.trim() || undefined,
          content: pContent.trim(),
          images: pImages,
          universityId: tab === 'group' ? selectedUniversity?.id : selectedUniversity?.id,
        });
        showSuccess('Đăng bài viết cộng đồng thành công!');
      }
      setPostModalOpen(false);
      await loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setPSaving(false);
    }
  };

  const handleDeletePost = async () => {
    if (!deletePostTarget) return;
    try {
      await studentApi.deletePost(deletePostTarget.postId);
      setDeletePostTarget(null);
      showSuccess('Đã xóa bài viết.');
      await loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleSaveVideo = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!vTitle.trim() || !vUrl) {
      showError('Vui lòng nhập tiêu đề và tải video lên.');
      return;
    }
    setVSaving(true);
    try {
      await studentApi.createVideoPost({
        title: vTitle.trim(),
        content: vContent.trim() || undefined,
        videoUrl: vUrl,
        universityId: selectedUniversity?.id,
      });
      setVideoModalOpen(false);
      setVTitle('');
      setVContent('');
      setVUrl('');
      showSuccess('Đăng video ngắn thành công!');
      await loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setVSaving(false);
    }
  };

  const openComments = async (post: CommunityPost) => {
    setCommentPost(post);
    setCommentsLoading(true);
    try {
      setComments(await studentApi.getPostComments(post.postId));
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCommentsLoading(false);
    }
  };

  const handleSendComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!commentPost || !commentText.trim()) return;
    setCommentSending(true);
    try {
      await studentApi.addPostComment(commentPost.postId, { content: commentText.trim() });
      setCommentText('');
      setComments(await studentApi.getPostComments(commentPost.postId));
      loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCommentSending(false);
    }
  };

  // Food Buddy actions
  const handleCreateBuddy = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!bMessage.trim()) return;
    setBSaving(true);
    try {
      await studentApi.createFoodBuddy({
        mealType: bMeal,
        message: bMessage.trim(),
        location: bLocation.trim() || undefined,
        universityId: selectedUniversity?.id,
      });
      setBuddyModalOpen(false);
      setBMessage('');
      setBLocation('');
      showSuccess('Đã đăng kèo rủ bạn đi ăn cùng!');
      await loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBSaving(false);
    }
  };

  const handleToggleBuddyInterest = async (buddy: FoodBuddyItem) => {
    try {
      const res = await studentApi.toggleFoodBuddyInterest(buddy.requestId);
      setBuddies((prev) =>
        prev.map((b) =>
          b.requestId === buddy.requestId
            ? {
                ...b,
                interested: Boolean(res?.isInterested),
                interestedCount: res?.interestedCount,
              }
            : b
        )
      );
      showSuccess(
        res?.isInterested
          ? 'Đã gửi yêu cầu tham gia kèo ăn cùng! Chờ chủ kèo duyệt nhé.'
          : 'Đã hủy tham gia kèo ăn cùng.'
      );
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const openManageBuddy = async (buddy: FoodBuddyItem) => {
    setManageBuddy(buddy);
    setBuddyInterestsLoading(true);
    try {
      setBuddyInterests(await studentApi.getFoodBuddyInterests(buddy.requestId));
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBuddyInterestsLoading(false);
    }
  };

  const handleDecideBuddy = async (userId: string, status: 'ACCEPTED' | 'DECLINED') => {
    if (!manageBuddy) return;
    try {
      await studentApi.decideFoodBuddyInterest(manageBuddy.requestId, userId, status);
      setBuddyInterests(await studentApi.getFoodBuddyInterests(manageBuddy.requestId));
      showSuccess(status === 'ACCEPTED' ? 'Đã chấp nhận bạn đi ăn cùng!' : 'Đã từ chối yêu cầu.');
      loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  // Squad actions
  const handleCreateSquad = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!sqName.trim()) return;
    setSqSaving(true);
    try {
      await studentApi.createSquad({
        name: sqName.trim(),
        description: sqDesc.trim() || undefined,
        category: sqCategory.trim() || undefined,
        location: sqLocation.trim() || undefined,
        universityId: selectedUniversity?.id,
      });
      setSquadModalOpen(false);
      setSqName('');
      setSqDesc('');
      setSqLocation('');
      showSuccess('Đã tạo Hội nhóm ẩm thực mới!');
      await loadTabData();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setSqSaving(false);
    }
  };

  const handleToggleJoinSquad = async (squad: FoodieSquad) => {
    try {
      const res = await studentApi.toggleJoinSquad(squad.squadId);
      setSquads((prev) =>
        prev.map((s) =>
          s.squadId === squad.squadId
            ? { ...s, joined: Boolean(res?.isJoined), memberCount: res?.memberCount ?? s.memberCount }
            : s
        )
      );
      if (activeSquad?.squadId === squad.squadId) {
        setActiveSquad((prev) =>
          prev
            ? {
                ...prev,
                joined: Boolean(res?.isJoined),
                memberCount: res?.memberCount ?? prev.memberCount,
              }
            : prev
        );
      }
      showSuccess(res?.isJoined ? `Đã tham gia hội "${squad.name}".` : `Đã rời hội "${squad.name}".`);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const openSquadDetail = async (squad: FoodieSquad) => {
    setActiveSquad(squad);
    setSquadTab('meetups');
    setSquadDetailLoading(true);
    try {
      const [detail, meetups, members] = await Promise.all([
        studentApi.getSquadDetail(squad.squadId).catch(() => squad),
        studentApi.getSquadMeetups(squad.squadId).catch(() => []),
        studentApi.getSquadMembers(squad.squadId).catch(() => []),
      ]);
      if (detail) setActiveSquad(detail);
      setSquadMeetups(meetups);
      setSquadMembers(members);
    } finally {
      setSquadDetailLoading(false);
    }
  };

  const handleCreateMeetup = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!activeSquad || !meetupTitle.trim() || !meetupDate) return;
    setMeetupSaving(true);
    try {
      await studentApi.createSquadMeetup(activeSquad.squadId, {
        title: meetupTitle.trim(),
        dateTime: meetupDate,
        targetMembers: Number(meetupTarget) || 4,
      });
      setMeetupTitle('');
      setMeetupDate('');
      setSquadMeetups(await studentApi.getSquadMeetups(activeSquad.squadId));
      showSuccess('Đã tạo kèo offline hội nhóm!');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setMeetupSaving(false);
    }
  };

  if (!isAuthenticated) {
    return (
      <StudentGuestLoginCard
        title="Tham gia Cộng đồng Ẩm thực Sinh viên SFood"
        description="Đăng nhập để đọc bảng tin review, xem video ngắn, vào nhóm trường, rủ bạn đi ăn cùng (Food Buddy) và tham gia các hội nhóm ẩm thực."
        redirect="/student/community"
      />
    );
  }

  return (
    <div className="space-y-4 lg:space-y-0">
      {/* =====================================================================
          MOBILE NATIVE ANDROID COMMUNITY TOP BAR & 5-ICON TABS (100% feed.png)
         ===================================================================== */}
      <div className="lg:hidden space-y-3">
        <div className="flex items-center justify-between gap-2 pt-0.5">
          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={openUniPicker}
              aria-label="Chọn khu vực trường học"
              title="Chọn trường / Khu vực"
              className="p-2 -ml-1 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <GraduationCap aria-hidden="true" className="w-5 h-5" />
            </button>
            <span className="font-extrabold text-xl tracking-tight">
              <span className="text-sf-primary">S</span>
              <span className="text-sf-brand-title">Food</span>
            </span>
          </div>

          <div className="flex items-center gap-1">
            <Link
              to="/student/explore"
              aria-label="Tìm kiếm cộng đồng và quán ăn"
              className="p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <MapPin aria-hidden="true" className="w-5 h-5" />
            </Link>
            <Link
              to="/student/chat"
              aria-label="Tin nhắn và chat nhóm"
              className="p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <MessageCircle aria-hidden="true" className="w-5 h-5" />
            </Link>
          </div>
        </div>

        {/* Exact Android 5-Icon Horizontal Tab Bar with Red Underline (feed.png!) */}
        <div
          role="tablist"
          aria-label="Khu vực cộng đồng"
          className="grid grid-cols-5 border-b border-sf-outline-variant/70 -mx-3.5 sm:mx-0"
        >
          {[
            { key: 'feed' as CommTab, label: 'Bảng tin', icon: MessageSquare },
            { key: 'videos' as CommTab, label: 'Video ngắn', icon: Film },
            { key: 'group' as CommTab, label: 'Nhóm trường', icon: Users },
            { key: 'campus' as CommTab, label: 'Quanh trường', icon: MapPin },
            { key: 'friends' as CommTab, label: 'Bạn bè', icon: UserCheck },
          ].map((t) => {
            const Icon = t.icon;
            const active = tab === t.key;
            return (
              <button
                key={t.key}
                type="button"
                role="tab"
                aria-selected={active}
                aria-label={t.label}
                title={t.label}
                onClick={() => changeTab(t.key)}
                className={`flex flex-col sm:flex-row items-center justify-center gap-1.5 py-2.5 border-b-[3px] transition ${
                  active
                    ? 'border-sf-primary text-sf-primary font-bold'
                    : 'border-transparent text-sf-on-surface-variant hover:text-sf-on-surface'
                }`}
              >
                <Icon aria-hidden="true" className="w-5 h-5" />
                <span className="hidden sm:inline text-xs">{t.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* =====================================================================
          DESKTOP 3-COLUMN SOCIAL WORKSPACE (lg+) / SINGLE STREAM (< 1024px)
         ===================================================================== */}
      <div className="lg:grid lg:grid-cols-12 lg:gap-6 items-start">
        {/* Left Sticky Navigation Rail (Desktop Only — 3 cols) */}
        <aside className="hidden lg:block lg:col-span-3 lg:sticky lg:top-[88px] space-y-4">
          <AdminCard className="p-4 space-y-3">
            <div className="px-2 pt-1">
              <h1 className="text-lg font-extrabold text-sf-on-surface tracking-tight">
                Cộng đồng Sinh viên
              </h1>
              <p className="text-xs text-sf-on-surface-variant mt-0.5">
                Review thật, video ngắn &amp; hội ăn uống cùng trường
              </p>
            </div>

            <nav aria-label="Điều hướng cộng đồng" className="space-y-1">
              {[
                { key: 'feed' as CommTab, label: 'Bảng tin chung', icon: MessageSquare },
                { key: 'videos' as CommTab, label: 'Video ngắn (Reels)', icon: Film },
                { key: 'group' as CommTab, label: 'Nhóm trường học', icon: Users },
                { key: 'campus' as CommTab, label: 'Quán quanh trường', icon: MapPin },
                { key: 'friends' as CommTab, label: 'Bạn bè & Hội nhóm', icon: UserCheck },
              ].map((t) => {
                const Icon = t.icon;
                const active = tab === t.key;
                return (
                  <button
                    key={t.key}
                    type="button"
                    onClick={() => changeTab(t.key)}
                    className={`w-full flex items-center gap-3 px-3.5 py-2.5 rounded-2xl text-sm font-bold transition ${
                      active
                        ? 'bg-sf-primary text-white shadow-sm'
                        : 'text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                    }`}
                  >
                    <Icon aria-hidden="true" className="w-4 h-4 shrink-0" />
                    <span className="truncate">{t.label}</span>
                  </button>
                );
              })}
            </nav>
          </AdminCard>

          {/* Desktop Quick Create & Messaging Card */}
          <AdminCard className="p-4 space-y-2.5">
            <p className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant px-1">
              Tạo nội dung nhanh
            </p>
            <button
              type="button"
              onClick={() => openCreatePost()}
              className="w-full h-10 rounded-full sf-gradient-btn text-white text-xs font-extrabold inline-flex items-center justify-center gap-1.5 shadow-sm hover:opacity-95 transition"
            >
              <Plus aria-hidden="true" className="w-4 h-4" /> Đăng bài viết mới
            </button>
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => setVideoModalOpen(true)}
                className="h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold inline-flex items-center justify-center gap-1.5 hover:bg-sf-primary-container transition"
              >
                <Film aria-hidden="true" className="w-3.5 h-3.5" /> Đăng Video
              </button>
              <button
                type="button"
                onClick={() => setBuddyModalOpen(true)}
                className="h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold inline-flex items-center justify-center gap-1.5 hover:bg-sf-primary-container transition"
              >
                <Utensils aria-hidden="true" className="w-3.5 h-3.5" /> Rủ ăn cùng
              </button>
            </div>
            <Link
              to="/student/chat"
              className="w-full h-9 rounded-xl bg-sf-surface-variant/65 text-sf-on-surface text-xs font-bold inline-flex items-center justify-center gap-1.5 hover:bg-sf-surface-variant transition"
            >
              <MessageCircle aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Mở hộp thư &amp; Chat nhóm
            </Link>
          </AdminCard>
        </aside>

        {/* Center Main Stream (6 cols for Feed/Group reading width, 9 cols for Videos/Campus/Friends grids) */}
        <div
          className={`space-y-4 min-w-0 ${
            tab === 'feed' || tab === 'group' ? 'lg:col-span-6' : 'lg:col-span-9'
          }`}
        >

      {/* Facebook-style Composer Card on Feed & Group tabs (exact feed.png!) */}
      {(tab === 'feed' || tab === 'group') && (
        <AdminCard className="overflow-hidden">
          <div className="p-3.5 flex items-center gap-3">
            {user?.avatarUrl ? (
              <img
                src={user.avatarUrl}
                alt={user.fullName}
                className="w-11 h-11 rounded-full object-cover shrink-0"
              />
            ) : (
              <div className="w-11 h-11 rounded-full bg-sf-primary text-white font-extrabold text-base flex items-center justify-center shrink-0">
                {(user?.fullName || 'S').charAt(0).toUpperCase()}
              </div>
            )}
            <button
              type="button"
              onClick={() => openCreatePost()}
              className="flex-1 text-left px-4 py-2.5 rounded-full bg-sf-surface-variant/70 text-sm text-sf-on-surface-variant hover:bg-sf-surface-variant transition truncate"
            >
              Bạn đang nghĩ gì? Viết cảm nhận...
            </button>
          </div>
          <div className="grid grid-cols-2 border-t border-sf-outline-variant/60 divide-x divide-sf-outline-variant/60">
            <button
              type="button"
              onClick={() => openCreatePost()}
              className="py-2.5 inline-flex items-center justify-center gap-2 text-xs font-bold text-sf-on-surface hover:bg-sf-soft/50 transition"
            >
              <ImagePlus aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              Ảnh / Cảm nhận
            </button>
            <button
              type="button"
              onClick={() => setVideoModalOpen(true)}
              className="py-2.5 inline-flex items-center justify-center gap-2 text-xs font-bold text-sf-on-surface hover:bg-sf-soft/50 transition"
            >
              <Film aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              Video ngắn
            </button>
          </div>
        </AdminCard>
      )}

      {error && <AdminErrorBanner message={error} onRetry={loadTabData} />}

      {/* ===== TAB 1 & TAB 3: FEED & UNIVERSITY GROUP ===== */}
      {(tab === 'feed' || tab === 'group') && (
        <div className="space-y-4">
          {tab === 'group' && (
            <AdminCard className="p-5 flex flex-wrap items-center justify-between gap-4 bg-sf-soft/60">
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 rounded-2xl bg-sf-primary text-sf-on-primary flex items-center justify-center shrink-0">
                  <GraduationCap aria-hidden="true" className="w-6 h-6" />
                </div>
                <div>
                  <h2 className="text-base font-extrabold text-sf-on-surface">
                    {selectedUniversity
                      ? `Nhóm ${selectedUniversity.shortName || selectedUniversity.name}`
                      : 'Chưa chọn trường đại học'}
                  </h2>
                  <p className="text-xs text-sf-on-surface-variant tabular-nums">
                    {selectedUniversity
                      ? `${uniMembers} thành viên · ${postTotalElements} bài viết`
                      : 'Hãy chọn trường đại học của bạn để vào nhóm sinh viên cùng trường'}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={openUniPicker}
                className="px-4 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-primary hover:border-sf-primary"
              >
                {selectedUniversity ? 'Đổi trường khác' : 'Chọn trường ngay'}
              </button>
            </AdminCard>
          )}

          {/* Sort toggle */}
          {(tab === 'feed' || selectedUniversity) && (
            <div className="flex items-center justify-between gap-2">
              <div className="inline-flex rounded-full bg-sf-surface-variant p-1">
                <button
                  type="button"
                  onClick={() => {
                    setPostSort('LATEST');
                    setPostPage(0);
                  }}
                  className={`px-3.5 py-1 rounded-full text-xs font-bold transition ${
                    postSort === 'LATEST'
                      ? 'bg-sf-surface text-sf-primary shadow-sm'
                      : 'text-sf-on-surface-variant'
                  }`}
                >
                  Mới nhất
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setPostSort('TRENDING');
                    setPostPage(0);
                  }}
                  className={`px-3.5 py-1 rounded-full text-xs font-bold transition ${
                    postSort === 'TRENDING'
                      ? 'bg-sf-surface text-sf-primary shadow-sm'
                      : 'text-sf-on-surface-variant'
                  }`}
                >
                  Nổi bật
                </button>
              </div>
              <button
                type="button"
                onClick={() => openCreatePost()}
                className="text-xs font-bold text-sf-primary hover:underline"
              >
                + Viết bài chia sẻ mới
              </button>
            </div>
          )}

          {loading ? (
            <LoadingSpinner label="Đang tải bài viết cộng đồng..." />
          ) : posts.length === 0 ? (
            <EmptyState
              title="Chưa có bài viết nào"
              subtitle="Hãy là người đầu tiên chia sẻ quán ngon hoặc trải nghiệm ẩm thực sinh viên!"
            />
          ) : (
            <div className="space-y-4">
              {posts.map((post) => {
                const isMine = user?.userId && post.userId === user.userId;
                return (
                  <AdminCard key={post.postId} className="p-5 space-y-3.5">
                    <div className="flex items-start justify-between gap-3">
                      <div className="flex items-center gap-3">
                        {post.authorAvatar ? (
                          <img
                            src={post.authorAvatar}
                            alt={post.authorName}
                            loading="lazy"
                            className="w-10 h-10 rounded-full object-cover border border-sf-card-border"
                          />
                        ) : (
                          <div className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center">
                            {(post.authorName || 'S').charAt(0).toUpperCase()}
                          </div>
                        )}
                        <div>
                          <div className="flex flex-wrap items-center gap-1.5">
                            <Link
                              to={`/student/user/${post.userId}`}
                              className="text-sm font-bold text-sf-on-surface hover:text-sf-primary"
                            >
                              {post.authorName || 'Sinh viên'}
                            </Link>
                            {post.universityShortName && (
                              <span className="px-2 py-0.5 rounded-full bg-sf-primary-container/70 text-sf-on-primary-container text-[10px] font-bold">
                                {post.universityShortName}
                              </span>
                            )}
                          </div>
                          <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            {formatDateTime(post.createdAt)}
                            {post.locationName ? ` · ${post.locationName}` : ''}
                          </p>
                        </div>
                      </div>

                      {isMine && (
                        <div className="flex items-center gap-1.5">
                          <button
                            type="button"
                            onClick={() => openCreatePost(post)}
                            className="px-2.5 py-1 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold"
                          >
                            Sửa
                          </button>
                          <button
                            type="button"
                            onClick={() => setDeletePostTarget(post)}
                            className="px-2.5 py-1 rounded-full text-[11px] font-bold"
                            style={{ color: 'var(--sf-status-closed)' }}
                          >
                            Xóa
                          </button>
                        </div>
                      )}
                    </div>

                    {post.title && <h3 className="text-base font-bold text-sf-on-surface">{post.title}</h3>}
                    {post.content && (
                      <p className="text-sm text-sf-on-surface leading-relaxed whitespace-pre-wrap">
                        {post.content}
                      </p>
                    )}

                    {post.placeId && (
                      <Link
                        to={`/student/place/${post.placeId}`}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90"
                      >
                        <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                        Xem quán đính kèm
                      </Link>
                    )}

                    {post.images && post.images.length > 0 && (
                      <div
                        className={`grid gap-2 ${
                          post.images.length === 1 ? 'grid-cols-1' : 'grid-cols-2 sm:grid-cols-3'
                        }`}
                      >
                        {post.images.map((u, idx) => (
                          <img
                            key={idx}
                            src={u}
                            alt={`Ảnh bài viết ${idx + 1}`}
                            loading="lazy"
                            className="w-full max-h-80 object-cover rounded-2xl border border-sf-outline-variant/60"
                          />
                        ))}
                      </div>
                    )}

                    {post.videoUrl && (
                      <video
                        src={post.videoUrl}
                        poster={post.thumbnailUrl}
                        controls
                        className="w-full max-h-96 rounded-2xl bg-black"
                      />
                    )}

                    <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-sf-outline-variant/50 text-xs tabular-nums">
                      <button
                        type="button"
                        onClick={() => handleLikePost(post)}
                        className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full border font-bold transition ${
                          post.isLiked
                            ? 'bg-red-600 border-red-600 text-white'
                            : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                        }`}
                      >
                        <Heart aria-hidden="true" className="w-3.5 h-3.5" /> {post.likeCount || 0}
                      </button>
                      <button
                        type="button"
                        onClick={() => openComments(post)}
                        className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant font-bold hover:text-sf-primary"
                      >
                        <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" />{' '}
                        {post.commentCount || 0}
                      </button>
                      <button
                        type="button"
                        onClick={() => handleSavePost(post)}
                        className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full border font-bold transition ${
                          post.isSaved
                            ? 'bg-sf-primary-container border-sf-primary/40 text-sf-on-primary-container'
                            : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant'
                        }`}
                      >
                        <Bookmark aria-hidden="true" className="w-3.5 h-3.5" /> Lưu
                      </button>
                      <button
                        type="button"
                        onClick={() => handleSharePost(post)}
                        className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant font-bold hover:text-sf-primary"
                      >
                        <Share2 aria-hidden="true" className="w-3.5 h-3.5" /> Chia sẻ
                      </button>
                    </div>
                  </AdminCard>
                );
              })}

              <AdminCard className="overflow-hidden">
                <Pagination
                  page={postPage}
                  totalPages={postTotalPages}
                  totalElements={postTotalElements}
                  onPageChange={setPostPage}
                />
              </AdminCard>
            </div>
          )}
        </div>
      )}

      {/* ===== TAB 2: SHORT VIDEOS / REELS ===== */}
      {tab === 'videos' && (
        <div>
          {loading ? (
            <LoadingSpinner label="Đang tải video ngắn..." />
          ) : videos.length === 0 ? (
            <EmptyState
              title="Chưa có video ngắn nào"
              subtitle="Hãy đăng video review món ngon đầu tiên của bạn!"
              action={
                <button
                  type="button"
                  onClick={() => setVideoModalOpen(true)}
                  className="px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
                >
                  Đăng Video ngay
                </button>
              }
            />
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {videos.map((v) => (
                <AdminCard key={v.postId} className="overflow-hidden flex flex-col">
                  <div className="relative bg-black aspect-[9/12] max-h-[460px]">
                    <video
                      src={v.videoUrl}
                      poster={v.thumbnailUrl}
                      controls
                      playsInline
                      className="w-full h-full object-contain"
                    />
                  </div>
                  <div className="p-4 space-y-2.5 flex-1 flex flex-col justify-between">
                    <div>
                      <div className="flex items-center justify-between gap-2">
                        <Link
                          to={`/student/user/${v.userId}`}
                          className="text-xs font-bold text-sf-primary hover:underline truncate"
                        >
                          @{v.authorName}
                        </Link>
                        <span className="text-[10px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(v.createdAt)}
                        </span>
                      </div>
                      <h3 className="text-sm font-bold text-sf-on-surface mt-1 line-clamp-1">
                        {v.title || 'Video ẩm thực'}
                      </h3>
                      {v.content && (
                        <p className="text-xs text-sf-on-surface-variant line-clamp-2 mt-0.5">
                          {v.content}
                        </p>
                      )}
                    </div>

                    <div className="flex items-center justify-between gap-1.5 pt-2 border-t border-sf-outline-variant/50 text-xs tabular-nums">
                      <button
                        type="button"
                        onClick={() => handleLikePost(v)}
                        className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full font-bold ${
                          v.isLiked ? 'bg-red-600 text-white' : 'bg-sf-soft text-sf-on-surface'
                        }`}
                      >
                        <Heart aria-hidden="true" className="w-3.5 h-3.5" /> {v.likeCount || 0}
                      </button>
                      <button
                        type="button"
                        onClick={() => openComments(v)}
                        className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-soft text-sf-on-surface font-bold"
                      >
                        <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" />{' '}
                        {v.commentCount || 0}
                      </button>
                      <button
                        type="button"
                        onClick={() => handleSavePost(v)}
                        aria-label="Lưu video"
                        className={`p-1.5 rounded-full ${
                          v.isSaved
                            ? 'bg-sf-primary text-sf-on-primary'
                            : 'bg-sf-soft text-sf-on-surface-variant'
                        }`}
                      >
                        <Bookmark aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                      {v.videoUrl && (
                        <a
                          href={v.videoUrl}
                          download
                          target="_blank"
                          rel="noreferrer"
                          aria-label="Tải video"
                          className="p-1.5 rounded-full bg-sf-soft text-sf-on-surface-variant hover:text-sf-primary"
                        >
                          <Download aria-hidden="true" className="w-3.5 h-3.5" />
                        </a>
                      )}
                    </div>
                  </div>
                </AdminCard>
              ))}
            </div>
          )}
        </div>
      )}

      {/* ===== TAB 4: CAMPUS NEARBY ===== */}
      {tab === 'campus' && (
        <div className="space-y-4">
          <AdminCard className="p-4 flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="text-sm font-bold text-sf-on-surface">
                Quán ăn quanh {selectedUniversity?.name || 'trường đại học'}
              </h2>
              <p className="text-xs text-sf-on-surface-variant">
                Tổng hợp các quán ngon gần cổng trường được sinh viên lui tới nhiều nhất
              </p>
            </div>
            <div className="flex gap-2">
              <button
                type="button"
                onClick={openUniPicker}
                className="px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary"
              >
                Đổi trường
              </button>
              <Link
                to="/student/nearby"
                className="px-3.5 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                Mở bản đồ đầy đủ
              </Link>
            </div>
          </AdminCard>

          {loading ? (
            <LoadingSpinner />
          ) : !selectedUniversity ? (
            <EmptyState
              title="Chưa chọn trường đại học"
              subtitle="Chọn trường của bạn để xem danh sách quán ngon quanh cổng trường."
              action={
                <button
                  type="button"
                  onClick={openUniPicker}
                  className="px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
                >
                  Chọn trường đại học
                </button>
              }
            />
          ) : campusPlaces.length === 0 ? (
            <EmptyState title="Chưa có quán nào gắn với trường này" />
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {campusPlaces.map((p) => (
                <StudentPlaceCard key={p.placeId} place={p} />
              ))}
            </div>
          )}
        </div>
      )}

      {/* ===== TAB 5: FRIENDS, FOOD BUDDY & FOODIE SQUADS ===== */}
      {tab === 'friends' && (
        <div className="space-y-6">
          {/* Friend Requests Banner */}
          {friendRequests.length > 0 && (
            <AdminCard className="p-4 border-sf-primary/45 space-y-3">
              <h2 className="text-sm font-bold text-sf-on-surface flex items-center gap-2">
                <UserPlus aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Lời mời kết bạn ({friendRequests.length})
              </h2>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5">
                {friendRequests.map((req) => (
                  <div
                    key={req.friendId || req.userId}
                    className="p-3 rounded-2xl bg-sf-soft/60 border border-sf-card-border flex items-center justify-between gap-2"
                  >
                    <Link
                      to={`/student/user/${req.friendId}`}
                      className="text-xs font-bold text-sf-on-surface hover:text-sf-primary truncate"
                    >
                      {req.friendName}
                    </Link>
                    <div className="flex items-center gap-1.5 shrink-0">
                      <button
                        type="button"
                        onClick={async () => {
                          try {
                            await studentApi.acceptFriendRequest(req.friendId);
                            showSuccess(`Đã kết bạn với ${req.friendName}!`);
                            loadTabData();
                          } catch (err) {
                            showError(extractErrorMessage(err));
                          }
                        }}
                        className="px-2.5 py-1 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold"
                      >
                        Đồng ý
                      </button>
                      <button
                        type="button"
                        onClick={async () => {
                          try {
                            await studentApi.removeFriend(req.friendId);
                            loadTabData();
                          } catch (err) {
                            showError(extractErrorMessage(err));
                          }
                        }}
                        className="px-2.5 py-1 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-[11px] font-semibold"
                      >
                        Bỏ qua
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </AdminCard>
          )}

          {/* Food Buddy Section */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <h2 className="text-base font-bold text-sf-on-surface">
                  Rủ bạn đi ăn cùng (Food Buddy)
                </h2>
                <p className="text-xs text-sf-on-surface-variant">
                  Tìm bạn ghép bàn ăn trưa, đi ăn tối hoặc ngồi cà phê chạy deadline cùng trường
                </p>
              </div>
              <button
                type="button"
                onClick={() => setBuddyModalOpen(true)}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                <Plus aria-hidden="true" className="w-3.5 h-3.5" /> Tạo kèo mới
              </button>
            </div>

            {loading ? (
              <LoadingSpinner />
            ) : buddies.length === 0 ? (
              <EmptyState title="Chưa có kèo rủ ăn cùng nào" />
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3.5">
                {buddies.map((b) => {
                  const isHost = user?.userId && b.userId === user.userId;
                  return (
                    <AdminCard key={b.requestId} className="p-4 flex flex-col justify-between gap-3">
                      <div className="space-y-2">
                        <div className="flex items-center justify-between gap-2">
                          <span className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                            {MEAL_LABELS[b.mealType] || b.mealType}
                          </span>
                          <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            {b.interestedCount || 0} quan tâm
                          </span>
                        </div>
                        <p className="text-sm font-bold text-sf-on-surface">{b.message}</p>
                        {b.location && (
                          <p className="text-xs text-sf-on-surface-variant flex items-center gap-1">
                            <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
                            {b.location}
                          </p>
                        )}
                        <p className="text-[11px] text-sf-on-surface-variant">
                          Bởi{' '}
                          <Link
                            to={`/student/user/${b.userId}`}
                            className="font-bold text-sf-primary hover:underline"
                          >
                            {b.userName}
                          </Link>
                          {b.universityShortName ? ` · ${b.universityShortName}` : ''}
                        </p>
                      </div>

                      <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-sf-outline-variant/50">
                        {isHost ? (
                          <button
                            type="button"
                            onClick={() => openManageBuddy(b)}
                            className="flex-1 py-2 px-3 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
                          >
                            Duyệt thành viên ({b.pendingCount || 0})
                          </button>
                        ) : (
                          <button
                            type="button"
                            onClick={() => handleToggleBuddyInterest(b)}
                            className={`flex-1 py-2 px-3 rounded-full text-xs font-bold transition ${
                              b.interested
                                ? 'bg-sf-surface-variant text-sf-on-surface'
                                : 'bg-sf-primary text-sf-on-primary'
                            }`}
                          >
                            {b.interested ? 'Đã tham gia (Hủy)' : 'Xin ghép kèo'}
                          </button>
                        )}

                        {(isHost || b.canAccessGroupChat) && (
                          <Link
                            to={`/student/chat?buddy=${encodeURIComponent(b.requestId)}`}
                            className="inline-flex items-center gap-1 px-3 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold"
                          >
                            <MessageCircle aria-hidden="true" className="w-3.5 h-3.5" /> Chat nhóm
                          </Link>
                        )}
                      </div>
                    </AdminCard>
                  );
                })}
              </div>
            )}
          </section>

          {/* Foodie Squads Section */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <h2 className="text-base font-bold text-sf-on-surface">
                  Hội nhóm Ẩm thực (Foodie Squads)
                </h2>
                <p className="text-xs text-sf-on-surface-variant">
                  Tham gia hội cùng gu ăn uống, tạo kèo offline và trò chuyện nhóm
                </p>
              </div>
              <div className="flex items-center gap-2">
                <input aria-label="Nhập thông tin"
                  type="search"
                  value={squadSearch}
                  onChange={(e) => setSquadSearch(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') loadTabData();
                  }}
                  placeholder="Tìm hội nhóm..."
                  className="px-3.5 py-1.5 text-xs rounded-full border border-sf-outline-variant bg-sf-surface"
                />
                <button
                  type="button"
                  onClick={() => setSquadModalOpen(true)}
                  className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold shrink-0"
                >
                  <Plus aria-hidden="true" className="w-3.5 h-3.5" /> Tạo hội
                </button>
              </div>
            </div>

            {squads.length === 0 ? (
              <EmptyState title="Chưa có hội nhóm ẩm thực nào" />
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3.5">
                {squads.map((sq) => (
                  <AdminCard key={sq.squadId} className="p-4 flex flex-col justify-between gap-3">
                    <div className="space-y-1.5">
                      <div className="flex items-start justify-between gap-2">
                        <h3 className="text-sm font-bold text-sf-on-surface">{sq.name}</h3>
                        <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold shrink-0 tabular-nums">
                          <Users aria-hidden="true" className="w-3 h-3" /> {sq.memberCount}
                        </span>
                      </div>
                      {sq.description && (
                        <p className="text-xs text-sf-on-surface-variant line-clamp-2">
                          {sq.description}
                        </p>
                      )}
                      <p className="text-[11px] text-sf-on-surface-variant">
                        {sq.category || 'Ẩm thực'}
                        {sq.universityShortName ? ` · ${sq.universityShortName}` : ''}
                      </p>
                    </div>
                    <div className="flex items-center gap-2 pt-2 border-t border-sf-outline-variant/50">
                      <button
                        type="button"
                        onClick={() => openSquadDetail(sq)}
                        className="flex-1 py-2 px-3 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold"
                      >
                        Xem hội &amp; Kèo
                      </button>
                      <button
                        type="button"
                        onClick={() => handleToggleJoinSquad(sq)}
                        className={`px-3.5 py-2 rounded-full text-xs font-bold ${
                          sq.joined
                            ? 'bg-sf-surface-variant text-sf-on-surface'
                            : 'bg-sf-primary text-sf-on-primary'
                        }`}
                      >
                        {sq.joined ? 'Đã vào' : 'Tham gia'}
                      </button>
                    </div>
                  </AdminCard>
                ))}
              </div>
            )}
          </section>

          {/* My Friends List */}
          <section className="space-y-3">
            <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
              <UserCheck aria-hidden="true" className="w-5 h-5 text-sf-primary" />
              Bạn bè của bạn ({friends.length})
            </h2>
            {friends.length === 0 ? (
              <AdminCard className="p-5 text-xs text-sf-on-surface-variant text-center">
                Bạn chưa kết bạn với ai. Hãy ghé trang cá nhân của các sinh viên trong bảng tin hoặc BXH để kết bạn nhé!
              </AdminCard>
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                {friends.map((fr) => (
                  <AdminCard key={fr.friendId} className="p-3.5 flex items-center justify-between gap-3">
                    <Link
                      to={`/student/user/${fr.friendId}`}
                      className="flex items-center gap-2.5 min-w-0"
                    >
                      {fr.friendAvatarUrl ? (
                        <img
                          src={fr.friendAvatarUrl}
                          alt={fr.friendName}
                          loading="lazy"
                          className="w-10 h-10 rounded-full object-cover shrink-0"
                        />
                      ) : (
                        <div className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0">
                          {(fr.friendName || 'B').charAt(0).toUpperCase()}
                        </div>
                      )}
                      <span className="text-xs font-bold text-sf-on-surface truncate hover:text-sf-primary">
                        {fr.friendName}
                      </span>
                    </Link>
                    <Link
                      to={`/student/chat?user=${encodeURIComponent(fr.friendId)}`}
                      className="px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold shrink-0"
                    >
                      Nhắn tin
                    </Link>
                  </AdminCard>
                ))}
              </div>
            )}
          </section>
        </div>
      )}
        </div>

        {/* Right Sticky Campus & Community Shortcuts Sidebar (Desktop Only on Feed/Group — 3 cols) */}
        {(tab === 'feed' || tab === 'group') && (
          <aside className="hidden lg:block lg:col-span-3 lg:sticky lg:top-[88px] space-y-4">
            {/* Active Campus Card */}
            <AdminCard className="p-4 space-y-3 bg-sf-soft/45">
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 rounded-2xl bg-sf-primary text-white flex items-center justify-center shrink-0 shadow-sm">
                  <GraduationCap aria-hidden="true" className="w-5 h-5" />
                </div>
                <div className="min-w-0">
                  <p className="text-[11px] font-bold uppercase tracking-wider text-sf-primary">
                    Khu vực trường học
                  </p>
                  <p className="text-sm font-extrabold text-sf-on-surface line-clamp-2 leading-snug mt-0.5">
                    {selectedUniversity
                      ? selectedUniversity.shortName
                        ? `${selectedUniversity.shortName} — ${selectedUniversity.name}`
                        : selectedUniversity.name
                      : 'Chưa chọn trường đại học'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={openUniPicker}
                  className="flex-1 h-9 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-primary hover:border-sf-primary transition"
                >
                  {selectedUniversity ? 'Đổi trường' : 'Chọn trường'}
                </button>
                <button
                  type="button"
                  onClick={() => changeTab('campus')}
                  className="flex-1 h-9 rounded-full bg-sf-primary text-white text-xs font-bold hover:opacity-95 transition"
                >
                  Quán quanh trường
                </button>
              </div>
            </AdminCard>

            {/* Quick Community & Discovery Shortcuts */}
            <AdminCard className="p-4 space-y-2.5">
              <p className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant px-1">
                Khám phá nhanh
              </p>
              <Link
                to="/student/leaderboard"
                className="flex items-center gap-3 p-2.5 rounded-2xl hover:bg-sf-soft transition"
              >
                <div className="w-9 h-9 rounded-xl bg-amber-100 text-amber-700 flex items-center justify-center shrink-0">
                  <Trophy aria-hidden="true" className="w-4 h-4" />
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface">Bảng xếp hạng tuần</p>
                  <p className="text-[11px] text-sf-on-surface-variant truncate">
                    Top quán, reviewer &amp; đại học
                  </p>
                </div>
              </Link>
              <button
                type="button"
                onClick={() => changeTab('friends')}
                className="w-full text-left flex items-center gap-3 p-2.5 rounded-2xl hover:bg-sf-soft transition"
              >
                <div className="w-9 h-9 rounded-xl bg-sf-primary-container text-sf-primary flex items-center justify-center shrink-0">
                  <Users aria-hidden="true" className="w-4 h-4" />
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface">Food Buddy &amp; Hội nhóm</p>
                  <p className="text-[11px] text-sf-on-surface-variant truncate">
                    Rủ bạn ghép bàn, lập kèo ăn ngon
                  </p>
                </div>
              </button>
              <Link
                to="/student/nearby"
                className="flex items-center gap-3 p-2.5 rounded-2xl hover:bg-sf-soft transition"
              >
                <div className="w-9 h-9 rounded-xl bg-emerald-100 text-emerald-700 flex items-center justify-center shrink-0">
                  <Compass aria-hidden="true" className="w-4 h-4" />
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface">Bản đồ ăn gần đây</p>
                  <p className="text-[11px] text-sf-on-surface-variant truncate">
                    Quét quán ngon &amp; ghim vỉa hè
                  </p>
                </div>
              </Link>
            </AdminCard>
          </aside>
        )}
      </div>

      {/* ===== MODALS ===== */}

      {/* Create / Edit Post Modal */}
      <AccessibleModal
        open={postModalOpen}
        onClose={() => setPostModalOpen(false)}
        title={editingPost ? 'Chỉnh sửa bài viết' : 'Đăng bài viết cộng đồng'}
        maxWidthClass="max-w-lg"
      >
        <form onSubmit={handleSavePostForm} className="space-y-3.5">
          <input aria-label="Nhập thông tin"
            value={pTitle}
            onChange={(e) => setPTitle(e.target.value)}
            placeholder="Tiêu đề bài viết (tùy chọn)"
            className="w-full px-3.5 py-2 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <textarea aria-label="Nhập thông tin"
            required
            rows={4}
            value={pContent}
            onChange={(e) => setPContent(e.target.value)}
            placeholder="Chia sẻ quán ngon, món tủ hoặc review chân thực cùng cộng đồng sinh viên..."
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex items-center justify-between">
            <span className="text-xs text-sf-on-surface-variant">Ảnh đính kèm ({pImages.length}/6)</span>
            <label
              htmlFor={postImgUploadId}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer"
            >
              {pUploading ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              Thêm ảnh
              <input
                id={postImgUploadId}
                type="file"
                accept="image/*"
                multiple
                disabled={pUploading}
                onChange={async (e) => {
                  const files = Array.from(e.target.files || []).slice(0, Math.max(0, 6 - pImages.length));
                  setPUploading(true);
                  try {
                    for (const f of files) {
                      const u = await studentApi.uploadMedia(f, 'posts');
                      setPImages((prev) => [...prev, u]);
                    }
                  } catch (err) {
                    showError(extractErrorMessage(err));
                  } finally {
                    setPUploading(false);
                    e.target.value = '';
                  }
                }}
                className="sr-only"
              />
            </label>
          </div>
          {pImages.length > 0 && (
            <div className="flex flex-wrap gap-2">
              {pImages.map((u, i) => (
                <div key={i} className="relative">
                  <img src={u} alt="" className="w-16 h-16 rounded-xl object-cover" />
                  <button
                    type="button"
                    aria-label="Xóa ảnh"
                    onClick={() => setPImages((prev) => prev.filter((_, idx) => idx !== i))}
                    className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-red-700 text-white flex items-center justify-center"
                  >
                    <X aria-hidden="true" className="w-3 h-3" />
                  </button>
                </div>
              ))}
            </div>
          )}
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setPostModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={pSaving}
              className="px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {pSaving ? 'Đang đăng...' : editingPost ? 'Lưu thay đổi' : 'Đăng bài'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Create Video Modal */}
      <AccessibleModal
        open={videoModalOpen}
        onClose={() => setVideoModalOpen(false)}
        title="Đăng Video ngắn (Reels)"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleSaveVideo} className="space-y-3.5">
          <input aria-label="Nhập thông tin"
            required
            value={vTitle}
            onChange={(e) => setVTitle(e.target.value)}
            placeholder="Tiêu đề video *"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <textarea aria-label="Nhập thông tin"
            rows={2}
            value={vContent}
            onChange={(e) => setVContent(e.target.value)}
            placeholder="Mô tả món ăn / địa điểm..."
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <label
            htmlFor={videoUploadId}
            className="w-full py-5 rounded-2xl border-2 border-dashed border-sf-card-border bg-sf-soft/40 flex flex-col items-center justify-center gap-1.5 cursor-pointer"
          >
            {vUploading ? (
              <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin text-sf-primary" />
            ) : (
              <Film aria-hidden="true" className="w-5 h-5 text-sf-primary" />
            )}
            <span className="text-xs font-bold">
              {vUploading ? 'Đang tải video (tối đa 25MB)...' : vUrl ? 'Đã tải video! Bấm để chọn lại' : 'Chọn file video (MP4/MOV)'}
            </span>
            <input
              id={videoUploadId}
              type="file"
              accept="video/*"
              disabled={vUploading}
              onChange={async (e) => {
                const f = e.target.files?.[0];
                if (!f) return;
                setVUploading(true);
                try {
                  setVUrl(await studentApi.uploadMedia(f, 'videos'));
                  showSuccess('Đã tải video lên thành công.');
                } catch (err) {
                  showError(extractErrorMessage(err));
                } finally {
                  setVUploading(false);
                  e.target.value = '';
                }
              }}
              className="sr-only"
            />
          </label>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setVideoModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={vSaving || !vUrl}
              className="px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {vSaving ? 'Đang đăng...' : 'Đăng Video'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Post Comments Modal */}
      <AccessibleModal
        open={Boolean(commentPost)}
        onClose={() => setCommentPost(null)}
        title="Bình luận bài viết"
        maxWidthClass="max-w-lg"
      >
        <div className="space-y-4">
          {commentsLoading ? (
            <LoadingSpinner />
          ) : comments.length === 0 ? (
            <p className="text-xs text-sf-on-surface-variant text-center py-5">
              Chưa có bình luận nào.
            </p>
          ) : (
            <div className="space-y-2.5 max-h-[300px] overflow-y-auto pr-1">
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
                              if (commentPost) {
                                setComments(await studentApi.getPostComments(commentPost.postId));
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
          <form onSubmit={handleSendComment} className="flex items-center gap-2">
            <input aria-label="Nhập thông tin"
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
              placeholder="Viết bình luận..."
              className="flex-1 px-3.5 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface"
            />
            <button
              type="submit"
              disabled={commentSending || !commentText.trim()}
              aria-label="Gửi bình luận"
              className="w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary flex items-center justify-center disabled:opacity-50"
            >
              <Send aria-hidden="true" className="w-4 h-4" />
            </button>
          </form>
        </div>
      </AccessibleModal>

      {/* Create Food Buddy Modal */}
      <AccessibleModal
        open={buddyModalOpen}
        onClose={() => setBuddyModalOpen(false)}
        title="Rủ bạn đi ăn cùng (Food Buddy)"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleCreateBuddy} className="space-y-3.5">
          <div className="grid grid-cols-2 gap-2">
            {(['LUNCH', 'DINNER', 'COFFEE', 'SNACK'] as const).map((m) => (
              <button
                key={m}
                type="button"
                onClick={() => setBMeal(m)}
                className={`py-2 px-3 rounded-xl border text-xs font-bold ${
                  bMeal === m
                    ? 'border-sf-primary bg-sf-primary-container text-sf-on-primary-container'
                    : 'border-sf-outline-variant text-sf-on-surface-variant'
                }`}
              >
                {MEAL_LABELS[m]}
              </button>
            ))}
          </div>
          <textarea aria-label="Nhập thông tin"
            required
            rows={3}
            value={bMessage}
            onChange={(e) => setBMessage(e.target.value)}
            placeholder="VD: 12h trưa nay có ai rảnh đi ăn bún đậu cổng sau UTC không? Chia bill siêu rẻ!"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <input aria-label="Nhập thông tin"
            value={bLocation}
            onChange={(e) => setBLocation(e.target.value)}
            placeholder="Khu vực / tên quán dự kiến (tùy chọn)"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setBuddyModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={bSaving}
              className="px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {bSaving ? 'Đang đăng...' : 'Đăng kèo ngay'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Food Buddy Host Approval Modal */}
      <AccessibleModal
        open={Boolean(manageBuddy)}
        onClose={() => setManageBuddy(null)}
        title="Quản lý thành viên kèo ăn cùng"
        maxWidthClass="max-w-md"
      >
        {manageBuddy && (
          <div className="space-y-4">
            <p className="text-xs text-sf-on-surface-variant">{manageBuddy.message}</p>
            {buddyInterestsLoading ? (
              <LoadingSpinner />
            ) : buddyInterests.length === 0 ? (
              <p className="text-xs text-sf-on-surface-variant text-center py-4">
                Chưa có sinh viên nào xin ghép kèo.
              </p>
            ) : (
              <div className="space-y-2.5 max-h-[260px] overflow-y-auto">
                {buddyInterests.map((item) => (
                  <div
                    key={item.userId}
                    className="p-3 rounded-2xl bg-sf-soft/60 border border-sf-card-border flex items-center justify-between gap-2"
                  >
                    <div className="min-w-0">
                      <p className="text-xs font-bold text-sf-on-surface truncate">
                        {item.fullName}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant">
                        Trạng thái: <strong>{item.status}</strong>
                      </p>
                    </div>
                    {item.status !== 'ACCEPTED' && (
                      <div className="flex items-center gap-1.5 shrink-0">
                        <button
                          type="button"
                          onClick={() => handleDecideBuddy(item.userId, 'ACCEPTED')}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold"
                        >
                          <Check aria-hidden="true" className="w-3 h-3" /> Duyệt
                        </button>
                        <button
                          type="button"
                          onClick={() => handleDecideBuddy(item.userId, 'DECLINED')}
                          className="px-2.5 py-1 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-[11px] font-semibold"
                        >
                          Từ chối
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}

            <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/60">
              <button
                type="button"
                onClick={async () => {
                  try {
                    await studentApi.updateFoodBuddyStatus(manageBuddy.requestId, 'MATCHED');
                    showSuccess('Đã chốt kèo thành công!');
                    setManageBuddy(null);
                    loadTabData();
                  } catch (err) {
                    showError(extractErrorMessage(err));
                  }
                }}
                className="px-3.5 py-1.5 rounded-full bg-sf-surface-variant text-xs font-bold text-sf-on-surface"
              >
                Đánh dấu Đã chốt
              </button>
              <Link
                to={`/student/chat?buddy=${encodeURIComponent(manageBuddy.requestId)}`}
                onClick={() => setManageBuddy(null)}
                className="px-4 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                Mở Chat nhóm
              </Link>
            </div>
          </div>
        )}
      </AccessibleModal>

      {/* Create Squad Modal */}
      <AccessibleModal
        open={squadModalOpen}
        onClose={() => setSquadModalOpen(false)}
        title="Tạo Hội nhóm Ẩm thực mới"
        maxWidthClass="max-w-md"
      >
        <form onSubmit={handleCreateSquad} className="space-y-3.5">
          <input aria-label="Nhập thông tin"
            required
            value={sqName}
            onChange={(e) => setSqName(e.target.value)}
            placeholder="Tên hội nhóm (VD: Hội mê Bún đậu Cầu Giấy) *"
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <textarea aria-label="Nhập thông tin"
            rows={3}
            value={sqDesc}
            onChange={(e) => setSqDesc(e.target.value)}
            placeholder="Mô tả gu ăn uống và tiêu chí của hội..."
            className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
          />
          <div className="grid grid-cols-2 gap-2.5">
            <input aria-label="Nhập thông tin"
              value={sqCategory}
              onChange={(e) => setSqCategory(e.target.value)}
              placeholder="Chủ đề (VD: Ăn vặt, Cà phê)"
              className="px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            />
            <input aria-label="Nhập thông tin"
              value={sqLocation}
              onChange={(e) => setSqLocation(e.target.value)}
              placeholder="Khu vực hoạt động"
              className="px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setSquadModalOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={sqSaving}
              className="px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {sqSaving ? 'Đang tạo...' : 'Tạo hội nhóm'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Squad Detail Modal */}
      <AccessibleModal
        open={Boolean(activeSquad)}
        onClose={() => setActiveSquad(null)}
        title={activeSquad?.name || 'Chi tiết Hội nhóm'}
        maxWidthClass="max-w-xl"
      >
        {activeSquad && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <p className="text-xs text-sf-on-surface-variant">
                {activeSquad.description || 'Hội nhóm sinh viên cùng đam mê ẩm thực'}
              </p>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => handleToggleJoinSquad(activeSquad)}
                  className="px-3.5 py-1.5 rounded-full bg-sf-surface-variant text-xs font-bold"
                >
                  {activeSquad.joined ? 'Rời hội' : 'Tham gia'}
                </button>
                <Link
                  to={`/student/chat?squad=${encodeURIComponent(activeSquad.squadId)}&squadName=${encodeURIComponent(activeSquad.name)}`}
                  onClick={() => setActiveSquad(null)}
                  className="inline-flex items-center gap-1 px-3.5 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
                >
                  <MessageCircle aria-hidden="true" className="w-3.5 h-3.5" /> Chat Hội
                </Link>
              </div>
            </div>

            <div className="grid grid-cols-2 p-1 rounded-full bg-sf-surface-variant">
              <button
                type="button"
                onClick={() => setSquadTab('meetups')}
                className={`py-1.5 rounded-full text-xs font-bold ${
                  squadTab === 'meetups' ? 'bg-sf-surface text-sf-primary shadow-sm' : 'text-sf-on-surface-variant'
                }`}
              >
                Kèo đi ăn ({squadMeetups.length})
              </button>
              <button
                type="button"
                onClick={() => setSquadTab('members')}
                className={`py-1.5 rounded-full text-xs font-bold ${
                  squadTab === 'members' ? 'bg-sf-surface text-sf-primary shadow-sm' : 'text-sf-on-surface-variant'
                }`}
              >
                Thành viên ({squadMembers.length})
              </button>
            </div>

            {squadDetailLoading ? (
              <LoadingSpinner />
            ) : squadTab === 'meetups' ? (
              <div className="space-y-4">
                {/* Create meetup inline */}
                <form
                  onSubmit={handleCreateMeetup}
                  className="p-3.5 rounded-2xl bg-sf-soft/60 border border-sf-card-border space-y-2.5"
                >
                  <p className="text-xs font-bold text-sf-primary">Lên kèo đi ăn mới cho hội:</p>
                  <input aria-label="Nhập thông tin"
                    required
                    value={meetupTitle}
                    onChange={(e) => setMeetupTitle(e.target.value)}
                    placeholder="Tên kèo (VD: Offline lẩu nướng cuối tuần) *"
                    className="w-full px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
                  />
                  <div className="grid grid-cols-2 gap-2">
                    <input aria-label="Thời gian hẹn gặp"
                      required
                      type="datetime-local"
                      value={meetupDate}
                      onChange={(e) => setMeetupDate(e.target.value)}
                      className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
                    />
                    <select aria-label="Số người tham gia dự kiến"
                      value={meetupTarget}
                      onChange={(e) => setMeetupTarget(e.target.value)}
                      className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
                    >
                      <option value="2">2 người</option>
                      <option value="4">4 người</option>
                      <option value="6">6 người</option>
                      <option value="10">10 người</option>
                    </select>
                  </div>
                  <button
                    type="submit"
                    disabled={meetupSaving}
                    className="w-full py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
                  >
                    {meetupSaving ? 'Đang tạo...' : 'Tạo kèo offline'}
                  </button>
                </form>

                {squadMeetups.length === 0 ? (
                  <p className="text-xs text-sf-on-surface-variant text-center py-4">
                    Chưa có kèo đi ăn nào trong hội này.
                  </p>
                ) : (
                  <div className="space-y-2.5 max-h-[240px] overflow-y-auto">
                    {squadMeetups.map((m) => (
                      <div
                        key={m.meetupId}
                        className="p-3 rounded-2xl border border-sf-card-border flex items-center justify-between gap-3"
                      >
                        <div className="min-w-0">
                          <p className="text-xs font-bold text-sf-on-surface truncate">{m.title}</p>
                          <p className="text-[11px] text-sf-on-surface-variant flex items-center gap-1 tabular-nums">
                            <Calendar aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                            {formatDateTime(m.dateTime)} · {m.currentParticipants}/{m.targetMembers} người
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={async () => {
                            try {
                              const res = await studentApi.toggleJoinMeetup(m.meetupId);
                              setSquadMeetups((prev) =>
                                prev.map((x) =>
                                  x.meetupId === m.meetupId
                                    ? {
                                        ...x,
                                        joined: res?.joined,
                                        currentParticipants: res?.currentParticipants ?? x.currentParticipants,
                                      }
                                    : x
                                )
                              );
                            } catch (err) {
                              showError(extractErrorMessage(err));
                            }
                          }}
                          className={`px-3 py-1.5 rounded-full text-xs font-bold shrink-0 ${
                            m.joined
                              ? 'bg-sf-surface-variant text-sf-on-surface'
                              : 'bg-sf-primary text-sf-on-primary'
                          }`}
                        >
                          {m.joined ? 'Đã đăng ký' : 'Tham gia'}
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            ) : (
              <div className="space-y-2 max-h-[280px] overflow-y-auto">
                {squadMembers.map((mem) => (
                  <Link
                    key={mem.userId}
                    to={`/student/user/${mem.userId}`}
                    onClick={() => setActiveSquad(null)}
                    className="p-2.5 rounded-2xl hover:bg-sf-soft/60 flex items-center justify-between gap-3 transition"
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      <div className="w-8 h-8 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold flex items-center justify-center shrink-0">
                        {(mem.fullName || 'S').charAt(0).toUpperCase()}
                      </div>
                      <div className="min-w-0">
                        <p className="text-xs font-bold text-sf-on-surface truncate">{mem.fullName}</p>
                        <p className="text-[11px] text-sf-on-surface-variant truncate">
                          {mem.universityName || mem.role}
                        </p>
                      </div>
                    </div>
                    {mem.role === 'LEADER' && (
                      <span className="px-2 py-0.5 rounded-full bg-sf-primary/15 text-sf-primary text-[10px] font-bold">
                        Trưởng nhóm
                      </span>
                    )}
                  </Link>
                ))}
              </div>
            )}
          </div>
        )}
      </AccessibleModal>

      <ConfirmDialog
        open={Boolean(deletePostTarget)}
        title="Xóa bài viết?"
        message="Bạn có chắc muốn xóa bài viết này khỏi cộng đồng?"
        confirmLabel="Xóa"
        variant="danger"
        onConfirm={handleDeletePost}
        onCancel={() => setDeletePostTarget(null)}
      />
    </div>
  );
};

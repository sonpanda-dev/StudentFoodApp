import React, { useEffect, useId, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowLeft,
  BadgePercent,
  Bell,
  Camera,
  CheckCircle2,
  ChevronRight,
  GraduationCap,
  Heart,
  HelpCircle,
  KeyRound,
  Leaf,
  Loader2,
  Lock,
  LogOut,
  Mail,
  MessageSquareHeart,
  Moon,
  Palette,
  Pencil,
  Phone,
  PlusCircle,
  Save,
  Settings,
  Shield,
  Star,
  Store,
  Sun,
  UtensilsCrossed,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import { useStudent } from '../../context/StudentContext';
import type { PointsSummary, PointTransaction } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { StudentBrandLogo } from '../../components/BrandLogo';
import { AndroidSectionHeader, StudentGuestLoginCard } from '../../components/student/PlaceCard';

type ProfileView = 'main' | 'points' | 'edit' | 'security' | 'settings';

const FAQ_ITEMS = [
  {
    q: 'Làm sao để tích điểm và mở khóa Danh hiệu Sinh viên?',
    a: 'Bạn nhận điểm khi đánh giá quán, check-in, đóng góp ảnh thực tế, báo cáo tình trạng bán (+3đ) và thêm quán mới được duyệt (+25đ).',
  },
  {
    q: 'Làm sao để cài SFood Web như ứng dụng trên điện thoại?',
    a: 'Trên iPhone (Safari) bấm Chia sẻ → "Thêm vào MH chính". Trên Android (Chrome) bấm ⋮ → "Cài đặt ứng dụng".',
  },
  {
    q: 'Làm sao đăng ký làm Chủ quán trên SFood?',
    a: 'Bấm vào mục "Đăng ký làm Chủ quán" ngay trong trang Hồ sơ và đính kèm giấy phép/ảnh mặt tiền quán.',
  },
];

const TITLE_POINT_PILL_COLORS = [
  'bg-emerald-100 text-emerald-800',
  'bg-sky-100 text-sky-800',
  'bg-amber-100 text-amber-800',
  'bg-purple-100 text-purple-800',
  'bg-rose-100 text-rose-800',
];

export const StudentProfilePage: React.FC = () => {
  const { user, isAuthenticated, isAdmin, isOwner, refreshUser, logout } = useAuth();
  const { isDark, toggleDark, openPicker, preset } = useTheme();
  const { universities, unreadNotifications } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [view, setView] = useState<ProfileView>('main');
  const [pointsSubTab, setPointsSubTab] = useState<'titles' | 'history'>('titles');
  const [pointsSummary, setPointsSummary] = useState<PointsSummary | null>(null);
  const [transactions, setTransactions] = useState<PointTransaction[]>([]);
  const [loadingPoints, setLoadingPoints] = useState(false);
  const [equippingId, setEquippingId] = useState<string | null>(null);

  // Edit profile state
  const [fullName, setFullName] = useState(user?.fullName || '');
  const [username, setUsername] = useState(user?.username || '');
  const [bio, setBio] = useState(user?.bio || '');
  const [gender, setGender] = useState(user?.gender || '');
  const [birthDate, setBirthDate] = useState(user?.birthDate || '');
  const [universityId, setUniversityId] = useState(user?.universityId || '');
  const [avatarUrl, setAvatarUrl] = useState(user?.avatarUrl || '');
  const [uploadingAvatar, setUploadingAvatar] = useState(false);
  const [savingProfile, setSavingProfile] = useState(false);

  // Password state
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmNewPassword, setConfirmNewPassword] = useState('');
  const [changingPass, setChangingPass] = useState(false);
  const [passError, setPassError] = useState('');

  const [confirmLogout, setConfirmLogout] = useState(false);
  const [confirmLogoutAll, setConfirmLogoutAll] = useState(false);

  const avatarUploadId = useId();
  const nameId = useId();
  const usernameId = useId();
  const genderId = useId();
  const dobId = useId();
  const uniId = useId();
  const bioId = useId();

  useEffect(() => {
    if (!user) return;
    setFullName(user.fullName || '');
    setUsername(user.username || '');
    setBio(user.bio || '');
    setGender(user.gender || '');
    setBirthDate(user.birthDate || '');
    setUniversityId(user.universityId || '');
    setAvatarUrl(user.avatarUrl || '');
  }, [user]);

  const loadPoints = async () => {
    if (!user?.userId) return;
    setLoadingPoints(true);
    try {
      const [summary, txPage] = await Promise.all([
        studentApi.getPointsSummary(user.userId).catch(() => null),
        studentApi.getPointTransactions(user.userId, 0, 20).catch(() => null),
      ]);
      setPointsSummary(summary);
      setTransactions(txPage?.content || summary?.recentTransactions || []);
    } finally {
      setLoadingPoints(false);
    }
  };

  useEffect(() => {
    if (isAuthenticated && user?.userId) loadPoints();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated, user?.userId]);

  const handleEquipTitle = async (titleId: string) => {
    if (!user?.userId) return;
    setEquippingId(titleId);
    try {
      const updated = await studentApi.equipTitle(user.userId, titleId);
      setPointsSummary(updated);
      await refreshUser();
      showSuccess('Đã trang bị danh hiệu!');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setEquippingId(null);
    }
  };

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user?.userId || !fullName.trim()) return;
    setSavingProfile(true);
    try {
      await studentApi.updateProfile(user.userId, {
        fullName: fullName.trim(),
        username: username.trim() || undefined,
        avatarUrl: avatarUrl || undefined,
        bio: bio.trim() || undefined,
        gender: gender || undefined,
        birthDate: birthDate || undefined,
        universityId: universityId || undefined,
      });
      await refreshUser();
      showSuccess('Đã cập nhật hồ sơ cá nhân!');
      setView('main');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setSavingProfile(false);
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPassError('');
    if (newPassword.length < 6) {
      setPassError('Mật khẩu mới cần tối thiểu 6 ký tự.');
      return;
    }
    if (newPassword !== confirmNewPassword) {
      setPassError('Mật khẩu xác nhận không khớp.');
      return;
    }
    setChangingPass(true);
    try {
      await studentApi.changePassword({ oldPassword, newPassword, confirmNewPassword });
      setOldPassword('');
      setNewPassword('');
      setConfirmNewPassword('');
      showSuccess('Đổi mật khẩu thành công!');
      setView('main');
    } catch (err) {
      const msg = extractErrorMessage(err);
      setPassError(msg);
      showError(msg);
    } finally {
      setChangingPass(false);
    }
  };

  if (!isAuthenticated || !user) {
    return (
      <StudentGuestLoginCard
        title="Hồ sơ & Điểm thưởng Sinh viên"
        description="Đăng nhập để theo dõi điểm thưởng, mở khóa danh hiệu, chỉnh sửa hồ sơ và nâng cấp tài khoản Chủ quán."
        redirect="/student/profile"
      />
    );
  }

  const totalPoints = pointsSummary?.rewardPoints ?? user.rewardPoints ?? 0;
  const totalReviews = pointsSummary?.totalReviews ?? user.totalReviews ?? 0;
  const currentTitleName =
    pointsSummary?.currentTitle?.name || user.reviewerBadge || 'Tân binh sành ăn';
  const unlockedCount = (pointsSummary?.titles || []).filter((t) => t.unlocked).length;
  const totalTitles = (pointsSummary?.titles || []).length;

  const desktopPanel: Exclude<ProfileView, 'main'> = view === 'main' ? 'points' : view;

  const renderPointsPanel = () => (
    <div className="space-y-4">
      {loadingPoints ? (
        <LoadingSpinner label="Đang tải điểm & danh hiệu..." />
      ) : (
        <>
          {/* Exact Forest-Green Gradient Hero Card from points_titles.png */}
          <div className="rounded-[24px] bg-gradient-to-br from-[#3B8B4C] via-[#4D9B5A] to-[#65AE6C] p-5 lg:p-6 text-white space-y-4 shadow-md">
            <div className="flex items-center gap-3.5">
              <div className="w-14 h-14 rounded-2xl bg-white/20 backdrop-blur flex items-center justify-center shrink-0">
                <Leaf aria-hidden="true" className="w-7 h-7 text-white" />
              </div>
              <div className="min-w-0">
                <p className="text-[11px] font-bold uppercase tracking-wider text-white/85">
                  DANH HIỆU ĐANG ĐEO
                </p>
                <p className="text-xl lg:text-2xl font-extrabold truncate">{currentTitleName}</p>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-3 tabular-nums">
              <div className="rounded-2xl bg-white/15 backdrop-blur px-4 py-3">
                <p className="text-[11px] text-white/85">Tổng điểm tích lũy</p>
                <p className="text-xl font-extrabold mt-0.5">{totalPoints} điểm</p>
              </div>
              <div className="rounded-2xl bg-white/15 backdrop-blur px-4 py-3">
                <p className="text-[11px] text-white/85">Đóng góp đánh giá</p>
                <p className="text-xl font-extrabold mt-0.5">{totalReviews} bài</p>
              </div>
            </div>

            <div className="space-y-1.5">
              <div className="flex items-center justify-between text-xs font-semibold tabular-nums">
                <span>
                  {pointsSummary?.nextTitle
                    ? `Tiếp theo: ${pointsSummary.nextTitle.name}`
                    : 'Bạn đang ở danh hiệu cao nhất!'}
                </span>
                {pointsSummary?.nextTitle && (
                  <span>Còn {pointsSummary.pointsToNextTitle ?? 0}đ</span>
                )}
              </div>
              <div className="h-2 rounded-full bg-white/30 overflow-hidden">
                <div
                  className="h-full rounded-full bg-white transition-all"
                  style={{
                    width: `${Math.min(
                      100,
                      Math.max(8, pointsSummary?.progressPercent ?? 100)
                    )}%`,
                  }}
                />
              </div>
            </div>
          </div>

          {/* White Rounded 2-Tab Switch with Red Underline (exact points_titles.png) */}
          <div className="rounded-2xl bg-sf-surface border border-sf-outline-variant/75 grid grid-cols-2 overflow-hidden">
            <button
              type="button"
              onClick={() => setPointsSubTab('titles')}
              className={`py-3 text-xs font-extrabold border-b-[3px] transition tabular-nums ${
                pointsSubTab === 'titles'
                  ? 'border-sf-primary text-sf-primary'
                  : 'border-transparent text-sf-on-surface-variant'
              }`}
            >
              Danh hiệu ({unlockedCount}/{totalTitles || 6})
            </button>
            <button
              type="button"
              onClick={() => setPointsSubTab('history')}
              className={`py-3 text-xs font-extrabold border-b-[3px] transition ${
                pointsSubTab === 'history'
                  ? 'border-sf-primary text-sf-primary'
                  : 'border-transparent text-sf-on-surface-variant'
              }`}
            >
              Lịch sử điểm
            </button>
          </div>

          {pointsSubTab === 'titles' ? (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-3">
              {(pointsSummary?.titles || []).map((t, idx) => {
                const pillColor = TITLE_POINT_PILL_COLORS[idx % TITLE_POINT_PILL_COLORS.length];
                return (
                  <div
                    key={t.titleId}
                    className={`p-4 rounded-[22px] bg-sf-surface flex items-center justify-between gap-3 transition ${
                      t.isEquipped
                        ? 'border-2 border-[#2E7D32]'
                        : 'border border-sf-outline-variant/75'
                    }`}
                  >
                    <div className="flex items-start gap-3 min-w-0">
                      <div
                        className={`w-12 h-12 rounded-2xl flex items-center justify-center shrink-0 ${
                          t.unlocked
                            ? 'bg-emerald-50 text-[#2E7D32]'
                            : 'bg-sf-surface-variant/80 text-sf-on-surface-variant'
                        }`}
                      >
                        {t.unlocked ? (
                          <Leaf aria-hidden="true" className="w-5 h-5" />
                        ) : (
                          <Lock aria-hidden="true" className="w-5 h-5" />
                        )}
                      </div>
                      <div className="min-w-0 space-y-1">
                        <div className="flex flex-wrap items-center gap-2">
                          <p className="text-sm font-extrabold text-sf-on-surface">{t.name}</p>
                          <span
                            className={`px-2 py-0.5 rounded-full text-[11px] font-extrabold tabular-nums ${pillColor}`}
                          >
                            {t.minPoints}đ
                          </span>
                        </div>
                        {t.description && (
                          <p className="text-xs text-sf-on-surface-variant leading-snug">
                            {t.description}
                          </p>
                        )}
                        {!t.unlocked && (
                          <p className="text-xs font-bold text-sf-primary tabular-nums">
                            Cần thêm {t.pointsRemaining ?? t.minPoints} điểm để mở khóa
                          </p>
                        )}
                      </div>
                    </div>

                    <div className="shrink-0">
                      {t.isEquipped ? (
                        <span className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-emerald-50 text-[#2E7D32] text-xs font-extrabold">
                          <CheckCircle2 aria-hidden="true" className="w-3.5 h-3.5" /> Đang đeo
                        </span>
                      ) : t.unlocked ? (
                        <button
                          type="button"
                          disabled={equippingId === t.titleId}
                          onClick={() => handleEquipTitle(t.titleId)}
                          className="px-3.5 py-1.5 rounded-full bg-sf-primary text-white text-xs font-bold disabled:opacity-50 hover:opacity-95 transition"
                        >
                          {equippingId === t.titleId ? '...' : 'Đeo ngay'}
                        </button>
                      ) : null}
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <AdminCard className="overflow-hidden">
              {transactions.length === 0 ? (
                <EmptyState title="Chưa có lịch sử điểm thưởng" />
              ) : (
                <div className="divide-y divide-sf-outline-variant/50">
                  {transactions.map((tx) => (
                    <div key={tx.transactionId} className="p-4 flex items-center justify-between gap-3">
                      <div className="min-w-0">
                        <p className="text-xs font-bold text-sf-on-surface truncate">
                          {tx.description || tx.actionType || 'Thưởng hoạt động'}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(tx.createdAt)}
                        </p>
                      </div>
                      <span
                        className="text-sm font-extrabold tabular-nums shrink-0"
                        style={{
                          color:
                            tx.pointsDelta >= 0
                              ? 'var(--sf-status-open)'
                              : 'var(--sf-status-closed)',
                        }}
                      >
                        {tx.pointsDelta >= 0 ? `+${tx.pointsDelta}` : tx.pointsDelta}đ
                      </span>
                    </div>
                  ))}
                </div>
              )}
            </AdminCard>
          )}
        </>
      )}
    </div>
  );

  const renderEditPanel = () => (
    <AdminCard className="p-5 lg:p-6">
      <form onSubmit={handleSaveProfile} className="space-y-4">
        <div className="hidden lg:block pb-3 border-b border-sf-outline-variant/60">
          <h2 className="text-lg font-extrabold text-sf-on-surface">Chỉnh sửa hồ sơ cá nhân</h2>
          <p className="text-xs text-sf-on-surface-variant mt-0.5">
            Cập nhật thông tin hiển thị với cộng đồng sinh viên SFood.
          </p>
        </div>

        <div className="flex items-center gap-4">
          {avatarUrl ? (
            <img
              src={avatarUrl}
              alt="Ảnh đại diện"
              className="w-16 h-16 rounded-full object-cover border-2 border-sf-primary/40"
            />
          ) : (
            <div className="w-16 h-16 rounded-full bg-sf-primary text-white text-xl font-extrabold flex items-center justify-center">
              {(fullName || 'S').charAt(0).toUpperCase()}
            </div>
          )}
          <label
            htmlFor={avatarUploadId}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary cursor-pointer hover:bg-sf-primary-container transition"
          >
            {uploadingAvatar ? (
              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
            ) : (
              <Camera aria-hidden="true" className="w-3.5 h-3.5" />
            )}
            Đổi ảnh đại diện
            <input
              id={avatarUploadId}
              type="file"
              accept="image/*"
              disabled={uploadingAvatar}
              onChange={async (e) => {
                const f = e.target.files?.[0];
                if (!f) return;
                setUploadingAvatar(true);
                try {
                  setAvatarUrl(await studentApi.uploadMedia(f, 'avatars'));
                  showSuccess('Đã tải ảnh đại diện mới.');
                } catch (err) {
                  showError(extractErrorMessage(err));
                } finally {
                  setUploadingAvatar(false);
                  e.target.value = '';
                }
              }}
              className="sr-only"
            />
          </label>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
          <div>
            <label htmlFor={nameId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
              Họ và tên *
            </label>
            <input
              id={nameId}
              required
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
            />
          </div>
          <div>
            <label htmlFor={usernameId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
              Username
            </label>
            <input
              id={usernameId}
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
            />
          </div>
          <div>
            <label htmlFor={genderId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
              Giới tính
            </label>
            <select
              id={genderId}
              value={gender}
              onChange={(e) => setGender(e.target.value)}
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
            >
              <option value="">Không chọn</option>
              <option value="MALE">Nam</option>
              <option value="FEMALE">Nữ</option>
              <option value="OTHER">Khác</option>
            </select>
          </div>
          <div>
            <label htmlFor={dobId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
              Ngày sinh
            </label>
            <input
              id={dobId}
              type="date"
              value={birthDate}
              onChange={(e) => setBirthDate(e.target.value)}
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
            />
          </div>
        </div>

        <div>
          <label htmlFor={uniId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
            Trường đại học
          </label>
          <select
            id={uniId}
            value={universityId}
            onChange={(e) => setUniversityId(e.target.value)}
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
          >
            <option value="">-- Chọn trường đại học --</option>
            {universities.map((u) => (
              <option key={u.id} value={u.id}>
                {u.shortName ? `${u.shortName} — ` : ''}
                {u.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label htmlFor={bioId} className="block text-xs font-bold text-sf-on-surface-variant mb-1">
            Giới thiệu ngắn (Bio)
          </label>
          <textarea
            id={bioId}
            rows={3}
            value={bio}
            onChange={(e) => setBio(e.target.value)}
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
          />
        </div>

        <button
          type="submit"
          disabled={savingProfile}
          className="w-full lg:w-auto lg:px-8 h-12 rounded-full sf-gradient-btn text-white text-sm font-extrabold inline-flex items-center justify-center gap-2 disabled:opacity-50"
        >
          {savingProfile ? (
            <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
          ) : (
            <Save aria-hidden="true" className="w-4 h-4" />
          )}
          {savingProfile ? 'Đang lưu...' : 'Lưu thay đổi'}
        </button>
      </form>
    </AdminCard>
  );

  const renderSecurityPanel = () => (
    <div className="space-y-4">
      <AdminCard className="p-5 lg:p-6">
        <form onSubmit={handleChangePassword} className="space-y-3.5">
          <div>
            <h2 className="text-base font-extrabold text-sf-on-surface">Đổi mật khẩu tài khoản</h2>
            <p className="text-xs text-sf-on-surface-variant mt-0.5">
              Nên dùng mật khẩu mạnh có ít nhất 6 ký tự và không trùng với dịch vụ khác.
            </p>
          </div>
          <input
            type="password"
            aria-label="Mật khẩu hiện tại"
            autoComplete="current-password"
            required
            value={oldPassword}
            onChange={(e) => setOldPassword(e.target.value)}
            placeholder="Mật khẩu hiện tại *"
            className="w-full px-4 py-3 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
          />
          <input
            type="password"
            aria-label="Mật khẩu mới"
            autoComplete="new-password"
            required
            minLength={6}
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            placeholder="Mật khẩu mới (tối thiểu 6 ký tự) *"
            className="w-full px-4 py-3 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
          />
          <input
            type="password"
            aria-label="Xác nhận mật khẩu mới"
            autoComplete="new-password"
            required
            minLength={6}
            value={confirmNewPassword}
            onChange={(e) => setConfirmNewPassword(e.target.value)}
            placeholder="Xác nhận mật khẩu mới *"
            className="w-full px-4 py-3 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface"
          />
          {passError && <AdminErrorBanner message={passError} />}
          <button
            type="submit"
            disabled={changingPass}
            className="w-full lg:w-auto lg:px-8 h-11 rounded-full bg-sf-primary text-white text-xs font-extrabold disabled:opacity-50 hover:opacity-95 transition"
          >
            {changingPass ? 'Đang cập nhật...' : 'Cập nhật mật khẩu'}
          </button>
        </form>
      </AdminCard>

      <AdminCard className="p-5 lg:p-6 space-y-3">
        <h2 className="text-base font-extrabold text-sf-on-surface">Thu hồi phiên đăng nhập</h2>
        <p className="text-xs text-sf-on-surface-variant">
          Đăng xuất tài khoản SFood khỏi tất cả điện thoại và trình duyệt khác.
        </p>
        <button
          type="button"
          onClick={() => setConfirmLogoutAll(true)}
          className="w-full lg:w-auto lg:px-6 h-11 rounded-full border border-sf-primary text-sf-primary text-xs font-extrabold hover:bg-sf-soft transition"
        >
          Đăng xuất tất cả thiết bị
        </button>
      </AdminCard>
    </div>
  );

  const renderSettingsPanel = () => (
    <div className="space-y-4">
      <AdminCard className="divide-y divide-sf-outline-variant/60 overflow-hidden">
        <button
          type="button"
          onClick={openPicker}
          className="w-full p-4 flex items-center justify-between hover:bg-sf-soft/40 transition"
        >
          <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
            <span className="w-9 h-9 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
              <Palette aria-hidden="true" className="w-4 h-4" />
            </span>
            Đổi màu chủ đề ({preset.displayName})
          </span>
          <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
        </button>

        <button
          type="button"
          onClick={toggleDark}
          className="w-full p-4 flex items-center justify-between hover:bg-sf-soft/40 transition"
        >
          <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
            <span className="w-9 h-9 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
              {isDark ? (
                <Sun aria-hidden="true" className="w-4 h-4 text-amber-500" />
              ) : (
                <Moon aria-hidden="true" className="w-4 h-4" />
              )}
            </span>
            Chế độ giao diện ({isDark ? 'Tối' : 'Sáng'})
          </span>
          <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
        </button>
      </AdminCard>

      <AdminCard className="p-5 space-y-2.5">
        <h2 className="text-sm font-extrabold text-sf-on-surface flex items-center gap-1.5">
          <HelpCircle aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Câu hỏi thường gặp
        </h2>
        {FAQ_ITEMS.map((item, idx) => (
          <details key={idx} className="rounded-xl bg-sf-soft/50 p-3 text-xs">
            <summary className="font-bold text-sf-on-surface cursor-pointer">{item.q}</summary>
            <p className="text-sf-on-surface-variant mt-1.5 leading-relaxed">{item.a}</p>
          </details>
        ))}
        <div className="pt-2 border-t border-sf-outline-variant/60 flex flex-wrap gap-4 text-xs">
          <a href="tel:19001234" className="inline-flex items-center gap-1.5 font-bold text-sf-primary">
            <Phone aria-hidden="true" className="w-3.5 h-3.5" /> 1900 1234
          </a>
          <a
            href="mailto:support@studentfood.vn"
            className="inline-flex items-center gap-1.5 font-bold text-sf-primary"
          >
            <Mail aria-hidden="true" className="w-3.5 h-3.5" /> support@studentfood.vn
          </a>
        </div>
      </AdminCard>
    </div>
  );

  const renderProfileHeroCard = () => (
    <div className="rounded-[24px] bg-sf-surface border border-sf-outline-variant/80 overflow-hidden shadow-sm">
      <div className="h-[3px] w-full bg-sf-primary" />
      <div className="p-4 sm:p-5 space-y-4">
        <button
          type="button"
          onClick={() => setView('edit')}
          className="w-full flex items-center gap-3.5 text-left group"
        >
          <div className="relative shrink-0">
            {user.avatarUrl ? (
              <img
                src={user.avatarUrl}
                alt={user.fullName}
                className="w-16 h-16 rounded-full object-cover border-2 border-sf-primary/40"
              />
            ) : (
              <div className="w-16 h-16 rounded-full bg-gradient-to-br from-[#C81E1E] to-[#E11D48] text-white text-2xl font-extrabold flex items-center justify-center border-2 border-sf-card-border">
                {(user.fullName || 'S').charAt(0).toUpperCase()}
              </div>
            )}
            <span className="absolute -bottom-0.5 -right-0.5 w-6 h-6 rounded-full bg-sf-primary text-white border-2 border-sf-surface flex items-center justify-center">
              <Pencil aria-hidden="true" className="w-3 h-3" />
            </span>
          </div>

          <div className="min-w-0 flex-1 space-y-0.5">
            <div className="flex flex-wrap items-center gap-2">
              <h1 className="text-lg font-extrabold text-sf-on-surface truncate group-hover:text-sf-primary transition">
                {user.fullName}
              </h1>
              <span className="px-2.5 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold">
                {isAdmin ? 'Quản trị viên' : isOwner ? 'Chủ quán' : 'Sinh viên'}
              </span>
            </div>
            <p className="text-xs text-sf-on-surface-variant truncate">{user.email}</p>
            {user.universityName && (
              <p className="text-xs font-bold text-sf-primary flex items-center gap-1 truncate">
                <GraduationCap aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{user.universityName}</span>
              </p>
            )}
          </div>

          <ChevronRight aria-hidden="true" className="w-5 h-5 text-sf-on-surface-variant shrink-0" />
        </button>

        {/* Soft gray Bio Pill (exact profile.png) */}
        {user.bio && (
          <div className="px-3.5 py-2 rounded-xl bg-sf-surface-variant/65 text-xs text-sf-on-surface-variant">
            {user.bio}
          </div>
        )}

        {/* 3 Blush Square Quick Action Tiles (exact profile.png: Yêu thích, Đánh giá, Khuyến mãi) */}
        <div className="grid grid-cols-3 gap-2 pt-1 text-center">
          <Link
            to="/student/saved?filter=places"
            className="flex flex-col items-center gap-1.5 group"
          >
            <span className="w-12 h-12 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center group-hover:scale-105 transition">
              <Heart aria-hidden="true" className="w-5 h-5" />
            </span>
            <span className="text-xs font-bold text-sf-on-surface">Yêu thích</span>
          </Link>
          <Link
            to={`/student/user/${user.userId}`}
            className="flex flex-col items-center gap-1.5 group"
          >
            <span className="w-12 h-12 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center group-hover:scale-105 transition">
              <MessageSquareHeart aria-hidden="true" className="w-5 h-5" />
            </span>
            <span className="text-xs font-bold text-sf-on-surface">Đánh giá</span>
          </Link>
          <Link
            to="/student/saved?filter=deals"
            className="flex flex-col items-center gap-1.5 group"
          >
            <span className="w-12 h-12 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center group-hover:scale-105 transition">
              <BadgePercent aria-hidden="true" className="w-5 h-5" />
            </span>
            <span className="text-xs font-bold text-sf-on-surface">Khuyến mãi</span>
          </Link>
        </div>
      </div>
    </div>
  );

  return (
    <>
      {/* =====================================================================
          MOBILE VIEW (< 1024px — 100% EXACT profile.png & points_titles.png)
         ===================================================================== */}
      <div className="lg:hidden">
        {view !== 'main' ? (
          <div className="space-y-4 max-w-2xl mx-auto">
            <div className="flex items-center gap-2 pt-1">
              <button
                type="button"
                onClick={() => setView('main')}
                aria-label="Quay lại Hồ sơ"
                className="p-2 -ml-1 rounded-full text-sf-on-surface hover:bg-sf-surface-variant"
              >
                <ArrowLeft aria-hidden="true" className="w-5 h-5" />
              </button>
              <h1 className="text-lg font-extrabold text-sf-on-surface">
                {view === 'points'
                  ? 'Điểm & Danh hiệu'
                  : view === 'edit'
                  ? 'Chỉnh sửa hồ sơ'
                  : view === 'security'
                  ? 'Bảo mật & Đăng nhập'
                  : 'Cài đặt & Hỗ trợ'}
              </h1>
            </div>
            {view === 'points' && renderPointsPanel()}
            {view === 'edit' && renderEditPanel()}
            {view === 'security' && renderSecurityPanel()}
            {view === 'settings' && renderSettingsPanel()}
          </div>
        ) : (
          <div className="space-y-5 max-w-2xl mx-auto">
            {/* Mobile Top Bar matching profile.png: SFood logo + Bell circle + Settings circle */}
            <div className="flex items-center justify-between pt-1">
              <StudentBrandLogo size="sm" />
              <div className="flex items-center gap-2">
                <Link
                  to="/student/notifications"
                  aria-label="Thông báo"
                  className="relative w-10 h-10 rounded-full border border-sf-outline-variant/85 bg-sf-surface text-sf-primary flex items-center justify-center"
                >
                  <Bell aria-hidden="true" className="w-5 h-5" />
                  {unreadNotifications > 0 && (
                    <span className="absolute -top-0.5 -right-0.5 w-4 h-4 rounded-full bg-sf-primary text-white text-[10px] font-bold flex items-center justify-center">
                      {unreadNotifications}
                    </span>
                  )}
                </Link>
                <button
                  type="button"
                  aria-label="Cài đặt"
                  onClick={() => setView('settings')}
                  className="w-10 h-10 rounded-full border border-sf-outline-variant/85 bg-sf-surface text-sf-on-surface flex items-center justify-center"
                >
                  <Settings aria-hidden="true" className="w-5 h-5" />
                </button>
              </div>
            </div>

            {renderProfileHeroCard()}

            {/* Points & Titles Summary Card (exact profile.png!) */}
            <button
              type="button"
              onClick={() => setView('points')}
              className="w-full text-left rounded-[22px] bg-sf-surface border border-sf-card-border p-4 space-y-3 hover:border-sf-primary/50 transition"
            >
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-3 min-w-0">
                  <span className="w-11 h-11 rounded-2xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                    <Star aria-hidden="true" className="w-5 h-5 fill-current" />
                  </span>
                  <div className="min-w-0">
                    <p className="text-xs text-sf-on-surface-variant">Điểm &amp; Danh hiệu</p>
                    <p className="text-sm font-extrabold text-sf-primary truncate">{currentTitleName}</p>
                  </div>
                </div>
                <div className="flex items-center gap-1.5 shrink-0">
                  <span className="px-3 py-1 rounded-full bg-sf-soft text-sf-primary text-xs font-extrabold tabular-nums">
                    {totalPoints} điểm
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </div>
              </div>

              <div className="h-1.5 rounded-full bg-sf-soft overflow-hidden">
                <div
                  className="h-full rounded-full bg-sf-primary"
                  style={{ width: `${Math.min(100, Math.max(6, pointsSummary?.progressPercent ?? 100))}%` }}
                />
              </div>

              <div className="flex items-center justify-between text-xs">
                <span className="text-sf-on-surface-variant">
                  {pointsSummary?.nextTitle
                    ? `Còn ${pointsSummary.pointsToNextTitle ?? 0}đ lên ${pointsSummary.nextTitle.name}`
                    : 'Bạn đang ở danh hiệu cao nhất!'}
                </span>
                <span className="font-extrabold text-sf-primary">Đổi danh hiệu</span>
              </div>
            </button>

            {/* Section: Nâng cấp tài khoản (exact profile.png!) */}
            <section className="space-y-2.5">
              <AndroidSectionHeader title="Nâng cấp tài khoản" />
              <div className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/80 divide-y divide-sf-outline-variant/50 overflow-hidden">
                {isAdmin && (
                  <Link
                    to="/"
                    className="p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                  >
                    <span className="flex items-center gap-3 text-sm font-extrabold text-sf-on-primary-container">
                      <span className="w-10 h-10 rounded-xl bg-sf-primary text-white flex items-center justify-center">
                        <Shield aria-hidden="true" className="w-5 h-5" />
                      </span>
                      Mở Cổng Quản trị Admin
                    </span>
                    <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                  </Link>
                )}
                <Link
                  to={isOwner ? '/owner' : '/owner/claims'}
                  className="p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-extrabold text-sf-on-primary-container">
                    <span className="w-10 h-10 rounded-xl bg-sf-primary text-white flex items-center justify-center">
                      {isOwner ? (
                        <Store aria-hidden="true" className="w-5 h-5" />
                      ) : (
                        <UtensilsCrossed aria-hidden="true" className="w-5 h-5" />
                      )}
                    </span>
                    {isOwner ? 'Quản lý Quán ăn (Chủ quán)' : 'Đăng ký làm Chủ quán'}
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                </Link>
              </div>
            </section>

            {/* Section: Tài khoản (exact profile.png!) */}
            <section className="space-y-2.5">
              <AndroidSectionHeader title="Tài khoản" />
              <div className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/80 divide-y divide-sf-outline-variant/50 overflow-hidden">
                <button
                  type="button"
                  onClick={() => setView('edit')}
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <Pencil aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Chỉnh sửa hồ sơ
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </button>

                <Link
                  to="/student/notifications"
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <Bell aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Thông báo
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </Link>

                <Link
                  to="/student/suggest-place"
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <PlusCircle aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Đề xuất quán mới (+20đ)
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </Link>
              </div>
            </section>

            {/* Section: Bảo mật & Cài đặt */}
            <section className="space-y-2.5">
              <AndroidSectionHeader title="Bảo mật & Cài đặt" />
              <div className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/80 divide-y divide-sf-outline-variant/50 overflow-hidden">
                <button
                  type="button"
                  onClick={() => setView('security')}
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <KeyRound aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Đổi mật khẩu &amp; Thiết bị
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </button>

                <button
                  type="button"
                  onClick={() => setView('settings')}
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-on-surface">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <Palette aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Giao diện, Màu sắc &amp; Hỗ trợ
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
                </button>

                <button
                  type="button"
                  onClick={() => setConfirmLogout(true)}
                  className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
                >
                  <span className="flex items-center gap-3 text-sm font-bold text-sf-primary">
                    <span className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <LogOut aria-hidden="true" className="w-4 h-4" />
                    </span>
                    Đăng xuất
                  </span>
                  <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                </button>
              </div>
            </section>
          </div>
        )}
      </div>

      {/* =====================================================================
          DESKTOP 2-COLUMN ACCOUNT HUB (lg+)
         ===================================================================== */}
      <div className="hidden lg:grid lg:grid-cols-12 lg:gap-6 items-start">
        {/* Left Sticky 4-Col Account Sidebar */}
        <aside className="lg:col-span-4 lg:sticky lg:top-[88px] space-y-4">
          {renderProfileHeroCard()}

          {/* Account Hub Vertical Menu */}
          <AdminCard className="p-2.5 space-y-1">
            {[
              {
                key: 'points' as const,
                label: 'Điểm & Danh hiệu',
                sub: `${totalPoints} điểm · ${currentTitleName}`,
                icon: Star,
              },
              {
                key: 'edit' as const,
                label: 'Chỉnh sửa hồ sơ',
                sub: 'Tên, ảnh đại diện, trường học',
                icon: Pencil,
              },
              {
                key: 'security' as const,
                label: 'Bảo mật & Đăng nhập',
                sub: 'Đổi mật khẩu, thu hồi phiên',
                icon: KeyRound,
              },
              {
                key: 'settings' as const,
                label: 'Giao diện & Hỗ trợ',
                sub: `Chủ đề ${preset.displayName} · FAQ`,
                icon: Palette,
              },
            ].map((item) => {
              const Icon = item.icon;
              const active = desktopPanel === item.key;
              return (
                <button
                  key={item.key}
                  type="button"
                  onClick={() => setView(item.key)}
                  className={`w-full p-3 rounded-2xl flex items-center gap-3 text-left transition ${
                    active
                      ? 'bg-sf-primary text-white shadow-sm'
                      : 'hover:bg-sf-soft/65 text-sf-on-surface'
                  }`}
                >
                  <span
                    className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 ${
                      active ? 'bg-white/20 text-white' : 'bg-sf-soft text-sf-primary'
                    }`}
                  >
                    <Icon aria-hidden="true" className="w-4 h-4" />
                  </span>
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-extrabold truncate">{item.label}</p>
                    <p
                      className={`text-[11px] truncate ${
                        active ? 'text-white/85' : 'text-sf-on-surface-variant'
                      }`}
                    >
                      {item.sub}
                    </p>
                  </div>
                </button>
              );
            })}
          </AdminCard>

          {/* Portal Upgrades & Quick Actions */}
          <AdminCard className="divide-y divide-sf-outline-variant/55 overflow-hidden">
            {isAdmin && (
              <Link
                to="/"
                className="p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
              >
                <span className="flex items-center gap-3 text-xs font-extrabold text-sf-on-primary-container">
                  <span className="w-8 h-8 rounded-xl bg-sf-primary text-white flex items-center justify-center">
                    <Shield aria-hidden="true" className="w-4 h-4" />
                  </span>
                  Mở Cổng Quản trị Admin
                </span>
                <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              </Link>
            )}
            <Link
              to={isOwner ? '/owner' : '/owner/claims'}
              className="p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
            >
              <span className="flex items-center gap-3 text-xs font-extrabold text-sf-on-primary-container">
                <span className="w-8 h-8 rounded-xl bg-sf-primary text-white flex items-center justify-center">
                  {isOwner ? (
                    <Store aria-hidden="true" className="w-4 h-4" />
                  ) : (
                    <UtensilsCrossed aria-hidden="true" className="w-4 h-4" />
                  )}
                </span>
                {isOwner ? 'Quản lý Quán ăn (Chủ quán)' : 'Đăng ký làm Chủ quán'}
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
            </Link>
            <Link
              to="/student/suggest-place"
              className="p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
            >
              <span className="flex items-center gap-3 text-xs font-bold text-sf-on-surface">
                <span className="w-8 h-8 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                  <PlusCircle aria-hidden="true" className="w-4 h-4" />
                </span>
                Đề xuất quán mới (+20đ)
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
            </Link>
            <button
              type="button"
              onClick={() => setConfirmLogout(true)}
              className="w-full p-3.5 flex items-center justify-between hover:bg-sf-soft/40 transition"
            >
              <span className="flex items-center gap-3 text-xs font-bold text-sf-primary">
                <span className="w-8 h-8 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                  <LogOut aria-hidden="true" className="w-4 h-4" />
                </span>
                Đăng xuất khỏi thiết bị này
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-primary" />
            </button>
          </AdminCard>
        </aside>

        {/* Right 8-Col Active Workspace */}
        <section className="lg:col-span-8 space-y-4 min-w-0">
          {desktopPanel === 'points' && renderPointsPanel()}
          {desktopPanel === 'edit' && renderEditPanel()}
          {desktopPanel === 'security' && renderSecurityPanel()}
          {desktopPanel === 'settings' && renderSettingsPanel()}
        </section>
      </div>

      <ConfirmDialog
        open={confirmLogout}
        title="Đăng xuất tài khoản?"
        message="Bạn có chắc muốn đăng xuất khỏi SFood trên trình duyệt này không?"
        confirmLabel="Đăng xuất"
        variant="danger"
        onConfirm={() => {
          setConfirmLogout(false);
          logout();
          navigate('/student', { replace: true });
        }}
        onCancel={() => setConfirmLogout(false)}
      />

      <ConfirmDialog
        open={confirmLogoutAll}
        title="Đăng xuất tất cả thiết bị?"
        message="Mọi phiên đăng nhập trên điện thoại và máy tính sẽ bị thu hồi."
        confirmLabel="Đăng xuất tất cả"
        variant="danger"
        onConfirm={async () => {
          try {
            await studentApi.logoutAll();
            setConfirmLogoutAll(false);
            logout();
            navigate('/login', { replace: true });
          } catch (err) {
            showError(extractErrorMessage(err));
          }
        }}
        onCancel={() => setConfirmLogoutAll(false)}
      />
    </>
  );
};

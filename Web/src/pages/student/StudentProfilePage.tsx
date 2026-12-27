import React, { useEffect, useId, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Award,
  Bell,
  Camera,
  CheckCircle2,
  ChevronRight,
  Flag,
  GraduationCap,
  HelpCircle,
  KeyRound,
  Loader2,
  Lock,
  LogOut,
  Mail,
  Moon,
  Palette,
  Phone,
  PlusCircle,
  Save,
  Shield,
  Store,
  Sun,
  Trophy,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import { useStudent } from '../../context/StudentContext';
import type { PointsSummary, PointTransaction, StudentReportItem } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  StatusBadge,
  useToast,
} from '../../components/UiPrimitives';
import { StudentGuestLoginCard } from '../../components/student/PlaceCard';

type ProfileTab = 'overview' | 'points' | 'edit' | 'security' | 'support';

const FAQ_ITEMS = [
  {
    q: 'Làm thế nào để tích điểm và mở khóa Danh hiệu Sinh viên?',
    a: 'Bạn nhận điểm thưởng tự động khi viết đánh giá quán ăn, check-in tại quán, đóng góp ảnh thực tế, báo cáo trạng thái bán trực tiếp (+3đ) và đề xuất quán ăn mới được duyệt (+20đ).',
  },
  {
    q: 'Làm sao để đăng ký trở thành Chủ quán trên SFood?',
    a: 'Mở mục "Đăng ký làm Chủ quán" trong trang Cá nhân, tìm quán ăn của bạn và đính kèm ảnh giấy phép kinh doanh hoặc ảnh mặt tiền quán để Quản trị viên xác minh.',
  },
  {
    q: 'Tôi có thể cài SFood Web ra màn hình chính điện thoại không?',
    a: 'Có! Trên iPhone (Safari) bấm nút Chia sẻ → "Thêm vào MH chính". Trên Android (Chrome) bấm menu ⋮ → "Cài đặt ứng dụng" để dùng như app native.',
  },
  {
    q: 'Ưu đãi sinh viên trên SFood có đảm bảo còn hạn không?',
    a: 'Mỗi ưu đãi đều có tính năng cộng đồng bình chọn "Còn áp dụng / Đã hết hạn" giúp sinh viên xác thực chéo theo thời gian thực.',
  },
];

export const StudentProfilePage: React.FC = () => {
  const { user, isAuthenticated, isAdmin, isOwner, refreshUser, logout } = useAuth();
  const { isDark, toggleDark, openPicker, preset } = useTheme();
  const { universities } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [tab, setTab] = useState<ProfileTab>('overview');
  const [pointsSummary, setPointsSummary] = useState<PointsSummary | null>(null);
  const [transactions, setTransactions] = useState<PointTransaction[]>([]);
  const [myReports, setMyReports] = useState<StudentReportItem[]>([]);
  const [loadingPoints, setLoadingPoints] = useState(false);
  const [equippingId, setEquippingId] = useState<string | null>(null);

  // Edit Profile form
  const [fullName, setFullName] = useState(user?.fullName || '');
  const [username, setUsername] = useState(user?.username || '');
  const [bio, setBio] = useState(user?.bio || '');
  const [gender, setGender] = useState(user?.gender || '');
  const [birthDate, setBirthDate] = useState(user?.birthDate || '');
  const [universityId, setUniversityId] = useState(user?.universityId || '');
  const [avatarUrl, setAvatarUrl] = useState(user?.avatarUrl || '');
  const [uploadingAvatar, setUploadingAvatar] = useState(false);
  const [savingProfile, setSavingProfile] = useState(false);

  // Change Password form
  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmNewPassword, setConfirmNewPassword] = useState('');
  const [changingPass, setChangingPass] = useState(false);
  const [passError, setPassError] = useState('');

  // Support feedback
  const [feedbackCat, setFeedbackCat] = useState('Góp ý tính năng');
  const [feedbackMsg, setFeedbackMsg] = useState('');

  // Confirm dialogs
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

  const loadPointsAndActivity = async () => {
    if (!user?.userId) return;
    setLoadingPoints(true);
    try {
      const [summary, txPage, repPage] = await Promise.all([
        studentApi.getPointsSummary(user.userId).catch(() => null),
        studentApi.getPointTransactions(user.userId, 0, 20).catch(() => null),
        studentApi.getMyReports(0, 10).catch(() => null),
      ]);
      setPointsSummary(summary);
      setTransactions(txPage?.content || summary?.recentTransactions || []);
      setMyReports(repPage?.content || []);
    } finally {
      setLoadingPoints(false);
    }
  };

  useEffect(() => {
    if (isAuthenticated && user?.userId) {
      loadPointsAndActivity();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated, user?.userId]);

  const handleEquipTitle = async (titleId: string) => {
    if (!user?.userId) return;
    setEquippingId(titleId);
    try {
      const updated = await studentApi.equipTitle(user.userId, titleId);
      setPointsSummary(updated);
      await refreshUser();
      showSuccess('Đã trang bị danh hiệu mới!');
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
      showSuccess('Đã cập nhật hồ sơ cá nhân thành công!');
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
    } catch (err) {
      const msg = extractErrorMessage(err);
      setPassError(msg);
      showError(msg);
    } finally {
      setChangingPass(false);
    }
  };

  const handleLogoutAll = async () => {
    try {
      await studentApi.logoutAll();
      setConfirmLogoutAll(false);
      logout();
      navigate('/login', { replace: true });
      showSuccess('Đã đăng xuất khỏi tất cả thiết bị.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  if (!isAuthenticated || !user) {
    return (
      <StudentGuestLoginCard
        title="Hồ sơ cá nhân & Điểm thưởng Sinh viên"
        description="Đăng nhập để theo dõi điểm thưởng, mở khóa danh hiệu Thổ Địa, chỉnh sửa hồ sơ và quản lý hoạt động trên SFood."
        redirect="/student/profile"
      />
    );
  }

  return (
    <div className="space-y-5">
      {/* Hero Profile Header */}
      <AdminCard className="p-5 sm:p-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-center gap-4">
            {user.avatarUrl ? (
              <img
                src={user.avatarUrl}
                alt={user.fullName}
                className="w-16 h-16 sm:w-20 sm:h-20 rounded-full object-cover border-2 border-sf-primary/40 shrink-0"
              />
            ) : (
              <div className="w-16 h-16 sm:w-20 sm:h-20 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xl font-extrabold flex items-center justify-center shrink-0">
                {(user.fullName || 'S').charAt(0).toUpperCase()}
              </div>
            )}
            <div className="space-y-1">
              <div className="flex flex-wrap items-center gap-2">
                <h1 className="text-xl font-extrabold text-sf-on-surface">{user.fullName}</h1>
                <span className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                  {pointsSummary?.currentTitle?.name || user.reviewerBadge || user.role}
                </span>
              </div>
              <p className="text-xs text-sf-on-surface-variant">
                {user.email}
                {user.username ? ` · @${user.username}` : ''}
              </p>
              {user.universityName && (
                <p className="text-xs font-semibold text-sf-primary flex items-center gap-1">
                  <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                  {user.universityName}
                </p>
              )}
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setTab('points')}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold tabular-nums"
            >
              <Trophy aria-hidden="true" className="w-3.5 h-3.5" />
              {pointsSummary?.rewardPoints ?? user.rewardPoints ?? 0} điểm
            </button>
            <button
              type="button"
              onClick={() => setConfirmLogout(true)}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full border border-sf-outline-variant bg-sf-surface text-xs font-bold hover:text-sf-status-closed transition"
            >
              <LogOut aria-hidden="true" className="w-3.5 h-3.5" /> Đăng xuất
            </button>
          </div>
        </div>
      </AdminCard>

      {/* Sub-navigation Tabs */}
      <div
        role="tablist"
        aria-label="Mục trang cá nhân"
        className="flex items-center gap-2 overflow-x-auto pb-1"
      >
        {[
          { key: 'overview', label: 'Tổng quan' },
          { key: 'points', label: 'Điểm thưởng & Danh hiệu' },
          { key: 'edit', label: 'Chỉnh sửa hồ sơ' },
          { key: 'security', label: 'Bảo mật & Mật khẩu' },
          { key: 'support', label: 'Cài đặt & Hỗ trợ' },
        ].map((t) => (
          <button
            key={t.key}
            type="button"
            role="tab"
            aria-selected={tab === t.key}
            onClick={() => setTab(t.key as ProfileTab)}
            className={`shrink-0 px-4 py-2 rounded-full text-xs font-bold transition ${
              tab === t.key
                ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {/* TAB 1: OVERVIEW */}
      {tab === 'overview' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          {/* Quick Links & Portals */}
          <AdminCard className="p-5 space-y-2.5">
            <h2 className="text-sm font-bold text-sf-on-surface mb-2">Tiện ích &amp; Hoạt động</h2>

            {isAdmin && (
              <Link
                to="/"
                className="flex items-center justify-between p-3 rounded-2xl bg-sf-primary/10 text-sf-primary hover:opacity-90 transition"
              >
                <span className="inline-flex items-center gap-2.5 text-xs font-bold">
                  <Shield aria-hidden="true" className="w-4 h-4" /> Mở Cổng Quản trị Admin
                </span>
                <ChevronRight aria-hidden="true" className="w-4 h-4" />
              </Link>
            )}

            {isOwner ? (
              <Link
                to="/owner"
                className="flex items-center justify-between p-3 rounded-2xl bg-sf-primary/10 text-sf-primary hover:opacity-90 transition"
              >
                <span className="inline-flex items-center gap-2.5 text-xs font-bold">
                  <Store aria-hidden="true" className="w-4 h-4" /> Mở Cổng Quản lý Chủ quán
                </span>
                <ChevronRight aria-hidden="true" className="w-4 h-4" />
              </Link>
            ) : (
              <Link
                to="/owner/claims"
                className="flex items-center justify-between p-3 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-on-surface hover:border-sf-primary/50 transition"
              >
                <span className="inline-flex items-center gap-2.5 text-xs font-bold">
                  <Store aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Đăng ký làm Chủ quán (Nhận quyền quán)
                </span>
                <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
              </Link>
            )}

            <Link
              to="/student/suggest-place"
              className="flex items-center justify-between p-3 rounded-2xl hover:bg-sf-soft/60 transition"
            >
              <span className="inline-flex items-center gap-2.5 text-xs font-semibold text-sf-on-surface">
                <PlusCircle aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Đề xuất quán mới &amp; Lịch sử đề xuất
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
            </Link>

            <Link
              to="/student/notifications"
              className="flex items-center justify-between p-3 rounded-2xl hover:bg-sf-soft/60 transition"
            >
              <span className="inline-flex items-center gap-2.5 text-xs font-semibold text-sf-on-surface">
                <Bell aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Trung tâm thông báo
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
            </Link>

            <Link
              to={`/student/user/${user.userId}`}
              className="flex items-center justify-between p-3 rounded-2xl hover:bg-sf-soft/60 transition"
            >
              <span className="inline-flex items-center gap-2.5 text-xs font-semibold text-sf-on-surface">
                <Award aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Xem trang cá nhân công khai của tôi
              </span>
              <ChevronRight aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
            </Link>
          </AdminCard>

          {/* My Reports Status */}
          <AdminCard className="p-5 space-y-3">
            <h2 className="text-sm font-bold text-sf-on-surface flex items-center gap-2">
              <Flag aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              Báo cáo sai phạm đã gửi ({myReports.length})
            </h2>
            {myReports.length === 0 ? (
              <p className="text-xs text-sf-on-surface-variant py-6 text-center">
                Bạn chưa gửi báo cáo sai phạm nào.
              </p>
            ) : (
              <div className="divide-y divide-sf-outline-variant/50 max-h-[260px] overflow-y-auto">
                {myReports.map((r) => (
                  <div key={r.reportId} className="py-2.5 flex items-center justify-between gap-2">
                    <div className="min-w-0">
                      <p className="text-xs font-bold text-sf-on-surface truncate">
                        {r.targetName || r.targetId} ({r.reportType})
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                        {formatDateTime(r.createdAt)}
                      </p>
                    </div>
                    <StatusBadge value={r.status} />
                  </div>
                ))}
              </div>
            )}
          </AdminCard>
        </div>
      )}

      {/* TAB 2: POINTS & TITLES GAMIFICATION */}
      {tab === 'points' && (
        <div className="space-y-5">
          {loadingPoints ? (
            <LoadingSpinner label="Đang tải điểm thưởng & danh hiệu..." />
          ) : (
            <>
              {/* Hero Points Card */}
              <div className="rounded-[26px] sf-gradient-btn text-white p-6 space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-4">
                  <div>
                    <p className="text-xs font-semibold text-white/85">Tổng điểm thưởng SFood</p>
                    <p className="text-4xl font-extrabold tabular-nums">
                      {pointsSummary?.rewardPoints ?? user.rewardPoints ?? 0} điểm
                    </p>
                    <p className="text-xs text-white/90 mt-1">
                      Danh hiệu đang đeo:{' '}
                      <strong>{pointsSummary?.currentTitle?.name || 'Thành viên mới'}</strong>
                    </p>
                  </div>
                  {pointsSummary?.nextTitle && (
                    <div className="rounded-2xl bg-white/15 backdrop-blur px-4 py-3 text-xs space-y-1">
                      <p className="font-bold">Hạng tiếp theo: {pointsSummary.nextTitle.name}</p>
                      <p className="text-white/90 tabular-nums">
                        Cần thêm <strong>{pointsSummary.pointsToNextTitle ?? 0}</strong> điểm
                      </p>
                    </div>
                  )}
                </div>

                {pointsSummary?.progressPercent != null && (
                  <div className="space-y-1">
                    <div className="h-2.5 rounded-full bg-white/25 overflow-hidden">
                      <div
                        className="h-full rounded-full bg-white transition-all"
                        style={{ width: `${Math.min(100, Math.max(0, pointsSummary.progressPercent))}%` }}
                      />
                    </div>
                    <p className="text-[11px] text-white/85 text-right tabular-nums">
                      Tiến độ lên hạng: {pointsSummary.progressPercent}%
                    </p>
                  </div>
                )}
              </div>

              {/* Titles Collection */}
              <AdminCard className="p-5 space-y-4">
                <h2 className="text-base font-bold text-sf-on-surface">Bộ sưu tập Danh hiệu</h2>
                {!pointsSummary?.titles?.length ? (
                  <EmptyState title="Chưa có danh sách danh hiệu" />
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                    {pointsSummary.titles.map((t) => (
                      <div
                        key={t.titleId}
                        className={`p-4 rounded-2xl border flex flex-col justify-between gap-3 ${
                          t.isEquipped
                            ? 'border-sf-primary bg-sf-primary-container/35'
                            : t.unlocked
                            ? 'border-sf-card-border bg-sf-soft/40'
                            : 'border-sf-outline-variant/60 opacity-75'
                        }`}
                      >
                        <div className="space-y-1">
                          <div className="flex items-center justify-between gap-2">
                            <p className="text-sm font-bold text-sf-on-surface">{t.name}</p>
                            <span className="text-[11px] font-bold text-sf-primary tabular-nums">
                              {t.minPoints}đ
                            </span>
                          </div>
                          {t.description && (
                            <p className="text-xs text-sf-on-surface-variant">{t.description}</p>
                          )}
                        </div>

                        {t.isEquipped ? (
                          <span className="inline-flex items-center gap-1 text-xs font-bold text-sf-primary">
                            <CheckCircle2 aria-hidden="true" className="w-4 h-4" /> Đang trang bị
                          </span>
                        ) : t.unlocked ? (
                          <button
                            type="button"
                            disabled={equippingId === t.titleId}
                            onClick={() => handleEquipTitle(t.titleId)}
                            className="w-full py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
                          >
                            {equippingId === t.titleId ? 'Đang trang bị...' : 'Trang bị danh hiệu'}
                          </button>
                        ) : (
                          <span className="inline-flex items-center gap-1 text-[11px] text-sf-on-surface-variant tabular-nums">
                            <Lock aria-hidden="true" className="w-3.5 h-3.5" />
                            Cần thêm {t.pointsRemaining ?? t.minPoints} điểm
                          </span>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </AdminCard>

              {/* Earn Rules + Point Transactions */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                {pointsSummary?.earnRules && pointsSummary.earnRules.length > 0 && (
                  <AdminCard className="p-5 space-y-3">
                    <h2 className="text-sm font-bold text-sf-on-surface">Cách tích điểm thưởng</h2>
                    <div className="divide-y divide-sf-outline-variant/50">
                      {pointsSummary.earnRules.map((rule, idx) => (
                        <div key={idx} className="py-2.5 flex items-center justify-between text-xs">
                          <span className="text-sf-on-surface font-medium">{rule.action}</span>
                          <span className="font-extrabold text-sf-primary tabular-nums">
                            +{rule.points}đ
                          </span>
                        </div>
                      ))}
                    </div>
                  </AdminCard>
                )}

                <AdminCard className="p-5 space-y-3">
                  <h2 className="text-sm font-bold text-sf-on-surface">Lịch sử giao dịch điểm</h2>
                  {transactions.length === 0 ? (
                    <p className="text-xs text-sf-on-surface-variant py-6 text-center">
                      Chưa có giao dịch điểm thưởng nào.
                    </p>
                  ) : (
                    <div className="divide-y divide-sf-outline-variant/50 max-h-[280px] overflow-y-auto">
                      {transactions.map((tx) => (
                        <div key={tx.transactionId} className="py-2.5 flex items-center justify-between gap-2">
                          <div className="min-w-0">
                            <p className="text-xs font-bold text-sf-on-surface truncate">
                              {tx.description || tx.actionType || 'Thưởng hoạt động'}
                            </p>
                            <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                              {formatDateTime(tx.createdAt)}
                            </p>
                          </div>
                          <span
                            className="text-xs font-extrabold tabular-nums shrink-0"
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
              </div>
            </>
          )}
        </div>
      )}

      {/* TAB 3: EDIT PROFILE */}
      {tab === 'edit' && (
        <AdminCard className="p-6 max-w-2xl">
          <form onSubmit={handleSaveProfile} className="space-y-4">
            <h2 className="text-base font-bold text-sf-on-surface">Chỉnh sửa thông tin cá nhân</h2>

            {/* Avatar uploader */}
            <div className="flex items-center gap-4">
              {avatarUrl ? (
                <img
                  src={avatarUrl}
                  alt="Ảnh đại diện"
                  className="w-16 h-16 rounded-full object-cover border border-sf-card-border"
                />
              ) : (
                <div className="w-16 h-16 rounded-full bg-sf-primary-container text-sf-on-primary-container text-lg font-bold flex items-center justify-center">
                  {(fullName || 'S').charAt(0).toUpperCase()}
                </div>
              )}
              <label
                htmlFor={avatarUploadId}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary cursor-pointer hover:opacity-90"
              >
                {uploadingAvatar ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Camera aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                {uploadingAvatar ? 'Đang tải...' : 'Đổi ảnh đại diện'}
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

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label htmlFor={nameId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Họ và tên <span aria-hidden="true">*</span>
                </label>
                <input
                  id={nameId}
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
                />
              </div>
              <div>
                <label htmlFor={usernameId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Username
                </label>
                <input
                  id={usernameId}
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
                />
              </div>
              <div>
                <label htmlFor={genderId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Giới tính
                </label>
                <select
                  id={genderId}
                  value={gender}
                  onChange={(e) => setGender(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
                >
                  <option value="">Không chọn</option>
                  <option value="MALE">Nam</option>
                  <option value="FEMALE">Nữ</option>
                  <option value="OTHER">Khác</option>
                </select>
              </div>
              <div>
                <label htmlFor={dobId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Ngày sinh
                </label>
                <input
                  id={dobId}
                  type="date"
                  value={birthDate}
                  onChange={(e) => setBirthDate(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
                />
              </div>
            </div>

            <div>
              <label htmlFor={uniId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Trường đại học
              </label>
              <select
                id={uniId}
                value={universityId}
                onChange={(e) => setUniversityId(e.target.value)}
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
              >
                <option value="">-- Chưa chọn trường --</option>
                {universities.map((u) => (
                  <option key={u.id} value={u.id}>
                    {u.shortName ? `${u.shortName} — ` : ''}
                    {u.name}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label htmlFor={bioId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Giới thiệu bản thân (Bio)
              </label>
              <textarea
                id={bioId}
                rows={3}
                value={bio}
                onChange={(e) => setBio(e.target.value)}
                placeholder="VD: Sinh viên UTC đam mê bún đậu & trà chanh..."
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>

            <div className="flex justify-end">
              <button
                type="submit"
                disabled={savingProfile}
                className="inline-flex items-center gap-1.5 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
              >
                {savingProfile ? (
                  <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
                ) : (
                  <Save aria-hidden="true" className="w-4 h-4" />
                )}
                {savingProfile ? 'Đang lưu...' : 'Lưu hồ sơ'}
              </button>
            </div>
          </form>
        </AdminCard>
      )}

      {/* TAB 4: SECURITY */}
      {tab === 'security' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <AdminCard className="p-6">
            <form onSubmit={handleChangePassword} className="space-y-3.5">
              <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
                <KeyRound aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Đổi mật khẩu
              </h2>
              <input
                type="password"
                required
                value={oldPassword}
                onChange={(e) => setOldPassword(e.target.value)}
                placeholder="Mật khẩu hiện tại *"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
              <input
                type="password"
                required
                minLength={6}
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                placeholder="Mật khẩu mới (tối thiểu 6 ký tự) *"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
              <input
                type="password"
                required
                minLength={6}
                value={confirmNewPassword}
                onChange={(e) => setConfirmNewPassword(e.target.value)}
                placeholder="Nhập lại mật khẩu mới *"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
              {passError && <AdminErrorBanner message={passError} />}
              <button
                type="submit"
                disabled={changingPass}
                className="px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
              >
                {changingPass ? 'Đang cập nhật...' : 'Cập nhật mật khẩu'}
              </button>
            </form>
          </AdminCard>

          <AdminCard className="p-6 space-y-4">
            <h2 className="text-base font-bold text-sf-on-surface">Phiên đăng nhập</h2>
            <p className="text-xs text-sf-on-surface-variant leading-relaxed">
              Nếu bạn nghi ngờ tài khoản bị đăng nhập trên thiết bị lạ, bạn có thể thu hồi toàn bộ phiên đăng nhập trên mọi thiết bị ngay lập tức.
            </p>
            <button
              type="button"
              onClick={() => setConfirmLogoutAll(true)}
              className="px-4 py-2.5 rounded-full border border-sf-outline-variant text-xs font-bold hover:text-sf-status-closed transition"
            >
              Đăng xuất tất cả thiết bị
            </button>
          </AdminCard>
        </div>
      )}

      {/* TAB 5: SETTINGS, FAQ & SUPPORT */}
      {tab === 'support' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          {/* Appearance Settings */}
          <AdminCard className="p-5 space-y-4">
            <h2 className="text-base font-bold text-sf-on-surface">Giao diện &amp; Chủ đề</h2>
            <div className="flex items-center justify-between gap-3 p-3.5 rounded-2xl bg-sf-soft/60">
              <div className="flex items-center gap-3">
                <Palette aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                <div>
                  <p className="text-xs font-bold text-sf-on-surface">Bảng màu SFood (8 chủ đề)</p>
                  <p className="text-[11px] text-sf-on-surface-variant">
                    Hiện tại: {preset.displayName}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={openPicker}
                className="px-3.5 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                Đổi màu
              </button>
            </div>

            <div className="flex items-center justify-between gap-3 p-3.5 rounded-2xl bg-sf-soft/60">
              <div className="flex items-center gap-3">
                {isDark ? (
                  <Sun aria-hidden="true" className="w-5 h-5 text-amber-400" />
                ) : (
                  <Moon aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                )}
                <div>
                  <p className="text-xs font-bold text-sf-on-surface">Chế độ Sáng / Tối</p>
                  <p className="text-[11px] text-sf-on-surface-variant">
                    {isDark ? 'Đang bật chế độ Tối' : 'Đang bật chế độ Sáng'}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={toggleDark}
                className="px-3.5 py-1.5 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold"
              >
                Chuyển đổi
              </button>
            </div>

            <div className="pt-2 border-t border-sf-outline-variant/60 space-y-2 text-xs">
              <p className="font-bold text-sf-on-surface">Liên hệ hỗ trợ SFood</p>
              <p className="flex items-center gap-2 text-sf-on-surface-variant">
                <Phone aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                Hotline: <a href="tel:19001234" className="font-bold text-sf-primary">1900 1234</a>
              </p>
              <p className="flex items-center gap-2 text-sf-on-surface-variant">
                <Mail aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                Email:{' '}
                <a href="mailto:support@studentfood.vn" className="font-bold text-sf-primary">
                  support@studentfood.vn
                </a>
              </p>
            </div>
          </AdminCard>

          {/* FAQ & Feedback */}
          <AdminCard className="p-5 space-y-4">
            <h2 className="text-base font-bold text-sf-on-surface flex items-center gap-2">
              <HelpCircle aria-hidden="true" className="w-4 h-4 text-sf-primary" /> Câu hỏi thường gặp
            </h2>
            <div className="space-y-2">
              {FAQ_ITEMS.map((item, idx) => (
                <details
                  key={idx}
                  className="rounded-2xl border border-sf-card-border bg-sf-soft/40 p-3 text-xs"
                >
                  <summary className="font-bold text-sf-on-surface cursor-pointer">{item.q}</summary>
                  <p className="text-sf-on-surface-variant mt-2 leading-relaxed">{item.a}</p>
                </details>
              ))}
            </div>

            <form
              onSubmit={(e) => {
                e.preventDefault();
                if (!feedbackMsg.trim()) return;
                setFeedbackMsg('');
                showSuccess('Cảm ơn góp ý của bạn! Đội ngũ SFood đã ghi nhận.');
              }}
              className="pt-3 border-t border-sf-outline-variant/60 space-y-2.5"
            >
              <p className="text-xs font-bold text-sf-on-surface">Gửi góp ý cải thiện SFood</p>
              <select
                value={feedbackCat}
                onChange={(e) => setFeedbackCat(e.target.value)}
                className="w-full px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              >
                <option>Góp ý tính năng</option>
                <option>Báo lỗi giao diện</option>
                <option>Hỗ trợ tài khoản</option>
              </select>
              <textarea
                rows={2}
                value={feedbackMsg}
                onChange={(e) => setFeedbackMsg(e.target.value)}
                placeholder="Nhập ý kiến đóng góp của bạn..."
                className="w-full px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
              <button
                type="submit"
                className="px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                Gửi góp ý
              </button>
            </form>
          </AdminCard>
        </div>
      )}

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
        message="Tất cả phiên đăng nhập hiện tại trên điện thoại và máy tính sẽ bị thu hồi."
        confirmLabel="Đăng xuất tất cả"
        variant="danger"
        onConfirm={handleLogoutAll}
        onCancel={() => setConfirmLogoutAll(false)}
      />
    </div>
  );
};

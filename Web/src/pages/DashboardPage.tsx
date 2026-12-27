import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  ArrowRight,
  BadgePercent,
  BellRing,
  ClipboardCheck,
  Database,
  MapPinPlus,
  MessageSquare,
  RefreshCw,
  ShieldCheck,
  Star,
  Store,
  TrendingDown,
  TrendingUp,
  UserCheck,
  Users,
} from 'lucide-react';
import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import type { ContentStats, OverviewStats, RecentActivity } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  formatDateTime,
  LoadingSpinner,
  SectionTitle,
} from '../components/UiPrimitives';

interface PendingCounts {
  suggestions: number;
  claims: number;
  reports: number;
  promotions: number;
}

function buildChartSeries(chart: number[]): Array<{ day: string; value: number }> {
  const today = new Date();
  return (chart || []).map((val, idx, arr) => {
    const d = new Date(today);
    d.setDate(today.getDate() - (arr.length - 1 - idx));
    return {
      day: `${d.getDate()}/${d.getMonth() + 1}`,
      value: Number(val) || 0,
    };
  });
}

export const DashboardPage: React.FC = () => {
  const { user } = useAuth();
  const { preset, isDark } = useTheme();
  const [overview, setOverview] = useState<OverviewStats | null>(null);
  const [contentStats, setContentStats] = useState<ContentStats | null>(null);
  const [pending, setPending] = useState<PendingCounts>({
    suggestions: 0,
    claims: 0,
    reports: 0,
    promotions: 0,
  });
  const [days, setDays] = useState<7 | 14 | 30>(7);
  const [chartData, setChartData] = useState<Array<{ day: string; value: number }>>([]);
  const [chartLoading, setChartLoading] = useState(false);
  const [activities, setActivities] = useState<RecentActivity[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [prefersReducedMotion] = useState(() =>
    typeof window !== 'undefined' && window.matchMedia
      ? window.matchMedia('(prefers-reduced-motion: reduce)').matches
      : false
  );

  const activePrimary = isDark ? preset.dark.primary : preset.light.primary;
  const axisColor = isDark ? '#BDC4BB' : '#4A4E4A';
  const gridColor = isDark ? '#393F39' : '#E2E7E0';

  const loadData = async (chartDays = days) => {
    setLoading(true);
    setError('');
    try {
      const [ov, cs, chart, acts, sug, clm, rep, pro] = await Promise.all([
        adminApi.getOverview(),
        adminApi.getContentStats(),
        adminApi.getChartData(chartDays),
        adminApi.getRecentActivities(8),
        adminApi.getSuggestions('PENDING', 0, 1).catch(() => null),
        adminApi.getClaims('PENDING', 0, 1).catch(() => null),
        adminApi.getReports('PENDING', 'ALL', 0, 1).catch(() => null),
        adminApi.getPromotions('PENDING', '', 0, 1).catch(() => null),
      ]);
      setOverview(ov);
      setContentStats(cs);
      setPending({
        suggestions: sug?.totalElements ?? 0,
        claims: clm?.totalElements ?? 0,
        reports: rep?.totalElements ?? 0,
        promotions: pro?.totalElements ?? 0,
      });
      setChartData(buildChartSeries(chart || []));
      setActivities(acts || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData(7);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleChangeDays = async (nextDays: 7 | 14 | 30) => {
    if (nextDays === days) return;
    setDays(nextDays);
    setChartLoading(true);
    try {
      const chart = await adminApi.getChartData(nextDays);
      setChartData(buildChartSeries(chart || []));
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setChartLoading(false);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thống kê hệ thống..." />;

  const totalPending =
    pending.suggestions + pending.claims + pending.reports + pending.promotions;

  const kpiCards = [
    {
      label: 'Tổng người dùng',
      value: overview?.totalUsers ?? 0,
      growth: overview?.usersGrowth || '+0.0%',
      icon: Users,
    },
    {
      label: 'Chủ quán (Owners)',
      value: overview?.totalOwners ?? 0,
      growth: overview?.ownersGrowth || '+0.0%',
      icon: Store,
    },
    {
      label: 'Tổng quán ăn',
      value: overview?.totalPlaces ?? 0,
      growth: overview?.placesGrowth || '+0.0%',
      icon: MapPinPlus,
    },
    {
      label: 'Đang hoạt động',
      value: contentStats?.activeUsers ?? 0,
      growth: 'Active',
      icon: UserCheck,
    },
  ];

  const hubItems = [
    {
      to: '/places',
      title: 'Quán ăn & Menu',
      subtitle: 'Quản lý quán & hiển thị',
      icon: Store,
    },
    {
      to: '/promotions',
      title: 'Duyệt ưu đãi',
      subtitle: 'Deal chủ quán tạo',
      icon: BadgePercent,
    },
    {
      to: '/reviews',
      title: 'Kiểm duyệt ĐG',
      subtitle: 'Ẩn, khôi phục đánh giá',
      icon: Star,
    },
    {
      to: '/community',
      title: 'Cộng đồng',
      subtitle: 'Bài viết & tương tác',
      icon: MessageSquare,
    },
    {
      to: '/users',
      title: 'Người dùng',
      subtitle: 'Tài khoản & phân quyền',
      icon: Users,
    },
    {
      to: '/master-data',
      title: 'Danh mục & Trường',
      subtitle: 'Banner, danh mục, ĐH, nhãn',
      icon: Database,
    },
    {
      to: '/claims',
      title: 'Hồ sơ chủ quán',
      subtitle: 'Xác minh & nâng OWNER',
      icon: ShieldCheck,
    },
    {
      to: '/notifications',
      title: 'Thông báo',
      subtitle: 'Phát broadcast toàn app',
      icon: BellRing,
    },
  ];

  const chartTotal = chartData.reduce((sum, pt) => sum + pt.value, 0);

  return (
    <div className="space-y-6">
      {/* 1. Mobile-synced DashboardHeaderSection */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <div
            aria-hidden="true"
            className="w-12 h-12 rounded-full bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0 sf-theme-transition"
          >
            <ShieldCheck className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-lg sm:text-xl font-bold text-sf-on-surface leading-tight">
              Xin chào, {user?.fullName || 'Quản trị viên'}
            </h1>
            <div className="flex flex-wrap items-center gap-2 mt-1">
              <span className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                Admin • SFood
              </span>
              <span className="text-xs text-sf-on-surface-variant">
                Bảng điều khiển hệ thống
              </span>
            </div>
          </div>
        </div>
        <button
          type="button"
          onClick={() => loadData(days)}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface hover:bg-sf-surface-variant transition"
        >
          <RefreshCw aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          Làm mới
        </button>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => loadData(days)} />}

      {/* 2. PendingApprovalBanner matching AdminDashboardScreen.kt */}
      <div className="rounded-[20px] sf-hero-gradient p-5 sm:p-6 text-white sf-theme-transition">
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-3.5">
            <div className="w-11 h-11 rounded-full bg-white/20 flex items-center justify-center shrink-0">
              <ClipboardCheck aria-hidden="true" className="w-5 h-5 text-white" />
            </div>
            <div>
              <h2 className="text-base font-bold text-white">Hàng đợi kiểm duyệt</h2>
              <p className="text-xs text-white/90 mt-0.5">
                {totalPending > 0
                  ? `${totalPending} yêu cầu đang chờ bạn xử lý`
                  : 'Tuyệt vời! Hiện không có yêu cầu tồn đọng'}
              </p>
            </div>
          </div>
          <Link
            to="/suggestions"
            aria-label="Mở hàng đợi kiểm duyệt"
            className="w-9 h-9 rounded-full bg-white/20 hover:bg-white/30 flex items-center justify-center transition shrink-0"
            title="Mở hàng đợi kiểm duyệt"
          >
            <ArrowRight aria-hidden="true" className="w-4 h-4 text-white" />
          </Link>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5 mt-4">
          {[
            { to: '/suggestions', label: 'Đề xuất quán', count: pending.suggestions },
            { to: '/claims', label: 'Chủ quán', count: pending.claims },
            { to: '/reports', label: 'Báo cáo', count: pending.reports },
            { to: '/promotions', label: 'Ưu đãi', count: pending.promotions },
          ].map((pill) => (
            <Link
              key={pill.to}
              to={pill.to}
              className="rounded-2xl bg-white/15 hover:bg-white/25 backdrop-blur-[2px] px-3.5 py-2.5 transition flex items-center justify-between"
            >
              <span className="text-xs font-medium text-white/95">{pill.label}</span>
              <span className="text-base font-extrabold text-white tabular-nums">{pill.count}</span>
            </Link>
          ))}
        </div>
      </div>

      {/* 3. AdminManagementHubGrid ("Trung tâm quản trị") */}
      <div className="space-y-3">
        <SectionTitle title="Trung tâm quản trị" />
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          {hubItems.map((item) => {
            const Icon = item.icon;
            return (
              <Link key={item.to} to={item.to} className="group block">
                <AdminCard className="p-3.5 hover:border-sf-primary/60 transition flex items-center gap-3">
                  <div
                    aria-hidden="true"
                    className="w-10 h-10 rounded-[12px] bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0 sf-theme-transition"
                  >
                    <Icon className="w-5 h-5" />
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="text-sm font-bold text-sf-on-surface group-hover:text-sf-primary transition truncate">
                      {item.title}
                    </p>
                    <p className="text-[11px] text-sf-on-surface-variant truncate">
                      {item.subtitle}
                    </p>
                  </div>
                </AdminCard>
              </Link>
            );
          })}
        </div>
      </div>

      {/* 4. Overview Metrics */}
      <div className="space-y-3">
        <SectionTitle title="Chỉ số tổng quan" />
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-3.5">
          {kpiCards.map((card) => {
            const Icon = card.icon;
            const isNegative = String(card.growth).trim().startsWith('-');
            return (
              <AdminCard key={card.label} className="p-5">
                <div className="flex items-start justify-between">
                  <div
                    aria-hidden="true"
                    className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center"
                  >
                    <Icon className="w-5 h-5" />
                  </div>
                  <span
                    className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold tabular-nums"
                    style={
                      isNegative
                        ? {
                            backgroundColor: 'var(--sf-status-closed-container)',
                            color: 'var(--sf-status-closed)',
                          }
                        : {
                            backgroundColor: 'var(--sf-status-open-container)',
                            color: 'var(--sf-status-open)',
                          }
                    }
                  >
                    {isNegative ? (
                      <TrendingDown aria-hidden="true" className="w-3 h-3" />
                    ) : (
                      <TrendingUp aria-hidden="true" className="w-3 h-3" />
                    )}
                    {card.growth}
                  </span>
                </div>
                <div className="mt-4">
                  <p className="text-2xl font-extrabold text-sf-on-surface tabular-nums">
                    {card.value.toLocaleString('vi-VN')}
                  </p>
                  <p className="text-xs font-medium text-sf-on-surface-variant mt-1">
                    {card.label}
                  </p>
                </div>
              </AdminCard>
            );
          })}
        </div>
      </div>

      {/* 5. Content Stats Mini Strip */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3.5">
        {[
          { label: 'Tổng bài đánh giá', value: contentStats?.totalReviews ?? 0, icon: Star },
          { label: 'Bài viết cộng đồng', value: contentStats?.totalPosts ?? 0, icon: MessageSquare },
          { label: 'Bình luận tương tác', value: contentStats?.totalComments ?? 0, icon: Activity },
        ].map((stat) => {
          const Icon = stat.icon;
          return (
            <AdminCard key={stat.label} className="p-4 flex items-center gap-3.5">
              <div
                aria-hidden="true"
                className="w-10 h-10 rounded-xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0"
              >
                <Icon className="w-5 h-5" />
              </div>
              <div>
                <p className="text-lg font-extrabold text-sf-on-surface tabular-nums">
                  {stat.value.toLocaleString('vi-VN')}
                </p>
                <p className="text-xs text-sf-on-surface-variant">{stat.label}</p>
              </div>
            </AdminCard>
          );
        })}
      </div>

      {/* 6. Activity Chart + Recent Activities */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <AdminCard className="lg:col-span-2 p-5 sm:p-6">
          <div className="flex flex-wrap items-center justify-between gap-3 mb-5">
            <SectionTitle
              title={`Tương tác ${days} ngày gần nhất`}
              subtitle={`Tổng ${chartTotal.toLocaleString('vi-VN')} lượt tương tác trên toàn hệ thống`}
            />
            <div role="group" aria-label="Chọn khoảng thời gian biểu đồ" className="flex items-center gap-1.5">
              {([7, 14, 30] as const).map((d) => (
                <button
                  key={d}
                  type="button"
                  aria-pressed={days === d}
                  disabled={chartLoading}
                  onClick={() => handleChangeDays(d)}
                  className={`px-3 py-1.5 min-h-[32px] rounded-full text-xs font-bold transition border disabled:opacity-60 ${
                    days === d
                      ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary'
                      : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant'
                  }`}
                >
                  {d} ngày
                </button>
              ))}
            </div>
          </div>

          <div
            role="region"
            aria-label={`Biểu đồ xu hướng tương tác ${days} ngày gần nhất, tổng cộng ${chartTotal} lượt`}
            className="h-72 w-full"
          >
            {chartLoading ? (
              <div className="h-full w-full rounded-2xl bg-sf-surface-variant/60 animate-pulse motion-reduce:animate-none flex items-center justify-center text-xs text-sf-on-surface-variant">
                Đang cập nhật biểu đồ...
              </div>
            ) : chartData.length === 0 ? (
              <div className="h-full w-full rounded-2xl border border-dashed border-sf-outline-variant flex items-center justify-center text-xs text-sf-on-surface-variant">
                Chưa có dữ liệu tương tác trong {days} ngày gần nhất.
              </div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={chartData} margin={{ top: 10, right: 16, left: -12, bottom: 0 }}>
                  <defs>
                    <linearGradient id="sfoodDynamicFill" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor={activePrimary} stopOpacity={0.28} />
                      <stop offset="95%" stopColor={activePrimary} stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke={gridColor} />
                  <XAxis
                    dataKey="day"
                    interval="preserveStartEnd"
                    minTickGap={24}
                    tick={{ fontSize: 12, fill: axisColor }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <YAxis
                    tick={{ fontSize: 12, fill: axisColor }}
                    axisLine={false}
                    tickLine={false}
                    allowDecimals={false}
                  />
                  <Tooltip
                    contentStyle={{
                      borderRadius: '14px',
                      border: `1px solid ${gridColor}`,
                      backgroundColor: isDark ? preset.dark.surface : '#FFFFFF',
                      color: isDark ? '#FFFFFF' : '#161816',
                      fontSize: '12px',
                    }}
                  />
                  <Area
                    type="monotone"
                    dataKey="value"
                    name="Lượt tương tác"
                    stroke={activePrimary}
                    strokeWidth={2.5}
                    fillOpacity={1}
                    fill="url(#sfoodDynamicFill)"
                    isAnimationActive={!prefersReducedMotion}
                  />
                </AreaChart>
              </ResponsiveContainer>
            )}
          </div>

          {/* Accessible tabular alternative for screen readers & keyboard inspection */}
          {chartData.length > 0 && (
            <details className="mt-3 text-xs text-sf-on-surface-variant">
              <summary className="cursor-pointer font-semibold hover:text-sf-on-surface select-none">
                Xem số liệu biểu đồ dạng bảng ({chartData.length} ngày)
              </summary>
              <div className="mt-2 overflow-x-auto rounded-xl border border-sf-outline-variant/60">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="bg-sf-surface-variant/45 border-b border-sf-outline-variant/60">
                      <th className="py-2 px-3 font-bold">Ngày</th>
                      <th className="py-2 px-3 font-bold text-right">Lượt tương tác</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-sf-outline-variant/40 tabular-nums">
                    {chartData.map((row) => (
                      <tr key={row.day}>
                        <td className="py-1.5 px-3">{row.day}</td>
                        <td className="py-1.5 px-3 text-right font-semibold text-sf-on-surface">
                          {row.value.toLocaleString('vi-VN')}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </details>
          )}
        </AdminCard>

        <AdminCard className="p-5 sm:p-6 flex flex-col">
          <SectionTitle title="Hoạt động gần đây" />
          <div className="mt-4 flex-1">
            {activities.length === 0 ? (
              <p className="text-xs text-sf-on-surface-variant py-8 text-center">
                Chưa có nhật ký hoạt động nào.
              </p>
            ) : (
              <div className="space-y-3.5">
                {activities.map((item, idx) => (
                  <div
                    key={String(item.id || idx)}
                    className="flex items-start gap-3 pb-3 border-b border-sf-outline-variant/60 last:border-none last:pb-0"
                  >
                    <div
                      aria-hidden="true"
                      className="w-2 h-2 rounded-full bg-sf-primary mt-1.5 shrink-0"
                    />
                    <div className="min-w-0 flex-1">
                      <p className="text-xs font-bold text-sf-on-surface leading-snug">
                        {String(item.title || item.action || item.type || 'Hoạt động hệ thống')}
                      </p>
                      {Boolean(item.description) && (
                        <p className="text-xs text-sf-on-surface-variant mt-0.5 line-clamp-2">
                          {String(item.description)}
                        </p>
                      )}
                      <p className="text-[11px] text-sf-on-surface-variant mt-1 tabular-nums">
                        {formatDateTime(item.timestamp || item.createdAt)}
                      </p>
                    </div>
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

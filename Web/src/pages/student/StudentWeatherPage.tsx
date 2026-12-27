import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  CloudRain,
  CloudSun,
  Droplets,
  LocateFixed,
  MapPin,
  RefreshCw,
  Shuffle,
  Sparkles,
  Sun,
  Thermometer,
  Utensils,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useStudent } from '../../context/StudentContext';
import type { WeatherFoodSuggestionItem, WeatherRecommendationResponse } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { formatVnd } from '../../components/student/PlaceCard';

export const StudentWeatherPage: React.FC = () => {
  const { location, requestGpsLocation, gpsLoading, openAi } = useStudent();
  const { showSuccess, showError } = useToast();

  const [data, setData] = useState<WeatherRecommendationResponse | null>(null);
  const [items, setItems] = useState<WeatherFoodSuggestionItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async (lat = location.latitude, lng = location.longitude) => {
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.getWeatherRecommend(lat, lng, 12);
      setData(res);
      setItems(res?.suggestions || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load(location.latitude, location.longitude);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [location.latitude, location.longitude]);

  const handleShuffle = () => {
    setItems((prev) => {
      const copy = [...prev];
      for (let i = copy.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [copy[i], copy[j]] = [copy[j], copy[i]];
      }
      return copy;
    });
    showSuccess('Đã xáo trộn lại danh sách gợi ý!');
  };

  const handleGps = async () => {
    const loc = await requestGpsLocation();
    if (loc) {
      showSuccess('Đã cập nhật thời tiết theo vị trí GPS của bạn.');
      load(loc.latitude, loc.longitude);
    } else {
      showError('Không lấy được vị trí GPS từ trình duyệt.');
    }
  };

  const weather = data?.weather;
  const profile = data?.profile || 'NEUTRAL';
  const WeatherIcon =
    profile === 'COLD_OR_WET' ? CloudRain : profile === 'HOT' ? Sun : CloudSun;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface">
            Gợi ý món ngon theo thời tiết
          </h1>
          <p className="text-xs text-sf-on-surface-variant mt-0.5">
            Đề xuất món ăn phù hợp nhiệt độ và thời tiết thực tế quanh khu vực của bạn
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            disabled={gpsLoading}
            onClick={handleGps}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 disabled:opacity-50 transition"
          >
            <LocateFixed aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            {gpsLoading ? 'Đang định vị...' : 'Cập nhật GPS'}
          </button>
          <button
            type="button"
            onClick={() => load()}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
          >
            <RefreshCw aria-hidden="true" className="w-3.5 h-3.5" /> Làm mới
          </button>
        </div>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => load()} />}

      {loading ? (
        <LoadingSpinner label="Đang lấy dữ liệu thời tiết & chọn món phù hợp..." />
      ) : (
        <>
          {/* Weather Hero Card */}
          <div className="rounded-[28px] sf-gradient-btn text-white p-6 sm:p-7 flex flex-col sm:flex-row sm:items-center justify-between gap-5">
            <div className="flex items-center gap-4">
              <div className="w-16 h-16 rounded-2xl bg-white/15 backdrop-blur flex items-center justify-center shrink-0">
                <WeatherIcon aria-hidden="true" className="w-9 h-9" />
              </div>
              <div className="space-y-1">
                <p className="text-xs font-semibold text-white/85 flex items-center gap-1.5">
                  <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                  {weather?.cityName || location.label}
                </p>
                <div className="flex items-baseline gap-3">
                  <span className="text-4xl font-extrabold tabular-nums">
                    {weather ? `${Math.round(weather.temperature)}°C` : '--°C'}
                  </span>
                  <span className="text-sm font-semibold text-white/90 capitalize">
                    {weather?.description || weather?.condition || 'Thời tiết dễ chịu'}
                  </span>
                </div>
                <div className="flex flex-wrap items-center gap-3 text-xs text-white/85 pt-0.5 tabular-nums">
                  {weather?.humidity != null && (
                    <span className="inline-flex items-center gap-1">
                      <Droplets aria-hidden="true" className="w-3.5 h-3.5" /> Độ ẩm {weather.humidity}%
                    </span>
                  )}
                  <span className="inline-flex items-center gap-1">
                    <Thermometer aria-hidden="true" className="w-3.5 h-3.5" /> Chế độ: {profile}
                  </span>
                </div>
              </div>
            </div>

            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={handleShuffle}
                disabled={items.length < 2}
                className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-white text-sf-primary text-xs font-bold hover:opacity-95 disabled:opacity-50 transition"
              >
                <Shuffle aria-hidden="true" className="w-3.5 h-3.5" /> Xáo trộn gợi ý
              </button>
              <button
                type="button"
                onClick={() =>
                  openAi(
                    `Thời tiết hiện tại ${weather ? Math.round(weather.temperature) + '°C' : ''} (${
                      weather?.description || profile
                    }), gợi ý thêm món ngon sinh viên gần đây!`
                  )
                }
                className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-white/15 border border-white/30 text-white text-xs font-bold hover:bg-white/25 transition"
              >
                <Sparkles aria-hidden="true" className="w-3.5 h-3.5" /> Hỏi AI thêm
              </button>
            </div>
          </div>

          {data?.recommendationMessage && (
            <AdminCard className="p-4 flex items-center gap-3 bg-sf-soft/60">
              <Sparkles aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
              <p className="text-sm font-semibold text-sf-on-surface">
                {data.recommendationMessage}
              </p>
            </AdminCard>
          )}

          {/* Suggestions Grid */}
          {items.length === 0 ? (
            <EmptyState
              title="Chưa có món ăn gợi ý lúc này"
              subtitle="Hãy thử đổi vị trí trường đại học hoặc bấm Làm mới."
            />
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {items.map((item, idx) => (
                <Link
                  key={`${item.placeId}-${item.itemId || idx}`}
                  to={`/student/place/${item.placeId}`}
                  className="group rounded-[22px] bg-sf-surface border border-sf-card-border overflow-hidden hover:border-sf-primary/50 transition flex flex-col"
                >
                  <div className="h-40 bg-sf-surface-variant overflow-hidden relative">
                    {item.photoUrl ? (
                      <img
                        src={item.photoUrl}
                        alt={item.itemName || item.restaurantName}
                        loading="lazy"
                        className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
                      />
                    ) : (
                      <div className="w-full h-full flex items-center justify-center text-sf-on-surface-variant/40">
                        <Utensils aria-hidden="true" className="w-8 h-8" />
                      </div>
                    )}
                    {item.distanceKm != null && (
                      <span className="absolute top-2.5 right-2.5 px-2.5 py-0.5 rounded-full bg-sf-surface/90 text-sf-on-surface text-[11px] font-bold tabular-nums">
                        {item.distanceKm < 1
                          ? `${Math.round(item.distanceKm * 1000)}m`
                          : `${item.distanceKm.toFixed(1)}km`}
                      </span>
                    )}
                  </div>
                  <div className="p-4 flex-1 flex flex-col justify-between gap-2">
                    <div>
                      <h2 className="text-sm font-bold text-sf-on-surface group-hover:text-sf-primary transition line-clamp-1">
                        {item.itemName || item.restaurantName}
                      </h2>
                      <p className="text-xs text-sf-on-surface-variant line-clamp-1 mt-0.5">
                        {item.restaurantName}
                      </p>
                    </div>
                    <div className="flex items-center justify-between pt-1">
                      <span className="text-sm font-extrabold text-sf-primary tabular-nums">
                        {item.price ? formatVnd(item.price) : 'Xem thực đơn'}
                      </span>
                      <span className="text-xs font-bold text-sf-primary group-hover:underline">
                        Xem quán →
                      </span>
                    </div>
                  </div>
                </Link>
              ))}
            </div>
          )}
        </>
      )}
    </div>
  );
};

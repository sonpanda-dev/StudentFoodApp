import React, { useEffect, useId, useState } from 'react';
import { ImagePlus, Loader2, MapPin, Send, X } from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type { PlaceSuggestion } from '../../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  SectionTitle,
  StatusBadge,
  useToast,
} from '../../components/UiPrimitives';
import { MapAddressPicker } from '../../components/MapAddressPicker';
import { StudentGuestLoginCard } from '../../components/student/PlaceCard';

const PLACE_TYPES = [
  'Quán cơm',
  'Bún / Phở / Mì',
  'Bánh mì / Xôi',
  'Trà sữa / Cà phê',
  'Ăn vặt / Vỉa hè',
  'Đồ ăn nhanh',
  'Lẩu / Nướng',
  'Chay',
  'Tạp hóa / Siêu thị',
  'Khác',
];

const FEATURE_OPTIONS = [
  'Wi-Fi miễn phí',
  'Điều hòa',
  'Chỗ đậu xe rộng',
  'Thanh toán QR',
  'Ngồi học bài được',
  'Phù hợp đi nhóm',
  'Mở khuya sau 22h',
  'Có ưu đãi sinh viên',
];

export const StudentSuggestPlacePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { location } = useStudent();
  const { showSuccess, showError } = useToast();

  const [placeName, setPlaceName] = useState('');
  const [placeType, setPlaceType] = useState(PLACE_TYPES[0]);
  const [address, setAddress] = useState('');
  const [latitude, setLatitude] = useState<number | undefined>(location.latitude);
  const [longitude, setLongitude] = useState<number | undefined>(location.longitude);
  const [phone, setPhone] = useState('');
  const [website, setWebsite] = useState('');
  const [openingHours, setOpeningHours] = useState('07:00 - 22:00');
  const [priceRange, setPriceRange] = useState('20.000đ - 45.000đ');
  const [cuisine, setCuisine] = useState('');
  const [description, setDescription] = useState('');
  const [features, setFeatures] = useState<string[]>([]);
  const [images, setImages] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [formError, setFormError] = useState('');

  const [mySuggestions, setMySuggestions] = useState<PlaceSuggestion[]>([]);
  const [loadingMine, setLoadingMine] = useState(true);

  const nameId = useId();
  const typeId = useId();
  const phoneId = useId();
  const webId = useId();
  const hoursId = useId();
  const priceId = useId();
  const cuisineId = useId();
  const descId = useId();
  const uploadId = useId();

  const loadMine = async () => {
    if (!isAuthenticated) {
      setLoadingMine(false);
      return;
    }
    setLoadingMine(true);
    try {
      const res = await studentApi.getMySuggestions(0, 20);
      setMySuggestions(res?.content || []);
    } catch {
      // ignore
    } finally {
      setLoadingMine(false);
    }
  };

  useEffect(() => {
    loadMine();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []).slice(0, Math.max(0, 6 - images.length));
    if (!files.length) return;
    setUploading(true);
    try {
      for (const f of files) {
        const u = await studentApi.uploadMedia(f, 'suggestions');
        setImages((prev) => [...prev, u]);
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    if (!placeName.trim() || !address.trim()) {
      setFormError('Vui lòng nhập tên quán và địa chỉ đầy đủ.');
      return;
    }
    if (latitude == null || longitude == null) {
      setFormError('Vui lòng chọn tọa độ quán trên bản đồ.');
      return;
    }
    setSubmitting(true);
    try {
      await studentApi.suggestPlace({
        placeName: placeName.trim(),
        placeType,
        address: address.trim(),
        latitude,
        longitude,
        phone: phone.trim() || undefined,
        website: website.trim() || undefined,
        openingHours: openingHours.trim() || undefined,
        priceRange: priceRange.trim() || undefined,
        cuisine: cuisine.trim() || undefined,
        description: description.trim() || undefined,
        images,
        features,
      });
      setPlaceName('');
      setAddress('');
      setPhone('');
      setWebsite('');
      setCuisine('');
      setDescription('');
      setFeatures([]);
      setImages([]);
      showSuccess('Gửi đề xuất quán mới thành công! Bạn sẽ nhận +20 điểm thưởng khi được duyệt.');
      await loadMine();
    } catch (err) {
      const msg = extractErrorMessage(err);
      setFormError(msg);
      showError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  if (!isAuthenticated) {
    return (
      <StudentGuestLoginCard
        title="Đăng nhập để đề xuất quán ăn mới"
        description="Giới thiệu quán ngon bí mật quanh trường của bạn cho cộng đồng SFood và nhận ngay +20 điểm thưởng."
        redirect="/student/suggest-place"
      />
    );
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Đề xuất quán ăn mới"
        subtitle="Đóng góp địa điểm ngon - bổ - rẻ quanh trường của bạn để nhận +20 điểm thưởng khi được phê duyệt"
        onRefresh={loadMine}
      />

      <AdminCard className="p-5 sm:p-6">
        <form onSubmit={handleSubmit} className="space-y-5">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor={nameId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Tên quán ăn <span aria-hidden="true">*</span>
              </label>
              <input
                id={nameId}
                required
                value={placeName}
                onChange={(e) => setPlaceName(e.target.value)}
                placeholder="VD: Cơm tấm Cô Ba ngõ 1194 Láng"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
              />
            </div>
            <div>
              <label htmlFor={typeId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Loại hình quán
              </label>
              <select
                id={typeId}
                value={placeType}
                onChange={(e) => setPlaceType(e.target.value)}
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
              >
                {PLACE_TYPES.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <MapAddressPicker
            address={address}
            latitude={latitude}
            longitude={longitude}
            onChange={(next) => {
              setAddress(next.address);
              if (next.latitude != null) setLatitude(next.latitude);
              if (next.longitude != null) setLongitude(next.longitude);
            }}
          />

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label htmlFor={priceId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Khoảng giá
              </label>
              <input
                id={priceId}
                value={priceRange}
                onChange={(e) => setPriceRange(e.target.value)}
                placeholder="25.000đ - 45.000đ"
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
            <div>
              <label htmlFor={hoursId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Giờ mở cửa
              </label>
              <input
                id={hoursId}
                value={openingHours}
                onChange={(e) => setOpeningHours(e.target.value)}
                placeholder="07:00 - 22:00"
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
            <div>
              <label htmlFor={cuisineId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Món đặc trưng
              </label>
              <input
                id={cuisineId}
                value={cuisine}
                onChange={(e) => setCuisine(e.target.value)}
                placeholder="Cơm tấm, Bún đậu..."
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
            <div>
              <label htmlFor={phoneId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Số điện thoại quán
              </label>
              <input
                id={phoneId}
                type="tel"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor={webId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Fanpage / Website (tùy chọn)
              </label>
              <input
                id={webId}
                type="url"
                value={website}
                onChange={(e) => setWebsite(e.target.value)}
                placeholder="https://..."
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
            <div>
              <label htmlFor={descId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Giới thiệu ngắn về quán
              </label>
              <input
                id={descId}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="VD: Suất cơm đầy đặn, trà đá miễn phí..."
                className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
              />
            </div>
          </div>

          {/* Features */}
          <div className="space-y-2">
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Tiện ích nổi bật:
            </span>
            <div className="flex flex-wrap gap-2">
              {FEATURE_OPTIONS.map((f) => {
                const active = features.includes(f);
                return (
                  <button
                    key={f}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setFeatures((prev) =>
                        prev.includes(f) ? prev.filter((x) => x !== f) : [...prev, f]
                      )
                    }
                    className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-soft border border-sf-card-border text-sf-on-surface-variant'
                    }`}
                  >
                    {f}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Images */}
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold text-sf-on-surface-variant">
                Ảnh quán / Món ăn ({images.length}/6)
              </span>
              {images.length < 6 && (
                <label
                  htmlFor={uploadId}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer"
                >
                  {uploading ? (
                    <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
                  )}
                  Tải ảnh từ máy
                  <input
                    id={uploadId}
                    type="file"
                    accept="image/*"
                    multiple
                    disabled={uploading}
                    onChange={handleUpload}
                    className="sr-only"
                  />
                </label>
              )}
            </div>
            {images.length > 0 && (
              <div className="flex flex-wrap gap-2">
                {images.map((u, i) => (
                  <div key={i} className="relative">
                    <img
                      src={u}
                      alt={`Ảnh đề xuất ${i + 1}`}
                      className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant"
                    />
                    <button
                      type="button"
                      aria-label="Xóa ảnh"
                      onClick={() => setImages((prev) => prev.filter((_, idx) => idx !== i))}
                      className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-red-700 text-white flex items-center justify-center"
                    >
                      <X aria-hidden="true" className="w-3 h-3" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          {formError && <AdminErrorBanner message={formError} />}

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={submitting}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {submitting ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <Send aria-hidden="true" className="w-4 h-4" />
              )}
              {submitting ? 'Đang gửi đề xuất...' : 'Gửi đề xuất quán mới'}
            </button>
          </div>
        </form>
      </AdminCard>

      {/* My Suggestions History */}
      <AdminCard className="overflow-hidden">
        <div className="p-5 border-b border-sf-outline-variant/60">
          <SectionTitle title="Lịch sử quán bạn đã đề xuất" />
        </div>
        {loadingMine ? (
          <LoadingSpinner />
        ) : mySuggestions.length === 0 ? (
          <EmptyState title="Bạn chưa gửi đề xuất quán nào" />
        ) : (
          <div className="divide-y divide-sf-outline-variant/50">
            {mySuggestions.map((s) => (
              <div
                key={s.suggestionId || s.placeId}
                className="p-4 flex flex-wrap items-center justify-between gap-3"
              >
                <div className="flex items-start gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                    <MapPin aria-hidden="true" className="w-5 h-5" />
                  </div>
                  <div className="min-w-0">
                    <p className="text-sm font-bold text-sf-on-surface truncate">{s.placeName}</p>
                    <p className="text-xs text-sf-on-surface-variant truncate">{s.address || '—'}</p>
                    <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                      Gửi lúc: {formatDateTime(s.createdAt)}
                    </p>
                    {s.reviewNote && (
                      <p className="text-xs text-sf-primary font-medium mt-0.5">
                        Ghi chú duyệt: {s.reviewNote}
                      </p>
                    )}
                  </div>
                </div>
                <StatusBadge value={s.status} />
              </div>
            ))}
          </div>
        )}
      </AdminCard>
    </div>
  );
};

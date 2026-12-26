import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  ArrowUpRight,
  BadgeCheck,
  Camera,
  ChevronLeft,
  ChevronRight,
  Clock,
  Globe,
  ImagePlus,
  Images,
  Link2,
  Loader2,
  Megaphone,
  Plus,
  Save,
  Sparkles,
  Star,
  Store,
  Trash2,
  UtensilsCrossed,
  X,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { PlaceHighlight } from '../../types/owner';
import { MapAddressPicker } from '../../components/MapAddressPicker';
import {
  AdminCard,
  AdminErrorBanner,
  LoadingSpinner,
  PageHeader,
  SectionTitle,
  StudentSwitch,
} from '../../components/UiPrimitives';

const PLACE_TYPE_OPTIONS = [
  { value: 'RESTAURANT', label: 'Nhà hàng / Quán ăn' },
  { value: 'STREET_FOOD', label: 'Ăn vặt / Vỉa hè' },
  { value: 'CAFE', label: 'Cafe / Trà sữa' },
  { value: 'FAST_FOOD', label: 'Đồ ăn nhanh' },
  { value: 'BAKERY', label: 'Tiệm bánh' },
  { value: 'CANTEEN', label: 'Căng tin' },
];

const SPOT_TYPE_OPTIONS = [
  { value: 'FIXED_SHOP', label: 'Quán cố định', hint: 'Có mặt bằng cửa hàng rõ ràng' },
  { value: 'STREET_STALL', label: 'Quán vỉa hè', hint: 'Bán theo khung giờ trên vỉa hè / ngõ' },
  { value: 'MOBILE_CART', label: 'Xe đẩy lưu động', hint: 'Xe đẩy, gánh hàng quanh cổng trường' },
];

const TIME_SLOT_OPTIONS = [
  { value: 'MORNING', label: 'Buổi sáng' },
  { value: 'LUNCH', label: 'Buổi trưa' },
  { value: 'AFTERNOON', label: 'Buổi chiều' },
  { value: 'EVENING', label: 'Buổi tối' },
  { value: 'LATE_NIGHT', label: 'Ăn khuya' },
];

const LIVE_STATUS_OPTIONS = [
  { value: '', label: 'Theo giờ mở cửa', dot: 'bg-slate-400' },
  { value: 'SELLING_NOW', label: 'Đang mở bán', dot: 'bg-emerald-500' },
  { value: 'SOLD_OUT', label: 'Đã hết hàng', dot: 'bg-amber-500' },
  { value: 'CLOSED_TODAY', label: 'Hôm nay nghỉ', dot: 'bg-rose-500' },
];

const OPENING_HOURS_PRESETS = [
  '06:00 - 21:00',
  '07:00 - 22:00',
  '08:00 - 22:30',
  '10:00 - 22:00',
  '16:00 - 23:30',
  '00:00 - 23:59',
];

const COMMON_BEST_FOR_TAGS = [
  'Ăn sáng',
  'Ăn trưa',
  'Ăn tối',
  'Ăn khuya',
  'Tụ tập bạn bè',
  'Học bài / Deadline',
  'Hẹn hò',
  'Mang về',
  'Giá sinh viên',
];

const COMMON_AMENITIES = [
  'Wifi miễn phí',
  'Điều hòa',
  'Chỗ gửi xe miễn phí',
  'Thanh toán QR / Chuyển khoản',
  'Ổ cắm điện',
  'Mang về (Take-away)',
  'Bàn nhóm đông',
  'Phục vụ khuya',
];

function parseStringList(raw?: string | null): string[] {
  if (!raw) return [];
  const trimmed = raw.trim();
  if (!trimmed) return [];
  if (trimmed.startsWith('[')) {
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed)) return parsed.map(String).filter(Boolean);
    } catch {
      // fallback
    }
  }
  return trimmed
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);
}

function formatVnd(amount?: number | null): string {
  if (amount == null || Number.isNaN(amount)) return '';
  return `${Math.round(amount).toLocaleString('vi-VN')}đ`;
}

export const OwnerPlacePage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [saving, setSaving] = useState(false);
  const [uploadingTarget, setUploadingTarget] = useState<
    null | 'banner' | 'avatar' | 'highlight'
  >(null);
  const [uploadProgress, setUploadProgress] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Read-only / derived metadata
  const [placeId, setPlaceId] = useState('');
  const [ratingAverage, setRatingAverage] = useState<number>(0);
  const [reviewCount, setReviewCount] = useState<number>(0);
  const [verified, setVerified] = useState(false);
  const [autoPriceRange, setAutoPriceRange] = useState<{
    min: number | null;
    max: number | null;
    itemCount: number;
  }>({ min: null, max: null, itemCount: 0 });
  const [claimStatus, setClaimStatus] = useState('');

  // Facebook-style header media (Multi-photo Banner carousel + Centered Avatar)
  const [bannerPhotos, setBannerPhotos] = useState<string[]>([]);
  const [activeBannerIdx, setActiveBannerIdx] = useState(0);
  const [bannerHovered, setBannerHovered] = useState(false);
  const [avatarUrl, setAvatarUrl] = useState('');
  const [showBannerUrlInput, setShowBannerUrlInput] = useState(false);
  const [bannerUrlDraft, setBannerUrlDraft] = useState('');
  const [showAvatarUrlInput, setShowAvatarUrlInput] = useState(false);
  const [avatarUrlDraft, setAvatarUrlDraft] = useState('');

  // Core Place Detail fields
  const [name, setName] = useState('');
  const [type, setType] = useState('RESTAURANT');
  const [spotType, setSpotType] = useState('FIXED_SHOP');
  const [cuisine, setCuisine] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [website, setWebsite] = useState('');

  // Address & Map
  const [address, setAddress] = useState('');
  const [latitude, setLatitude] = useState<number | null>(null);
  const [longitude, setLongitude] = useState<number | null>(null);
  const [landmarkHint, setLandmarkHint] = useState('');

  // Schedule & Live status
  const [openingHours, setOpeningHours] = useState('');
  const [timeSlots, setTimeSlots] = useState<string[]>([]);
  const [liveStatus, setLiveStatus] = useState('');

  // Description, Student Note, Friendly switches, Tags & Amenities
  const [description, setDescription] = useState('');
  const [studentDiscountNote, setStudentDiscountNote] = useState('');
  const [groupFriendly, setGroupFriendly] = useState(false);
  const [studyFriendly, setStudyFriendly] = useState(false);
  const [bestForTags, setBestForTags] = useState<string[]>([]);
  const [customBestFor, setCustomBestFor] = useState('');
  const [amenities, setAmenities] = useState<string[]>([]);
  const [customAmenity, setCustomAmenity] = useState('');

  // Place Highlights (Tin nổi bật của quán)
  const [highlights, setHighlights] = useState<PlaceHighlight[]>([]);
  const [hlTitle, setHlTitle] = useState('');
  const [hlContent, setHlContent] = useState('');
  const [hlImageUrl, setHlImageUrl] = useState('');
  const [hlBusy, setHlBusy] = useState(false);

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const [place, ov] = await Promise.all([
        ownerApi.getOwnerPlace(),
        ownerApi.getDashboardOverview().catch(() => null),
      ]);

      setPlaceId(place.placeId);
      setRatingAverage(Number(place.ratingAverage ?? 0));
      setReviewCount(Number(place.reviewCount ?? 0));
      setVerified(Boolean(place.verified));
      setClaimStatus(ov?.claimStatus || '');

      const parsedPhotos = parseStringList(place.photos);
      const mergedBanners = Array.from(
        new Set(
          [place.coverUrl?.trim(), ...parsedPhotos.map((u) => u.trim())].filter(
            (u): u is string => Boolean(u)
          )
        )
      );
      setBannerPhotos(mergedBanners);
      setActiveBannerIdx(0);
      setAvatarUrl(place.avatarUrl || '');
      setName(place.name || '');
      setType(place.type || 'RESTAURANT');
      setSpotType(place.spotType || 'FIXED_SHOP');
      setCuisine(place.cuisine || place.categories || '');
      setPhoneNumber(place.phoneNumber || '');
      setWebsite(place.website || '');

      setAddress(place.address || '');
      setLatitude(place.latitude != null ? Number(place.latitude) : null);
      setLongitude(place.longitude != null ? Number(place.longitude) : null);
      setLandmarkHint(place.landmarkHint || '');

      setOpeningHours(place.openingHours || '');
      setTimeSlots(parseStringList(place.timeSlots).map((s) => s.toUpperCase()));
      setLiveStatus((place.liveStatus || '').toUpperCase());

      setDescription(place.description || '');
      setStudentDiscountNote(place.studentDiscountNote || '');
      setGroupFriendly(Boolean(place.groupFriendly));
      setStudyFriendly(Boolean(place.studyFriendly));
      setBestForTags(parseStringList(place.bestForTags));
      setAmenities(parseStringList(place.amenities));

      // Fetch menu (to auto-compute live price range) and highlights in parallel
      const [menuData, hlList] = await Promise.all([
        ownerApi.getMenu(place.placeId, false).catch(() => null),
        ownerApi.getHighlights(place.placeId).catch(() => []),
      ]);

      if (menuData) {
        const allItems = [
          ...(menuData.categories || []).flatMap((c) => c.items || []),
          ...(menuData.uncategorizedItems || []),
        ].filter((i) => typeof i.price === 'number' && i.price > 0);
        if (allItems.length > 0) {
          const prices = allItems.map((i) => i.price);
          setAutoPriceRange({
            min: Math.min(...prices),
            max: Math.max(...prices),
            itemCount: allItems.length,
          });
        } else {
          setAutoPriceRange({
            min: place.priceMin != null ? Number(place.priceMin) : null,
            max: place.priceMax != null ? Number(place.priceMax) : null,
            itemCount: 0,
          });
        }
      } else {
        setAutoPriceRange({
          min: place.priceMin != null ? Number(place.priceMin) : null,
          max: place.priceMax != null ? Number(place.priceMax) : null,
          itemCount: 0,
        });
      }

      setHighlights(hlList || []);
    } catch (err) {
      const msg = extractErrorMessage(err);
      if (msg.includes('404') || msg.includes('403') || msg.toLowerCase().includes('chưa')) {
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

  // Auto-slide banner carousel every 4s (mirrors mobile PlaceHeroBanner)
  useEffect(() => {
    if (bannerPhotos.length <= 1 || bannerHovered || showBannerUrlInput) return;
    const timer = window.setInterval(() => {
      setActiveBannerIdx((prev) => (prev + 1) % bannerPhotos.length);
    }, 4000);
    return () => window.clearInterval(timer);
  }, [bannerPhotos.length, bannerHovered, showBannerUrlInput]);

  useEffect(() => {
    if (bannerPhotos.length === 0) {
      setActiveBannerIdx(0);
    } else if (activeBannerIdx >= bannerPhotos.length) {
      setActiveBannerIdx(bannerPhotos.length - 1);
    }
  }, [bannerPhotos.length, activeBannerIdx]);

  const handleSave = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    if (!name.trim()) {
      setError('Tên quán ăn không được để trống.');
      return;
    }
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const cleanedBanners = bannerPhotos.map((u) => u.trim()).filter(Boolean);
      const res = await ownerApi.updateOwnerPlace({
        name: name.trim(),
        type,
        spotType,
        cuisine: cuisine.trim(),
        phoneNumber: phoneNumber.trim(),
        website: website.trim(),
        address: address.trim() || undefined,
        latitude: latitude != null && Number.isFinite(latitude) ? latitude : undefined,
        longitude: longitude != null && Number.isFinite(longitude) ? longitude : undefined,
        landmarkHint: landmarkHint.trim(),
        openingHours: openingHours.trim(),
        timeSlots: timeSlots.join(','),
        liveStatus,
        description: description.trim(),
        studentDiscountNote: studentDiscountNote.trim(),
        groupFriendly,
        studyFriendly,
        avatarUrl: avatarUrl.trim(),
        coverUrl: cleanedBanners[0] || '',
        photos: cleanedBanners,
        amenities,
        bestForTags,
      });
      if (res.data) {
        setLiveStatus((res.data.liveStatus || '').toUpperCase());
      }
      setSuccess('Đã lưu đầy đủ thông tin quán ăn! Thay đổi sẽ đồng bộ ngay trên app SFood.');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleUploadImage = async (
    e: React.ChangeEvent<HTMLInputElement>,
    target: 'banner' | 'avatar' | 'highlight'
  ) => {
    const fileList = e.target.files;
    if (!fileList || fileList.length === 0) return;
    const files = Array.from(fileList);
    setUploadingTarget(target);
    setUploadProgress('');
    setError('');
    try {
      if (target === 'banner') {
        const uploadedUrls: string[] = [];
        for (let i = 0; i < files.length; i += 1) {
          if (files.length > 1) {
            setUploadProgress(`${i + 1}/${files.length}`);
          }
          const url = await ownerApi.uploadImage(files[i], 'covers');
          uploadedUrls.push(url);
        }
        setBannerPhotos((prev) => {
          const next = Array.from(new Set([...prev, ...uploadedUrls]));
          setActiveBannerIdx(Math.max(0, next.length - uploadedUrls.length));
          return next;
        });
        setShowBannerUrlInput(false);
      } else if (target === 'avatar') {
        const url = await ownerApi.uploadImage(files[0], 'avatars');
        setAvatarUrl(url);
        setShowAvatarUrlInput(false);
      } else {
        const url = await ownerApi.uploadImage(files[0], 'highlights');
        setHlImageUrl(url);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setUploadingTarget(null);
      setUploadProgress('');
      e.target.value = '';
    }
  };

  const addBannerUrl = (rawUrl: string) => {
    const clean = rawUrl.trim();
    if (!clean) return;
    setBannerPhotos((prev) => {
      if (prev.includes(clean)) {
        setActiveBannerIdx(prev.indexOf(clean));
        return prev;
      }
      const next = [...prev, clean];
      setActiveBannerIdx(next.length - 1);
      return next;
    });
  };

  const removeBannerAt = (idx: number) => {
    setBannerPhotos((prev) => prev.filter((_, i) => i !== idx));
  };

  const moveBanner = (idx: number, delta: -1 | 1) => {
    const target = idx + delta;
    if (target < 0 || target >= bannerPhotos.length) return;
    setBannerPhotos((prev) => {
      const next = [...prev];
      const [item] = next.splice(idx, 1);
      next.splice(target, 0, item);
      return next;
    });
    setActiveBannerIdx(target);
  };

  const setBannerAsPrimary = (idx: number) => {
    if (idx <= 0 || idx >= bannerPhotos.length) return;
    setBannerPhotos((prev) => {
      const next = [...prev];
      const [item] = next.splice(idx, 1);
      next.unshift(item);
      return next;
    });
    setActiveBannerIdx(0);
  };

  const toggleItem = (list: string[], setList: React.Dispatch<React.SetStateAction<string[]>>, val: string) => {
    setList(list.includes(val) ? list.filter((i) => i !== val) : [...list, val]);
  };

  const addCustomBestFor = () => {
    const val = customBestFor.trim();
    if (!val) return;
    if (!bestForTags.includes(val)) setBestForTags((prev) => [...prev, val]);
    setCustomBestFor('');
  };

  const addCustomAmenity = () => {
    const val = customAmenity.trim();
    if (!val) return;
    if (!amenities.includes(val)) setAmenities((prev) => [...prev, val]);
    setCustomAmenity('');
  };

  const handleAddHighlight = async () => {
    if (!placeId) return;
    if (!hlTitle.trim()) {
      setError('Vui lòng nhập tiêu đề cho tin nổi bật.');
      return;
    }
    setHlBusy(true);
    setError('');
    try {
      const created = await ownerApi.createHighlight(placeId, {
        title: hlTitle.trim(),
        content: hlContent.trim() || undefined,
        coverImageUrl: hlImageUrl.trim() || undefined,
        sortOrder: highlights.length,
      });
      setHighlights((prev) => [created, ...prev]);
      setHlTitle('');
      setHlContent('');
      setHlImageUrl('');
      setSuccess('Đã đăng tin nổi bật mới lên trang chi tiết quán!');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setHlBusy(false);
    }
  };

  const handleDeleteHighlight = async (id: string) => {
    if (!window.confirm('Xóa tin nổi bật này khỏi trang quán?')) return;
    setHlBusy(true);
    setError('');
    try {
      await ownerApi.deleteHighlight(id);
      setHighlights((prev) => prev.filter((h) => (h.id || h.highlightId) !== id));
      setSuccess('Đã xóa tin nổi bật.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setHlBusy(false);
    }
  };

  const handleRequestDelete = async () => {
    const reason = window.prompt(
      'Nhập lý do gửi yêu cầu ngừng kinh doanh / xóa quán lên Quản trị viên:',
      'Quán tạm ngừng kinh doanh'
    );
    if (reason === null) return;
    try {
      await ownerApi.requestDeletePlace(reason);
      setClaimStatus('DELETE_PENDING');
      setSuccess('Đã gửi yêu cầu xóa quán lên Quản trị viên xét duyệt.');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleCancelDelete = async () => {
    try {
      await ownerApi.cancelDeletePlaceRequest();
      setClaimStatus('APPROVED');
      setSuccess('Đã hủy yêu cầu ngừng kinh doanh.');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thông tin quán..." />;

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <p className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</p>
        <p className="text-xs text-sf-on-surface-variant">
          Vui lòng nộp hồ sơ nhận quyền quán trước khi chỉnh sửa thông tin.
        </p>
        <Link
          to="/owner/claims"
          className="inline-flex px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
        >
          Đi tới Hồ sơ nhận quyền
        </Link>
      </AdminCard>
    );
  }

  const placeTypeLabel =
    PLACE_TYPE_OPTIONS.find((o) => o.value === type)?.label || 'Quán ăn';
  const spotTypeLabel =
    SPOT_TYPE_OPTIONS.find((o) => o.value === spotType)?.label || 'Quán cố định';
  const liveStatusObj = LIVE_STATUS_OPTIONS.find((o) => o.value === liveStatus);

  const priceRangeText =
    autoPriceRange.min != null && autoPriceRange.max != null
      ? autoPriceRange.min === autoPriceRange.max
        ? formatVnd(autoPriceRange.min)
        : `${formatVnd(autoPriceRange.min)} – ${formatVnd(autoPriceRange.max)}`
      : null;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Hồ sơ & Chi tiết quán ăn"
        subtitle="Chỉnh sửa đầy đủ thông tin hiển thị trên màn hình Chi tiết quán (Place Detail) của ứng dụng SFood"
        onRefresh={load}
        extra={
          <button
            type="button"
            onClick={() => handleSave()}
            disabled={saving}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-60 transition"
          >
            {saving ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Save className="w-3.5 h-3.5" />}
            {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
          </button>
        }
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}
      {success && (
        <div
          className="rounded-2xl px-4 py-3 text-xs font-semibold flex items-center justify-between gap-3"
          style={{
            backgroundColor: 'var(--sf-status-open-container)',
            color: 'var(--sf-status-open)',
          }}
        >
          <span>{success}</span>
          <button type="button" onClick={() => setSuccess('')} className="opacity-70 hover:opacity-100">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* ================================================================ */}
      {/* FACEBOOK-STYLE RESTAURANT PROFILE HEADER (Multi-photo Banner + Centered Avatar) */}
      {/* ================================================================ */}
      <AdminCard className="overflow-hidden">
        {/* Multi-photo Cover Banner Carousel */}
        <div
          className="relative h-52 sm:h-64 md:h-72 w-full overflow-hidden bg-sf-surface-variant group"
          onMouseEnter={() => setBannerHovered(true)}
          onMouseLeave={() => setBannerHovered(false)}
        >
          {bannerPhotos.length > 0 ? (
            <>
              <img
                src={bannerPhotos[Math.min(activeBannerIdx, bannerPhotos.length - 1)]}
                alt={`Ảnh banner ${activeBannerIdx + 1}`}
                className="w-full h-full object-cover transition-all duration-500"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/60 via-black/15 to-black/30 pointer-events-none" />

              {/* Left / Right carousel navigation arrows */}
              {bannerPhotos.length > 1 && (
                <>
                  <button
                    type="button"
                    onClick={() =>
                      setActiveBannerIdx((prev) => (prev - 1 + bannerPhotos.length) % bannerPhotos.length)
                    }
                    className="absolute left-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/50 hover:bg-black/75 text-white flex items-center justify-center backdrop-blur-sm transition z-10"
                    title="Ảnh banner trước"
                  >
                    <ChevronLeft className="w-5 h-5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setActiveBannerIdx((prev) => (prev + 1) % bannerPhotos.length)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/50 hover:bg-black/75 text-white flex items-center justify-center backdrop-blur-sm transition z-10"
                    title="Ảnh banner tiếp theo"
                  >
                    <ChevronRight className="w-5 h-5" />
                  </button>
                </>
              )}

              {/* Top-left slide counter pill */}
              <div className="absolute left-3 top-3 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-black/60 text-white text-[11px] font-bold backdrop-blur-sm z-10">
                <Images className="w-3.5 h-3.5" />
                <span>
                  Banner {Math.min(activeBannerIdx + 1, bannerPhotos.length)} / {bannerPhotos.length}
                </span>
                {activeBannerIdx === 0 && (
                  <span className="ml-1 px-1.5 py-0.2 rounded-full bg-sf-primary text-[10px]">
                    Ảnh chính
                  </span>
                )}
              </div>

              {/* Bottom-left slide dot indicators (keeps clear of centered overlapping avatar) */}
              {bannerPhotos.length > 1 && (
                <div className="absolute left-3.5 bottom-3 flex items-center gap-1.5 z-10">
                  {bannerPhotos.slice(0, 10).map((_, idx) => (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => setActiveBannerIdx(idx)}
                      className={`h-2 rounded-full transition-all ${
                        idx === activeBannerIdx
                          ? 'w-5 bg-white'
                          : 'w-2 bg-white/50 hover:bg-white/80'
                      }`}
                      title={`Xem ảnh banner ${idx + 1}`}
                    />
                  ))}
                </div>
              )}
            </>
          ) : (
            <div className="w-full h-full sf-hero-gradient flex flex-col items-center justify-center text-white/90 px-4 text-center pb-8">
              <Images className="w-8 h-8 mb-1.5 opacity-85" />
              <p className="text-xs sm:text-sm font-bold">Chưa có ảnh banner cho quán</p>
              <p className="text-[11px] text-white/80 mt-0.5 max-w-md">
                Bạn có thể thêm nhiều ảnh banner (mặt tiền, không gian, món đặc sắc) để trượt tự động trên trang chi tiết quán
              </p>
            </div>
          )}

          {/* Banner Action Controls (Top-right so it never collides with centered avatar) */}
          <div className="absolute right-3 top-3 flex flex-wrap items-center justify-end gap-1.5 z-10">
            <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-black/65 hover:bg-black/85 text-white text-xs font-semibold backdrop-blur-sm cursor-pointer transition">
              {uploadingTarget === 'banner' ? (
                <Loader2 className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Camera className="w-3.5 h-3.5" />
              )}
              {uploadingTarget === 'banner'
                ? `Đang tải ${uploadProgress}...`
                : 'Thêm ảnh banner'}
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadImage(e, 'banner')}
                className="hidden"
              />
            </label>
            <button
              type="button"
              onClick={() => {
                setBannerUrlDraft('');
                setShowBannerUrlInput((v) => !v);
                setShowAvatarUrlInput(false);
              }}
              className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-full bg-black/55 hover:bg-black/75 text-white text-xs font-semibold backdrop-blur-sm transition"
              title="Thêm ảnh banner bằng đường dẫn URL"
            >
              <Link2 className="w-3.5 h-3.5" />
              <span className="hidden sm:inline">Dán link</span>
            </button>
            {bannerPhotos.length > 0 && (
              <button
                type="button"
                onClick={() => removeBannerAt(activeBannerIdx)}
                className="p-1.5 rounded-full bg-black/55 hover:bg-rose-600 text-white backdrop-blur-sm transition"
                title="Xóa ảnh banner đang xem"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        </div>

        {/* Centered Overlapping Avatar + Identity */}
        <div className="px-5 sm:px-8 pb-6 text-center">
          {/* Avatar overlapping bottom center of Banner */}
          <div className="relative w-28 h-28 sm:w-32 sm:h-32 mx-auto -mt-14 sm:-mt-16 z-10">
            <div className="w-full h-full rounded-full border-4 border-sf-surface bg-sf-soft shadow-md overflow-hidden flex items-center justify-center">
              {avatarUrl ? (
                <img
                  src={avatarUrl}
                  alt="Ảnh đại diện quán"
                  className="w-full h-full object-cover"
                />
              ) : (
                <Store className="w-11 h-11 text-sf-primary" />
              )}
            </div>

            {/* Camera Upload Button on Avatar */}
            <label
              title="Tải ảnh đại diện / logo quán"
              className="absolute right-0.5 bottom-0.5 w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary border-2 border-sf-surface shadow flex items-center justify-center cursor-pointer hover:opacity-90 transition"
            >
              {uploadingTarget === 'avatar' ? (
                <Loader2 className="w-4 h-4 animate-spin" />
              ) : (
                <Camera className="w-4 h-4" />
              )}
              <input
                type="file"
                accept="image/*"
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadImage(e, 'avatar')}
                className="hidden"
              />
            </label>
          </div>

          {/* Quick Avatar URL / Remove micro-actions */}
          <div className="flex items-center justify-center gap-3 mt-2">
            <button
              type="button"
              onClick={() => {
                setAvatarUrlDraft(avatarUrl);
                setShowAvatarUrlInput((v) => !v);
                setShowBannerUrlInput(false);
              }}
              className="text-[11px] font-semibold text-sf-primary hover:underline inline-flex items-center gap-1"
            >
              <Link2 className="w-3 h-3" /> Dán link ảnh đại diện
            </button>
            {avatarUrl && (
              <button
                type="button"
                onClick={() => setAvatarUrl('')}
                className="text-[11px] font-semibold text-sf-on-surface-variant hover:text-rose-500 transition"
              >
                Gỡ ảnh đại diện
              </button>
            )}
          </div>

          {/* Optional Inline URL Editors */}
          {showBannerUrlInput && (
            <div className="mt-3 max-w-lg mx-auto flex gap-2 p-2.5 rounded-2xl bg-sf-surface-variant/60 border border-sf-outline-variant">
              <input
                value={bannerUrlDraft}
                onChange={(e) => setBannerUrlDraft(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addBannerUrl(bannerUrlDraft);
                    setBannerUrlDraft('');
                  }
                }}
                placeholder="Dán đường dẫn ảnh banner muốn thêm (https://...)"
                className="flex-1 px-3 py-1.5 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <button
                type="button"
                onClick={() => {
                  addBannerUrl(bannerUrlDraft);
                  setBannerUrlDraft('');
                }}
                className="inline-flex items-center gap-1 px-3.5 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                <Plus className="w-3.5 h-3.5" /> Thêm
              </button>
              <button
                type="button"
                onClick={() => setShowBannerUrlInput(false)}
                className="p-1.5 text-sf-on-surface-variant"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          )}

          {showAvatarUrlInput && (
            <div className="mt-3 max-w-lg mx-auto flex gap-2 p-2.5 rounded-2xl bg-sf-surface-variant/60 border border-sf-outline-variant">
              <input
                value={avatarUrlDraft}
                onChange={(e) => setAvatarUrlDraft(e.target.value)}
                placeholder="Dán đường dẫn ảnh đại diện / logo (https://...)"
                className="flex-1 px-3 py-1.5 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <button
                type="button"
                onClick={() => {
                  setAvatarUrl(avatarUrlDraft.trim());
                  setShowAvatarUrlInput(false);
                }}
                className="px-3.5 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
              >
                Áp dụng
              </button>
              <button
                type="button"
                onClick={() => setShowAvatarUrlInput(false)}
                className="p-1.5 text-sf-on-surface-variant"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          )}

          {/* Centered Name & Badges */}
          <div className="mt-3 flex flex-wrap items-center justify-center gap-2">
            <h2 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface">
              {name || 'Tên quán ăn'}
            </h2>
            {verified && (
              <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-primary text-[11px] font-bold">
                <BadgeCheck className="w-3.5 h-3.5" /> Đã xác minh
              </span>
            )}
          </div>

          <p className="text-xs text-sf-on-surface-variant mt-1">
            {placeTypeLabel} • {spotTypeLabel}
            {cuisine ? ` • ${cuisine}` : ''}
          </p>

          {/* Auto-computed summary pills (Rating + Menu Price Range + Live Status) */}
          <div className="mt-4 flex flex-wrap items-center justify-center gap-2">
            <span className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-surface-variant text-xs font-bold text-sf-on-surface">
              <Star className="w-3.5 h-3.5 fill-amber-400 text-amber-400" />
              {ratingAverage.toFixed(1)}
              <span className="font-medium text-sf-on-surface-variant">
                ({reviewCount} đánh giá)
              </span>
            </span>

            <Link
              to="/owner/menu"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
              title="Khoảng giá tự động tính từ thực đơn món ăn"
            >
              <UtensilsCrossed className="w-3.5 h-3.5" />
              {priceRangeText ? (
                <span>
                  {priceRangeText}{' '}
                  <span className="font-normal opacity-80">
                    (tự tính từ {autoPriceRange.itemCount > 0 ? `${autoPriceRange.itemCount} món` : 'thực đơn'})
                  </span>
                </span>
              ) : (
                <span>Chưa có giá món — Thêm thực đơn</span>
              )}
              <ArrowUpRight className="w-3.5 h-3.5" />
            </Link>

            {liveStatus && liveStatusObj && (
              <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-bold text-sf-on-surface">
                <span className={`w-2 h-2 rounded-full ${liveStatusObj.dot}`} />
                {liveStatusObj.label}
              </span>
            )}
          </div>
        </div>

        {/* Multi-photo Banner Filmstrip Manager (integrated directly into Header Card) */}
        <div className="px-5 sm:px-6 py-4 border-t border-sf-outline-variant/70 bg-sf-surface-variant/30 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-sf-on-surface">
                Danh sách ảnh Banner quán ({bannerPhotos.length} ảnh)
              </p>
              <p className="text-[11px] text-sf-on-surface-variant">
                Tất cả ảnh dưới đây sẽ chạy slide trên banner đầu trang Chi tiết quán. Ảnh #1 là ảnh bìa chính.
              </p>
            </div>
            <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 transition">
              {uploadingTarget === 'banner' ? (
                <Loader2 className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus className="w-3.5 h-3.5" />
              )}
              {uploadingTarget === 'banner'
                ? `Đang tải ${uploadProgress}...`
                : 'Chọn nhiều ảnh'}
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadImage(e, 'banner')}
                className="hidden"
              />
            </label>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-3">
            {bannerPhotos.map((url, idx) => {
              const isSelected = idx === activeBannerIdx;
              return (
                <div
                  key={`${url}-${idx}`}
                  className={`relative rounded-2xl overflow-hidden border bg-sf-surface transition ${
                    isSelected
                      ? 'border-sf-primary ring-2 ring-sf-primary/30'
                      : 'border-sf-outline-variant hover:border-sf-primary/60'
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => setActiveBannerIdx(idx)}
                    className="block w-full aspect-[16/10] overflow-hidden bg-sf-surface-variant"
                  >
                    <img src={url} alt={`Banner ${idx + 1}`} className="w-full h-full object-cover" />
                  </button>

                  {/* Order badge */}
                  <span
                    className={`absolute left-2 top-2 px-2 py-0.5 rounded-full text-[10px] font-bold ${
                      idx === 0
                        ? 'bg-sf-primary text-white'
                        : 'bg-black/65 text-white backdrop-blur-sm'
                    }`}
                  >
                    {idx === 0 ? '#1 Bìa chính' : `#${idx + 1}`}
                  </span>

                  {/* Remove button */}
                  <button
                    type="button"
                    onClick={() => removeBannerAt(idx)}
                    className="absolute right-2 top-2 p-1 rounded-full bg-black/60 text-white hover:bg-rose-600 transition"
                    title="Xóa ảnh banner này"
                  >
                    <X className="w-3 h-3" />
                  </button>

                  {/* Reorder & quick actions */}
                  <div className="flex items-center justify-between gap-1 p-1.5 border-t border-sf-outline-variant/60">
                    <div className="flex items-center gap-0.5">
                      <button
                        type="button"
                        disabled={idx === 0}
                        onClick={() => moveBanner(idx, -1)}
                        className="p-1 rounded-lg bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-primary disabled:opacity-30 transition"
                        title="Di chuyển sang trái"
                      >
                        <ArrowLeft className="w-3 h-3" />
                      </button>
                      <button
                        type="button"
                        disabled={idx === bannerPhotos.length - 1}
                        onClick={() => moveBanner(idx, 1)}
                        className="p-1 rounded-lg bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-primary disabled:opacity-30 transition"
                        title="Di chuyển sang phải"
                      >
                        <ArrowRight className="w-3 h-3" />
                      </button>
                    </div>
                    {idx > 0 ? (
                      <button
                        type="button"
                        onClick={() => setBannerAsPrimary(idx)}
                        className="px-2 py-0.5 rounded-lg bg-sf-surface-variant hover:bg-sf-primary-container hover:text-sf-primary text-[10px] font-bold text-sf-on-surface-variant transition"
                        title="Đưa lên đầu làm ảnh bìa chính"
                      >
                        Đặt #1
                      </button>
                    ) : (
                      <button
                        type="button"
                        onClick={() => setAvatarUrl(url)}
                        className="px-2 py-0.5 rounded-lg bg-sf-surface-variant hover:bg-sf-primary-container hover:text-sf-primary text-[10px] font-bold text-sf-on-surface-variant transition"
                        title="Dùng ảnh này làm ảnh đại diện"
                      >
                        Làm avatar
                      </button>
                    )}
                  </div>
                </div>
              );
            })}

            {/* Add More Tile */}
            <label className="flex flex-col items-center justify-center gap-1.5 rounded-2xl border-2 border-dashed border-sf-outline-variant hover:border-sf-primary bg-sf-surface/60 hover:bg-sf-soft/40 min-h-[112px] cursor-pointer text-sf-on-surface-variant hover:text-sf-primary transition p-3 text-center">
              {uploadingTarget === 'banner' ? (
                <Loader2 className="w-5 h-5 animate-spin text-sf-primary" />
              ) : (
                <Plus className="w-5 h-5" />
              )}
              <span className="text-[11px] font-bold">
                {uploadingTarget === 'banner' ? `Đang tải ${uploadProgress}...` : 'Thêm ảnh banner'}
              </span>
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadImage(e, 'banner')}
                className="hidden"
              />
            </label>
          </div>
        </div>
      </AdminCard>

      {/* ================================================================ */}
      {/* MAIN EDITABLE FORM (Full Place Detail Parity)                    */}
      {/* ================================================================ */}
      <form onSubmit={handleSave} className="space-y-5">
        {/* SECTION 1: Basic Info & Classification */}
        <AdminCard className="p-6 space-y-5">
          <SectionTitle
            title="Thông tin cơ bản & Phân loại"
            subtitle="Hiển thị ngay phần đầu màn hình Chi tiết quán trên ứng dụng SFood"
          />

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Tên quán ăn *
              </label>
              <input
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="VD: Xôi Mặn Cô Hương"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Danh mục chính (Loại hình quán)
              </label>
              <select
                value={type}
                onChange={(e) => setType(e.target.value)}
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              >
                {PLACE_TYPE_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Món đặc trưng / Ẩm thực
              </label>
              <input
                value={cuisine}
                onChange={(e) => setCuisine(e.target.value)}
                placeholder="VD: Cơm sinh viên, Bún bò Huế, Trà sữa, Xôi mặn..."
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Số điện thoại hotline
              </label>
              <input
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>

            <div className="md:col-span-2">
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Website / Fanpage Facebook / TikTok
              </label>
              <div className="relative">
                <Globe className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  value={website}
                  onChange={(e) => setWebsite(e.target.value)}
                  placeholder="https://facebook.com/tenquancuaban"
                  className="w-full pl-10 pr-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
            </div>
          </div>

          {/* Spot Type selector */}
          <div className="space-y-2">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Mô hình địa điểm (Spot Type)
            </label>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
              {SPOT_TYPE_OPTIONS.map((opt) => {
                const active = spotType === opt.value;
                return (
                  <button
                    key={opt.value}
                    type="button"
                    onClick={() => setSpotType(opt.value)}
                    className={`text-left p-3 rounded-2xl border transition ${
                      active
                        ? 'bg-sf-primary-container border-sf-primary text-sf-on-primary-container'
                        : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface hover:bg-sf-surface-variant'
                    }`}
                  >
                    <p className="text-xs font-bold">{opt.label}</p>
                    <p className="text-[11px] opacity-80 mt-0.5">{opt.hint}</p>
                  </button>
                );
              })}
            </div>
          </div>
        </AdminCard>

        {/* SECTION 2: Address & Interactive Map Picker */}
        <AdminCard className="p-6 space-y-4">
          <SectionTitle
            title="Địa chỉ & Chọn vị trí trên bản đồ"
            subtitle="Tìm kiếm, lấy GPS hoặc nhấn trực tiếp lên bản đồ để ghim chính xác vị trí quán cho sinh viên dẫn đường"
          />

          <MapAddressPicker
            address={address}
            latitude={latitude}
            longitude={longitude}
            onChange={(next) => {
              setAddress(next.address);
              if (next.latitude !== undefined) setLatitude(next.latitude);
              if (next.longitude !== undefined) setLongitude(next.longitude);
            }}
          />

          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
              Mốc chỉ đường dễ tìm (Landmark Hint)
            </label>
            <input
              value={landmarkHint}
              onChange={(e) => setLandmarkHint(e.target.value)}
              placeholder="VD: Trước cổng phụ ĐH Giao thông Vận tải, cạnh cây ATM BIDV..."
              className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
            <p className="text-[11px] text-sf-on-surface-variant mt-1">
              Rất hữu ích cho quán trong ngõ, quán vỉa hè hoặc xe đẩy để sinh viên tìm thấy ngay.
            </p>
          </div>
        </AdminCard>

        {/* SECTION 3: Opening Hours, Time Slots & Live Status */}
        <AdminCard className="p-6 space-y-5">
          <SectionTitle
            title="Giờ mở cửa & Trạng thái bán hàng"
            subtitle="Giúp sinh viên biết chính xác quán đang mở hay sắp hết hàng hôm nay"
          />

          <div className="space-y-2.5">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Giờ mở cửa (định dạng HH:mm - HH:mm)
            </label>
            <div className="relative max-w-md">
              <Clock className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
              <input
                value={openingHours}
                onChange={(e) => setOpeningHours(e.target.value)}
                placeholder="07:00 - 22:00"
                className="w-full pl-10 pr-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div className="flex flex-wrap gap-1.5">
              {OPENING_HOURS_PRESETS.map((preset) => (
                <button
                  key={preset}
                  type="button"
                  onClick={() => setOpeningHours(preset)}
                  className={`px-3 py-1 rounded-full text-[11px] border transition ${
                    openingHours === preset
                      ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                      : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                  }`}
                >
                  {preset === '00:00 - 23:59' ? 'Mở cả ngày (24/7)' : preset}
                </button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Khung giờ phục vụ (Time Slots)
            </label>
            <div className="flex flex-wrap gap-2">
              {TIME_SLOT_OPTIONS.map((slot) => {
                const selected = timeSlots.includes(slot.value);
                return (
                  <button
                    key={slot.value}
                    type="button"
                    onClick={() => toggleItem(timeSlots, setTimeSlots, slot.value)}
                    className={`px-3.5 py-1.5 rounded-full text-xs border transition ${
                      selected
                        ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                        : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                    }`}
                  >
                    {selected ? '✓ ' : '+ '}
                    {slot.label}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="space-y-2">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Trạng thái bán trực tiếp (Live Status — hiển thị nổi bật trong 4 giờ tới)
            </label>
            <div className="flex flex-wrap gap-2">
              {LIVE_STATUS_OPTIONS.map((opt) => {
                const selected = liveStatus === opt.value;
                return (
                  <button
                    key={opt.value || 'auto'}
                    type="button"
                    onClick={() => setLiveStatus(opt.value)}
                    className={`inline-flex items-center gap-2 px-3.5 py-2 rounded-full text-xs border transition ${
                      selected
                        ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                        : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                    }`}
                  >
                    <span className={`w-2 h-2 rounded-full ${opt.dot}`} />
                    {opt.label}
                  </button>
                );
              })}
            </div>
          </div>
        </AdminCard>

        {/* SECTION 4: Description, Student Discount Note, Friendly Toggles, Best-for & Amenities */}
        <AdminCard className="p-6 space-y-5">
          <SectionTitle
            title="Mô tả, Ưu đãi sinh viên & Tiện ích"
            subtitle="Các thông tin này giúp sinh viên chọn quán nhanh hơn trên màn hình Chi tiết quán"
          />

          <div className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Giới thiệu quán ăn
              </label>
              <textarea
                rows={3}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Giới thiệu hương vị đặc trưng, không gian quán, nguyên liệu tươi ngon..."
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Ghi chú ưu đãi dành riêng cho sinh viên
              </label>
              <div className="relative">
                <Sparkles className="w-4 h-4 text-sf-primary absolute left-3.5 top-3 pointer-events-none" />
                <input
                  value={studentDiscountNote}
                  onChange={(e) => setStudentDiscountNote(e.target.value)}
                  placeholder="VD: Mang thẻ sinh viên giảm 10%, miễn phí trà đá & thêm cơm..."
                  className="w-full pl-10 pr-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
            </div>

            {/* Group Friendly & Study Friendly switches */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div className="flex items-center justify-between gap-3 p-3.5 rounded-2xl bg-sf-surface-variant/45 border border-sf-outline-variant/70">
                <div>
                  <p className="text-xs font-bold text-sf-on-surface">Phù hợp đi nhóm đông</p>
                  <p className="text-[11px] text-sf-on-surface-variant mt-0.5">
                    Có bàn rộng cho nhóm bạn, CLB tụ tập
                  </p>
                </div>
                <StudentSwitch
                  checked={groupFriendly}
                  onChange={() => setGroupFriendly((v) => !v)}
                />
              </div>

              <div className="flex items-center justify-between gap-3 p-3.5 rounded-2xl bg-sf-surface-variant/45 border border-sf-outline-variant/70">
                <div>
                  <p className="text-xs font-bold text-sf-on-surface">Phù hợp học bài / Deadline</p>
                  <p className="text-[11px] text-sf-on-surface-variant mt-0.5">
                    Không gian yên tĩnh, có wifi & ổ điện
                  </p>
                </div>
                <StudentSwitch
                  checked={studyFriendly}
                  onChange={() => setStudyFriendly((v) => !v)}
                />
              </div>
            </div>
          </div>

          {/* Best For Tags */}
          <div className="space-y-2.5 pt-2 border-t border-sf-outline-variant/60">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Quán phù hợp nhất cho (Best For Tags)
            </label>
            <div className="flex flex-wrap gap-2">
              {Array.from(new Set([...COMMON_BEST_FOR_TAGS, ...bestForTags])).map((tag) => {
                const selected = bestForTags.includes(tag);
                return (
                  <button
                    key={tag}
                    type="button"
                    onClick={() => toggleItem(bestForTags, setBestForTags, tag)}
                    className={`px-3.5 py-1.5 rounded-full text-xs border transition ${
                      selected
                        ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                        : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                    }`}
                  >
                    {selected ? '✓ ' : '+ '}
                    {tag}
                  </button>
                );
              })}
            </div>
            <div className="flex gap-2 max-w-md">
              <input
                value={customBestFor}
                onChange={(e) => setCustomBestFor(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addCustomBestFor();
                  }
                }}
                placeholder="Thêm nhãn phù hợp khác..."
                className="flex-1 px-3.5 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <button
                type="button"
                onClick={addCustomBestFor}
                className="px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90"
              >
                Thêm
              </button>
            </div>
          </div>

          {/* Amenities */}
          <div className="space-y-2.5 pt-2 border-t border-sf-outline-variant/60">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Tiện ích tại quán (Amenities)
            </label>
            <div className="flex flex-wrap gap-2">
              {Array.from(new Set([...COMMON_AMENITIES, ...amenities])).map((item) => {
                const selected = amenities.includes(item);
                return (
                  <button
                    key={item}
                    type="button"
                    onClick={() => toggleItem(amenities, setAmenities, item)}
                    className={`px-3.5 py-1.5 rounded-full text-xs border transition ${
                      selected
                        ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                        : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                    }`}
                  >
                    {selected ? '✓ ' : '+ '}
                    {item}
                  </button>
                );
              })}
            </div>
            <div className="flex gap-2 max-w-md">
              <input
                value={customAmenity}
                onChange={(e) => setCustomAmenity(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addCustomAmenity();
                  }
                }}
                placeholder="Thêm tiện ích khác..."
                className="flex-1 px-3.5 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <button
                type="button"
                onClick={addCustomAmenity}
                className="px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90"
              >
                Thêm
              </button>
            </div>
          </div>
        </AdminCard>

        {/* Save Submit Button */}
        <div className="flex justify-end">
          <button
            type="submit"
            disabled={saving}
            className="inline-flex items-center gap-2 px-7 py-3 rounded-full sf-gradient-btn text-white text-sm font-bold transition disabled:opacity-60"
          >
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
            {saving ? 'Đang lưu thông tin...' : 'Lưu toàn bộ thông tin quán'}
          </button>
        </div>
      </form>

      {/* ================================================================ */}
      {/* SECTION 6: PLACE HIGHLIGHTS (Tin nổi bật của quán trên Place Detail) */}
      {/* ================================================================ */}
      <AdminCard className="p-6 space-y-5">
        <SectionTitle
          title="Tin nổi bật của quán (Place Highlights)"
          subtitle="Đăng thông báo món mới, giờ vàng, lịch nghỉ lễ... hiển thị nổi bật trên màn hình Chi tiết quán"
        />

        {/* Create new highlight inline panel */}
        <div className="p-4 rounded-2xl bg-sf-surface-variant/45 border border-sf-outline-variant/80 space-y-3">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Tiêu đề tin nổi bật *
              </label>
              <input
                value={hlTitle}
                onChange={(e) => setHlTitle(e.target.value)}
                placeholder="VD: Ra mắt Combo Trưa Sinh Viên chỉ 29K!"
                className="w-full px-3.5 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Ảnh minh họa (tùy chọn)
              </label>
              <div className="flex gap-2">
                <input
                  value={hlImageUrl}
                  onChange={(e) => setHlImageUrl(e.target.value)}
                  placeholder="URL ảnh hoặc bấm tải lên..."
                  className="flex-1 px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
                <label className="inline-flex items-center gap-1 px-3 py-2 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold cursor-pointer shrink-0 hover:opacity-90">
                  {uploadingTarget === 'highlight' ? (
                    <Loader2 className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <ImagePlus className="w-3.5 h-3.5" />
                  )}
                  Tải ảnh
                  <input
                    type="file"
                    accept="image/*"
                    disabled={uploadingTarget !== null}
                    onChange={(e) => handleUploadImage(e, 'highlight')}
                    className="hidden"
                  />
                </label>
              </div>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
              Nội dung chi tiết
            </label>
            <textarea
              rows={2}
              value={hlContent}
              onChange={(e) => setHlContent(e.target.value)}
              placeholder="Mô tả chi tiết chương trình, món mới hoặc thông báo tới khách hàng..."
              className="w-full px-3.5 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
          </div>

          <div className="flex justify-end">
            <button
              type="button"
              disabled={hlBusy || !hlTitle.trim()}
              onClick={handleAddHighlight}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50 hover:opacity-90 transition"
            >
              {hlBusy ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Megaphone className="w-3.5 h-3.5" />}
              Đăng tin nổi bật
            </button>
          </div>
        </div>

        {/* Highlights list */}
        {highlights.length === 0 ? (
          <p className="text-xs text-sf-on-surface-variant text-center py-4">
            Chưa có tin nổi bật nào. Hãy đăng thông báo đầu tiên để thu hút sinh viên!
          </p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
            {highlights.map((hl) => {
              const hid = hl.id || hl.highlightId || '';
              const img = hl.coverImageUrl || hl.imageUrl;
              return (
                <div
                  key={hid}
                  className="flex gap-3 p-3.5 rounded-2xl border border-sf-outline-variant bg-sf-surface items-start"
                >
                  {img ? (
                    <img
                      src={img}
                      alt={hl.title}
                      className="w-16 h-16 rounded-xl object-cover shrink-0 border border-sf-outline-variant/60"
                    />
                  ) : (
                    <div className="w-12 h-12 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                      <Megaphone className="w-5 h-5" />
                    </div>
                  )}
                  <div className="min-w-0 flex-1">
                    <p className="text-xs font-bold text-sf-on-surface line-clamp-1">{hl.title}</p>
                    {hl.content && (
                      <p className="text-[11px] text-sf-on-surface-variant mt-1 line-clamp-2">
                        {hl.content}
                      </p>
                    )}
                  </div>
                  <button
                    type="button"
                    disabled={hlBusy}
                    onClick={() => handleDeleteHighlight(hid)}
                    className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10 transition shrink-0"
                    title="Xóa tin nổi bật"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              );
            })}
          </div>
        )}
      </AdminCard>

      {/* ================================================================ */}
      {/* DANGER ZONE                                                      */}
      {/* ================================================================ */}
      <AdminCard className="p-6 border-rose-500/30">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-start gap-3">
            <div
              className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <AlertTriangle className="w-5 h-5" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-sf-on-surface">Ngừng kinh doanh / Xóa quán</h3>
              <p className="text-xs text-sf-on-surface-variant mt-0.5">
                {claimStatus === 'DELETE_PENDING'
                  ? 'Yêu cầu xóa quán đang chờ Quản trị viên phê duyệt. Bạn có thể hủy yêu cầu nếu đổi ý.'
                  : 'Gửi yêu cầu ngừng kinh doanh lên Ban Quản trị để gỡ quán khỏi bản đồ SFood.'}
              </p>
            </div>
          </div>
          {claimStatus === 'DELETE_PENDING' ? (
            <button
              type="button"
              onClick={handleCancelDelete}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold hover:opacity-90"
            >
              Hủy yêu cầu xóa
            </button>
          ) : (
            <button
              type="button"
              onClick={handleRequestDelete}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full text-xs font-bold transition"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <Trash2 className="w-3.5 h-3.5" /> Yêu cầu xóa quán
            </button>
          )}
        </div>
      </AdminCard>
    </div>
  );
};

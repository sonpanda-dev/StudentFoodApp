import React, { useEffect, useId, useState } from 'react';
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
  Film,
  Globe,
  ImagePlus,
  Images,
  Loader2,
  MapPin,
  Megaphone,
  Pause,
  Play,
  Plus,
  Save,
  Send,
  Star,
  Store,
  Trash2,
  UtensilsCrossed,
  Video,
  Volume2,
  VolumeX,
  X,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { LocationChangeRequestItem, PlaceHighlight } from '../../types/owner';
import { MapAddressPicker } from '../../components/MapAddressPicker';
import {
  AccessibleModal,
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  PromptDialog,
  SectionTitle,
  useToast,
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

// Khớp 1-1 với từ khóa buildAmenities() trên PlaceDetail mobile
const COMMON_AMENITIES = [
  'Wi-Fi miễn phí',
  'Giao hàng tận nơi',
  'Có bãi đỗ xe',
  'Tiền mặt',
  'Chuyển khoản / QR',
  'Quẹt thẻ',
  'Sức chứa 30 khách',
  'Sức chứa 50+ khách',
  'Điều hòa',
];

const MAX_VIDEO_BYTES = 30 * 1024 * 1024; // 30MB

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

function isVideoMedia(url?: string | null, mediaType?: string | null): boolean {
  if (mediaType && mediaType.toUpperCase() === 'VIDEO') return true;
  if (!url) return false;
  const lower = url.toLowerCase();
  if (lower.includes('/video/upload/')) return true;
  const clean = lower.split('?')[0];
  return (
    clean.endsWith('.mp4') ||
    clean.endsWith('.webm') ||
    clean.endsWith('.mov') ||
    clean.endsWith('.m4v') ||
    clean.endsWith('.ogg')
  );
}

export const OwnerPlacePage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const locModalTitleId = useId();
  const reqReasonId = useId();
  const hlTitleId = useId();
  const hlContentId = useId();

  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [saving, setSaving] = useState(false);
  const [uploadingTarget, setUploadingTarget] = useState<
    null | 'banner' | 'avatar' | 'highlight' | 'locationProof'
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

  // Facebook-style header media (Multi-photo Banner carousel + Centered Avatar — upload from device only)
  const [bannerPhotos, setBannerPhotos] = useState<string[]>([]);
  const [activeBannerIdx, setActiveBannerIdx] = useState(0);
  const [bannerHovered, setBannerHovered] = useState(false);
  const [bannerFocused, setBannerFocused] = useState(false);
  const [bannerPaused, setBannerPaused] = useState(false);
  const [prefersReducedMotion, setPrefersReducedMotion] = useState(() =>
    typeof window !== 'undefined' && window.matchMedia
      ? window.matchMedia('(prefers-reduced-motion: reduce)').matches
      : false
  );
  const [avatarUrl, setAvatarUrl] = useState('');

  // Core Place Detail fields
  const [name, setName] = useState('');
  const [type, setType] = useState('RESTAURANT');
  const [spotType, setSpotType] = useState('FIXED_SHOP');
  const [cuisine, setCuisine] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [website, setWebsite] = useState('');

  // Address & Map (Read-only verified location + Request Admin Approval to change)
  const [address, setAddress] = useState('');
  const [latitude, setLatitude] = useState<number | null>(null);
  const [longitude, setLongitude] = useState<number | null>(null);
  const [landmarkHint, setLandmarkHint] = useState('');
  const [locReq, setLocReq] = useState<LocationChangeRequestItem | null>(null);
  const [showLocModal, setShowLocModal] = useState(false);
  const [locModalError, setLocModalError] = useState('');
  const [reqAddress, setReqAddress] = useState('');
  const [reqLat, setReqLat] = useState<number | null>(null);
  const [reqLng, setReqLng] = useState<number | null>(null);
  const [reqReason, setReqReason] = useState('');
  const [reqProofImages, setReqProofImages] = useState<string[]>([]);
  const [reqBusy, setReqBusy] = useState(false);

  // Schedule & Live status
  const [openingHours, setOpeningHours] = useState('');
  const [timeSlots, setTimeSlots] = useState<string[]>([]);
  const [liveStatus, setLiveStatus] = useState('');

  // Description & Amenities (matches mobile PlaceDetail directly)
  const [description, setDescription] = useState('');
  const [amenities, setAmenities] = useState<string[]>([]);
  const [customAmenity, setCustomAmenity] = useState('');

  // Place Highlights (Tin nổi bật dạng TikTok: Video hoặc Ảnh + Caption)
  const [highlights, setHighlights] = useState<PlaceHighlight[]>([]);
  const [hlTitle, setHlTitle] = useState('');
  const [hlContent, setHlContent] = useState('');
  const [hlMediaUrl, setHlMediaUrl] = useState('');
  const [hlMediaType, setHlMediaType] = useState<'IMAGE' | 'VIDEO' | null>(null);
  const [hlPreviewMuted, setHlPreviewMuted] = useState(true);
  const [hlBusy, setHlBusy] = useState(false);
  const [hlError, setHlError] = useState('');
  const [viewingHighlightIdx, setViewingHighlightIdx] = useState<number | null>(null);

  // Accessible confirmation & prompt dialogs replacing window.confirm / window.prompt
  const [confirmCancelLoc, setConfirmCancelLoc] = useState(false);
  const [deleteHighlightTarget, setDeleteHighlightTarget] = useState<{
    id: string;
    title: string;
  } | null>(null);
  const [promptDeletePlace, setPromptDeletePlace] = useState(false);
  const [deletePlaceBusy, setDeletePlaceBusy] = useState(false);

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const [place, ov, latestLocReq] = await Promise.all([
        ownerApi.getOwnerPlace(),
        ownerApi.getDashboardOverview().catch(() => null),
        ownerApi.getLatestLocationChangeRequest().catch(() => null),
      ]);

      setPlaceId(place.placeId);
      setRatingAverage(Number(place.ratingAverage ?? 0));
      setReviewCount(Number(place.reviewCount ?? 0));
      setVerified(Boolean(place.verified));
      setClaimStatus(ov?.claimStatus || '');
      setLocReq(latestLocReq);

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

  // Listen to prefers-reduced-motion changes
  useEffect(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return;
    const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
    const onChange = (ev: MediaQueryListEvent) => setPrefersReducedMotion(ev.matches);
    mq.addEventListener?.('change', onChange);
    return () => mq.removeEventListener?.('change', onChange);
  }, []);

  // Auto-slide banner carousel every 4s — paused on hover, keyboard focus, manual pause, or reduced-motion
  useEffect(() => {
    if (bannerPhotos.length <= 1 || bannerHovered || bannerFocused || bannerPaused || prefersReducedMotion) {
      return;
    }
    const timer = window.setInterval(() => {
      setActiveBannerIdx((prev) => (prev + 1) % bannerPhotos.length);
    }, 4000);
    return () => window.clearInterval(timer);
  }, [bannerPhotos.length, bannerHovered, bannerFocused, bannerPaused, prefersReducedMotion]);

  // ArrowLeft / ArrowRight navigation inside Reel Viewer Modal
  useEffect(() => {
    if (viewingHighlightIdx === null || highlights.length <= 1) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'ArrowLeft') {
        e.preventDefault();
        setViewingHighlightIdx((prev) =>
          prev === null ? null : (prev - 1 + highlights.length) % highlights.length
        );
      } else if (e.key === 'ArrowRight') {
        e.preventDefault();
        setViewingHighlightIdx((prev) => (prev === null ? null : (prev + 1) % highlights.length));
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [viewingHighlightIdx, highlights.length]);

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
        landmarkHint: landmarkHint.trim(),
        openingHours: openingHours.trim(),
        timeSlots: timeSlots.join(','),
        liveStatus,
        description: description.trim(),
        avatarUrl: avatarUrl.trim(),
        coverUrl: cleanedBanners[0] || '',
        photos: cleanedBanners,
        amenities,
      });
      if (res.data) {
        setLiveStatus((res.data.liveStatus || '').toUpperCase());
      }
      setSuccess('Đã lưu đầy đủ thông tin quán ăn! Thay đổi sẽ đồng bộ ngay trên app SFood.');
      showSuccess('Đã lưu thông tin quán ăn thành công!');
      window.scrollTo({ top: 0, behavior: prefersReducedMotion ? 'auto' : 'smooth' });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleUploadMedia = async (
    e: React.ChangeEvent<HTMLInputElement>,
    target: 'banner' | 'avatar' | 'highlight' | 'locationProof'
  ) => {
    const fileList = e.target.files;
    if (!fileList || fileList.length === 0) return;
    const files = Array.from(fileList);

    if (target === 'highlight') {
      const f = files[0];
      if (f.size > MAX_VIDEO_BYTES) {
        setHlError('Tệp tải lên vượt quá giới hạn 30MB. Vui lòng chọn video/ảnh gọn hơn.');
        e.target.value = '';
        return;
      }
    }

    setUploadingTarget(target);
    setUploadProgress('');
    if (target === 'locationProof') setLocModalError('');
    else if (target === 'highlight') setHlError('');
    else setError('');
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
      } else if (target === 'avatar') {
        const url = await ownerApi.uploadImage(files[0], 'avatars');
        setAvatarUrl(url);
      } else if (target === 'locationProof') {
        const uploadedUrls: string[] = [];
        for (let i = 0; i < files.length; i += 1) {
          const url = await ownerApi.uploadImage(files[i], 'claims');
          uploadedUrls.push(url);
        }
        setReqProofImages((prev) => [...prev, ...uploadedUrls]);
      } else {
        const file = files[0];
        const isVid = file.type.startsWith('video/');
        setUploadProgress(isVid ? 'video' : 'ảnh');
        const url = await ownerApi.uploadImage(file, 'highlights');
        setHlMediaUrl(url);
        setHlMediaType(isVid || isVideoMedia(url) ? 'VIDEO' : 'IMAGE');
      }
    } catch (err) {
      const msg = extractErrorMessage(err);
      if (target === 'locationProof') setLocModalError(msg);
      else if (target === 'highlight') setHlError(msg);
      else setError(msg);
    } finally {
      setUploadingTarget(null);
      setUploadProgress('');
      e.target.value = '';
    }
  };

  const openLocationChangeModal = () => {
    setReqAddress(address);
    setReqLat(latitude);
    setReqLng(longitude);
    setReqReason('');
    setReqProofImages([]);
    setLocModalError('');
    setShowLocModal(true);
  };

  const handleSubmitLocationChange = async (e: React.FormEvent) => {
    e.preventDefault();
    setLocModalError('');
    if (!reqAddress.trim() || reqLat == null || reqLng == null) {
      setLocModalError('Vui lòng chọn vị trí mới trên bản đồ và điền đầy đủ địa chỉ mới.');
      return;
    }
    if (!reqReason.trim()) {
      setLocModalError('Vui lòng nhập lý do thay đổi địa chỉ để Quản trị viên xét duyệt.');
      return;
    }
    setReqBusy(true);
    try {
      const res = await ownerApi.submitLocationChangeRequest({
        address: reqAddress.trim(),
        latitude: reqLat,
        longitude: reqLng,
        reason: reqReason.trim() || undefined,
        proofImages: reqProofImages.length > 0 ? reqProofImages : undefined,
      });
      setLocReq(res.data);
      setShowLocModal(false);
      setSuccess('Đã gửi yêu cầu đổi địa chỉ quán lên Quản trị viên xét duyệt.');
      showSuccess('Đã gửi yêu cầu đổi địa chỉ quán lên Quản trị viên.');
    } catch (err) {
      setLocModalError(extractErrorMessage(err));
    } finally {
      setReqBusy(false);
    }
  };

  const handleConfirmCancelLocationChange = async () => {
    setReqBusy(true);
    setError('');
    try {
      await ownerApi.cancelLocationChangeRequest();
      setLocReq(null);
      setConfirmCancelLoc(false);
      setSuccess('Đã hủy yêu cầu đổi địa chỉ.');
      showSuccess('Đã hủy yêu cầu đổi địa chỉ.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setReqBusy(false);
    }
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

  const toggleItem = (
    list: string[],
    setList: React.Dispatch<React.SetStateAction<string[]>>,
    val: string
  ) => {
    setList(list.includes(val) ? list.filter((i) => i !== val) : [...list, val]);
  };

  const addCustomAmenity = () => {
    const val = customAmenity.trim();
    if (!val) return;
    if (!amenities.includes(val)) setAmenities((prev) => [...prev, val]);
    setCustomAmenity('');
  };

  const handleAddHighlight = async () => {
    if (!placeId) return;
    setHlError('');
    if (!hlTitle.trim()) {
      setHlError('Vui lòng nhập tiêu đề cho tin nổi bật.');
      return;
    }
    if (!hlMediaUrl) {
      setHlError('Vui lòng tải lên 1 ảnh hoặc video ngắn từ máy cho tin nổi bật.');
      return;
    }
    setHlBusy(true);
    try {
      const created = await ownerApi.createHighlight(placeId, {
        title: hlTitle.trim(),
        content: hlContent.trim() || undefined,
        coverImageUrl: hlMediaUrl,
        mediaUrl: hlMediaUrl,
        sortOrder: highlights.length,
      });
      setHighlights((prev) => [created, ...prev]);
      setHlTitle('');
      setHlContent('');
      setHlMediaUrl('');
      setHlMediaType(null);
      showSuccess('Đã đăng tin nổi bật mới lên trang chi tiết quán!');
    } catch (err) {
      setHlError(extractErrorMessage(err));
    } finally {
      setHlBusy(false);
    }
  };

  const handleConfirmDeleteHighlight = async () => {
    if (!deleteHighlightTarget) return;
    setHlBusy(true);
    setHlError('');
    try {
      await ownerApi.deleteHighlight(deleteHighlightTarget.id);
      setHighlights((prev) => prev.filter((h) => (h.id || h.highlightId) !== deleteHighlightTarget.id));
      setViewingHighlightIdx(null);
      setDeleteHighlightTarget(null);
      showSuccess('Đã xóa tin nổi bật.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setHlBusy(false);
    }
  };

  const handleConfirmRequestDelete = async (reason: string) => {
    setDeletePlaceBusy(true);
    setError('');
    try {
      await ownerApi.requestDeletePlace(reason);
      setClaimStatus('DELETE_PENDING');
      setPromptDeletePlace(false);
      setSuccess('Đã gửi yêu cầu xóa quán lên Quản trị viên xét duyệt.');
      showSuccess('Đã gửi yêu cầu ngừng kinh doanh lên Quản trị viên.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setDeletePlaceBusy(false);
    }
  };

  const handleCancelDelete = async () => {
    try {
      await ownerApi.cancelDeletePlaceRequest();
      setClaimStatus('APPROVED');
      setSuccess('Đã hủy yêu cầu ngừng kinh doanh.');
      showSuccess('Đã hủy yêu cầu ngừng kinh doanh.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thông tin quán..." />;

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <h1 className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</h1>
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

  const activeModalHighlight =
    viewingHighlightIdx !== null ? highlights[viewingHighlightIdx] : null;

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
            className="inline-flex items-center gap-1.5 px-4 py-2 min-h-[36px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-60 transition"
          >
            {saving ? (
              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
            ) : (
              <Save aria-hidden="true" className="w-3.5 h-3.5" />
            )}
            {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
          </button>
        }
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}
      {success && (
        <div
          role="status"
          aria-live="polite"
          className="rounded-2xl px-4 py-3 text-xs font-semibold flex items-center justify-between gap-3 border"
          style={{
            backgroundColor: 'var(--sf-status-open-container)',
            color: 'var(--sf-status-open)',
            borderColor: 'color-mix(in srgb, var(--sf-status-open) 25%, transparent)',
          }}
        >
          <span>{success}</span>
          <button
            type="button"
            onClick={() => setSuccess('')}
            aria-label="Đóng thông báo thành công"
            className="p-1 rounded-full opacity-75 hover:opacity-100"
          >
            <X aria-hidden="true" className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* ================================================================ */}
      {/* FACEBOOK-STYLE RESTAURANT PROFILE HEADER (Multi-photo Banner + Centered Avatar) */}
      {/* ================================================================ */}
      <AdminCard className="overflow-hidden">
        {/* Multi-photo Cover Banner Carousel */}
        <div
          role="region"
          aria-roledescription="carousel"
          aria-label="Ảnh banner quán ăn"
          className="relative h-52 sm:h-64 md:h-72 w-full overflow-hidden bg-sf-surface-variant group"
          onMouseEnter={() => setBannerHovered(true)}
          onMouseLeave={() => setBannerHovered(false)}
          onFocus={() => setBannerFocused(true)}
          onBlur={(e) => {
            if (!e.currentTarget.contains(e.relatedTarget as Node | null)) {
              setBannerFocused(false);
            }
          }}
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
                      setActiveBannerIdx(
                        (prev) => (prev - 1 + bannerPhotos.length) % bannerPhotos.length
                      )
                    }
                    aria-label="Xem ảnh banner trước"
                    className="absolute left-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/55 hover:bg-black/80 text-white flex items-center justify-center backdrop-blur-sm transition z-10"
                    title="Ảnh banner trước"
                  >
                    <ChevronLeft aria-hidden="true" className="w-5 h-5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => setActiveBannerIdx((prev) => (prev + 1) % bannerPhotos.length)}
                    aria-label="Xem ảnh banner tiếp theo"
                    className="absolute right-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/55 hover:bg-black/80 text-white flex items-center justify-center backdrop-blur-sm transition z-10"
                    title="Ảnh banner tiếp theo"
                  >
                    <ChevronRight aria-hidden="true" className="w-5 h-5" />
                  </button>
                </>
              )}

              {/* Top-left slide counter pill */}
              <div className="absolute left-3 top-3 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-black/65 text-white text-[11px] font-bold backdrop-blur-sm z-10 tabular-nums">
                <Images aria-hidden="true" className="w-3.5 h-3.5" />
                <span>
                  Banner {Math.min(activeBannerIdx + 1, bannerPhotos.length)} / {bannerPhotos.length}
                </span>
                {activeBannerIdx === 0 && (
                  <span className="ml-1 px-1.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[10px]">
                    Ảnh chính
                  </span>
                )}
              </div>

              {/* Bottom-left slide dot indicators + Pause/Play control */}
              {bannerPhotos.length > 1 && (
                <div className="absolute left-3 bottom-2.5 flex items-center gap-1 z-10">
                  <button
                    type="button"
                    onClick={() => setBannerPaused((p) => !p)}
                    aria-pressed={bannerPaused}
                    aria-label={
                      bannerPaused || prefersReducedMotion
                        ? 'Tiếp tục tự động trượt ảnh banner'
                        : 'Tạm dừng tự động trượt ảnh banner'
                    }
                    title={bannerPaused ? 'Tiếp tục trượt' : 'Tạm dừng trượt'}
                    className="w-7 h-7 rounded-full bg-black/60 hover:bg-black/85 text-white flex items-center justify-center backdrop-blur-sm transition mr-1"
                  >
                    {bannerPaused || prefersReducedMotion ? (
                      <Play aria-hidden="true" className="w-3.5 h-3.5 fill-white" />
                    ) : (
                      <Pause aria-hidden="true" className="w-3.5 h-3.5" />
                    )}
                  </button>
                  {bannerPhotos.slice(0, 10).map((_, idx) => (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => setActiveBannerIdx(idx)}
                      aria-label={`Xem ảnh banner ${idx + 1}`}
                      aria-pressed={idx === activeBannerIdx}
                      className="min-w-[24px] min-h-[24px] flex items-center justify-center rounded-full"
                      title={`Xem ảnh banner ${idx + 1}`}
                    >
                      <span
                        aria-hidden="true"
                        className={`h-2 rounded-full transition-all ${
                          idx === activeBannerIdx
                            ? 'w-5 bg-white'
                            : 'w-2 bg-white/55 hover:bg-white/85'
                        }`}
                      />
                    </button>
                  ))}
                </div>
              )}
            </>
          ) : (
            <div className="w-full h-full sf-hero-gradient flex flex-col items-center justify-center text-white/90 px-4 text-center pb-8">
              <Images aria-hidden="true" className="w-8 h-8 mb-1.5 opacity-85" />
              <p className="text-xs sm:text-sm font-bold">Chưa có ảnh banner cho quán</p>
              <p className="text-[11px] text-white/80 mt-0.5 max-w-md">
                Tải nhiều ảnh từ máy (mặt tiền, không gian, món đặc sắc) để trượt tự động trên trang chi tiết quán
              </p>
            </div>
          )}

          {/* Banner Action Controls — Upload from device only */}
          <div className="absolute right-3 top-3 flex flex-wrap items-center justify-end gap-1.5 z-10">
            <label className="inline-flex items-center gap-1.5 px-3.5 py-1.5 min-h-[32px] rounded-full bg-black/65 hover:bg-black/85 text-white text-xs font-semibold backdrop-blur-sm cursor-pointer focus-within:ring-2 focus-within:ring-white transition">
              {uploadingTarget === 'banner' ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Camera aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {uploadingTarget === 'banner'
                ? `Đang tải ${uploadProgress}...`
                : 'Tải ảnh banner'}
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadMedia(e, 'banner')}
                className="sr-only"
              />
            </label>
            {bannerPhotos.length > 0 && (
              <button
                type="button"
                onClick={() => removeBannerAt(activeBannerIdx)}
                aria-label="Xóa ảnh banner đang xem"
                className="p-2 rounded-full bg-black/60 hover:bg-red-700 text-white backdrop-blur-sm transition"
                title="Xóa ảnh banner đang xem"
              >
                <X aria-hidden="true" className="w-3.5 h-3.5" />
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
                <Store aria-hidden="true" className="w-11 h-11 text-sf-primary" />
              )}
            </div>

            {/* Camera Upload Button on Avatar — Upload from device only */}
            <label
              title="Tải ảnh đại diện / logo quán từ máy"
              className="absolute right-0.5 bottom-0.5 w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary border-2 border-sf-surface shadow flex items-center justify-center cursor-pointer hover:opacity-90 focus-within:ring-2 focus-within:ring-sf-primary transition"
            >
              <span className="sr-only">Tải ảnh đại diện quán từ máy</span>
              {uploadingTarget === 'avatar' ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <Camera aria-hidden="true" className="w-4 h-4" />
              )}
              <input
                type="file"
                accept="image/*"
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadMedia(e, 'avatar')}
                className="sr-only"
              />
            </label>
          </div>

          <div className="mt-2 flex items-center justify-center gap-3">
            <label className="text-[11px] font-semibold text-sf-primary hover:underline cursor-pointer focus-within:ring-2 focus-within:ring-sf-primary rounded px-1">
              {uploadingTarget === 'avatar'
                ? 'Đang tải ảnh đại diện...'
                : avatarUrl
                ? 'Đổi ảnh đại diện'
                : 'Tải ảnh đại diện riêng'}
              <input
                type="file"
                accept="image/*"
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadMedia(e, 'avatar')}
                className="sr-only"
              />
            </label>
            {avatarUrl && (
              <button
                type="button"
                onClick={() => setAvatarUrl('')}
                className="text-[11px] font-semibold text-sf-on-surface-variant hover:text-sf-status-closed transition"
              >
                Gỡ ảnh đại diện
              </button>
            )}
          </div>

          {/* Centered Identity Block: Tên quán căn đúng giữa trục Avatar, badge Đã xác minh đặt gọn bên phải không kéo lệch tên */}
          <div className="mt-3 px-2 sm:px-28">
            <div className="flex justify-center">
              <div className="relative inline-flex items-center justify-center max-w-full">
                <h2 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface tracking-tight text-center leading-snug">
                  {name || 'Tên quán ăn'}
                </h2>
                {verified && (
                  <span className="hidden sm:inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold whitespace-nowrap absolute left-full ml-2.5 top-1/2 -translate-y-1/2">
                    <BadgeCheck aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                    Đã xác minh
                  </span>
                )}
              </div>
            </div>

            {verified && (
              <div className="mt-1.5 flex justify-center sm:hidden">
                <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                  <BadgeCheck aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                  Đã xác minh
                </span>
              </div>
            )}

            <p className="text-xs font-medium text-sf-on-surface-variant mt-1.5">
              {placeTypeLabel} • {spotTypeLabel}
              {cuisine ? ` • ${cuisine}` : ''}
            </p>

            {/* Location icon + Địa chỉ quán + nút yêu cầu đổi địa chỉ gọn gàng */}
            <div className="mt-2.5 flex flex-wrap items-center justify-center gap-x-2.5 gap-y-1 text-xs max-w-2xl mx-auto">
              <span className="inline-flex items-start sm:items-center gap-1.5 text-sf-on-surface/90 font-medium leading-relaxed">
                <MapPin className="w-3.5 h-3.5 text-sf-primary shrink-0 mt-0.5 sm:mt-0" />
                <span>{address || 'Chưa cập nhật địa chỉ'}</span>
              </span>
              <button
                type="button"
                disabled={locReq?.status === 'PENDING'}
                onClick={openLocationChangeModal}
                className="text-[11px] font-bold text-sf-primary hover:underline disabled:opacity-60 disabled:no-underline disabled:cursor-not-allowed whitespace-nowrap"
              >
                {locReq?.status === 'PENDING' ? '(Đang chờ duyệt đổi địa chỉ)' : 'Đổi địa chỉ'}
              </button>
            </div>
          </div>

          {/* Balanced Metrics Pills (Rating + Auto Menu Price Range + Live Status) */}
          <div className="mt-4 flex flex-wrap items-center justify-center gap-2.5">
            <span className="inline-flex items-center gap-1.5 h-8 px-3.5 rounded-full bg-sf-surface-variant/85 border border-sf-outline-variant/60 text-xs font-bold text-sf-on-surface">
              <Star className="w-3.5 h-3.5 fill-amber-400 text-amber-400 shrink-0" />
              <span>{ratingAverage.toFixed(1)}</span>
              <span className="font-medium text-sf-on-surface-variant">
                ({reviewCount} đánh giá)
              </span>
            </span>

            <Link
              to="/owner/menu"
              className="inline-flex items-center gap-1.5 h-8 px-3.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
              title="Khoảng giá tự động tính từ thực đơn món ăn"
            >
              <UtensilsCrossed className="w-3.5 h-3.5 shrink-0" />
              {priceRangeText ? (
                <span>
                  {priceRangeText}
                  {autoPriceRange.itemCount > 0 ? (
                    <span className="font-medium opacity-75"> · {autoPriceRange.itemCount} món</span>
                  ) : null}
                </span>
              ) : (
                <span>Chưa có giá món — Thêm thực đơn</span>
              )}
              <ArrowUpRight className="w-3.5 h-3.5 shrink-0" />
            </Link>

            {liveStatus && liveStatusObj && (
              <span className="inline-flex items-center gap-1.5 h-8 px-3.5 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-bold text-sf-on-surface">
                <span className={`w-2 h-2 rounded-full ${liveStatusObj.dot}`} />
                {liveStatusObj.label}
              </span>
            )}
          </div>

          {/* Compact Location Change Request Status Banner (chỉ hiện khi đang chờ duyệt / bị từ chối) */}
          {locReq?.status === 'PENDING' && (
            <div
              className="mt-4 max-w-2xl mx-auto text-left rounded-2xl p-3.5 text-xs space-y-1.5 border"
              style={{
                backgroundColor: 'var(--sf-status-closing-container)',
                color: 'var(--sf-status-closing)',
                borderColor: 'color-mix(in srgb, var(--sf-status-closing) 30%, transparent)',
              }}
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="font-bold">
                  Đang chờ Quản trị viên duyệt yêu cầu đổi địa chỉ (#{locReq.claimId})
                </span>
                <button
                  type="button"
                  disabled={reqBusy}
                  onClick={() => setConfirmCancelLoc(true)}
                  className="px-3 py-1.5 min-h-[30px] rounded-full bg-white/85 dark:bg-black/30 text-[11px] font-bold hover:opacity-90"
                >
                  Hủy yêu cầu
                </button>
              </div>
              <p className="text-sf-on-surface">
                <span className="font-semibold">Địa chỉ mới đề xuất:</span> {locReq.newAddress}
              </p>
              {locReq.reason && (
                <p className="text-sf-on-surface-variant">
                  <span className="font-semibold">Lý do:</span> {locReq.reason}
                </p>
              )}
            </div>
          )}

          {locReq?.status === 'REJECTED' && (
            <div
              className="mt-4 max-w-2xl mx-auto text-left rounded-2xl p-3.5 text-xs space-y-1"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <p className="font-bold">
                Yêu cầu đổi địa chỉ gần nhất ({formatDateTime(locReq.updatedAt || locReq.createdAt)}) đã bị từ chối
              </p>
              {locReq.rejectReason && <p>Lý do từ Admin: {locReq.rejectReason}</p>}
            </div>
          )}
        </div>

        {/* Multi-photo Banner Filmstrip Manager */}
        <div className="px-5 sm:px-6 py-4 border-t border-sf-outline-variant/70 bg-sf-surface-variant/30 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-sf-on-surface">
                Danh sách ảnh Banner quán ({bannerPhotos.length} ảnh)
              </p>
              <p className="text-[11px] text-sf-on-surface-variant">
                Tất cả ảnh dưới đây chạy slide trên banner đầu trang Chi tiết quán. Ảnh #1 là ảnh bìa chính.
              </p>
            </div>
            <label className="inline-flex items-center gap-1.5 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 focus-within:ring-2 focus-within:ring-sf-primary transition">
              {uploadingTarget === 'banner' ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {uploadingTarget === 'banner'
                ? `Đang tải ${uploadProgress}...`
                : 'Chọn nhiều ảnh từ máy'}
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadMedia(e, 'banner')}
                className="sr-only"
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
                    aria-label={`Xem trước ảnh banner số ${idx + 1}`}
                    aria-pressed={isSelected}
                    className="block w-full aspect-[16/10] overflow-hidden bg-sf-surface-variant"
                  >
                    <img
                      src={url}
                      alt={`Banner ${idx + 1}`}
                      loading="lazy"
                      className="w-full h-full object-cover"
                    />
                  </button>

                  <span
                    className={`absolute left-2 top-2 px-2 py-0.5 rounded-full text-[10px] font-bold ${
                      idx === 0
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-black/65 text-white backdrop-blur-sm'
                    }`}
                  >
                    {idx === 0 ? '#1 Bìa chính' : `#${idx + 1}`}
                  </span>

                  <button
                    type="button"
                    onClick={() => removeBannerAt(idx)}
                    aria-label={`Xóa ảnh banner số ${idx + 1}`}
                    className="absolute right-1.5 top-1.5 p-1.5 rounded-full bg-black/65 text-white hover:bg-red-700 transition"
                    title="Xóa ảnh banner này"
                  >
                    <X aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>

                  <div className="flex items-center justify-between gap-1 p-1.5 border-t border-sf-outline-variant/60">
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        disabled={idx === 0}
                        onClick={() => moveBanner(idx, -1)}
                        aria-label={`Di chuyển ảnh banner số ${idx + 1} sang trái`}
                        className="p-1.5 min-w-[26px] min-h-[26px] inline-flex items-center justify-center rounded-lg bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-primary disabled:opacity-30 transition"
                        title="Di chuyển sang trái"
                      >
                        <ArrowLeft aria-hidden="true" className="w-3 h-3" />
                      </button>
                      <button
                        type="button"
                        disabled={idx === bannerPhotos.length - 1}
                        onClick={() => moveBanner(idx, 1)}
                        aria-label={`Di chuyển ảnh banner số ${idx + 1} sang phải`}
                        className="p-1.5 min-w-[26px] min-h-[26px] inline-flex items-center justify-center rounded-lg bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-primary disabled:opacity-30 transition"
                        title="Di chuyển sang phải"
                      >
                        <ArrowRight aria-hidden="true" className="w-3 h-3" />
                      </button>
                    </div>
                    {idx > 0 ? (
                      <button
                        type="button"
                        onClick={() => setBannerAsPrimary(idx)}
                        className="px-2 py-1 rounded-lg bg-sf-surface-variant hover:bg-sf-primary-container hover:text-sf-on-primary-container text-[10px] font-bold text-sf-on-surface-variant transition"
                        title="Đưa lên đầu làm ảnh banner chính"
                      >
                        Đặt #1
                      </button>
                    ) : (
                      <span className="px-2 py-1 rounded-lg bg-sf-soft text-[10px] font-bold text-sf-primary">
                        Bìa chính
                      </span>
                    )}
                  </div>
                </div>
              );
            })}

            {/* Add More Tile */}
            <label className="flex flex-col items-center justify-center gap-1.5 rounded-2xl border-2 border-dashed border-sf-outline-variant hover:border-sf-primary bg-sf-surface/60 hover:bg-sf-soft/40 min-h-[112px] cursor-pointer text-sf-on-surface-variant hover:text-sf-primary focus-within:ring-2 focus-within:ring-sf-primary transition p-3 text-center">
              {uploadingTarget === 'banner' ? (
                <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin text-sf-primary" />
              ) : (
                <Plus aria-hidden="true" className="w-5 h-5" />
              )}
              <span className="text-[11px] font-bold">
                {uploadingTarget === 'banner' ? `Đang tải ${uploadProgress}...` : 'Thêm ảnh từ máy'}
              </span>
              <input
                type="file"
                accept="image/*"
                multiple
                disabled={uploadingTarget !== null}
                onChange={(e) => handleUploadMedia(e, 'banner')}
                className="sr-only"
              />
            </label>
          </div>
        </div>
      </AdminCard>

      {/* ================================================================ */}
      {/* MAIN EDITABLE FORM (Place Detail Parity — Clean & No Redundancy) */}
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
              <label
                htmlFor="owner-place-name"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Tên quán ăn *
              </label>
              <input
                id="owner-place-name"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="VD: Xôi Mặn Cô Hương"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>

            <div>
              <label
                htmlFor="owner-place-type"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Danh mục chính (Loại hình quán)
              </label>
              <select
                id="owner-place-type"
                value={type}
                onChange={(e) => setType(e.target.value)}
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              >
                {PLACE_TYPE_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label
                htmlFor="owner-place-cuisine"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Món đặc trưng / Ẩm thực
              </label>
              <input
                id="owner-place-cuisine"
                value={cuisine}
                onChange={(e) => setCuisine(e.target.value)}
                placeholder="VD: Cơm sinh viên, Bún bò Huế, Trà sữa, Xôi mặn..."
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>

            <div>
              <label
                htmlFor="owner-place-phone"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Số điện thoại hotline
              </label>
              <input
                id="owner-place-phone"
                type="tel"
                autoComplete="tel"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>

            <div className="md:col-span-2">
              <label
                htmlFor="owner-place-website"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Website / Fanpage Facebook / TikTok
              </label>
              <div className="relative">
                <Globe
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                />
                <input
                  id="owner-place-website"
                  type="url"
                  autoComplete="url"
                  value={website}
                  onChange={(e) => setWebsite(e.target.value)}
                  placeholder="https://facebook.com/tenquancuaban"
                  className="w-full pl-10 pr-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
            </div>
            <div className="md:col-span-2">
              <label
                htmlFor="owner-place-landmark"
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Mốc chỉ đường dễ tìm (Landmark Hint)
              </label>
              <div className="relative">
                <MapPin
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                />
                <input
                  id="owner-place-landmark"
                  value={landmarkHint}
                  onChange={(e) => setLandmarkHint(e.target.value)}
                  placeholder="VD: Trước cổng phụ ĐH Giao thông Vận tải, cạnh cây ATM BIDV, vào ngõ 20m..."
                  className="w-full pl-10 pr-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
              <p className="text-[11px] text-sf-on-surface-variant mt-1">
                Bổ sung mốc chỉ đường để sinh viên tìm thấy cửa quán nhanh hơn. Muốn đổi địa chỉ gốc, bấm “Đổi địa chỉ” ở thẻ đầu trang.
              </p>
            </div>
          </div>

          {/* Spot Type selector */}
          <div className="space-y-2">
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Mô hình địa điểm (Spot Type)
            </span>
            <div
              role="group"
              aria-label="Chọn mô hình địa điểm"
              className="grid grid-cols-1 sm:grid-cols-3 gap-2.5"
            >
              {SPOT_TYPE_OPTIONS.map((opt) => {
                const active = spotType === opt.value;
                return (
                  <button
                    key={opt.value}
                    type="button"
                    aria-pressed={active}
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

        {/* SECTION 2: Opening Hours, Time Slots & Live Status */}
        <AdminCard className="p-6 space-y-5">
          <SectionTitle
            title="Giờ mở cửa & Trạng thái bán hàng"
            subtitle="Giúp sinh viên biết chính xác quán đang mở hay sắp hết hàng hôm nay"
          />

          <div className="space-y-2.5">
            <label
              htmlFor="owner-place-hours"
              className="block text-xs font-semibold text-sf-on-surface-variant"
            >
              Giờ mở cửa (định dạng HH:mm - HH:mm)
            </label>
            <div className="relative max-w-md">
              <Clock
                aria-hidden="true"
                className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
              />
              <input
                id="owner-place-hours"
                value={openingHours}
                onChange={(e) => setOpeningHours(e.target.value)}
                placeholder="07:00 - 22:00"
                className="w-full pl-10 pr-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>
            <div role="group" aria-label="Mẫu giờ mở cửa nhanh" className="flex flex-wrap gap-1.5">
              {OPENING_HOURS_PRESETS.map((preset) => (
                <button
                  key={preset}
                  type="button"
                  aria-pressed={openingHours === preset}
                  onClick={() => setOpeningHours(preset)}
                  className={`px-3 py-1.5 min-h-[30px] rounded-full text-[11px] border transition ${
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
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Khung giờ phục vụ (Time Slots)
            </span>
            <div role="group" aria-label="Chọn khung giờ phục vụ" className="flex flex-wrap gap-2">
              {TIME_SLOT_OPTIONS.map((slot) => {
                const selected = timeSlots.includes(slot.value);
                return (
                  <button
                    key={slot.value}
                    type="button"
                    aria-pressed={selected}
                    onClick={() => toggleItem(timeSlots, setTimeSlots, slot.value)}
                    className={`px-3.5 py-1.5 min-h-[34px] rounded-full text-xs border transition ${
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
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Trạng thái bán trực tiếp (Live Status — hiển thị nổi bật trong 4 giờ tới)
            </span>
            <div
              role="group"
              aria-label="Chọn trạng thái bán trực tiếp"
              className="flex flex-wrap gap-2"
            >
              {LIVE_STATUS_OPTIONS.map((opt) => {
                const selected = liveStatus === opt.value;
                return (
                  <button
                    key={opt.value || 'auto'}
                    type="button"
                    aria-pressed={selected}
                    onClick={() => setLiveStatus(opt.value)}
                    className={`inline-flex items-center gap-2 px-3.5 py-2 min-h-[36px] rounded-full text-xs border transition ${
                      selected
                        ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                        : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                    }`}
                  >
                    <span aria-hidden="true" className={`w-2 h-2 rounded-full ${opt.dot}`} />
                    {opt.label}
                  </button>
                );
              })}
            </div>
          </div>
        </AdminCard>

        {/* SECTION 4: Mô tả / Giới thiệu & Tiện ích dịch vụ (1-1 với PlaceDetail mobile) */}
        <AdminCard className="p-6 space-y-5">
          <SectionTitle
            title="Mô tả / Giới thiệu quán & Tiện ích dịch vụ"
            subtitle="Hiển thị trực tiếp trong thẻ Giới thiệu và dải Tiện ích & dịch vụ trên ứng dụng"
          />

          <div>
            <label
              htmlFor="owner-place-desc"
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
            >
              Mô tả / Giới thiệu quán ăn
            </label>
            <textarea
              id="owner-place-desc"
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Giới thiệu hương vị đặc trưng, không gian quán, nguyên liệu tươi ngon..."
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>

          {/* Amenities synced with Android buildAmenities() */}
          <div className="space-y-2.5 pt-2 border-t border-sf-outline-variant/60">
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Tiện ích &amp; dịch vụ tại quán
            </span>
            <div role="group" aria-label="Chọn tiện ích dịch vụ" className="flex flex-wrap gap-2">
              {Array.from(new Set([...COMMON_AMENITIES, ...amenities])).map((item) => {
                const selected = amenities.includes(item);
                return (
                  <button
                    key={item}
                    type="button"
                    aria-pressed={selected}
                    onClick={() => toggleItem(amenities, setAmenities, item)}
                    className={`px-3.5 py-1.5 min-h-[34px] rounded-full text-xs border transition ${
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
                aria-label="Thêm tiện ích khác"
                value={customAmenity}
                onChange={(e) => setCustomAmenity(e.target.value)}
                onKeyDown={(e) => {
                  // Guard Vietnamese IME composition before handling Enter
                  if (e.nativeEvent.isComposing || e.keyCode === 229) return;
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addCustomAmenity();
                  }
                }}
                placeholder="Thêm tiện ích khác (VD: Sức chứa 80 khách)..."
                className="flex-1 px-3.5 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
              <button
                type="button"
                onClick={addCustomAmenity}
                className="px-4 py-2 min-h-[36px] rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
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
      {/* SECTION 5: TIN NỔI BẬT DẠNG TIKTOK (Video hoặc Ảnh + Caption)    */}
      {/* ================================================================ */}
      <AdminCard className="p-6 space-y-5">
        <SectionTitle
          title="Tin nổi bật của quán (Ảnh & Video ngắn)"
          subtitle="Đăng video ngắn hoặc ảnh dọc kèm mô tả giống TikTok để giới thiệu món mới, không gian, review thực tế"
        />

        {hlError && <AdminErrorBanner message={hlError} />}

        {/* TikTok-style Highlight Creator */}
        <div className="p-4 sm:p-5 rounded-2xl bg-sf-surface-variant/40 border border-sf-outline-variant/80">
          <div className="flex flex-col md:flex-row gap-5 items-start">
            {/* Left: Vertical 9:16 Media Uploader & Live TikTok Preview */}
            <div className="w-full sm:w-52 shrink-0 mx-auto md:mx-0">
              {hlMediaUrl ? (
                <div className="relative aspect-[9/16] rounded-2xl overflow-hidden bg-black border border-sf-outline-variant shadow-sm">
                  {hlMediaType === 'VIDEO' || isVideoMedia(hlMediaUrl) ? (
                    <video
                      src={hlMediaUrl}
                      autoPlay={!prefersReducedMotion}
                      loop
                      muted={hlPreviewMuted}
                      playsInline
                      className="w-full h-full object-cover"
                    />
                  ) : (
                    <img
                      src={hlMediaUrl}
                      alt="Xem trước tin nổi bật"
                      className="w-full h-full object-cover"
                    />
                  )}

                  {/* Top overlay controls */}
                  <div className="absolute inset-x-2 top-2 flex items-center justify-between gap-1 z-10">
                    <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-black/65 text-white text-[10px] font-bold backdrop-blur-sm">
                      {hlMediaType === 'VIDEO' || isVideoMedia(hlMediaUrl) ? (
                        <>
                          <Video aria-hidden="true" className="w-3 h-3" /> VIDEO
                        </>
                      ) : (
                        <>
                          <Images aria-hidden="true" className="w-3 h-3" /> ẢNH
                        </>
                      )}
                    </span>

                    <div className="flex items-center gap-1">
                      {(hlMediaType === 'VIDEO' || isVideoMedia(hlMediaUrl)) && (
                        <button
                          type="button"
                          onClick={() => setHlPreviewMuted((m) => !m)}
                          aria-label={hlPreviewMuted ? 'Bật tiếng video xem trước' : 'Tắt tiếng video xem trước'}
                          aria-pressed={!hlPreviewMuted}
                          className="p-1.5 rounded-full bg-black/65 text-white hover:bg-black/85 backdrop-blur-sm"
                          title={hlPreviewMuted ? 'Bật tiếng' : 'Tắt tiếng'}
                        >
                          {hlPreviewMuted ? (
                            <VolumeX aria-hidden="true" className="w-3.5 h-3.5" />
                          ) : (
                            <Volume2 aria-hidden="true" className="w-3.5 h-3.5" />
                          )}
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => {
                          setHlMediaUrl('');
                          setHlMediaType(null);
                        }}
                        aria-label="Xóa ảnh hoặc video xem trước"
                        className="p-1.5 rounded-full bg-black/65 text-white hover:bg-red-700 backdrop-blur-sm transition"
                        title="Xóa media"
                      >
                        <X aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>

                  {/* TikTok-style bottom caption preview */}
                  <div className="absolute inset-x-0 bottom-0 p-3 bg-gradient-to-t from-black/85 via-black/45 to-transparent text-white pointer-events-none">
                    <div className="flex items-center gap-1.5 mb-1">
                      <div className="w-5 h-5 rounded-full overflow-hidden bg-white/20 shrink-0 border border-white/60 flex items-center justify-center">
                        {avatarUrl ? (
                          <img src={avatarUrl} alt="" className="w-full h-full object-cover" />
                        ) : (
                          <Store aria-hidden="true" className="w-3 h-3 text-white" />
                        )}
                      </div>
                      <span className="text-[10px] font-bold truncate opacity-95">
                        {name || 'Quán của bạn'}
                      </span>
                    </div>
                    <p className="text-xs font-bold leading-snug line-clamp-2">
                      {hlTitle.trim() || 'Tiêu đề tin nổi bật...'}
                    </p>
                    {hlContent.trim() && (
                      <p className="text-[10px] text-white/85 mt-0.5 line-clamp-2">
                        {hlContent.trim()}
                      </p>
                    )}
                  </div>
                </div>
              ) : (
                <label className="flex flex-col items-center justify-center gap-2.5 aspect-[9/16] rounded-2xl border-2 border-dashed border-sf-outline-variant hover:border-sf-primary bg-sf-surface/80 hover:bg-sf-soft/40 cursor-pointer focus-within:ring-2 focus-within:ring-sf-primary transition p-4 text-center">
                  {uploadingTarget === 'highlight' ? (
                    <>
                      <Loader2 aria-hidden="true" className="w-7 h-7 animate-spin text-sf-primary" />
                      <span className="text-xs font-bold text-sf-primary">
                        Đang tải {uploadProgress || 'media'} lên...
                      </span>
                      <span className="text-[10px] text-sf-on-surface-variant">
                        Video có thể mất vài giây để xử lý
                      </span>
                    </>
                  ) : (
                    <>
                      <div className="w-12 h-12 rounded-2xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center">
                        <Film aria-hidden="true" className="w-6 h-6" />
                      </div>
                      <div>
                        <p className="text-xs font-bold text-sf-on-surface">
                          Tải Video hoặc Ảnh
                        </p>
                        <p className="text-[10px] text-sf-on-surface-variant mt-1 leading-relaxed">
                          Khuyên dùng khung dọc 9:16 giống TikTok. Hỗ trợ MP4, WebM, MOV, JPG, PNG (≤ 30MB).
                        </p>
                      </div>
                    </>
                  )}
                  <input
                    type="file"
                    accept="image/*,video/mp4,video/webm,video/quicktime"
                    disabled={uploadingTarget !== null}
                    onChange={(e) => handleUploadMedia(e, 'highlight')}
                    className="sr-only"
                  />
                </label>
              )}

              {hlMediaUrl && (
                <label className="mt-2 w-full inline-flex items-center justify-center gap-1.5 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-surface border border-sf-outline-variant hover:border-sf-primary text-[11px] font-bold text-sf-on-surface cursor-pointer focus-within:ring-2 focus-within:ring-sf-primary transition">
                  <ImagePlus aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  Đổi video / ảnh khác
                  <input
                    type="file"
                    accept="image/*,video/mp4,video/webm,video/quicktime"
                    disabled={uploadingTarget !== null}
                    onChange={(e) => handleUploadMedia(e, 'highlight')}
                    className="sr-only"
                  />
                </label>
              )}
            </div>

            {/* Right: Title & TikTok Caption Inputs */}
            <div className="flex-1 w-full space-y-3.5">
              <div>
                <label
                  htmlFor={hlTitleId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
                >
                  Tiêu đề tin nổi bật *
                </label>
                <input
                  id={hlTitleId}
                  value={hlTitle}
                  onChange={(e) => {
                    setHlTitle(e.target.value);
                    if (hlError) setHlError('');
                  }}
                  placeholder="VD: Cận cảnh tô Bún Bò Full Topping chỉ 35K cho sinh viên!"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>

              <div>
                <label
                  htmlFor={hlContentId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
                >
                  Mô tả / Caption kèm theo
                </label>
                <textarea
                  id={hlContentId}
                  rows={5}
                  value={hlContent}
                  onChange={(e) => setHlContent(e.target.value)}
                  placeholder="Viết caption thu hút giống TikTok: mô tả món mới, khung giờ vàng, địa chỉ dễ tìm, hashtag #sfood #sinhvien..."
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>

              <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
                <p className="text-[11px] text-sf-on-surface-variant">
                  Mẹo: Quay video dọc 10–20 giây cảnh chế biến món ăn hoặc không gian quán sẽ thu hút sinh viên bấm xem nhiều nhất.
                </p>
                <button
                  type="button"
                  disabled={hlBusy || uploadingTarget !== null}
                  onClick={handleAddHighlight}
                  className="inline-flex items-center gap-1.5 px-5 py-2.5 min-h-[38px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition shrink-0"
                >
                  {hlBusy ? (
                    <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                  ) : (
                    <Megaphone aria-hidden="true" className="w-3.5 h-3.5" />
                  )}
                  Đăng tin nổi bật
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* TikTok-style 9:16 Highlights Feed Grid */}
        {highlights.length === 0 ? (
          <p className="text-xs text-sf-on-surface-variant text-center py-6">
            Chưa có tin nổi bật nào. Hãy tải lên video hoặc ảnh đầu tiên để thu hút sinh viên!
          </p>
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3.5">
            {highlights.map((hl, idx) => {
              const hid = hl.id || hl.highlightId || String(idx);
              const mediaUrl = hl.mediaUrl || hl.coverImageUrl || hl.imageUrl || '';
              const isVid = isVideoMedia(mediaUrl, hl.mediaType);

              return (
                <div
                  key={hid}
                  className="relative group aspect-[9/16] rounded-2xl overflow-hidden bg-black border border-sf-outline-variant shadow-sm"
                >
                  <button
                    type="button"
                    onClick={() => setViewingHighlightIdx(idx)}
                    aria-label={`Xem tin nổi bật: ${hl.title}`}
                    className="block w-full h-full text-left focus-visible:ring-2 focus-visible:ring-sf-primary focus-visible:ring-inset"
                  >
                    {mediaUrl ? (
                      isVid ? (
                        <video
                          src={mediaUrl}
                          muted
                          loop
                          playsInline
                          preload="metadata"
                          onMouseEnter={(e) => {
                            if (!prefersReducedMotion) e.currentTarget.play().catch(() => {});
                          }}
                          onMouseLeave={(e) => {
                            e.currentTarget.pause();
                            e.currentTarget.currentTime = 0;
                          }}
                          className="w-full h-full object-cover"
                        />
                      ) : (
                        <img
                          src={mediaUrl}
                          alt={hl.title}
                          loading="lazy"
                          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                        />
                      )
                    ) : (
                      <div className="w-full h-full sf-hero-gradient flex items-center justify-center">
                        <Megaphone aria-hidden="true" className="w-8 h-8 text-white/75" />
                      </div>
                    )}

                    {/* Top-left media type badge */}
                    <span className="absolute left-2.5 top-2.5 inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-black/65 text-white text-[10px] font-bold backdrop-blur-sm">
                      {isVid ? (
                        <>
                          <Video aria-hidden="true" className="w-3 h-3" /> Video
                        </>
                      ) : (
                        <>
                          <Images aria-hidden="true" className="w-3 h-3" /> Ảnh
                        </>
                      )}
                    </span>

                    {/* Center Play overlay for Video */}
                    {isVid && (
                      <div
                        aria-hidden="true"
                        className="absolute inset-0 flex items-center justify-center pointer-events-none"
                      >
                        <div className="w-11 h-11 rounded-full bg-black/55 text-white flex items-center justify-center backdrop-blur-sm border border-white/30 group-hover:scale-110 transition">
                          <Play className="w-5 h-5 fill-white ml-0.5" />
                        </div>
                      </div>
                    )}

                    {/* TikTok-style Bottom Caption Overlay */}
                    <div className="absolute inset-x-0 bottom-0 p-3 bg-gradient-to-t from-black/90 via-black/50 to-transparent text-white">
                      <div className="flex items-center gap-1.5 mb-1">
                        <div className="w-5 h-5 rounded-full overflow-hidden bg-white/20 shrink-0 border border-white/60 flex items-center justify-center">
                          {avatarUrl ? (
                            <img src={avatarUrl} alt="" className="w-full h-full object-cover" />
                          ) : (
                            <Store aria-hidden="true" className="w-3 h-3 text-white" />
                          )}
                        </div>
                        <span className="text-[10px] font-semibold truncate text-white/90">
                          {name}
                        </span>
                      </div>
                      <p className="text-xs font-bold leading-snug line-clamp-2">{hl.title}</p>
                      {hl.content && (
                        <p className="text-[10px] text-white/80 mt-0.5 line-clamp-2">{hl.content}</p>
                      )}
                    </div>
                  </button>

                  {/* Sibling Top-right Delete button (no nested button inside button) */}
                  <button
                    type="button"
                    disabled={hlBusy}
                    onClick={() => setDeleteHighlightTarget({ id: hid, title: hl.title })}
                    aria-label={`Xóa tin nổi bật ${hl.title}`}
                    className="absolute right-2 top-2 p-2 rounded-full bg-black/65 text-white hover:bg-red-700 backdrop-blur-sm transition z-10"
                    title="Xóa tin nổi bật"
                  >
                    <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>
                </div>
              );
            })}
          </div>
        )}
      </AdminCard>

      {/* ================================================================ */}
      {/* TIKTOK-STYLE FULLSCREEN REEL VIEWER MODAL (AccessibleModal)      */}
      {/* ================================================================ */}
      <AccessibleModal
        open={Boolean(activeModalHighlight && viewingHighlightIdx !== null)}
        onClose={() => setViewingHighlightIdx(null)}
        ariaLabel={
          activeModalHighlight
            ? `Xem tin nổi bật: ${activeModalHighlight.title}`
            : 'Trình xem tin nổi bật'
        }
        maxWidthClass="max-w-[390px]"
        panelClassName="relative aspect-[9/16] rounded-3xl overflow-hidden bg-black border-white/15 p-0"
      >
        {activeModalHighlight && viewingHighlightIdx !== null && (
          <div className="relative w-full h-full">
            {(() => {
              const mUrl =
                activeModalHighlight.mediaUrl ||
                activeModalHighlight.coverImageUrl ||
                activeModalHighlight.imageUrl ||
                '';
              const isVid = isVideoMedia(mUrl, activeModalHighlight.mediaType);
              return mUrl ? (
                isVid ? (
                  <video
                    key={mUrl}
                    src={mUrl}
                    controls
                    muted
                    autoPlay={!prefersReducedMotion}
                    loop
                    playsInline
                    className="w-full h-full object-contain bg-black"
                  />
                ) : (
                  <img
                    src={mUrl}
                    alt={activeModalHighlight.title}
                    className="w-full h-full object-cover"
                  />
                )
              ) : (
                <div className="w-full h-full sf-hero-gradient flex items-center justify-center">
                  <Megaphone aria-hidden="true" className="w-12 h-12 text-white/80" />
                </div>
              );
            })()}

            {/* Top Header Bar */}
            <div className="absolute inset-x-0 top-0 p-3.5 flex items-center justify-between bg-gradient-to-b from-black/75 to-transparent">
              <div className="flex items-center gap-2 min-w-0">
                <div className="w-8 h-8 rounded-full overflow-hidden border border-white/70 bg-white/20 shrink-0 flex items-center justify-center">
                  {avatarUrl ? (
                    <img src={avatarUrl} alt="" className="w-full h-full object-cover" />
                  ) : (
                    <Store aria-hidden="true" className="w-4 h-4 text-white" />
                  )}
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-bold text-white truncate">{name}</p>
                  <p className="text-[10px] text-white/75 tabular-nums">
                    Tin nổi bật {viewingHighlightIdx + 1} / {highlights.length}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setViewingHighlightIdx(null)}
                aria-label="Đóng trình xem tin nổi bật"
                className="p-2 rounded-full bg-black/65 hover:bg-black/85 text-white transition"
              >
                <X aria-hidden="true" className="w-4 h-4" />
              </button>
            </div>

            {/* Prev / Next arrows between highlights */}
            {highlights.length > 1 && (
              <>
                <button
                  type="button"
                  aria-label="Tin nổi bật trước"
                  onClick={() =>
                    setViewingHighlightIdx(
                      (viewingHighlightIdx - 1 + highlights.length) % highlights.length
                    )
                  }
                  className="absolute left-2.5 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/60 hover:bg-black/85 text-white flex items-center justify-center backdrop-blur-sm transition"
                >
                  <ChevronLeft aria-hidden="true" className="w-5 h-5" />
                </button>
                <button
                  type="button"
                  aria-label="Tin nổi bật tiếp theo"
                  onClick={() =>
                    setViewingHighlightIdx((viewingHighlightIdx + 1) % highlights.length)
                  }
                  className="absolute right-2.5 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/60 hover:bg-black/85 text-white flex items-center justify-center backdrop-blur-sm transition"
                >
                  <ChevronRight aria-hidden="true" className="w-5 h-5" />
                </button>
              </>
            )}

            {/* Bottom Caption Overlay */}
            <div
              className={`absolute inset-x-0 px-4 pt-10 pb-4 bg-gradient-to-t from-black/90 via-black/55 to-transparent text-white pointer-events-none ${
                isVideoMedia(
                  activeModalHighlight.mediaUrl ||
                    activeModalHighlight.coverImageUrl ||
                    activeModalHighlight.imageUrl,
                  activeModalHighlight.mediaType
                )
                  ? 'bottom-12'
                  : 'bottom-0'
              }`}
            >
              <h3 className="text-sm font-extrabold leading-snug">{activeModalHighlight.title}</h3>
              {activeModalHighlight.content && (
                <p className="text-xs text-white/90 mt-1.5 whitespace-pre-line max-h-28 overflow-y-auto pointer-events-auto">
                  {activeModalHighlight.content}
                </p>
              )}
            </div>
          </div>
        )}
      </AccessibleModal>

      {/* ================================================================ */}
      {/* MODAL: GỬI YÊU CẦU ĐỔI ĐỊA CHỈ LÊN ADMIN XÉT DUYỆT               */}
      {/* ================================================================ */}
      <AccessibleModal
        open={showLocModal}
        onClose={() => {
          if (!reqBusy) setShowLocModal(false);
        }}
        labelledById={locModalTitleId}
        disableBackdropClose={reqBusy}
        maxWidthClass="max-w-2xl"
        panelClassName="rounded-3xl p-6 space-y-5"
      >
        <div className="flex items-start justify-between gap-3">
          <div>
            <h2 id={locModalTitleId} className="text-base font-bold text-sf-on-surface">
              Yêu cầu đổi địa chỉ &amp; tọa độ quán
            </h2>
            <p className="text-xs text-sf-on-surface-variant mt-0.5">
              Chọn địa chỉ mới trên bản đồ và đính kèm lý do/ảnh mặt tiền mới để Quản trị viên xác minh.
            </p>
          </div>
          <button
            type="button"
            disabled={reqBusy}
            onClick={() => setShowLocModal(false)}
            aria-label="Đóng hộp thoại đổi địa chỉ"
            className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant transition"
          >
            <X aria-hidden="true" className="w-4 h-4" />
          </button>
        </div>

        {locModalError && <AdminErrorBanner message={locModalError} />}

        <form onSubmit={handleSubmitLocationChange} className="space-y-4" noValidate>
          <MapAddressPicker
            address={reqAddress}
            latitude={reqLat}
            longitude={reqLng}
            heightClass="h-[240px]"
            onChange={(next) => {
              setReqAddress(next.address);
              if (next.latitude !== undefined) setReqLat(next.latitude);
              if (next.longitude !== undefined) setReqLng(next.longitude);
              if (locModalError) setLocModalError('');
            }}
          />

          <div>
            <label
              htmlFor={reqReasonId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
            >
              Lý do thay đổi địa chỉ *
            </label>
            <textarea
              id={reqReasonId}
              required
              rows={2}
              value={reqReason}
              onChange={(e) => {
                setReqReason(e.target.value);
                if (locModalError) setLocModalError('');
              }}
              placeholder="VD: Quán chuyển sang cơ sở mới ở số 25 Cầu Giấy / Ghim bản đồ cũ bị lệch ngõ..."
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>

          <div className="space-y-2">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs font-semibold text-sf-on-surface-variant">
                Ảnh mặt tiền / bảng hiệu tại địa chỉ mới (khuyến khích)
              </span>
              <label className="inline-flex items-center gap-1.5 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 focus-within:ring-2 focus-within:ring-sf-primary transition">
                {uploadingTarget === 'locationProof' ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                {uploadingTarget === 'locationProof' ? 'Đang tải...' : 'Tải ảnh từ máy'}
                <input
                  type="file"
                  accept="image/*"
                  multiple
                  disabled={uploadingTarget !== null}
                  onChange={(e) => handleUploadMedia(e, 'locationProof')}
                  className="sr-only"
                />
              </label>
            </div>
            {reqProofImages.length > 0 && (
              <div className="flex flex-wrap gap-2">
                {reqProofImages.map((url, idx) => (
                  <div key={idx} className="relative">
                    <img
                      src={url}
                      alt={`Ảnh chứng minh địa chỉ mới ${idx + 1}`}
                      loading="lazy"
                      className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant"
                    />
                    <button
                      type="button"
                      onClick={() => setReqProofImages((p) => p.filter((_, i) => i !== idx))}
                      aria-label={`Gỡ ảnh chứng minh số ${idx + 1}`}
                      className="absolute -top-2 -right-2 p-1.5 rounded-full bg-red-700 text-white shadow hover:bg-red-800 transition"
                    >
                      <X aria-hidden="true" className="w-3 h-3" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="flex items-center justify-end gap-2 pt-2 border-t border-sf-outline-variant/60">
            <button
              type="button"
              disabled={reqBusy}
              onClick={() => setShowLocModal(false)}
              className="px-4 py-2 min-h-[38px] rounded-full border border-sf-outline-variant text-xs font-bold text-sf-on-surface-variant hover:bg-sf-surface-variant transition"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={reqBusy || uploadingTarget !== null}
              className="inline-flex items-center gap-1.5 px-5 py-2.5 min-h-[38px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
            >
              {reqBusy ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Send aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {reqBusy ? 'Đang gửi...' : 'Gửi yêu cầu lên Admin'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* ================================================================ */}
      {/* DANGER ZONE                                                      */}
      {/* ================================================================ */}
      <AdminCard className="p-6 border-rose-500/30">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-start gap-3">
            <div
              aria-hidden="true"
              className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <AlertTriangle className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-sm font-bold text-sf-on-surface">Ngừng kinh doanh / Xóa quán</h2>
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
              className="px-4 py-2 min-h-[38px] rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold hover:opacity-90 transition"
            >
              Hủy yêu cầu xóa
            </button>
          ) : (
            <button
              type="button"
              onClick={() => setPromptDeletePlace(true)}
              className="inline-flex items-center gap-1.5 px-4 py-2 min-h-[38px] rounded-full text-xs font-bold transition"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <Trash2 aria-hidden="true" className="w-3.5 h-3.5" /> Yêu cầu xóa quán
            </button>
          )}
        </div>
      </AdminCard>

      {/* Accessible Confirm / Prompt Dialogs */}
      <ConfirmDialog
        open={confirmCancelLoc}
        title="Hủy yêu cầu đổi địa chỉ?"
        message="Yêu cầu đổi địa chỉ đang chờ Quản trị viên xét duyệt sẽ bị hủy bỏ."
        confirmLabel="Hủy yêu cầu"
        variant="danger"
        loading={reqBusy}
        onConfirm={handleConfirmCancelLocationChange}
        onCancel={() => setConfirmCancelLoc(false)}
      />

      <ConfirmDialog
        open={Boolean(deleteHighlightTarget)}
        title="Xóa tin nổi bật?"
        message={
          deleteHighlightTarget
            ? `Tin nổi bật "${deleteHighlightTarget.title}" sẽ bị gỡ khỏi trang chi tiết quán.`
            : ''
        }
        confirmLabel="Xóa tin"
        variant="danger"
        loading={hlBusy}
        onConfirm={handleConfirmDeleteHighlight}
        onCancel={() => setDeleteHighlightTarget(null)}
      />

      <PromptDialog
        open={promptDeletePlace}
        title="Gửi yêu cầu ngừng kinh doanh / xóa quán"
        message="Quản trị viên sẽ xem xét và gỡ quán khỏi bản đồ SFood sau khi xác nhận."
        label="Lý do ngừng kinh doanh"
        initialValue="Quán tạm ngừng kinh doanh"
        required
        confirmLabel="Gửi yêu cầu"
        variant="danger"
        loading={deletePlaceBusy}
        onConfirm={handleConfirmRequestDelete}
        onCancel={() => setPromptDeletePlace(false)}
      />
    </div>
  );
};

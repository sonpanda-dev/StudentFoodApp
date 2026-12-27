import React, { useEffect, useId, useMemo, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import {
  Clock,
  ExternalLink,
  GraduationCap,
  ImagePlus,
  List,
  Loader2,
  LocateFixed,
  Map as MapIcon,
  MapPin,
  Navigation,
  Plus,
  Radio,
  Share2,
  Star,
  Tag,
  Utensils,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type { RestaurantSummary } from '../../types/student';
import {
  AccessibleModal,
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { MapAddressPicker } from '../../components/MapAddressPicker';
import {
  formatPriceRange,
  getLiveStatusBadge,
  getPlaceImage,
} from '../../components/student/PlaceCard';

const TIME_SLOTS = [
  { value: 'MORNING', label: 'Sáng (6h–10h)' },
  { value: 'LUNCH', label: 'Trưa (10h–14h)' },
  { value: 'AFTERNOON', label: 'Chiều (14h–17h)' },
  { value: 'EVENING', label: 'Tối (17h–22h)' },
  { value: 'LATE_NIGHT', label: 'Đêm (Sau 22h)' },
];

const RADIUS_OPTIONS = [1, 3, 5, 10];

function createPinIcon(active: boolean, isStreetFood: boolean) {
  const fill = active ? '#B91C1C' : isStreetFood ? '#D97706' : '#0F766E';
  const size = active ? 36 : 28;
  return L.divIcon({
    className: 'sfood-nearby-marker',
    iconSize: [size, size],
    iconAnchor: [size / 2, size],
    html: `<div style="width:${size}px;height:${size}px;border-radius:50% 50% 50% 0;transform:rotate(-45deg);background:${fill};border:2.5px solid #fff;box-shadow:0 4px 10px rgba(0,0,0,0.28);display:flex;align-items:center;justify-content:center;">
      <div style="width:${Math.round(size * 0.34)}px;height:${Math.round(size * 0.34)}px;border-radius:50%;background:#fff;transform:rotate(45deg);"></div>
    </div>`,
  });
}

function createUserDotIcon() {
  return L.divIcon({
    className: 'sfood-user-dot',
    iconSize: [18, 18],
    iconAnchor: [9, 9],
    html: `<div style="width:18px;height:18px;border-radius:50%;background:#2563EB;border:3px solid #fff;box-shadow:0 0 0 6px rgba(37,99,235,0.25);"></div>`,
  });
}

export const StudentNearbyPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const {
    universities,
    selectedUniversity,
    selectUniversity,
    location,
    requestGpsLocation,
    gpsLoading,
  } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [radius, setRadius] = useState(3);
  const [sortBy, setSortBy] = useState<'distance' | 'rating'>('distance');
  const [onlyOpen, setOnlyOpen] = useState(false);
  const [onlyStreetFood, setOnlyStreetFood] = useState(false);
  const [onlyDeal, setOnlyDeal] = useState(false);
  const [onlyGroup, setOnlyGroup] = useState(false);
  const [onlyStudy, setOnlyStudy] = useState(false);
  const [maxPrice, setMaxPrice] = useState<number | undefined>(undefined);
  const [mobileView, setMobileView] = useState<'map' | 'list'>('map');

  const [rawPlaces, setRawPlaces] = useState<RestaurantSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedPlace, setSelectedPlace] = useState<RestaurantSummary | null>(null);
  const [reportingStatus, setReportingStatus] = useState(false);

  // Quick Pin Street Food Modal state
  const [pinOpen, setPinOpen] = useState(false);
  const [pinName, setPinName] = useState('');
  const [pinSpotType, setPinSpotType] = useState<'STREET_STALL' | 'MOBILE_CART'>('STREET_STALL');
  const [pinAddress, setPinAddress] = useState('');
  const [pinLat, setPinLat] = useState<number | undefined>(location.latitude);
  const [pinLng, setPinLng] = useState<number | undefined>(location.longitude);
  const [pinLandmark, setPinLandmark] = useState('');
  const [pinCuisine, setPinCuisine] = useState('');
  const [pinMinPrice, setPinMinPrice] = useState('15000');
  const [pinMaxPrice, setPinMaxPrice] = useState('35000');
  const [pinTimeSlots, setPinTimeSlots] = useState<string[]>(['EVENING']);
  const [pinDesc, setPinDesc] = useState('');
  const [pinPhotoUrl, setPinPhotoUrl] = useState('');
  const [pinUploading, setPinUploading] = useState(false);
  const [pinSubmitting, setPinSubmitting] = useState(false);
  const [pinError, setPinError] = useState('');

  const mapContainerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const markersLayerRef = useRef<L.LayerGroup | null>(null);

  const pinNameId = useId();
  const pinLandmarkId = useId();
  const pinCuisineId = useId();
  const pinMinId = useId();
  const pinMaxId = useId();
  const pinDescId = useId();
  const pinPhotoId = useId();

  const loadNearby = async (lat = location.latitude, lng = location.longitude) => {
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.getNearbyPlaces({
        latitude: lat,
        longitude: lng,
        radius,
        sortBy,
        page: 0,
        size: 50,
      });
      setRawPlaces(res?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNearby(location.latitude, location.longitude);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [location.latitude, location.longitude, radius, sortBy]);

  const filteredPlaces = useMemo(() => {
    return rawPlaces.filter((p) => {
      if (onlyOpen && p.isOpenNow === false && p.liveStatus !== 'SELLING_NOW') return false;
      if (onlyStreetFood && p.spotType !== 'STREET_STALL' && p.spotType !== 'MOBILE_CART') {
        return false;
      }
      if (onlyDeal && !p.activeDeal) return false;
      if (onlyGroup && !p.groupFriendly) return false;
      if (onlyStudy && !p.studyFriendly) return false;
      if (maxPrice != null) {
        const refPrice = p.avgPricePerPerson || p.priceMin || p.priceMax;
        if (refPrice != null && refPrice > maxPrice) return false;
      }
      return true;
    });
  }, [rawPlaces, onlyOpen, onlyStreetFood, onlyDeal, onlyGroup, onlyStudy, maxPrice]);

  // Initialize Leaflet Map once
  useEffect(() => {
    if (!mapContainerRef.current || mapRef.current) return;
    const map = L.map(mapContainerRef.current, {
      center: [location.latitude, location.longitude],
      zoom: 15,
      zoomControl: true,
    });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
      maxZoom: 19,
    }).addTo(map);
    const layer = L.layerGroup().addTo(map);
    mapRef.current = map;
    markersLayerRef.current = layer;

    return () => {
      map.remove();
      mapRef.current = null;
      markersLayerRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Re-center map when location changes or mobile switches back to map
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    map.setView([location.latitude, location.longitude], map.getZoom());
    const timer = window.setTimeout(() => map.invalidateSize(), 150);
    return () => window.clearTimeout(timer);
  }, [location.latitude, location.longitude, mobileView]);

  // Render markers on map
  useEffect(() => {
    const layer = markersLayerRef.current;
    if (!layer) return;
    layer.clearLayers();

    // User / Campus center dot
    L.marker([location.latitude, location.longitude], { icon: createUserDotIcon() })
      .bindTooltip(location.label, { direction: 'top' })
      .addTo(layer);

    filteredPlaces.forEach((place) => {
      if (place.latitude == null || place.longitude == null) return;
      const isSelected = selectedPlace?.placeId === place.placeId;
      const isStreet = place.spotType === 'STREET_STALL' || place.spotType === 'MOBILE_CART';
      const marker = L.marker([place.latitude, place.longitude], {
        icon: createPinIcon(isSelected, isStreet),
      });
      marker.bindTooltip(place.name, { direction: 'top', offset: [0, -24] });
      marker.on('click', () => {
        setSelectedPlace(place);
      });
      marker.addTo(layer);
    });
  }, [filteredPlaces, selectedPlace?.placeId, location.latitude, location.longitude, location.label]);

  const handleReportLiveStatus = async (status: 'SELLING_NOW' | 'SOLD_OUT' | 'CLOSED_TODAY') => {
    if (!selectedPlace) return;
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student/nearby')}`);
      return;
    }
    setReportingStatus(true);
    try {
      const res = await studentApi.reportLiveStatus(selectedPlace.placeId, status);
      const updated: RestaurantSummary = {
        ...selectedPlace,
        liveStatus: res?.liveStatus || status,
        liveStatusUpdatedAt: res?.liveStatusUpdatedAt,
        liveStatusReporterName: res?.liveStatusReporterName,
        isOpenNow: res?.isOpenNow ?? selectedPlace.isOpenNow,
      };
      setSelectedPlace(updated);
      setRawPlaces((prev) =>
        prev.map((p) => (p.placeId === updated.placeId ? updated : p))
      );
      showSuccess(
        `Đã cập nhật trạng thái trực tiếp cho "${selectedPlace.name}" (+${res?.rewardPointsAdded || 3} điểm thưởng)!`
      );
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setReportingStatus(false);
    }
  };

  const handleSharePlace = (place: RestaurantSummary) => {
    const url = `${window.location.origin}/student/place/${place.placeId}`;
    if (navigator.share) {
      navigator.share({ title: place.name, text: place.address || '', url }).catch(() => {});
    } else {
      navigator.clipboard?.writeText(url).then(
        () => showSuccess('Đã sao chép đường dẫn quán ăn!'),
        () => showError('Không thể sao chép đường dẫn.')
      );
    }
  };

  const handleUploadPinPhoto = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPinUploading(true);
    try {
      const url = await studentApi.uploadMedia(file, 'street-food');
      setPinPhotoUrl(url);
      showSuccess('Đã tải ảnh quán vỉa hè lên.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setPinUploading(false);
      e.target.value = '';
    }
  };

  const handleSubmitStreetFood = async (e: React.FormEvent) => {
    e.preventDefault();
    setPinError('');
    if (!pinName.trim()) {
      setPinError('Vui lòng nhập tên quán / xe đẩy.');
      return;
    }
    if (pinLat == null || pinLng == null) {
      setPinError('Vui lòng chọn vị trí trên bản đồ.');
      return;
    }
    setPinSubmitting(true);
    try {
      const created = await studentApi.createStreetFood({
        name: pinName.trim(),
        latitude: pinLat,
        longitude: pinLng,
        spotType: pinSpotType,
        landmarkHint: pinLandmark.trim() || undefined,
        address: pinAddress.trim() || undefined,
        timeSlots: pinTimeSlots,
        minPrice: pinMinPrice ? Number(pinMinPrice) : undefined,
        maxPrice: pinMaxPrice ? Number(pinMaxPrice) : undefined,
        cuisine: pinCuisine.trim() || undefined,
        description: pinDesc.trim() || undefined,
        photoUrl: pinPhotoUrl || undefined,
        universityId: selectedUniversity?.id,
      });
      setPinOpen(false);
      setPinName('');
      setPinLandmark('');
      setPinCuisine('');
      setPinDesc('');
      setPinPhotoUrl('');
      showSuccess(`Đã ghim quán vỉa hè "${created?.name || pinName}" lên bản đồ!`);
      await loadNearby();
      if (created) setSelectedPlace(created);
    } catch (err) {
      const msg = extractErrorMessage(err);
      setPinError(msg);
      showError(msg);
    } finally {
      setPinSubmitting(false);
    }
  };

  const openPinModal = () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student/nearby')}`);
      return;
    }
    setPinLat(location.latitude);
    setPinLng(location.longitude);
    setPinError('');
    setPinOpen(true);
  };

  return (
    <div className="space-y-4">
      {/* Header & Controls */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface">
            Bản đồ quán ăn Lân cận
          </h1>
          <p className="text-xs text-sf-on-surface-variant mt-0.5 tabular-nums">
            Quanh <strong className="text-sf-on-surface">{location.label}</strong> · Bán kính{' '}
            {radius}km · <strong>{filteredPlaces.length}</strong> địa điểm
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            disabled={gpsLoading}
            onClick={async () => {
              const res = await requestGpsLocation();
              if (res) showSuccess('Đã định vị theo GPS của bạn.');
              else showError('Không thể truy cập GPS trình duyệt.');
            }}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 disabled:opacity-50 transition"
          >
            {gpsLoading ? (
              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin text-sf-primary" />
            ) : (
              <LocateFixed aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            )}
            Vị trí tôi
          </button>

          <button
            type="button"
            onClick={openPinModal}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold transition"
          >
            <Plus aria-hidden="true" className="w-3.5 h-3.5" /> Ghim vỉa hè
          </button>
        </div>
      </div>

      {/* Campus Quick Selector + Radius + Filters */}
      <AdminCard className="p-3.5 space-y-3">
        {/* Campus Mode Pills */}
        {universities.length > 0 && (
          <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
            <span className="inline-flex items-center gap-1 text-[11px] font-bold text-sf-primary shrink-0 mr-1">
              <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" /> Quanh trường:
            </span>
            {universities.slice(0, 10).map((u) => {
              const active = selectedUniversity?.id === u.id && !location.isGps;
              return (
                <button
                  key={u.id}
                  type="button"
                  onClick={() => selectUniversity(u)}
                  className={`shrink-0 px-3 py-1 rounded-full text-xs font-bold transition ${
                    active
                      ? 'bg-sf-primary text-sf-on-primary'
                      : 'bg-sf-soft border border-sf-card-border text-sf-on-surface hover:border-sf-primary/50'
                  }`}
                >
                  {u.shortName || u.name}
                </button>
              );
            })}
          </div>
        )}

        {/* Filter chips */}
        <div className="flex flex-wrap items-center gap-2">
          <div className="inline-flex items-center rounded-full bg-sf-surface-variant p-0.5 text-xs">
            {RADIUS_OPTIONS.map((r) => (
              <button
                key={r}
                type="button"
                onClick={() => setRadius(r)}
                className={`px-2.5 py-1 rounded-full font-bold tabular-nums transition ${
                  radius === r
                    ? 'bg-sf-surface text-sf-primary shadow-sm'
                    : 'text-sf-on-surface-variant'
                }`}
              >
                {r}km
              </button>
            ))}
          </div>

          <button
            type="button"
            aria-pressed={onlyOpen}
            onClick={() => setOnlyOpen((v) => !v)}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              onlyOpen
                ? 'bg-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Đang mở
          </button>
          <button
            type="button"
            aria-pressed={onlyStreetFood}
            onClick={() => setOnlyStreetFood((v) => !v)}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              onlyStreetFood
                ? 'bg-amber-600 text-white'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Quán vỉa hè
          </button>
          <button
            type="button"
            aria-pressed={onlyDeal}
            onClick={() => setOnlyDeal((v) => !v)}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              onlyDeal
                ? 'bg-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Có ưu đãi SV
          </button>
          <button
            type="button"
            aria-pressed={maxPrice === 30000}
            onClick={() => setMaxPrice((v) => (v === 30000 ? undefined : 30000))}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              maxPrice === 30000
                ? 'bg-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Dưới 30K
          </button>
          <button
            type="button"
            aria-pressed={onlyGroup}
            onClick={() => setOnlyGroup((v) => !v)}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              onlyGroup
                ? 'bg-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Đi nhóm
          </button>
          <button
            type="button"
            aria-pressed={onlyStudy}
            onClick={() => setOnlyStudy((v) => !v)}
            className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
              onlyStudy
                ? 'bg-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
            }`}
          >
            Học bài
          </button>

          <select
            aria-label="Sắp xếp quán lân cận"
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value as 'distance' | 'rating')}
            className="ml-auto px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-xs font-bold text-sf-on-surface"
          >
            <option value="distance">Gần nhất trước</option>
            <option value="rating">Đánh giá cao nhất</option>
          </select>
        </div>
      </AdminCard>

      {/* Mobile Map / List Switch */}
      <div className="lg:hidden grid grid-cols-2 p-1 rounded-full bg-sf-surface-variant">
        <button
          type="button"
          onClick={() => setMobileView('map')}
          className={`inline-flex items-center justify-center gap-1.5 py-2 rounded-full text-xs font-bold transition ${
            mobileView === 'map'
              ? 'bg-sf-surface text-sf-primary shadow-sm'
              : 'text-sf-on-surface-variant'
          }`}
        >
          <MapIcon aria-hidden="true" className="w-3.5 h-3.5" /> Bản đồ
        </button>
        <button
          type="button"
          onClick={() => setMobileView('list')}
          className={`inline-flex items-center justify-center gap-1.5 py-2 rounded-full text-xs font-bold transition tabular-nums ${
            mobileView === 'list'
              ? 'bg-sf-surface text-sf-primary shadow-sm'
              : 'text-sf-on-surface-variant'
          }`}
        >
          <List aria-hidden="true" className="w-3.5 h-3.5" /> Danh sách ({filteredPlaces.length})
        </button>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => loadNearby()} />}

      {/* Main Split View: Map + Place List */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
        {/* Map Column */}
        <div
          className={`lg:col-span-7 space-y-3 ${
            mobileView === 'list' ? 'hidden lg:block' : 'block'
          }`}
        >
          <div className="rounded-[24px] overflow-hidden border border-sf-card-border bg-sf-surface relative">
            <div
              ref={mapContainerRef}
              role="region"
              aria-label="Bản đồ các quán ăn lân cận"
              className="w-full h-[460px] sm:h-[540px] z-0"
            />
            {loading && (
              <div className="absolute top-3 left-1/2 -translate-x-1/2 z-[400] px-3.5 py-1.5 rounded-full bg-sf-surface/95 border border-sf-card-border shadow text-xs font-bold text-sf-on-surface inline-flex items-center gap-2">
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin text-sf-primary" />
                Đang tải quán quanh đây...
              </div>
            )}
          </div>

          {/* Quick Info Sheet when a marker is selected */}
          {selectedPlace && (
            <AdminCard className="p-4 border-sf-primary/45 space-y-3">
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-start gap-3 min-w-0">
                  {getPlaceImage(selectedPlace) ? (
                    <img
                      src={getPlaceImage(selectedPlace)}
                      alt={selectedPlace.name}
                      className="w-16 h-16 rounded-2xl object-cover shrink-0 border border-sf-outline-variant"
                    />
                  ) : (
                    <div className="w-16 h-16 rounded-2xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                      <Utensils aria-hidden="true" className="w-6 h-6" />
                    </div>
                  )}
                  <div className="min-w-0 space-y-1">
                    <div className="flex flex-wrap items-center gap-1.5">
                      <span
                        className="px-2 py-0.5 rounded-full text-[10px] font-bold"
                        style={{
                          backgroundColor: getLiveStatusBadge(selectedPlace).bg,
                          color: getLiveStatusBadge(selectedPlace).color,
                        }}
                      >
                        {getLiveStatusBadge(selectedPlace).label}
                      </span>
                      {selectedPlace.distanceKm != null && (
                        <span className="text-[11px] font-bold text-sf-primary tabular-nums">
                          {selectedPlace.distanceKm < 1
                            ? `${Math.round(selectedPlace.distanceKm * 1000)}m`
                            : `${selectedPlace.distanceKm.toFixed(1)}km`}
                        </span>
                      )}
                    </div>
                    <h2 className="text-sm font-bold text-sf-on-surface truncate">
                      {selectedPlace.name}
                    </h2>
                    <p className="text-xs text-sf-on-surface-variant line-clamp-1">
                      {selectedPlace.address || selectedPlace.landmarkHint || 'Đang cập nhật địa chỉ'}
                    </p>
                    <div className="flex items-center gap-3 text-xs tabular-nums">
                      <span className="inline-flex items-center gap-1 font-bold text-amber-700 dark:text-amber-400">
                        <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
                        {Number(selectedPlace.rating || 0).toFixed(1)} ({selectedPlace.totalReviews || 0})
                      </span>
                      <span className="font-bold text-sf-primary">
                        {formatPriceRange(
                          selectedPlace.priceMin,
                          selectedPlace.priceMax,
                          selectedPlace.avgPricePerPerson
                        )}
                      </span>
                    </div>
                  </div>
                </div>
                <button
                  type="button"
                  aria-label="Đóng thẻ thông tin nhanh"
                  onClick={() => setSelectedPlace(null)}
                  className="p-1.5 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant shrink-0"
                >
                  <X aria-hidden="true" className="w-4 h-4" />
                </button>
              </div>

              {selectedPlace.activeDeal && (
                <div className="rounded-xl bg-sf-primary-container/55 px-3 py-2 text-xs font-bold text-sf-on-primary-container flex items-center gap-2">
                  <Tag aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                  <span className="truncate">{selectedPlace.activeDeal.title}</span>
                </div>
              )}

              {/* Crowdsourced Live Status Reporting */}
              <div className="rounded-xl bg-sf-soft/75 border border-sf-card-border p-3 space-y-2">
                <p className="text-[11px] font-bold text-sf-on-surface flex items-center gap-1.5">
                  <Radio aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  Báo cáo tình trạng bán lúc này (+3 điểm thưởng):
                </p>
                <div className="flex flex-wrap gap-1.5">
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('SELLING_NOW')}
                    className="px-3 py-1 rounded-full text-[11px] font-bold transition disabled:opacity-50"
                    style={{
                      backgroundColor: 'var(--sf-status-open-container)',
                      color: 'var(--sf-status-open)',
                    }}
                  >
                    Đang mở bán
                  </button>
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('SOLD_OUT')}
                    className="px-3 py-1 rounded-full text-[11px] font-bold transition disabled:opacity-50"
                    style={{
                      backgroundColor: 'var(--sf-status-pending-container)',
                      color: 'var(--sf-status-pending)',
                    }}
                  >
                    Hết món sớm
                  </button>
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('CLOSED_TODAY')}
                    className="px-3 py-1 rounded-full text-[11px] font-bold transition disabled:opacity-50"
                    style={{
                      backgroundColor: 'var(--sf-status-closed-container)',
                      color: 'var(--sf-status-closed)',
                    }}
                  >
                    Nghỉ hôm nay
                  </button>
                </div>
              </div>

              {/* Action buttons */}
              <div className="flex flex-wrap items-center gap-2">
                <Link
                  to={`/student/place/${selectedPlace.placeId}`}
                  className="flex-1 min-w-[140px] py-2.5 px-4 rounded-full sf-gradient-btn text-white text-xs font-bold text-center transition"
                >
                  Xem chi tiết quán
                </Link>
                {selectedPlace.latitude != null && selectedPlace.longitude != null && (
                  <a
                    href={`https://www.google.com/maps/dir/?api=1&destination=${selectedPlace.latitude},${selectedPlace.longitude}`}
                    target="_blank"
                    rel="noreferrer"
                    className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
                  >
                    <Navigation aria-hidden="true" className="w-3.5 h-3.5" /> Chỉ đường
                    <ExternalLink aria-hidden="true" className="w-3 h-3" />
                  </a>
                )}
                <button
                  type="button"
                  aria-label="Chia sẻ quán ăn"
                  onClick={() => handleSharePlace(selectedPlace)}
                  className="p-2.5 rounded-full bg-sf-surface-variant text-sf-on-surface hover:opacity-90 transition"
                >
                  <Share2 aria-hidden="true" className="w-4 h-4" />
                </button>
              </div>
            </AdminCard>
          )}
        </div>

        {/* List Column */}
        <div
          className={`lg:col-span-5 ${mobileView === 'map' ? 'hidden lg:block' : 'block'}`}
        >
          <AdminCard className="overflow-hidden">
            <div className="px-4 py-3 border-b border-sf-outline-variant/60 flex items-center justify-between">
              <p className="text-xs font-bold text-sf-on-surface tabular-nums">
                Danh sách quanh đây ({filteredPlaces.length})
              </p>
              <span className="text-[11px] text-sf-on-surface-variant">Bấm để định vị</span>
            </div>
            {loading ? (
              <LoadingSpinner />
            ) : filteredPlaces.length === 0 ? (
              <EmptyState
                title="Không có quán nào trong bán kính này"
                subtitle="Thử tăng bán kính lên 5km–10km hoặc bỏ bớt bộ lọc."
              />
            ) : (
              <div className="divide-y divide-sf-outline-variant/50 max-h-[600px] overflow-y-auto">
                {filteredPlaces.map((p) => {
                  const isSelected = selectedPlace?.placeId === p.placeId;
                  const status = getLiveStatusBadge(p);
                  return (
                    <div
                      key={p.placeId}
                      className={`p-3.5 flex items-start gap-3 transition cursor-pointer ${
                        isSelected ? 'bg-sf-primary-container/30' : 'hover:bg-sf-soft/45'
                      }`}
                      onClick={() => {
                        setSelectedPlace(p);
                        if (p.latitude && p.longitude && mapRef.current) {
                          mapRef.current.flyTo([p.latitude, p.longitude], 16, { duration: 0.4 });
                        }
                      }}
                    >
                      {getPlaceImage(p) ? (
                        <img
                          src={getPlaceImage(p)}
                          alt={p.name}
                          loading="lazy"
                          className="w-16 h-16 rounded-xl object-cover shrink-0 border border-sf-outline-variant/60"
                        />
                      ) : (
                        <div className="w-16 h-16 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                          <MapPin aria-hidden="true" className="w-5 h-5" />
                        </div>
                      )}
                      <div className="min-w-0 flex-1 space-y-1">
                        <div className="flex items-start justify-between gap-2">
                          <p className="text-xs font-bold text-sf-on-surface line-clamp-1">
                            {p.name}
                          </p>
                          {p.distanceKm != null && (
                            <span className="text-[11px] font-bold text-sf-primary shrink-0 tabular-nums">
                              {p.distanceKm < 1
                                ? `${Math.round(p.distanceKm * 1000)}m`
                                : `${p.distanceKm.toFixed(1)}km`}
                            </span>
                          )}
                        </div>
                        <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                          {p.address || p.landmarkHint || '—'}
                        </p>
                        <div className="flex flex-wrap items-center gap-2 text-[11px] tabular-nums">
                          <span
                            className="px-2 py-0.5 rounded-full font-bold text-[10px]"
                            style={{ backgroundColor: status.bg, color: status.color }}
                          >
                            {status.label}
                          </span>
                          <span className="inline-flex items-center gap-0.5 font-bold text-amber-700 dark:text-amber-400">
                            <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                            {Number(p.rating || 0).toFixed(1)}
                          </span>
                          <span className="font-semibold text-sf-primary">
                            {formatPriceRange(p.priceMin, p.priceMax, p.avgPricePerPerson)}
                          </span>
                          <Link
                            to={`/student/place/${p.placeId}`}
                            onClick={(e) => e.stopPropagation()}
                            className="ml-auto font-bold text-sf-primary hover:underline"
                          >
                            Chi tiết →
                          </Link>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </AdminCard>
        </div>
      </div>

      {/* Quick Pin Street Food Modal */}
      <AccessibleModal
        open={pinOpen}
        onClose={() => {
          if (!pinSubmitting) setPinOpen(false);
        }}
        title="Ghim quán vỉa hè / xe đẩy mới"
        maxWidthClass="max-w-2xl"
      >
        <form onSubmit={handleSubmitStreetFood} className="space-y-4">
          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => setPinSpotType('STREET_STALL')}
              className={`py-2.5 px-3 rounded-xl border text-xs font-bold transition ${
                pinSpotType === 'STREET_STALL'
                  ? 'border-sf-primary bg-sf-primary-container text-sf-on-primary-container'
                  : 'border-sf-outline-variant text-sf-on-surface-variant'
              }`}
            >
              Quán vỉa hè cố định
            </button>
            <button
              type="button"
              onClick={() => setPinSpotType('MOBILE_CART')}
              className={`py-2.5 px-3 rounded-xl border text-xs font-bold transition ${
                pinSpotType === 'MOBILE_CART'
                  ? 'border-sf-primary bg-sf-primary-container text-sf-on-primary-container'
                  : 'border-sf-outline-variant text-sf-on-surface-variant'
              }`}
            >
              Xe đẩy / Hàng rong di động
            </button>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label htmlFor={pinNameId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Tên quán / Xe đẩy <span aria-hidden="true">*</span>
              </label>
              <input
                id={pinNameId}
                required
                value={pinName}
                onChange={(e) => setPinName(e.target.value)}
                placeholder="VD: Bánh mì chảo cô Lan cổng phụ"
                className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
              />
            </div>
            <div>
              <label htmlFor={pinLandmarkId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Mốc nhận diện (gần đâu?)
              </label>
              <input
                id={pinLandmarkId}
                value={pinLandmark}
                onChange={(e) => setPinLandmark(e.target.value)}
                placeholder="VD: Cạnh cây ATM BIDV, đối diện cổng sau"
                className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
              />
            </div>
          </div>

          {/* Interactive Map Picker */}
          <MapAddressPicker
            address={pinAddress}
            latitude={pinLat}
            longitude={pinLng}
            onChange={(next) => {
              setPinAddress(next.address);
              if (next.latitude != null) setPinLat(next.latitude);
              if (next.longitude != null) setPinLng(next.longitude);
            }}
          />

          <div className="space-y-1.5">
            <span className="block text-xs font-semibold text-sf-on-surface-variant">
              Khung giờ thường bán:
            </span>
            <div className="flex flex-wrap gap-1.5">
              {TIME_SLOTS.map((slot) => {
                const active = pinTimeSlots.includes(slot.value);
                return (
                  <button
                    key={slot.value}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setPinTimeSlots((prev) =>
                        prev.includes(slot.value)
                          ? prev.filter((x) => x !== slot.value)
                          : [...prev, slot.value]
                      )
                    }
                    className={`inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-soft border border-sf-card-border text-sf-on-surface-variant'
                    }`}
                  >
                    <Clock aria-hidden="true" className="w-3 h-3" /> {slot.label}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <div>
              <label htmlFor={pinCuisineId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Món chính
              </label>
              <input
                id={pinCuisineId}
                value={pinCuisine}
                onChange={(e) => setPinCuisine(e.target.value)}
                placeholder="VD: Bánh mì, Xôi, Trà đá"
                className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
              />
            </div>
            <div>
              <label htmlFor={pinMinId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Giá tối thiểu (đ)
              </label>
              <input
                id={pinMinId}
                type="number"
                min={0}
                step={1000}
                value={pinMinPrice}
                onChange={(e) => setPinMinPrice(e.target.value)}
                className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums"
              />
            </div>
            <div>
              <label htmlFor={pinMaxId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Giá tối đa (đ)
              </label>
              <input
                id={pinMaxId}
                type="number"
                min={0}
                step={1000}
                value={pinMaxPrice}
                onChange={(e) => setPinMaxPrice(e.target.value)}
                className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums"
              />
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-xs font-semibold text-sf-on-surface-variant">
              Ảnh chụp quán / xe đẩy (tùy chọn)
            </span>
            <label
              htmlFor={pinPhotoId}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer focus-within:ring-2 focus-within:ring-sf-primary"
            >
              {pinUploading ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {pinUploading ? 'Đang tải...' : 'Chọn ảnh từ thiết bị'}
              <input
                id={pinPhotoId}
                type="file"
                accept="image/*"
                disabled={pinUploading}
                onChange={handleUploadPinPhoto}
                className="sr-only"
              />
            </label>
          </div>
          {pinPhotoUrl && (
            <img
              src={pinPhotoUrl}
              alt="Ảnh quán vỉa hè đã tải"
              className="w-28 h-20 rounded-xl object-cover border border-sf-outline-variant"
            />
          )}

          <div>
            <label htmlFor={pinDescId} className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
              Ghi chú thêm cho sinh viên
            </label>
            <textarea
              id={pinDescId}
              rows={2}
              value={pinDesc}
              onChange={(e) => setPinDesc(e.target.value)}
              placeholder="VD: Cô bán rất nhiệt tình, hay hết sớm trước 20h..."
              className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
            />
          </div>

          {pinError && <AdminErrorBanner message={pinError} />}

          <div className="flex justify-end gap-2 pt-1">
            <button
              type="button"
              disabled={pinSubmitting}
              onClick={() => setPinOpen(false)}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-semibold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={pinSubmitting}
              className="inline-flex items-center gap-1.5 px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              {pinSubmitting && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
              {pinSubmitting ? 'Đang ghim...' : 'Ghim quán ngay'}
            </button>
          </div>
        </form>
      </AccessibleModal>
    </div>
  );
};

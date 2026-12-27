import React, { useEffect, useId, useMemo, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import {
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Clock,
  ImagePlus,
  Loader2,
  LocateFixed,
  MapPin,
  MapPinPlus,
  Minus,
  Plus,
  Radio,
  Search,
  Share2,
  Star,
  Store,
  Truck,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type { CategoryItem, RestaurantSummary } from '../../types/student';
import {
  AccessibleModal,
  AdminErrorBanner,
  EmptyState,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { MapAddressPicker } from '../../components/MapAddressPicker';
import {
  formatDistance,
  formatPriceRange,
  getLiveStatusBadge,
  getPlaceImage,
  PlaceNoPhotoArtwork,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';

const TIME_SLOTS = [
  { value: 'MORNING', label: 'Sáng' },
  { value: 'LUNCH', label: 'Trưa' },
  { value: 'AFTERNOON', label: 'Chiều' },
  { value: 'EVENING', label: 'Tối' },
  { value: 'LATE_NIGHT', label: 'Đêm' },
];

function createAndroidPinIcon(active: boolean, isStreetFood: boolean) {
  const outer = active ? '#C81E1E' : isStreetFood ? '#F59E0B' : '#E11D48';
  const size = active ? 44 : 38;
  return L.divIcon({
    className: 'sfood-android-marker',
    iconSize: [size, size],
    iconAnchor: [size / 2, size],
    html: `<div style="width:${size}px;height:${size}px;border-radius:50% 50% 50% 0;transform:rotate(-45deg);background:${outer};border:2.5px solid #fff;box-shadow:0 6px 14px rgba(0,0,0,0.28);display:flex;align-items:center;justify-content:center;">
      <div style="width:${Math.round(size * 0.64)}px;height:${Math.round(size * 0.64)}px;border-radius:50%;background:#4EA926;border:2px solid #fff;transform:rotate(45deg);display:flex;align-items:center;justify-content:center;color:#fff;font-size:${active ? 13 : 11}px;font-weight:800;">S</div>
    </div>`,
  });
}

function createUserDotIcon() {
  return L.divIcon({
    className: 'sfood-user-dot',
    iconSize: [20, 20],
    iconAnchor: [10, 10],
    html: `<div style="width:20px;height:20px;border-radius:50%;background:#2563EB;border:3px solid #fff;box-shadow:0 0 0 8px rgba(37,99,235,0.22);"></div>`,
  });
}

export const StudentNearbyPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const {
    selectedUniversity,
    location,
    openUniPicker,
    requestGpsLocation,
    gpsLoading,
  } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [selectedCat, setSelectedCat] = useState('');
  const [maxPrice, setMaxPrice] = useState<number | undefined>(undefined);
  const [near500m, setNear500m] = useState(false);
  const [onlyOpen, setOnlyOpen] = useState(false);
  const [onlyStreetFood, setOnlyStreetFood] = useState(false);
  const [onlyDeal, setOnlyDeal] = useState(false);
  const [sheetSnap, setSheetSnap] = useState<'collapsed' | 'half' | 'expanded'>('half');

  const [rawPlaces, setRawPlaces] = useState<RestaurantSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedPlace, setSelectedPlace] = useState<RestaurantSummary | null>(null);
  const [reportingStatus, setReportingStatus] = useState(false);

  // Quick Pin Street Food Modal state (exact pin_street_food.png)
  const [pinOpen, setPinOpen] = useState(false);
  const [pinName, setPinName] = useState('');
  const [pinSpotType, setPinSpotType] = useState<'STREET_STALL' | 'MOBILE_CART'>('STREET_STALL');
  const [pinAddress, setPinAddress] = useState('');
  const [pinLat, setPinLat] = useState<number | undefined>(location.latitude);
  const [pinLng, setPinLng] = useState<number | undefined>(location.longitude);
  const [pinLandmark, setPinLandmark] = useState('');
  const [pinStartTime, setPinStartTime] = useState('14:00');
  const [pinEndTime, setPinEndTime] = useState('22:00');
  const [pinMinPrice, setPinMinPrice] = useState('15000');
  const [pinMaxPrice, setPinMaxPrice] = useState('30000');
  const [pinTimeSlots, setPinTimeSlots] = useState<string[]>(['AFTERNOON', 'EVENING']);
  const [pinPhotoUrl, setPinPhotoUrl] = useState('');
  const [pinUploading, setPinUploading] = useState(false);
  const [pinSubmitting, setPinSubmitting] = useState(false);
  const [pinError, setPinError] = useState('');
  const [showPinMap, setShowPinMap] = useState(false);

  const mapContainerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const markersLayerRef = useRef<L.LayerGroup | null>(null);

  const pinPhotoId = useId();

  useEffect(() => {
    studentApi
      .getCategories()
      .then((list) => setCategories(list.filter((c) => c.active !== false)))
      .catch(() => {});
  }, []);

  const loadNearby = async (lat = location.latitude, lng = location.longitude) => {
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.getNearbyPlaces({
        latitude: lat,
        longitude: lng,
        radius: near500m ? 0.5 : 5,
        type: selectedCat || undefined,
        sortBy: 'distance',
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
  }, [location.latitude, location.longitude, selectedCat, near500m]);

  const filteredPlaces = useMemo(() => {
    return rawPlaces.filter((p) => {
      if (onlyOpen && p.isOpenNow === false && p.liveStatus !== 'SELLING_NOW') return false;
      if (onlyStreetFood && p.spotType !== 'STREET_STALL' && p.spotType !== 'MOBILE_CART') {
        return false;
      }
      if (onlyDeal && !p.activeDeal) return false;
      if (near500m && p.distanceKm != null && p.distanceKm > 0.5) return false;
      if (maxPrice != null) {
        const refPrice = p.avgPricePerPerson || p.priceMin || p.priceMax;
        if (refPrice != null && refPrice > maxPrice) return false;
      }
      return true;
    });
  }, [rawPlaces, onlyOpen, onlyStreetFood, onlyDeal, near500m, maxPrice]);

  // Initialize Full-bleed Leaflet Map
  useEffect(() => {
    if (!mapContainerRef.current || mapRef.current) return;
    const map = L.map(mapContainerRef.current, {
      center: [location.latitude, location.longitude],
      zoom: 16,
      zoomControl: false,
    });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap',
      maxZoom: 19,
    }).addTo(map);
    const layer = L.layerGroup().addTo(map);
    mapRef.current = map;
    markersLayerRef.current = layer;

    const handleResize = () => {
      window.setTimeout(() => map.invalidateSize(), 120);
    };
    window.addEventListener('resize', handleResize);

    return () => {
      window.removeEventListener('resize', handleResize);
      map.remove();
      mapRef.current = null;
      markersLayerRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    map.setView([location.latitude, location.longitude], map.getZoom());
    const t = window.setTimeout(() => map.invalidateSize(), 150);
    return () => window.clearTimeout(t);
  }, [location.latitude, location.longitude]);

  useEffect(() => {
    const layer = markersLayerRef.current;
    if (!layer) return;
    layer.clearLayers();

    L.marker([location.latitude, location.longitude], { icon: createUserDotIcon() })
      .bindTooltip(location.label, { direction: 'top' })
      .addTo(layer);

    filteredPlaces.forEach((place) => {
      if (place.latitude == null || place.longitude == null) return;
      const isSelected = selectedPlace?.placeId === place.placeId;
      const isStreet = place.spotType === 'STREET_STALL' || place.spotType === 'MOBILE_CART';
      const marker = L.marker([place.latitude, place.longitude], {
        icon: createAndroidPinIcon(isSelected, isStreet),
      });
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
        isOpenNow: res?.isOpenNow ?? selectedPlace.isOpenNow,
      };
      setSelectedPlace(updated);
      setRawPlaces((prev) => prev.map((p) => (p.placeId === updated.placeId ? updated : p)));
      showSuccess(`Đã báo cáo tình trạng bán trực tiếp (+${res?.rewardPointsAdded || 3}đ)!`);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setReportingStatus(false);
    }
  };

  const handleSharePlace = (place: RestaurantSummary) => {
    const url = `${window.location.origin}/student/place/${place.placeId}`;
    if (navigator.share) {
      navigator.share({ title: place.name, url }).catch(() => {});
    } else {
      navigator.clipboard?.writeText(url);
      showSuccess('Đã sao chép đường dẫn quán ăn!');
    }
  };

  const openPinModal = () => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student/nearby')}`);
      return;
    }
    setPinLat(location.latitude);
    setPinLng(location.longitude);
    setPinAddress(selectedUniversity?.address || location.label);
    setPinError('');
    setShowPinMap(false);
    setPinOpen(true);
  };

  const handleSubmitStreetFood = async (e: React.FormEvent) => {
    e.preventDefault();
    setPinError('');
    if (!pinName.trim()) {
      setPinError('Vui lòng nhập tên quán / cô chú bán.');
      return;
    }
    if (pinLat == null || pinLng == null) {
      setPinError('Vui lòng chọn tọa độ quán.');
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
        openingHours: `${pinStartTime} - ${pinEndTime}`,
        minPrice: pinMinPrice ? Number(pinMinPrice) : undefined,
        maxPrice: pinMaxPrice ? Number(pinMaxPrice) : undefined,
        photoUrl: pinPhotoUrl || undefined,
        universityId: selectedUniversity?.id,
      });
      setPinOpen(false);
      setPinName('');
      setPinLandmark('');
      setPinPhotoUrl('');
      showSuccess(`Đã gửi duyệt quán vỉa hè "${created?.name || pinName}"!`);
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

  const handleSelectPlaceFromList = (place: RestaurantSummary) => {
    setSelectedPlace(place);
    if (place.latitude && place.longitude && mapRef.current) {
      mapRef.current.flyTo([place.latitude, place.longitude], 17, { duration: 0.35 });
    }
  };

  const searchBarText = selectedUniversity
    ? selectedUniversity.address || selectedUniversity.name
    : location.label;

  const sheetHeightClass =
    sheetSnap === 'expanded'
      ? 'h-[80%]'
      : sheetSnap === 'collapsed'
      ? 'h-[76px]'
      : 'h-[47%]';

  const renderCategoryTabs = () => (
    <div className="flex items-center gap-5 px-4 border-b border-sf-outline-variant/60 overflow-x-auto no-scrollbar shrink-0">
      <button
        type="button"
        onClick={() => setSelectedCat('')}
        className={`shrink-0 pb-2.5 text-xs font-extrabold border-b-2 transition ${
          selectedCat === ''
            ? 'border-sf-primary text-sf-primary'
            : 'border-transparent text-sf-on-surface-variant hover:text-sf-on-surface'
        }`}
      >
        Tất cả
      </button>
      {categories.slice(0, 8).map((c) => (
        <button
          key={c.categoryId}
          type="button"
          onClick={() => setSelectedCat(c.name)}
          className={`shrink-0 pb-2.5 text-xs font-bold border-b-2 transition ${
            selectedCat === c.name
              ? 'border-sf-primary text-sf-primary'
              : 'border-transparent text-sf-on-surface-variant hover:text-sf-on-surface'
          }`}
        >
          {c.name}
        </button>
      ))}
    </div>
  );

  const renderFilterChips = () => (
    <div className="flex items-center gap-2 px-4 py-2.5 overflow-x-auto lg:flex-wrap lg:overflow-visible no-scrollbar shrink-0">
      {[
        { label: 'Dưới 20K', val: 20000 },
        { label: 'Dưới 30K', val: 30000 },
        { label: 'Dưới 50K', val: 50000 },
      ].map((b) => (
        <button
          key={b.val}
          type="button"
          onClick={() => setMaxPrice((p) => (p === b.val ? undefined : b.val))}
          className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-semibold transition ${
            maxPrice === b.val
              ? 'bg-sf-primary-container text-sf-primary font-bold'
              : 'bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft'
          }`}
        >
          {b.label}
        </button>
      ))}
      <button
        type="button"
        onClick={() => setNear500m((v) => !v)}
        className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-semibold transition ${
          near500m
            ? 'bg-sf-primary-container text-sf-primary font-bold'
            : 'bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft'
        }`}
      >
        Gần &lt;500m
      </button>
      <button
        type="button"
        onClick={() => setOnlyOpen((v) => !v)}
        className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-semibold transition ${
          onlyOpen
            ? 'bg-sf-primary-container text-sf-primary font-bold'
            : 'bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft'
        }`}
      >
        Đang mở
      </button>
      <button
        type="button"
        onClick={() => setOnlyStreetFood((v) => !v)}
        className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-semibold transition ${
          onlyStreetFood
            ? 'bg-sf-primary-container text-sf-primary font-bold'
            : 'bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft'
        }`}
      >
        Vỉa hè
      </button>
      <button
        type="button"
        onClick={() => setOnlyDeal((v) => !v)}
        className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-semibold transition ${
          onlyDeal
            ? 'bg-sf-primary-container text-sf-primary font-bold'
            : 'bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft'
        }`}
      >
        Có ưu đãi
      </button>
    </div>
  );

  return (
    <div className="relative w-full h-[calc(100dvh-66px)] lg:h-[calc(100dvh-72px)] lg:flex overflow-hidden bg-sf-surface-variant">
      {/* =====================================================================
          DESKTOP SPLIT-PANE LEFT SIDEBAR (lg+)
         ===================================================================== */}
      <aside className="hidden lg:flex lg:flex-col lg:w-[430px] xl:w-[460px] shrink-0 h-full bg-sf-surface border-r border-sf-outline-variant/75 z-20 shadow-sm">
        {/* Sidebar Header & Location Picker */}
        <div className="p-4 pb-3 space-y-3 border-b border-sf-outline-variant/55 shrink-0">
          <div className="flex items-center justify-between gap-2">
            <h1 className="flex items-center gap-2 text-lg font-extrabold text-sf-on-surface">
              <span aria-hidden="true" className="sf-section-bar" />
              Khám phá quanh bạn
              <span className="ml-0.5 px-2 py-0.5 rounded-full bg-sf-soft text-sf-primary text-xs font-extrabold tabular-nums">
                {filteredPlaces.length}
              </span>
            </h1>
            <button
              type="button"
              onClick={openPinModal}
              className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-sf-primary text-white text-xs font-bold shadow-sm hover:opacity-95 transition"
            >
              <MapPinPlus aria-hidden="true" className="w-4 h-4" />
              Ghim vỉa hè
            </button>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={openUniPicker}
              className="flex-1 h-11 px-3.5 rounded-full bg-sf-bg border border-sf-outline-variant/80 flex items-center gap-2 text-left hover:border-sf-primary/60 transition min-w-0"
            >
              <MapPin aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
              <span className="flex-1 text-xs font-semibold text-sf-on-surface truncate">
                {searchBarText}
              </span>
              <Search aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant shrink-0" />
            </button>
            <button
              type="button"
              disabled={gpsLoading}
              onClick={async () => {
                const res = await requestGpsLocation();
                if (res) showSuccess('Đã định vị theo GPS của bạn.');
                else showError('Không thể truy cập GPS trình duyệt.');
              }}
              aria-label="Định vị theo GPS hiện tại"
              title="Định vị theo GPS hiện tại"
              className="w-11 h-11 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary hover:bg-sf-primary-container transition flex items-center justify-center shrink-0"
            >
              {gpsLoading ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <LocateFixed aria-hidden="true" className="w-4 h-4" />
              )}
            </button>
          </div>
        </div>

        {/* Category Underline Tabs + Filter Chips */}
        <div className="pt-2.5 shrink-0">{renderCategoryTabs()}</div>
        {renderFilterChips()}

        {/* Scrollable Place List */}
        <div className="flex-1 overflow-y-auto px-4 pb-4 space-y-2.5 border-t border-sf-outline-variant/45 pt-3">
          {error && <AdminErrorBanner message={error} onRetry={() => loadNearby()} />}
          {loading ? (
            <LoadingSpinner label="Đang quét quán quanh bạn..." />
          ) : filteredPlaces.length === 0 ? (
            <EmptyState
              title="Chưa có quán nào quanh đây"
              subtitle="Thử bỏ bớt bộ lọc hoặc ghim quán vỉa hè mới lên bản đồ."
            />
          ) : (
            filteredPlaces.map((p) => (
              <StudentPlaceHorizontalCard
                key={p.placeId}
                place={p}
                selected={selectedPlace?.placeId === p.placeId}
                onClick={() => handleSelectPlaceFromList(p)}
              />
            ))
          )}
        </div>
      </aside>

      {/* =====================================================================
          MAP VIEWPORT (Full-screen on Mobile, Right Flex-1 Pane on Desktop)
         ===================================================================== */}
      <div className="relative w-full h-full lg:flex-1 lg:min-w-0">
        {/* Full-bleed Leaflet Map (exact nearby.png) */}
        <div
          ref={mapContainerRef}
          role="region"
          aria-label="Bản đồ quán ăn gần đây"
          className="absolute inset-0 w-full h-full z-0"
        />

        {/* Mobile Floating White Top Search Pill (exact nearby.png, hidden on Desktop) */}
        <div className="lg:hidden absolute top-3 left-3.5 right-3.5 z-[400] max-w-lg mx-auto">
          <button
            type="button"
            onClick={openUniPicker}
            className="w-full h-12 px-4 rounded-full bg-sf-surface/95 backdrop-blur-md shadow-[0_4px_18px_rgba(0,0,0,0.14)] border border-sf-outline-variant/60 flex items-center gap-2.5 text-left hover:border-sf-primary/50 transition"
          >
            <MapPin aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
            <span className="flex-1 text-sm font-semibold text-sf-on-surface truncate">
              {searchBarText}
            </span>
            <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
          </button>
        </div>

        {/* Desktop Floating Map Controls (Zoom In/Out + Re-center GPS) */}
        <div className="hidden lg:flex flex-col gap-2 absolute top-4 right-4 z-[400]">
          <div className="rounded-2xl bg-sf-surface/95 backdrop-blur-md border border-sf-outline-variant/75 shadow-lg overflow-hidden flex flex-col">
            <button
              type="button"
              aria-label="Phóng to bản đồ"
              onClick={() => mapRef.current?.zoomIn()}
              className="w-10 h-10 flex items-center justify-center text-sf-on-surface hover:bg-sf-surface-variant border-b border-sf-outline-variant/60 transition"
            >
              <Plus aria-hidden="true" className="w-4 h-4" />
            </button>
            <button
              type="button"
              aria-label="Thu nhỏ bản đồ"
              onClick={() => mapRef.current?.zoomOut()}
              className="w-10 h-10 flex items-center justify-center text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <Minus aria-hidden="true" className="w-4 h-4" />
            </button>
          </div>
          <button
            type="button"
            disabled={gpsLoading}
            onClick={async () => {
              const res = await requestGpsLocation();
              if (res) showSuccess('Đã định vị theo GPS của bạn.');
              else showError('Không thể truy cập GPS trình duyệt.');
            }}
            aria-label="Về vị trí hiện tại"
            className="w-10 h-10 rounded-2xl bg-sf-surface/95 backdrop-blur-md border border-sf-outline-variant/75 text-sf-primary shadow-lg flex items-center justify-center hover:bg-sf-soft transition"
          >
            {gpsLoading ? (
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
            ) : (
              <LocateFixed aria-hidden="true" className="w-4 h-4" />
            )}
          </button>
        </div>

        {/* Floating Loading Indicator */}
        {loading && (
          <div className="absolute top-16 lg:top-4 left-1/2 -translate-x-1/2 z-[400] px-3.5 py-1.5 rounded-full bg-sf-surface/95 shadow text-xs font-bold text-sf-on-surface inline-flex items-center gap-2 border border-sf-outline-variant/60">
            <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin text-sf-primary" />
            Đang quét quán gần đây...
          </div>
        )}

        {/* ===== CASE A: Quick Info Sheet (Bottom Sheet on Mobile, Floating Preview Card on Desktop!) ===== */}
        {selectedPlace ? (
          <div className="absolute bottom-0 left-0 right-0 z-[450] max-w-xl mx-auto lg:bottom-5 lg:left-5 lg:right-auto lg:w-[400px] lg:max-w-none lg:mx-0">
            {/* Mobile Floating Action Row right above sheet */}
            <div className="lg:hidden flex items-center justify-end gap-2.5 px-4 pb-3">
              <button
                type="button"
                onClick={openPinModal}
                className="inline-flex items-center gap-2 h-12 px-5 rounded-full bg-sf-primary text-white text-sm font-bold shadow-[0_8px_20px_rgba(200,30,30,0.45)] hover:opacity-95 transition"
              >
                <MapPinPlus aria-hidden="true" className="w-5 h-5" />
                Ghim vỉa hè
              </button>
              <button
                type="button"
                disabled={gpsLoading}
                onClick={async () => {
                  const res = await requestGpsLocation();
                  if (res) showSuccess('Đã định vị theo GPS của bạn.');
                  else showError('Không thể truy cập GPS trình duyệt.');
                }}
                aria-label="Về vị trí hiện tại"
                className="w-12 h-12 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary shadow-lg flex items-center justify-center"
              >
                {gpsLoading ? (
                  <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin" />
                ) : (
                  <LocateFixed aria-hidden="true" className="w-5 h-5" />
                )}
              </button>
            </div>

            <div className="rounded-t-[28px] lg:rounded-[26px] bg-sf-surface border-t lg:border border-sf-outline-variant/70 shadow-[0_-10px_32px_rgba(0,0,0,0.16)] lg:shadow-[0_18px_40px_rgba(0,0,0,0.22)] px-4 pt-2.5 lg:pt-4 pb-5 lg:pb-4 space-y-3">
              {/* Drag handle (Mobile only) */}
              <div className="flex justify-center lg:hidden">
                <span className="w-11 h-1 rounded-full bg-sf-outline-variant" />
              </div>

              {/* Rounded Hero Photo with exact overlay pills from detail.png */}
              <div className="relative h-44 rounded-[20px] overflow-hidden bg-sf-surface-variant">
                {getPlaceImage(selectedPlace) ? (
                  <img
                    src={getPlaceImage(selectedPlace)}
                    alt={selectedPlace.name}
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <PlaceNoPhotoArtwork />
                )}

                {/* Top-left category pill */}
                <span className="absolute top-3 left-3 px-3 py-1 rounded-full bg-white/95 text-[#161816] text-xs font-bold shadow-sm">
                  {selectedPlace.type || selectedPlace.cuisine || 'Quán sinh viên'}
                </span>

                {/* Top-right Share + Close circles */}
                <div className="absolute top-3 right-3 flex items-center gap-2">
                  <button
                    type="button"
                    aria-label="Chia sẻ quán"
                    onClick={() => handleSharePlace(selectedPlace)}
                    className="w-9 h-9 rounded-full bg-white/95 text-[#161816] flex items-center justify-center shadow-sm hover:scale-105 transition"
                  >
                    <Share2 aria-hidden="true" className="w-4 h-4" />
                  </button>
                  <button
                    type="button"
                    aria-label="Đóng thẻ quán"
                    onClick={() => setSelectedPlace(null)}
                    className="w-9 h-9 rounded-full bg-white/95 text-[#161816] flex items-center justify-center shadow-sm hover:scale-105 transition"
                  >
                    <X aria-hidden="true" className="w-4 h-4" />
                  </button>
                </div>

                {/* Bottom-left green status pill */}
                <span
                  className="absolute bottom-3 left-3 px-3 py-1 rounded-full text-xs font-bold shadow-sm"
                  style={{
                    backgroundColor: 'rgba(255,255,255,0.95)',
                    color: getLiveStatusBadge(selectedPlace).bg,
                  }}
                >
                  {getLiveStatusBadge(selectedPlace).label}
                </span>
              </div>

              {/* Info block matching detail.png */}
              <div className="space-y-1.5">
                <div className="flex items-center justify-between gap-2">
                  <h2 className="text-lg font-extrabold text-sf-on-surface truncate">
                    {selectedPlace.name}
                  </h2>
                  <CheckCircle2 aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
                </div>

                <div className="flex items-center gap-2 text-xs tabular-nums">
                  <span className="inline-flex items-center gap-1 font-extrabold text-sf-on-surface">
                    <Star aria-hidden="true" className="w-4 h-4 fill-amber-400 text-amber-500" />
                    {Number(selectedPlace.rating || 4.0).toFixed(1).replace('.', ',')}
                  </span>
                  <span className="text-sf-on-surface-variant">
                    ({selectedPlace.totalReviews || 0} đánh giá)
                  </span>
                  {selectedPlace.distanceKm != null && (
                    <span className="font-bold text-sf-primary">
                      • {formatDistance(selectedPlace.distanceKm)}
                    </span>
                  )}
                </div>

                <p className="text-xs text-sf-on-surface-variant flex items-center gap-1.5 truncate">
                  <MapPin aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                  <span className="truncate">
                    {selectedPlace.address || selectedPlace.landmarkHint || 'Đang cập nhật địa chỉ'}
                  </span>
                </p>

                {/* Soft blush price pill (exact detail.png!) */}
                <div className="pt-0.5">
                  <span className="inline-block px-3.5 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-on-primary-container tabular-nums">
                    Khoảng giá:{' '}
                    {formatPriceRange(
                      selectedPlace.priceMin,
                      selectedPlace.priceMax,
                      selectedPlace.avgPricePerPerson
                    )}
                  </span>
                </div>

                {/* Compact live status quick chips */}
                <div className="flex flex-wrap items-center gap-1.5 pt-1">
                  <span className="inline-flex items-center gap-1 text-[11px] font-semibold text-sf-on-surface-variant mr-1">
                    <Radio aria-hidden="true" className="w-3 h-3 text-sf-primary" /> Báo bán (+3đ):
                  </span>
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('SELLING_NOW')}
                    className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-100 transition"
                  >
                    Đang bán
                  </button>
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('SOLD_OUT')}
                    className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-amber-50 text-amber-800 border border-amber-200 hover:bg-amber-100 transition"
                  >
                    Hết món
                  </button>
                  <button
                    type="button"
                    disabled={reportingStatus}
                    onClick={() => handleReportLiveStatus('CLOSED_TODAY')}
                    className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-red-50 text-red-700 border border-red-200 hover:bg-red-100 transition"
                  >
                    Nghỉ
                  </button>
                </div>
              </div>

              {/* 2 Side-by-side Pill Action Buttons (exact detail.png!) */}
              <div className="grid grid-cols-5 gap-2.5 pt-1">
                <a
                  href={`https://www.google.com/maps/dir/?api=1&destination=${selectedPlace.latitude},${selectedPlace.longitude}`}
                  target="_blank"
                  rel="noreferrer"
                  className="col-span-2 h-12 rounded-2xl border-2 border-sf-primary text-sf-primary text-sm font-extrabold flex items-center justify-center hover:bg-sf-soft transition"
                >
                  Chỉ đường
                </a>
                <Link
                  to={`/student/place/${selectedPlace.placeId}`}
                  className="col-span-3 h-12 rounded-2xl bg-sf-primary text-white text-sm font-extrabold flex items-center justify-center shadow-md hover:opacity-95 transition"
                >
                  Xem chi tiết quán
                </Link>
              </div>
            </div>
          </div>
        ) : (
          /* ===== CASE B: Mobile Draggable Explore Around Bottom Sheet (exact nearby.png, hidden on Desktop!) ===== */
          <div
            className={`lg:hidden absolute bottom-0 left-0 right-0 z-[430] max-w-2xl mx-auto flex flex-col transition-all duration-300 ${sheetHeightClass}`}
          >
            {/* Floating "+ Ghim vỉa hè" + GPS button anchored directly above bottom sheet */}
            <div className="flex items-center justify-end gap-2.5 px-4 pb-3 shrink-0">
              <button
                type="button"
                onClick={openPinModal}
                className="inline-flex items-center gap-2 h-12 px-5 rounded-full bg-sf-primary text-white text-sm font-bold shadow-[0_8px_20px_rgba(200,30,30,0.45)] hover:opacity-95 transition"
              >
                <MapPinPlus aria-hidden="true" className="w-5 h-5" />
                Ghim vỉa hè
              </button>
              <button
                type="button"
                disabled={gpsLoading}
                onClick={async () => {
                  const res = await requestGpsLocation();
                  if (res) showSuccess('Đã định vị theo GPS của bạn.');
                  else showError('Không thể truy cập GPS trình duyệt.');
                }}
                aria-label="Về vị trí hiện tại"
                className="w-12 h-12 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary shadow-lg flex items-center justify-center"
              >
                {gpsLoading ? (
                  <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin" />
                ) : (
                  <LocateFixed aria-hidden="true" className="w-5 h-5" />
                )}
              </button>
            </div>

            {/* White Rounded-Top Sheet */}
            <div className="flex-1 min-h-0 rounded-t-[28px] bg-sf-surface border-t border-sf-outline-variant/65 shadow-[0_-10px_30px_rgba(0,0,0,0.12)] flex flex-col overflow-hidden">
              {/* Sheet Handle + Header */}
              <div className="px-4 pt-2.5 pb-2 shrink-0 space-y-2">
                <div className="flex justify-center">
                  <span className="w-11 h-1 rounded-full bg-sf-outline-variant" />
                </div>

                <div className="flex items-center justify-between gap-2">
                  <h1 className="flex items-center gap-2 text-base font-extrabold text-sf-on-surface">
                    <span aria-hidden="true" className="sf-section-bar" />
                    Khám phá xung quanh
                  </h1>
                  <button
                    type="button"
                    aria-label={sheetSnap === 'expanded' ? 'Thu nhỏ danh sách' : 'Mở rộng danh sách'}
                    onClick={() =>
                      setSheetSnap((s) =>
                        s === 'half' ? 'expanded' : s === 'expanded' ? 'collapsed' : 'half'
                      )
                    }
                    className="p-1.5 rounded-full text-sf-on-surface hover:bg-sf-surface-variant"
                  >
                    {sheetSnap === 'expanded' ? (
                      <ChevronDown aria-hidden="true" className="w-5 h-5" />
                    ) : (
                      <ChevronUp aria-hidden="true" className="w-5 h-5" />
                    )}
                  </button>
                </div>
              </div>

              {sheetSnap !== 'collapsed' && (
                <>
                  {renderCategoryTabs()}
                  {renderFilterChips()}

                  {/* Scrollable Place Cards */}
                  <div className="flex-1 overflow-y-auto px-4 pb-4 space-y-2.5">
                    {error && <AdminErrorBanner message={error} onRetry={() => loadNearby()} />}
                    {loading ? (
                      <LoadingSpinner />
                    ) : filteredPlaces.length === 0 ? (
                      <EmptyState
                        title="Chưa có quán nào quanh đây"
                        subtitle="Thử bỏ bớt bộ lọc hoặc ghim quán vỉa hè mới lên bản đồ."
                      />
                    ) : (
                      filteredPlaces.map((p) => (
                        <StudentPlaceHorizontalCard
                          key={p.placeId}
                          place={p}
                          onClick={() => handleSelectPlaceFromList(p)}
                        />
                      ))
                    )}
                  </div>
                </>
              )}
            </div>
          </div>
        )}
      </div>

      {/* ===== Quick Pin Street Food Modal (exact pin_street_food.png!) ===== */}
      <AccessibleModal
        open={pinOpen}
        onClose={() => {
          if (!pinSubmitting) setPinOpen(false);
        }}
        title="Thêm quán ăn lên bản đồ"
        maxWidthClass="max-w-lg"
      >
        <form onSubmit={handleSubmitStreetFood} className="space-y-4">
          {/* Blush reward callout banner matching pin_street_food.png */}
          <div className="rounded-2xl bg-sf-soft border border-sf-card-border p-3.5 flex items-start gap-3">
            <div className="w-11 h-11 rounded-2xl bg-sf-primary text-white flex items-center justify-center shrink-0">
              <MapPinPlus aria-hidden="true" className="w-5 h-5" />
            </div>
            <div>
              <p className="text-sm font-extrabold text-sf-on-primary-container">
                Gửi nhanh 15 giây • +25 điểm khi được duyệt
              </p>
              <p className="text-xs text-sf-on-surface-variant mt-0.5 leading-relaxed">
                Quán vỉa hè, xe đẩy bạn thêm sẽ hiển thị lên bản đồ sinh viên sau khi Admin kiểm duyệt.
              </p>
            </div>
          </div>

          {/* Address card */}
          <div className="space-y-1.5">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold text-sf-on-surface-variant">Địa chỉ quán</span>
              <button
                type="button"
                onClick={() => setShowPinMap((v) => !v)}
                className="text-xs font-bold text-sf-primary hover:underline"
              >
                {showPinMap ? 'Ẩn bản đồ chọn ghim' : 'Chỉnh ghim trên bản đồ'}
              </button>
            </div>
            <div className="p-3 rounded-2xl border border-sf-outline-variant bg-sf-surface flex items-center gap-2.5 text-xs">
              <LocateFixed aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
              <span className="text-sf-on-surface font-medium line-clamp-2">
                {pinAddress || `${pinLat?.toFixed(5)}, ${pinLng?.toFixed(5)}`}
              </span>
            </div>
            {showPinMap && (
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
            )}
          </div>

          {/* Loại điểm bán — 2 cards matching pin_street_food.png */}
          <div className="space-y-1.5">
            <span className="block text-sm font-extrabold text-sf-on-surface">Loại điểm bán</span>
            <div className="grid grid-cols-2 gap-2.5">
              <button
                type="button"
                onClick={() => setPinSpotType('STREET_STALL')}
                className={`p-3 rounded-2xl border-2 text-left flex items-center gap-2.5 transition ${
                  pinSpotType === 'STREET_STALL'
                    ? 'border-sf-primary bg-sf-soft'
                    : 'border-sf-outline-variant bg-sf-surface'
                }`}
              >
                <Store
                  aria-hidden="true"
                  className={`w-5 h-5 shrink-0 ${
                    pinSpotType === 'STREET_STALL' ? 'text-sf-primary' : 'text-sf-on-surface-variant'
                  }`}
                />
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface">Quán vỉa hè</p>
                  <p className="text-[10px] text-sf-on-surface-variant truncate">Ghế nhựa, sạp nhỏ</p>
                </div>
              </button>

              <button
                type="button"
                onClick={() => setPinSpotType('MOBILE_CART')}
                className={`p-3 rounded-2xl border-2 text-left flex items-center gap-2.5 transition ${
                  pinSpotType === 'MOBILE_CART'
                    ? 'border-sf-primary bg-sf-soft'
                    : 'border-sf-outline-variant bg-sf-surface'
                }`}
              >
                <Truck
                  aria-hidden="true"
                  className={`w-5 h-5 shrink-0 ${
                    pinSpotType === 'MOBILE_CART' ? 'text-sf-primary' : 'text-sf-on-surface-variant'
                  }`}
                />
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface">Xe đẩy theo giờ</p>
                  <p className="text-[10px] text-sf-on-surface-variant truncate">Bán theo khung giờ</p>
                </div>
              </button>
            </div>
          </div>

          {/* Inputs */}
          <input
            required
            aria-label="Tên quán hoặc cô chú bán"
            value={pinName}
            onChange={(e) => setPinName(e.target.value)}
            placeholder="Tên quán / Cô chú bán *"
            className="w-full px-4 py-3 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          />
          <input
            aria-label="Mốc dễ nhận biết gần quán"
            value={pinLandmark}
            onChange={(e) => setPinLandmark(e.target.value)}
            placeholder="Mốc dễ nhận biết (không cần số nhà)"
            className="w-full px-4 py-3 text-base sm:text-sm rounded-2xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          />

          {/* Khung giờ bán */}
          <div className="space-y-2.5">
            <span className="block text-sm font-extrabold text-sf-on-surface">Khung giờ bán</span>
            <div className="grid grid-cols-2 gap-3">
              <div className="px-3 py-2 rounded-2xl border border-sf-outline-variant bg-sf-surface flex items-center gap-2">
                <Clock aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <input
                  type="time"
                  aria-label="Giờ bắt đầu"
                  value={pinStartTime}
                  onChange={(e) => setPinStartTime(e.target.value)}
                  className="w-full bg-transparent text-sm font-bold text-sf-on-surface focus:outline-none tabular-nums"
                />
              </div>
              <div className="px-3 py-2 rounded-2xl border border-sf-outline-variant bg-sf-surface flex items-center gap-2">
                <Clock aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <input
                  type="time"
                  aria-label="Giờ nghỉ bán"
                  value={pinEndTime}
                  onChange={(e) => setPinEndTime(e.target.value)}
                  className="w-full bg-transparent text-sm font-bold text-sf-on-surface focus:outline-none tabular-nums"
                />
              </div>
            </div>
            <div className="flex flex-wrap gap-2">
              {TIME_SLOTS.map((s) => {
                const active = pinTimeSlots.includes(s.value);
                return (
                  <button
                    key={s.value}
                    type="button"
                    onClick={() =>
                      setPinTimeSlots((prev) =>
                        prev.includes(s.value)
                          ? prev.filter((x) => x !== s.value)
                          : [...prev, s.value]
                      )
                    }
                    className={`px-4 py-1.5 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary-container text-sf-primary'
                        : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface'
                    }`}
                  >
                    {s.label}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Mức giá sinh viên */}
          <div className="space-y-2">
            <span className="block text-sm font-extrabold text-sf-on-surface">Mức giá sinh viên</span>
            <div className="grid grid-cols-2 gap-3">
              <div className="px-3.5 py-2.5 rounded-2xl border border-sf-outline-variant bg-sf-surface flex items-center justify-between gap-2">
                <input
                  type="number"
                  min={0}
                  step={1000}
                  aria-label="Giá từ"
                  value={pinMinPrice}
                  onChange={(e) => setPinMinPrice(e.target.value)}
                  className="w-full bg-transparent text-sm font-bold text-sf-on-surface focus:outline-none tabular-nums"
                />
                <span className="text-xs text-sf-on-surface-variant shrink-0">Đồng</span>
              </div>
              <div className="px-3.5 py-2.5 rounded-2xl border border-sf-outline-variant bg-sf-surface flex items-center justify-between gap-2">
                <input
                  type="number"
                  min={0}
                  step={1000}
                  aria-label="Giá đến"
                  value={pinMaxPrice}
                  onChange={(e) => setPinMaxPrice(e.target.value)}
                  className="w-full bg-transparent text-sm font-bold text-sf-on-surface focus:outline-none tabular-nums"
                />
                <span className="text-xs text-sf-on-surface-variant shrink-0">Đồng</span>
              </div>
            </div>
          </div>

          {/* Optional photo */}
          <div className="flex items-center justify-between">
            <span className="text-xs text-sf-on-surface-variant">Ảnh chụp quán (tùy chọn)</span>
            <label
              htmlFor={pinPhotoId}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft text-sf-primary text-xs font-bold cursor-pointer"
            >
              {pinUploading ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {pinPhotoUrl ? 'Đổi ảnh' : 'Thêm ảnh'}
              <input
                id={pinPhotoId}
                type="file"
                accept="image/*"
                disabled={pinUploading}
                onChange={async (e) => {
                  const f = e.target.files?.[0];
                  if (!f) return;
                  setPinUploading(true);
                  try {
                    setPinPhotoUrl(await studentApi.uploadMedia(f, 'street-food'));
                  } catch (err) {
                    showError(extractErrorMessage(err));
                  } finally {
                    setPinUploading(false);
                    e.target.value = '';
                  }
                }}
                className="sr-only"
              />
            </label>
          </div>

          {pinError && <AdminErrorBanner message={pinError} />}

          {/* Full-width solid red pill CTA (exact pin_street_food.png) */}
          <button
            type="submit"
            disabled={pinSubmitting}
            className="w-full h-12 rounded-2xl bg-sf-primary text-white text-sm font-extrabold shadow-md hover:opacity-95 disabled:opacity-50 transition"
          >
            {pinSubmitting ? 'Đang gửi duyệt...' : 'Gửi duyệt lên bản đồ'}
          </button>
        </form>
      </AccessibleModal>
    </div>
  );
};

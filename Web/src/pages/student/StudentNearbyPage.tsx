import React, { useEffect, useId, useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import * as maplibregl from 'maplibre-gl';
import 'maplibre-gl/dist/maplibre-gl.css';
import {
  ChevronDown,
  ChevronUp,
  Clock,
  GraduationCap,
  ImagePlus,
  Info,
  Loader2,
  LocateFixed,
  MapPin,
  MapPinPlus,
  Minus,
  Plus,
  RotateCcw,
  SlidersHorizontal,
  Star,
  Store,
  Truck,
  Wallet,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import { useTheme } from '../../context/ThemeContext';
import type { CategoryItem, MapPlacePreview, RestaurantSummary } from '../../types/student';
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
  getPlaceImage,
  PlaceNoPhotoArtwork,
} from '../../components/student/PlaceCard';
import { NearbyPlacePreviewCard } from '../../components/student/NearbyPlacePreviewCard';
import { CategoryDbIcon } from '../../components/student/CategoryDbIcon';
import {
  buildImmediatePreviewFromSummary,
  computePlaceDistanceKm,
  evaluateReliableOpenStatus,
  formatShortPricePill,
  loadHybridMapPlacePreview,
  matchesNearbyBudget,
  NEARBY_BUDGET_OPTIONS,
  NEARBY_RADIUS_OPTIONS,
  patchCachedPreviewLiveStatus,
  resolveEffectiveAveragePrice,
  type NearbyBudgetId,
} from '../../utils/nearbyMapHelpers';
import {
  createGeoJsonCircleFeature,
  ensureMapLibreWorker,
  getMapLibreStyleUrl,
} from '../../utils/mapLibreConfig';

const TIME_SLOTS = [
  { value: 'MORNING', label: 'Sáng' },
  { value: 'LUNCH', label: 'Trưa' },
  { value: 'AFTERNOON', label: 'Chiều' },
  { value: 'EVENING', label: 'Tối' },
  { value: 'LATE_NIGHT', label: 'Đêm' },
];

const RADIUS_SOURCE_ID = 'sfood-search-radius-src';
const RADIUS_FILL_LAYER_ID = 'sfood-search-radius-fill';
const RADIUS_LINE_LAYER_ID = 'sfood-search-radius-line';

type NearbySortId = 'distance' | 'rating' | 'price_asc';

function escapeHtml(raw: string): string {
  return raw
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function createPricePillMarkerElement(params: {
  priceLabel: string;
  ratingLabel: string;
  isSelected: boolean;
  isStreetFood: boolean;
  isVerifiedOpen: boolean;
  tooltipHtml: string;
  onClick: () => void;
}): HTMLDivElement {
  const { priceLabel, ratingLabel, isSelected, isStreetFood, isVerifiedOpen, tooltipHtml, onClick } =
    params;
  const displayText = escapeHtml(priceLabel || ratingLabel || 'Quán');
  const bg = isSelected ? '#DC2626' : isStreetFood ? '#D97706' : '#111827';
  const border = isSelected ? '#FFFFFF' : 'rgba(255,255,255,0.92)';
  const scale = isSelected ? 'transform:scale(1.12);' : '';
  const openDot = isVerifiedOpen
    ? `<span style="width:6px;height:6px;border-radius:9999px;background:#34D399;flex-shrink:0;"></span>`
    : '';

  const wrapper = document.createElement('div');
  wrapper.style.position = 'relative';
  wrapper.style.cursor = 'pointer';
  wrapper.style.userSelect = 'none';
  wrapper.style.zIndex = isSelected ? '1000' : '120';
  wrapper.innerHTML = `<div style="display:flex;flex-direction:column;align-items:center;${scale}transition:transform .15s ease;">
    <div style="display:inline-flex;align-items:center;gap:4px;padding:4px 9px;border-radius:9999px;background:${bg};color:#FFFFFF;border:2px solid ${border};box-shadow:0 6px 16px rgba(15,23,42,0.42);font-size:11px;font-weight:800;line-height:1;white-space:nowrap;font-variant-numeric:tabular-nums;">
      ${openDot}
      <span>${displayText}</span>
    </div>
    <div style="width:0;height:0;border-left:5px solid transparent;border-right:5px solid transparent;border-top:6px solid ${bg};margin-top:-1px;"></div>
  </div>`;

  const tip = document.createElement('div');
  tip.style.position = 'absolute';
  tip.style.left = '50%';
  tip.style.bottom = 'calc(100% + 6px)';
  tip.style.transform = 'translateX(-50%)';
  tip.style.pointerEvents = 'none';
  tip.style.display = 'none';
  tip.style.whiteSpace = 'nowrap';
  tip.style.padding = '6px 10px';
  tip.style.borderRadius = '10px';
  tip.style.background = '#111827';
  tip.style.color = '#F9FAFB';
  tip.style.border = '1px solid rgba(255,255,255,0.16)';
  tip.style.boxShadow = '0 10px 24px rgba(15,23,42,0.4)';
  tip.style.zIndex = '2000';
  tip.innerHTML = tooltipHtml;
  wrapper.appendChild(tip);

  wrapper.addEventListener('mouseenter', () => {
    tip.style.display = 'block';
    wrapper.style.zIndex = '1500';
  });
  wrapper.addEventListener('mouseleave', () => {
    tip.style.display = 'none';
    wrapper.style.zIndex = isSelected ? '1000' : '120';
  });
  wrapper.addEventListener('click', (e) => {
    e.stopPropagation();
    onClick();
  });

  return wrapper;
}

function createCampusAnchorElement(shortName: string): HTMLDivElement {
  const safeName = escapeHtml(shortName.slice(0, 14) || 'Trường');
  const el = document.createElement('div');
  el.style.pointerEvents = 'none';
  el.style.zIndex = '500';
  el.innerHTML = `<div style="display:flex;flex-direction:column;align-items:center;">
    <div style="display:inline-flex;align-items:center;gap:5px;padding:5px 10px;border-radius:9999px;background:#2563EB;color:#FFFFFF;border:2.5px solid #FFFFFF;box-shadow:0 8px 20px rgba(37,99,235,0.45);font-size:11px;font-weight:800;white-space:nowrap;">
      <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
      <span>${safeName}</span>
    </div>
    <div style="width:0;height:0;border-left:5px solid transparent;border-right:5px solid transparent;border-top:6px solid #2563EB;margin-top:-1px;"></div>
  </div>`;
  return el;
}

function createUserDotElement(): HTMLDivElement {
  const el = document.createElement('div');
  el.style.width = '18px';
  el.style.height = '18px';
  el.style.borderRadius = '9999px';
  el.style.background = '#2563EB';
  el.style.border = '3px solid #FFFFFF';
  el.style.boxShadow = '0 0 0 8px rgba(37,99,235,0.28)';
  el.style.pointerEvents = 'none';
  return el;
}

export const StudentNearbyPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { isDark } = useTheme();
  const {
    selectedUniversity,
    location,
    openUniPicker,
    requestGpsLocation,
    gpsLoading,
  } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const hasCampusCoords =
    selectedUniversity?.latitude != null &&
    selectedUniversity?.longitude != null &&
    (selectedUniversity.latitude !== 0 || selectedUniversity.longitude !== 0);

  // Anchor mode: CAMPUS (quanh trường đã chọn) vs USER (vị trí GPS hiện tại)
  const [anchorMode, setAnchorMode] = useState<'CAMPUS' | 'USER'>(
    hasCampusCoords ? 'CAMPUS' : 'USER'
  );
  const [radiusKm, setRadiusKm] = useState<number>(2);
  const [budgetId, setBudgetId] = useState<NearbyBudgetId>('ALL');
  const [selectedCat, setSelectedCat] = useState<string>('');
  const [onlyOpenReliable, setOnlyOpenReliable] = useState<boolean>(false);
  const [onlyStreetFood, setOnlyStreetFood] = useState<boolean>(false);
  const [onlyDeal, setOnlyDeal] = useState<boolean>(false);
  const [sortBy, setSortBy] = useState<NearbySortId>('distance');
  const [sheetSnap, setSheetSnap] = useState<'collapsed' | 'half' | 'expanded'>('half');

  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [rawPlaces, setRawPlaces] = useState<RestaurantSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // MapLibre style readiness counter (re-syncs radius GeoJSON layers whenever style changes)
  const [styleRevision, setStyleRevision] = useState(0);

  // Selected Place + Instant Preview state
  const [selectedPlace, setSelectedPlace] = useState<RestaurantSummary | null>(null);
  const [selectedPreview, setSelectedPreview] = useState<MapPlacePreview | null>(null);
  const [previewLoading, setPreviewLoading] = useState(false);
  const [reportingStatus, setReportingStatus] = useState(false);

  // Quick Pin Street Food Modal state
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
  const mapRef = useRef<maplibregl.Map | null>(null);
  const markersRef = useRef<maplibregl.Marker[]>([]);
  const currentStyleRef = useRef<string>('');
  const previewReqIdRef = useRef<number>(0);

  const pinPhotoId = useId();

  useEffect(() => {
    if (hasCampusCoords) {
      setAnchorMode('CAMPUS');
    } else {
      setAnchorMode('USER');
    }
  }, [selectedUniversity?.id, hasCampusCoords]);

  const isCampusActive = anchorMode === 'CAMPUS' && hasCampusCoords;
  const anchorLat = isCampusActive ? selectedUniversity!.latitude! : location.latitude;
  const anchorLng = isCampusActive ? selectedUniversity!.longitude! : location.longitude;
  const anchorLabel = isCampusActive
    ? selectedUniversity!.shortName || selectedUniversity!.name
    : location.label;

  useEffect(() => {
    studentApi
      .getCategories()
      .then((list) => setCategories(list.filter((c) => c.active !== false)))
      .catch(() => {});
  }, []);

  const loadNearby = async () => {
    setLoading(true);
    setError('');
    try {
      const fetchRadius = Math.max(radiusKm, 3);
      const res = await studentApi.getNearbyPlaces({
        latitude: anchorLat,
        longitude: anchorLng,
        radius: fetchRadius,
        universityId: isCampusActive ? selectedUniversity?.id : undefined,
        sortBy: 'distance',
        page: 0,
        size: 60,
      });
      setRawPlaces(res?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNearby();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [anchorLat, anchorLng, radiusKm, isCampusActive, selectedUniversity?.id]);

  const enrichedPlaces = useMemo(() => {
    return rawPlaces.map((p) => {
      const dist = computePlaceDistanceKm(p, anchorLat, anchorLng);
      const openEval = evaluateReliableOpenStatus(p);
      const avgPrice = resolveEffectiveAveragePrice(p);
      return {
        place: { ...p, distanceKm: dist },
        dist,
        openEval,
        avgPrice,
      };
    });
  }, [rawPlaces, anchorLat, anchorLng]);

  const verifiedOpenCountInRadius = useMemo(() => {
    return enrichedPlaces.filter(({ dist, openEval }) => {
      if (dist != null && dist > radiusKm) return false;
      return openEval.hasReliableHours && openEval.isVerifiedOpen;
    }).length;
  }, [enrichedPlaces, radiusKm]);

  const filteredPlaces = useMemo(() => {
    const matched = enrichedPlaces.filter(({ place, dist, openEval }) => {
      if (dist != null && dist > radiusKm) return false;
      if (selectedCat) {
        const needle = selectedCat.toLowerCase();
        const catMatch =
          (place.categoryNames || []).some((c) => c.toLowerCase().includes(needle)) ||
          (place.cuisine || '').toLowerCase().includes(needle) ||
          (place.type || '').toLowerCase().includes(needle) ||
          place.name.toLowerCase().includes(needle);
        if (!catMatch) return false;
      }
      if (!matchesNearbyBudget(place, budgetId)) return false;
      if (onlyOpenReliable && !(openEval.hasReliableHours && openEval.isVerifiedOpen)) {
        return false;
      }
      if (onlyStreetFood && place.spotType !== 'STREET_STALL' && place.spotType !== 'MOBILE_CART') {
        return false;
      }
      if (onlyDeal && !place.activeDeal) return false;
      return true;
    });

    matched.sort((a, b) => {
      if (sortBy === 'rating') {
        const diff = (b.place.rating || 0) - (a.place.rating || 0);
        if (diff !== 0) return diff;
        return (b.place.totalReviews || 0) - (a.place.totalReviews || 0);
      }
      if (sortBy === 'price_asc') {
        const pa = a.avgPrice ?? Number.MAX_SAFE_INTEGER;
        const pb = b.avgPrice ?? Number.MAX_SAFE_INTEGER;
        if (pa !== pb) return pa - pb;
      }
      const da = a.dist ?? Number.MAX_SAFE_INTEGER;
      const db = b.dist ?? Number.MAX_SAFE_INTEGER;
      return da - db;
    });

    return matched.map((m) => m.place);
  }, [
    enrichedPlaces,
    radiusKm,
    selectedCat,
    budgetId,
    onlyOpenReliable,
    onlyStreetFood,
    onlyDeal,
    sortBy,
  ]);

  const hasActiveFilters =
    budgetId !== 'ALL' ||
    selectedCat !== '' ||
    onlyOpenReliable ||
    onlyStreetFood ||
    onlyDeal ||
    sortBy !== 'distance';

  const resetFilters = () => {
    setBudgetId('ALL');
    setSelectedCat('');
    setOnlyOpenReliable(false);
    setOnlyStreetFood(false);
    setOnlyDeal(false);
    setSortBy('distance');
  };

  const handleSelectPlace = (place: RestaurantSummary, flyToPin = false) => {
    setSelectedPlace(place);
    const immediate = buildImmediatePreviewFromSummary(place, anchorLat, anchorLng);
    setSelectedPreview(immediate);
    setPreviewLoading(true);

    if (flyToPin && place.latitude != null && place.longitude != null && mapRef.current) {
      mapRef.current.flyTo({
        center: [place.longitude, place.latitude],
        zoom: Math.max(mapRef.current.getZoom(), 15.8),
        duration: 400,
      });
    }

    const reqId = ++previewReqIdRef.current;
    loadHybridMapPlacePreview(place, anchorLat, anchorLng)
      .then((hydrated) => {
        if (previewReqIdRef.current === reqId) {
          setSelectedPreview(hydrated);
        }
      })
      .finally(() => {
        if (previewReqIdRef.current === reqId) {
          setPreviewLoading(false);
        }
      });
  };

  // Initialize Unified MapLibre GL Vector Map (same CARTO GL styles as Android MapLibre SDK!)
  useEffect(() => {
    if (!mapContainerRef.current || mapRef.current) return;
    ensureMapLibreWorker();
    const initialZoom = (NEARBY_RADIUS_OPTIONS.find((r) => r.km === radiusKm)?.zoom ?? 15) - 0.5;
    const initialStyle = getMapLibreStyleUrl(isDark);
    currentStyleRef.current = initialStyle;

    const map = new maplibregl.Map({
      container: mapContainerRef.current,
      style: initialStyle,
      center: [anchorLng, anchorLat],
      zoom: initialZoom,
      attributionControl: false,
    });

    map.addControl(new maplibregl.AttributionControl({ compact: true }), 'bottom-left');

    map.on('style.load', () => {
      setStyleRevision((r) => r + 1);
    });

    map.on('click', () => {
      setSelectedPlace(null);
      setSelectedPreview(null);
    });

    mapRef.current = map;

    const handleResize = () => {
      window.setTimeout(() => map.resize(), 120);
    };
    window.addEventListener('resize', handleResize);

    return () => {
      window.removeEventListener('resize', handleResize);
      markersRef.current.forEach((m) => m.remove());
      markersRef.current = [];
      map.remove();
      mapRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Dynamically switch MapLibre GL Light <-> Dark vector map style on ThemeContext change
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    const nextStyle = getMapLibreStyleUrl(isDark);
    if (currentStyleRef.current !== nextStyle) {
      currentStyleRef.current = nextStyle;
      map.setStyle(nextStyle);
    }
  }, [isDark]);

  // Smooth camera pan/zoom when anchor or radius changes
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;
    const targetZoom = (NEARBY_RADIUS_OPTIONS.find((r) => r.km === radiusKm)?.zoom ?? 15) - 0.5;
    map.flyTo({ center: [anchorLng, anchorLat], zoom: targetZoom, duration: 450 });
  }, [anchorLat, anchorLng, radiusKm]);

  // Sync GPU GeoJSON Search Radius Circle layer
  useEffect(() => {
    const map = mapRef.current;
    if (!map || !map.isStyleLoaded()) return;

    const circleGeoJson = createGeoJsonCircleFeature(anchorLat, anchorLng, radiusKm);
    const strokeColor = isCampusActive ? '#2563EB' : '#DC2626';
    const fillColor = isCampusActive ? '#3B82F6' : '#EF4444';

    const existingSource = map.getSource(RADIUS_SOURCE_ID) as maplibregl.GeoJSONSource | undefined;
    if (existingSource) {
      existingSource.setData(circleGeoJson);
      if (map.getLayer(RADIUS_FILL_LAYER_ID)) {
        map.setPaintProperty(RADIUS_FILL_LAYER_ID, 'fill-color', fillColor);
      }
      if (map.getLayer(RADIUS_LINE_LAYER_ID)) {
        map.setPaintProperty(RADIUS_LINE_LAYER_ID, 'line-color', strokeColor);
      }
      return;
    }

    map.addSource(RADIUS_SOURCE_ID, {
      type: 'geojson',
      data: circleGeoJson,
    });

    map.addLayer({
      id: RADIUS_FILL_LAYER_ID,
      type: 'fill',
      source: RADIUS_SOURCE_ID,
      paint: {
        'fill-color': fillColor,
        'fill-opacity': isDark ? 0.14 : 0.08,
      },
    });

    map.addLayer({
      id: RADIUS_LINE_LAYER_ID,
      type: 'line',
      source: RADIUS_SOURCE_ID,
      paint: {
        'line-color': strokeColor,
        'line-width': 2,
        'line-dasharray': [3, 2],
        'line-opacity': 0.85,
      },
    });
  }, [anchorLat, anchorLng, radiusKm, isCampusActive, isDark, styleRevision]);

  // Render Campus Anchor + User Dot + Price-Pill Place Markers on MapLibre GL
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    markersRef.current.forEach((m) => m.remove());
    const nextMarkers: maplibregl.Marker[] = [];

    if (isCampusActive && selectedUniversity) {
      const campusMarker = new maplibregl.Marker({
        element: createCampusAnchorElement(selectedUniversity.shortName || selectedUniversity.name),
        anchor: 'bottom',
      })
        .setLngLat([anchorLng, anchorLat])
        .addTo(map);
      nextMarkers.push(campusMarker);

      if (
        Math.abs(location.latitude - anchorLat) > 0.0005 ||
        Math.abs(location.longitude - anchorLng) > 0.0005
      ) {
        const userDot = new maplibregl.Marker({
          element: createUserDotElement(),
          anchor: 'center',
        })
          .setLngLat([location.longitude, location.latitude])
          .addTo(map);
        nextMarkers.push(userDot);
      }
    } else {
      const userDot = new maplibregl.Marker({
        element: createUserDotElement(),
        anchor: 'center',
      })
        .setLngLat([anchorLng, anchorLat])
        .addTo(map);
      nextMarkers.push(userDot);
    }

    filteredPlaces.forEach((place) => {
      if (place.latitude == null || place.longitude == null) return;
      const isSelected = selectedPlace?.placeId === place.placeId;
      const isStreet = place.spotType === 'STREET_STALL' || place.spotType === 'MOBILE_CART';
      const avgPrice = resolveEffectiveAveragePrice(place);
      const priceLabel = formatShortPricePill(avgPrice);
      const ratingLabel = place.rating ? `${Number(place.rating).toFixed(1)}★` : '';
      const openEval = evaluateReliableOpenStatus(place);

      const tooltipMeta = [
        priceLabel ? `TB ~${priceLabel}` : null,
        ratingLabel || null,
        openEval.label,
      ]
        .filter(Boolean)
        .join(' · ');

      const el = createPricePillMarkerElement({
        priceLabel,
        ratingLabel,
        isSelected,
        isStreetFood: isStreet,
        isVerifiedOpen: openEval.hasReliableHours && openEval.isVerifiedOpen,
        tooltipHtml: `<div style="font-weight:700;font-size:12px;">${escapeHtml(
          place.name
        )}</div><div style="font-size:11px;opacity:0.85;">${escapeHtml(tooltipMeta)}</div>`,
        onClick: () => handleSelectPlace(place, false),
      });

      const marker = new maplibregl.Marker({
        element: el,
        anchor: 'bottom',
      })
        .setLngLat([place.longitude, place.latitude])
        .addTo(map);

      nextMarkers.push(marker);
    });

    markersRef.current = nextMarkers;
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    filteredPlaces,
    selectedPlace?.placeId,
    anchorLat,
    anchorLng,
    isCampusActive,
    selectedUniversity?.shortName,
    selectedUniversity?.name,
    location.latitude,
    location.longitude,
  ]);

  const handleReportLiveStatus = async (status: 'SELLING_NOW' | 'SOLD_OUT' | 'CLOSED_TODAY') => {
    if (!selectedPlace) return;
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student/nearby')}`);
      return;
    }
    setReportingStatus(true);
    try {
      const res = await studentApi.reportLiveStatus(selectedPlace.placeId, status);
      const nextLiveStatus = res?.liveStatus || status;
      const openEval = evaluateReliableOpenStatus({
        ...selectedPlace,
        liveStatus: nextLiveStatus,
      });
      const updatedPlace: RestaurantSummary = {
        ...selectedPlace,
        liveStatus: nextLiveStatus,
        isOpenNow: res?.isOpenNow ?? openEval.isVerifiedOpen,
        hasReliableHours: openEval.hasReliableHours,
        openStatus: openEval.status,
        openStatusLabel: openEval.label,
      };
      setSelectedPlace(updatedPlace);
      setSelectedPreview((prev) =>
        prev
          ? {
              ...prev,
              liveStatus: nextLiveStatus,
              isOpenNow: updatedPlace.isOpenNow,
              hasReliableHours: openEval.hasReliableHours,
              openStatus: openEval.status,
              openStatusLabel: openEval.label,
            }
          : prev
      );
      patchCachedPreviewLiveStatus(selectedPlace.placeId, nextLiveStatus, updatedPlace.isOpenNow ?? undefined);
      setRawPlaces((prev) => prev.map((p) => (p.placeId === updatedPlace.placeId ? updatedPlace : p)));
      showSuccess(`Đã cập nhật trạng thái trực tiếp (+${res?.rewardPointsAdded || 3} điểm)!`);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setReportingStatus(false);
    }
  };

  const handleSharePlace = (place: { placeId: string; name: string }) => {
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
    setPinLat(anchorLat);
    setPinLng(anchorLng);
    setPinAddress(isCampusActive ? selectedUniversity?.address || anchorLabel : location.label);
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
      if (created) handleSelectPlace(created, true);
    } catch (err) {
      const msg = extractErrorMessage(err);
      setPinError(msg);
      showError(msg);
    } finally {
      setPinSubmitting(false);
    }
  };

  const sheetHeightClass =
    sheetSnap === 'expanded'
      ? 'h-[78%]'
      : sheetSnap === 'collapsed'
      ? 'h-[76px]'
      : 'h-[45%]';

  const renderRadiusPills = () => (
    <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
      {NEARBY_RADIUS_OPTIONS.map((opt) => {
        const active = radiusKm === opt.km;
        return (
          <button
            key={opt.km}
            type="button"
            onClick={() => setRadiusKm(opt.km)}
            className={`shrink-0 px-3 py-1.5 rounded-full text-xs font-bold tabular-nums transition border ${
              active
                ? 'bg-sf-primary text-sf-on-primary border-sf-primary shadow-sm'
                : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant/80 hover:border-sf-primary/60'
            }`}
          >
            {opt.label}
          </button>
        );
      })}
    </div>
  );

  const renderBudgetPills = () => (
    <div className="flex items-center gap-1.5 overflow-x-auto lg:flex-wrap lg:overflow-visible no-scrollbar">
      {NEARBY_BUDGET_OPTIONS.map((opt) => {
        const active = budgetId === opt.id;
        return (
          <button
            key={opt.id}
            type="button"
            onClick={() => setBudgetId(opt.id)}
            className={`shrink-0 px-2.5 py-1 rounded-full text-xs font-bold tabular-nums transition border ${
              active
                ? 'bg-sf-primary-container text-sf-primary border-sf-primary/40'
                : 'bg-sf-surface-variant/65 text-sf-on-surface border-transparent hover:border-sf-outline-variant'
            }`}
          >
            {opt.shortLabel}
          </button>
        );
      })}
    </div>
  );

  const renderQuickFilterRow = () => (
    <div className="space-y-1.5">
      <div className="flex items-center gap-1.5 overflow-x-auto lg:flex-wrap lg:overflow-visible no-scrollbar">
        <button
          type="button"
          onClick={() => setOnlyOpenReliable((v) => !v)}
          className={`shrink-0 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-bold transition border ${
            onlyOpenReliable
              ? 'bg-emerald-600 text-white border-emerald-600 shadow-sm'
              : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant/80 hover:border-emerald-500/60'
          }`}
        >
          <Clock aria-hidden="true" className="w-3.5 h-3.5" />
          Đang mở
          <span className="tabular-nums opacity-85">({verifiedOpenCountInRadius})</span>
        </button>

        <button
          type="button"
          onClick={() => setOnlyStreetFood((v) => !v)}
          className={`shrink-0 inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold transition border ${
            onlyStreetFood
              ? 'bg-amber-500/15 text-amber-700 dark:text-amber-300 border-amber-500/40 font-bold'
              : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant/80 hover:border-sf-primary/50'
          }`}
        >
          <Store aria-hidden="true" className="w-3.5 h-3.5" />
          Vỉa hè / Xe đẩy
        </button>

        <button
          type="button"
          onClick={() => setOnlyDeal((v) => !v)}
          className={`shrink-0 px-3 py-1.5 rounded-full text-xs font-semibold transition border ${
            onlyDeal
              ? 'bg-sf-primary-container text-sf-primary border-sf-primary/40 font-bold'
              : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant/80 hover:border-sf-primary/50'
          }`}
        >
          Ưu đãi SV
        </button>

        <button
          type="button"
          onClick={() =>
            setSortBy((prev) =>
              prev === 'distance' ? 'rating' : prev === 'rating' ? 'price_asc' : 'distance'
            )
          }
          className="shrink-0 inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold bg-sf-surface-variant/75 text-sf-on-surface hover:bg-sf-soft transition"
        >
          <SlidersHorizontal aria-hidden="true" className="w-3 h-3 text-sf-primary" />
          {sortBy === 'distance' ? 'Gần nhất' : sortBy === 'rating' ? 'Đánh giá cao' : 'Giá rẻ nhất'}
        </button>
      </div>

      {onlyOpenReliable && (
        <p className="flex items-start gap-1.5 text-[11px] text-emerald-700 dark:text-emerald-300 leading-snug">
          <Info aria-hidden="true" className="w-3.5 h-3.5 shrink-0 mt-0.5" />
          Chỉ hiển thị các quán có giờ mở cửa đáng tin cậy hoặc xác nhận đang bán trực tiếp.
        </p>
      )}
    </div>
  );

  const renderCategoryTabs = () => (
    <div className="flex items-center gap-4 px-4 border-b border-sf-outline-variant/60 overflow-x-auto no-scrollbar shrink-0">
      <button
        type="button"
        onClick={() => setSelectedCat('')}
        className={`shrink-0 py-2 text-xs font-extrabold border-b-2 transition ${
          selectedCat === ''
            ? 'border-sf-primary text-sf-primary'
            : 'border-transparent text-sf-on-surface-variant hover:text-sf-on-surface'
        }`}
      >
        Tất cả
      </button>
      {categories.slice(0, 12).map((c) => (
        <button
          key={c.categoryId}
          type="button"
          onClick={() => setSelectedCat(c.name)}
          className={`shrink-0 inline-flex items-center gap-1.5 py-2 text-xs font-bold border-b-2 transition ${
            selectedCat === c.name
              ? 'border-sf-primary text-sf-primary'
              : 'border-transparent text-sf-on-surface-variant hover:text-sf-on-surface'
          }`}
        >
          <CategoryDbIcon
            icon={c.icon}
            iconUrl={c.iconUrl}
            name={c.name}
            className="w-3.5 h-3.5 shrink-0"
            imgClassName="w-4 h-4 rounded-full object-cover shrink-0"
          />
          <span>{c.name}</span>
        </button>
      ))}
    </div>
  );

  const renderCompactPlaceRow = (p: RestaurantSummary) => {
    const isSelected = selectedPlace?.placeId === p.placeId;
    const img = getPlaceImage(p);
    const avgPrice = resolveEffectiveAveragePrice(p);
    const openEval = evaluateReliableOpenStatus(p);
    const openPillClass =
      openEval.status === 'OPEN'
        ? 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300'
        : openEval.status === 'CLOSED'
        ? 'bg-rose-500/12 text-rose-700 dark:text-rose-300'
        : 'bg-sf-surface-variant text-sf-on-surface-variant';

    return (
      <button
        key={p.placeId}
        type="button"
        onClick={() => handleSelectPlace(p, true)}
        className={`w-full text-left rounded-2xl p-2.5 flex items-center gap-3 border transition ${
          isSelected
            ? 'bg-sf-soft border-sf-primary shadow-sm ring-1 ring-sf-primary/30'
            : 'bg-sf-surface border-sf-outline-variant/70 hover:border-sf-primary/50 hover:bg-sf-surface-variant/30'
        }`}
      >
        <div className="relative w-16 h-16 rounded-xl overflow-hidden bg-sf-surface-variant shrink-0">
          {img ? (
            <img src={img} alt={p.name} loading="lazy" className="w-full h-full object-cover" />
          ) : (
            <PlaceNoPhotoArtwork compact />
          )}
        </div>

        <div className="flex-1 min-w-0 space-y-1">
          <div className="flex items-start justify-between gap-2">
            <p className="text-sm font-extrabold text-sf-on-surface line-clamp-1">{p.name}</p>
            <span className="shrink-0 inline-flex items-center gap-0.5 text-xs font-extrabold text-amber-600 dark:text-amber-400 tabular-nums">
              <Star aria-hidden="true" className="w-3.5 h-3.5 fill-current" />
              {Number(p.rating || 0).toFixed(1)}
            </span>
          </div>

          <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
            {p.landmarkHint || p.address || p.cuisine || 'Quán ăn sinh viên'}
          </p>

          <div className="flex flex-wrap items-center gap-1.5 text-[11px] tabular-nums">
            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-sf-primary-container/70 text-sf-primary font-extrabold">
              <Wallet aria-hidden="true" className="w-3 h-3" />
              {avgPrice
                ? `~${formatShortPricePill(avgPrice)}`
                : formatPriceRange(p.priceMin, p.priceMax)}
            </span>

            {p.distanceKm != null && (
              <span className="text-sf-on-surface-variant font-semibold">
                {formatDistance(p.distanceKm)}
              </span>
            )}

            <span className={`px-2 py-0.5 rounded-md font-bold ${openPillClass}`}>
              {openEval.label}
            </span>
          </div>
        </div>
      </button>
    );
  };

  return (
    <div className="relative w-full h-[calc(100vh-116px)] md:h-[calc(100vh-72px)] min-h-[540px] flex flex-col lg:flex-row overflow-hidden bg-sf-bg">
      {/* ===== DESKTOP LEFT SIDEBAR (Clean Beli-style Discovery Rail) ===== */}
      <aside className="hidden lg:flex lg:flex-col w-[395px] xl:w-[420px] shrink-0 h-full bg-sf-surface border-r border-sf-outline-variant/75 z-10 overflow-hidden">
        <div className="px-4 pt-3.5 pb-3 border-b border-sf-outline-variant/65 space-y-2.5 shrink-0">
          <div className="flex items-center justify-between gap-2">
            <div>
              <h1 className="text-base font-extrabold text-sf-on-surface flex items-center gap-2">
                <span aria-hidden="true" className="sf-section-bar" />
                Bản đồ quanh trường
              </h1>
              <p className="text-[11px] text-sf-on-surface-variant mt-0.5 tabular-nums">
                {filteredPlaces.length} quán trong bán kính{' '}
                {radiusKm >= 1 ? `${radiusKm}km` : `${radiusKm * 1000}m`}
              </p>
            </div>

            {hasActiveFilters && (
              <button
                type="button"
                onClick={resetFilters}
                className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs font-bold text-sf-primary bg-sf-soft hover:opacity-90 transition"
              >
                <RotateCcw aria-hidden="true" className="w-3 h-3" />
                Đặt lại
              </button>
            )}
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => {
                if (hasCampusCoords) setAnchorMode('CAMPUS');
                else openUniPicker();
              }}
              className={`flex-1 min-w-0 inline-flex items-center gap-2 px-3 py-2 rounded-xl border text-left transition ${
                isCampusActive
                  ? 'border-blue-500/60 bg-blue-500/10 text-blue-700 dark:text-blue-300'
                  : 'border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:border-sf-primary/50'
              }`}
            >
              <GraduationCap aria-hidden="true" className="w-4 h-4 shrink-0" />
              <div className="min-w-0 flex-1">
                <p className="text-[10px] font-semibold opacity-80 leading-none">Quanh trường</p>
                <p className="text-xs font-extrabold truncate mt-0.5">
                  {selectedUniversity?.shortName || selectedUniversity?.name || 'Chọn trường đại học'}
                </p>
              </div>
            </button>

            <button
              type="button"
              onClick={openUniPicker}
              className="shrink-0 h-10 px-3 rounded-xl border border-sf-outline-variant bg-sf-surface text-xs font-bold text-sf-on-surface hover:border-sf-primary hover:text-sf-primary transition"
            >
              Đổi trường
            </button>

            <button
              type="button"
              disabled={gpsLoading}
              onClick={async () => {
                setAnchorMode('USER');
                const res = await requestGpsLocation();
                if (res) showSuccess('Đã chuyển về vị trí GPS hiện tại.');
              }}
              aria-label="Tìm quanh vị trí hiện tại"
              title="Tìm quanh vị trí GPS của bạn"
              className={`shrink-0 w-10 h-10 rounded-xl border flex items-center justify-center transition ${
                !isCampusActive
                  ? 'border-sf-primary bg-sf-primary-container text-sf-primary'
                  : 'border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:border-sf-primary'
              }`}
            >
              {gpsLoading ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <LocateFixed aria-hidden="true" className="w-4 h-4" />
              )}
            </button>
          </div>

          <div className="space-y-2 pt-0.5">
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-sf-on-surface-variant shrink-0 w-14">
                Bán kính
              </span>
              <div className="flex-1 min-w-0">{renderRadiusPills()}</div>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-sf-on-surface-variant shrink-0 w-14">
                Ngân sách
              </span>
              <div className="flex-1 min-w-0">{renderBudgetPills()}</div>
            </div>
          </div>

          {renderQuickFilterRow()}
        </div>

        {renderCategoryTabs()}

        <div className="flex-1 overflow-y-auto px-3.5 py-3 space-y-2.5">
          {error && <AdminErrorBanner message={error} onRetry={loadNearby} />}
          {loading ? (
            <LoadingSpinner />
          ) : filteredPlaces.length === 0 ? (
            <EmptyState
              title="Không có quán phù hợp trong bán kính này"
              subtitle="Thử tăng bán kính tìm kiếm, đổi mức ngân sách hoặc bỏ lọc giờ mở cửa."
            />
          ) : (
            filteredPlaces.map((p) => renderCompactPlaceRow(p))
          )}
        </div>

        <div className="px-4 py-2.5 border-t border-sf-outline-variant/65 bg-sf-surface flex items-center justify-between gap-2 shrink-0">
          <span className="text-[11px] text-sf-on-surface-variant">
            Biết quán vỉa hè ngon quanh trường?
          </span>
          <button
            type="button"
            onClick={openPinModal}
            className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full sf-gradient-btn text-white text-xs font-extrabold shadow-sm hover:opacity-95 transition shrink-0"
          >
            <MapPinPlus aria-hidden="true" className="w-3.5 h-3.5" />
            Ghim quán mới
          </button>
        </div>
      </aside>

      {/* ===== INTERACTIVE MAPLIBRE GL VECTOR MAP STAGE ===== */}
      <div className="relative flex-1 h-full min-h-0 bg-sf-surface-variant">
        <div className="absolute inset-0 z-0">
          <div ref={mapContainerRef} className="w-full h-full" />
        </div>

        {/* Mobile Floating Top Campus & Filter Pill Bar */}
        <div className="lg:hidden absolute top-3 inset-x-3 z-[410] space-y-2 pointer-events-none">
          <div className="pointer-events-auto flex items-center gap-2">
            <button
              type="button"
              onClick={openUniPicker}
              className="flex-1 min-w-0 h-11 px-3.5 rounded-full bg-sf-surface border border-sf-outline-variant shadow-lg flex items-center gap-2 text-left"
            >
              {isCampusActive ? (
                <GraduationCap aria-hidden="true" className="w-4 h-4 text-blue-600 dark:text-blue-400 shrink-0" />
              ) : (
                <MapPin aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
              )}
              <span className="flex-1 text-xs font-bold text-sf-on-surface truncate">
                {isCampusActive ? `Quanh ${anchorLabel}` : anchorLabel}
              </span>
              <span className="shrink-0 px-2 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[10px] font-extrabold tabular-nums">
                {radiusKm >= 1 ? `${radiusKm}km` : `${radiusKm * 1000}m`}
              </span>
            </button>

            <button
              type="button"
              disabled={gpsLoading}
              onClick={async () => {
                setAnchorMode('USER');
                const res = await requestGpsLocation();
                if (res) showSuccess('Đã định vị GPS của bạn.');
                else showError('Không thể truy cập GPS trình duyệt.');
              }}
              aria-label="Về vị trí hiện tại"
              className="w-11 h-11 rounded-full bg-sf-surface border border-sf-outline-variant shadow-lg text-sf-primary flex items-center justify-center shrink-0"
            >
              {gpsLoading ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <LocateFixed aria-hidden="true" className="w-4 h-4" />
              )}
            </button>
          </div>

          <div className="pointer-events-auto flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
            <button
              type="button"
              onClick={() => setOnlyOpenReliable((v) => !v)}
              className={`shrink-0 inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-extrabold shadow-md border transition ${
                onlyOpenReliable
                  ? 'bg-emerald-600 text-white border-emerald-600'
                  : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant'
              }`}
            >
              <Clock aria-hidden="true" className="w-3 h-3" />
              Đang mở ({verifiedOpenCountInRadius})
            </button>
            {NEARBY_RADIUS_OPTIONS.map((opt) => (
              <button
                key={opt.km}
                type="button"
                onClick={() => setRadiusKm(opt.km)}
                className={`shrink-0 px-2.5 py-1 rounded-full text-[11px] font-extrabold tabular-nums shadow-md border transition ${
                  radiusKm === opt.km
                    ? 'bg-sf-primary text-sf-on-primary border-sf-primary'
                    : 'bg-sf-surface text-sf-on-surface border-sf-outline-variant'
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>
        </div>

        {/* Desktop Map Legend Pill */}
        <div className="hidden lg:flex absolute top-4 left-4 z-[405] items-center gap-2.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant shadow-lg text-xs">
          <span className="inline-flex items-center gap-1.5 font-extrabold text-sf-on-surface tabular-nums">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-500" />
            Đang mở tin cậy ({verifiedOpenCountInRadius})
          </span>
          <span className="text-sf-outline-variant">|</span>
          <span className="text-sf-on-surface-variant font-semibold">
            Chọn ghim giá trên bản đồ để xem món nổi bật &amp; review ngay
          </span>
        </div>

        {/* Desktop Zoom Controls */}
        <div className="hidden lg:flex flex-col gap-2 absolute top-4 right-4 z-[405]">
          <div className="flex flex-col rounded-2xl bg-sf-surface border border-sf-outline-variant shadow-lg overflow-hidden">
            <button
              type="button"
              aria-label="Phóng to bản đồ"
              onClick={() => mapRef.current?.zoomIn({ duration: 200 })}
              className="w-10 h-10 flex items-center justify-center text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <Plus aria-hidden="true" className="w-4 h-4" />
            </button>
            <div className="h-px bg-sf-outline-variant/60" />
            <button
              type="button"
              aria-label="Thu nhỏ bản đồ"
              onClick={() => mapRef.current?.zoomOut({ duration: 200 })}
              className="w-10 h-10 flex items-center justify-center text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <Minus aria-hidden="true" className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* ===== INSTANT PLACE PREVIEW CARD ===== */}
        {selectedPreview && (
          <div className="absolute inset-x-0 bottom-0 lg:inset-x-auto lg:right-4 lg:bottom-4 z-[460] flex justify-center lg:justify-end pointer-events-none">
            <NearbyPlacePreviewCard
              preview={selectedPreview}
              loadingDetails={previewLoading}
              anchorLabel={anchorLabel}
              isCampusMode={isCampusActive}
              reportingStatus={reportingStatus}
              onReportLiveStatus={handleReportLiveStatus}
              onShare={() => handleSharePlace(selectedPreview)}
              onClose={() => {
                setSelectedPlace(null);
                setSelectedPreview(null);
              }}
            />
          </div>
        )}

        {/* ===== MOBILE BOTTOM SHEET ===== */}
        {!selectedPreview && (
          <div
            className={`lg:hidden absolute inset-x-0 bottom-0 z-[420] flex flex-col transition-[height] duration-300 ${sheetHeightClass}`}
          >
            <div className="flex items-center justify-end gap-2 px-4 pb-2.5 shrink-0">
              <button
                type="button"
                onClick={openPinModal}
                className="inline-flex items-center gap-1.5 h-10 px-4 rounded-full sf-gradient-btn text-white text-xs font-extrabold shadow-lg hover:opacity-95 transition"
              >
                <MapPinPlus aria-hidden="true" className="w-4 h-4" />
                Ghim vỉa hè
              </button>
            </div>

            <div className="flex-1 min-h-0 rounded-t-[26px] bg-sf-surface border-t border-sf-outline-variant/75 shadow-[0_-10px_28px_rgba(15,23,42,0.16)] flex flex-col overflow-hidden">
              <div className="px-4 pt-2.5 pb-2 shrink-0 space-y-2">
                <div className="flex justify-center">
                  <span className="w-10 h-1 rounded-full bg-sf-outline-variant" />
                </div>

                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 min-w-0">
                    <span aria-hidden="true" className="sf-section-bar" />
                    <h2 className="text-sm font-extrabold text-sf-on-surface truncate">
                      Quán ăn quanh {isCampusActive ? anchorLabel : 'đây'}
                    </h2>
                    <span className="text-xs font-bold text-sf-on-surface-variant tabular-nums">
                      ({filteredPlaces.length})
                    </span>
                  </div>
                  <div className="flex items-center gap-1 shrink-0">
                    {hasActiveFilters && (
                      <button
                        type="button"
                        onClick={resetFilters}
                        className="px-2 py-1 rounded-full text-[11px] font-bold text-sf-primary bg-sf-soft"
                      >
                        Đặt lại
                      </button>
                    )}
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
              </div>

              {sheetSnap !== 'collapsed' && (
                <>
                  <div className="px-4 pb-2 space-y-2 shrink-0">
                    {renderBudgetPills()}
                    {renderQuickFilterRow()}
                  </div>
                  {renderCategoryTabs()}

                  <div className="flex-1 overflow-y-auto px-4 py-2.5 space-y-2.5">
                    {error && <AdminErrorBanner message={error} onRetry={loadNearby} />}
                    {loading ? (
                      <LoadingSpinner />
                    ) : filteredPlaces.length === 0 ? (
                      <EmptyState
                        title="Chưa có quán phù hợp quanh đây"
                        subtitle="Thử tăng bán kính, đổi mức ngân sách hoặc bỏ bớt bộ lọc."
                      />
                    ) : (
                      filteredPlaces.map((p) => renderCompactPlaceRow(p))
                    )}
                  </div>
                </>
              )}
            </div>
          </div>
        )}
      </div>

      {/* ===== Quick Pin Street Food Modal ===== */}
      <AccessibleModal
        open={pinOpen}
        onClose={() => {
          if (!pinSubmitting) setPinOpen(false);
        }}
        title="Thêm quán ăn lên bản đồ"
        maxWidthClass="max-w-lg"
      >
        <form onSubmit={handleSubmitStreetFood} className="space-y-4">
          <div className="rounded-2xl bg-sf-soft border border-sf-card-border p-3.5 flex items-start gap-3">
            <div className="w-11 h-11 rounded-2xl sf-gradient-btn text-white flex items-center justify-center shrink-0">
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

          <button
            type="submit"
            disabled={pinSubmitting}
            className="w-full h-12 rounded-2xl sf-gradient-btn text-white text-sm font-extrabold shadow-md hover:opacity-95 disabled:opacity-50 transition"
          >
            {pinSubmitting ? 'Đang gửi duyệt...' : 'Gửi duyệt lên bản đồ'}
          </button>
        </form>
      </AccessibleModal>
    </div>
  );
};

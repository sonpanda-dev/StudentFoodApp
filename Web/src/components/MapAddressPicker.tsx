import React, { useEffect, useId, useRef, useState } from 'react';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { Crosshair, ExternalLink, Loader2, Lock, MapPin, Search } from 'lucide-react';

interface NominatimAddress {
  house_number?: string;
  road?: string;
  quarter?: string;
  suburb?: string;
  neighbourhood?: string;
  city_district?: string;
  county?: string;
  district?: string;
  city?: string;
  town?: string;
  state?: string;
}

interface NominatimResult {
  place_id: number;
  display_name: string;
  lat: string;
  lon: string;
  address?: NominatimAddress;
}

interface MapAddressPickerProps {
  address: string;
  latitude?: number | null;
  longitude?: number | null;
  readOnly?: boolean;
  heightClass?: string;
  onChange?: (next: { address: string; latitude?: number; longitude?: number }) => void;
}

const DEFAULT_LAT = 21.028511;
const DEFAULT_LNG = 105.804817;

function formatVietnameseAddress(item: { display_name?: string; address?: NominatimAddress }): string {
  const a = item.address;
  if (!a) return item.display_name || '';

  const street = [a.house_number, a.road].filter(Boolean).join(' ').trim();
  const ward = a.suburb || a.quarter || a.neighbourhood || '';
  const district = a.city_district || a.district || a.county || '';
  const city = a.city || a.town || a.state || '';

  const parts = [street, ward, district, city].filter((p, idx, arr) => p && arr.indexOf(p) === idx);
  if (parts.length >= 2) {
    return parts.join(', ');
  }
  return item.display_name || parts.join(', ');
}

function createPinIcon() {
  return L.divIcon({
    className: 'sf-map-pin-wrapper',
    html: `
      <div style="
        position: relative;
        width: 34px;
        height: 44px;
        display: flex;
        align-items: flex-start;
        justify-content: center;
        filter: drop-shadow(0 4px 8px rgba(0,0,0,0.32));
      ">
        <svg viewBox="0 0 32 42" width="34" height="44" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <path d="M16 0C7.16 0 0 7.16 0 16c0 10.67 14.1 24.42 15.17 25.43a1.2 1.2 0 0 0 1.66 0C17.9 40.42 32 26.67 32 16 32 7.16 24.84 0 16 0z" fill="var(--sf-primary, #C81E1E)" stroke="#ffffff" stroke-width="2"/>
          <circle cx="16" cy="15.5" r="6" fill="#ffffff"/>
          <circle cx="16" cy="15.5" r="2.8" fill="var(--sf-primary, #C81E1E)"/>
        </svg>
      </div>
    `,
    iconSize: [34, 44],
    iconAnchor: [17, 42],
  });
}

export const MapAddressPicker: React.FC<MapAddressPickerProps> = ({
  address,
  latitude,
  longitude,
  readOnly = false,
  heightClass = 'h-[280px] sm:h-[320px]',
  onChange,
}) => {
  const mapContainerRef = useRef<HTMLDivElement | null>(null);
  const searchWrapRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const markerRef = useRef<L.Marker | null>(null);
  const onChangeRef = useRef(onChange);
  const addressRef = useRef(address);

  const addressInputId = useId();
  const searchInputId = useId();
  const listboxId = useId();
  const latInputId = useId();
  const lngInputId = useId();

  const [searchQuery, setSearchQuery] = useState('');
  const [searching, setSearching] = useState(false);
  const [results, setResults] = useState<NominatimResult[]>([]);
  const [showDropdown, setShowDropdown] = useState(false);
  const [activeResultIdx, setActiveResultIdx] = useState(-1);
  const [resolving, setResolving] = useState(false);
  const [locating, setLocating] = useState(false);
  const [mapNotice, setMapNotice] = useState('');
  const [manualLat, setManualLat] = useState('');
  const [manualLng, setManualLng] = useState('');

  useEffect(() => {
    onChangeRef.current = onChange;
  }, [onChange]);

  useEffect(() => {
    addressRef.current = address;
  }, [address]);

  const hasValidCoords =
    typeof latitude === 'number' &&
    typeof longitude === 'number' &&
    Number.isFinite(latitude) &&
    Number.isFinite(longitude) &&
    !(latitude === 0 && longitude === 0);

  useEffect(() => {
    if (hasValidCoords) {
      setManualLat(String(Number(latitude).toFixed(6)));
      setManualLng(String(Number(longitude).toFixed(6)));
    }
  }, [hasValidCoords, latitude, longitude]);

  // Dismiss suggestions dropdown on outside click
  useEffect(() => {
    if (!showDropdown) return;
    const handlePointerDown = (e: MouseEvent) => {
      if (searchWrapRef.current && !searchWrapRef.current.contains(e.target as Node)) {
        setShowDropdown(false);
        setActiveResultIdx(-1);
      }
    };
    document.addEventListener('mousedown', handlePointerDown);
    return () => document.removeEventListener('mousedown', handlePointerDown);
  }, [showDropdown]);

  const reverseGeocode = async (lat: number, lng: number) => {
    if (readOnly || !onChangeRef.current) return;
    setResolving(true);
    setMapNotice('');
    try {
      const url = `https://nominatim.openstreetmap.org/reverse?format=json&addressdetails=1&lat=${encodeURIComponent(
        lat
      )}&lon=${encodeURIComponent(lng)}&zoom=18&accept-language=vi`;
      const resp = await fetch(url, {
        headers: {
          Accept: 'application/json',
        },
      });
      if (!resp.ok) throw new Error('reverse_failed');
      const data: NominatimResult = await resp.json();
      const formatted = formatVietnameseAddress(data);
      onChangeRef.current({
        address: formatted || addressRef.current,
        latitude: Number(lat.toFixed(6)),
        longitude: Number(lng.toFixed(6)),
      });
    } catch {
      onChangeRef.current?.({
        address: addressRef.current,
        latitude: Number(lat.toFixed(6)),
        longitude: Number(lng.toFixed(6)),
      });
      setMapNotice('Đã cập nhật tọa độ ghim. Bạn có thể chỉnh sửa chi tiết địa chỉ ở ô bên dưới.');
    } finally {
      setResolving(false);
    }
  };

  // Initialize Leaflet map once
  useEffect(() => {
    const el = mapContainerRef.current;
    if (!el || mapRef.current) return;

    const initialLat = hasValidCoords ? (latitude as number) : DEFAULT_LAT;
    const initialLng = hasValidCoords ? (longitude as number) : DEFAULT_LNG;

    const map = L.map(el, {
      center: [initialLat, initialLng],
      zoom: hasValidCoords ? 16 : 13,
      zoomControl: true,
      keyboard: true,
    });

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors',
      maxZoom: 19,
    }).addTo(map);

    const marker = L.marker([initialLat, initialLng], {
      draggable: !readOnly,
      icon: createPinIcon(),
      alt: 'Ghim vị trí quán ăn',
    }).addTo(map);

    if (!readOnly) {
      marker.on('dragend', () => {
        const pos = marker.getLatLng();
        reverseGeocode(pos.lat, pos.lng);
      });

      map.on('click', (ev: L.LeafletMouseEvent) => {
        marker.setLatLng(ev.latlng);
        map.panTo(ev.latlng);
        reverseGeocode(ev.latlng.lat, ev.latlng.lng);
      });
    }

    mapRef.current = map;
    markerRef.current = marker;

    const timer = window.setTimeout(() => {
      map.invalidateSize();
    }, 200);

    return () => {
      window.clearTimeout(timer);
      map.remove();
      mapRef.current = null;
      markerRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [readOnly]);

  // Sync external lat/lng updates
  useEffect(() => {
    if (!hasValidCoords || !mapRef.current || !markerRef.current) return;
    const lat = latitude as number;
    const lng = longitude as number;
    const current = markerRef.current.getLatLng();
    if (Math.abs(current.lat - lat) > 0.00001 || Math.abs(current.lng - lng) > 0.00001) {
      markerRef.current.setLatLng([lat, lng]);
      mapRef.current.setView([lat, lng], Math.max(mapRef.current.getZoom(), 16));
    }
  }, [hasValidCoords, latitude, longitude]);

  const handleSearch = async () => {
    const q = searchQuery.trim();
    if (!q) return;
    setSearching(true);
    setMapNotice('');
    try {
      const url = `https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&countrycodes=vn&limit=5&accept-language=vi&q=${encodeURIComponent(
        q
      )}`;
      const resp = await fetch(url, {
        headers: { Accept: 'application/json' },
      });
      if (!resp.ok) throw new Error('search_failed');
      const data: NominatimResult[] = await resp.json();
      setResults(data);
      setShowDropdown(data.length > 0);
      setActiveResultIdx(data.length > 0 ? 0 : -1);
      if (data.length === 0) {
        setMapNotice(
          'Không tìm thấy địa điểm khớp từ khóa. Hãy thử thêm tên quận/thành phố hoặc nhấn trực tiếp trên bản đồ.'
        );
      }
    } catch {
      setMapNotice(
        'Không thể tìm kiếm bản đồ lúc này. Bạn vẫn có thể nhấn trực tiếp trên bản đồ hoặc nhập tọa độ thủ công.'
      );
    } finally {
      setSearching(false);
    }
  };

  const handleSelectSuggestion = (item: NominatimResult) => {
    const lat = Number(parseFloat(item.lat).toFixed(6));
    const lng = Number(parseFloat(item.lon).toFixed(6));
    const formatted = formatVietnameseAddress(item);
    setShowDropdown(false);
    setActiveResultIdx(-1);
    setSearchQuery(formatted);
    if (mapRef.current && markerRef.current) {
      markerRef.current.setLatLng([lat, lng]);
      mapRef.current.setView([lat, lng], 17);
    }
    onChange?.({ address: formatted, latitude: lat, longitude: lng });
  };

  const handleApplyManualCoords = () => {
    const lat = Number(manualLat.trim());
    const lng = Number(manualLng.trim());
    if (
      !Number.isFinite(lat) ||
      !Number.isFinite(lng) ||
      lat < -90 ||
      lat > 90 ||
      lng < -180 ||
      lng > 180
    ) {
      setMapNotice('Tọa độ không hợp lệ. Vĩ độ phải từ -90 đến 90, kinh độ từ -180 đến 180.');
      return;
    }
    if (mapRef.current && markerRef.current) {
      markerRef.current.setLatLng([lat, lng]);
      mapRef.current.setView([lat, lng], 17);
    }
    reverseGeocode(lat, lng);
  };

  const handleUseCurrentLocation = () => {
    if (!navigator.geolocation) {
      setMapNotice('Trình duyệt của bạn không hỗ trợ định vị GPS.');
      return;
    }
    setLocating(true);
    setMapNotice('');
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const lat = pos.coords.latitude;
        const lng = pos.coords.longitude;
        if (mapRef.current && markerRef.current) {
          markerRef.current.setLatLng([lat, lng]);
          mapRef.current.setView([lat, lng], 17);
        }
        setLocating(false);
        reverseGeocode(lat, lng);
      },
      () => {
        setLocating(false);
        setMapNotice(
          'Không lấy được vị trí hiện tại. Vui lòng cấp quyền vị trí hoặc chọn trực tiếp trên bản đồ.'
        );
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  };

  return (
    <div className="space-y-3">
      {/* Search & GPS Toolbar (only when editable) */}
      {!readOnly && (
        <div ref={searchWrapRef} className="relative">
          <label htmlFor={searchInputId} className="sr-only">
            Tìm địa chỉ trên bản đồ
          </label>
          <div className="flex flex-col sm:flex-row gap-2">
            <div className="relative flex-1">
              <Search
                aria-hidden="true"
                className="w-4 h-4 text-sf-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
              />
              <input
                id={searchInputId}
                type="text"
                role="combobox"
                aria-autocomplete="list"
                aria-expanded={showDropdown && results.length > 0}
                aria-controls={listboxId}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                onKeyDown={(e) => {
                  // Guard Vietnamese IME composition before handling Enter
                  if (e.nativeEvent.isComposing || e.keyCode === 229) return;
                  if (e.key === 'Escape') {
                    if (showDropdown) {
                      e.preventDefault();
                      e.stopPropagation();
                      setShowDropdown(false);
                      setActiveResultIdx(-1);
                    }
                    return;
                  }
                  if (showDropdown && results.length > 0) {
                    if (e.key === 'ArrowDown') {
                      e.preventDefault();
                      setActiveResultIdx((idx) => (idx + 1) % results.length);
                      return;
                    }
                    if (e.key === 'ArrowUp') {
                      e.preventDefault();
                      setActiveResultIdx((idx) => (idx <= 0 ? results.length - 1 : idx - 1));
                      return;
                    }
                    if (e.key === 'Enter' && activeResultIdx >= 0 && results[activeResultIdx]) {
                      e.preventDefault();
                      handleSelectSuggestion(results[activeResultIdx]);
                      return;
                    }
                  }
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    handleSearch();
                  }
                }}
                placeholder="Tìm địa chỉ, tên đường, trường ĐH... (VD: 3 Cầu Giấy, Đống Đa)"
                className="w-full pl-10 pr-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>
            <div className="flex gap-2 shrink-0">
              <button
                type="button"
                onClick={handleSearch}
                disabled={searching}
                className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 min-h-[40px] rounded-xl bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-60 transition"
              >
                {searching ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Search aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                Tìm vị trí
              </button>
              <button
                type="button"
                onClick={handleUseCurrentLocation}
                disabled={locating}
                aria-label="Lấy vị trí hiện tại bằng GPS"
                title="Lấy vị trí hiện tại"
                className="inline-flex items-center justify-center gap-1.5 px-3.5 py-2.5 min-h-[40px] rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 disabled:opacity-60 transition"
              >
                {locating ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Crosshair aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                <span className="hidden sm:inline">Vị trí của tôi</span>
              </button>
            </div>
          </div>

          {/* Search suggestions dropdown */}
          {showDropdown && results.length > 0 && (
            <div
              id={listboxId}
              role="listbox"
              aria-label="Gợi ý địa chỉ từ bản đồ"
              className="absolute left-0 right-0 mt-1.5 z-dropdown rounded-2xl bg-sf-surface border border-sf-outline-variant shadow-lg overflow-hidden"
            >
              {results.map((item, idx) => {
                const isActive = idx === activeResultIdx;
                return (
                  <button
                    key={item.place_id}
                    type="button"
                    role="option"
                    aria-selected={isActive}
                    onClick={() => handleSelectSuggestion(item)}
                    className={`w-full text-left px-3.5 py-2.5 text-xs flex items-start gap-2.5 border-b last:border-b-0 border-sf-outline-variant/50 transition ${
                      isActive ? 'bg-sf-soft' : 'hover:bg-sf-surface-variant'
                    }`}
                  >
                    <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary mt-0.5 shrink-0" />
                    <div className="min-w-0">
                      <p className="font-semibold text-sf-on-surface line-clamp-1">
                        {formatVietnameseAddress(item)}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                        {item.display_name}
                      </p>
                    </div>
                  </button>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* Leaflet Map Container */}
      <div
        role="region"
        aria-label="Bản đồ vị trí quán ăn (dùng phím mũi tên để di chuyển, +/- để phóng to thu nhỏ)"
        className="relative rounded-2xl overflow-hidden border border-sf-outline-variant bg-sf-surface-variant"
        style={{ isolation: 'isolate' }}
      >
        <div ref={mapContainerRef} className={`w-full ${heightClass} z-0`} />

        {/* Coordinate & status overlay */}
        <div className="flex flex-wrap items-center justify-between gap-2 px-3.5 py-2 bg-sf-surface border-t border-sf-outline-variant/70 text-[11px] text-sf-on-surface-variant">
          <span className="inline-flex items-center gap-1.5">
            {readOnly ? (
              <>
                <Lock aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
                <span>
                  Vị trí bản đồ đã được xác minh (chỉ xem). Muốn thay đổi, vui lòng gửi yêu cầu lên
                  Quản trị viên.
                </span>
              </>
            ) : resolving ? (
              <>
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin text-sf-primary" />
                <span>Đang lấy địa chỉ từ tọa độ ghim...</span>
              </>
            ) : (
              <>
                <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
                <span>
                  Nhấn trực tiếp lên bản đồ, kéo ghim, hoặc tìm kiếm / nhập tọa độ thủ công bên dưới.
                </span>
              </>
            )}
          </span>
          {hasValidCoords && (
            <div className="inline-flex items-center gap-2">
              <span className="px-2.5 py-0.5 rounded-full bg-sf-soft border border-sf-card-border font-mono tabular-nums font-semibold text-sf-primary">
                {(latitude as number).toFixed(6)}, {(longitude as number).toFixed(6)}
              </span>
              {readOnly && (
                <a
                  href={`https://www.google.com/maps?q=${latitude},${longitude}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-1 text-sf-primary font-bold hover:underline"
                >
                  Google Maps
                  <ExternalLink aria-hidden="true" className="w-3 h-3" />
                  <span className="sr-only"> (mở trong tab mới)</span>
                </a>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Keyboard / non-drag coordinate input alternative (WCAG 2.5.7 Dragging Movements) */}
      {!readOnly && (
        <details className="rounded-xl border border-sf-outline-variant/70 bg-sf-surface-variant/30 px-3.5 py-2 text-xs">
          <summary className="cursor-pointer font-semibold text-sf-on-surface-variant hover:text-sf-on-surface select-none">
            Nhập tọa độ thủ công (thay thế kéo thả ghim)
          </summary>
          <div className="mt-2.5 grid grid-cols-1 sm:grid-cols-3 gap-2 items-end">
            <div>
              <label
                htmlFor={latInputId}
                className="block text-[11px] font-semibold text-sf-on-surface-variant mb-1"
              >
                Vĩ độ (Latitude)
              </label>
              <input
                id={latInputId}
                type="number"
                step="any"
                value={manualLat}
                onChange={(e) => setManualLat(e.target.value)}
                placeholder="21.028511"
                className="w-full px-3 py-2 text-base sm:text-xs rounded-lg border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:border-sf-primary"
              />
            </div>
            <div>
              <label
                htmlFor={lngInputId}
                className="block text-[11px] font-semibold text-sf-on-surface-variant mb-1"
              >
                Kinh độ (Longitude)
              </label>
              <input
                id={lngInputId}
                type="number"
                step="any"
                value={manualLng}
                onChange={(e) => setManualLng(e.target.value)}
                placeholder="105.804817"
                className="w-full px-3 py-2 text-base sm:text-xs rounded-lg border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:border-sf-primary"
              />
            </div>
            <button
              type="button"
              onClick={handleApplyManualCoords}
              className="px-3.5 py-2 min-h-[36px] rounded-lg bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 transition"
            >
              Đặt ghim tọa độ
            </button>
          </div>
        </details>
      )}

      {!readOnly && mapNotice && (
        <p role="status" aria-live="polite" className="text-[11px] text-sf-on-surface-variant px-1">
          {mapNotice}
        </p>
      )}

      {/* Locked Address Display vs Editable Address Field */}
      {readOnly ? (
        <div className="p-3.5 rounded-xl bg-sf-surface-variant/50 border border-sf-outline-variant flex items-start justify-between gap-3">
          <div className="min-w-0">
            <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
              <Lock aria-hidden="true" className="w-3 h-3 text-sf-primary" />
              <span>Địa chỉ đã xác minh</span>
            </div>
            <p className="text-sm font-semibold text-sf-on-surface mt-1">
              {address || 'Chưa cập nhật địa chỉ'}
            </p>
          </div>
          <span className="px-2.5 py-1 rounded-full bg-sf-surface border border-sf-outline-variant text-[10px] font-bold text-sf-on-surface-variant shrink-0">
            Đã khóa
          </span>
        </div>
      ) : (
        <div>
          <label
            htmlFor={addressInputId}
            className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
          >
            Địa chỉ mới hiển thị cho sinh viên *
          </label>
          <input
            id={addressInputId}
            required
            value={address}
            onChange={(e) =>
              onChange?.({
                address: e.target.value,
                latitude: hasValidCoords ? (latitude as number) : undefined,
                longitude: hasValidCoords ? (longitude as number) : undefined,
              })
            }
            placeholder="Số nhà, ngõ, đường, phường/quận (tự điền khi chọn trên bản đồ)"
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
          />
        </div>
      )}
    </div>
  );
};

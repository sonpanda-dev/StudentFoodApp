// ============================================================================
// Unified MapLibre GL Vector Map Core for SFood Web
// 100% Free, Zero API Key / Zero Billing — Shared 1:1 with MapLibre Android SDK
// ============================================================================

import * as maplibregl from 'maplibre-gl';
import mapLibreWorkerUrl from 'maplibre-gl/dist/maplibre-gl-worker.mjs?url';

let workerConfigured = false;
export function ensureMapLibreWorker(): void {
  if (workerConfigured) return;
  workerConfigured = true;
  if (typeof maplibregl.setWorkerUrl === 'function' && mapLibreWorkerUrl) {
    maplibregl.setWorkerUrl(mapLibreWorkerUrl);
  }
}

/**
 * Shared CARTO Vector GL Styles — identical URLs used on both Web (`maplibre-gl`)
 * and Android (`org.maplibre.gl:android-sdk`) for seamless Light/Dark parity.
 */
export const MAPLIBRE_LIGHT_STYLE_URL =
  'https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json';

export const MAPLIBRE_DARK_STYLE_URL =
  'https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json';

export function getMapLibreStyleUrl(isDark: boolean): string {
  return isDark ? MAPLIBRE_DARK_STYLE_URL : MAPLIBRE_LIGHT_STYLE_URL;
}

/**
 * Builds a smooth geodesic GeoJSON Polygon circle around [lng, lat] for GPU rendering
 * of the campus / nearby search radius ring (500m - 5km).
 */
export function createGeoJsonCircleFeature(
  lat: number,
  lng: number,
  radiusKm: number,
  steps = 64
): GeoJSON.Feature<GeoJSON.Polygon> {
  const coords: Array<[number, number]> = [];
  const distanceX = radiusKm / (111.32 * Math.cos((lat * Math.PI) / 180));
  const distanceY = radiusKm / 110.574;

  for (let i = 0; i <= steps; i++) {
    const theta = (i / steps) * (2 * Math.PI);
    const x = distanceX * Math.cos(theta);
    const y = distanceY * Math.sin(theta);
    coords.push([lng + x, lat + y]);
  }

  return {
    type: 'Feature',
    properties: {},
    geometry: {
      type: 'Polygon',
      coordinates: [coords],
    },
  };
}

export function createBrandPinElement(primaryColor = '#C81E1E'): HTMLDivElement {
  const el = document.createElement('div');
  el.style.width = '36px';
  el.style.height = '46px';
  el.style.cursor = 'grab';
  el.style.filter = 'drop-shadow(0 4px 8px rgba(0,0,0,0.34))';
  el.innerHTML = `<svg viewBox="0 0 36 46" width="36" height="46" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <path d="M18 1C8.6 1 1 8.6 1 18c0 11.5 15.2 26.2 16.3 27.2a1.1 1.1 0 0 0 1.4 0C19.8 44.2 35 29.5 35 18 35 8.6 27.4 1 18 1z" fill="${primaryColor}" stroke="#FFFFFF" stroke-width="2.5"/>
    <circle cx="18" cy="17.5" r="6.5" fill="#FFFFFF"/>
    <circle cx="18" cy="17.5" r="3" fill="${primaryColor}"/>
  </svg>`;
  return el;
}

// ============================================================================
// Free Vietnam Address Search & Reverse Geocoding (OpenStreetMap Nominatim)
// ============================================================================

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

interface NominatimItem {
  place_id: number;
  display_name: string;
  lat: string;
  lon: string;
  address?: NominatimAddress;
}

export interface MapAddressSuggestion {
  id: string;
  primaryText: string;
  secondaryText: string;
  fullAddress: string;
  lat: number;
  lng: number;
}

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
  return (item.display_name || parts.join(', ')).replace(/, Việt Nam$/i, '').trim();
}

export async function reverseGeocodeVietnam(lat: number, lng: number): Promise<string> {
  const url = `https://nominatim.openstreetmap.org/reverse?format=json&addressdetails=1&lat=${encodeURIComponent(
    lat
  )}&lon=${encodeURIComponent(lng)}&zoom=18&accept-language=vi`;
  const resp = await fetch(url, { headers: { Accept: 'application/json' } });
  if (!resp.ok) throw new Error('reverse_geocode_failed');
  const data: NominatimItem = await resp.json();
  const formatted = formatVietnameseAddress(data);
  if (!formatted) throw new Error('empty_address');
  return formatted;
}

export async function searchVietnamAddresses(query: string): Promise<MapAddressSuggestion[]> {
  const trimmed = query.trim();
  if (!trimmed) return [];
  const url = `https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&countrycodes=vn&limit=6&accept-language=vi&q=${encodeURIComponent(
    trimmed
  )}`;
  const resp = await fetch(url, { headers: { Accept: 'application/json' } });
  if (!resp.ok) throw new Error('search_failed');
  const data: NominatimItem[] = await resp.json();
  return data.map((item) => {
    const formatted = formatVietnameseAddress(item);
    return {
      id: String(item.place_id),
      primaryText: formatted || item.display_name,
      secondaryText: item.display_name.replace(/, Việt Nam$/i, '').trim(),
      fullAddress: formatted || item.display_name,
      lat: Number(parseFloat(item.lat).toFixed(6)),
      lng: Number(parseFloat(item.lon).toFixed(6)),
    };
  });
}

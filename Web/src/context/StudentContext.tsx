import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { studentApi } from '../api/studentApi';
import { useAuth } from './AuthContext';
import type { UniversityItem } from '../types/student';

const SELECTED_UNI_KEY = 'sfood_student_selected_uni';
const USER_LOCATION_KEY = 'sfood_student_user_location';
const DEFAULT_COORDS: StudentLocationState = {
  latitude: 21.028511,
  longitude: 105.803582,
  label: 'Cầu Giấy, Hà Nội',
  isGps: false,
  isCustom: false,
};

export interface StudentLocationState {
  latitude: number;
  longitude: number;
  label: string;
  isGps?: boolean;
  isCustom?: boolean;
}

interface StudentContextValue {
  universities: UniversityItem[];
  loadingUniversities: boolean;
  selectedUniversity: UniversityItem | null;
  selectUniversity: (uni: UniversityItem | null) => void;
  location: StudentLocationState;
  setLocation: (loc: StudentLocationState) => void;
  requestGpsLocation: () => Promise<StudentLocationState | null>;
  gpsLoading: boolean;
  unreadNotifications: number;
  refreshUnreadCount: () => Promise<void>;
  isOnline: boolean;
  aiOpen: boolean;
  openAi: (initialPrompt?: string) => void;
  closeAi: () => void;
  aiInitialPrompt: string;
  clearAiInitialPrompt: () => void;
  uniPickerOpen: boolean;
  openUniPicker: () => void;
  closeUniPicker: () => void;
  locationPickerOpen: boolean;
  openLocationPicker: () => void;
  closeLocationPicker: () => void;
}

const StudentContext = createContext<StudentContextValue | null>(null);

function readSavedUserLocation(): StudentLocationState | null {
  try {
    const raw = localStorage.getItem(USER_LOCATION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<StudentLocationState>;
    if (
      typeof parsed.latitude === 'number' &&
      typeof parsed.longitude === 'number' &&
      Number.isFinite(parsed.latitude) &&
      Number.isFinite(parsed.longitude) &&
      typeof parsed.label === 'string' &&
      parsed.label.trim().length > 0
    ) {
      return {
        latitude: parsed.latitude,
        longitude: parsed.longitude,
        label: parsed.label.trim(),
        isGps: Boolean(parsed.isGps),
        isCustom: parsed.isCustom !== false,
      };
    }
    return null;
  } catch {
    return null;
  }
}

export const StudentProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { user, isAuthenticated } = useAuth();
  const [universities, setUniversities] = useState<UniversityItem[]>([]);
  const [loadingUniversities, setLoadingUniversities] = useState(false);
  const [selectedUniversity, setSelectedUniversity] = useState<UniversityItem | null>(() => {
    try {
      const raw = localStorage.getItem(SELECTED_UNI_KEY);
      return raw ? (JSON.parse(raw) as UniversityItem) : null;
    } catch {
      return null;
    }
  });
  const [location, setLocationState] = useState<StudentLocationState>(
    () => readSavedUserLocation() || DEFAULT_COORDS
  );
  const [gpsLoading, setGpsLoading] = useState(false);
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const [isOnline, setIsOnline] = useState(() =>
    typeof navigator !== 'undefined' ? navigator.onLine : true
  );
  const [aiOpen, setAiOpen] = useState(false);
  const [aiInitialPrompt, setAiInitialPrompt] = useState('');
  const [uniPickerOpen, setUniPickerOpen] = useState(false);
  const [locationPickerOpen, setLocationPickerOpen] = useState(false);

  const setLocation = useCallback((loc: StudentLocationState) => {
    const normalized: StudentLocationState = {
      latitude: loc.latitude,
      longitude: loc.longitude,
      label: loc.label.trim() || DEFAULT_COORDS.label,
      isGps: Boolean(loc.isGps),
      isCustom: loc.isCustom !== false,
    };
    setLocationState(normalized);
    try {
      localStorage.setItem(USER_LOCATION_KEY, JSON.stringify(normalized));
    } catch {
      // ignore storage quota errors
    }
  }, []);

  // Online / Offline indicator
  useEffect(() => {
    const onOnline = () => setIsOnline(true);
    const onOffline = () => setIsOnline(false);
    window.addEventListener('online', onOnline);
    window.addEventListener('offline', onOffline);
    return () => {
      window.removeEventListener('online', onOnline);
      window.removeEventListener('offline', onOffline);
    };
  }, []);

  // Load universities list once
  useEffect(() => {
    let active = true;
    setLoadingUniversities(true);
    studentApi
      .getUniversities()
      .then((list) => {
        if (!active) return;
        setUniversities(list);
        // Auto-match user's university if none selected yet
        if (!selectedUniversity && user?.universityId) {
          const found = list.find((u) => u.id === user.universityId);
          if (found) {
            setSelectedUniversity(found);
            try {
              localStorage.setItem(SELECTED_UNI_KEY, JSON.stringify(found));
            } catch {
              // ignore
            }
          }
        }
      })
      .catch(() => {})
      .finally(() => {
        if (active) setLoadingUniversities(false);
      });
    return () => {
      active = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user?.universityId]);

  const refreshUnreadCount = useCallback(async () => {
    if (!isAuthenticated) {
      setUnreadNotifications(0);
      return;
    }
    try {
      const count = await studentApi.getUnreadNotificationCount();
      setUnreadNotifications(count);
    } catch {
      // ignore background poll failures
    }
  }, [isAuthenticated]);

  useEffect(() => {
    refreshUnreadCount();
    if (!isAuthenticated) return;
    const timer = window.setInterval(refreshUnreadCount, 60000);
    return () => window.clearInterval(timer);
  }, [isAuthenticated, refreshUnreadCount]);

  const selectUniversity = useCallback((uni: UniversityItem | null) => {
    setSelectedUniversity(uni);
    try {
      if (uni) localStorage.setItem(SELECTED_UNI_KEY, JSON.stringify(uni));
      else localStorage.removeItem(SELECTED_UNI_KEY);
    } catch {
      // ignore
    }
  }, []);

  const requestGpsLocation = useCallback(async (): Promise<StudentLocationState | null> => {
    if (typeof navigator === 'undefined' || !navigator.geolocation) {
      return null;
    }
    setGpsLoading(true);
    return new Promise((resolve) => {
      navigator.geolocation.getCurrentPosition(
        async (pos) => {
          const lat = Number(pos.coords.latitude.toFixed(6));
          const lng = Number(pos.coords.longitude.toFixed(6));
          let resolvedLabel = 'Vị trí hiện tại của bạn';
          try {
            const { reverseGeocodeVietnam } = await import('../utils/mapLibreConfig');
            const addr = await reverseGeocodeVietnam(lat, lng);
            if (addr && addr.trim()) resolvedLabel = addr.trim();
          } catch {
            // keep fallback label
          }
          const next: StudentLocationState = {
            latitude: lat,
            longitude: lng,
            label: resolvedLabel,
            isGps: true,
            isCustom: true,
          };
          setLocation(next);
          setGpsLoading(false);
          resolve(next);
        },
        () => {
          setGpsLoading(false);
          resolve(null);
        },
        { enableHighAccuracy: true, timeout: 10000, maximumAge: 60000 }
      );
    });
  }, [setLocation]);

  // If browser geolocation was already granted and user hasn't picked a custom address yet,
  // hydrate the top address bar automatically with their real address without prompting.
  useEffect(() => {
    if (readSavedUserLocation()) return;
    if (typeof navigator === 'undefined' || !navigator.permissions?.query) return;
    let active = true;
    navigator.permissions
      .query({ name: 'geolocation' as PermissionName })
      .then((status) => {
        if (active && status.state === 'granted') {
          requestGpsLocation().catch(() => {});
        }
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, [requestGpsLocation]);

  const openAi = useCallback((initialPrompt?: string) => {
    if (initialPrompt) setAiInitialPrompt(initialPrompt);
    setAiOpen(true);
  }, []);

  return (
    <StudentContext.Provider
      value={{
        universities,
        loadingUniversities,
        selectedUniversity,
        selectUniversity,
        location,
        setLocation,
        requestGpsLocation,
        gpsLoading,
        unreadNotifications,
        refreshUnreadCount,
        isOnline,
        aiOpen,
        openAi,
        closeAi: () => setAiOpen(false),
        aiInitialPrompt,
        clearAiInitialPrompt: () => setAiInitialPrompt(''),
        uniPickerOpen,
        openUniPicker: () => setUniPickerOpen(true),
        closeUniPicker: () => setUniPickerOpen(false),
        locationPickerOpen,
        openLocationPicker: () => setLocationPickerOpen(true),
        closeLocationPicker: () => setLocationPickerOpen(false),
      }}
    >
      {children}
    </StudentContext.Provider>
  );
};

export function useStudent() {
  const ctx = useContext(StudentContext);
  if (!ctx) throw new Error('useStudent must be used inside StudentProvider');
  return ctx;
}

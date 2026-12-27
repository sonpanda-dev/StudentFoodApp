import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { studentApi } from '../api/studentApi';
import { useAuth } from './AuthContext';
import type { UniversityItem } from '../types/student';

const SELECTED_UNI_KEY = 'sfood_student_selected_uni';
const DEFAULT_COORDS = { latitude: 21.028511, longitude: 105.803582, label: 'Khu vực Cầu Giấy, Hà Nội' };

export interface StudentLocationState {
  latitude: number;
  longitude: number;
  label: string;
  isGps?: boolean;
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
}

const StudentContext = createContext<StudentContextValue | null>(null);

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
  const [location, setLocation] = useState<StudentLocationState>(DEFAULT_COORDS);
  const [gpsLoading, setGpsLoading] = useState(false);
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const [isOnline, setIsOnline] = useState(() =>
    typeof navigator !== 'undefined' ? navigator.onLine : true
  );
  const [aiOpen, setAiOpen] = useState(false);
  const [aiInitialPrompt, setAiInitialPrompt] = useState('');
  const [uniPickerOpen, setUniPickerOpen] = useState(false);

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

  // Sync location to selected university when not using live GPS
  useEffect(() => {
    if (
      selectedUniversity?.latitude &&
      selectedUniversity?.longitude &&
      !location.isGps
    ) {
      setLocation({
        latitude: selectedUniversity.latitude,
        longitude: selectedUniversity.longitude,
        label: selectedUniversity.shortName || selectedUniversity.name,
        isGps: false,
      });
    }
  }, [selectedUniversity, location.isGps]);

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
    if (uni?.latitude && uni?.longitude) {
      setLocation({
        latitude: uni.latitude,
        longitude: uni.longitude,
        label: uni.shortName || uni.name,
        isGps: false,
      });
    }
  }, []);

  const requestGpsLocation = useCallback(async (): Promise<StudentLocationState | null> => {
    if (typeof navigator === 'undefined' || !navigator.geolocation) {
      return null;
    }
    setGpsLoading(true);
    return new Promise((resolve) => {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const next: StudentLocationState = {
            latitude: pos.coords.latitude,
            longitude: pos.coords.longitude,
            label: 'Vị trí hiện tại của bạn',
            isGps: true,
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
  }, []);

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

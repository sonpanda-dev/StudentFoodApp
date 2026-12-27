import React, { createContext, useContext, useEffect, useState } from 'react';
import {
  DEFAULT_PRESET_ID,
  getThemePreset,
  THEME_PRESETS,
  type ThemePreset,
} from '../theme/presets';

const PRESET_KEY = 'sfood_admin_theme_preset_id';
const DARK_KEY = 'sfood_admin_dark_mode';

function hexToRgbChannels(hex: string): string {
  const clean = hex.replace('#', '');
  const full =
    clean.length === 3
      ? clean
          .split('')
          .map((c) => c + c)
          .join('')
      : clean;
  const num = parseInt(full, 16);
  return `${(num >> 16) & 255} ${(num >> 8) & 255} ${num & 255}`;
}

interface ThemeContextValue {
  preset: ThemePreset;
  presets: ThemePreset[];
  isDark: boolean;
  setPresetId: (id: string) => void;
  toggleDark: () => void;
  setDark: (dark: boolean) => void;
  isPickerOpen: boolean;
  openPicker: () => void;
  closePicker: () => void;
}

const ThemeContext = createContext<ThemeContextValue | null>(null);

export const ThemeProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [presetId, setPresetIdState] = useState<string>(
    () => localStorage.getItem(PRESET_KEY) || DEFAULT_PRESET_ID
  );
  const [isDark, setIsDarkState] = useState<boolean>(() => {
    const saved = localStorage.getItem(DARK_KEY);
    if (saved !== null) return saved === 'true';
    return (
      typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-color-scheme: dark)').matches
    );
  });
  const [isPickerOpen, setIsPickerOpen] = useState(false);

  const preset = getThemePreset(presetId);

  useEffect(() => {
    const root = document.documentElement;
    const tokens = isDark ? preset.dark : preset.light;

    root.classList.toggle('dark', isDark);
    root.style.colorScheme = isDark ? 'dark' : 'light';

    const pairs: Array<[string, string]> = [
      ['--sf-primary', tokens.primary],
      ['--sf-primary-light', tokens.primaryLight],
      ['--sf-primary-dark', tokens.primaryDark],
      ['--sf-primary-container', tokens.primaryContainer],
      ['--sf-on-primary', tokens.onPrimary],
      ['--sf-on-primary-container', tokens.onPrimaryContainer],
      ['--sf-soft-container', tokens.softContainer],
      ['--sf-card-border', tokens.cardBorder],
      ['--sf-secondary-container', tokens.secondaryContainer],
      ['--sf-bg', tokens.background],
      ['--sf-surface', tokens.surface],
      ['--sf-surface-variant', tokens.surfaceVariant],
      ['--sf-on-surface', tokens.onSurface],
      ['--sf-on-surface-variant', tokens.onSurfaceVariant],
      ['--sf-outline', tokens.outline],
      ['--sf-outline-variant', tokens.outlineVariant],
      ['--sf-brand-title', tokens.brandTitle],
    ];

    for (const [cssVar, hex] of pairs) {
      root.style.setProperty(cssVar, hex);
      root.style.setProperty(`${cssVar}-rgb`, hexToRgbChannels(hex));
    }

    // Keep white-text gradient CTAs & hero banners WCAG AA compliant in both Light and Dark modes
    root.style.setProperty('--sf-btn-start', preset.light.primary);
    root.style.setProperty('--sf-btn-end', preset.light.primaryDark);

    const themeColorMeta = document.querySelector('meta[name="theme-color"]');
    if (themeColorMeta) {
      themeColorMeta.setAttribute('content', tokens.background);
    }
  }, [preset, isDark]);

  const setPresetId = (id: string) => {
    setPresetIdState(id);
    localStorage.setItem(PRESET_KEY, id);
  };

  const setDark = (dark: boolean) => {
    setIsDarkState(dark);
    localStorage.setItem(DARK_KEY, String(dark));
  };

  const toggleDark = () => setDark(!isDark);

  return (
    <ThemeContext.Provider
      value={{
        preset,
        presets: THEME_PRESETS,
        isDark,
        setPresetId,
        toggleDark,
        setDark,
        isPickerOpen,
        openPicker: () => setIsPickerOpen(true),
        closePicker: () => setIsPickerOpen(false),
      }}
    >
      {children}
    </ThemeContext.Provider>
  );
};

export function useTheme() {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error('useTheme must be used inside ThemeProvider');
  return ctx;
}

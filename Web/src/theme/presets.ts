export interface ThemePreset {
  id: string;
  displayName: string;
  description: string;
  swatchStart: string;
  swatchEnd: string;
  light: {
    primary: string;
    primaryLight: string;
    primaryDark: string;
    primaryContainer: string;
    onPrimary: string;
    onPrimaryContainer: string;
    softContainer: string;
    cardBorder: string;
    secondaryContainer: string;
    background: string;
    surface: string;
    surfaceVariant: string;
    onSurface: string;
    onSurfaceVariant: string;
    outline: string;
    outlineVariant: string;
    brandTitle: string;
  };
  dark: {
    primary: string;
    primaryLight: string;
    primaryDark: string;
    primaryContainer: string;
    onPrimary: string;
    onPrimaryContainer: string;
    softContainer: string;
    cardBorder: string;
    secondaryContainer: string;
    background: string;
    surface: string;
    surfaceVariant: string;
    onSurface: string;
    onSurfaceVariant: string;
    outline: string;
    outlineVariant: string;
    brandTitle: string;
  };
}

const LIGHT_BASE = {
  onPrimary: '#FFFFFF',
  background: '#FFFFFF',
  surface: '#FFFFFF',
  surfaceVariant: '#F2F4F1',
  onSurface: '#161816',
  onSurfaceVariant: '#4A4E4A',
  outline: '#BFC6BC',
  outlineVariant: '#E2E7E0',
  brandTitle: '#261C19',
};

const DARK_BASE = {
  onSurface: '#FFFFFF',
  onSurfaceVariant: '#BDC4BB',
  outline: '#6F776E',
  outlineVariant: '#393F39',
  brandTitle: '#FFFFFF',
};

/**
 * 8 bộ màu chủ đề chuẩn 100% từ AppThemePreset.kt trên ứng dụng Android SFood.
 */
export const THEME_PRESETS: ThemePreset[] = [
  {
    id: 'crimson_red',
    displayName: 'Đỏ Cay Nồng',
    description: 'Năng động • Mặc định',
    swatchStart: '#C81E1E',
    swatchEnd: '#F87171',
    light: {
      ...LIGHT_BASE,
      primary: '#C81E1E',
      primaryLight: '#EF4444',
      primaryDark: '#991B1B',
      primaryContainer: '#FEE2E2',
      onPrimaryContainer: '#5C0B0B',
      softContainer: '#FEF0F0',
      cardBorder: '#FADADA',
      secondaryContainer: '#F7F0F0',
    },
    dark: {
      ...DARK_BASE,
      primary: '#F87171',
      primaryLight: '#EF4444',
      primaryDark: '#991B1B',
      primaryContainer: '#5C1919',
      onPrimary: '#450707',
      onPrimaryContainer: '#FEE2E2',
      softContainer: '#5C1919',
      cardBorder: '#393F39',
      secondaryContainer: '#302727',
      background: '#161212',
      surface: '#221C1C',
      surfaceVariant: '#302727',
    },
  },
  {
    id: 'panda_green',
    displayName: 'Xanh Panda',
    description: 'Tươi mát • Tự nhiên',
    swatchStart: '#2B770F',
    swatchEnd: '#72CF43',
    light: {
      ...LIGHT_BASE,
      primary: '#2B770F',
      primaryLight: '#56BA1F',
      primaryDark: '#1F5A0A',
      primaryContainer: '#E4F4DA',
      onPrimaryContainer: '#1A430A',
      softContainer: '#EAF6E2',
      cardBorder: '#EAF3E6',
      secondaryContainer: '#F0F4EE',
    },
    dark: {
      ...DARK_BASE,
      primary: '#72CF43',
      primaryLight: '#56BA1F',
      primaryDark: '#1F5A0A',
      primaryContainer: '#254B14',
      onPrimary: '#0E2605',
      onPrimaryContainer: '#D9F7C6',
      softContainer: '#254B14',
      cardBorder: '#393F39',
      secondaryContainer: '#2A2E2A',
      background: '#121412',
      surface: '#1D201D',
      surfaceVariant: '#2A2E2A',
    },
  },
  {
    id: 'messenger_blue',
    displayName: 'Xanh Dương',
    description: 'Hiện đại • Kiểu Messenger',
    swatchStart: '#0066CC',
    swatchEnd: '#00C6FF',
    light: {
      ...LIGHT_BASE,
      primary: '#0066CC',
      primaryLight: '#38A1FF',
      primaryDark: '#004999',
      primaryContainer: '#E0F0FF',
      onPrimaryContainer: '#003266',
      softContainer: '#EBF5FF',
      cardBorder: '#DCEBFF',
      secondaryContainer: '#EEF3F8',
    },
    dark: {
      ...DARK_BASE,
      primary: '#5CB3FF',
      primaryLight: '#38A1FF',
      primaryDark: '#004999',
      primaryContainer: '#0F3560',
      onPrimary: '#002447',
      onPrimaryContainer: '#D4EAFF',
      softContainer: '#0F3560',
      cardBorder: '#393F39',
      secondaryContainer: '#272D36',
      background: '#111317',
      surface: '#1B1F26',
      surfaceVariant: '#272D36',
    },
  },
  {
    id: 'sunset_orange',
    displayName: 'Cam Ẩm Thực',
    description: 'Ấm áp • Kích thích vị giác',
    swatchStart: '#BA3B0A',
    swatchEnd: '#FB923C',
    light: {
      ...LIGHT_BASE,
      primary: '#BA3B0A',
      primaryLight: '#F97316',
      primaryDark: '#9A3412',
      primaryContainer: '#FFE8D6',
      onPrimaryContainer: '#521B03',
      softContainer: '#FFF2E8',
      cardBorder: '#FCE6D5',
      secondaryContainer: '#F7F2EE',
    },
    dark: {
      ...DARK_BASE,
      primary: '#FB923C',
      primaryLight: '#F97316',
      primaryDark: '#9A3412',
      primaryContainer: '#5C260B',
      onPrimary: '#3B1302',
      onPrimaryContainer: '#FFE4CC',
      softContainer: '#5C260B',
      cardBorder: '#393F39',
      secondaryContainer: '#302925',
      background: '#161311',
      surface: '#221D1A',
      surfaceVariant: '#302925',
    },
  },
  {
    id: 'berry_pink',
    displayName: 'Hồng Trà Sữa',
    description: 'Ngọt ngào • Trẻ trung',
    swatchStart: '#BE185D',
    swatchEnd: '#FF6BA8',
    light: {
      ...LIGHT_BASE,
      primary: '#BE185D',
      primaryLight: '#EC4899',
      primaryDark: '#831843',
      primaryContainer: '#FDE2EE',
      onPrimaryContainer: '#56092B',
      softContainer: '#FFEDF5',
      cardBorder: '#F8DCE9',
      secondaryContainer: '#F6EFF3',
    },
    dark: {
      ...DARK_BASE,
      primary: '#F472B6',
      primaryLight: '#EC4899',
      primaryDark: '#831843',
      primaryContainer: '#5B183B',
      onPrimary: '#3D0620',
      onPrimaryContainer: '#FFDCEB',
      softContainer: '#5B183B',
      cardBorder: '#393F39',
      secondaryContainer: '#30282D',
      background: '#161215',
      surface: '#221C20',
      surfaceVariant: '#30282D',
    },
  },
  {
    id: 'royal_purple',
    displayName: 'Tím Vũ Trụ',
    description: 'Cá tính • Nổi bật',
    swatchStart: '#7C3AED',
    swatchEnd: '#C084FC',
    light: {
      ...LIGHT_BASE,
      primary: '#7C3AED',
      primaryLight: '#9333EA',
      primaryDark: '#5B21B6',
      primaryContainer: '#EDE5FF',
      onPrimaryContainer: '#2E1065',
      softContainer: '#F4EFFF',
      cardBorder: '#E7DDFC',
      secondaryContainer: '#F2F0F7',
    },
    dark: {
      ...DARK_BASE,
      primary: '#A78BFA',
      primaryLight: '#9333EA',
      primaryDark: '#5B21B6',
      primaryContainer: '#351E6B',
      onPrimary: '#220A4D',
      onPrimaryContainer: '#EBE4FF',
      softContainer: '#351E6B',
      cardBorder: '#393F39',
      secondaryContainer: '#2B2835',
      background: '#131217',
      surface: '#1E1C25',
      surfaceVariant: '#2B2835',
    },
  },
  {
    id: 'ocean_teal',
    displayName: 'Ngọc Bích',
    description: 'Dịu mắt • Thanh lịch',
    swatchStart: '#0F766E',
    swatchEnd: '#2DD4BF',
    light: {
      ...LIGHT_BASE,
      primary: '#0F766E',
      primaryLight: '#14B8A6',
      primaryDark: '#115E59',
      primaryContainer: '#DCF7F3',
      onPrimaryContainer: '#083D38',
      softContainer: '#E8FAF7',
      cardBorder: '#D7F2EE',
      secondaryContainer: '#EEF5F4',
    },
    dark: {
      ...DARK_BASE,
      primary: '#2DD4BF',
      primaryLight: '#14B8A6',
      primaryDark: '#115E59',
      primaryContainer: '#11423E',
      onPrimary: '#042E2A',
      onPrimaryContainer: '#CCFBF1',
      softContainer: '#11423E',
      cardBorder: '#393F39',
      secondaryContainer: '#263030',
      background: '#101515',
      surface: '#1A2121',
      surfaceVariant: '#263030',
    },
  },
  {
    id: 'mocha_coffee',
    displayName: 'Nâu Cà Phê',
    description: 'Trầm ấm • Chill quán xá',
    swatchStart: '#8C501D',
    swatchEnd: '#D4A373',
    light: {
      ...LIGHT_BASE,
      primary: '#8C501D',
      primaryLight: '#B87333',
      primaryDark: '#6F3F14',
      primaryContainer: '#F5E6D6',
      onPrimaryContainer: '#402208',
      softContainer: '#FAF1E8',
      cardBorder: '#EFE3D7',
      secondaryContainer: '#F5F1ED',
    },
    dark: {
      ...DARK_BASE,
      primary: '#D4A373',
      primaryLight: '#B87333',
      primaryDark: '#6F3F14',
      primaryContainer: '#4A2E14',
      onPrimary: '#331A05',
      onPrimaryContainer: '#F7E7D7',
      softContainer: '#4A2E14',
      cardBorder: '#393F39',
      secondaryContainer: '#2E2A24',
      background: '#151311',
      surface: '#211E1A',
      surfaceVariant: '#2E2A24',
    },
  },
];

export const DEFAULT_PRESET_ID = 'crimson_red';

export function getThemePreset(id: string | null | undefined): ThemePreset {
  return THEME_PRESETS.find((p) => p.id === id) || THEME_PRESETS[0];
}

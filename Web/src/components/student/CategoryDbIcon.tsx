import React, { useState } from 'react';
import { DB_CATEGORY_ICON_MAP, type DbCategoryIconDef } from './categoryDbIconData';
import { CategoryIcon } from './PlaceCard';

function isImageUrl(raw?: string | null): boolean {
  if (!raw) return false;
  const trimmed = raw.trim();
  return (
    /^https?:\/\//i.test(trimmed) ||
    trimmed.startsWith('/') ||
    /^data:image\//i.test(trimmed)
  );
}

export function normalizeDbCategoryIconKey(raw?: string | null): string {
  if (!raw) return '';
  const cleaned = raw
    .trim()
    .replace(/^@drawable\//i, '')
    .replace(/\.(xml|svg|png|webp|jpg|jpeg)$/i, '')
    .toLowerCase();
  if (!cleaned) return '';
  if (DB_CATEGORY_ICON_MAP[cleaned]) return cleaned;
  const prefixed = cleaned.startsWith('ic_food_') ? cleaned : `ic_food_${cleaned}`;
  if (DB_CATEGORY_ICON_MAP[prefixed]) return prefixed;
  return '';
}

export function resolveDbCategoryVector(
  icon?: string | null,
  iconUrl?: string | null
): DbCategoryIconDef | null {
  const key = normalizeDbCategoryIconKey(icon) || normalizeDbCategoryIconKey(iconUrl);
  return key ? DB_CATEGORY_ICON_MAP[key] || null : null;
}

export function getCategoryAccentByDbIcon(
  icon?: string | null,
  iconUrl?: string | null,
  name = ''
): string {
  const key = normalizeDbCategoryIconKey(icon) || normalizeDbCategoryIconKey(iconUrl);
  switch (key) {
    case 'ic_food_milk_tea':
    case 'ic_food_drink':
    case 'ic_food_healthy':
    case 'ic_food_vegan':
      return 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300 border-emerald-500/20';
    case 'ic_food_coffee':
    case 'ic_food_breakfast':
    case 'ic_food_beer':
      return 'bg-amber-600/12 text-amber-800 dark:text-amber-300 border-amber-500/20';
    case 'ic_food_hotpot':
    case 'ic_food_korean':
    case 'ic_food_pizza':
      return 'bg-rose-500/12 text-rose-700 dark:text-rose-300 border-rose-500/20';
    case 'ic_food_fastfood':
    case 'ic_food_chicken':
    case 'ic_food_hotdog':
    case 'ic_food_chinese':
      return 'bg-orange-500/12 text-orange-700 dark:text-orange-300 border-orange-500/20';
    case 'ic_food_sweet':
    case 'ic_food_cake':
    case 'ic_food_ice_cream':
    case 'ic_food_fruit':
      return 'bg-pink-500/12 text-pink-700 dark:text-pink-300 border-pink-500/20';
    case 'ic_food_noodle':
    case 'ic_food_bun':
    case 'ic_food_seafood':
    case 'ic_food_japanese':
      return 'bg-sky-500/12 text-sky-700 dark:text-sky-300 border-sky-500/20';
    case 'ic_food_snack':
    case 'ic_food_regional':
      return 'bg-violet-500/12 text-violet-700 dark:text-violet-300 border-violet-500/20';
    case 'ic_food_rice':
      return 'bg-sf-soft text-sf-primary border-sf-card-border/80';
  }

  const n = name.toLowerCase();
  if (n.includes('trà sữa') || n.includes('đồ uống') || n.includes('nước') || n.includes('chay')) {
    return 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300 border-emerald-500/20';
  }
  if (n.includes('cafe') || n.includes('cà phê') || n.includes('bánh mì') || n.includes('nhậu')) {
    return 'bg-amber-600/12 text-amber-800 dark:text-amber-300 border-amber-500/20';
  }
  if (n.includes('lẩu') || n.includes('nướng') || n.includes('hàn')) {
    return 'bg-rose-500/12 text-rose-700 dark:text-rose-300 border-rose-500/20';
  }
  if (n.includes('gà') || n.includes('fast') || n.includes('pizza') || n.includes('burger')) {
    return 'bg-orange-500/12 text-orange-700 dark:text-orange-300 border-orange-500/20';
  }
  if (n.includes('chè') || n.includes('tráng miệng') || n.includes('kem') || n.includes('bánh ngọt')) {
    return 'bg-pink-500/12 text-pink-700 dark:text-pink-300 border-pink-500/20';
  }
  if (n.includes('bún') || n.includes('phở') || n.includes('mì') || n.includes('ốc') || n.includes('nhật')) {
    return 'bg-sky-500/12 text-sky-700 dark:text-sky-300 border-sky-500/20';
  }
  if (n.includes('ăn vặt') || n.includes('vỉa hè')) {
    return 'bg-violet-500/12 text-violet-700 dark:text-violet-300 border-violet-500/20';
  }
  return 'bg-sf-soft text-sf-primary border-sf-card-border/80';
}

export const CategoryDbIcon: React.FC<{
  icon?: string | null;
  iconUrl?: string | null;
  name: string;
  className?: string;
  imgClassName?: string;
}> = ({
  icon,
  iconUrl,
  name,
  className = 'w-6 h-6',
  imgClassName = 'w-full h-full object-cover',
}) => {
  const [imgFailed, setImgFailed] = useState(false);

  // 1. Direct image URL stored in DB (iconUrl or icon)
  const remoteUrl = isImageUrl(iconUrl)
    ? iconUrl!.trim()
    : isImageUrl(icon)
    ? icon!.trim()
    : '';
  if (remoteUrl && !imgFailed) {
    return (
      <img
        src={remoteUrl}
        alt=""
        loading="lazy"
        onError={() => setImgFailed(true)}
        className={imgClassName}
      />
    );
  }

  // 2. Database drawable icon key (ic_food_rice, ic_food_noodle, ...) synced 1:1 with Android
  const vectorDef = resolveDbCategoryVector(icon, iconUrl);
  if (vectorDef) {
    return (
      <svg
        viewBox={vectorDef.viewBox}
        preserveAspectRatio="xMidYMid meet"
        aria-hidden="true"
        className={className}
      >
        {vectorDef.paths.map((p, idx) => (
          <path
            key={idx}
            d={p.d}
            fill={p.fill ? 'currentColor' : 'none'}
            stroke={p.stroke ? 'currentColor' : undefined}
            strokeWidth={p.strokeWidth}
            strokeLinecap={p.stroke ? 'round' : undefined}
            strokeLinejoin={p.stroke ? 'round' : undefined}
            fillRule={p.evenOdd ? 'evenodd' : undefined}
            clipRule={p.evenOdd ? 'evenodd' : undefined}
          />
        ))}
      </svg>
    );
  }

  // 3. Fallback when DB has neither a valid URL nor a known icon key
  return <CategoryIcon name={name} className={className} />;
};

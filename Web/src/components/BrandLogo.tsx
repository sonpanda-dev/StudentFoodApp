import React, { useId } from 'react';

/**
 * Logo chữ "SFood" đồng bộ 100% với StudentBrandLogo trong Component.kt của bản mobile
 * (dùng đúng font_logo.ttf: chữ "S" màu brandAccent, chữ "Food" màu brandTitle).
 */
export const StudentBrandLogo: React.FC<{
  size?: 'sm' | 'md' | 'lg' | 'xl';
  className?: string;
}> = ({ size = 'md', className = '' }) => {
  const sizeClass =
    size === 'sm'
      ? 'text-[22px]'
      : size === 'md'
      ? 'text-[26px]'
      : size === 'lg'
      ? 'text-[36px]'
      : 'text-[44px]';

  return (
    <span
      aria-label="SFood"
      className={`font-logo font-extrabold tracking-[-0.03em] leading-none select-none inline-flex items-baseline ${sizeClass} ${className}`}
    >
      <span aria-hidden="true" className="text-sf-primary sf-theme-transition">
        S
      </span>
      <span aria-hidden="true" className="text-sf-brand-title sf-theme-transition">
        Food
      </span>
    </span>
  );
};

/**
 * Nét cong điểm nhấn dưới logo đồng bộ 100% với StudentBrandSwoosh trong Component.kt.
 */
export const StudentBrandSwoosh: React.FC<{ width?: number; className?: string }> = ({
  width = 112,
  className = '',
}) => {
  const gradId = useId();
  return (
    <svg
      width={width}
      height={10}
      viewBox="0 0 120 10"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
      focusable="false"
      className={className}
    >
      <defs>
        <linearGradient id={gradId} x1="0%" y1="0%" x2="100%" y2="0%">
          <stop offset="0%" stopColor="var(--sf-primary-light)" />
          <stop offset="55%" stopColor="var(--sf-primary)" />
          <stop offset="100%" stopColor="var(--sf-primary)" stopOpacity="0.18" />
        </linearGradient>
      </defs>
      <path
        d="M 2 8.2 Q 58 0.5 118 4.8"
        stroke={`url(#${gradId})`}
        strokeWidth="3"
        strokeLinecap="round"
      />
    </svg>
  );
};

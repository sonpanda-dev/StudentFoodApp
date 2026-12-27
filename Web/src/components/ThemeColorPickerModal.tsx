import React, { useId } from 'react';
import { Check, Moon, Palette, Star, Sun, UtensilsCrossed, X } from 'lucide-react';
import { useTheme } from '../context/ThemeContext';
import { AccessibleModal } from './UiPrimitives';

/**
 * Modal chọn màu chủ đề kiểu Messenger đồng bộ 100% từ ThemeColorPickerSheet.kt của SFood Android.
 */
export const ThemeColorPickerModal: React.FC = () => {
  const { preset, presets, isDark, setPresetId, toggleDark, isPickerOpen, closePicker } =
    useTheme();
  const titleId = useId();

  return (
    <AccessibleModal
      open={isPickerOpen}
      onClose={closePicker}
      labelledById={titleId}
      maxWidthClass="max-w-md"
      panelClassName="rounded-[28px] p-6 space-y-5"
    >
      {/* Header */}
      <div className="flex items-center gap-3">
        <div
          aria-hidden="true"
          className="w-11 h-11 rounded-full flex items-center justify-center text-white shrink-0"
          style={{
            background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
          }}
        >
          <Palette className="w-5 h-5" />
        </div>
        <div className="flex-1 min-w-0">
          <h2 id={titleId} className="text-base font-bold text-sf-on-surface">
            Chủ đề màu sắc
          </h2>
          <p className="text-xs text-sf-on-surface-variant">
            Đổi màu chủ đạo toàn hệ thống đồng bộ với bản mobile
          </p>
        </div>
        <button
          type="button"
          onClick={closePicker}
          aria-label="Đóng bảng chọn chủ đề"
          className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant transition"
        >
          <X aria-hidden="true" className="w-4 h-4" />
        </button>
      </div>

      {/* Light / Dark Mode Switcher */}
      <div className="flex items-center justify-between px-4 py-2.5 rounded-2xl bg-sf-surface-variant/70 border border-sf-outline-variant/60">
        <div className="flex items-center gap-2.5 text-xs font-semibold text-sf-on-surface">
          {isDark ? (
            <Moon aria-hidden="true" className="w-4 h-4 text-sf-primary" />
          ) : (
            <Sun aria-hidden="true" className="w-4 h-4 text-sf-primary" />
          )}
          <span>{isDark ? 'Giao diện Tối (Dark Mode)' : 'Giao diện Sáng (Light Mode)'}</span>
        </div>
        <button
          type="button"
          onClick={toggleDark}
          aria-pressed={isDark}
          className="px-3 py-1.5 min-h-[32px] rounded-full text-xs font-bold bg-sf-primary-container text-sf-on-primary-container hover:opacity-90 transition"
        >
          Chuyển {isDark ? 'Sáng' : 'Tối'}
        </button>
      </div>

      {/* Live Mini Preview Card (flat 0dp elevation matching ThemeLivePreviewCard) */}
      <div className="rounded-2xl bg-sf-surface border border-sf-card-border p-3.5 flex items-center gap-3 sf-theme-transition">
        <div
          aria-hidden="true"
          className="w-12 h-12 rounded-[14px] bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0"
        >
          <UtensilsCrossed className="w-6 h-6" />
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-1.5">
            <span className="text-sm font-bold text-sf-on-surface truncate">
              {preset.displayName}
            </span>
            <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-sf-primary-container text-sf-on-primary-container shrink-0">
              Đang dùng
            </span>
          </div>
          <div className="flex items-center gap-1 mt-0.5 text-xs text-sf-on-surface-variant">
            <Star
              aria-hidden="true"
              className="w-3.5 h-3.5 fill-amber-400 text-amber-500 shrink-0"
            />
            <span className="truncate">{preset.description}</span>
          </div>
        </div>
        <span className="px-3 py-1.5 rounded-xl bg-sf-primary text-sf-on-primary text-xs font-bold shrink-0">
          SFood
        </span>
      </div>

      {/* 2 rows x 4 columns Messenger-style color grid */}
      <div role="group" aria-label="Danh sách 8 bảng màu chủ đề" className="grid grid-cols-4 gap-3 pt-1">
        {presets.map((item) => {
          const isSelected = item.id === preset.id;
          return (
            <button
              key={item.id}
              type="button"
              aria-pressed={isSelected}
              aria-label={`Chọn chủ đề ${item.displayName}`}
              onClick={() => setPresetId(item.id)}
              className="flex flex-col items-center gap-1.5 py-1 rounded-2xl focus-visible:ring-2 focus-visible:ring-sf-primary focus-visible:ring-offset-2 group"
            >
              <div
                className={`w-[54px] h-[54px] p-[3px] rounded-full transition-transform duration-200 ${
                  isSelected ? 'scale-105' : 'group-hover:scale-105'
                }`}
                style={{
                  border: isSelected ? `2.5px solid var(--sf-primary)` : '2.5px solid transparent',
                }}
              >
                <div
                  className="w-full h-full rounded-full flex items-center justify-center"
                  style={{
                    background: `linear-gradient(135deg, ${item.swatchStart}, ${item.swatchEnd})`,
                  }}
                >
                  {isSelected && (
                    <Check aria-hidden="true" className="w-5 h-5 text-white stroke-[3]" />
                  )}
                </div>
              </div>
              <span
                className={`text-[11px] text-center leading-tight line-clamp-1 ${
                  isSelected
                    ? 'font-bold text-sf-primary'
                    : 'font-medium text-sf-on-surface-variant'
                }`}
              >
                {item.displayName}
              </span>
            </button>
          );
        })}
      </div>

      <button
        type="button"
        onClick={closePicker}
        className="w-full h-12 rounded-2xl bg-sf-primary text-sf-on-primary font-bold text-sm hover:opacity-95 transition"
      >
        Xong • {preset.displayName}
      </button>
    </AccessibleModal>
  );
};

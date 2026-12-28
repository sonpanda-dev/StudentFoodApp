import React, { useEffect, useMemo, useState } from 'react';
import {
  AirVent,
  Armchair,
  ArrowUpRight,
  Award,
  Car,
  Check,
  Clock,
  Coffee,
  Cookie,
  Laptop,
  MapPin,
  Moon,
  QrCode,
  RotateCcw,
  SlidersHorizontal,
  Star,
  Sun,
  Sunrise,
  Sunset,
  User,
  Users,
  Utensils,
  Wallet,
  Wifi,
  X,
} from 'lucide-react';
import { AccessibleModal } from '../UiPrimitives';
import {
  STUDENT_AMENITY_OPTIONS,
  STUDENT_BUDGET_PRESETS,
  STUDENT_DISTANCE_OPTIONS,
  STUDENT_GROUP_SIZES,
  STUDENT_MEAL_NEEDS,
  STUDENT_SCENARIOS,
  STUDENT_TIME_SLOTS,
  type AmenityId,
  type GroupSizeId,
  type MealNeedId,
  type StudentScenarioId,
  type TimeSlotId,
} from '../../utils/studentDiscoveryFilters';

export interface HomeFilterState {
  scenario: StudentScenarioId | '';
  minPrice?: number;
  maxPrice?: number;
  radiusKm: number | null;
  timeSlot: TimeSlotId | '';
  mealNeed: MealNeedId | '';
  groupSize: GroupSizeId | '';
  amenities: AmenityId[];
  minRating: number;
  openNow: boolean;
  sortBy: string;
}

export const EMPTY_HOME_FILTERS: HomeFilterState = {
  scenario: '',
  minPrice: undefined,
  maxPrice: undefined,
  radiusKm: null,
  timeSlot: '',
  mealNeed: '',
  groupSize: '',
  amenities: [],
  minRating: 0,
  openNow: false,
  sortBy: 'rating',
};

const SORT_OPTIONS = [
  { value: 'rating', label: 'Đánh giá cao' },
  { value: 'value', label: 'Vừa ngon vừa rẻ' },
  { value: 'distance', label: 'Gần tôi nhất' },
  { value: 'price_asc', label: 'Giá thấp → cao' },
  { value: 'popular', label: 'Phổ biến' },
];

export function countActiveHomeFilters(f: HomeFilterState): number {
  let count = 0;
  if (f.minPrice != null || f.maxPrice != null) count++;
  if (f.radiusKm != null) count++;
  if (f.timeSlot) count++;
  if (f.mealNeed) count++;
  if (f.groupSize) count++;
  count += f.amenities.length;
  if (f.minRating > 0) count++;
  if (f.openNow) count++;
  return count;
}

export function buildExploreUrlFromHomeFilters(
  f: HomeFilterState,
  extra?: { q?: string; universityId?: string }
): string {
  const params = new URLSearchParams();
  if (extra?.q?.trim()) params.set('q', extra.q.trim());
  if (extra?.universityId) params.set('universityId', extra.universityId);
  if (f.scenario) params.set('scenario', f.scenario);
  if (f.minPrice != null && f.minPrice > 0) params.set('minPrice', String(f.minPrice));
  if (f.maxPrice != null && f.maxPrice > 0) params.set('maxPrice', String(f.maxPrice));
  if (f.radiusKm != null) params.set('radiusKm', String(f.radiusKm));
  if (f.timeSlot) params.set('timeSlot', f.timeSlot);
  if (f.mealNeed) params.set('mealNeed', f.mealNeed);
  if (f.groupSize) params.set('groupSize', f.groupSize);
  if (f.amenities.length > 0) params.set('amenities', f.amenities.join(','));
  if (f.minRating > 0) params.set('minRating', String(f.minRating));
  if (f.openNow) params.set('openNow', 'true');
  if (f.sortBy && f.sortBy !== 'rating') params.set('sortBy', f.sortBy);
  const qs = params.toString();
  return qs ? `/student/explore?${qs}` : '/student/explore';
}

const ScenarioIcon: React.FC<{ id: StudentScenarioId; className?: string }> = ({
  id,
  className = 'w-4 h-4',
}) => {
  switch (id) {
    case 'BUDGET_25K':
      return <Wallet aria-hidden="true" className={className} />;
    case 'NEAR_CAMPUS':
      return <MapPin aria-hidden="true" className={className} />;
    case 'GROUP_BILL':
      return <Users aria-hidden="true" className={className} />;
    case 'LATE_NIGHT':
      return <Moon aria-hidden="true" className={className} />;
    case 'GOOD_AND_CHEAP':
      return <Award aria-hidden="true" className={className} />;
    case 'STUDY_DEADLINE':
      return <Laptop aria-hidden="true" className={className} />;
  }
};

const TimeSlotIcon: React.FC<{ id: TimeSlotId; className?: string }> = ({
  id,
  className = 'w-4 h-4',
}) => {
  switch (id) {
    case 'MORNING':
      return <Sunrise aria-hidden="true" className={className} />;
    case 'NOON':
      return <Sun aria-hidden="true" className={className} />;
    case 'EVENING':
      return <Sunset aria-hidden="true" className={className} />;
    case 'LATE_NIGHT':
      return <Moon aria-hidden="true" className={className} />;
  }
};

const MealNeedIcon: React.FC<{ id: MealNeedId; className?: string }> = ({
  id,
  className = 'w-4 h-4',
}) => {
  switch (id) {
    case 'FILLING':
      return <Utensils aria-hidden="true" className={className} />;
    case 'SNACK':
      return <Cookie aria-hidden="true" className={className} />;
    case 'DRINK':
      return <Coffee aria-hidden="true" className={className} />;
  }
};

const AmenityIcon: React.FC<{ id: AmenityId; className?: string }> = ({
  id,
  className = 'w-3.5 h-3.5',
}) => {
  switch (id) {
    case 'SEATING':
      return <Armchair aria-hidden="true" className={className} />;
    case 'AC':
      return <AirVent aria-hidden="true" className={className} />;
    case 'WIFI':
      return <Wifi aria-hidden="true" className={className} />;
    case 'STUDY':
      return <Laptop aria-hidden="true" className={className} />;
    case 'PARKING':
      return <Car aria-hidden="true" className={className} />;
    case 'QR':
      return <QrCode aria-hidden="true" className={className} />;
  }
};

interface HomeFilterModalProps {
  open: boolean;
  onClose: () => void;
  value: HomeFilterState;
  areaLabel: string;
  onApply: (next: HomeFilterState) => void;
  onOpenExplore: (next: HomeFilterState) => void;
}

export const HomeFilterModal: React.FC<HomeFilterModalProps> = ({
  open,
  onClose,
  value,
  areaLabel,
  onApply,
  onOpenExplore,
}) => {
  const [draft, setDraft] = useState<HomeFilterState>(value);

  useEffect(() => {
    if (open) {
      setDraft({ ...value, amenities: [...value.amenities] });
    }
  }, [open, value]);

  const draftCount = useMemo(() => countActiveHomeFilters(draft), [draft]);

  const applyScenario = (scenarioId: StudentScenarioId) => {
    if (draft.scenario === scenarioId) {
      setDraft({ ...EMPTY_HOME_FILTERS });
      return;
    }
    const def = STUDENT_SCENARIOS.find((s) => s.id === scenarioId);
    if (!def) return;
    setDraft({
      scenario: def.id,
      minPrice: def.patch.minPrice,
      maxPrice: def.patch.maxPrice,
      radiusKm: def.patch.radiusKm ?? null,
      timeSlot: def.patch.timeSlot || '',
      mealNeed: def.patch.mealNeed || '',
      groupSize: def.patch.groupSize || '',
      amenities: def.patch.amenities ? [...def.patch.amenities] : [],
      minRating: def.patch.minRating ?? 0,
      openNow: Boolean(def.patch.openNow),
      sortBy: def.patch.sortBy || 'rating',
    });
  };

  const toggleAmenity = (id: AmenityId) => {
    setDraft((prev) => ({
      ...prev,
      scenario: '',
      amenities: prev.amenities.includes(id)
        ? prev.amenities.filter((item) => item !== id)
        : [...prev.amenities, id],
    }));
  };

  return (
    <AccessibleModal
      open={open}
      onClose={onClose}
      ariaLabel="Bộ lọc quán ăn sinh viên"
      maxWidthClass="max-w-3xl"
      panelClassName="p-0 overflow-hidden flex flex-col max-h-[88dvh]"
    >
      {/* Sticky Header */}
      <div className="shrink-0 flex items-center justify-between gap-3 px-5 sm:px-6 py-4 border-b border-sf-outline-variant/70 bg-sf-surface">
        <div className="flex items-center gap-2.5 min-w-0">
          <span className="w-9 h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0">
            <SlidersHorizontal aria-hidden="true" className="w-4 h-4" />
          </span>
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <h2 className="text-base font-extrabold text-sf-on-surface tracking-tight truncate">
                Bộ lọc quán ăn sinh viên
              </h2>
              {draftCount > 0 && (
                <span className="min-w-[22px] h-5 px-1.5 rounded-full sf-gradient-btn text-white text-[11px] font-extrabold inline-flex items-center justify-center tabular-nums">
                  {draftCount}
                </span>
              )}
            </div>
            <p className="text-xs text-sf-on-surface-variant truncate">
              Tìm theo túi tiền &amp; nhu cầu quanh {areaLabel}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          {draftCount > 0 && (
            <button
              type="button"
              onClick={() => setDraft({ ...EMPTY_HOME_FILTERS })}
              className="inline-flex items-center gap-1 h-9 px-3 rounded-full text-xs font-bold text-sf-primary hover:bg-sf-soft transition"
            >
              <RotateCcw aria-hidden="true" className="w-3.5 h-3.5" />
              <span>Đặt lại</span>
            </button>
          )}
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng bộ lọc"
            className="w-10 h-10 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant flex items-center justify-center transition"
          >
            <X aria-hidden="true" className="w-5 h-5" />
          </button>
        </div>
      </div>

      {/* Scrollable Filter Body */}
      <div className="flex-1 overflow-y-auto px-5 sm:px-6 py-5 space-y-6">
        {/* Quick Student Scenarios */}
        <div className="space-y-2.5">
          <div className="flex items-center justify-between gap-2">
            <span className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant">
              Chọn nhanh theo tình huống
            </span>
            <span className="text-[11px] text-sf-on-surface-variant">1 chạm tự điền tiêu chí</span>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
            {STUDENT_SCENARIOS.map((sc) => {
              const active = draft.scenario === sc.id;
              return (
                <button
                  key={sc.id}
                  type="button"
                  aria-pressed={active}
                  onClick={() => applyScenario(sc.id)}
                  className={`group rounded-2xl p-3 text-left border transition-all flex items-center gap-2.5 min-h-[56px] ${
                    active
                      ? 'sf-gradient-btn border-transparent text-white shadow-sm'
                      : 'bg-sf-surface-variant/45 hover:bg-sf-soft/65 border-sf-outline-variant/65 hover:border-sf-primary/40 text-sf-on-surface'
                  }`}
                >
                  <span
                    className={`w-8 h-8 rounded-xl border flex items-center justify-center shrink-0 ${
                      active ? 'bg-white/20 border-white/20 text-white' : sc.accentClass
                    }`}
                  >
                    <ScenarioIcon id={sc.id} className="w-4 h-4" />
                  </span>
                  <div className="min-w-0">
                    <p className="text-xs font-extrabold truncate">{sc.title}</p>
                    <p
                      className={`text-[11px] truncate ${
                        active ? 'text-white/85' : 'text-sf-on-surface-variant'
                      }`}
                    >
                      {sc.badge}
                    </p>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        {/* 6 Core Dimensions in balanced 2-column grid on md+ */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-5 pt-4 border-t border-sf-outline-variant/60">
          {/* 1. Ngân sách */}
          <div className="space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Wallet aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                1. Ngân sách
              </span>
              {(draft.minPrice != null || draft.maxPrice != null) && (
                <button
                  type="button"
                  onClick={() =>
                    setDraft((prev) => ({
                      ...prev,
                      scenario: '',
                      minPrice: undefined,
                      maxPrice: undefined,
                    }))
                  }
                  className="text-[11px] font-bold text-sf-primary hover:underline"
                >
                  Xóa giá
                </button>
              )}
            </div>
            <div className="grid grid-cols-2 gap-2">
              {STUDENT_BUDGET_PRESETS.map((preset) => {
                const active =
                  (draft.minPrice ?? 0) === (preset.minPrice ?? 0) &&
                  draft.maxPrice === preset.maxPrice &&
                  (draft.minPrice != null || draft.maxPrice != null);
                return (
                  <button
                    key={preset.id}
                    type="button"
                    aria-pressed={active}
                    onClick={() => {
                      setDraft((prev) => ({
                        ...prev,
                        scenario: '',
                        minPrice: active ? undefined : preset.minPrice,
                        maxPrice: active ? undefined : preset.maxPrice,
                      }));
                    }}
                    className={`h-10 px-3 rounded-xl text-xs font-bold tabular-nums transition ${
                      active
                        ? 'sf-gradient-btn text-white shadow-sm'
                        : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                    }`}
                  >
                    {preset.label}
                  </button>
                );
              })}
            </div>
          </div>

          {/* 2. Khoảng cách */}
          <div className="space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                2. Khoảng cách
              </span>
              <span className="text-[11px] text-sf-on-surface-variant truncate max-w-[160px]">
                từ {areaLabel}
              </span>
            </div>
            <div className="grid grid-cols-3 gap-2">
              {STUDENT_DISTANCE_OPTIONS.map((d) => {
                const active = draft.radiusKm === d.km;
                return (
                  <button
                    key={d.km}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setDraft((prev) => ({
                        ...prev,
                        scenario: '',
                        radiusKm: active ? null : d.km,
                        sortBy: !active && prev.sortBy === 'rating' ? 'distance' : prev.sortBy,
                      }))
                    }
                    className={`h-10 rounded-xl text-xs font-bold tabular-nums transition ${
                      active
                        ? 'sf-gradient-btn text-white shadow-sm'
                        : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                    }`}
                  >
                    ≤ {d.label}
                  </button>
                );
              })}
            </div>

            <button
              type="button"
              aria-pressed={draft.openNow}
              onClick={() => setDraft((prev) => ({ ...prev, openNow: !prev.openNow }))}
              className={`w-full h-10 px-3 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition ${
                draft.openNow
                  ? 'bg-emerald-600 text-white shadow-sm'
                  : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/45'
              }`}
            >
              <Clock aria-hidden="true" className="w-3.5 h-3.5" />
              <span>Chỉ quán đang mở cửa ngay lúc này</span>
            </button>
          </div>

          {/* 3. Thời điểm */}
          <div className="space-y-2.5">
            <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
              <Clock aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              3. Thời điểm
            </span>
            <div className="grid grid-cols-2 gap-2">
              {STUDENT_TIME_SLOTS.map((slot) => {
                const active = draft.timeSlot === slot.id;
                return (
                  <button
                    key={slot.id}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setDraft((prev) => ({
                        ...prev,
                        scenario: '',
                        timeSlot: active ? '' : slot.id,
                      }))
                    }
                    className={`h-11 px-3 rounded-xl text-left flex items-center gap-2 transition ${
                      active
                        ? 'sf-gradient-btn text-white shadow-sm'
                        : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                    }`}
                  >
                    <TimeSlotIcon id={slot.id} className="w-4 h-4 shrink-0" />
                    <div className="min-w-0 leading-tight">
                      <p className="text-xs font-bold">{slot.label}</p>
                      <p
                        className={`text-[10px] ${
                          active ? 'text-white/85' : 'text-sf-on-surface-variant'
                        }`}
                      >
                        {slot.hint}
                      </p>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* 4. Nhu cầu & 5. Đi cùng ai */}
          <div className="space-y-4">
            <div className="space-y-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Utensils aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                4. Nhu cầu ăn uống
              </span>
              <div className="grid grid-cols-3 gap-2">
                {STUDENT_MEAL_NEEDS.map((m) => {
                  const active = draft.mealNeed === m.id;
                  return (
                    <button
                      key={m.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        setDraft((prev) => ({
                          ...prev,
                          scenario: '',
                          mealNeed: active ? '' : m.id,
                        }))
                      }
                      className={`h-11 px-2 rounded-xl flex items-center justify-center gap-1.5 text-xs font-bold transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                      }`}
                    >
                      <MealNeedIcon id={m.id} className="w-3.5 h-3.5 shrink-0" />
                      <span>{m.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="space-y-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Users aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                5. Đi cùng ai
              </span>
              <div className="grid grid-cols-3 gap-2">
                {STUDENT_GROUP_SIZES.map((g) => {
                  const active = draft.groupSize === g.id;
                  return (
                    <button
                      key={g.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        setDraft((prev) => ({
                          ...prev,
                          scenario: '',
                          groupSize: active ? '' : g.id,
                        }))
                      }
                      className={`h-11 px-2 rounded-xl flex items-center justify-center gap-1.5 text-xs font-bold transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                      }`}
                    >
                      {g.id === 'SOLO' ? (
                        <User aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                      ) : (
                        <Users aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                      )}
                      <span className="truncate">{g.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        </div>

        {/* 6. Tiện ích quán */}
        <div className="space-y-2.5 pt-4 border-t border-sf-outline-variant/60">
          <div className="flex items-center justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
              <Wifi aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              6. Tiện ích quán
            </span>
            <span className="text-[11px] text-sf-on-surface-variant">Có thể chọn nhiều</span>
          </div>
          <div className="flex flex-wrap gap-2">
            {STUDENT_AMENITY_OPTIONS.map((am) => {
              const active = draft.amenities.includes(am.id);
              return (
                <button
                  key={am.id}
                  type="button"
                  aria-pressed={active}
                  onClick={() => toggleAmenity(am.id)}
                  className={`inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full text-xs font-bold transition ${
                    active
                      ? 'sf-gradient-btn text-white shadow-sm'
                      : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                  }`}
                >
                  <AmenityIcon id={am.id} className="w-3.5 h-3.5 shrink-0" />
                  <span>{am.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Rating + Sort Row */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-4 border-t border-sf-outline-variant/60">
          <div className="space-y-2">
            <span className="block text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant">
              Đánh giá tối thiểu
            </span>
            <div className="grid grid-cols-3 gap-2">
              {[0, 4.0, 4.5].map((r) => {
                const active = draft.minRating === r;
                return (
                  <button
                    key={r}
                    type="button"
                    aria-pressed={active}
                    onClick={() => setDraft((prev) => ({ ...prev, scenario: '', minRating: r }))}
                    className={`h-9 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1 tabular-nums transition ${
                      active
                        ? 'sf-gradient-btn text-white'
                        : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft'
                    }`}
                  >
                    {r === 0 ? (
                      'Mọi mức'
                    ) : (
                      <>
                        <Star
                          aria-hidden="true"
                          className="w-3 h-3 fill-amber-400 text-amber-400"
                        />
                        ≥ {r}
                      </>
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="space-y-2">
            <span className="block text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant">
              Sắp xếp kết quả
            </span>
            <div className="flex flex-wrap gap-1.5">
              {SORT_OPTIONS.map((opt) => {
                const active = draft.sortBy === opt.value;
                return (
                  <button
                    key={opt.value}
                    type="button"
                    aria-pressed={active}
                    onClick={() => setDraft((prev) => ({ ...prev, sortBy: opt.value }))}
                    className={`h-9 px-3 rounded-xl text-xs font-bold transition ${
                      active
                        ? 'sf-gradient-btn text-white'
                        : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft'
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      {/* Sticky Footer Actions */}
      <div className="shrink-0 flex flex-wrap items-center justify-between gap-3 px-5 sm:px-6 py-3.5 border-t border-sf-outline-variant/70 bg-sf-surface">
        <button
          type="button"
          onClick={() => {
            onOpenExplore(draft);
            onClose();
          }}
          className="inline-flex items-center gap-1.5 h-10 px-4 rounded-full bg-sf-surface-variant/75 hover:bg-sf-soft text-sf-on-surface hover:text-sf-primary text-xs font-bold transition"
        >
          <span>Mở trang Khám phá</span>
          <ArrowUpRight aria-hidden="true" className="w-3.5 h-3.5" />
        </button>

        <div className="flex items-center gap-2 ml-auto">
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-full bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface text-xs font-bold hover:bg-sf-surface-variant transition"
          >
            Hủy
          </button>
          <button
            type="button"
            onClick={() => {
              onApply(draft);
              onClose();
            }}
            className="inline-flex items-center gap-1.5 h-10 px-5 rounded-full sf-gradient-btn text-white text-xs font-extrabold shadow-sm"
          >
            <Check aria-hidden="true" className="w-4 h-4" />
            <span>{draftCount > 0 ? `Áp dụng (${draftCount} tiêu chí)` : 'Áp dụng bộ lọc'}</span>
          </button>
        </div>
      </div>
    </AccessibleModal>
  );
};

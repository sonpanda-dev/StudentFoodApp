import React, { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AirVent,
  Armchair,
  ArrowRight,
  Award,
  Car,
  ChevronDown,
  ChevronUp,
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
} from 'lucide-react';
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
  className = 'w-3.5 h-3.5',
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
  className = 'w-3.5 h-3.5',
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

interface HomeFilterCardProps {
  id?: string;
  value: HomeFilterState;
  areaLabel: string;
  exploreUrl: string;
  onChange: React.Dispatch<React.SetStateAction<HomeFilterState>>;
  onReset: () => void;
  children?: React.ReactNode;
}

export const HomeFilterCard: React.FC<HomeFilterCardProps> = ({
  id = 'home-filter-card',
  value,
  areaLabel,
  exploreUrl,
  onChange,
  onReset,
  children,
}) => {
  const [expanded, setExpanded] = useState(true);
  const activeCount = useMemo(() => countActiveHomeFilters(value), [value]);

  const applyScenario = (scenarioId: StudentScenarioId) => {
    if (value.scenario === scenarioId) {
      onReset();
      return;
    }
    const def = STUDENT_SCENARIOS.find((s) => s.id === scenarioId);
    if (!def) return;
    onChange({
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

  const toggleAmenity = (amId: AmenityId) => {
    onChange((prev) => ({
      ...prev,
      scenario: '',
      amenities: prev.amenities.includes(amId)
        ? prev.amenities.filter((item) => item !== amId)
        : [...prev.amenities, amId],
    }));
  };

  return (
    <section
      id={id}
      aria-label="Bộ lọc quán ăn sinh viên"
      className="scroll-mt-24 rounded-[24px] bg-sf-surface border border-sf-outline-variant/75 p-5 sm:p-6 shadow-sm space-y-5"
    >
      {/* Card Header */}
      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4">
        <div className="space-y-1.5 min-w-0">
          <div className="flex flex-wrap items-center gap-2">
            <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-extrabold uppercase tracking-wider">
              <SlidersHorizontal aria-hidden="true" className="w-3.5 h-3.5" />
              Bộ lọc 6 tiêu chí sinh viên
            </span>
            {activeCount > 0 && (
              <span className="inline-flex items-center px-2.5 py-0.5 rounded-full sf-gradient-btn text-white text-[11px] font-extrabold tabular-nums">
                Đang chọn {activeCount} tiêu chí
              </span>
            )}
          </div>
          <h2 className="text-base sm:text-lg font-extrabold text-sf-on-surface tracking-tight">
            Tìm quán theo túi tiền &amp; nhu cầu quanh {areaLabel}
          </h2>
          <p className="text-xs text-sf-on-surface-variant leading-relaxed">
            Chọn nhanh tình huống sinh viên hoặc tự phối hợp ngân sách, khoảng cách, khung giờ và tiện ích ngay trên thẻ này.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2 shrink-0">
          {activeCount > 0 && (
            <button
              type="button"
              onClick={onReset}
              className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-sf-surface-variant/75 hover:bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-on-surface text-xs font-bold transition"
            >
              <RotateCcw aria-hidden="true" className="w-3.5 h-3.5" />
              <span>Đặt lại</span>
            </button>
          )}
          <button
            type="button"
            aria-expanded={expanded}
            onClick={() => setExpanded((prev) => !prev)}
            className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary hover:bg-sf-primary-container text-xs font-bold transition"
          >
            <span>{expanded ? 'Thu gọn 6 tiêu chí' : 'Mở rộng 6 tiêu chí'}</span>
            {expanded ? (
              <ChevronUp aria-hidden="true" className="w-3.5 h-3.5" />
            ) : (
              <ChevronDown aria-hidden="true" className="w-3.5 h-3.5" />
            )}
          </button>
          <Link
            to={exploreUrl}
            className="inline-flex items-center gap-1.5 h-9 px-4 rounded-full sf-gradient-btn text-white text-xs font-extrabold shadow-sm"
          >
            <span>Mở Khám phá</span>
            <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
          </Link>
        </div>
      </div>

      {/* Quick 1-Tap Student Scenarios */}
      <div className="grid grid-cols-2 sm:grid-cols-3 xl:grid-cols-6 gap-2.5">
        {STUDENT_SCENARIOS.map((sc) => {
          const active = value.scenario === sc.id;
          return (
            <button
              key={sc.id}
              type="button"
              aria-pressed={active}
              onClick={() => applyScenario(sc.id)}
              className={`group rounded-2xl p-3 text-left border transition-all flex items-center gap-2.5 min-h-[58px] ${
                active
                  ? 'sf-gradient-btn border-transparent text-white shadow-sm'
                  : 'bg-sf-surface-variant/45 hover:bg-sf-soft/65 border-sf-outline-variant/65 hover:border-sf-primary/40 text-sf-on-surface'
              }`}
            >
              <span
                className={`w-8 h-8 rounded-xl border flex items-center justify-center shrink-0 transition-transform group-hover:scale-105 ${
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

      {/* 6 Structured Student Dimensions Grid */}
      {expanded && (
        <div className="space-y-4 pt-1">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3.5">
            {/* 1. Ngân sách */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                  <Wallet aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  1. Ngân sách
                </span>
                {(value.minPrice != null || value.maxPrice != null) && (
                  <button
                    type="button"
                    onClick={() =>
                      onChange((prev) => ({
                        ...prev,
                        scenario: '',
                        minPrice: undefined,
                        maxPrice: undefined,
                      }))
                    }
                    className="text-[11px] font-bold text-sf-primary hover:underline"
                  >
                    Xóa
                  </button>
                )}
              </div>
              <div className="grid grid-cols-2 gap-1.5">
                {STUDENT_BUDGET_PRESETS.map((preset) => {
                  const active =
                    (value.minPrice ?? 0) === (preset.minPrice ?? 0) &&
                    value.maxPrice === preset.maxPrice &&
                    (value.minPrice != null || value.maxPrice != null);
                  return (
                    <button
                      key={preset.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        onChange((prev) => ({
                          ...prev,
                          scenario: '',
                          minPrice: active ? undefined : preset.minPrice,
                          maxPrice: active ? undefined : preset.maxPrice,
                        }))
                      }
                      className={`h-9 px-2.5 rounded-xl text-xs font-bold tabular-nums transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      {preset.label}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* 2. Khoảng cách + Đang mở */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                  <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  2. Khoảng cách
                </span>
                <span className="text-[11px] text-sf-on-surface-variant truncate max-w-[130px]">
                  từ {areaLabel}
                </span>
              </div>
              <div className="grid grid-cols-3 gap-1.5">
                {STUDENT_DISTANCE_OPTIONS.map((d) => {
                  const active = value.radiusKm === d.km;
                  return (
                    <button
                      key={d.km}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        onChange((prev) => ({
                          ...prev,
                          scenario: '',
                          radiusKm: active ? null : d.km,
                          sortBy: !active && prev.sortBy === 'rating' ? 'distance' : prev.sortBy,
                        }))
                      }
                      className={`h-9 rounded-xl text-xs font-bold tabular-nums transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      ≤ {d.label}
                    </button>
                  );
                })}
              </div>
              <button
                type="button"
                aria-pressed={value.openNow}
                onClick={() => onChange((prev) => ({ ...prev, openNow: !prev.openNow }))}
                className={`w-full h-9 px-3 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition ${
                  value.openNow
                    ? 'bg-emerald-600 text-white shadow-sm'
                    : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                }`}
              >
                <Clock aria-hidden="true" className="w-3.5 h-3.5" />
                <span>Chỉ quán đang mở cửa ngay</span>
              </button>
            </div>

            {/* 3. Thời điểm */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Clock aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                3. Thời điểm
              </span>
              <div className="grid grid-cols-2 gap-1.5">
                {STUDENT_TIME_SLOTS.map((slot) => {
                  const active = value.timeSlot === slot.id;
                  return (
                    <button
                      key={slot.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        onChange((prev) => ({
                          ...prev,
                          scenario: '',
                          timeSlot: active ? '' : slot.id,
                        }))
                      }
                      className={`h-9 px-2.5 rounded-xl text-left flex items-center gap-2 transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      <TimeSlotIcon id={slot.id} className="w-3.5 h-3.5 shrink-0" />
                      <span className="text-xs font-bold truncate">{slot.label}</span>
                      <span
                        className={`text-[10px] ml-auto shrink-0 ${
                          active ? 'text-white/85' : 'text-sf-on-surface-variant'
                        }`}
                      >
                        {slot.hint.replace(' – ', '-')}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* 4. Nhu cầu ăn uống */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Utensils aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                4. Nhu cầu ăn uống
              </span>
              <div className="grid grid-cols-3 gap-1.5">
                {STUDENT_MEAL_NEEDS.map((m) => {
                  const active = value.mealNeed === m.id;
                  return (
                    <button
                      key={m.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        onChange((prev) => ({
                          ...prev,
                          scenario: '',
                          mealNeed: active ? '' : m.id,
                        }))
                      }
                      className={`h-10 px-2 rounded-xl flex items-center justify-center gap-1.5 text-xs font-bold transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      <MealNeedIcon id={m.id} className="w-3.5 h-3.5 shrink-0" />
                      <span className="truncate">{m.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* 5. Đi cùng ai */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                <Users aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                5. Đi cùng ai
              </span>
              <div className="grid grid-cols-3 gap-1.5">
                {STUDENT_GROUP_SIZES.map((g) => {
                  const active = value.groupSize === g.id;
                  return (
                    <button
                      key={g.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() =>
                        onChange((prev) => ({
                          ...prev,
                          scenario: '',
                          groupSize: active ? '' : g.id,
                        }))
                      }
                      className={`h-10 px-2 rounded-xl flex items-center justify-center gap-1 text-xs font-bold transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      {g.id === 'SOLO' ? (
                        <User aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                      ) : (
                        <Users aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                      )}
                      <span className="truncate">
                        {g.id === 'SOLO' ? '1 mình' : g.label}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            {/* 6. Tiện ích quán */}
            <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/55 p-3.5 space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                  <Wifi aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  6. Tiện ích quán
                </span>
                <span className="text-[11px] text-sf-on-surface-variant">Chọn nhiều</span>
              </div>
              <div className="flex flex-wrap gap-1.5">
                {STUDENT_AMENITY_OPTIONS.map((am) => {
                  const active = value.amenities.includes(am.id);
                  return (
                    <button
                      key={am.id}
                      type="button"
                      aria-pressed={active}
                      onClick={() => toggleAmenity(am.id)}
                      className={`inline-flex items-center gap-1 h-8 px-2.5 rounded-full text-[11.5px] font-bold transition ${
                        active
                          ? 'sf-gradient-btn text-white shadow-sm'
                          : 'bg-sf-surface border border-sf-outline-variant/75 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/60'
                      }`}
                    >
                      <AmenityIcon id={am.id} className="w-3 h-3 shrink-0" />
                      <span>{am.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Bottom Bar: Min Rating + Sort */}
          <div className="flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-sf-outline-variant/55">
            <div className="flex flex-wrap items-center gap-2">
              <span className="text-xs font-bold text-sf-on-surface-variant">Đánh giá:</span>
              {[0, 4.0, 4.5].map((r) => {
                const active = value.minRating === r;
                return (
                  <button
                    key={r}
                    type="button"
                    aria-pressed={active}
                    onClick={() => onChange((prev) => ({ ...prev, scenario: '', minRating: r }))}
                    className={`h-8 px-3 rounded-full text-xs font-bold inline-flex items-center gap-1 tabular-nums transition ${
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

            <div className="flex flex-wrap items-center gap-1.5">
              <span className="text-xs font-bold text-sf-on-surface-variant mr-1">Sắp xếp:</span>
              {SORT_OPTIONS.map((opt) => {
                const active = value.sortBy === opt.value;
                return (
                  <button
                    key={opt.value}
                    type="button"
                    aria-pressed={active}
                    onClick={() => onChange((prev) => ({ ...prev, sortBy: opt.value }))}
                    className={`h-8 px-3 rounded-full text-xs font-bold transition ${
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
      )}

      {/* Attached Live Filtered Results Slot */}
      {children}
    </section>
  );
};

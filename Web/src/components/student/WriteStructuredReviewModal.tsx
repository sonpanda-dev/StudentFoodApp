import React, { useEffect, useId, useMemo, useState } from 'react';
import {
  AlertTriangle,
  Banknote,
  Calendar,
  Camera,
  CheckCircle2,
  Clock,
  ImagePlus,
  Loader2,
  Minus,
  Plus,
  ShieldCheck,
  Star,
  Utensils,
  X,
} from 'lucide-react';
import { AccessibleModal } from '../UiPrimitives';
import { formatVnd } from './PlaceCard';
import {
  DINING_MODE_OPTIONS,
  encodeOrderedItemsWithMeta,
  evaluateTrustSignals,
  formatScoreValue,
  QUICK_PRICE_PRESETS,
  REVIEW_CRITERIA,
  roundHalfStep,
  serializeReviewTags,
  STUDENT_REVIEW_TAGS,
  validateReviewDraft,
  VISIT_TIME_SLOT_OPTIONS,
  type CriterionKey,
  type DiningMode,
  type HydratedReview,
  type VisitTimeSlot,
} from '../../utils/studentReviewMeta';

export interface StructuredReviewSubmitPayload {
  rating: number;
  tasteRating: number;
  portionRating: number;
  hygieneRating: number;
  priceRating: number;
  spaceRating: number;
  serviceRating: number;
  spentAmount?: number;
  orderedItems: string[];
  diningMode: DiningMode;
  visitTimeSlot: VisitTimeSlot;
  visitedAt: string;
  title?: string;
  content: string;
  tags?: string;
  mediaUrls: string[];
}

interface WriteStructuredReviewModalProps {
  open: boolean;
  placeName: string;
  editingReview: HydratedReview | null;
  menuDishSuggestions?: Array<{ name: string; price?: number }>;
  tagPool?: string[];
  submitting: boolean;
  onClose: () => void;
  onUploadMedia: (file: File) => Promise<string>;
  onSubmit: (payload: StructuredReviewSubmitPayload) => Promise<void>;
}

function getDefaultTimeSlot(): VisitTimeSlot {
  const h = new Date().getHours();
  if (h >= 5 && h < 10) return 'MORNING';
  if (h >= 10 && h < 15) return 'NOON';
  if (h >= 15 && h < 21) return 'EVENING';
  return 'LATE_NIGHT';
}

export const WriteStructuredReviewModal: React.FC<WriteStructuredReviewModalProps> = ({
  open,
  placeName,
  editingReview,
  menuDishSuggestions = [],
  tagPool = [],
  submitting,
  onClose,
  onUploadMedia,
  onSubmit,
}) => {
  const uploadId = useId();
  const todayIso = useMemo(() => new Date().toISOString().slice(0, 10), []);

  const [scores, setScores] = useState<Record<CriterionKey, number>>({
    taste: 4.5,
    portion: 4.0,
    hygiene: 4.0,
    price: 4.5,
    service: 4.5,
    space: 4.0,
  });
  const [overallOverride, setOverallOverride] = useState<number | null>(null);
  const [dishInput, setDishInput] = useState('');
  const [orderedDishes, setOrderedDishes] = useState<string[]>([]);
  const [spentText, setSpentText] = useState('');
  const [diningMode, setDiningMode] = useState<DiningMode>('DINE_IN');
  const [visitTimeSlot, setVisitTimeSlot] = useState<VisitTimeSlot>(getDefaultTimeSlot());
  const [visitedAt, setVisitedAt] = useState(todayIso);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [selectedTags, setSelectedTags] = useState<string[]>([]);
  const [mediaUrls, setMediaUrls] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);
  const [localError, setLocalError] = useState('');

  useEffect(() => {
    if (!open) return;
    setLocalError('');
    if (editingReview) {
      setScores({
        taste: editingReview.tasteRating || editingReview.rating || 4.5,
        portion: editingReview.resolvedPortionRating || editingReview.rating || 4.0,
        hygiene: editingReview.resolvedHygieneRating || editingReview.rating || 4.0,
        price: editingReview.priceRating || editingReview.rating || 4.5,
        service: editingReview.serviceRating || editingReview.rating || 4.5,
        space: editingReview.spaceRating || editingReview.rating || 4.0,
      });
      setOverallOverride(editingReview.rating || null);
      setOrderedDishes(editingReview.cleanDishes || []);
      setDishInput('');
      setSpentText(editingReview.spentAmount ? String(Math.round(editingReview.spentAmount)) : '');
      setDiningMode(editingReview.resolvedDiningMode || 'DINE_IN');
      setVisitTimeSlot(editingReview.resolvedVisitTimeSlot || getDefaultTimeSlot());
      setVisitedAt(editingReview.resolvedVisitedAt || todayIso);
      setTitle(editingReview.title || '');
      setContent(editingReview.content || '');
      setSelectedTags(editingReview.cleanTags || []);
      setMediaUrls(editingReview.mediaUrls || []);
    } else {
      setScores({
        taste: 4.5,
        portion: 4.0,
        hygiene: 4.0,
        price: 4.5,
        service: 4.5,
        space: 4.0,
      });
      setOverallOverride(null);
      setOrderedDishes([]);
      setDishInput('');
      setSpentText('');
      setDiningMode('DINE_IN');
      setVisitTimeSlot(getDefaultTimeSlot());
      setVisitedAt(todayIso);
      setTitle('');
      setContent('');
      setSelectedTags([]);
      setMediaUrls([]);
    }
  }, [open, editingReview, todayIso]);

  const computedAverage = useMemo(() => {
    const vals = Object.values(scores);
    const avg = vals.reduce((a, b) => a + b, 0) / vals.length;
    return roundHalfStep(avg);
  }, [scores]);

  const effectiveRating = overallOverride ?? computedAverage;

  const spentNumber = useMemo(() => {
    const num = Number(spentText.replace(/[^\d]/g, ''));
    return num > 0 ? num : undefined;
  }, [spentText]);

  const allDishesForSubmit = useMemo(() => {
    const list = [...orderedDishes];
    const pending = dishInput.trim();
    if (pending && !list.includes(pending)) {
      list.push(pending);
    }
    return list;
  }, [orderedDishes, dishInput]);

  const draftTrust = useMemo(() => {
    return evaluateTrustSignals({
      isVerifiedCheckin: Boolean(editingReview?.isVerifiedCheckin),
      mediaCount: mediaUrls.length,
      spentAmount: spentNumber,
      dishesCount: allDishesForSubmit.length,
      criteriaCount: 6,
      hasContext: true,
      contentLength: content.trim().length,
      hasUniversity: true,
    });
  }, [editingReview?.isVerifiedCheckin, mediaUrls.length, spentNumber, allDishesForSubmit.length, content]);

  const liveWarning = useMemo(() => {
    if (!content.trim()) return null;
    return validateReviewDraft({
      title,
      content,
      spentAmount: spentNumber,
    });
  }, [title, content, spentNumber]);

  const availableTags = useMemo(() => {
    const merged = [...STUDENT_REVIEW_TAGS];
    for (const t of tagPool) {
      if (t && !merged.includes(t)) merged.push(t);
    }
    return merged.slice(0, 12);
  }, [tagPool]);

  const handleAddDish = (name: string, price?: number) => {
    const trimmed = name.trim();
    if (!trimmed) return;
    setOrderedDishes((prev) => (prev.includes(trimmed) ? prev : [...prev.slice(0, 5), trimmed]));
    setDishInput('');
    if (!spentText && price && price >= 5000) {
      setSpentText(String(Math.round(price)));
    }
  };

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;
    const allowed = files.slice(0, Math.max(0, 6 - mediaUrls.length));
    setUploading(true);
    setLocalError('');
    try {
      for (const file of allowed) {
        const url = await onUploadMedia(file);
        setMediaUrls((prev) => [...prev, url]);
      }
    } catch (err) {
      setLocalError(err instanceof Error ? err.message : 'Tải ảnh thất bại, vui lòng thử lại.');
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleFormSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const err = validateReviewDraft({
      title,
      content,
      spentAmount: spentNumber,
    });
    if (err) {
      setLocalError(err);
      return;
    }
    setLocalError('');

    const encodedItems = encodeOrderedItemsWithMeta(allDishesForSubmit, {
      portionRating: scores.portion,
      hygieneRating: scores.hygiene,
      diningMode,
      visitTimeSlot,
      visitedAt,
    });

    await onSubmit({
      rating: effectiveRating,
      tasteRating: scores.taste,
      portionRating: scores.portion,
      hygieneRating: scores.hygiene,
      priceRating: scores.price,
      spaceRating: scores.space,
      serviceRating: scores.service,
      spentAmount: spentNumber,
      orderedItems: encodedItems,
      diningMode,
      visitTimeSlot,
      visitedAt,
      title: title.trim() || allDishesForSubmit[0] || undefined,
      content: content.trim(),
      tags: serializeReviewTags(selectedTags),
      mediaUrls,
    });
  };

  return (
    <AccessibleModal
      open={open}
      onClose={() => {
        if (!submitting) onClose();
      }}
      title={editingReview ? 'Chỉnh sửa đánh giá sinh viên' : `Review thực tế · ${placeName}`}
      maxWidthClass="max-w-2xl"
    >
      <form onSubmit={handleFormSubmit} className="space-y-5">
        {/* Live Trust & Quality Meter */}
        <div className="rounded-2xl bg-sf-soft/75 border border-sf-card-border p-3.5 space-y-2.5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="inline-flex items-center gap-2 text-xs font-bold text-sf-on-surface">
              <ShieldCheck aria-hidden="true" className="w-4 h-4 text-emerald-500" />
              <span>Độ tin cậy bài đánh giá</span>
            </div>
            <span
              className={`px-2.5 py-0.5 rounded-full text-[11px] font-extrabold tabular-nums ${
                draftTrust.score >= 75
                  ? 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-400'
                  : 'bg-amber-500/15 text-amber-700 dark:text-amber-400'
              }`}
            >
              {draftTrust.score}/100 · {draftTrust.score >= 75 ? 'Tin cậy cao (+20 điểm)' : 'Thêm ảnh & giá (+15 điểm)'}
            </span>
          </div>
          <div className="h-1.5 w-full rounded-full bg-sf-surface overflow-hidden">
            <div
              className={`h-full rounded-full transition-all duration-300 ${
                draftTrust.score >= 75 ? 'bg-emerald-500' : 'bg-amber-500'
              }`}
              style={{ width: `${draftTrust.score}%` }}
            />
          </div>
          <div className="flex flex-wrap gap-1.5 text-[11px]">
            {[
              { ok: mediaUrls.length > 0, label: 'Ảnh món thật' },
              { ok: Boolean(spentNumber && spentNumber >= 5000), label: 'Giá thực trả' },
              { ok: allDishesForSubmit.length > 0, label: 'Tên món đã gọi' },
              { ok: content.trim().length >= 50, label: 'Nhận xét chi tiết (≥50 ký tự)' },
            ].map((item) => (
              <span
                key={item.label}
                className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full font-semibold ${
                  item.ok
                    ? 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-400'
                    : 'bg-sf-surface text-sf-on-surface-variant'
                }`}
              >
                <CheckCircle2 aria-hidden="true" className="w-3 h-3" />
                {item.label}
              </span>
            ))}
          </div>
        </div>

        {/* Section 1: Actual Experience (Dish + Price + Mode + Time + Date) */}
        <section className="space-y-3">
          <div className="flex items-center gap-2">
            <Utensils aria-hidden="true" className="w-4 h-4 text-sf-primary" />
            <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
              1. Trải nghiệm thực tế của bạn
            </h3>
          </div>

          {/* Dishes Ordered */}
          <div className="space-y-2">
            <label className="block text-xs font-semibold text-sf-on-surface-variant">
              Món bạn đã gọi (VD: Cơm gà xối mỡ, Bún bò đặc biệt)
            </label>
            <div className="flex gap-2">
              <input
                type="text"
                value={dishInput}
                onChange={(e) => setDishInput(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' && dishInput.trim()) {
                    e.preventDefault();
                    handleAddDish(dishInput);
                  }
                }}
                placeholder="Nhập tên món và bấm Thêm..."
                className="flex-1 px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <button
                type="button"
                onClick={() => handleAddDish(dishInput)}
                disabled={!dishInput.trim()}
                className="px-3.5 py-2 rounded-xl bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:border-sf-primary/50 disabled:opacity-40 transition"
              >
                + Thêm
              </button>
            </div>

            {orderedDishes.length > 0 && (
              <div className="flex flex-wrap gap-1.5">
                {orderedDishes.map((dish) => (
                  <span
                    key={dish}
                    className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold"
                  >
                    {dish}
                    <button
                      type="button"
                      aria-label={`Bỏ món ${dish}`}
                      onClick={() => setOrderedDishes((prev) => prev.filter((x) => x !== dish))}
                      className="hover:opacity-75"
                    >
                      <X aria-hidden="true" className="w-3 h-3" />
                    </button>
                  </span>
                ))}
              </div>
            )}

            {menuDishSuggestions.length > 0 && (
              <div className="flex flex-wrap items-center gap-1.5">
                <span className="text-[11px] text-sf-on-surface-variant">Gợi ý từ menu:</span>
                {menuDishSuggestions.slice(0, 6).map((item) => {
                  const picked = orderedDishes.includes(item.name);
                  return (
                    <button
                      key={item.name}
                      type="button"
                      onClick={() => handleAddDish(item.name, item.price)}
                      className={`px-2.5 py-1 rounded-full text-[11px] font-semibold border transition ${
                        picked
                          ? 'bg-sf-primary text-sf-on-primary border-sf-primary'
                          : 'bg-sf-surface border-sf-card-border text-sf-on-surface-variant hover:border-sf-primary/50'
                      }`}
                    >
                      {item.name}
                      {item.price ? ` · ${formatVnd(item.price)}` : ''}
                    </button>
                  );
                })}
              </div>
            )}
          </div>

          {/* Real Price Paid */}
          <div className="space-y-2">
            <label className="flex items-center gap-1.5 text-xs font-semibold text-sf-on-surface-variant">
              <Banknote aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Giá tiền thực tế bạn đã trả / người (VNĐ)
            </label>
            <div className="flex flex-wrap items-center gap-2">
              <input
                type="number"
                min={5000}
                max={5000000}
                step={1000}
                value={spentText}
                onChange={(e) => setSpentText(e.target.value)}
                placeholder="VD: 32000"
                className="w-40 px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums font-bold focus:outline-none focus:border-sf-primary"
              />
              <div className="flex flex-wrap gap-1.5">
                {QUICK_PRICE_PRESETS.map((amt) => {
                  const active = spentNumber === amt;
                  return (
                    <button
                      key={amt}
                      type="button"
                      onClick={() => setSpentText(String(amt))}
                      className={`px-2.5 py-1.5 rounded-full text-[11px] font-bold tabular-nums transition ${
                        active
                          ? 'bg-sf-primary text-sf-on-primary'
                          : 'bg-sf-soft text-sf-on-surface-variant hover:text-sf-on-surface'
                      }`}
                    >
                      {amt / 1000}K
                    </button>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Dining Mode + Visit Time Slot + Date */}
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <div className="space-y-1.5">
              <span className="block text-[11px] font-bold text-sf-on-surface-variant">Hình thức</span>
              <div className="flex flex-wrap gap-1.5">
                {DINING_MODE_OPTIONS.map((opt) => (
                  <button
                    key={opt.value}
                    type="button"
                    aria-pressed={diningMode === opt.value}
                    onClick={() => setDiningMode(opt.value)}
                    className={`px-2.5 py-1.5 rounded-xl text-[11px] font-bold border transition ${
                      diningMode === opt.value
                        ? 'bg-sf-primary text-sf-on-primary border-sf-primary'
                        : 'bg-sf-surface border-sf-card-border text-sf-on-surface-variant hover:border-sf-primary/50'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-1.5">
              <span className="flex items-center gap-1 text-[11px] font-bold text-sf-on-surface-variant">
                <Clock aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                Khung giờ trải nghiệm
              </span>
              <div className="grid grid-cols-2 gap-1.5">
                {VISIT_TIME_SLOT_OPTIONS.map((opt) => (
                  <button
                    key={opt.value}
                    type="button"
                    aria-pressed={visitTimeSlot === opt.value}
                    onClick={() => setVisitTimeSlot(opt.value)}
                    className={`px-2 py-1.5 rounded-xl text-[11px] font-bold border transition text-center ${
                      visitTimeSlot === opt.value
                        ? 'bg-sf-primary text-sf-on-primary border-sf-primary'
                        : 'bg-sf-surface border-sf-card-border text-sf-on-surface-variant hover:border-sf-primary/50'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="sf-review-visited-at"
                className="flex items-center gap-1 text-[11px] font-bold text-sf-on-surface-variant"
              >
                <Calendar aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                Ngày trải nghiệm
              </label>
              <input
                id="sf-review-visited-at"
                type="date"
                max={todayIso}
                value={visitedAt}
                onChange={(e) => setVisitedAt(e.target.value)}
                className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums"
              />
            </div>
          </div>
        </section>

        {/* Section 2: 6 Structured Criteria (0.5 step precision) */}
        <section className="space-y-3 pt-1 border-t border-sf-outline-variant/50">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Star aria-hidden="true" className="w-4 h-4 fill-amber-400 text-amber-500" />
              <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                2. Chấm điểm 6 tiêu chí (bước 0.5 sao)
              </h3>
            </div>
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-amber-500/12 border border-amber-500/30 text-xs font-extrabold tabular-nums text-sf-on-surface">
              <span>Tổng điểm:</span>
              <span className="text-amber-600 dark:text-amber-400">{formatScoreValue(effectiveRating)}/5</span>
              <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {REVIEW_CRITERIA.map((crit) => {
              const val = scores[crit.key];
              return (
                <div
                  key={crit.key}
                  className="p-3 rounded-2xl bg-sf-soft/60 border border-sf-card-border flex items-center justify-between gap-2"
                >
                  <div className="min-w-0">
                    <p className="text-xs font-bold text-sf-on-surface">{crit.label}</p>
                    <p className="text-[10px] text-sf-on-surface-variant truncate">{crit.hint}</p>
                  </div>

                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      aria-label={`Giảm điểm ${crit.label}`}
                      onClick={() => {
                        setOverallOverride(null);
                        setScores((prev) => ({
                          ...prev,
                          [crit.key]: roundHalfStep(prev[crit.key] - 0.5),
                        }));
                      }}
                      disabled={val <= 1}
                      className="w-7 h-7 rounded-lg bg-sf-surface border border-sf-outline-variant flex items-center justify-center text-sf-on-surface hover:border-sf-primary disabled:opacity-35 transition"
                    >
                      <Minus aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>

                    <span className="w-11 text-center text-xs font-extrabold text-sf-primary tabular-nums">
                      {formatScoreValue(val)}/5
                    </span>

                    <button
                      type="button"
                      aria-label={`Tăng điểm ${crit.label}`}
                      onClick={() => {
                        setOverallOverride(null);
                        setScores((prev) => ({
                          ...prev,
                          [crit.key]: roundHalfStep(prev[crit.key] + 0.5),
                        }));
                      }}
                      disabled={val >= 5}
                      className="w-7 h-7 rounded-lg bg-sf-surface border border-sf-outline-variant flex items-center justify-center text-sf-on-surface hover:border-sf-primary disabled:opacity-35 transition"
                    >
                      <Plus aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </section>

        {/* Section 3: Real Food Photos */}
        <section className="space-y-2.5 pt-1 border-t border-sf-outline-variant/50">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Camera aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                3. Ảnh món ăn thực tế ({mediaUrls.length}/6)
              </h3>
            </div>
            <label
              htmlFor={uploadId}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 transition"
            >
              {uploading ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {uploading ? 'Đang tải...' : 'Thêm ảnh món thật'}
              <input
                id={uploadId}
                type="file"
                accept="image/*,video/*"
                multiple
                disabled={uploading || mediaUrls.length >= 6}
                onChange={handleFileChange}
                className="sr-only"
              />
            </label>
          </div>

          {mediaUrls.length > 0 ? (
            <div className="flex flex-wrap gap-2">
              {mediaUrls.map((url, idx) => (
                <div
                  key={`${url}-${idx}`}
                  className="relative w-20 h-20 rounded-xl overflow-hidden border border-sf-card-border bg-sf-soft"
                >
                  <img
                    src={url}
                    alt={`Ảnh món ${idx + 1}`}
                    className="w-full h-full object-cover"
                  />
                  <button
                    type="button"
                    aria-label={`Xóa ảnh ${idx + 1}`}
                    onClick={() => setMediaUrls((prev) => prev.filter((_, i) => i !== idx))}
                    className="absolute top-1 right-1 w-5 h-5 rounded-full bg-black/75 text-white flex items-center justify-center hover:bg-rose-600 transition"
                  >
                    <X aria-hidden="true" className="w-3 h-3" />
                  </button>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-[11px] text-sf-on-surface-variant">
              Ảnh chụp món ăn hoặc hóa đơn thực tế giúp bài viết đạt nhãn &ldquo;Đã trải nghiệm&rdquo; và nhận tối đa +20 điểm thưởng.
            </p>
          )}
        </section>

        {/* Section 4: Detailed Student Comment & Tags */}
        <section className="space-y-3 pt-1 border-t border-sf-outline-variant/50">
          <div className="space-y-2">
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Tiêu đề ngắn gọn (VD: Giá sinh viên, phần ăn đầy đặn phù hợp ăn trưa)"
              className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
            <div className="space-y-1">
              <textarea
                required
                minLength={15}
                maxLength={2000}
                rows={4}
                value={content}
                onChange={(e) => {
                  setContent(e.target.value);
                  setLocalError('');
                }}
                placeholder="Chia sẻ trải nghiệm ăn uống thực tế: vị món ăn, độ đầy đặn của khẩu phần, vệ sinh bàn ghế, giá tiền có đáng không... (tối thiểu 15 ký tự)"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
              <div className="flex items-center justify-between text-[11px] text-sf-on-surface-variant tabular-nums">
                <span>Hệ thống tự động chặn spam, link quảng cáo &amp; đánh giá seeding</span>
                <span className={content.trim().length < 15 ? 'text-amber-600 dark:text-amber-400 font-bold' : ''}>
                  {content.trim().length}/2000 ký tự
                </span>
              </div>
            </div>
          </div>

          {/* Quick Tags */}
          <div className="space-y-1.5">
            <span className="block text-[11px] font-bold text-sf-on-surface-variant">
              Nhãn cảm nhận nhanh:
            </span>
            <div className="flex flex-wrap gap-1.5">
              {availableTags.map((tag) => {
                const active = selectedTags.includes(tag);
                return (
                  <button
                    key={tag}
                    type="button"
                    aria-pressed={active}
                    onClick={() =>
                      setSelectedTags((prev) =>
                        prev.includes(tag) ? prev.filter((x) => x !== tag) : [...prev, tag]
                      )
                    }
                    className={`px-2.5 py-1 rounded-full text-[11px] font-bold transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-soft text-sf-on-surface-variant hover:text-sf-on-surface'
                    }`}
                  >
                    #{tag}
                  </button>
                );
              })}
            </div>
          </div>
        </section>

        {/* Anti-spam warning / validation error */}
        {(localError || liveWarning) && (
          <div
            role="alert"
            className="flex items-start gap-2 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-xs text-rose-700 dark:text-rose-300 font-medium"
          >
            <AlertTriangle aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
            <span>{localError || liveWarning}</span>
          </div>
        )}

        {/* Footer CTA */}
        <div className="flex items-center justify-end gap-2 pt-2 border-t border-sf-outline-variant/50">
          <button
            type="button"
            disabled={submitting}
            onClick={onClose}
            className="px-4 py-2.5 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold hover:opacity-90 transition"
          >
            Hủy
          </button>
          <button
            type="submit"
            disabled={submitting || uploading || Boolean(liveWarning) || content.trim().length < 15}
            className="inline-flex items-center gap-2 px-5 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-45 transition"
          >
            {submitting && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
            {submitting
              ? 'Đang gửi...'
              : editingReview
              ? 'Cập nhật đánh giá'
              : 'Đăng review thực tế'}
          </button>
        </div>
      </form>
    </AccessibleModal>
  );
};

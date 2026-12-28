import type { PlaceReviewSummary, ReviewItem } from '../types/student';

export const STRUCTURED_META_PREFIX = '__sf_meta__:';

export type DiningMode = 'DINE_IN' | 'TAKEAWAY' | 'DELIVERY';
export type VisitTimeSlot = 'MORNING' | 'NOON' | 'EVENING' | 'LATE_NIGHT';
export type CriterionKey = 'taste' | 'portion' | 'hygiene' | 'service' | 'space' | 'price';

export interface StructuredMetaPayload {
  portionRating?: number;
  hygieneRating?: number;
  diningMode?: DiningMode;
  visitTimeSlot?: VisitTimeSlot;
  visitedAt?: string;
}

export interface HydratedReview extends ReviewItem {
  cleanDishes: string[];
  cleanTags: string[];
  resolvedPortionRating?: number;
  resolvedHygieneRating?: number;
  resolvedDiningMode?: DiningMode;
  resolvedVisitTimeSlot?: VisitTimeSlot;
  resolvedVisitedAt?: string;
  resolvedTrustScore: number;
  resolvedTrustLevel: 'HIGH' | 'MEDIUM' | 'STANDARD';
  resolvedTrustBadges: string[];
  hasStructuredScores: boolean;
}

export const REVIEW_CRITERIA: Array<{
  key: CriterionKey;
  label: string;
  shortLabel: string;
  hint: string;
}> = [
  { key: 'taste', label: 'Hương vị', shortLabel: 'Hương vị', hint: 'Đậm đà, hợp khẩu vị' },
  { key: 'portion', label: 'Khẩu phần', shortLabel: 'Khẩu phần', hint: 'Đầy đặn, ăn no' },
  { key: 'hygiene', label: 'Vệ sinh', shortLabel: 'Vệ sinh', hint: 'Sạch sẽ, an toàn' },
  { key: 'price', label: 'Giá cả', shortLabel: 'Giá cả', hint: 'Hợp túi tiền SV' },
  { key: 'service', label: 'Thái độ phục vụ', shortLabel: 'Phục vụ', hint: 'Nhanh nhẹn, thân thiện' },
  { key: 'space', label: 'Không gian', shortLabel: 'Không gian', hint: 'Thoáng mát, chỗ ngồi' },
];

export const DINING_MODE_OPTIONS: Array<{ value: DiningMode; label: string }> = [
  { value: 'DINE_IN', label: 'Ăn tại quán' },
  { value: 'TAKEAWAY', label: 'Mang về' },
  { value: 'DELIVERY', label: 'Giao hàng' },
];

export const VISIT_TIME_SLOT_OPTIONS: Array<{ value: VisitTimeSlot; label: string; range: string }> = [
  { value: 'MORNING', label: 'Bữa sáng', range: '06h–10h' },
  { value: 'NOON', label: 'Bữa trưa', range: '10h–14h' },
  { value: 'EVENING', label: 'Bữa tối', range: '17h–21h' },
  { value: 'LATE_NIGHT', label: 'Ăn đêm', range: 'Sau 21h' },
];

export const QUICK_PRICE_PRESETS = [20000, 25000, 32000, 40000, 50000];

export const STUDENT_REVIEW_TAGS = [
  'Ngon',
  'Giá sinh viên',
  'Khẩu phần đầy',
  'Sạch sẽ',
  'Phục vụ nhanh',
  'Chỗ ngồi thoải mái',
  'Phù hợp ăn trưa',
  'Đáng quay lại',
];

export interface ReviewReportReasonOption {
  reportType: string; // Strictly valid MySQL reports.report_type ENUM
  reportTypeCustom: string;
  label: string;
  description: string;
}

export const REVIEW_REPORT_REASONS: ReviewReportReasonOption[] = [
  {
    reportType: 'FAKE_ACCOUNT',
    reportTypeCustom: 'Đánh giá giả / Seeding',
    label: 'Đánh giá giả / Seeding',
    description: 'Nghi ngờ chủ quán tự đánh giá, nick ảo hoặc buff sao không trung thực',
  },
  {
    reportType: 'SPAM',
    reportTypeCustom: 'Spam / Quảng cáo',
    label: 'Spam / Quảng cáo rác',
    description: 'Chứa link quảng cáo, lặp nội dung vô nghĩa hoặc tuyển dụng lừa đảo',
  },
  {
    reportType: 'INCORRECT_INFO',
    reportTypeCustom: 'Sai giá tiền / thông tin món',
    label: 'Sai giá tiền hoặc thông tin món ăn',
    description: 'Giá thực trả, tên món hoặc nhận xét sai lệch rõ rệt so với thực tế quán',
  },
  {
    reportType: 'SCAM',
    reportTypeCustom: 'Ảnh không đúng thực tế',
    label: 'Ảnh món ăn không đúng thực tế',
    description: 'Dùng ảnh mạng, ảnh của quán khác hoặc nội dung dàn dựng',
  },
  {
    reportType: 'INAPPROPRIATE_CONTENT',
    reportTypeCustom: 'Ngôn từ không phù hợp',
    label: 'Ngôn từ thô tục / Xúc phạm',
    description: 'Công kích cá nhân, dùng từ ngữ thiếu văn minh hoặc vi phạm chuẩn mực cộng đồng',
  },
  {
    reportType: 'OTHER',
    reportTypeCustom: 'Lý do khác',
    label: 'Lý do khác',
    description: 'Mô tả cụ thể để Ban Quản trị xác minh nhanh hơn',
  },
];

export function roundHalfStep(val: number): number {
  const clamped = Math.max(1, Math.min(5, val));
  return Math.round(clamped * 2) / 2;
}

export function formatScoreValue(val?: number | null): string {
  if (val == null || Number.isNaN(val) || val <= 0) return '—';
  const rounded = Math.round(val * 10) / 10;
  return Number.isInteger(rounded) ? `${rounded}` : rounded.toFixed(1);
}

export function getDiningModeLabel(mode?: string | null): string | null {
  if (!mode) return null;
  return DINING_MODE_OPTIONS.find((m) => m.value === mode.toUpperCase())?.label ?? null;
}

export function getVisitTimeSlotLabel(slot?: string | null): string | null {
  if (!slot) return null;
  return VISIT_TIME_SLOT_OPTIONS.find((s) => s.value === slot.toUpperCase())?.label ?? null;
}

export function formatVisitDate(isoDate?: string | null): string | null {
  if (!isoDate) return null;
  const trimmed = isoDate.trim().slice(0, 10);
  if (!/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) return null;
  const [y, m, d] = trimmed.split('-');
  const today = new Date().toISOString().slice(0, 10);
  if (trimmed === today) return 'Hôm nay';
  return `${d}/${m}/${y}`;
}

export function parseReviewTags(raw?: string | string[] | null): string[] {
  if (!raw) return [];
  if (Array.isArray(raw)) {
    return raw
      .map((s) => String(s || '').trim().replace(/^#/, ''))
      .filter(Boolean);
  }
  const str = String(raw).trim();
  if (!str) return [];
  if (str.includes('#')) {
    return str
      .split('#')
      .map((part) => part.trim().replace(/,+$/, '').trim())
      .filter(Boolean);
  }
  return str
    .split(',')
    .map((part) => part.trim())
    .filter(Boolean);
}

export function serializeReviewTags(tags: string[]): string | undefined {
  const cleaned = tags
    .map((t) => t.trim().replace(/^#/, ''))
    .filter(Boolean);
  if (cleaned.length === 0) return undefined;
  return cleaned.map((t) => `#${t}`).join(' ');
}

export function encodeOrderedItemsWithMeta(
  dishes: string[],
  meta: StructuredMetaPayload
): string[] {
  const cleanDishes: string[] = [];
  for (const d of dishes) {
    const trimmed = d.trim();
    if (!trimmed || trimmed.startsWith(STRUCTURED_META_PREFIX)) continue;
    const clipped = trimmed.slice(0, 80);
    if (!cleanDishes.includes(clipped) && cleanDishes.length < 8) {
      cleanDishes.push(clipped);
    }
  }
  const cleanMeta: StructuredMetaPayload = {};
  if (meta.portionRating != null) cleanMeta.portionRating = roundHalfStep(meta.portionRating);
  if (meta.hygieneRating != null) cleanMeta.hygieneRating = roundHalfStep(meta.hygieneRating);
  if (meta.diningMode) cleanMeta.diningMode = meta.diningMode;
  if (meta.visitTimeSlot) cleanMeta.visitTimeSlot = meta.visitTimeSlot;
  if (meta.visitedAt) cleanMeta.visitedAt = meta.visitedAt;

  if (Object.keys(cleanMeta).length > 0) {
    cleanDishes.push(`${STRUCTURED_META_PREFIX}${JSON.stringify(cleanMeta)}`);
  }
  return cleanDishes;
}

export function extractStructuredMetaFromOrderedItems(rawItems?: string[] | null): {
  dishes: string[];
  meta: StructuredMetaPayload;
} {
  const dishes: string[] = [];
  let meta: StructuredMetaPayload = {};
  if (!Array.isArray(rawItems)) return { dishes, meta };

  for (const item of rawItems) {
    if (!item || typeof item !== 'string') continue;
    const trimmed = item.trim();
    if (!trimmed) continue;
    if (trimmed.startsWith(STRUCTURED_META_PREFIX)) {
      try {
        const parsed = JSON.parse(trimmed.slice(STRUCTURED_META_PREFIX.length));
        if (parsed && typeof parsed === 'object') {
          meta = {
            portionRating:
              typeof parsed.portionRating === 'number'
                ? roundHalfStep(parsed.portionRating)
                : meta.portionRating,
            hygieneRating:
              typeof parsed.hygieneRating === 'number'
                ? roundHalfStep(parsed.hygieneRating)
                : meta.hygieneRating,
            diningMode: parsed.diningMode || meta.diningMode,
            visitTimeSlot: parsed.visitTimeSlot || meta.visitTimeSlot,
            visitedAt: parsed.visitedAt || meta.visitedAt,
          };
        }
      } catch {
        // ignore malformed token
      }
    } else if (!dishes.includes(trimmed)) {
      dishes.push(trimmed);
    }
  }
  return { dishes, meta };
}

export function evaluateTrustSignals(params: {
  isVerifiedCheckin?: boolean;
  mediaCount: number;
  spentAmount?: number;
  dishesCount: number;
  criteriaCount: number;
  hasContext: boolean;
  contentLength: number;
  hasUniversity?: boolean;
}): { score: number; level: 'HIGH' | 'MEDIUM' | 'STANDARD'; badges: string[] } {
  let score = 15;
  const badges: string[] = [];

  const hasPhoto = params.mediaCount > 0;
  const hasPrice = Boolean(params.spentAmount && params.spentAmount >= 5000);

  if (params.isVerifiedCheckin) {
    score += 25;
    badges.push('VERIFIED_CHECKIN');
  }
  if (hasPhoto) {
    score += 22;
    badges.push('REAL_PHOTO');
  }
  if (hasPrice) {
    score += 12;
    badges.push('VERIFIED_PRICE');
  }
  if (params.dishesCount > 0) score += 4;
  if (params.criteriaCount >= 4) {
    score += 10;
    badges.push('DETAILED_CRITERIA');
  }
  if (params.hasContext) score += 4;
  if (params.contentLength >= 50) score += 5;
  if (params.hasUniversity) score += 3;

  const finalScore = Math.min(100, score);
  const verifiedExp =
    Boolean(params.isVerifiedCheckin) || (hasPhoto && hasPrice && params.criteriaCount >= 4);
  if (verifiedExp && !badges.includes('VERIFIED_EXPERIENCE')) {
    badges.unshift('VERIFIED_EXPERIENCE');
  }
  const level: 'HIGH' | 'MEDIUM' | 'STANDARD' =
    finalScore >= 75 ? 'HIGH' : finalScore >= 45 ? 'MEDIUM' : 'STANDARD';

  return { score: finalScore, level, badges };
}

export function hydrateStructuredReview(rev: ReviewItem): HydratedReview {
  const { dishes, meta } = extractStructuredMetaFromOrderedItems(rev.orderedItems);
  const cleanTags = parseReviewTags(rev.tags);

  const portionRating = rev.portionRating ?? meta.portionRating;
  const hygieneRating = rev.hygieneRating ?? meta.hygieneRating;
  const diningMode = (rev.diningMode as DiningMode | undefined) ?? meta.diningMode;
  const visitTimeSlot = (rev.visitTimeSlot as VisitTimeSlot | undefined) ?? meta.visitTimeSlot;
  const visitedAt = rev.visitedAt ?? meta.visitedAt;

  const criteriaValues = [
    rev.tasteRating,
    portionRating,
    hygieneRating,
    rev.priceRating,
    rev.serviceRating,
    rev.spaceRating,
  ].filter((v): v is number => typeof v === 'number' && v > 0);

  const computedTrust = evaluateTrustSignals({
    isVerifiedCheckin: rev.isVerifiedCheckin,
    mediaCount: rev.mediaUrls?.length || 0,
    spentAmount: rev.spentAmount,
    dishesCount: dishes.length,
    criteriaCount: criteriaValues.length,
    hasContext: Boolean(diningMode || visitTimeSlot),
    contentLength: rev.content?.trim().length || 0,
    hasUniversity: Boolean(rev.author?.universityName),
  });

  const resolvedTrustScore =
    typeof rev.trustScore === 'number' && rev.trustScore > 0
      ? rev.trustScore
      : computedTrust.score;
  const resolvedTrustLevel =
    (rev.trustLevel as 'HIGH' | 'MEDIUM' | 'STANDARD' | undefined) || computedTrust.level;
  const resolvedTrustBadges =
    Array.isArray(rev.trustBadges) && rev.trustBadges.length > 0
      ? rev.trustBadges
      : computedTrust.badges;

  return {
    ...rev,
    cleanDishes: dishes,
    cleanTags,
    resolvedPortionRating: portionRating,
    resolvedHygieneRating: hygieneRating,
    resolvedDiningMode: diningMode,
    resolvedVisitTimeSlot: visitTimeSlot,
    resolvedVisitedAt: visitedAt,
    resolvedTrustScore,
    resolvedTrustLevel,
    resolvedTrustBadges,
    hasStructuredScores: criteriaValues.length > 0,
  };
}

export interface ComputedReviewSummary {
  avgRating: number;
  totalReviews: number;
  avgSpentAmount?: number;
  verifiedCount: number;
  withPhotoCount: number;
  criteriaAverages: Record<CriterionKey, number | undefined>;
  ratingDistribution: Record<number, number>;
}

export function computeAggregateReviewMetrics(
  hydratedReviews: HydratedReview[],
  summary: PlaceReviewSummary | null,
  fallbackRating = 0,
  fallbackTotal = 0
): ComputedReviewSummary {
  const avgOf = (nums: Array<number | undefined>): number | undefined => {
    const valid = nums.filter((n): n is number => typeof n === 'number' && n > 0);
    if (valid.length === 0) return undefined;
    const avg = valid.reduce((a, b) => a + b, 0) / valid.length;
    return Math.round(avg * 10) / 10;
  };

  const criteriaAverages: Record<CriterionKey, number | undefined> = {
    taste: summary?.avgTasteRating ?? avgOf(hydratedReviews.map((r) => r.tasteRating)),
    portion:
      summary?.avgPortionRating ?? avgOf(hydratedReviews.map((r) => r.resolvedPortionRating)),
    hygiene:
      summary?.avgHygieneRating ?? avgOf(hydratedReviews.map((r) => r.resolvedHygieneRating)),
    price: summary?.avgPriceRating ?? avgOf(hydratedReviews.map((r) => r.priceRating)),
    service: summary?.avgServiceRating ?? avgOf(hydratedReviews.map((r) => r.serviceRating)),
    space: summary?.avgSpaceRating ?? avgOf(hydratedReviews.map((r) => r.spaceRating)),
  };

  const spentValues = hydratedReviews
    .map((r) => r.spentAmount)
    .filter((v): v is number => typeof v === 'number' && v >= 5000);
  const avgSpentFallback =
    spentValues.length > 0
      ? Math.round(spentValues.reduce((a, b) => a + b, 0) / spentValues.length)
      : undefined;

  const dist: Record<number, number> = { 5: 0, 4: 0, 3: 0, 2: 0, 1: 0 };
  if (summary?.ratingDistribution) {
    for (const [k, v] of Object.entries(summary.ratingDistribution)) {
      const star = Number(k);
      if (star >= 1 && star <= 5) dist[star] = Number(v) || 0;
    }
  } else {
    hydratedReviews.forEach((r) => {
      const star = Math.max(1, Math.min(5, Math.round(r.rating || 5)));
      dist[star] = (dist[star] || 0) + 1;
    });
  }

  return {
    avgRating: Number(summary?.avgRating ?? fallbackRating ?? 0),
    totalReviews: Number(summary?.totalReviews ?? fallbackTotal ?? hydratedReviews.length),
    avgSpentAmount: summary?.avgSpentAmount ?? avgSpentFallback,
    verifiedCount:
      summary?.verifiedCheckinCount ??
      hydratedReviews.filter(
        (r) =>
          r.isVerifiedCheckin || r.resolvedTrustBadges.includes('VERIFIED_EXPERIENCE')
      ).length,
    withPhotoCount:
      summary?.withPhotoCount ??
      hydratedReviews.filter((r) => (r.mediaUrls?.length || 0) > 0).length,
    criteriaAverages,
    ratingDistribution: dist,
  };
}

// ==========================================
// Client-side Anti-Spam & Quality Validation
// ==========================================
const REPEATED_CHAR_REGEX = /(.)\1{4,}/;
const REPEATED_WORD_REGEX = /\b([a-zA-ZÀ-ỹ]{2,})\b(?:\s+\1\b){3,}/i;
const SPAM_LINK_REGEX =
  /(https?:\/\/|www\.|\b[a-z0-9-]+\.(com|vn|net|org|io|xyz|shop|click)\b|zalo\.me|bit\.ly|t\.me)/i;
const PHONE_SPAM_REGEX = /(?<!\d)(?:\+84|0)[35789](?:[\s.-]?\d){8}(?!\d)/;
const SEEDING_PHRASES = [
  'nhận booking',
  'nhận viết review',
  'dịch vụ review',
  'tăng đánh giá',
  'mua đánh giá',
  'seeding uy tín',
  'liên hệ zalo',
  'ib zalo',
  'inbox zalo',
  'tuyển ctv',
  'việc nhẹ lương cao',
];

export function validateReviewDraft(params: {
  title?: string;
  content: string;
  spentAmount?: number;
}): string | null {
  const trimmed = params.content.trim();
  if (trimmed.length < 15) {
    return 'Nhận xét thực tế cần tối thiểu 15 ký tự để giúp sinh viên khác tham khảo chính xác hơn.';
  }
  const words = trimmed.split(/\s+/).filter(Boolean);
  if (words.length < 4) {
    return 'Vui lòng chia sẻ ít nhất 4 từ về hương vị, khẩu phần hoặc giá cả của món ăn.';
  }
  const fullText = `${params.title || ''} ${trimmed}`.toLowerCase();
  if (REPEATED_CHAR_REGEX.test(fullText) || REPEATED_WORD_REGEX.test(fullText)) {
    return 'Nội dung chứa ký tự hoặc từ lặp bất thường (dấu hiệu spam). Vui lòng viết tự nhiên hơn.';
  }
  if (SPAM_LINK_REGEX.test(fullText)) {
    return 'Không được chèn đường dẫn quảng cáo hoặc liên kết ngoài vào bài đánh giá.';
  }
  if (PHONE_SPAM_REGEX.test(fullText)) {
    return 'Không được chèn số điện thoại quảng cáo vào bài đánh giá sinh viên.';
  }
  for (const phrase of SEEDING_PHRASES) {
    if (fullText.includes(phrase)) {
      return 'Nội dung có dấu hiệu quảng cáo hoặc đánh giá giả (seeding).';
    }
  }
  if (params.spentAmount != null && !Number.isNaN(params.spentAmount)) {
    if (params.spentAmount < 5000 || params.spentAmount > 5000000) {
      return 'Giá tiền thực tế đã trả cần nằm trong khoảng từ 5.000đ đến 5.000.000đ.';
    }
  }
  return null;
}

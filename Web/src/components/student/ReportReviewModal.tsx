import React, { useEffect, useState } from 'react';
import { Loader2, ShieldAlert } from 'lucide-react';
import { AccessibleModal } from '../UiPrimitives';
import {
  REVIEW_REPORT_REASONS,
  type HydratedReview,
} from '../../utils/studentReviewMeta';

interface ReportReviewModalProps {
  review: HydratedReview | null;
  submitting: boolean;
  onClose: () => void;
  onSubmit: (payload: {
    reviewId: string;
    reportType: string;
    reportTypeCustom: string;
    description?: string;
  }) => Promise<void>;
}

export const ReportReviewModal: React.FC<ReportReviewModalProps> = ({
  review,
  submitting,
  onClose,
  onSubmit,
}) => {
  const [selectedIdx, setSelectedIdx] = useState(0);
  const [description, setDescription] = useState('');

  useEffect(() => {
    if (review) {
      setSelectedIdx(0);
      setDescription('');
    }
  }, [review]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!review) return;
    const reason = REVIEW_REPORT_REASONS[selectedIdx] || REVIEW_REPORT_REASONS[0];
    await onSubmit({
      reviewId: review.reviewId,
      reportType: reason.reportType,
      reportTypeCustom: reason.reportTypeCustom,
      description: description.trim() || undefined,
    });
  };

  return (
    <AccessibleModal
      open={Boolean(review)}
      onClose={() => {
        if (!submitting) onClose();
      }}
      title="Báo cáo bài đánh giá vi phạm"
      maxWidthClass="max-w-lg"
    >
      {review && (
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="flex items-start gap-2.5 p-3 rounded-2xl bg-sf-soft/75 border border-sf-card-border">
            <ShieldAlert aria-hidden="true" className="w-4 h-4 text-rose-500 shrink-0 mt-0.5" />
            <div className="min-w-0 space-y-0.5 text-xs">
              <p className="font-bold text-sf-on-surface">
                Đánh giá của {review.author?.fullName || 'Sinh viên'}
              </p>
              <p className="text-sf-on-surface-variant line-clamp-2">{review.content}</p>
            </div>
          </div>

          <fieldset className="space-y-2">
            <legend className="text-xs font-bold text-sf-on-surface mb-1.5">
              Chọn lý do báo cáo:
            </legend>
            {REVIEW_REPORT_REASONS.map((reason, idx) => {
              const checked = selectedIdx === idx;
              return (
                <label
                  key={reason.reportTypeCustom}
                  className={`flex items-start gap-3 p-3 rounded-xl border cursor-pointer transition ${
                    checked
                      ? 'bg-sf-primary-container/40 border-sf-primary'
                      : 'bg-sf-surface border-sf-card-border hover:bg-sf-soft/50'
                  }`}
                >
                  <input
                    type="radio"
                    name="reviewReportReason"
                    checked={checked}
                    onChange={() => setSelectedIdx(idx)}
                    className="mt-0.5 accent-sf-primary"
                  />
                  <div className="space-y-0.5">
                    <p className="text-xs font-bold text-sf-on-surface">{reason.label}</p>
                    <p className="text-[11px] text-sf-on-surface-variant leading-snug">
                      {reason.description}
                    </p>
                  </div>
                </label>
              );
            })}
          </fieldset>

          <div className="space-y-1.5">
            <label
              htmlFor="sf-report-review-desc"
              className="block text-xs font-semibold text-sf-on-surface-variant"
            >
              Ghi chú bổ sung (tùy chọn)
            </label>
            <textarea
              id="sf-report-review-desc"
              rows={3}
              maxLength={1000}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Cung cấp thêm thông tin để Ban Quản trị kiểm tra nhanh hơn..."
              className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
          </div>

          <p className="text-[11px] text-sf-on-surface-variant leading-relaxed">
            Các bài đánh giá nhận nhiều báo cáo hợp lệ từ cộng đồng sinh viên sẽ được hệ thống tự động tạm ẩn để kiểm duyệt.
          </p>

          <div className="flex justify-end gap-2 pt-1">
            <button
              type="button"
              disabled={submitting}
              onClick={onClose}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="inline-flex items-center gap-1.5 px-5 py-2 rounded-full bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold disabled:opacity-50 transition"
            >
              {submitting && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
              {submitting ? 'Đang gửi...' : 'Gửi báo cáo'}
            </button>
          </div>
        </form>
      )}
    </AccessibleModal>
  );
};

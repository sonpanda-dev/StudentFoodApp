import React, { useEffect, useState } from 'react';
import { Check, Clock, Loader2, MapPin, UtensilsCrossed, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { PlaceSuggestion } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  PromptDialog,
  StatusBadge,
  useToast,
} from '../components/UiPrimitives';

const STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Chờ duyệt' },
  { value: 'APPROVED', label: 'Đã duyệt' },
  { value: 'REJECTED', label: 'Đã từ chối' },
  { value: 'ALL', label: 'Tất cả' },
];

export const SuggestionsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [status, setStatus] = useState('PENDING');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<PlaceSuggestion[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionId, setActionId] = useState<string | null>(null);

  const [approveTarget, setApproveTarget] = useState<PlaceSuggestion | null>(null);
  const [rejectTarget, setRejectTarget] = useState<PlaceSuggestion | null>(null);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getSuggestions(status, page, 15);
      setItems(data?.content || []);
      setTotalPages(data?.totalPages || 0);
      setTotalElements(data?.totalElements || 0);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, page]);

  const handleConfirmApprove = async () => {
    if (!approveTarget) return;
    setActionId(approveTarget.placeId);
    try {
      await adminApi.reviewSuggestion(approveTarget.placeId, 'APPROVED', '');
      showSuccess(`Đã phê duyệt và công khai quán "${approveTarget.placeName}".`);
      setApproveTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setActionId(null);
    }
  };

  const handleConfirmReject = async (note: string) => {
    if (!rejectTarget) return;
    setActionId(rejectTarget.placeId);
    try {
      await adminApi.reviewSuggestion(rejectTarget.placeId, 'REJECTED', note);
      showSuccess(`Đã từ chối đề xuất quán "${rejectTarget.placeName}".`);
      setRejectTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setActionId(null);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Duyệt đề xuất quán mới"
        subtitle="Kiểm duyệt các quán ăn, quán vỉa hè & xe đẩy do sinh viên đóng góp"
        onRefresh={load}
      />

      <AdminFilterChips
        ariaLabel="Lọc trạng thái đề xuất quán"
        options={STATUS_OPTIONS}
        selected={status}
        onSelect={(val) => {
          setStatus(val);
          setPage(0);
        }}
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState
            title="Không có đề xuất quán nào"
            subtitle="Chưa có đề xuất nào trong trạng thái này."
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Quán ăn</th>
                  <th className="py-3.5 px-4">Địa chỉ &amp; Giờ bán</th>
                  <th className="py-3.5 px-4">Giá / Loại</th>
                  <th className="py-3.5 px-4">Người gửi</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((item) => {
                  const isBusy = actionId === item.placeId;
                  return (
                    <tr key={item.placeId} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-3">
                          {item.images?.[0] ? (
                            <img
                              src={item.images[0]}
                              alt={item.placeName}
                              loading="lazy"
                              width={44}
                              height={44}
                              className="w-11 h-11 rounded-xl object-cover border border-sf-outline-variant shrink-0"
                            />
                          ) : (
                            <div
                              aria-hidden="true"
                              className="w-11 h-11 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0"
                            >
                              <UtensilsCrossed className="w-5 h-5" />
                            </div>
                          )}
                          <div className="min-w-0">
                            <p
                              title={item.placeName}
                              className="font-bold text-sf-on-surface truncate max-w-[220px]"
                            >
                              {item.placeName}
                            </p>
                            <p
                              title={item.description || undefined}
                              className="text-xs text-sf-on-surface-variant line-clamp-1 max-w-[220px]"
                            >
                              {item.description || 'Không có mô tả'}
                            </p>
                          </div>
                        </div>
                      </td>
                      <td className="py-3.5 px-4 max-w-[260px]">
                        <div className="flex items-start gap-1.5 text-xs text-sf-on-surface">
                          <MapPin
                            aria-hidden="true"
                            className="w-3.5 h-3.5 text-sf-primary shrink-0 mt-0.5"
                          />
                          <span title={item.address || undefined} className="line-clamp-2">
                            {item.address || '—'}
                          </span>
                        </div>
                        {item.openingHours && (
                          <div className="flex items-center gap-1.5 text-[11px] text-sf-on-surface-variant mt-1">
                            <Clock aria-hidden="true" className="w-3 h-3" />
                            <span>{item.openingHours}</span>
                          </div>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs tabular-nums">
                        <div className="font-semibold text-sf-on-surface">
                          {item.priceRange || '—'}
                        </div>
                        <div className="text-[11px] text-sf-on-surface-variant">
                          {item.cuisine || item.placeType || 'Quán ăn'}
                        </div>
                      </td>
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-semibold text-sf-on-surface">
                          {item.suggesterName || 'Sinh viên'}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(item.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={item.status} />
                        {item.reviewNote && (
                          <p
                            title={item.reviewNote}
                            className="text-[11px] text-sf-on-surface-variant mt-1 max-w-[160px] truncate"
                          >
                            {item.reviewNote}
                          </p>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        {item.status === 'PENDING' ? (
                          <div className="inline-flex items-center gap-1.5">
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => setApproveTarget(item)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
                            >
                              {isBusy ? (
                                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                              ) : (
                                <Check aria-hidden="true" className="w-3.5 h-3.5" />
                              )}
                              Duyệt
                            </button>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => setRejectTarget(item)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-sf-status-closed text-xs font-semibold disabled:opacity-50 transition"
                            >
                              <X aria-hidden="true" className="w-3.5 h-3.5" /> Từ chối
                            </button>
                          </div>
                        ) : (
                          <span className="text-xs text-sf-on-surface-variant">Đã xử lý</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
        <Pagination
          page={page}
          totalPages={totalPages}
          totalElements={totalElements}
          onPageChange={setPage}
        />
      </AdminCard>

      <ConfirmDialog
        open={Boolean(approveTarget)}
        title="Phê duyệt quán ăn mới?"
        message={
          approveTarget
            ? `Phê duyệt và công khai quán "${approveTarget.placeName}" trên ứng dụng SFood?`
            : ''
        }
        confirmLabel="Phê duyệt & công khai"
        variant="primary"
        loading={Boolean(approveTarget && actionId === approveTarget.placeId)}
        onConfirm={handleConfirmApprove}
        onCancel={() => setApproveTarget(null)}
      />

      <PromptDialog
        open={Boolean(rejectTarget)}
        title="Từ chối đề xuất quán mới"
        message={
          rejectTarget ? `Nhập lý do từ chối quán "${rejectTarget.placeName}".` : undefined
        }
        label="Lý do từ chối"
        initialValue="Thông tin chưa rõ ràng"
        required
        confirmLabel="Xác nhận từ chối"
        variant="danger"
        loading={Boolean(rejectTarget && actionId === rejectTarget.placeId)}
        onConfirm={handleConfirmReject}
        onCancel={() => setRejectTarget(null)}
      />
    </div>
  );
};

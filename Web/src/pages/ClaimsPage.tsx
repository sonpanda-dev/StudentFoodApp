import React, { useEffect, useState } from 'react';
import { Check, ExternalLink, Loader2, MapPin, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { PlaceClaim } from '../types/api';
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
  { value: 'REJECTED', label: 'Từ chối' },
  { value: 'ALL', label: 'Tất cả' },
];

interface ParsedLocationChangeNote {
  latitude?: number;
  longitude?: number;
  oldAddress?: string;
  reason?: string;
}

function parseLocationChangeNote(note?: string): ParsedLocationChangeNote | null {
  if (!note || !note.startsWith('LOCATION_CHANGE::')) return null;
  try {
    return JSON.parse(note.slice('LOCATION_CHANGE::'.length)) as ParsedLocationChangeNote;
  } catch {
    return null;
  }
}

export const ClaimsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [status, setStatus] = useState('PENDING');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<PlaceClaim[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);
  const [expandedImgs, setExpandedImgs] = useState<Record<number, boolean>>({});
  const [approveTarget, setApproveTarget] = useState<PlaceClaim | null>(null);
  const [rejectTarget, setRejectTarget] = useState<PlaceClaim | null>(null);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getClaims(status, page, 15);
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

  const confirmApprove = async () => {
    if (!approveTarget) return;
    const claim = approveTarget;
    const isLocationChange = claim.proofImage === 'PLACE_LOCATION_CHANGE';
    setBusyId(claim.claimId);
    try {
      await adminApi.approveClaim(claim.claimId);
      setApproveTarget(null);
      showSuccess(
        isLocationChange
          ? `Đã phê duyệt đổi địa chỉ cho "${claim.placeName || claim.placeId}".`
          : `Đã phê duyệt hồ sơ chủ quán cho "${claim.ownerName || claim.ownerId}".`
      );
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const confirmReject = async (reason: string) => {
    if (!rejectTarget) return;
    const claim = rejectTarget;
    const isLocationChange = claim.proofImage === 'PLACE_LOCATION_CHANGE';
    setBusyId(claim.claimId);
    try {
      await adminApi.rejectClaim(claim.claimId, reason);
      setRejectTarget(null);
      showSuccess(
        isLocationChange
          ? `Đã từ chối yêu cầu đổi địa chỉ #${claim.claimId}.`
          : `Đã từ chối hồ sơ chủ quán #${claim.claimId}.`
      );
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const approveIsLocation = approveTarget?.proofImage === 'PLACE_LOCATION_CHANGE';
  const rejectIsLocation = rejectTarget?.proofImage === 'PLACE_LOCATION_CHANGE';

  return (
    <div className="space-y-5">
      <PageHeader
        title="Duyệt hồ sơ chủ quán & Đổi địa chỉ"
        subtitle="Xác minh hồ sơ nhận quyền sở hữu quán (OWNER) và xét duyệt yêu cầu đổi địa chỉ / tọa độ từ chủ quán"
        onRefresh={load}
      />

      <AdminFilterChips
        ariaLabel="Lọc theo trạng thái hồ sơ"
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
          <EmptyState title="Không có hồ sơ chủ quán nào" subtitle="Danh sách đang trống." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th scope="col" className="py-3.5 px-4">Mã / Quán ăn</th>
                  <th scope="col" className="py-3.5 px-4">Người yêu cầu</th>
                  <th scope="col" className="py-3.5 px-4">Chứng từ</th>
                  <th scope="col" className="py-3.5 px-4">Ghi chú</th>
                  <th scope="col" className="py-3.5 px-4">Trạng thái</th>
                  <th scope="col" className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((c) => {
                  const isLocationChange = c.proofImage === 'PLACE_LOCATION_CHANGE';
                  const locNote = isLocationChange ? parseLocationChangeNote(c.note) : null;
                  const imgs = c.proofImages?.length
                    ? c.proofImages
                    : c.proofImage &&
                      c.proofImage !== 'PLACE_LOCATION_CHANGE' &&
                      c.proofImage !== 'PLACE_DELETE_REQUEST'
                    ? [c.proofImage]
                    : [];
                  const isExpanded = Boolean(expandedImgs[c.claimId]);
                  const visibleImgs = isExpanded ? imgs : imgs.slice(0, 3);
                  const remainingCount = imgs.length - visibleImgs.length;
                  const isBusy = busyId === c.claimId;

                  return (
                    <tr key={c.claimId} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 max-w-[280px]">
                        <div className="flex flex-wrap items-center gap-1.5">
                          <p className="font-bold text-sf-on-surface tabular-nums">
                            #{c.claimId} · {c.placeName || c.placeId}
                          </p>
                          {isLocationChange && (
                            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold">
                              <MapPin aria-hidden="true" className="w-3 h-3" /> Đổi địa chỉ
                            </span>
                          )}
                        </div>
                        {isLocationChange ? (
                          <div className="mt-1 space-y-0.5 text-xs">
                            {locNote?.oldAddress && (
                              <p className="text-sf-on-surface-variant line-clamp-1">
                                Cũ: {locNote.oldAddress}
                              </p>
                            )}
                            <p className="font-semibold text-sf-on-surface line-clamp-2">
                              Mới: {c.address || '—'}
                            </p>
                            {locNote?.latitude != null && locNote?.longitude != null && (
                              <a
                                href={`https://www.google.com/maps?q=${locNote.latitude},${locNote.longitude}`}
                                target="_blank"
                                rel="noreferrer"
                                className="inline-flex items-center gap-1 text-[11px] font-bold text-sf-primary hover:underline tabular-nums"
                              >
                                Xem ghim mới ({Number(locNote.latitude).toFixed(5)},{' '}
                                {Number(locNote.longitude).toFixed(5)}){' '}
                                <ExternalLink aria-hidden="true" className="w-3 h-3" />
                                <span className="sr-only"> (mở trong tab mới)</span>
                              </a>
                            )}
                          </div>
                        ) : (
                          <p className="text-xs text-sf-on-surface-variant line-clamp-1">
                            {c.address || '—'}
                          </p>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-bold text-sf-on-surface">{c.ownerName || c.ownerId}</p>
                        <p className="text-sf-on-surface-variant tabular-nums">{c.phone || '—'}</p>
                        <p className="text-[11px] text-sf-on-surface-variant/80 tabular-nums">
                          {formatDateTime(c.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4">
                        {imgs.length > 0 ? (
                          <div className="flex flex-wrap items-center gap-1.5">
                            {visibleImgs.map((url, idx) => (
                              <a
                                key={`${c.claimId}-img-${idx}`}
                                href={url}
                                target="_blank"
                                rel="noreferrer"
                                className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-primary hover:opacity-85 transition"
                              >
                                Ảnh {idx + 1}{' '}
                                <ExternalLink aria-hidden="true" className="w-3 h-3" />
                                <span className="sr-only"> (mở trong tab mới)</span>
                              </a>
                            ))}
                            {remainingCount > 0 && (
                              <button
                                type="button"
                                aria-expanded={isExpanded}
                                onClick={() =>
                                  setExpandedImgs((prev) => ({ ...prev, [c.claimId]: true }))
                                }
                                className="px-2.5 py-1 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-bold hover:text-sf-primary transition tabular-nums"
                              >
                                +{remainingCount}
                              </button>
                            )}
                            {isExpanded && imgs.length > 3 && (
                              <button
                                type="button"
                                aria-expanded={isExpanded}
                                onClick={() =>
                                  setExpandedImgs((prev) => ({ ...prev, [c.claimId]: false }))
                                }
                                className="px-2.5 py-1 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold hover:text-sf-primary transition"
                              >
                                Thu gọn
                              </button>
                            )}
                          </div>
                        ) : (
                          <span className="text-xs text-sf-on-surface-variant">Không có ảnh</span>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant max-w-[220px]">
                        <p className="line-clamp-2">
                          {isLocationChange ? locNote?.reason || 'Yêu cầu cập nhật địa chỉ' : c.note || '—'}
                        </p>
                        {c.rejectReason && (
                          <p
                            className="mt-1 text-[11px] font-medium"
                            style={{ color: 'var(--sf-status-closed)' }}
                          >
                            Lý do: {c.rejectReason}
                          </p>
                        )}
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={c.status} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        {c.status === 'PENDING' ? (
                          <div className="inline-flex items-center gap-1.5">
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => setApproveTarget(c)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
                            >
                              {isBusy && approveTarget?.claimId === c.claimId ? (
                                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                              ) : (
                                <Check aria-hidden="true" className="w-3.5 h-3.5" />
                              )}
                              Duyệt
                            </button>
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => setRejectTarget(c)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-sf-status-closed hover:border-sf-status-closed/40 text-xs font-semibold disabled:opacity-50 transition"
                            >
                              {isBusy && rejectTarget?.claimId === c.claimId ? (
                                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                              ) : (
                                <X aria-hidden="true" className="w-3.5 h-3.5" />
                              )}
                              Từ chối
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
        title={approveIsLocation ? 'Phê duyệt đổi địa chỉ?' : 'Phê duyệt hồ sơ chủ quán?'}
        message={
          approveTarget
            ? approveIsLocation
              ? `Phê duyệt ĐỔI ĐỊA CHỈ cho quán "${approveTarget.placeName || approveTarget.placeId}" sang "${
                  approveTarget.address || 'địa chỉ mới'
                }"?`
              : `Phê duyệt hồ sơ chủ quán cho "${approveTarget.ownerName || approveTarget.ownerId}" đối với quán "${
                  approveTarget.placeName || approveTarget.placeId
                }"?`
            : ''
        }
        confirmLabel="Phê duyệt"
        loading={Boolean(approveTarget && busyId === approveTarget.claimId)}
        onConfirm={confirmApprove}
        onCancel={() => {
          if (busyId === null) setApproveTarget(null);
        }}
      />

      <PromptDialog
        open={Boolean(rejectTarget)}
        title={rejectIsLocation ? 'Từ chối yêu cầu đổi địa chỉ' : 'Từ chối hồ sơ chủ quán'}
        message={
          rejectTarget
            ? `Yêu cầu #${rejectTarget.claimId} — ${rejectTarget.placeName || rejectTarget.placeId}`
            : undefined
        }
        label={
          rejectIsLocation
            ? 'Lý do từ chối yêu cầu đổi địa chỉ'
            : 'Lý do từ chối hồ sơ'
        }
        initialValue={
          rejectIsLocation
            ? 'Địa chỉ mới chưa khớp ảnh thực tế'
            : 'Giấy tờ chứng minh chưa hợp lệ'
        }
        placeholder="Nhập lý do từ chối..."
        confirmLabel="Từ chối"
        variant="danger"
        required
        loading={Boolean(rejectTarget && busyId === rejectTarget.claimId)}
        onConfirm={confirmReject}
        onCancel={() => {
          if (busyId === null) setRejectTarget(null);
        }}
      />
    </div>
  );
};

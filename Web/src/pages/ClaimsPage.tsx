import React, { useEffect, useState } from 'react';
import { Check, ExternalLink, MapPin, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { PlaceClaim } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  StatusBadge,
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
  const [status, setStatus] = useState('PENDING');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<PlaceClaim[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);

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

  const handleApprove = async (claim: PlaceClaim) => {
    const isLocationChange = claim.proofImage === 'PLACE_LOCATION_CHANGE';
    const confirmMsg = isLocationChange
      ? `Phê duyệt ĐỔI ĐỊA CHỈ cho quán "${claim.placeName || claim.placeId}" sang "${
          claim.address || 'địa chỉ mới'
        }"?`
      : `Phê duyệt hồ sơ chủ quán cho "${claim.ownerName || claim.ownerId}" đối với quán "${
          claim.placeName || claim.placeId
        }"?`;
    if (!window.confirm(confirmMsg)) return;
    setBusyId(claim.claimId);
    try {
      await adminApi.approveClaim(claim.claimId);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleReject = async (claim: PlaceClaim) => {
    const isLocationChange = claim.proofImage === 'PLACE_LOCATION_CHANGE';
    const reason = window.prompt(
      isLocationChange ? 'Nhập lý do từ chối yêu cầu đổi địa chỉ:' : 'Nhập lý do từ chối hồ sơ:',
      isLocationChange ? 'Địa chỉ mới chưa khớp ảnh thực tế' : 'Giấy tờ chứng minh chưa hợp lệ'
    );
    if (reason === null) return;
    setBusyId(claim.claimId);
    try {
      await adminApi.rejectClaim(claim.claimId, reason);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Duyệt hồ sơ chủ quán & Đổi địa chỉ"
        subtitle="Xác minh hồ sơ nhận quyền sở hữu quán (OWNER) và xét duyệt yêu cầu đổi địa chỉ / tọa độ từ chủ quán"
        onRefresh={load}
      />

      <AdminFilterChips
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
                  <th className="py-3.5 px-4">Mã / Quán ăn</th>
                  <th className="py-3.5 px-4">Người yêu cầu</th>
                  <th className="py-3.5 px-4">Chứng từ</th>
                  <th className="py-3.5 px-4">Ghi chú</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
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
                  return (
                    <tr key={c.claimId} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 max-w-[280px]">
                        <div className="flex flex-wrap items-center gap-1.5">
                          <p className="font-bold text-sf-on-surface">
                            #{c.claimId} · {c.placeName || c.placeId}
                          </p>
                          {isLocationChange && (
                            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-primary text-[10px] font-bold">
                              <MapPin className="w-3 h-3" /> Đổi địa chỉ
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
                                className="inline-flex items-center gap-1 text-[11px] font-bold text-sf-primary hover:underline"
                              >
                                Xem ghim mới ({Number(locNote.latitude).toFixed(5)},{' '}
                                {Number(locNote.longitude).toFixed(5)}){' '}
                                <ExternalLink className="w-3 h-3" />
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
                        <p className="text-sf-on-surface-variant">{c.phone || '—'}</p>
                        <p className="text-[11px] text-sf-on-surface-variant/75">
                          {formatDateTime(c.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4">
                        {imgs.length > 0 ? (
                          <div className="flex flex-wrap items-center gap-1.5">
                            {imgs.slice(0, 3).map((url, idx) => (
                              <a
                                key={idx}
                                href={url}
                                target="_blank"
                                rel="noreferrer"
                                className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-primary hover:opacity-85"
                              >
                                Ảnh {idx + 1} <ExternalLink className="w-3 h-3" />
                              </a>
                            ))}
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
                          <p className="text-rose-500 mt-1 text-[11px]">Lý do: {c.rejectReason}</p>
                        )}
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={c.status} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        {c.status === 'PENDING' ? (
                          <div className="inline-flex items-center gap-1.5">
                            <button
                              disabled={busyId === c.claimId}
                              onClick={() => handleApprove(c)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50"
                            >
                              <Check className="w-3.5 h-3.5" /> Duyệt
                            </button>
                            <button
                              disabled={busyId === c.claimId}
                              onClick={() => handleReject(c)}
                              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-rose-600 text-xs font-semibold disabled:opacity-50"
                            >
                              <X className="w-3.5 h-3.5" /> Từ chối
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
    </div>
  );
};

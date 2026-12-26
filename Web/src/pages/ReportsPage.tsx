import React, { useEffect, useState } from 'react';
import { Check, ExternalLink, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { ViolationReport } from '../types/api';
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
  { value: 'PENDING', label: 'Chờ xử lý' },
  { value: 'RESOLVED', label: 'Đã xử lý' },
  { value: 'REJECTED', label: 'Đã bác bỏ' },
  { value: 'ALL', label: 'Tất cả' },
];

export const ReportsPage: React.FC = () => {
  const [status, setStatus] = useState('PENDING');
  const [targetType, setTargetType] = useState('ALL');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<ViolationReport[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getReports(status, targetType, page, 15);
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
  }, [status, targetType, page]);

  const handleResolve = async (report: ViolationReport, action: 'RESOLVED' | 'REJECTED') => {
    const note = window.prompt(
      action === 'RESOLVED' ? 'Ghi chú xử lý vi phạm:' : 'Lý do bác bỏ báo cáo:',
      action === 'RESOLVED' ? 'Đã xác minh và xử lý nội dung vi phạm.' : 'Không đủ căn cứ vi phạm.'
    );
    if (note === null) return;
    setBusyId(report.reportId);
    try {
      await adminApi.resolveReport(report.reportId, action, note);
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
        title="Báo cáo vi phạm"
        subtitle="Tiếp nhận và xử lý báo cáo quán ăn, đánh giá, bài viết và người dùng vi phạm"
        onRefresh={load}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
          options={STATUS_OPTIONS}
          selected={status}
          onSelect={(val) => {
            setStatus(val);
            setPage(0);
          }}
        />

        <select
          value={targetType}
          onChange={(e) => {
            setTargetType(e.target.value);
            setPage(0);
          }}
          className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface focus:outline-none focus:border-sf-primary"
        >
          <option value="ALL">Mọi đối tượng</option>
          <option value="PLACE">Quán ăn (PLACE)</option>
          <option value="REVIEW">Đánh giá (REVIEW)</option>
          <option value="POST">Bài viết (POST)</option>
          <option value="COMMENT">Bình luận (COMMENT)</option>
          <option value="USER">Người dùng (USER)</option>
        </select>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Không có báo cáo vi phạm nào" subtitle="Hệ thống đang sạch sẽ." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Đối tượng</th>
                  <th className="py-3.5 px-4">Loại & Nội dung</th>
                  <th className="py-3.5 px-4">Người báo cáo</th>
                  <th className="py-3.5 px-4">Bằng chứng</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((r) => (
                  <tr key={r.reportId} className="hover:bg-sf-soft/40 transition">
                    <td className="py-3.5 px-4">
                      <span className="inline-block px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold mb-1">
                        {r.targetType}
                      </span>
                      <p className="text-xs font-bold text-sf-on-surface">
                        {r.targetName || r.targetId}
                      </p>
                    </td>
                    <td className="py-3.5 px-4 max-w-[280px] text-xs">
                      <p className="font-bold text-sf-on-surface">
                        {r.reportType || r.reportTypeCustom || 'Vi phạm'}
                      </p>
                      <p className="text-sf-on-surface-variant line-clamp-2 mt-0.5">
                        {r.description || '—'}
                      </p>
                      {r.adminNote && (
                        <p className="text-[11px] text-sf-primary mt-1 font-medium">
                          Admin: {r.adminNote}
                        </p>
                      )}
                    </td>
                    <td className="py-3.5 px-4 text-xs">
                      <p className="font-semibold text-sf-on-surface">
                        {r.reporterName || r.reportedByUserId || 'Ẩn danh'}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant/75">
                        {formatDateTime(r.createdAt)}
                      </p>
                    </td>
                    <td className="py-3.5 px-4">
                      {r.evidenceImages?.length ? (
                        <div className="flex flex-wrap gap-1">
                          {r.evidenceImages.slice(0, 2).map((url, idx) => (
                            <a
                              key={idx}
                              href={url}
                              target="_blank"
                              rel="noreferrer"
                              className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-primary"
                            >
                              Ảnh {idx + 1} <ExternalLink className="w-3 h-3" />
                            </a>
                          ))}
                        </div>
                      ) : (
                        <span className="text-xs text-sf-on-surface-variant">—</span>
                      )}
                    </td>
                    <td className="py-3.5 px-4">
                      <StatusBadge value={r.status} />
                    </td>
                    <td className="py-3.5 px-4 text-right">
                      {r.status === 'PENDING' || r.status === 'REVIEWING' ? (
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            disabled={busyId === r.reportId}
                            onClick={() => handleResolve(r, 'RESOLVED')}
                            className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50"
                          >
                            <Check className="w-3.5 h-3.5" /> Xử lý
                          </button>
                          <button
                            disabled={busyId === r.reportId}
                            onClick={() => handleResolve(r, 'REJECTED')}
                            className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-sf-on-surface text-xs font-semibold disabled:opacity-50"
                          >
                            <X className="w-3.5 h-3.5" /> Bác bỏ
                          </button>
                        </div>
                      ) : (
                        <span className="text-xs text-sf-on-surface-variant">Hoàn tất</span>
                      )}
                    </td>
                  </tr>
                ))}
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

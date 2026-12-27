import React, { useEffect, useState } from 'react';
import { MapPin, Search, Star, Store } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  EmptyState,
  LoadingSpinner,
  PageHeader,
  Pagination,
  StatusBadge,
  StudentSwitch,
  useToast,
} from '../components/UiPrimitives';

const STATUS_OPTIONS = [
  { value: 'ALL', label: 'Tất cả' },
  { value: 'ACTIVE', label: 'Đang hiển thị' },
  { value: 'INACTIVE', label: 'Đã ẩn' },
];

export const PlacesPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [search, setSearch] = useState('');
  const [appliedSearch, setAppliedSearch] = useState('');
  const [status, setStatus] = useState('ALL');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = async (q = appliedSearch) => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getPlaces(q, status, page, 20);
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
    load(appliedSearch);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, page, appliedSearch]);

  const toggleActive = async (place: GenericRecord) => {
    const id = String(place.placeId || place.id);
    const placeName = String(place.name || place.placeName || 'Quán ăn');
    const current = Boolean(place.isActive ?? place.active ?? true);
    setBusyId(id);
    try {
      await adminApi.updatePlaceStatus(id, !current);
      showSuccess(
        !current ? `Đã hiển thị lại "${placeName}".` : `Đã ẩn "${placeName}" khỏi ứng dụng.`
      );
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản lý quán ăn"
        subtitle="Tra cứu toàn bộ quán ăn trên hệ thống và bật/tắt hiển thị"
        onRefresh={() => load()}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
          ariaLabel="Lọc trạng thái quán ăn"
          options={STATUS_OPTIONS}
          selected={status}
          onSelect={(val) => {
            setStatus(val);
            setPage(0);
          }}
        />

        <form
          onSubmit={(e) => {
            e.preventDefault();
            setPage(0);
            setAppliedSearch(search.trim());
          }}
          className="flex items-center gap-1.5 w-full sm:w-auto"
        >
          <div className="relative flex-1 sm:w-64">
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              type="search"
              aria-label="Tìm tên quán ăn hoặc địa chỉ"
              value={search}
              onChange={(e) => {
                const val = e.target.value;
                setSearch(val);
                if (!val.trim() && appliedSearch) {
                  setPage(0);
                  setAppliedSearch('');
                }
              }}
              placeholder="Tìm tên quán, địa chỉ..."
              className="w-full pl-9 pr-4 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>
          <button
            type="submit"
            className="px-3.5 py-2 min-h-[36px] rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 transition shrink-0"
          >
            Tìm
          </button>
        </form>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => load()} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Không tìm thấy quán ăn nào" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Quán ăn</th>
                  <th className="py-3.5 px-4">Địa chỉ</th>
                  <th className="py-3.5 px-4">Đánh giá</th>
                  <th className="py-3.5 px-4">Mức giá</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Hiển thị</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((p, idx) => {
                  const id = String(p.placeId || p.id || idx);
                  const placeName = String(p.name || p.placeName || 'Quán ăn');
                  const active = Boolean(p.isActive ?? p.active ?? true);
                  const img = String(p.coverImage || p.thumbnailUrl || p.imageUrl || '');
                  const addr = String(p.address || '—');
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-3">
                          {img ? (
                            <img
                              src={img}
                              alt={placeName}
                              loading="lazy"
                              width={40}
                              height={40}
                              className="w-10 h-10 rounded-xl object-cover border border-sf-outline-variant shrink-0"
                            />
                          ) : (
                            <div
                              aria-hidden="true"
                              className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0"
                            >
                              <Store className="w-5 h-5" />
                            </div>
                          )}
                          <div className="min-w-0">
                            <p
                              title={placeName}
                              className="font-bold text-sf-on-surface truncate max-w-[220px]"
                            >
                              {placeName}
                            </p>
                            <p className="text-[11px] text-sf-on-surface-variant truncate max-w-[200px] font-mono">
                              {id}
                            </p>
                          </div>
                        </div>
                      </td>
                      <td className="py-3.5 px-4 max-w-[260px] text-xs text-sf-on-surface-variant">
                        <div className="flex items-start gap-1">
                          <MapPin
                            aria-hidden="true"
                            className="w-3.5 h-3.5 text-sf-primary shrink-0 mt-0.5"
                          />
                          <span title={addr} className="line-clamp-2">
                            {addr}
                          </span>
                        </div>
                      </td>
                      <td className="py-3.5 px-4 text-xs tabular-nums">
                        <span className="inline-flex items-center gap-1 font-bold text-amber-700 dark:text-amber-400">
                          <Star
                            aria-hidden="true"
                            className="w-3.5 h-3.5 fill-amber-400 text-amber-500"
                          />
                          {Number(p.ratingAvg ?? p.rating ?? 0).toFixed(1)}
                        </span>
                        <span className="text-sf-on-surface-variant ml-1">
                          ({String(p.totalReviews ?? p.reviewCount ?? 0)})
                        </span>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface tabular-nums">
                        {p.priceMin || p.priceMax
                          ? `${Number(p.priceMin || 0).toLocaleString('vi-VN')}đ - ${Number(
                              p.priceMax || 0
                            ).toLocaleString('vi-VN')}đ`
                          : String(p.priceRange || '—')}
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={active} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex justify-end">
                          <StudentSwitch
                            checked={active}
                            disabled={busyId === id}
                            ariaLabel={`Bật hoặc tắt hiển thị quán ${placeName}`}
                            onChange={() => toggleActive(p)}
                          />
                        </div>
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

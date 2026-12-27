import React, { useId, useMemo, useState } from 'react';
import { Check, GraduationCap, LocateFixed, Loader2, MapPin, Search } from 'lucide-react';
import { useStudent } from '../../context/StudentContext';
import { AccessibleModal, useToast } from '../UiPrimitives';

export const UniversityPickerModal: React.FC = () => {
  const {
    universities,
    loadingUniversities,
    selectedUniversity,
    selectUniversity,
    requestGpsLocation,
    gpsLoading,
    location,
    uniPickerOpen,
    closeUniPicker,
  } = useStudent();
  const { showSuccess, showError } = useToast();
  const [query, setQuery] = useState('');
  const searchId = useId();

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return universities;
    return universities.filter(
      (u) =>
        u.name.toLowerCase().includes(q) ||
        (u.shortName || '').toLowerCase().includes(q) ||
        (u.province || '').toLowerCase().includes(q) ||
        (u.address || '').toLowerCase().includes(q)
    );
  }, [universities, query]);

  const handleUseGps = async () => {
    const res = await requestGpsLocation();
    if (res) {
      showSuccess('Đã cập nhật theo vị trí GPS hiện tại của bạn.');
      closeUniPicker();
    } else {
      showError('Không thể lấy vị trí GPS. Hãy cấp quyền định vị cho trình duyệt hoặc chọn trường đại học.');
    }
  };

  return (
    <AccessibleModal
      open={uniPickerOpen}
      onClose={closeUniPicker}
      title="Chọn Trường Đại học & Khu vực"
      maxWidthClass="max-w-lg"
    >
      <div className="space-y-4">
        {/* GPS quick action */}
        <button
          type="button"
          disabled={gpsLoading}
          onClick={handleUseGps}
          className="w-full flex items-center justify-between gap-3 px-4 py-3 rounded-2xl bg-sf-soft border border-sf-card-border text-left hover:border-sf-primary/50 transition disabled:opacity-60"
        >
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-xl bg-sf-primary text-sf-on-primary flex items-center justify-center shrink-0">
              {gpsLoading ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <LocateFixed aria-hidden="true" className="w-4 h-4" />
              )}
            </div>
            <div>
              <p className="text-xs font-bold text-sf-on-surface">
                Dùng vị trí GPS hiện tại của bạn
              </p>
              <p className="text-[11px] text-sf-on-surface-variant">
                {location.isGps
                  ? `Đang dùng GPS (${location.latitude.toFixed(4)}, ${location.longitude.toFixed(4)})`
                  : 'Tìm quán ngon gần bạn nhất và dự báo thời tiết chuẩn xác'}
              </p>
            </div>
          </div>
          {location.isGps && <Check aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />}
        </button>

        {/* Search input */}
        <div className="relative">
          <label htmlFor={searchId} className="sr-only">
            Tìm trường đại học
          </label>
          <Search
            aria-hidden="true"
            className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
          />
          <input
            id={searchId}
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Tìm tên trường, tên viết tắt (UTC, HUST, NEU, FTU...)"
            className="w-full pl-10 pr-4 py-2.5 text-base sm:text-sm rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
          />
        </div>

        {/* All campuses option */}
        <button
          type="button"
          onClick={() => {
            selectUniversity(null);
            showSuccess('Đang hiển thị quán ăn trên tất cả các trường.');
            closeUniPicker();
          }}
          className={`w-full flex items-center justify-between px-4 py-2.5 rounded-2xl border text-left transition ${
            !selectedUniversity
              ? 'border-sf-primary bg-sf-primary-container/50 text-sf-on-surface'
              : 'border-sf-outline-variant/70 hover:bg-sf-soft/60 text-sf-on-surface'
          }`}
        >
          <span className="text-xs font-bold flex items-center gap-2">
            <MapPin aria-hidden="true" className="w-4 h-4 text-sf-primary" />
            Tất cả khu vực / Tất cả trường
          </span>
          {!selectedUniversity && <Check aria-hidden="true" className="w-4 h-4 text-sf-primary" />}
        </button>

        {/* Universities list */}
        <div className="max-h-[300px] overflow-y-auto divide-y divide-sf-outline-variant/50 rounded-2xl border border-sf-outline-variant/70">
          {loadingUniversities ? (
            <div className="py-8 flex items-center justify-center gap-2 text-xs text-sf-on-surface-variant">
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
              Đang tải danh sách trường đại học...
            </div>
          ) : filtered.length === 0 ? (
            <p className="py-8 text-center text-xs text-sf-on-surface-variant">
              Không tìm thấy trường phù hợp.
            </p>
          ) : (
            filtered.map((u) => {
              const isSelected = selectedUniversity?.id === u.id;
              return (
                <button
                  key={u.id}
                  type="button"
                  onClick={() => {
                    selectUniversity(u);
                    showSuccess(`Đã chuyển khu vực sang ${u.shortName || u.name}.`);
                    closeUniPicker();
                  }}
                  className={`w-full flex items-center justify-between gap-3 px-4 py-3 text-left transition ${
                    isSelected ? 'bg-sf-primary-container/45' : 'hover:bg-sf-soft/50'
                  }`}
                >
                  <div className="flex items-center gap-3 min-w-0">
                    {u.logoUrl ? (
                      <img
                        src={u.logoUrl}
                        alt=""
                        loading="lazy"
                        className="w-9 h-9 rounded-xl object-cover border border-sf-card-border shrink-0"
                      />
                    ) : (
                      <div className="w-9 h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0">
                        <GraduationCap aria-hidden="true" className="w-4 h-4" />
                      </div>
                    )}
                    <div className="min-w-0">
                      <p className="text-xs font-bold text-sf-on-surface truncate">
                        {u.shortName ? `${u.shortName} — ` : ''}
                        {u.name}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant truncate">
                        {u.address || u.province || 'Việt Nam'}
                      </p>
                    </div>
                  </div>
                  {isSelected && <Check aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />}
                </button>
              );
            })
          )}
        </div>
      </div>
    </AccessibleModal>
  );
};

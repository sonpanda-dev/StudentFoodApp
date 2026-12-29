import React, { Suspense, lazy, useEffect, useState } from 'react';
import { Check, Loader2, LocateFixed, MapPin, X } from 'lucide-react';
import { useStudent } from '../../context/StudentContext';
import { AccessibleModal, useToast } from '../UiPrimitives';

const MapAddressPicker = lazy(() =>
  import('../MapAddressPicker').then((m) => ({ default: m.MapAddressPicker }))
);

export const UserLocationPickerModal: React.FC = () => {
  const {
    location,
    setLocation,
    requestGpsLocation,
    gpsLoading,
    locationPickerOpen,
    closeLocationPicker,
  } = useStudent();
  const { showSuccess, showError } = useToast();

  const [draftAddress, setDraftAddress] = useState(location.label);
  const [draftLat, setDraftLat] = useState<number>(location.latitude);
  const [draftLng, setDraftLng] = useState<number>(location.longitude);
  const [usedGps, setUsedGps] = useState(Boolean(location.isGps));

  useEffect(() => {
    if (locationPickerOpen) {
      setDraftAddress(location.label);
      setDraftLat(location.latitude);
      setDraftLng(location.longitude);
      setUsedGps(Boolean(location.isGps));
    }
  }, [locationPickerOpen, location.label, location.latitude, location.longitude, location.isGps]);

  const handleUseGps = async () => {
    const res = await requestGpsLocation();
    if (res) {
      setDraftAddress(res.label);
      setDraftLat(res.latitude);
      setDraftLng(res.longitude);
      setUsedGps(true);
      showSuccess(`Đã định vị: ${res.label}`);
    } else {
      showError(
        'Không thể lấy vị trí GPS. Hãy cấp quyền định vị cho trình duyệt hoặc chọn trực tiếp trên bản đồ.'
      );
    }
  };

  const handleConfirm = () => {
    const trimmed = draftAddress.trim();
    if (!trimmed) {
      showError('Vui lòng chọn vị trí trên bản đồ hoặc nhập địa chỉ của bạn.');
      return;
    }
    setLocation({
      latitude: draftLat,
      longitude: draftLng,
      label: trimmed,
      isGps: usedGps,
      isCustom: true,
    });
    showSuccess(`Đã cập nhật địa chỉ: ${trimmed}`);
    closeLocationPicker();
  };

  return (
    <AccessibleModal
      open={locationPickerOpen}
      onClose={closeLocationPicker}
      ariaLabel="Chọn địa chỉ của bạn trên bản đồ"
      maxWidthClass="max-w-2xl"
      panelClassName="p-0 overflow-hidden flex flex-col max-h-[90dvh]"
    >
      {/* Sticky Header */}
      <div className="shrink-0 flex items-center justify-between gap-3 px-5 sm:px-6 py-4 border-b border-sf-outline-variant/70 bg-sf-surface">
        <div className="flex items-center gap-2.5 min-w-0">
          <span className="w-9 h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0">
            <MapPin aria-hidden="true" className="w-4 h-4" />
          </span>
          <div className="min-w-0">
            <h2 className="text-base font-extrabold text-sf-on-surface tracking-tight truncate">
              Chọn địa chỉ của bạn
            </h2>
            <p className="text-xs text-sf-on-surface-variant truncate">
              Tìm địa chỉ, dùng GPS hoặc chạm/kéo ghim trực tiếp trên bản đồ
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={closeLocationPicker}
          aria-label="Đóng bản đồ chọn địa chỉ"
          className="w-10 h-10 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant flex items-center justify-center transition shrink-0"
        >
          <X aria-hidden="true" className="w-5 h-5" />
        </button>
      </div>

      {/* Scrollable Body with Interactive MapLibre Picker */}
      <div className="flex-1 overflow-y-auto px-5 sm:px-6 py-4 space-y-4">
        <button
          type="button"
          disabled={gpsLoading}
          onClick={handleUseGps}
          className="w-full flex items-center justify-between gap-3 px-4 py-3 rounded-2xl bg-sf-soft border border-sf-card-border text-left hover:border-sf-primary/50 transition disabled:opacity-60"
        >
          <div className="flex items-center gap-3 min-w-0">
            <span className="w-9 h-9 rounded-xl bg-sf-primary text-sf-on-primary flex items-center justify-center shrink-0">
              {gpsLoading ? (
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
              ) : (
                <LocateFixed aria-hidden="true" className="w-4 h-4" />
              )}
            </span>
            <div className="min-w-0">
              <p className="text-xs font-extrabold text-sf-on-surface">
                Lấy vị trí hiện tại của bạn (GPS)
              </p>
              <p className="text-[11px] text-sf-on-surface-variant truncate">
                Tự động xác định tọa độ và địa chỉ thực tế nơi bạn đang đứng
              </p>
            </div>
          </div>
          {usedGps && <Check aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />}
        </button>

        <Suspense
          fallback={
            <div className="h-[340px] rounded-2xl border border-sf-outline-variant/75 bg-sf-surface-variant/40 flex items-center justify-center gap-2 text-xs font-semibold text-sf-on-surface-variant">
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
              Đang tải bản đồ chọn địa chỉ...
            </div>
          }
        >
          <MapAddressPicker
            address={draftAddress}
            latitude={draftLat}
            longitude={draftLng}
            heightClass="h-[290px] sm:h-[330px]"
            addressLabel="Địa chỉ của bạn"
            searchPlaceholder="Tìm địa chỉ, tên đường, ký túc xá, khu trọ... (VD: 144 Xuân Thủy, Cầu Giấy)"
            showManualCoords={false}
            onChange={(next) => {
              setDraftAddress(next.address);
              if (typeof next.latitude === 'number' && typeof next.longitude === 'number') {
                setDraftLat(next.latitude);
                setDraftLng(next.longitude);
              }
              setUsedGps(false);
            }}
          />
        </Suspense>
      </div>

      {/* Sticky Footer */}
      <div className="shrink-0 flex flex-wrap items-center justify-between gap-3 px-5 sm:px-6 py-3.5 border-t border-sf-outline-variant/70 bg-sf-surface">
        <p className="text-[11px] text-sf-on-surface-variant truncate max-w-[260px] sm:max-w-[340px]">
          <span className="font-bold text-sf-on-surface">Đã chọn: </span>
          {draftAddress || 'Chưa chọn địa chỉ'}
        </p>

        <div className="flex items-center gap-2 ml-auto">
          <button
            type="button"
            onClick={closeLocationPicker}
            className="h-10 px-4 rounded-full bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface text-xs font-bold hover:bg-sf-surface-variant transition"
          >
            Hủy
          </button>
          <button
            type="button"
            onClick={handleConfirm}
            className="inline-flex items-center gap-1.5 h-10 px-5 rounded-full sf-gradient-btn text-white text-xs font-extrabold shadow-sm"
          >
            <Check aria-hidden="true" className="w-4 h-4" />
            <span>Xác nhận địa chỉ</span>
          </button>
        </div>
      </div>
    </AccessibleModal>
  );
};

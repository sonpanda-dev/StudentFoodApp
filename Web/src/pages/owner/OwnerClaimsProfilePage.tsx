import React, { useEffect, useId, useState } from 'react';
import {
  CheckCircle2,
  ExternalLink,
  FileCheck2,
  ImagePlus,
  Loader2,
  Save,
  Search,
  Send,
  Trash2,
  X,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { PlaceClaim } from '../../types/api';
import type { OwnerProfile, RestaurantSearchItem } from '../../types/owner';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  SectionTitle,
  StatusBadge,
  useToast,
} from '../../components/UiPrimitives';

export const OwnerClaimsProfilePage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [profile, setProfile] = useState<OwnerProfile | null>(null);
  const [claims, setClaims] = useState<PlaceClaim[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Profile form
  const [phone, setPhone] = useState('');
  const [businessLicense, setBusinessLicense] = useState('');
  const [savingProfile, setSavingProfile] = useState(false);

  // Claim form
  const [searchQ, setSearchQ] = useState('');
  const [searchResults, setSearchResults] = useState<RestaurantSearchItem[]>([]);
  const [hasSearched, setHasSearched] = useState(false);
  const [searching, setSearching] = useState(false);
  const [selectedPlace, setSelectedPlace] = useState<RestaurantSearchItem | null>(null);
  const [claimPhone, setClaimPhone] = useState('');
  const [claimNote, setClaimNote] = useState('');
  const [claimError, setClaimError] = useState('');
  const [proofImages, setProofImages] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);
  const [submittingClaim, setSubmittingClaim] = useState(false);

  // Cancel claim
  const [cancelTarget, setCancelTarget] = useState<PlaceClaim | null>(null);
  const [busyClaimId, setBusyClaimId] = useState<number | null>(null);

  const phoneId = useId();
  const licenseId = useId();
  const searchId = useId();
  const claimPhoneId = useId();
  const claimNoteId = useId();
  const proofUploadId = useId();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [prof, claimsPage] = await Promise.all([
        ownerApi.getOwnerProfile().catch(() => null),
        ownerApi.getMyClaims(0, 20).catch(() => null),
      ]);
      if (prof) {
        setProfile(prof);
        setPhone(prof.phone || '');
        setBusinessLicense(prof.businessLicense || '');
        setClaimPhone(prof.phone || '');
      }
      setClaims(claimsPage?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    setError('');
    setSuccess('');
    try {
      await ownerApi.updateOwnerProfile({
        phone: phone.trim() || undefined,
        businessLicense: businessLicense.trim() || undefined,
      });
      const msg = 'Đã cập nhật hồ sơ chủ quán!';
      setSuccess(msg);
      showSuccess(msg);
      await load();
    } catch (err) {
      const msg = extractErrorMessage(err);
      setError(msg);
      showError(msg);
    } finally {
      setSavingProfile(false);
    }
  };

  const handleSearchPlaces = async (e: React.FormEvent) => {
    e.preventDefault();
    setSearching(true);
    setHasSearched(true);
    setError('');
    try {
      const data = await ownerApi.searchPlaces(searchQ.trim(), 0, 10);
      setSearchResults(data?.content || []);
    } catch (err) {
      const msg = extractErrorMessage(err);
      setError(msg);
      showError(msg);
    } finally {
      setSearching(false);
    }
  };

  const handleUploadProof = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      const url = await ownerApi.uploadImage(file, 'claims');
      setProofImages((prev) => [...prev, url]);
      showSuccess('Đã tải ảnh chứng từ lên thành công.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSubmitClaim = async (e: React.FormEvent) => {
    e.preventDefault();
    setClaimError('');
    if (!selectedPlace) {
      setClaimError('Vui lòng tìm và chọn quán ăn bạn muốn nhận quyền sở hữu trước khi gửi hồ sơ.');
      return;
    }
    setSubmittingClaim(true);
    setError('');
    setSuccess('');
    try {
      await ownerApi.submitClaim({
        placeId: selectedPlace.placeId,
        placeName: selectedPlace.name,
        address: selectedPlace.address,
        phone: claimPhone.trim() || undefined,
        proofImages,
        note: claimNote.trim() || undefined,
      });
      const msg = 'Đã nộp hồ sơ nhận quyền quán thành công! Vui lòng chờ Quản trị viên xét duyệt.';
      setSelectedPlace(null);
      setClaimNote('');
      setProofImages([]);
      setSuccess(msg);
      showSuccess(msg);
      await load();
    } catch (err) {
      const msg = extractErrorMessage(err);
      setClaimError(msg);
      showError(msg);
    } finally {
      setSubmittingClaim(false);
    }
  };

  const confirmCancelClaim = async () => {
    if (!cancelTarget) return;
    setBusyClaimId(cancelTarget.claimId);
    try {
      await ownerApi.cancelClaim(cancelTarget.claimId);
      setCancelTarget(null);
      showSuccess('Đã hủy đơn nhận quyền đang chờ duyệt.');
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyClaimId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải hồ sơ chủ quán..." />;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Hồ sơ chủ quán & Nhận quyền quán"
        subtitle="Cập nhật thông tin pháp lý chủ quán và gửi yêu cầu xác minh quyền sở hữu quán ăn"
        onRefresh={load}
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}
      {success && (
        <div
          role="status"
          aria-live="polite"
          className="rounded-2xl px-4 py-3 text-xs font-semibold flex items-center justify-between gap-3"
          style={{
            backgroundColor: 'var(--sf-status-open-container)',
            color: 'var(--sf-status-open)',
          }}
        >
          <span>{success}</span>
          <button
            type="button"
            aria-label="Đóng thông báo kết quả"
            onClick={() => setSuccess('')}
            className="p-1 rounded-full hover:bg-black/10 transition shrink-0"
          >
            <X aria-hidden="true" className="w-3.5 h-3.5" />
          </button>
        </div>
      )}

      {/* Owner Profile Card */}
      <AdminCard className="p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <SectionTitle title="Thông tin chủ quán" />
          {profile?.verified && (
            <span
              className="inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-bold"
              style={{
                backgroundColor: 'var(--sf-status-open-container)',
                color: 'var(--sf-status-open)',
              }}
            >
              <CheckCircle2 aria-hidden="true" className="w-3.5 h-3.5" /> Đã xác minh chủ quán
            </span>
          )}
        </div>

        <form onSubmit={handleSaveProfile} className="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
          <div>
            <label
              htmlFor={phoneId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
            >
              Số điện thoại liên hệ
            </label>
            <input
              id={phoneId}
              type="tel"
              autoComplete="tel"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="0912 345 678"
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
            />
          </div>
          <div>
            <label
              htmlFor={licenseId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
            >
              Số giấy phép kinh doanh
            </label>
            <input
              id={licenseId}
              value={businessLicense}
              onChange={(e) => setBusinessLicense(e.target.value)}
              placeholder="VD: GPKD-0123456789"
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
            />
          </div>
          <div>
            <button
              type="submit"
              disabled={savingProfile}
              className="inline-flex items-center gap-1.5 px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
            >
              {savingProfile ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Save aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {savingProfile ? 'Đang lưu...' : 'Lưu hồ sơ'}
            </button>
          </div>
        </form>
      </AdminCard>

      {/* Submit New Place Claim */}
      <AdminCard className="p-6 space-y-5">
        <SectionTitle
          title="Nộp hồ sơ nhận quyền quán ăn (Place Claim)"
          subtitle="Tìm quán ăn của bạn trên SFood và đính kèm ảnh giấy phép kinh doanh / ảnh mặt tiền quán"
        />

        {/* Step 1: Search restaurant */}
        <div className="space-y-3">
          <form onSubmit={handleSearchPlaces} className="flex flex-wrap sm:flex-nowrap gap-2 max-w-lg">
            <div className="relative flex-1 min-w-[200px]">
              <label htmlFor={searchId} className="sr-only">
                Tìm kiếm tên quán ăn trên SFood
              </label>
              <Search
                aria-hidden="true"
                className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
              />
              <input
                id={searchId}
                type="search"
                value={searchQ}
                onChange={(e) => setSearchQ(e.target.value)}
                placeholder="Tìm tên quán ăn trên SFood (VD: Bánh mì, Xôi, Bún...)"
                className="w-full pl-9 pr-4 py-2.5 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
              />
            </div>
            <button
              type="submit"
              disabled={searching}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
            >
              {searching && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
              {searching ? 'Đang tìm...' : 'Tìm quán'}
            </button>
          </form>

          {searchResults.length > 0 && !selectedPlace && (
            <div
              role="region"
              aria-label="Kết quả tìm kiếm quán ăn"
              className="rounded-2xl border border-sf-outline-variant divide-y divide-sf-outline-variant/50 max-h-60 overflow-y-auto"
            >
              {searchResults.map((p) => (
                <button
                  key={p.placeId}
                  type="button"
                  onClick={() => {
                    setSelectedPlace(p);
                    if (claimError) setClaimError('');
                  }}
                  className="w-full text-left px-4 py-3 hover:bg-sf-soft/60 transition flex items-center justify-between gap-3"
                >
                  <div className="min-w-0">
                    <p className="text-xs font-bold text-sf-on-surface truncate">{p.name}</p>
                    <p className="text-[11px] text-sf-on-surface-variant truncate">
                      {p.address || p.placeId}
                    </p>
                  </div>
                  <span className="px-2.5 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold shrink-0">
                    Chọn
                  </span>
                </button>
              ))}
            </div>
          )}

          {hasSearched && !searching && searchResults.length === 0 && !selectedPlace && (
            <p
              role="status"
              className="text-xs text-sf-on-surface-variant rounded-xl bg-sf-surface-variant/45 px-4 py-3"
            >
              Không tìm thấy quán ăn phù hợp với từ khóa &ldquo;{searchQ.trim() || 'tất cả'}&rdquo;.
              Hãy thử từ khóa ngắn hơn hoặc kiểm tra lại chính tả.
            </p>
          )}

          {selectedPlace && (
            <div className="rounded-2xl bg-sf-soft border border-sf-primary/40 px-4 py-3 flex items-center justify-between gap-3">
              <div>
                <p className="text-xs font-bold text-sf-primary">Quán đã chọn:</p>
                <p className="text-sm font-bold text-sf-on-surface">{selectedPlace.name}</p>
                <p className="text-xs text-sf-on-surface-variant">{selectedPlace.address}</p>
              </div>
              <button
                type="button"
                aria-label="Bỏ chọn quán ăn này"
                title="Bỏ chọn"
                onClick={() => setSelectedPlace(null)}
                className="p-2 rounded-full bg-sf-surface text-sf-on-surface-variant hover:text-sf-status-closed transition"
              >
                <X aria-hidden="true" className="w-4 h-4" />
              </button>
            </div>
          )}
        </div>

        {/* Step 2: Proof & Submit */}
        <form onSubmit={handleSubmitClaim} className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label
                htmlFor={claimPhoneId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                Số điện thoại xác minh
              </label>
              <input
                id={claimPhoneId}
                type="tel"
                autoComplete="tel"
                value={claimPhone}
                onChange={(e) => setClaimPhone(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
              />
            </div>
            <div>
              <label
                htmlFor={claimNoteId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                Ghi chú gửi Quản trị viên
              </label>
              <input
                id={claimNoteId}
                value={claimNote}
                onChange={(e) => setClaimNote(e.target.value)}
                placeholder="VD: Tôi là chủ hộ kinh doanh tại địa chỉ trên..."
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
              />
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="text-xs font-semibold text-sf-on-surface-variant">
                Ảnh chứng từ (Giấy phép KD / CCCD / Mặt tiền quán)
              </span>
              <label
                htmlFor={proofUploadId}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 focus-within:ring-2 focus-within:ring-sf-primary/50 focus-within:ring-offset-1 transition"
              >
                {uploading ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                {uploading ? 'Đang tải...' : 'Tải ảnh từ máy'}
                <input
                  id={proofUploadId}
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadProof}
                  className="sr-only"
                />
              </label>
            </div>
            {proofImages.length > 0 ? (
              <div className="flex flex-wrap gap-2.5 pt-1">
                {proofImages.map((url, idx) => (
                  <div key={`${url}-${idx}`} className="relative">
                    <img
                      src={url}
                      alt={`Ảnh chứng từ ${idx + 1}`}
                      loading="lazy"
                      className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant"
                    />
                    <button
                      type="button"
                      aria-label={`Xóa ảnh chứng từ ${idx + 1}`}
                      title="Xóa ảnh"
                      onClick={() => setProofImages((p) => p.filter((_, i) => i !== idx))}
                      className="absolute -top-2 -right-2 w-6 h-6 rounded-full bg-red-700 hover:bg-red-800 text-white flex items-center justify-center shadow transition"
                    >
                      <X aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-[11px] text-sf-on-surface-variant">
                Chọn ảnh giấy phép kinh doanh, bảng hiệu hoặc mặt tiền quán trực tiếp từ thiết bị của bạn.
              </p>
            )}
          </div>

          {claimError && <AdminErrorBanner message={claimError} />}

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={submittingClaim}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50 transition"
            >
              {submittingClaim ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Send aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {submittingClaim ? 'Đang gửi...' : 'Gửi hồ sơ nhận quyền'}
            </button>
          </div>
        </form>
      </AdminCard>

      {/* Claim History */}
      <AdminCard className="overflow-hidden">
        <div className="p-5 border-b border-sf-outline-variant/60">
          <SectionTitle title="Lịch sử hồ sơ nhận quyền của bạn" />
        </div>
        {claims.length === 0 ? (
          <EmptyState
            title="Chưa có hồ sơ nhận quyền nào"
            subtitle="Sau khi gửi hồ sơ, trạng thái xét duyệt sẽ hiển thị tại đây."
          />
        ) : (
          <div className="divide-y divide-sf-outline-variant/50">
            {claims.map((c) => {
              const isLocationChange = c.proofImage === 'PLACE_LOCATION_CHANGE';
              const isBusy = busyClaimId === c.claimId;
              const imgs = c.proofImages?.length
                ? c.proofImages
                : c.proofImage &&
                  c.proofImage !== 'PLACE_LOCATION_CHANGE' &&
                  c.proofImage !== 'PLACE_DELETE_REQUEST'
                ? [c.proofImage]
                : [];
              return (
                <div key={c.claimId} className="p-4 flex flex-wrap items-center justify-between gap-4">
                  <div className="flex items-start gap-3 min-w-0">
                    <div className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0">
                      <FileCheck2 aria-hidden="true" className="w-5 h-5" />
                    </div>
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <p className="text-sm font-bold text-sf-on-surface tabular-nums">
                          #{c.claimId} · {c.placeName || c.placeId}
                        </p>
                        {isLocationChange && (
                          <span className="px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold">
                            Đổi địa chỉ
                          </span>
                        )}
                      </div>
                      {isLocationChange && c.address && (
                        <p className="text-xs font-medium text-sf-on-surface mt-0.5">
                          Địa chỉ mới: {c.address}
                        </p>
                      )}
                      <p className="text-xs text-sf-on-surface-variant tabular-nums">
                        Gửi lúc: {formatDateTime(c.createdAt)}
                        {c.phone ? ` · SĐT: ${c.phone}` : ''}
                      </p>
                      {c.rejectReason && (
                        <p
                          className="text-xs mt-1 font-medium"
                          style={{ color: 'var(--sf-status-closed)' }}
                        >
                          Lý do từ chối: {c.rejectReason}
                        </p>
                      )}
                      {imgs.length > 0 && (
                        <div className="flex flex-wrap gap-1.5 mt-1.5">
                          {imgs.map((u, i) => (
                            <a
                              key={i}
                              href={u}
                              target="_blank"
                              rel="noreferrer"
                              className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-semibold hover:opacity-85 transition"
                            >
                              Chứng từ {i + 1}{' '}
                              <ExternalLink aria-hidden="true" className="w-3 h-3" />
                              <span className="sr-only"> (mở trong tab mới)</span>
                            </a>
                          ))}
                        </div>
                      )}
                    </div>
                  </div>
                  <div className="flex items-center gap-2.5">
                    <StatusBadge value={c.status} />
                    {c.status === 'PENDING' && (
                      <button
                        type="button"
                        disabled={isBusy}
                        onClick={() => setCancelTarget(c)}
                        className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold hover:bg-sf-status-closed-container/60 disabled:opacity-50 transition"
                        style={{ color: 'var(--sf-status-closed)' }}
                      >
                        {isBusy ? (
                          <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                        ) : (
                          <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                        )}
                        Hủy đơn
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </AdminCard>

      <ConfirmDialog
        open={Boolean(cancelTarget)}
        title="Hủy đơn nhận quyền quán?"
        message={
          cancelTarget
            ? `Bạn có chắc muốn hủy đơn nhận quyền #${cancelTarget.claimId} đối với "${
                cancelTarget.placeName || cancelTarget.placeId
              }"?`
            : ''
        }
        confirmLabel="Hủy đơn"
        variant="danger"
        loading={Boolean(cancelTarget && busyClaimId === cancelTarget.claimId)}
        onConfirm={confirmCancelClaim}
        onCancel={() => {
          if (busyClaimId === null) setCancelTarget(null);
        }}
      />
    </div>
  );
};

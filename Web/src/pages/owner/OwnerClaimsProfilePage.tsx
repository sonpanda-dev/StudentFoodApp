import React, { useEffect, useState } from 'react';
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
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  SectionTitle,
  StatusBadge,
} from '../../components/UiPrimitives';

export const OwnerClaimsProfilePage: React.FC = () => {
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
  const [searching, setSearching] = useState(false);
  const [selectedPlace, setSelectedPlace] = useState<RestaurantSearchItem | null>(null);
  const [claimPhone, setClaimPhone] = useState('');
  const [claimNote, setClaimNote] = useState('');
  const [proofImages, setProofImages] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);
  const [submittingClaim, setSubmittingClaim] = useState(false);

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
      setSuccess('Đã cập nhật hồ sơ chủ quán!');
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSavingProfile(false);
    }
  };

  const handleSearchPlaces = async (e: React.FormEvent) => {
    e.preventDefault();
    setSearching(true);
    try {
      const data = await ownerApi.searchPlaces(searchQ.trim(), 0, 10);
      setSearchResults(data?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err));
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
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSubmitClaim = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedPlace) {
      alert('Vui lòng tìm và chọn quán ăn bạn muốn nhận quyền sở hữu.');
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
      setSelectedPlace(null);
      setClaimNote('');
      setProofImages([]);
      setSuccess('Đã nộp hồ sơ nhận quyền quán thành công! Vui lòng chờ Quản trị viên xét duyệt.');
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmittingClaim(false);
    }
  };

  const handleCancelClaim = async (claimId: number) => {
    if (!window.confirm('Hủy đơn nhận quyền đang chờ duyệt này?')) return;
    try {
      await ownerApi.cancelClaim(claimId);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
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
          className="rounded-2xl px-4 py-3 text-xs font-semibold"
          style={{
            backgroundColor: 'var(--sf-status-open-container)',
            color: 'var(--sf-status-open)',
          }}
        >
          {success}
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
              <CheckCircle2 className="w-3.5 h-3.5" /> Đã xác minh chủ quán
            </span>
          )}
        </div>

        <form onSubmit={handleSaveProfile} className="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
              Số điện thoại liên hệ
            </label>
            <input
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="0912 345 678"
              className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
              Số giấy phép kinh doanh
            </label>
            <input
              value={businessLicense}
              onChange={(e) => setBusinessLicense(e.target.value)}
              placeholder="VD: GPKD-0123456789"
              className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
          </div>
          <div>
            <button
              type="submit"
              disabled={savingProfile}
              className="inline-flex items-center gap-1.5 px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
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
          <form onSubmit={handleSearchPlaces} className="flex gap-2 max-w-lg">
            <div className="relative flex-1">
              <Search className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                value={searchQ}
                onChange={(e) => setSearchQ(e.target.value)}
                placeholder="Tìm tên quán ăn trên SFood (VD: Bánh mì, Xôi, Bún...)"
                className="w-full pl-9 pr-4 py-2.5 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <button
              type="submit"
              disabled={searching}
              className="px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90"
            >
              {searching ? 'Đang tìm...' : 'Tìm quán'}
            </button>
          </form>

          {searchResults.length > 0 && !selectedPlace && (
            <div className="rounded-2xl border border-sf-outline-variant divide-y divide-sf-outline-variant/50 max-h-60 overflow-y-auto">
              {searchResults.map((p) => (
                <button
                  key={p.placeId}
                  type="button"
                  onClick={() => setSelectedPlace(p)}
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

          {selectedPlace && (
            <div className="rounded-2xl bg-sf-soft border border-sf-primary/40 px-4 py-3 flex items-center justify-between gap-3">
              <div>
                <p className="text-xs font-bold text-sf-primary">Quán đã chọn:</p>
                <p className="text-sm font-bold text-sf-on-surface">{selectedPlace.name}</p>
                <p className="text-xs text-sf-on-surface-variant">{selectedPlace.address}</p>
              </div>
              <button
                type="button"
                onClick={() => setSelectedPlace(null)}
                className="p-1.5 rounded-full bg-sf-surface text-sf-on-surface-variant hover:text-rose-600"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          )}
        </div>

        {/* Step 2: Proof & Submit */}
        <form onSubmit={handleSubmitClaim} className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Số điện thoại xác minh
              </label>
              <input
                value={claimPhone}
                onChange={(e) => setClaimPhone(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Ghi chú gửi Quản trị viên
              </label>
              <input
                value={claimNote}
                onChange={(e) => setClaimNote(e.target.value)}
                placeholder="VD: Tôi là chủ hộ kinh doanh tại địa chỉ trên..."
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <label className="text-xs font-semibold text-sf-on-surface-variant">
                Ảnh chứng từ (Giấy phép KD / CCCD / Mặt tiền quán)
              </label>
              <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90">
                {uploading ? (
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <ImagePlus className="w-3.5 h-3.5" />
                )}
                {uploading ? 'Đang tải...' : 'Tải ảnh từ máy'}
                <input
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadProof}
                  className="hidden"
                />
              </label>
            </div>
            {proofImages.length > 0 ? (
              <div className="flex flex-wrap gap-2 pt-1">
                {proofImages.map((url, idx) => (
                  <div key={idx} className="relative">
                    <img
                      src={url}
                      alt=""
                      className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant"
                    />
                    <button
                      type="button"
                      onClick={() => setProofImages((p) => p.filter((_, i) => i !== idx))}
                      className="absolute -top-1.5 -right-1.5 p-0.5 rounded-full bg-rose-600 text-white"
                    >
                      <X className="w-3 h-3" />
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

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={submittingClaim || !selectedPlace}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-50"
            >
              <Send className="w-3.5 h-3.5" />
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
                      <FileCheck2 className="w-5 h-5" />
                    </div>
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <p className="text-sm font-bold text-sf-on-surface">
                          #{c.claimId} · {c.placeName || c.placeId}
                        </p>
                        {isLocationChange && (
                          <span className="px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-primary text-[10px] font-bold">
                            Đổi địa chỉ
                          </span>
                        )}
                      </div>
                      {isLocationChange && c.address && (
                        <p className="text-xs font-medium text-sf-on-surface mt-0.5">
                          Địa chỉ mới: {c.address}
                        </p>
                      )}
                      <p className="text-xs text-sf-on-surface-variant">
                        Gửi lúc: {formatDateTime(c.createdAt)}
                        {c.phone ? ` · SĐT: ${c.phone}` : ''}
                      </p>
                      {c.rejectReason && (
                        <p className="text-xs text-rose-500 mt-1 font-medium">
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
                              className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-semibold"
                            >
                              Chứng từ {i + 1} <ExternalLink className="w-3 h-3" />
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
                        onClick={() => handleCancelClaim(c.claimId)}
                        className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold text-rose-600 hover:bg-rose-500/10"
                      >
                        <Trash2 className="w-3.5 h-3.5" /> Hủy đơn
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </AdminCard>
    </div>
  );
};

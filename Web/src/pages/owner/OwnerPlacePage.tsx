import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertTriangle,
  ImagePlus,
  Loader2,
  Plus,
  Save,
  Trash2,
  X,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import {
  AdminCard,
  AdminErrorBanner,
  LoadingSpinner,
  PageHeader,
  SectionTitle,
} from '../../components/UiPrimitives';

const COMMON_AMENITIES = [
  'Wifi miễn phí',
  'Điều hòa',
  'Chỗ gửi xe miễn phí',
  'Thanh toán QR / Chuyển khoản',
  'Ổ cắm điện',
  'Mang về (Take-away)',
  'Bàn nhóm đông',
  'Phục vụ khuya',
];

function parseStringList(raw?: string | null): string[] {
  if (!raw) return [];
  const trimmed = raw.trim();
  if (!trimmed) return [];
  if (trimmed.startsWith('[')) {
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed)) return parsed.map(String).filter(Boolean);
    } catch {
      // fallback
    }
  }
  return trimmed
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);
}

export const OwnerPlacePage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [name, setName] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [address, setAddress] = useState('');
  const [openingHours, setOpeningHours] = useState('');
  const [priceMin, setPriceMin] = useState('');
  const [priceMax, setPriceMax] = useState('');
  const [cuisine, setCuisine] = useState('');
  const [description, setDescription] = useState('');
  const [photos, setPhotos] = useState<string[]>([]);
  const [newPhotoUrl, setNewPhotoUrl] = useState('');
  const [amenities, setAmenities] = useState<string[]>([]);
  const [customAmenity, setCustomAmenity] = useState('');
  const [claimStatus, setClaimStatus] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const [place, ov] = await Promise.all([
        ownerApi.getOwnerPlace(),
        ownerApi.getDashboardOverview().catch(() => null),
      ]);
      setName(place.name || '');
      setPhoneNumber(place.phoneNumber || '');
      setAddress(place.address || '');
      setOpeningHours(place.openingHours || '');
      setPriceMin(place.priceMin != null ? String(place.priceMin) : '');
      setPriceMax(place.priceMax != null ? String(place.priceMax) : '');
      setCuisine(place.cuisine || place.categories || '');
      setDescription(place.description || place.studentDiscountNote || '');
      setPhotos(parseStringList(place.photos));
      setAmenities(parseStringList(place.amenities));
      setClaimStatus(ov?.claimStatus || '');
    } catch (err) {
      const msg = extractErrorMessage(err);
      if (msg.includes('404') || msg.includes('403') || msg.toLowerCase().includes('chưa')) {
        setNoPlace(true);
      } else {
        setError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      await ownerApi.updateOwnerPlace({
        name: name.trim(),
        phoneNumber: phoneNumber.trim() || undefined,
        address: address.trim() || undefined,
        openingHours: openingHours.trim() || undefined,
        description: description.trim() || undefined,
        priceMin: priceMin ? Number(priceMin) : undefined,
        priceMax: priceMax ? Number(priceMax) : undefined,
        cuisine: cuisine.trim() || undefined,
        photos,
        amenities,
      });
      setSuccess('Đã lưu thông tin quán ăn thành công!');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleUploadPhoto = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    setError('');
    try {
      const url = await ownerApi.uploadImage(file, 'places');
      setPhotos((prev) => [...prev, url]);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const toggleAmenity = (label: string) => {
    setAmenities((prev) =>
      prev.includes(label) ? prev.filter((item) => item !== label) : [...prev, label]
    );
  };

  const addCustomAmenity = () => {
    const val = customAmenity.trim();
    if (!val) return;
    if (!amenities.includes(val)) setAmenities((prev) => [...prev, val]);
    setCustomAmenity('');
  };

  const handleRequestDelete = async () => {
    const reason = window.prompt(
      'Nhập lý do gửi yêu cầu ngừng kinh doanh / xóa quán lên Quản trị viên:',
      'Quán tạm ngừng kinh doanh'
    );
    if (reason === null) return;
    try {
      await ownerApi.requestDeletePlace(reason);
      setClaimStatus('DELETE_PENDING');
      setSuccess('Đã gửi yêu cầu xóa quán lên Quản trị viên xét duyệt.');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleCancelDelete = async () => {
    try {
      await ownerApi.cancelDeletePlaceRequest();
      setClaimStatus('APPROVED');
      setSuccess('Đã hủy yêu cầu ngừng kinh doanh.');
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thông tin quán..." />;

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <p className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</p>
        <p className="text-xs text-sf-on-surface-variant">
          Vui lòng nộp hồ sơ nhận quyền quán trước khi chỉnh sửa thông tin.
        </p>
        <Link
          to="/owner/claims"
          className="inline-flex px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
        >
          Đi tới Hồ sơ nhận quyền
        </Link>
      </AdminCard>
    );
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Thông tin quán ăn"
        subtitle="Cập nhật tên quán, giờ mở cửa, khoảng giá, tiện ích và thư viện hình ảnh"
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

      <form onSubmit={handleSave} className="space-y-5">
        <AdminCard className="p-6 space-y-4">
          <SectionTitle title="Thông tin cơ bản" />
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Tên quán ăn *
              </label>
              <input
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Số điện thoại hotline
              </label>
              <input
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                placeholder="0912 345 678"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div className="md:col-span-2">
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Địa chỉ quán
              </label>
              <input
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Giờ mở cửa (VD: 07:00 - 22:00)
              </label>
              <input
                value={openingHours}
                onChange={(e) => setOpeningHours(e.target.value)}
                placeholder="07:00 - 22:00"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Loại hình / Ẩm thực
              </label>
              <input
                value={cuisine}
                onChange={(e) => setCuisine(e.target.value)}
                placeholder="VD: Cơm sinh viên, Bún phở, Đồ ăn vặt..."
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Giá thấp nhất (VNĐ)
              </label>
              <input
                type="number"
                min={0}
                value={priceMin}
                onChange={(e) => setPriceMin(e.target.value)}
                placeholder="20000"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Giá cao nhất (VNĐ)
              </label>
              <input
                type="number"
                min={0}
                value={priceMax}
                onChange={(e) => setPriceMax(e.target.value)}
                placeholder="50000"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div className="md:col-span-2">
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Mô tả quán & lời nhắn sinh viên
              </label>
              <textarea
                rows={3}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Giới thiệu các món đặc sản, không gian, ưu đãi sinh viên..."
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
          </div>
        </AdminCard>

        {/* Amenities */}
        <AdminCard className="p-6 space-y-4">
          <SectionTitle title="Tiện ích tại quán" subtitle="Chọn các tiện ích sinh viên thường tìm kiếm" />
          <div className="flex flex-wrap gap-2">
            {Array.from(new Set([...COMMON_AMENITIES, ...amenities])).map((item) => {
              const selected = amenities.includes(item);
              return (
                <button
                  key={item}
                  type="button"
                  onClick={() => toggleAmenity(item)}
                  className={`px-3.5 py-1.5 rounded-full text-xs border transition ${
                    selected
                      ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                      : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
                  }`}
                >
                  {selected ? '✓ ' : '+ '}
                  {item}
                </button>
              );
            })}
          </div>
          <div className="flex gap-2 max-w-md">
            <input
              value={customAmenity}
              onChange={(e) => setCustomAmenity(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.preventDefault();
                  addCustomAmenity();
                }
              }}
              placeholder="Thêm tiện ích khác..."
              className="flex-1 px-3.5 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
            <button
              type="button"
              onClick={addCustomAmenity}
              className="px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90"
            >
              Thêm
            </button>
          </div>
        </AdminCard>

        {/* Photos */}
        <AdminCard className="p-6 space-y-4">
          <SectionTitle
            title="Hình ảnh quán ăn"
            subtitle="Ảnh đầu tiên sẽ được dùng làm ảnh đại diện của quán"
            action={
              <label className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 transition">
                {uploading ? (
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <ImagePlus className="w-3.5 h-3.5" />
                )}
                {uploading ? 'Đang tải ảnh...' : 'Tải ảnh từ máy'}
                <input
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadPhoto}
                  className="hidden"
                />
              </label>
            }
          />

          <div className="flex gap-2 max-w-lg">
            <input
              value={newPhotoUrl}
              onChange={(e) => setNewPhotoUrl(e.target.value)}
              placeholder="Hoặc dán URL ảnh (https://...)"
              className="flex-1 px-3.5 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
            <button
              type="button"
              onClick={() => {
                if (newPhotoUrl.trim()) {
                  setPhotos((p) => [...p, newPhotoUrl.trim()]);
                  setNewPhotoUrl('');
                }
              }}
              className="inline-flex items-center gap-1 px-4 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary"
            >
              <Plus className="w-3.5 h-3.5" /> Thêm link
            </button>
          </div>

          {photos.length > 0 && (
            <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-5 gap-3">
              {photos.map((url, idx) => (
                <div
                  key={`${url}-${idx}`}
                  className="relative group rounded-2xl overflow-hidden border border-sf-outline-variant aspect-[4/3] bg-sf-surface-variant"
                >
                  <img src={url} alt="" className="w-full h-full object-cover" />
                  {idx === 0 && (
                    <span className="absolute left-2 top-2 px-2 py-0.5 rounded-full bg-sf-primary text-white text-[10px] font-bold">
                      Ảnh bìa
                    </span>
                  )}
                  <button
                    type="button"
                    onClick={() => setPhotos((prev) => prev.filter((_, i) => i !== idx))}
                    className="absolute right-2 top-2 p-1 rounded-full bg-black/60 text-white hover:bg-rose-600 transition"
                  >
                    <X className="w-3.5 h-3.5" />
                  </button>
                </div>
              ))}
            </div>
          )}
        </AdminCard>

        <div className="flex justify-end">
          <button
            type="submit"
            disabled={saving}
            className="inline-flex items-center gap-2 px-7 py-3 rounded-full sf-gradient-btn text-white text-sm font-bold transition disabled:opacity-60"
          >
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
            {saving ? 'Đang lưu...' : 'Lưu thông tin quán'}
          </button>
        </div>
      </form>

      {/* Danger Zone */}
      <AdminCard className="p-6 border-rose-500/30">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-start gap-3">
            <div
              className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <AlertTriangle className="w-5 h-5" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-sf-on-surface">Ngừng kinh doanh / Xóa quán</h3>
              <p className="text-xs text-sf-on-surface-variant mt-0.5">
                {claimStatus === 'DELETE_PENDING'
                  ? 'Yêu cầu xóa quán đang chờ Quản trị viên phê duyệt. Bạn có thể hủy yêu cầu nếu đổi ý.'
                  : 'Gửi yêu cầu ngừng kinh doanh lên Ban Quản trị để gỡ quán khỏi bản đồ SFood.'}
              </p>
            </div>
          </div>
          {claimStatus === 'DELETE_PENDING' ? (
            <button
              type="button"
              onClick={handleCancelDelete}
              className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold hover:opacity-90"
            >
              Hủy yêu cầu xóa
            </button>
          ) : (
            <button
              type="button"
              onClick={handleRequestDelete}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full text-xs font-bold transition"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <Trash2 className="w-3.5 h-3.5" /> Yêu cầu xóa quán
            </button>
          )}
        </div>
      </AdminCard>
    </div>
  );
};

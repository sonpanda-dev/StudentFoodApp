import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BadgePercent, Bookmark, Plus, ThumbsUp, Trash2, X } from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { OwnerPromotion } from '../../types/owner';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  StatusBadge,
  StudentSwitch,
} from '../../components/UiPrimitives';

export const OwnerPromotionsPage: React.FC = () => {
  const [placeId, setPlaceId] = useState('');
  const [placeName, setPlaceName] = useState('');
  const [items, setItems] = useState<OwnerPromotion[]>([]);
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Create form
  const [showCreate, setShowCreate] = useState(false);
  const [title, setTitle] = useState('');
  const [dealTag, setDealTag] = useState('');
  const [discountType, setDiscountType] = useState('PERCENT');
  const [discountValue, setDiscountValue] = useState('15');
  const [promoCode, setPromoCode] = useState('');
  const [conditionText, setConditionText] = useState('');
  const [description, setDescription] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [creating, setCreating] = useState(false);

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const ov = await ownerApi.getDashboardOverview();
      setPlaceId(ov.placeId);
      setPlaceName(ov.placeName);
      const list = await ownerApi.getPromotions(ov.placeId, false);
      setItems(list || []);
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

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) return;
    setCreating(true);
    setError('');
    setSuccess('');
    try {
      await ownerApi.createPromotion(placeId, {
        title: title.trim(),
        dealTag: dealTag.trim() || undefined,
        discountType,
        discountValue: discountValue ? Number(discountValue) : 0,
        promoCode: promoCode.trim() || undefined,
        conditionText: conditionText.trim() || undefined,
        description: description.trim() || undefined,
        startDate: startDate ? new Date(startDate).toISOString() : undefined,
        endDate: endDate ? new Date(endDate).toISOString() : undefined,
      });
      setTitle('');
      setDealTag('');
      setPromoCode('');
      setConditionText('');
      setDescription('');
      setStartDate('');
      setEndDate('');
      setShowCreate(false);
      setSuccess('Đã tạo ưu đãi mới! Ưu đãi sẽ hiển thị sau khi Quản trị viên phê duyệt.');
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setCreating(false);
    }
  };

  const handleToggle = async (p: OwnerPromotion) => {
    try {
      await ownerApi.updatePromotionStatus(p.promoId, !p.isActive);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDelete = async (p: OwnerPromotion) => {
    if (!window.confirm(`Xóa ưu đãi "${p.title}"?`)) return;
    try {
      await ownerApi.deletePromotion(p.promoId);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải danh sách ưu đãi..." />;

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <p className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</p>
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
    <div className="space-y-5">
      <PageHeader
        title="Ưu đãi & Voucher sinh viên"
        subtitle={`Quản lý bảng tin khuyến mãi tại ${placeName}`}
        onRefresh={load}
        extra={
          <button
            type="button"
            onClick={() => setShowCreate((v) => !v)}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
          >
            {showCreate ? <X className="w-4 h-4" /> : <Plus className="w-4 h-4" />}
            {showCreate ? 'Đóng form' : 'Tạo ưu đãi mới'}
          </button>
        }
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

      {/* Create Form */}
      {showCreate && (
        <AdminCard className="p-6 border-sf-primary/45">
          <form onSubmit={handleCreate} className="space-y-4">
            <h2 className="text-sm font-bold text-sf-on-surface flex items-center gap-2">
              <BadgePercent className="w-4 h-4 text-sf-primary" />
              Tạo chương trình ưu đãi mới (sẽ gửi Admin duyệt)
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="md:col-span-2">
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Tiêu đề ưu đãi *
                </label>
                <input
                  required
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="VD: Giảm 15% toàn bộ thực đơn cho sinh viên xuất trình thẻ SV"
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Nhãn nổi bật (Deal Tag)
                </label>
                <input
                  value={dealTag}
                  onChange={(e) => setDealTag(e.target.value)}
                  placeholder="VD: Giảm 15% SV"
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Loại ưu đãi
                </label>
                <select
                  value={discountType}
                  onChange={(e) => setDiscountType(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
                >
                  <option value="PERCENT">Giảm theo % (PERCENT)</option>
                  <option value="FIXED">Giảm số tiền cố định (FIXED)</option>
                  <option value="FREEBIE">Tặng kèm món / nước (FREEBIE)</option>
                  <option value="COMBO">Combo giá sinh viên (COMBO)</option>
                  <option value="INFO">Thông báo ưu đãi chung (INFO)</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Giá trị giảm ({discountType === 'PERCENT' ? '%' : 'VNĐ'})
                </label>
                <input
                  type="number"
                  min={0}
                  value={discountValue}
                  onChange={(e) => setDiscountValue(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Mã ưu đãi (tùy chọn)
                </label>
                <input
                  value={promoCode}
                  onChange={(e) => setPromoCode(e.target.value.toUpperCase())}
                  placeholder="VD: SFOODSV15"
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Điều kiện áp dụng
                </label>
                <input
                  value={conditionText}
                  onChange={(e) => setConditionText(e.target.value)}
                  placeholder="VD: Áp dụng khung giờ 11h-14h"
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Ngày bắt đầu
                </label>
                <input
                  type="datetime-local"
                  value={startDate}
                  onChange={(e) => setStartDate(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Ngày kết thúc
                </label>
                <input
                  type="datetime-local"
                  value={endDate}
                  onChange={(e) => setEndDate(e.target.value)}
                  className="w-full px-3.5 py-2.5 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                Mô tả chi tiết
              </label>
              <textarea
                rows={2}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Thông tin chi tiết về chương trình khuyến mãi..."
                className="w-full px-3.5 py-2 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>

            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowCreate(false)}
                className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold"
              >
                Hủy
              </button>
              <button
                type="submit"
                disabled={creating}
                className="px-6 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-60"
              >
                {creating ? 'Đang gửi...' : 'Đăng ưu đãi'}
              </button>
            </div>
          </form>
        </AdminCard>
      )}

      {/* List */}
      {items.length === 0 ? (
        <AdminCard>
          <EmptyState
            title="Quán chưa có chương trình ưu đãi nào"
            subtitle="Tạo ưu đãi sinh viên giúp quán nổi bật hơn trên trang chủ SFood."
          />
        </AdminCard>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {items.map((p) => (
            <AdminCard key={p.promoId} className="p-5 flex flex-col justify-between gap-4">
              <div className="space-y-2.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex flex-wrap items-center gap-1.5">
                    {p.dealTag && (
                      <span className="px-2.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold">
                        {p.dealTag}
                      </span>
                    )}
                    {p.promoCode && (
                      <code className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
                        {p.promoCode}
                      </code>
                    )}
                  </div>
                  <StatusBadge value={p.approvalStatus || (p.isActive ? 'ACTIVE' : 'INACTIVE')} />
                </div>

                <div>
                  <h3 className="text-sm font-bold text-sf-on-surface">{p.title}</h3>
                  {p.description && (
                    <p className="text-xs text-sf-on-surface-variant mt-1">{p.description}</p>
                  )}
                  {p.conditionText && (
                    <p className="text-[11px] text-sf-on-surface-variant mt-1">
                      Điều kiện: <span className="font-semibold">{p.conditionText}</span>
                    </p>
                  )}
                  {p.rejectionReason && (
                    <p className="text-xs text-rose-500 mt-1.5 font-medium">
                      Lý do từ chối: {p.rejectionReason}
                    </p>
                  )}
                </div>

                <div className="flex flex-wrap items-center gap-4 text-[11px] text-sf-on-surface-variant pt-1">
                  <span className="inline-flex items-center gap-1">
                    <Bookmark className="w-3.5 h-3.5 text-sf-primary" /> {p.saveCount ?? 0} đã lưu
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <ThumbsUp className="w-3.5 h-3.5 text-emerald-500" /> {p.confirmCount ?? 0} xác nhận
                  </span>
                  {p.endDate && <span>Hạn: {formatDateTime(p.endDate)}</span>}
                </div>
              </div>

              <div className="pt-3 border-t border-sf-outline-variant/60 flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <StudentSwitch checked={Boolean(p.isActive)} onChange={() => handleToggle(p)} />
                  <span className="text-xs font-semibold text-sf-on-surface-variant">
                    {p.isActive ? 'Đang bật' : 'Tạm tắt'}
                  </span>
                </div>
                <button
                  type="button"
                  onClick={() => handleDelete(p)}
                  className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-semibold text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10 transition"
                >
                  <Trash2 className="w-3.5 h-3.5" /> Xóa
                </button>
              </div>
            </AdminCard>
          ))}
        </div>
      )}
    </div>
  );
};

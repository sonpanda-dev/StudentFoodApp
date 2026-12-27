import React, { useEffect, useId, useState } from 'react';
import { Link } from 'react-router-dom';
import { BadgePercent, Bookmark, Plus, ThumbsUp, Trash2, X } from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { OwnerPromotion } from '../../types/owner';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  StatusBadge,
  StudentSwitch,
  useToast,
} from '../../components/UiPrimitives';

export const OwnerPromotionsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [placeId, setPlaceId] = useState('');
  const [placeName, setPlaceName] = useState('');
  const [items, setItems] = useState<OwnerPromotion[]>([]);
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [error, setError] = useState('');
  const [formError, setFormError] = useState('');
  const [success, setSuccess] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<OwnerPromotion | null>(null);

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

  const titleId = useId();
  const dealTagId = useId();
  const typeId = useId();
  const valueId = useId();
  const codeId = useId();
  const conditionId = useId();
  const startId = useId();
  const endId = useId();
  const descId = useId();

  const needsDiscountValue = discountType === 'PERCENT' || discountType === 'FIXED';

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
    setFormError('');
    setSuccess('');

    if (!title.trim()) {
      setFormError('Vui lòng nhập tiêu đề ưu đãi.');
      return;
    }

    let parsedDiscount = 0;
    if (needsDiscountValue) {
      parsedDiscount = Number(discountValue);
      if (Number.isNaN(parsedDiscount) || parsedDiscount <= 0) {
        setFormError('Giá trị giảm phải lớn hơn 0.');
        return;
      }
      if (discountType === 'PERCENT' && parsedDiscount > 100) {
        setFormError('Phần trăm giảm giá không được vượt quá 100%.');
        return;
      }
    }

    if (startDate && endDate && new Date(endDate).getTime() < new Date(startDate).getTime()) {
      setFormError('Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.');
      return;
    }

    setCreating(true);
    try {
      await ownerApi.createPromotion(placeId, {
        title: title.trim(),
        dealTag: dealTag.trim() || undefined,
        discountType,
        discountValue: parsedDiscount,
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
      setFormError(extractErrorMessage(err));
    } finally {
      setCreating(false);
    }
  };

  const handleToggle = async (p: OwnerPromotion) => {
    setBusyId(p.promoId);
    const nextState = !p.isActive;
    try {
      await ownerApi.updatePromotionStatus(p.promoId, nextState);
      showSuccess(nextState ? `Đã bật ưu đãi "${p.title}".` : `Đã tạm tắt ưu đãi "${p.title}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return;
    setBusyId(deleteTarget.promoId);
    try {
      await ownerApi.deletePromotion(deleteTarget.promoId);
      showSuccess(`Đã xóa ưu đãi "${deleteTarget.title}".`);
      setDeleteTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải danh sách ưu đãi..." />;

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <h1 className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</h1>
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
            aria-expanded={showCreate}
            onClick={() => {
              setShowCreate((v) => !v);
              setFormError('');
            }}
            className="inline-flex items-center gap-1.5 px-4 py-2 min-h-[36px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
          >
            {showCreate ? (
              <X aria-hidden="true" className="w-4 h-4" />
            ) : (
              <Plus aria-hidden="true" className="w-4 h-4" />
            )}
            {showCreate ? 'Đóng form' : 'Tạo ưu đãi mới'}
          </button>
        }
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}
      {success && (
        <div
          role="status"
          aria-live="polite"
          className="rounded-2xl px-4 py-3 text-xs font-semibold flex items-center justify-between gap-3 border"
          style={{
            backgroundColor: 'var(--sf-status-open-container)',
            color: 'var(--sf-status-open)',
            borderColor: 'color-mix(in srgb, var(--sf-status-open) 25%, transparent)',
          }}
        >
          <span>{success}</span>
          <button
            type="button"
            onClick={() => setSuccess('')}
            aria-label="Đóng thông báo thành công"
            className="p-1 rounded-full opacity-75 hover:opacity-100"
          >
            <X aria-hidden="true" className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Create Form */}
      {showCreate && (
        <AdminCard className="p-6 border-sf-primary/45">
          <form onSubmit={handleCreate} className="space-y-4" noValidate>
            <h2 className="text-sm font-bold text-sf-on-surface flex items-center gap-2">
              <BadgePercent aria-hidden="true" className="w-4 h-4 text-sf-primary" />
              Tạo chương trình ưu đãi mới (sẽ gửi Admin duyệt)
            </h2>

            {formError && <AdminErrorBanner message={formError} />}

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="md:col-span-2">
                <label
                  htmlFor={titleId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Tiêu đề ưu đãi *
                </label>
                <input
                  id={titleId}
                  required
                  value={title}
                  onChange={(e) => {
                    setTitle(e.target.value);
                    if (formError) setFormError('');
                  }}
                  placeholder="VD: Giảm 15% toàn bộ thực đơn cho sinh viên xuất trình thẻ SV"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
              <div>
                <label
                  htmlFor={dealTagId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Nhãn nổi bật (Deal Tag)
                </label>
                <input
                  id={dealTagId}
                  value={dealTag}
                  onChange={(e) => setDealTag(e.target.value)}
                  placeholder="VD: Giảm 15% SV"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
              <div>
                <label
                  htmlFor={typeId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Loại ưu đãi
                </label>
                <select
                  id={typeId}
                  value={discountType}
                  onChange={(e) => {
                    const nextType = e.target.value;
                    setDiscountType(nextType);
                    if (nextType === 'PERCENT' && Number(discountValue) > 100) {
                      setDiscountValue('15');
                    }
                    if (formError) setFormError('');
                  }}
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                >
                  <option value="PERCENT">Giảm theo % (PERCENT)</option>
                  <option value="FIXED">Giảm số tiền cố định (FIXED)</option>
                  <option value="FREEBIE">Tặng kèm món / nước (FREEBIE)</option>
                  <option value="COMBO">Combo giá sinh viên (COMBO)</option>
                  <option value="INFO">Thông báo ưu đãi chung (INFO)</option>
                </select>
              </div>
              {needsDiscountValue && (
                <div>
                  <label
                    htmlFor={valueId}
                    className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                  >
                    Giá trị giảm ({discountType === 'PERCENT' ? '%, tối đa 100' : 'VNĐ'}) *
                  </label>
                  <input
                    id={valueId}
                    type="number"
                    min={1}
                    max={discountType === 'PERCENT' ? 100 : undefined}
                    value={discountValue}
                    onChange={(e) => {
                      setDiscountValue(e.target.value);
                      if (formError) setFormError('');
                    }}
                    className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                  />
                </div>
              )}
              <div>
                <label
                  htmlFor={codeId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Mã ưu đãi (tùy chọn)
                </label>
                <input
                  id={codeId}
                  value={promoCode}
                  onChange={(e) => setPromoCode(e.target.value.toUpperCase())}
                  placeholder="VD: SFOODSV15"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
              <div>
                <label
                  htmlFor={conditionId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Điều kiện áp dụng
                </label>
                <input
                  id={conditionId}
                  value={conditionText}
                  onChange={(e) => setConditionText(e.target.value)}
                  placeholder="VD: Áp dụng khung giờ 11h-14h"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
                />
              </div>
              <div>
                <label
                  htmlFor={startId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Ngày bắt đầu
                </label>
                <input
                  id={startId}
                  type="datetime-local"
                  value={startDate}
                  onChange={(e) => {
                    setStartDate(e.target.value);
                    if (formError) setFormError('');
                  }}
                  className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary"
                />
              </div>
              <div>
                <label
                  htmlFor={endId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  Ngày kết thúc
                </label>
                <input
                  id={endId}
                  type="datetime-local"
                  min={startDate || undefined}
                  value={endDate}
                  onChange={(e) => {
                    setEndDate(e.target.value);
                    if (formError) setFormError('');
                  }}
                  className="w-full px-3.5 py-2.5 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor={descId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                Mô tả chi tiết
              </label>
              <textarea
                id={descId}
                rows={2}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Thông tin chi tiết về chương trình khuyến mãi..."
                className="w-full px-3.5 py-2 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>

            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowCreate(false)}
                className="px-4 py-2 min-h-[38px] rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-semibold hover:opacity-90 transition"
              >
                Hủy
              </button>
              <button
                type="submit"
                disabled={creating}
                className="px-6 py-2 min-h-[38px] rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-60"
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
            action={
              !showCreate ? (
                <button
                  type="button"
                  onClick={() => setShowCreate(true)}
                  className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
                >
                  <Plus aria-hidden="true" className="w-4 h-4" /> Tạo ưu đãi đầu tiên
                </button>
              ) : undefined
            }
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
                  <h2 className="text-sm font-bold text-sf-on-surface">{p.title}</h2>
                  {p.description && (
                    <p className="text-xs text-sf-on-surface-variant mt-1">{p.description}</p>
                  )}
                  {p.conditionText && (
                    <p className="text-[11px] text-sf-on-surface-variant mt-1">
                      Điều kiện: <span className="font-semibold">{p.conditionText}</span>
                    </p>
                  )}
                  {p.rejectionReason && (
                    <p
                      className="text-xs mt-1.5 font-semibold"
                      style={{ color: 'var(--sf-status-closed)' }}
                    >
                      Lý do từ chối: {p.rejectionReason}
                    </p>
                  )}
                </div>

                <div className="flex flex-wrap items-center gap-4 text-[11px] text-sf-on-surface-variant pt-1 tabular-nums">
                  <span className="inline-flex items-center gap-1">
                    <Bookmark aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />{' '}
                    {p.saveCount ?? 0} đã lưu
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <ThumbsUp aria-hidden="true" className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />{' '}
                    {p.confirmCount ?? 0} xác nhận
                  </span>
                  {p.endDate && <span>Hạn: {formatDateTime(p.endDate)}</span>}
                </div>
              </div>

              <div className="pt-3 border-t border-sf-outline-variant/60 flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <StudentSwitch
                    checked={Boolean(p.isActive)}
                    disabled={busyId === p.promoId}
                    ariaLabel={`Bật hoặc tắt ưu đãi ${p.title}`}
                    onChange={() => handleToggle(p)}
                  />
                  <span className="text-xs font-semibold text-sf-on-surface-variant">
                    {p.isActive ? 'Đang bật' : 'Tạm tắt'}
                  </span>
                </div>
                <button
                  type="button"
                  disabled={busyId === p.promoId}
                  onClick={() => setDeleteTarget(p)}
                  className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full text-xs font-semibold text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 disabled:opacity-50 transition"
                >
                  <Trash2 aria-hidden="true" className="w-3.5 h-3.5" /> Xóa
                </button>
              </div>
            </AdminCard>
          ))}
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa chương trình ưu đãi?"
        message={
          deleteTarget
            ? `Ưu đãi "${deleteTarget.title}" sẽ bị xóa khỏi quán và không thể khôi phục.`
            : ''
        }
        confirmLabel="Xóa ưu đãi"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.promoId)}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
};

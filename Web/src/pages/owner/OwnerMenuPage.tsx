import React, { useEffect, useId, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Edit3,
  FolderPlus,
  ImagePlus,
  Loader2,
  Plus,
  Search,
  Sparkles,
  Trash2,
  UtensilsCrossed,
  X,
} from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { MenuCategoryWithItems, MenuItemSummary, RestaurantMenu } from '../../types/owner';
import {
  AccessibleModal,
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  LoadingSpinner,
  PageHeader,
  PromptDialog,
  StatusBadge,
  StudentSwitch,
  useToast,
} from '../../components/UiPrimitives';

interface ItemFormState {
  itemId?: string;
  categoryId: string;
  name: string;
  description: string;
  price: string;
  originalPrice: string;
  imageUrl: string;
  isAvailable: boolean;
  isSignature: boolean;
}

const EMPTY_FORM: ItemFormState = {
  categoryId: '',
  name: '',
  description: '',
  price: '',
  originalPrice: '',
  imageUrl: '',
  isAvailable: true,
  isSignature: false,
};

export const OwnerMenuPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [placeId, setPlaceId] = useState('');
  const [menu, setMenu] = useState<RestaurantMenu | null>(null);
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [selectedCat, setSelectedCat] = useState('ALL');
  const [busyId, setBusyId] = useState<string | null>(null);

  // Item modal
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState<ItemFormState>(EMPTY_FORM);
  const [initialFormSnapshot, setInitialFormSnapshot] = useState<string>('');
  const [modalError, setModalError] = useState('');
  const [confirmDiscardModal, setConfirmDiscardModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);

  // Category & Item dialogs replacing prompt/confirm
  const [addCatOpen, setAddCatOpen] = useState(false);
  const [renameCatTarget, setRenameCatTarget] = useState<MenuCategoryWithItems | null>(null);
  const [deleteCatTarget, setDeleteCatTarget] = useState<MenuCategoryWithItems | null>(null);
  const [deleteItemTarget, setDeleteItemTarget] = useState<MenuItemSummary | null>(null);
  const [catBusy, setCatBusy] = useState(false);

  // Form field IDs for htmlFor linkage
  const nameId = useId();
  const priceId = useId();
  const origPriceId = useId();
  const catSelectId = useId();
  const descId = useId();

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const ov = await ownerApi.getDashboardOverview();
      setPlaceId(ov.placeId);
      const m = await ownerApi.getMenu(ov.placeId, true);
      setMenu(m);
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

  const handleAddCategoryConfirm = async (name: string) => {
    if (!name.trim()) return;
    setCatBusy(true);
    try {
      await ownerApi.createMenuCategory(placeId, name.trim(), (menu?.categories?.length || 0) + 1);
      setAddCatOpen(false);
      showSuccess(`Đã thêm nhóm "${name.trim()}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCatBusy(false);
    }
  };

  const handleRenameCategoryConfirm = async (next: string) => {
    if (!renameCatTarget) return;
    if (!next.trim() || next.trim() === renameCatTarget.name) {
      setRenameCatTarget(null);
      return;
    }
    setCatBusy(true);
    try {
      await ownerApi.updateMenuCategory(
        renameCatTarget.categoryId,
        next.trim(),
        renameCatTarget.sortOrder || 0
      );
      setRenameCatTarget(null);
      showSuccess(`Đã đổi tên nhóm thành "${next.trim()}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCatBusy(false);
    }
  };

  const handleDeleteCategoryConfirm = async () => {
    if (!deleteCatTarget) return;
    setCatBusy(true);
    try {
      await ownerApi.deleteMenuCategory(deleteCatTarget.categoryId);
      if (selectedCat === deleteCatTarget.categoryId) setSelectedCat('ALL');
      showSuccess(`Đã xóa nhóm "${deleteCatTarget.name}".`);
      setDeleteCatTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCatBusy(false);
    }
  };

  const openCreateItem = (defaultCatId = '') => {
    const next = { ...EMPTY_FORM, categoryId: defaultCatId };
    setForm(next);
    setInitialFormSnapshot(JSON.stringify(next));
    setModalError('');
    setModalOpen(true);
  };

  const openEditItem = (item: MenuItemSummary, categoryId: string) => {
    const next: ItemFormState = {
      itemId: item.itemId,
      categoryId,
      name: item.name || '',
      description: item.description || '',
      price: item.price != null ? String(item.price) : '',
      originalPrice: item.originalPrice != null ? String(item.originalPrice) : '',
      imageUrl: item.imageUrl || '',
      isAvailable: item.isAvailable !== false,
      isSignature: Boolean(item.isSignature),
    };
    setForm(next);
    setInitialFormSnapshot(JSON.stringify(next));
    setModalError('');
    setModalOpen(true);
  };

  const requestCloseItemModal = () => {
    if (saving || uploading) return;
    const isDirty = JSON.stringify(form) !== initialFormSnapshot;
    if (isDirty) {
      setConfirmDiscardModal(true);
      return;
    }
    setModalOpen(false);
  };

  const handleUploadItemImage = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    setModalError('');
    try {
      const url = await ownerApi.uploadImage(file, 'menu');
      setForm((prev) => ({ ...prev, imageUrl: url }));
    } catch (err) {
      setModalError(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSaveItem = async (e: React.FormEvent) => {
    e.preventDefault();
    setModalError('');
    const priceNum = Number(form.price);
    if (!form.name.trim()) {
      setModalError('Vui lòng nhập tên món ăn.');
      return;
    }
    if (Number.isNaN(priceNum) || priceNum < 1000) {
      setModalError('Giá bán phải từ 1.000đ trở lên.');
      return;
    }
    const origNum = form.originalPrice.trim() ? Number(form.originalPrice) : null;
    if (origNum !== null && (Number.isNaN(origNum) || origNum < priceNum)) {
      setModalError('Giá gốc (nếu nhập) phải lớn hơn hoặc bằng giá bán hiện tại.');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        categoryId: form.categoryId || null,
        name: form.name.trim(),
        description: form.description.trim() || undefined,
        price: priceNum,
        originalPrice: origNum,
        imageUrl: form.imageUrl.trim() || undefined,
        isAvailable: form.isAvailable,
        isSignature: form.isSignature,
      };
      if (form.itemId) {
        await ownerApi.updateMenuItem(form.itemId, payload);
        showSuccess(`Đã cập nhật món "${payload.name}".`);
      } else {
        await ownerApi.createMenuItem(placeId, payload);
        showSuccess(`Đã thêm món "${payload.name}" vào thực đơn.`);
      }
      setModalOpen(false);
      await load();
    } catch (err) {
      setModalError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleToggleAvailable = async (item: MenuItemSummary) => {
    setBusyId(item.itemId);
    const nextAvailable = !(item.isAvailable !== false);
    try {
      await ownerApi.toggleMenuItemAvailability(item.itemId, nextAvailable);
      showSuccess(
        nextAvailable ? `Đã mở bán lại "${item.name}".` : `Đã chuyển "${item.name}" sang Hết món.`
      );
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleDeleteItemConfirm = async () => {
    if (!deleteItemTarget) return;
    setBusyId(deleteItemTarget.itemId);
    try {
      await ownerApi.deleteMenuItem(deleteItemTarget.itemId);
      showSuccess(`Đã xóa món "${deleteItemTarget.name}" khỏi thực đơn.`);
      setDeleteItemTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thực đơn quán..." />;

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

  const categories = menu?.categories || [];
  const uncategorized = menu?.uncategorizedItems || [];

  const sections: Array<{
    id: string;
    name: string;
    cat?: MenuCategoryWithItems;
    items: MenuItemSummary[];
  }> = [
    ...categories.map((c) => ({ id: c.categoryId, name: c.name, cat: c, items: c.items || [] })),
    ...(uncategorized.length > 0
      ? [{ id: '__uncat__', name: 'Món chưa phân loại', items: uncategorized }]
      : []),
  ];

  const q = search.trim().toLowerCase();
  const visibleSections = sections
    .filter((s) => selectedCat === 'ALL' || s.id === selectedCat)
    .map((s) => ({
      ...s,
      items: q
        ? s.items.filter(
            (i) =>
              i.name.toLowerCase().includes(q) || (i.description || '').toLowerCase().includes(q)
          )
        : s.items,
    }))
    .filter((s) => !q || s.items.length > 0);

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản lý thực đơn (Menu)"
        subtitle={`${menu?.placeName || 'Quán của bạn'} • ${menu?.totalItems ?? 0} món · ${
          menu?.totalCategories ?? categories.length
        } nhóm món`}
        onRefresh={load}
        extra={
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setAddCatOpen(true)}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 transition"
            >
              <FolderPlus aria-hidden="true" className="w-3.5 h-3.5" /> Thêm nhóm
            </button>
            <button
              type="button"
              onClick={() =>
                openCreateItem(
                  selectedCat !== 'ALL' && selectedCat !== '__uncat__' ? selectedCat : ''
                )
              }
              className="inline-flex items-center gap-1.5 px-4 py-2 min-h-[36px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
            >
              <Plus aria-hidden="true" className="w-4 h-4" /> Thêm món mới
            </button>
          </div>
        }
      />

      {/* Filter & Search bar */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div role="group" aria-label="Lọc theo nhóm thực đơn" className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            aria-pressed={selectedCat === 'ALL'}
            onClick={() => setSelectedCat('ALL')}
            className={`px-4 py-2 min-h-[36px] rounded-full text-xs border transition ${
              selectedCat === 'ALL'
                ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
            }`}
          >
            Tất cả ({menu?.totalItems ?? 0})
          </button>
          {categories.map((c) => (
            <button
              key={c.categoryId}
              type="button"
              aria-pressed={selectedCat === c.categoryId}
              onClick={() => setSelectedCat(c.categoryId)}
              className={`px-4 py-2 min-h-[36px] rounded-full text-xs border transition ${
                selectedCat === c.categoryId
                  ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                  : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
              }`}
            >
              {c.name} ({c.items?.length ?? 0})
            </button>
          ))}
        </div>

        <div className="relative w-full sm:w-56">
          <Search
            aria-hidden="true"
            className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
          />
          <input
            type="search"
            aria-label="Tìm tên món ăn trong thực đơn"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Tìm tên món..."
            className="w-full pl-9 pr-4 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
          />
        </div>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      {visibleSections.length === 0 ? (
        <AdminCard>
          <EmptyState
            title="Thực đơn chưa có món nào"
            subtitle="Bấm 'Thêm món mới' hoặc 'Thêm nhóm' để bắt đầu xây dựng thực đơn cho sinh viên."
            action={
              <button
                type="button"
                onClick={() => openCreateItem('')}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
              >
                <Plus aria-hidden="true" className="w-4 h-4" /> Thêm món đầu tiên
              </button>
            }
          />
        </AdminCard>
      ) : (
        <div className="space-y-5">
          {visibleSections.map((sec) => (
            <AdminCard key={sec.id} className="overflow-hidden">
              <div className="px-5 py-3.5 bg-sf-surface-variant/45 border-b border-sf-outline-variant/60 flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span aria-hidden="true" className="w-1 h-4 rounded-full bg-sf-primary" />
                  <h2 className="text-sm font-bold text-sf-on-surface">{sec.name}</h2>
                  <span className="text-xs text-sf-on-surface-variant tabular-nums">
                    ({sec.items.length} món)
                  </span>
                </div>
                {sec.cat && (
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => openCreateItem(sec.id)}
                      className="px-3 py-1.5 min-h-[30px] rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold hover:opacity-85 transition"
                    >
                      + Thêm món vào nhóm
                    </button>
                    <button
                      type="button"
                      onClick={() => setRenameCatTarget(sec.cat!)}
                      aria-label={`Đổi tên nhóm ${sec.name}`}
                      className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-primary hover:bg-sf-surface transition"
                      title="Đổi tên nhóm"
                    >
                      <Edit3 aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeleteCatTarget(sec.cat!)}
                      aria-label={`Xóa nhóm ${sec.name}`}
                      className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 transition"
                      title="Xóa nhóm"
                    >
                      <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                    </button>
                  </div>
                )}
              </div>

              {sec.items.length === 0 ? (
                <div className="p-6 text-center text-xs text-sf-on-surface-variant">
                  Nhóm này chưa có món ăn nào.
                </div>
              ) : (
                <div className="divide-y divide-sf-outline-variant/50">
                  {sec.items.map((item) => {
                    const available = item.isAvailable !== false;
                    return (
                      <div
                        key={item.itemId}
                        className="p-4 flex flex-wrap sm:flex-nowrap items-center justify-between gap-4 hover:bg-sf-soft/35 transition"
                      >
                        <div className="flex items-center gap-3.5 min-w-0 flex-1">
                          {item.imageUrl ? (
                            <img
                              src={item.imageUrl}
                              alt={item.name}
                              loading="lazy"
                              width={56}
                              height={56}
                              className="w-14 h-14 rounded-2xl object-cover border border-sf-outline-variant shrink-0"
                            />
                          ) : (
                            <div
                              aria-hidden="true"
                              className="w-14 h-14 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0"
                            >
                              <UtensilsCrossed className="w-6 h-6" />
                            </div>
                          )}
                          <div className="min-w-0">
                            <div className="flex flex-wrap items-center gap-2">
                              <p className="text-sm font-bold text-sf-on-surface truncate">
                                {item.name}
                              </p>
                              {item.isSignature && (
                                <span
                                  className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full text-[10px] font-bold"
                                  style={{
                                    backgroundColor: 'var(--sf-status-closing-container)',
                                    color: 'var(--sf-status-closing)',
                                  }}
                                >
                                  <Sparkles aria-hidden="true" className="w-3 h-3" /> Món tủ
                                </span>
                              )}
                              {!available && <StatusBadge value="HIDDEN" />}
                            </div>
                            {item.description && (
                              <p className="text-xs text-sf-on-surface-variant line-clamp-1 mt-0.5">
                                {item.description}
                              </p>
                            )}
                            <div className="flex items-center gap-2 mt-1 tabular-nums">
                              <span className="text-sm font-extrabold text-sf-primary">
                                {Number(item.price || 0).toLocaleString('vi-VN')}đ
                              </span>
                              {item.originalPrice && item.originalPrice > item.price && (
                                <span className="text-xs text-sf-on-surface-variant line-through">
                                  {Number(item.originalPrice).toLocaleString('vi-VN')}đ
                                </span>
                              )}
                            </div>
                          </div>
                        </div>

                        <div className="flex items-center gap-3 shrink-0">
                          <div className="flex items-center gap-2">
                            <span className="text-[11px] font-semibold text-sf-on-surface-variant">
                              {available ? 'Còn món' : 'Hết món'}
                            </span>
                            <StudentSwitch
                              checked={available}
                              disabled={busyId === item.itemId}
                              ariaLabel={`Chuyển trạng thái còn hoặc hết món cho ${item.name}`}
                              onChange={() => handleToggleAvailable(item)}
                            />
                          </div>
                          <button
                            type="button"
                            onClick={() => openEditItem(item, sec.id === '__uncat__' ? '' : sec.id)}
                            aria-label={`Sửa món ${item.name}`}
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-primary hover:bg-sf-soft transition"
                            title="Sửa món"
                          >
                            <Edit3 aria-hidden="true" className="w-4 h-4" />
                          </button>
                          <button
                            type="button"
                            disabled={busyId === item.itemId}
                            onClick={() => setDeleteItemTarget(item)}
                            aria-label={`Xóa món ${item.name}`}
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 disabled:opacity-50 transition"
                            title="Xóa món"
                          >
                            <Trash2 aria-hidden="true" className="w-4 h-4" />
                          </button>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </AdminCard>
          ))}
        </div>
      )}

      {/* Modal Add / Edit Menu Item */}
      <AccessibleModal
        open={modalOpen}
        onClose={requestCloseItemModal}
        title={form.itemId ? 'Chỉnh sửa món ăn' : 'Thêm món mới vào thực đơn'}
        disableBackdropClose={saving || uploading}
        maxWidthClass="max-w-lg"
      >
        <form onSubmit={handleSaveItem} className="space-y-3.5" noValidate>
          {modalError && <AdminErrorBanner message={modalError} />}

          <div>
            <label
              htmlFor={nameId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
            >
              Tên món ăn *
            </label>
            <input
              id={nameId}
              required
              value={form.name}
              onChange={(e) => {
                setForm((f) => ({ ...f, name: e.target.value }));
                if (modalError) setModalError('');
              }}
              placeholder="VD: Cơm tấm sườn bì chả"
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label
                htmlFor={priceId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                Giá bán (VNĐ) *
              </label>
              <input
                id={priceId}
                required
                type="number"
                min={1000}
                step={500}
                value={form.price}
                onChange={(e) => {
                  setForm((f) => ({ ...f, price: e.target.value }));
                  if (modalError) setModalError('');
                }}
                placeholder="35000"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>
            <div>
              <label
                htmlFor={origPriceId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                Giá gốc (nếu đang giảm)
              </label>
              <input
                id={origPriceId}
                type="number"
                min={0}
                step={500}
                value={form.originalPrice}
                onChange={(e) => {
                  setForm((f) => ({ ...f, originalPrice: e.target.value }));
                  if (modalError) setModalError('');
                }}
                placeholder="45000"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
              />
            </div>
          </div>

          <div>
            <label
              htmlFor={catSelectId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
            >
              Nhóm thực đơn
            </label>
            <select
              id={catSelectId}
              value={form.categoryId}
              onChange={(e) => setForm((f) => ({ ...f, categoryId: e.target.value }))}
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            >
              <option value="">-- Chưa phân loại --</option>
              {categories.map((c) => (
                <option key={c.categoryId} value={c.categoryId}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor={descId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
            >
              Mô tả ngắn
            </label>
            <textarea
              id={descId}
              rows={2}
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
              placeholder="Thành phần, khẩu phần..."
              className="w-full px-3.5 py-2 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>

          <div>
            <div className="flex items-center justify-between mb-1.5">
              <span className="text-xs font-semibold text-sf-on-surface-variant">
                Hình ảnh món ăn
              </span>
              <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 focus-within:ring-2 focus-within:ring-sf-primary transition">
                {uploading ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <ImagePlus aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                {uploading ? 'Đang tải...' : form.imageUrl ? 'Đổi ảnh từ máy' : 'Tải ảnh từ máy'}
                <input
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadItemImage}
                  className="sr-only"
                />
              </label>
            </div>
            {form.imageUrl ? (
              <div className="relative inline-block">
                <img
                  src={form.imageUrl}
                  alt="Ảnh món ăn"
                  className="w-28 h-28 rounded-2xl object-cover border border-sf-outline-variant"
                />
                <button
                  type="button"
                  onClick={() => setForm((f) => ({ ...f, imageUrl: '' }))}
                  aria-label="Gỡ ảnh món ăn"
                  className="absolute -top-2 -right-2 p-1.5 rounded-full bg-red-700 text-white shadow hover:bg-red-800 transition"
                  title="Gỡ ảnh món"
                >
                  <X aria-hidden="true" className="w-3.5 h-3.5" />
                </button>
              </div>
            ) : (
              <label className="flex flex-col items-center justify-center gap-1.5 py-5 px-4 rounded-2xl border-2 border-dashed border-sf-outline-variant hover:border-sf-primary bg-sf-surface-variant/30 text-sf-on-surface-variant hover:text-sf-primary cursor-pointer focus-within:ring-2 focus-within:ring-sf-primary transition">
                <ImagePlus aria-hidden="true" className="w-5 h-5" />
                <span className="text-xs font-semibold">Chọn ảnh món ăn từ máy</span>
                <input
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadItemImage}
                  className="sr-only"
                />
              </label>
            )}
          </div>

          <div className="flex flex-wrap items-center gap-6 pt-1">
            <label className="inline-flex items-center gap-2 text-xs font-semibold text-sf-on-surface cursor-pointer">
              <input
                type="checkbox"
                checked={form.isAvailable}
                onChange={(e) => setForm((f) => ({ ...f, isAvailable: e.target.checked }))}
                className="accent-[var(--sf-primary)] w-4 h-4"
              />
              Đang còn món
            </label>
            <label className="inline-flex items-center gap-2 text-xs font-semibold text-sf-on-surface cursor-pointer">
              <input
                type="checkbox"
                checked={form.isSignature}
                onChange={(e) => setForm((f) => ({ ...f, isSignature: e.target.checked }))}
                className="accent-[var(--sf-primary)] w-4 h-4"
              />
              Đánh dấu Món nổi bật (Signature)
            </label>
          </div>

          <div className="flex justify-end gap-2 pt-3">
            <button
              type="button"
              onClick={requestCloseItemModal}
              className="px-4 py-2 min-h-[38px] rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-semibold hover:opacity-90 transition"
            >
              Hủy
            </button>
            <button
              type="submit"
              disabled={saving || uploading}
              className="px-6 py-2 min-h-[38px] rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-60"
            >
              {saving ? 'Đang lưu...' : form.itemId ? 'Lưu thay đổi' : 'Thêm món'}
            </button>
          </div>
        </form>
      </AccessibleModal>

      {/* Unsaved changes guard when closing dirty item modal */}
      <ConfirmDialog
        open={confirmDiscardModal}
        title="Hủy thay đổi chưa lưu?"
        message="Thông tin món ăn bạn vừa nhập sẽ không được lưu nếu đóng biểu mẫu này."
        confirmLabel="Đóng và bỏ thay đổi"
        cancelLabel="Tiếp tục chỉnh sửa"
        variant="danger"
        onConfirm={() => {
          setConfirmDiscardModal(false);
          setModalOpen(false);
        }}
        onCancel={() => setConfirmDiscardModal(false)}
      />

      <PromptDialog
        open={addCatOpen}
        title="Thêm nhóm thực đơn mới"
        label="Tên nhóm thực đơn"
        placeholder="VD: Cơm tấm, Đồ uống, Ăn vặt"
        required
        confirmLabel="Thêm nhóm"
        loading={catBusy}
        onConfirm={handleAddCategoryConfirm}
        onCancel={() => setAddCatOpen(false)}
      />

      <PromptDialog
        open={Boolean(renameCatTarget)}
        title="Đổi tên nhóm thực đơn"
        label="Tên nhóm mới"
        initialValue={renameCatTarget?.name || ''}
        required
        confirmLabel="Lưu tên mới"
        loading={catBusy}
        onConfirm={handleRenameCategoryConfirm}
        onCancel={() => setRenameCatTarget(null)}
      />

      <ConfirmDialog
        open={Boolean(deleteCatTarget)}
        title="Xóa nhóm thực đơn?"
        message={
          deleteCatTarget
            ? `Xóa nhóm "${deleteCatTarget.name}"? Các món trong nhóm sẽ được chuyển về mục Chưa phân loại.`
            : ''
        }
        confirmLabel="Xóa nhóm"
        variant="danger"
        loading={catBusy}
        onConfirm={handleDeleteCategoryConfirm}
        onCancel={() => setDeleteCatTarget(null)}
      />

      <ConfirmDialog
        open={Boolean(deleteItemTarget)}
        title="Xóa món ăn khỏi thực đơn?"
        message={
          deleteItemTarget
            ? `Món "${deleteItemTarget.name}" sẽ bị xóa khỏi thực đơn của quán.`
            : ''
        }
        confirmLabel="Xóa món"
        variant="danger"
        loading={Boolean(deleteItemTarget && busyId === deleteItemTarget.itemId)}
        onConfirm={handleDeleteItemConfirm}
        onCancel={() => setDeleteItemTarget(null)}
      />
    </div>
  );
};

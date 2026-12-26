import React, { useEffect, useState } from 'react';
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
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  LoadingSpinner,
  PageHeader,
  StatusBadge,
  StudentSwitch,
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
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);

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

  const handleAddCategory = async () => {
    const name = window.prompt('Nhập tên nhóm thực đơn mới (VD: Cơm tấm, Đồ uống, Ăn vặt):');
    if (!name || !name.trim()) return;
    try {
      await ownerApi.createMenuCategory(placeId, name.trim(), (menu?.categories?.length || 0) + 1);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleRenameCategory = async (cat: MenuCategoryWithItems) => {
    const next = window.prompt('Đổi tên nhóm thực đơn:', cat.name);
    if (!next || !next.trim() || next.trim() === cat.name) return;
    try {
      await ownerApi.updateMenuCategory(cat.categoryId, next.trim(), cat.sortOrder || 0);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDeleteCategory = async (cat: MenuCategoryWithItems) => {
    if (
      !window.confirm(
        `Xóa nhóm "${cat.name}"? Các món trong nhóm sẽ được chuyển về mục Chưa phân loại.`
      )
    )
      return;
    try {
      await ownerApi.deleteMenuCategory(cat.categoryId);
      if (selectedCat === cat.categoryId) setSelectedCat('ALL');
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const openCreateItem = (defaultCatId = '') => {
    setForm({ ...EMPTY_FORM, categoryId: defaultCatId });
    setModalOpen(true);
  };

  const openEditItem = (item: MenuItemSummary, categoryId: string) => {
    setForm({
      itemId: item.itemId,
      categoryId,
      name: item.name || '',
      description: item.description || '',
      price: item.price != null ? String(item.price) : '',
      originalPrice: item.originalPrice != null ? String(item.originalPrice) : '',
      imageUrl: item.imageUrl || '',
      isAvailable: item.isAvailable !== false,
      isSignature: Boolean(item.isSignature),
    });
    setModalOpen(true);
  };

  const handleUploadItemImage = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      const url = await ownerApi.uploadImage(file, 'menu');
      setForm((prev) => ({ ...prev, imageUrl: url }));
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSaveItem = async (e: React.FormEvent) => {
    e.preventDefault();
    const priceNum = Number(form.price);
    if (!form.name.trim() || Number.isNaN(priceNum) || priceNum < 1000) {
      alert('Vui lòng nhập tên món và giá bán tối thiểu 1.000đ.');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        categoryId: form.categoryId || null,
        name: form.name.trim(),
        description: form.description.trim() || undefined,
        price: priceNum,
        originalPrice: form.originalPrice ? Number(form.originalPrice) : null,
        imageUrl: form.imageUrl.trim() || undefined,
        isAvailable: form.isAvailable,
        isSignature: form.isSignature,
      };
      if (form.itemId) {
        await ownerApi.updateMenuItem(form.itemId, payload);
      } else {
        await ownerApi.createMenuItem(placeId, payload);
      }
      setModalOpen(false);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleToggleAvailable = async (item: MenuItemSummary) => {
    setBusyId(item.itemId);
    try {
      await ownerApi.toggleMenuItemAvailability(item.itemId, !(item.isAvailable !== false));
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleDeleteItem = async (item: MenuItemSummary) => {
    if (!window.confirm(`Xóa món "${item.name}" khỏi thực đơn?`)) return;
    setBusyId(item.itemId);
    try {
      await ownerApi.deleteMenuItem(item.itemId);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Đang tải thực đơn quán..." />;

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

  const categories = menu?.categories || [];
  const uncategorized = menu?.uncategorizedItems || [];

  const sections: Array<{ id: string; name: string; cat?: MenuCategoryWithItems; items: MenuItemSummary[] }> = [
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
              onClick={handleAddCategory}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 transition"
            >
              <FolderPlus className="w-3.5 h-3.5" /> Thêm nhóm
            </button>
            <button
              type="button"
              onClick={() => openCreateItem(selectedCat !== 'ALL' && selectedCat !== '__uncat__' ? selectedCat : '')}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
            >
              <Plus className="w-4 h-4" /> Thêm món mới
            </button>
          </div>
        }
      />

      {/* Filter & Search bar */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => setSelectedCat('ALL')}
            className={`px-4 py-1.5 rounded-full text-xs border transition ${
              selectedCat === 'ALL'
                ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant font-medium'
            }`}
          >
            Tất cả ({menu?.totalItems ?? 0})
          </button>
          {categories.map((c) => (
            <button
              key={c.categoryId}
              type="button"
              onClick={() => setSelectedCat(c.categoryId)}
              className={`px-4 py-1.5 rounded-full text-xs border transition ${
                selectedCat === c.categoryId
                  ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
                  : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant font-medium'
              }`}
            >
              {c.name} ({c.items?.length ?? 0})
            </button>
          ))}
        </div>

        <div className="relative">
          <Search className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Tìm tên món..."
            className="pl-9 pr-4 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface w-56 focus:outline-none focus:border-sf-primary"
          />
        </div>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      {visibleSections.length === 0 ? (
        <AdminCard>
          <EmptyState
            title="Thực đơn chưa có món nào"
            subtitle="Bấm 'Thêm món mới' hoặc 'Thêm nhóm' để bắt đầu xây dựng thực đơn cho sinh viên."
          />
        </AdminCard>
      ) : (
        <div className="space-y-5">
          {visibleSections.map((sec) => (
            <AdminCard key={sec.id} className="overflow-hidden">
              <div className="px-5 py-3.5 bg-sf-surface-variant/45 border-b border-sf-outline-variant/60 flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="w-1 h-4 rounded-full bg-sf-primary" />
                  <h3 className="text-sm font-bold text-sf-on-surface">{sec.name}</h3>
                  <span className="text-xs text-sf-on-surface-variant">({sec.items.length} món)</span>
                </div>
                {sec.cat && (
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => openCreateItem(sec.id)}
                      className="px-2.5 py-1 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold hover:opacity-85"
                    >
                      + Thêm món vào nhóm
                    </button>
                    <button
                      type="button"
                      onClick={() => handleRenameCategory(sec.cat!)}
                      className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-primary hover:bg-sf-surface"
                      title="Đổi tên nhóm"
                    >
                      <Edit3 className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteCategory(sec.cat!)}
                      className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10"
                      title="Xóa nhóm"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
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
                              className="w-14 h-14 rounded-2xl object-cover border border-sf-outline-variant shrink-0"
                            />
                          ) : (
                            <div className="w-14 h-14 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0">
                              <UtensilsCrossed className="w-6 h-6" />
                            </div>
                          )}
                          <div className="min-w-0">
                            <div className="flex flex-wrap items-center gap-2">
                              <p className="text-sm font-bold text-sf-on-surface truncate">
                                {item.name}
                              </p>
                              {item.isSignature && (
                                <span className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full bg-amber-500/15 text-amber-600 dark:text-amber-400 text-[10px] font-bold">
                                  <Sparkles className="w-3 h-3" /> Món tủ
                                </span>
                              )}
                              {!available && <StatusBadge value="HIDDEN" />}
                            </div>
                            {item.description && (
                              <p className="text-xs text-sf-on-surface-variant line-clamp-1 mt-0.5">
                                {item.description}
                              </p>
                            )}
                            <div className="flex items-center gap-2 mt-1">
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
                              onChange={() => handleToggleAvailable(item)}
                            />
                          </div>
                          <button
                            type="button"
                            onClick={() => openEditItem(item, sec.id === '__uncat__' ? '' : sec.id)}
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-primary hover:bg-sf-soft transition"
                            title="Sửa món"
                          >
                            <Edit3 className="w-4 h-4" />
                          </button>
                          <button
                            type="button"
                            disabled={busyId === item.itemId}
                            onClick={() => handleDeleteItem(item)}
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10 transition"
                            title="Xóa món"
                          >
                            <Trash2 className="w-4 h-4" />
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
      {modalOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-[2px]"
          onClick={() => setModalOpen(false)}
        >
          <div
            className="w-full max-w-lg rounded-[26px] bg-sf-surface border border-sf-outline-variant p-6 space-y-4 max-h-[90vh] overflow-y-auto shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h2 className="text-base font-bold text-sf-on-surface">
                {form.itemId ? 'Chỉnh sửa món ăn' : 'Thêm món mới vào thực đơn'}
              </h2>
              <button
                type="button"
                onClick={() => setModalOpen(false)}
                className="p-1.5 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <form onSubmit={handleSaveItem} className="space-y-3.5">
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Tên món ăn *
                </label>
                <input
                  required
                  value={form.name}
                  onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
                  placeholder="VD: Cơm tấm sườn bì chả"
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                    Giá bán (VNĐ) *
                  </label>
                  <input
                    required
                    type="number"
                    min={1000}
                    step={500}
                    value={form.price}
                    onChange={(e) => setForm((f) => ({ ...f, price: e.target.value }))}
                    placeholder="35000"
                    className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                    Giá gốc (nếu đang giảm)
                  </label>
                  <input
                    type="number"
                    min={0}
                    step={500}
                    value={form.originalPrice}
                    onChange={(e) => setForm((f) => ({ ...f, originalPrice: e.target.value }))}
                    placeholder="45000"
                    className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Nhóm thực đơn
                </label>
                <select
                  value={form.categoryId}
                  onChange={(e) => setForm((f) => ({ ...f, categoryId: e.target.value }))}
                  className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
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
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  Mô tả ngắn
                </label>
                <textarea
                  rows={2}
                  value={form.description}
                  onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
                  placeholder="Thành phần, khẩu phần..."
                  className="w-full px-3.5 py-2 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                />
              </div>

              <div>
                <div className="flex items-center justify-between mb-1.5">
                  <label className="text-xs font-semibold text-sf-on-surface-variant">
                    Hình ảnh món ăn
                  </label>
                  <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold cursor-pointer hover:opacity-90 transition">
                    {uploading ? (
                      <Loader2 className="w-3.5 h-3.5 animate-spin" />
                    ) : (
                      <ImagePlus className="w-3.5 h-3.5" />
                    )}
                    {uploading ? 'Đang tải...' : form.imageUrl ? 'Đổi ảnh từ máy' : 'Tải ảnh từ máy'}
                    <input
                      type="file"
                      accept="image/*"
                      disabled={uploading}
                      onChange={handleUploadItemImage}
                      className="hidden"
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
                      className="absolute -top-2 -right-2 p-1 rounded-full bg-rose-600 text-white shadow hover:opacity-90"
                      title="Gỡ ảnh món"
                    >
                      <X className="w-3.5 h-3.5" />
                    </button>
                  </div>
                ) : (
                  <label className="flex flex-col items-center justify-center gap-1.5 py-5 px-4 rounded-2xl border-2 border-dashed border-sf-outline-variant hover:border-sf-primary bg-sf-surface-variant/30 text-sf-on-surface-variant hover:text-sf-primary cursor-pointer transition">
                    <ImagePlus className="w-5 h-5" />
                    <span className="text-xs font-semibold">Chọn ảnh món ăn từ máy</span>
                    <input
                      type="file"
                      accept="image/*"
                      disabled={uploading}
                      onChange={handleUploadItemImage}
                      className="hidden"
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
                  onClick={() => setModalOpen(false)}
                  className="px-4 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  disabled={saving}
                  className="px-6 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold disabled:opacity-60"
                >
                  {saving ? 'Đang lưu...' : form.itemId ? 'Lưu thay đổi' : 'Thêm món'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

import React, { useEffect, useId, useState } from 'react';
import { Loader2, Plus, Trash2 } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  ConfirmDialog,
  EmptyState,
  LoadingSpinner,
  PageHeader,
  StatusBadge,
  StudentSwitch,
  useToast,
} from '../components/UiPrimitives';
import {
  CategoryDbIcon,
  getCategoryAccentByDbIcon,
} from '../components/student/CategoryDbIcon';
import { DB_CATEGORY_ICON_KEYS } from '../components/student/categoryDbIconData';
import { resolveBannerImageUrl } from '../utils/bannerAssets';

type TabKey = 'banners' | 'categories' | 'universities' | 'tags';

const TABS = [
  { value: 'banners', label: 'Banner trang chủ' },
  { value: 'categories', label: 'Danh mục món' },
  { value: 'universities', label: 'Trường đại học' },
  { value: 'tags', label: 'Nhãn (Tags)' },
];

export const MasterDataPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [tab, setTab] = useState<TabKey>('banners');
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);

  const [showAdd, setShowAdd] = useState(false);
  const [name, setName] = useState('');
  const [extra1, setExtra1] = useState('');
  const [extra2, setExtra2] = useState('');
  const [saving, setSaving] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState<GenericRecord | null>(null);
  const [pendingTab, setPendingTab] = useState<TabKey | null>(null);

  const nameId = useId();
  const extra1Id = useId();
  const extra2Id = useId();

  const hasUnsavedForm = showAdd && Boolean(name.trim() || extra1.trim() || extra2.trim());

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      let data: GenericRecord[] = [];
      if (tab === 'banners') data = await adminApi.getBanners();
      else if (tab === 'categories') data = await adminApi.getCategories();
      else if (tab === 'universities') data = await adminApi.getUniversities();
      else data = await adminApi.getTags();
      setItems(data || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    setShowAdd(false);
    setName('');
    setExtra1('');
    setExtra2('');
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab]);

  const getId = (item: GenericRecord) =>
    String(item.bannerId || item.categoryId || item.universityId || item.tagId || item.id || '');

  const getLabel = (item: GenericRecord) =>
    String(
      item.title || item.name || item.categoryName || item.universityName || item.tagName || '—'
    );

  const getActive = (item: GenericRecord) => Boolean(item.isActive ?? item.active ?? true);

  const handleSelectTab = (nextVal: string) => {
    const nextTab = nextVal as TabKey;
    if (nextTab === tab) return;
    if (hasUnsavedForm) {
      setPendingTab(nextTab);
      return;
    }
    setTab(nextTab);
  };

  const handleToggle = async (item: GenericRecord) => {
    const id = getId(item);
    const next = !getActive(item);
    setBusyId(id);
    try {
      if (tab === 'banners') await adminApi.updateBannerStatus(id, next);
      else if (tab === 'categories') await adminApi.updateCategoryStatus(id, next);
      else if (tab === 'universities') await adminApi.updateUniversityStatus(id, next);
      else await adminApi.updateTagStatus(id, next);
      showSuccess(next ? `Đã bật "${getLabel(item)}".` : `Đã tắt "${getLabel(item)}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    const id = getId(deleteTarget);
    const label = getLabel(deleteTarget);
    setBusyId(id);
    try {
      if (tab === 'banners') await adminApi.deleteBanner(id);
      else if (tab === 'categories') await adminApi.deleteCategory(id);
      else if (tab === 'universities') await adminApi.deleteUniversity(id);
      else await adminApi.deleteTag(id);
      setDeleteTarget(null);
      showSuccess(`Đã xóa "${label}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    setSaving(true);
    try {
      if (tab === 'banners') {
        await adminApi.createBanner({
          title: name.trim(),
          subtitle: extra1.trim(),
          imageUrl: extra2.trim(),
          isActive: true,
        });
      } else if (tab === 'categories') {
        await adminApi.createCategory({
          name: name.trim(),
          icon: extra1.trim(),
          isActive: true,
        });
      } else if (tab === 'universities') {
        await adminApi.createUniversity({
          name: name.trim(),
          shortName: extra1.trim(),
          address: extra2.trim(),
          isActive: true,
        });
      } else {
        await adminApi.createTag({
          name: name.trim(),
          groupType: extra1.trim() || 'GENERAL',
          isActive: true,
        });
      }
      showSuccess(`Đã thêm "${name.trim()}" thành công.`);
      setShowAdd(false);
      setName('');
      setExtra1('');
      setExtra2('');
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản lý dữ liệu hệ thống"
        subtitle="Banner trang chủ, Danh mục món ăn, Trường đại học và Nhãn ẩm thực"
        onRefresh={load}
        extra={
          <button
            type="button"
            aria-expanded={showAdd}
            onClick={() => setShowAdd((v) => !v)}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
          >
            <Plus aria-hidden="true" className="w-4 h-4" /> Thêm mới
          </button>
        }
      />

      <AdminFilterChips
        ariaLabel="Chọn nhóm dữ liệu hệ thống"
        options={TABS}
        selected={tab}
        onSelect={handleSelectTab}
      />

      {showAdd && (
        <AdminCard className="p-5 border-sf-primary/45">
          <form onSubmit={handleCreate} className="grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
            <div>
              <label
                htmlFor={nameId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                {tab === 'banners' ? 'Tiêu đề banner' : 'Tên hiển thị'}{' '}
                <span aria-hidden="true">*</span>
              </label>
              <input
                id={nameId}
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                placeholder="Nhập tên..."
              />
            </div>
            <div>
              <label
                htmlFor={extra1Id}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
              >
                {tab === 'banners'
                  ? 'Phụ đề'
                  : tab === 'categories'
                  ? 'Tên icon / Ký hiệu'
                  : tab === 'universities'
                  ? 'Tên viết tắt (VD: UTC) *'
                  : 'Nhóm nhãn'}
              </label>
              <input
                id={extra1Id}
                required={tab === 'universities'}
                list={tab === 'categories' ? 'sf-db-category-icons' : undefined}
                value={extra1}
                onChange={(e) => setExtra1(e.target.value)}
                className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                placeholder={
                  tab === 'universities'
                    ? 'Bắt buộc (VD: UTC)'
                    : tab === 'categories'
                    ? 'VD: ic_food_rice hoặc https://...'
                    : 'Tùy chọn...'
                }
              />
              {tab === 'categories' && (
                <datalist id="sf-db-category-icons">
                  {DB_CATEGORY_ICON_KEYS.map((key) => (
                    <option key={key} value={key} />
                  ))}
                </datalist>
              )}
            </div>
            {(tab === 'banners' || tab === 'universities') && (
              <div>
                <label
                  htmlFor={extra2Id}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1"
                >
                  {tab === 'banners' ? 'URL ảnh banner *' : 'Địa chỉ trường'}
                </label>
                <input
                  id={extra2Id}
                  type={tab === 'banners' ? 'url' : 'text'}
                  required={tab === 'banners'}
                  value={extra2}
                  onChange={(e) => setExtra2(e.target.value)}
                  className="w-full px-3.5 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                  placeholder={tab === 'banners' ? 'https://... (bắt buộc)' : 'Địa chỉ...'}
                />
              </div>
            )}
            <div className="flex gap-2">
              <button
                type="submit"
                disabled={saving}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
              >
                {saving && <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />}
                {saving ? 'Đang lưu...' : 'Lưu'}
              </button>
              <button
                type="button"
                onClick={() => setShowAdd(false)}
                className="px-3.5 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold hover:opacity-90 transition"
              >
                Hủy
              </button>
            </div>
          </form>
        </AdminCard>
      )}

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Chưa có dữ liệu" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th scope="col" className="py-3.5 px-4">Tên / Tiêu đề</th>
                  <th scope="col" className="py-3.5 px-4">Thông tin thêm</th>
                  <th scope="col" className="py-3.5 px-4">Trạng thái</th>
                  <th scope="col" className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((item, idx) => {
                  const id = getId(item) || String(idx);
                  const active = getActive(item);
                  const label = getLabel(item);
                  const isBusy = busyId === id;
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-3">
                          {(() => {
                            const resolvedBanner =
                              typeof item.imageUrl === 'string'
                                ? resolveBannerImageUrl(item.imageUrl)
                                : { src: '', isBuiltInArtwork: false };
                            return resolvedBanner.src ? (
                              <img
                                src={resolvedBanner.src}
                                alt={`Ảnh banner ${label}`}
                                loading="lazy"
                                className="w-16 h-9 rounded-lg object-cover border border-sf-outline-variant shrink-0 bg-[#141517]"
                              />
                            ) : null;
                          })()}
                          {tab === 'categories' && (
                            <div
                              className={`w-9 h-9 rounded-xl border flex items-center justify-center shrink-0 overflow-hidden ${getCategoryAccentByDbIcon(
                                typeof item.icon === 'string' ? item.icon : undefined,
                                typeof item.iconUrl === 'string' ? item.iconUrl : undefined,
                                label
                              )}`}
                            >
                              <CategoryDbIcon
                                icon={typeof item.icon === 'string' ? item.icon : undefined}
                                iconUrl={typeof item.iconUrl === 'string' ? item.iconUrl : undefined}
                                name={label}
                                className="w-5 h-5"
                              />
                            </div>
                          )}
                          <div>
                            <p className="font-bold text-sf-on-surface">{label}</p>
                            <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                              {id}
                            </p>
                          </div>
                        </div>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant max-w-[300px] truncate">
                        {String(
                          item.subtitle ||
                            item.shortName ||
                            item.address ||
                            item.groupType ||
                            item.icon ||
                            '—'
                        )}
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={active} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-2.5">
                          <StudentSwitch
                            checked={active}
                            disabled={isBusy}
                            ariaLabel={`Bật hoặc tắt hiển thị cho ${label}`}
                            onChange={() => handleToggle(item)}
                          />
                          <button
                            type="button"
                            disabled={isBusy}
                            aria-label={`Xóa ${label}`}
                            title="Xóa mục này"
                            onClick={() => setDeleteTarget(item)}
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 disabled:opacity-50 transition"
                          >
                            {isBusy && deleteTarget && getId(deleteTarget) === id ? (
                              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
                            ) : (
                              <Trash2 aria-hidden="true" className="w-4 h-4" />
                            )}
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </AdminCard>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa dữ liệu hệ thống?"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa "${getLabel(deleteTarget)}"? Hành động này không thể hoàn tác.`
            : ''
        }
        confirmLabel="Xóa"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === getId(deleteTarget))}
        onConfirm={confirmDelete}
        onCancel={() => {
          if (busyId === null) setDeleteTarget(null);
        }}
      />

      <ConfirmDialog
        open={Boolean(pendingTab)}
        title="Bỏ thông tin đang nhập?"
        message="Bạn đang nhập dữ liệu thêm mới chưa lưu. Chuyển tab sẽ xóa nội dung vừa nhập."
        confirmLabel="Chuyển tab"
        cancelLabel="Ở lại"
        onConfirm={() => {
          if (pendingTab) setTab(pendingTab);
          setPendingTab(null);
        }}
        onCancel={() => setPendingTab(null)}
      />
    </div>
  );
};

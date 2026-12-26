import React, { useEffect, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  EmptyState,
  LoadingSpinner,
  PageHeader,
  StatusBadge,
  StudentSwitch,
} from '../components/UiPrimitives';

type TabKey = 'banners' | 'categories' | 'universities' | 'tags';

const TABS = [
  { value: 'banners', label: 'Banner trang chủ' },
  { value: 'categories', label: 'Danh mục món' },
  { value: 'universities', label: 'Trường đại học' },
  { value: 'tags', label: 'Nhãn (Tags)' },
];

export const MasterDataPage: React.FC = () => {
  const [tab, setTab] = useState<TabKey>('banners');
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [showAdd, setShowAdd] = useState(false);
  const [name, setName] = useState('');
  const [extra1, setExtra1] = useState('');
  const [extra2, setExtra2] = useState('');
  const [saving, setSaving] = useState(false);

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

  const handleToggle = async (item: GenericRecord) => {
    const id = getId(item);
    const next = !getActive(item);
    try {
      if (tab === 'banners') await adminApi.updateBannerStatus(id, next);
      else if (tab === 'categories') await adminApi.updateCategoryStatus(id, next);
      else if (tab === 'universities') await adminApi.updateUniversityStatus(id, next);
      else await adminApi.updateTagStatus(id, next);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDelete = async (item: GenericRecord) => {
    const id = getId(item);
    if (!window.confirm(`Xóa "${getLabel(item)}"?`)) return;
    try {
      if (tab === 'banners') await adminApi.deleteBanner(id);
      else if (tab === 'categories') await adminApi.deleteCategory(id);
      else if (tab === 'universities') await adminApi.deleteUniversity(id);
      else await adminApi.deleteTag(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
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
          icon: extra1.trim() || '🍜',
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
      setShowAdd(false);
      setName('');
      setExtra1('');
      setExtra2('');
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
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
            onClick={() => setShowAdd((v) => !v)}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
          >
            <Plus className="w-4 h-4" /> Thêm mới
          </button>
        }
      />

      <AdminFilterChips
        options={TABS}
        selected={tab}
        onSelect={(val) => setTab(val as TabKey)}
      />

      {showAdd && (
        <AdminCard className="p-5 border-sf-primary/45">
          <form onSubmit={handleCreate} className="grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                {tab === 'banners' ? 'Tiêu đề banner' : 'Tên hiển thị'} *
              </label>
              <input
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="w-full px-3.5 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                placeholder="Nhập tên..."
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                {tab === 'banners'
                  ? 'Phụ đề'
                  : tab === 'categories'
                  ? 'Emoji / Icon'
                  : tab === 'universities'
                  ? 'Tên viết tắt (VD: UTC) *'
                  : 'Nhóm nhãn'}
              </label>
              <input
                required={tab === 'universities'}
                value={extra1}
                onChange={(e) => setExtra1(e.target.value)}
                className="w-full px-3.5 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                placeholder={tab === 'universities' ? 'Bắt buộc (VD: UTC)' : 'Tùy chọn...'}
              />
            </div>
            {(tab === 'banners' || tab === 'universities') && (
              <div>
                <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1">
                  {tab === 'banners' ? 'URL ảnh banner *' : 'Địa chỉ trường'}
                </label>
                <input
                  required={tab === 'banners'}
                  value={extra2}
                  onChange={(e) => setExtra2(e.target.value)}
                  className="w-full px-3.5 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                  placeholder={tab === 'banners' ? 'https://... (bắt buộc)' : 'Địa chỉ...'}
                />
              </div>
            )}
            <div className="flex gap-2">
              <button
                type="submit"
                disabled={saving}
                className="px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50"
              >
                {saving ? 'Đang lưu...' : 'Lưu'}
              </button>
              <button
                type="button"
                onClick={() => setShowAdd(false)}
                className="px-3.5 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold"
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
                  <th className="py-3.5 px-4">Tên / Tiêu đề</th>
                  <th className="py-3.5 px-4">Thông tin thêm</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((item, idx) => {
                  const id = getId(item) || String(idx);
                  const active = getActive(item);
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-3">
                          {typeof item.imageUrl === 'string' &&
                            /^https?:\/\//i.test(item.imageUrl) && (
                              <img
                                src={item.imageUrl}
                                alt=""
                                className="w-14 h-9 rounded-lg object-cover border border-sf-outline-variant shrink-0"
                              />
                            )}
                          <div>
                            <p className="font-bold text-sf-on-surface">{getLabel(item)}</p>
                            <p className="text-[11px] text-sf-on-surface-variant">{id}</p>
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
                          <StudentSwitch checked={active} onChange={() => handleToggle(item)} />
                          <button
                            onClick={() => handleDelete(item)}
                            className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10"
                          >
                            <Trash2 className="w-4 h-4" />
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
    </div>
  );
};

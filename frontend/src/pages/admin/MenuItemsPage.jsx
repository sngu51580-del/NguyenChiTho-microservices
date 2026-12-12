import { useEffect, useState } from 'react';
import { menuItemService } from '../../services/menuItemService';
import { categoryService } from '../../services/categoryService';
import { formatCurrency, parseApiError } from '../../services/api';

const EMPTY_FORM = {
  name: '',
  description: '',
  price: '',
  imageUrl: '',
  available: true,
  stockQuantity: 50,
  categoryId: '',
};

export default function MenuItemsPage() {
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [filterCat, setFilterCat] = useState('');
  const [loading, setLoading] = useState(true);
  const [pageError, setPageError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [saving, setSaving] = useState(false);

  const loadData = () => {
    setLoading(true);
    setPageError('');
    Promise.all([menuItemService.getAll(filterCat || undefined), categoryService.getAll()])
      .then(([m, c]) => {
        setItems(m);
        setCategories(c);
      })
      .catch((err) => setPageError(parseApiError(err).message))
      .finally(() => setLoading(false));
  };

  useEffect(loadData, [filterCat]);

  const openCreate = () => {
    setEditingId(null);
    setForm({ ...EMPTY_FORM, categoryId: categories[0]?.id ? String(categories[0].id) : '' });
    setFormError('');
    setFieldErrors({});
    setModalOpen(true);
  };

  const openEdit = (item) => {
    setEditingId(item.id);
    setForm({
      name: item.name || '',
      description: item.description || '',
      price: item.price ?? '',
      imageUrl: item.imageUrl || '',
      available: item.available !== false,
      stockQuantity: item.stockQuantity ?? 50,
      categoryId: item.categoryId ? String(item.categoryId) : '',
    });
    setFormError('');
    setFieldErrors({});
    setModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setFormError('');
    setFieldErrors({});
    const payload = {
      name: form.name,
      description: form.description,
      price: form.price === '' ? null : Number(form.price),
      imageUrl: form.imageUrl || null,
      available: form.available,
      stockQuantity: form.stockQuantity === '' ? 50 : Number(form.stockQuantity),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
    };
    try {
      if (editingId) {
        await menuItemService.update(editingId, payload);
      } else {
        await menuItemService.create(payload);
      }
      setModalOpen(false);
      loadData();
    } catch (err) {
      const parsed = parseApiError(err);
      setFormError(parsed.message);
      setFieldErrors(parsed.errors);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (item) => {
    if (!window.confirm(`Xóa món "${item.name}"?`)) return;
    setPageError('');
    try {
      await menuItemService.delete(item.id);
      loadData();
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Thực đơn</h1>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <select
            className="form-control"
            style={{ width: 200 }}
            value={filterCat}
            onChange={(e) => setFilterCat(e.target.value)}
          >
            <option value="">Tất cả danh mục</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            + Thêm món
          </button>
        </div>
      </div>

      {pageError && <div className="alert alert-error">{pageError}</div>}

      <div className="card">
        {loading ? (
          <p>Đang tải...</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Tên món</th>
                  <th>Danh mục</th>
                  <th>Đơn giá</th>
                  <th>Tồn / Đã bán</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {items.map((it) => (
                  <tr key={it.id}>
                    <td>{it.id}</td>
                    <td>
                      <strong>{it.name}</strong>
                      {it.description && (
                        <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>{it.description}</div>
                      )}
                    </td>
                    <td>{it.categoryName || '—'}</td>
                    <td className="price">{formatCurrency(it.price)}</td>
                    <td>
                      <strong>{it.stockQuantity ?? 50}</strong> / {it.soldCount ?? 0}
                    </td>
                    <td>
                      {it.available ? (
                        <span className="badge badge-success">Còn món</span>
                      ) : (
                        <span className="badge badge-danger">Tạm hết</span>
                      )}
                    </td>
                    <td style={{ display: 'flex', gap: 6 }}>
                      <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(it)}>
                        Sửa
                      </button>
                      <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(it)}>
                        Xóa
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {modalOpen && (
        <div className="modal-backdrop" onClick={() => setModalOpen(false)}>
          <div className="modal-box" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginBottom: 14 }}>
              {editingId ? 'Cập nhật món' : 'Thêm món mới'}
            </h2>
            {formError && <div className="alert alert-error">{formError}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Tên món *</label>
                <input
                  type="text"
                  className="form-control"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                />
                {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
              </div>

              <div className="form-group">
                <label>Danh mục *</label>
                <select
                  className="form-control"
                  value={form.categoryId}
                  onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
                >
                  <option value="">-- Chọn danh mục --</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
                {fieldErrors.categoryId && <span className="field-error">{fieldErrors.categoryId}</span>}
              </div>

              <div className="form-group">
                <label>Đơn giá (VNĐ) *</label>
                <input
                  type="number"
                  className="form-control"
                  value={form.price}
                  onChange={(e) => setForm({ ...form, price: e.target.value })}
                />
                {fieldErrors.price && <span className="field-error">{fieldErrors.price}</span>}
              </div>

              <div className="form-group">
                <label>Số lượng tồn (suất)</label>
                <input
                  type="number"
                  min="0"
                  className="form-control"
                  value={form.stockQuantity}
                  onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })}
                />
                {fieldErrors.stockQuantity && (
                  <span className="field-error">{fieldErrors.stockQuantity}</span>
                )}
              </div>

              <div className="form-group">
                <label>Link ảnh (URL)</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="https://..."
                  value={form.imageUrl}
                  onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                />
                {fieldErrors.imageUrl && <span className="field-error">{fieldErrors.imageUrl}</span>}
              </div>

              <div className="form-group">
                <label>Mô tả</label>
                <textarea
                  className="form-control"
                  rows={2}
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                />
                {fieldErrors.description && <span className="field-error">{fieldErrors.description}</span>}
              </div>

              <div className="form-group" style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
                <input
                  id="item-available"
                  type="checkbox"
                  checked={form.available}
                  onChange={(e) => setForm({ ...form, available: e.target.checked })}
                />
                <label htmlFor="item-available" style={{ margin: 0 }}>Còn món (đang bán)</label>
              </div>

              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
                  Hủy
                </button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Đang lưu...' : 'Lưu'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

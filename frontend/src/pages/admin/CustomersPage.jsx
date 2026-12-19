import { useEffect, useState } from 'react';
import { customerService } from '../../services/customerService';
import { parseApiError } from '../../services/api';

const EMPTY_FORM = { fullName: '', phone: '', email: '' };

const TIER_BADGE = {
  BRONZE: { label: 'Đồng (BRONZE)', cls: 'badge-warning' },
  SILVER: { label: 'Bạc (SILVER)', cls: 'badge-info' },
  GOLD: { label: 'Vàng (GOLD)', cls: 'badge-success' },
  VIP: { label: 'VIP', cls: 'badge-danger' },
};

export default function CustomersPage() {
  const [customers, setCustomers] = useState([]);
  const [keyword, setKeyword] = useState('');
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
    customerService
      .getAll(keyword.trim() || undefined)
      .then(setCustomers)
      .catch((err) => setPageError(parseApiError(err).message))
      .finally(() => setLoading(false));
  };

  useEffect(loadData, [keyword]);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setFormError('');
    setFieldErrors({});
    setModalOpen(true);
  };

  const openEdit = (c) => {
    setEditingId(c.id);
    setForm({
      fullName: c.fullName || '',
      phone: c.phone || '',
      email: c.email || '',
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
    try {
      if (editingId) {
        await customerService.update(editingId, form);
      } else {
        await customerService.create(form);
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

  const handleDelete = async (c) => {
    if (!window.confirm(`Xóa khách hàng "${c.fullName}"?`)) return;
    setPageError('');
    try {
      await customerService.delete(c.id);
      loadData();
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Khách hàng &amp; Tích điểm</h1>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <input
            type="text"
            className="form-control"
            style={{ width: 220 }}
            placeholder="Tìm theo tên hoặc SĐT..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            + Thêm khách hàng
          </button>
        </div>
      </div>

      {pageError && <div className="alert alert-error">{pageError}</div>}

      <div className="card">
        {loading ? (
          <p>Đang tải...</p>
        ) : customers.length === 0 ? (
          <p style={{ color: 'var(--muted)' }}>Chưa có khách hàng thành viên nào.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Họ tên</th>
                  <th>Số điện thoại</th>
                  <th>Email</th>
                  <th>Điểm tích lũy</th>
                  <th>Hạng</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {customers.map((c) => {
                  const tb = TIER_BADGE[c.tier] || { label: c.tier, cls: 'badge-info' };
                  return (
                    <tr key={c.id}>
                      <td>{c.id}</td>
                      <td><strong>{c.fullName}</strong></td>
                      <td>{c.phone}</td>
                      <td>{c.email || '—'}</td>
                      <td><strong>{c.points ?? 0}</strong> điểm</td>
                      <td><span className={`badge ${tb.cls}`}>{tb.label}</span></td>
                      <td style={{ display: 'flex', gap: 6 }}>
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(c)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(c)}>
                          Xóa
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {modalOpen && (
        <div className="modal-backdrop" onClick={() => setModalOpen(false)}>
          <div className="modal-box" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginBottom: 14 }}>
              {editingId ? 'Cập nhật khách hàng' : 'Thêm khách hàng thành viên'}
            </h2>
            {formError && <div className="alert alert-error">{formError}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Họ và tên *</label>
                <input
                  type="text"
                  className="form-control"
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                />
                {fieldErrors.fullName && <span className="field-error">{fieldErrors.fullName}</span>}
              </div>

              <div className="form-group">
                <label>Số điện thoại *</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="VD: 0901234567"
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                />
                {fieldErrors.phone && <span className="field-error">{fieldErrors.phone}</span>}
              </div>

              <div className="form-group">
                <label>Email</label>
                <input
                  type="email"
                  className="form-control"
                  placeholder="khachhang@gmail.com"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
                {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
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

import { useEffect, useState } from 'react';
import { tableService } from '../../services/tableService';
import { parseApiError } from '../../services/api';

const EMPTY_FORM = { tableNumber: '', capacity: 4, status: 'AVAILABLE' };

const STATUS_BADGE = {
  AVAILABLE: { label: 'Trống', cls: 'badge-success' },
  OCCUPIED: { label: 'Đang có khách', cls: 'badge-warning' },
  RESERVED: { label: 'Đã đặt trước', cls: 'badge-info' },
};

export default function TablesPage() {
  const [tables, setTables] = useState([]);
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
    tableService
      .getAll()
      .then(setTables)
      .catch((err) => setPageError(parseApiError(err).message))
      .finally(() => setLoading(false));
  };

  useEffect(loadData, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setFormError('');
    setFieldErrors({});
    setModalOpen(true);
  };

  const openEdit = (t) => {
    setEditingId(t.id);
    setForm({
      tableNumber: t.tableNumber || '',
      capacity: t.capacity ?? 4,
      status: t.status || 'AVAILABLE',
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
      tableNumber: form.tableNumber,
      capacity: form.capacity === '' ? null : Number(form.capacity),
      status: form.status,
    };
    try {
      if (editingId) {
        await tableService.update(editingId, payload);
      } else {
        await tableService.create(payload);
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

  const handleDelete = async (t) => {
    if (!window.confirm(`Xóa bàn "${t.tableNumber}"?`)) return;
    setPageError('');
    try {
      await tableService.delete(t.id);
      loadData();
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Bàn</h1>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          + Thêm bàn
        </button>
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
                  <th>Tên / Số bàn</th>
                  <th>Sức chứa</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {tables.map((t) => {
                  const st = STATUS_BADGE[t.status] || { label: t.status, cls: 'badge-info' };
                  return (
                    <tr key={t.id}>
                      <td>{t.id}</td>
                      <td><strong>{t.tableNumber}</strong></td>
                      <td>{t.capacity} người</td>
                      <td><span className={`badge ${st.cls}`}>{st.label}</span></td>
                      <td style={{ display: 'flex', gap: 6 }}>
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(t)}>
                          Sửa
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDelete(t)}>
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
              {editingId ? 'Cập nhật bàn' : 'Thêm bàn mới'}
            </h2>
            {formError && <div className="alert alert-error">{formError}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Tên / Số bàn *</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="VD: Bàn 09"
                  value={form.tableNumber}
                  onChange={(e) => setForm({ ...form, tableNumber: e.target.value })}
                />
                {fieldErrors.tableNumber && (
                  <span className="field-error">{fieldErrors.tableNumber}</span>
                )}
              </div>

              <div className="form-group">
                <label>Sức chứa (số chỗ) *</label>
                <input
                  type="number"
                  className="form-control"
                  value={form.capacity}
                  onChange={(e) => setForm({ ...form, capacity: e.target.value })}
                />
                {fieldErrors.capacity && (
                  <span className="field-error">{fieldErrors.capacity}</span>
                )}
              </div>

              <div className="form-group">
                <label>Trạng thái</label>
                <select
                  className="form-control"
                  value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value })}
                >
                  <option value="AVAILABLE">AVAILABLE (Trống)</option>
                  <option value="OCCUPIED">OCCUPIED (Đang có khách)</option>
                  <option value="RESERVED">RESERVED (Đã đặt trước)</option>
                </select>
                {fieldErrors.status && <span className="field-error">{fieldErrors.status}</span>}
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

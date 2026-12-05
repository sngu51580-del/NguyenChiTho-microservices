import { formatCurrency } from '../services/api';

export default function Cart({
  items,
  tables,
  tableId,
  setTableId,
  customerName,
  setCustomerName,
  note,
  setNote,
  onChangeQty,
  onChangeItemNote,
  onRemove,
  onSubmit,
  submitting,
  error,
}) {
  const total = items.reduce((sum, it) => sum + Number(it.price) * it.quantity, 0);

  return (
    <div className="card" style={{ position: 'sticky', top: 82 }}>
      <h3 style={{ marginBottom: 12 }}>Phiếu gọi món ({items.reduce((s, i) => s + i.quantity, 0)})</h3>

      {error && <div className="alert alert-error">{error}</div>}

      {items.length === 0 ? (
        <p style={{ color: 'var(--muted)', padding: '16px 0' }}>
          Chưa có món nào được chọn. Hãy bấm <strong>+ Chọn món</strong> bên danh sách thực đơn.
        </p>
      ) : (
        <>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12, marginBottom: 16 }}>
            {items.map((it) => (
              <div
                key={it.id}
                style={{
                  borderBottom: '1px solid var(--border)',
                  paddingBottom: 10,
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 6,
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                  <strong>{it.name}</strong>
                  <span className="price">{formatCurrency(Number(it.price) * it.quantity)}</span>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={() => onChangeQty(it.id, it.quantity - 1)}
                    >
                      -
                    </button>
                    <span style={{ minWidth: 24, textAlign: 'center', fontWeight: 600 }}>{it.quantity}</span>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={() => onChangeQty(it.id, it.quantity + 1)}
                    >
                      +
                    </button>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm"
                    style={{ color: 'var(--danger)', background: 'transparent' }}
                    onClick={() => onRemove(it.id)}
                  >
                    Xóa
                  </button>
                </div>
                <input
                  type="text"
                  className="form-control"
                  style={{ padding: '6px 10px', fontSize: '0.85rem' }}
                  placeholder="Ghi chú món (VD: 50% đường, ít đá...)"
                  value={it.note || ''}
                  onChange={(e) => onChangeItemNote(it.id, e.target.value)}
                />
              </div>
            ))}
          </div>

          <div className="form-group">
            <label>Chọn bàn</label>
            <select
              className="form-control"
              value={tableId}
              onChange={(e) => setTableId(e.target.value)}
            >
              <option value="">Mang đi (Take away)</option>
              {tables.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.tableNumber} ({t.capacity} chỗ) — {t.status === 'AVAILABLE' ? 'Trống' : t.status === 'OCCUPIED' ? 'Đang có khách' : 'Đã đặt'}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label>Tên khách hàng</label>
            <input
              type="text"
              className="form-control"
              placeholder="Nhập tên khách hàng (không bắt buộc)"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
            />
          </div>

          <div className="form-group">
            <label>Ghi chú đơn hàng</label>
            <textarea
              className="form-control"
              rows={2}
              placeholder="Ghi chú chung cho quán..."
              value={note}
              onChange={(e) => setNote(e.target.value)}
            />
          </div>

          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              fontSize: '1.1rem',
              fontWeight: 700,
              padding: '12px 0',
              borderTop: '1px solid var(--border)',
            }}
          >
            <span>Tổng cộng:</span>
            <span className="price" style={{ fontSize: '1.2rem' }}>{formatCurrency(total)}</span>
          </div>

          <button
            type="button"
            className="btn btn-primary"
            style={{ width: '100%' }}
            disabled={submitting}
            onClick={onSubmit}
          >
            {submitting ? 'Đang gửi phiếu gọi món...' : 'Đặt món ngay'}
          </button>
        </>
      )}
    </div>
  );
}

import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { paymentService } from '../../services/paymentService';
import { orderService } from '../../services/orderService';
import { customerService } from '../../services/customerService';
import { formatCurrency, parseApiError } from '../../services/api';

const METHOD_LABELS = {
  CASH: 'Tiền mặt',
  BANK_TRANSFER: 'Chuyển khoản',
  E_WALLET: 'Ví điện tử',
};

const EMPTY_FORM = {
  orderId: '',
  customerId: '',
  paymentMethod: 'CASH',
  note: '',
};

export default function PaymentsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [payments, setPayments] = useState([]);
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [filterMethod, setFilterMethod] = useState('');
  const [loading, setLoading] = useState(true);
  const [pageError, setPageError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [saving, setSaving] = useState(false);

  const loadData = () => {
    setLoading(true);
    setPageError('');
    Promise.all([
      paymentService.getAll(filterMethod || undefined),
      orderService.getAll(),
      customerService.getAll().catch(() => []),
    ])
      .then(([p, o, c]) => {
        setPayments(p);
        setOrders(o);
        setCustomers(c);
      })
      .catch((err) => setPageError(parseApiError(err).message))
      .finally(() => setLoading(false));
  };

  useEffect(loadData, [filterMethod]);

  // Nếu bấm "Thanh toán" từ trang OrdersPage (?orderId=...) thì mở sẵn modal
  useEffect(() => {
    const qOrderId = searchParams.get('orderId');
    if (qOrderId) {
      setForm({ ...EMPTY_FORM, orderId: qOrderId });
      setFormError('');
      setFieldErrors({});
      setModalOpen(true);
      setSearchParams({});
    }
  }, [searchParams, setSearchParams]);

  const unpaidOrders = orders.filter(
    (o) => o.status === 'PENDING' || o.status === 'CONFIRMED'
  );

  const openCreate = () => {
    setForm({
      ...EMPTY_FORM,
      orderId: unpaidOrders[0]?.id ? String(unpaidOrders[0].id) : '',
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
    setSuccessMsg('');
    const payload = {
      orderId: form.orderId ? Number(form.orderId) : null,
      customerId: form.customerId ? Number(form.customerId) : null,
      paymentMethod: form.paymentMethod,
      note: form.note || null,
    };
    try {
      const created = await paymentService.create(payload);
      setModalOpen(false);
      setSuccessMsg(
        `Đã thanh toán thành công hóa đơn #${created.id} cho đơn #${created.orderId} (${formatCurrency(created.amount)}). Đơn hàng sẽ tự động chuyển sang Hoàn thành và cộng điểm thành viên!`
      );
      loadData();
    } catch (err) {
      const parsed = parseApiError(err);
      setFormError(parsed.message);
      setFieldErrors(parsed.errors);
    } finally {
      setSaving(false);
    }
  };

  const handleRefund = async (p) => {
    if (!window.confirm(`Xác nhận hoàn tiền hóa đơn #${p.id} (${formatCurrency(p.amount)})?`)) return;
    setPageError('');
    try {
      await paymentService.refund(p.id);
      loadData();
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  const totalPaid = payments
    .filter((p) => p.status === 'PAID')
    .reduce((sum, p) => sum + Number(p.amount || 0), 0);

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Thanh toán &amp; Hóa đơn</h1>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <select
            className="form-control"
            style={{ width: 180 }}
            value={filterMethod}
            onChange={(e) => setFilterMethod(e.target.value)}
          >
            <option value="">Tất cả phương thức</option>
            <option value="CASH">Tiền mặt</option>
            <option value="BANK_TRANSFER">Chuyển khoản</option>
            <option value="E_WALLET">Ví điện tử</option>
          </select>
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            + Lập hóa đơn thanh toán
          </button>
        </div>
      </div>

      {pageError && <div className="alert alert-error">{pageError}</div>}
      {successMsg && <div className="alert alert-success">{successMsg}</div>}

      <div className="stats-grid" style={{ marginBottom: 18 }}>
        <div className="stat-card">
          <div className="stat-label">Tổng số hóa đơn</div>
          <div className="stat-value">{payments.length}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Tổng tiền đã thu</div>
          <div className="stat-value" style={{ fontSize: '1.35rem' }}>{formatCurrency(totalPaid)}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Đơn đang chờ thanh toán</div>
          <div className="stat-value">{unpaidOrders.length}</div>
        </div>
      </div>

      <div className="card">
        {loading ? (
          <p>Đang tải...</p>
        ) : payments.length === 0 ? (
          <p style={{ color: 'var(--muted)' }}>Chưa có hóa đơn thanh toán nào.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã HĐ</th>
                  <th>Mã đơn</th>
                  <th>Khách hàng</th>
                  <th>Số tiền</th>
                  <th>Phương thức</th>
                  <th>Thời gian</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((p) => (
                  <tr key={p.id}>
                    <td><strong>#{p.id}</strong></td>
                    <td>Đơn #{p.orderId}</td>
                    <td>{p.customerName || 'Khách lẻ'}</td>
                    <td className="price">{formatCurrency(p.amount)}</td>
                    <td>{METHOD_LABELS[p.paymentMethod] || p.paymentMethod}</td>
                    <td>{p.paidAt ? new Date(p.paidAt).toLocaleString('vi-VN') : '—'}</td>
                    <td>
                      {p.status === 'PAID' ? (
                        <span className="badge badge-success">Đã thanh toán</span>
                      ) : (
                        <span className="badge badge-danger">Đã hoàn tiền</span>
                      )}
                    </td>
                    <td>
                      {p.status === 'PAID' && (
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleRefund(p)}
                        >
                          Hoàn tiền
                        </button>
                      )}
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
            <h2 style={{ marginBottom: 14 }}>Lập hóa đơn thanh toán</h2>
            {formError && <div className="alert alert-error">{formError}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Chọn phiếu gọi món cần thanh toán *</label>
                <select
                  className="form-control"
                  value={form.orderId}
                  onChange={(e) => setForm({ ...form, orderId: e.target.value })}
                >
                  <option value="">-- Chọn đơn hàng --</option>
                  {unpaidOrders.map((o) => (
                    <option key={o.id} value={o.id}>
                      Đơn #{o.id} — {o.tableNumber || 'Mang đi'} — {formatCurrency(o.totalAmount)}
                    </option>
                  ))}
                </select>
                {fieldErrors.orderId && <span className="field-error">{fieldErrors.orderId}</span>}
              </div>

              <div className="form-group">
                <label>Khách hàng thành viên (để tích điểm tự động)</label>
                <select
                  className="form-control"
                  value={form.customerId}
                  onChange={(e) => setForm({ ...form, customerId: e.target.value })}
                >
                  <option value="">Khách lẻ (không tích điểm)</option>
                  {customers.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.fullName} ({c.phone}) — {c.points} điểm [{c.tier}]
                    </option>
                  ))}
                </select>
                {fieldErrors.customerId && <span className="field-error">{fieldErrors.customerId}</span>}
              </div>

              <div className="form-group">
                <label>Phương thức thanh toán *</label>
                <select
                  className="form-control"
                  value={form.paymentMethod}
                  onChange={(e) => setForm({ ...form, paymentMethod: e.target.value })}
                >
                  <option value="CASH">Tiền mặt</option>
                  <option value="BANK_TRANSFER">Chuyển khoản ngân hàng</option>
                  <option value="E_WALLET">Ví điện tử (MoMo / ZaloPay)</option>
                </select>
                {fieldErrors.paymentMethod && (
                  <span className="field-error">{fieldErrors.paymentMethod}</span>
                )}
              </div>

              <div className="form-group">
                <label>Ghi chú</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="VD: Khách chuyển khoản Vietcombank"
                  value={form.note}
                  onChange={(e) => setForm({ ...form, note: e.target.value })}
                />
              </div>

              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
                  Hủy
                </button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Đang thanh toán...' : 'Xác nhận thanh toán'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

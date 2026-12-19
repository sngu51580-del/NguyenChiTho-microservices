import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { orderService } from '../../services/orderService';
import { formatCurrency, parseApiError } from '../../services/api';

const STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Chờ xác nhận' },
  { value: 'CONFIRMED', label: 'Đã xác nhận' },
  { value: 'COMPLETED', label: 'Hoàn thành' },
  { value: 'CANCELLED', label: 'Đã hủy' },
];

const STATUS_LABEL = Object.fromEntries(STATUS_OPTIONS.map((o) => [o.value, o.label]));

const STATUS_STYLE = {
  PENDING: 'badge-warning',
  CONFIRMED: 'badge-info',
  COMPLETED: 'badge-success',
  CANCELLED: 'badge-danger',
};

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pageError, setPageError] = useState('');
  const [selectedOrder, setSelectedOrder] = useState(null);

  const loadData = () => {
    setLoading(true);
    setPageError('');
    orderService
      .getAll()
      .then(setOrders)
      .catch((err) => setPageError(parseApiError(err).message))
      .finally(() => setLoading(false));
  };

  useEffect(loadData, []);

  const handleStatusChange = async (orderId, newStatus) => {
    setPageError('');
    try {
      const updated = await orderService.updateStatus(orderId, newStatus);
      setOrders((prev) => prev.map((o) => (o.id === orderId ? updated : o)));
      if (selectedOrder?.id === orderId) setSelectedOrder(updated);
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  const handleDelete = async (order) => {
    if (!window.confirm(`Xóa phiếu gọi món #${order.id}?`)) return;
    setPageError('');
    try {
      await orderService.delete(order.id);
      if (selectedOrder?.id === order.id) setSelectedOrder(null);
      loadData();
    } catch (err) {
      setPageError(parseApiError(err).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Quản lý Phiếu gọi món</h1>
        <button type="button" className="btn btn-secondary btn-sm" onClick={loadData}>
          ↻ Làm mới
        </button>
      </div>

      {pageError && <div className="alert alert-error">{pageError}</div>}

      <div className="card">
        {loading ? (
          <p>Đang tải...</p>
        ) : orders.length === 0 ? (
          <p style={{ color: 'var(--muted)' }}>Chưa có phiếu gọi món nào.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã</th>
                  <th>Thời gian</th>
                  <th>Bàn</th>
                  <th>Khách hàng</th>
                  <th>Số món</th>
                  <th>Tổng tiền</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((o) => (
                  <tr key={o.id}>
                    <td><strong>#{o.id}</strong></td>
                    <td>{o.orderTime ? new Date(o.orderTime).toLocaleString('vi-VN') : '—'}</td>
                    <td>{o.tableNumber || 'Mang đi'}</td>
                    <td>{o.customerName || 'Khách lẻ'}</td>
                    <td>{o.items?.length ?? 0}</td>
                    <td className="price">{formatCurrency(o.totalAmount)}</td>
                    <td>
                      <select
                        className="form-control"
                        style={{ padding: '4px 8px', width: 150 }}
                        value={o.status}
                        onChange={(e) => handleStatusChange(o.id, e.target.value)}
                      >
                        {STATUS_OPTIONS.map((st) => (
                          <option key={st.value} value={st.value}>{st.label}</option>
                        ))}
                      </select>
                    </td>
                    <td style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                      {(o.status === 'PENDING' || o.status === 'CONFIRMED') && (
                        <Link
                          to={`/admin/payments?orderId=${o.id}`}
                          className="btn btn-primary btn-sm"
                        >
                          Thanh toán
                        </Link>
                      )}
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => setSelectedOrder(o)}
                      >
                        Chi tiết
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        disabled={o.status === 'COMPLETED'}
                        title={o.status === 'COMPLETED' ? 'Không thể xóa đơn đã hoàn thành' : 'Xóa đơn'}
                        onClick={() => handleDelete(o)}
                      >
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

      {selectedOrder && (
        <div className="modal-backdrop" onClick={() => setSelectedOrder(null)}>
          <div className="modal-box" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
              <h2>Chi tiết phiếu #{selectedOrder.id}</h2>
              <span className={`badge ${STATUS_STYLE[selectedOrder.status] || 'badge-info'}`}>
                {STATUS_LABEL[selectedOrder.status] || selectedOrder.status}
              </span>
            </div>
            <p><strong>Bàn:</strong> {selectedOrder.tableNumber || 'Mang đi'}</p>
            <p><strong>Khách hàng:</strong> {selectedOrder.customerName || 'Khách lẻ'}</p>
            {selectedOrder.note && <p><strong>Ghi chú:</strong> {selectedOrder.note}</p>}

            <div className="table-wrap" style={{ marginTop: 14 }}>
              <table>
                <thead>
                  <tr>
                    <th>Món</th>
                    <th>SL</th>
                    <th>Đơn giá</th>
                    <th>Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  {selectedOrder.items?.map((it) => (
                    <tr key={it.id}>
                      <td>
                        <div>{it.menuItemName}</div>
                        {it.note && <small style={{ color: 'var(--muted)' }}>{it.note}</small>}
                      </td>
                      <td>{it.quantity}</td>
                      <td>{formatCurrency(it.unitPrice)}</td>
                      <td><strong>{formatCurrency(it.subTotal)}</strong></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                marginTop: 14,
                fontWeight: 700,
                fontSize: '1.1rem',
              }}
            >
              <span>Tổng cộng:</span>
              <span className="price">{formatCurrency(selectedOrder.totalAmount)}</span>
            </div>

            <div className="modal-actions">
              <button type="button" className="btn btn-primary" onClick={() => setSelectedOrder(null)}>
                Đóng
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

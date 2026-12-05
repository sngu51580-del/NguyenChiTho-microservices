import { Link, useLocation } from 'react-router-dom';
import { formatCurrency } from '../../services/api';

const ORDER_STATUS_LABEL = {
  PENDING: 'Chờ xác nhận',
  CONFIRMED: 'Đã xác nhận',
  COMPLETED: 'Hoàn thành',
  CANCELLED: 'Đã hủy',
};

export default function OrderSuccessPage() {
  const { state } = useLocation();
  const order = state?.order;

  return (
    <div style={{ maxWidth: 640, margin: '36px auto' }}>
      <div className="card" style={{ textAlign: 'center', padding: 32 }}>
        <div style={{ fontSize: '3rem', marginBottom: 8 }}>✅</div>
        <h1 style={{ color: 'var(--success)', marginBottom: 8 }}>Đặt món thành công!</h1>
        <p style={{ color: 'var(--muted)', marginBottom: 20 }}>
          Phiếu gọi món của bạn đã được chuyển tới quầy pha chế.
        </p>

        {order && (
          <div style={{ textAlign: 'left', marginTop: 16 }}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 8, marginBottom: 16 }}>
              <div><strong>Mã phiếu:</strong> #{order.id}</div>
              <div><strong>Bàn:</strong> {order.tableNumber || 'Mang đi'}</div>
              <div><strong>Khách hàng:</strong> {order.customerName || 'Khách lẻ'}</div>
              <div>
                <strong>Trạng thái:</strong>{' '}
                <span className="badge badge-warning">
                  {ORDER_STATUS_LABEL[order.status] || order.status}
                </span>
              </div>
            </div>

            {order.note && (
              <p style={{ marginBottom: 12 }}>
                <strong>Ghi chú:</strong> {order.note}
              </p>
            )}

            <div className="table-wrap">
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
                  {order.items?.map((it) => (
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
                fontSize: '1.15rem',
                fontWeight: 700,
              }}
            >
              <span>Tổng thanh toán:</span>
              <span className="price">{formatCurrency(order.totalAmount)}</span>
            </div>
          </div>
        )}

        <div style={{ display: 'flex', justifyContent: 'center', gap: 12, marginTop: 24 }}>
          <Link to="/menu" className="btn btn-primary">
            Đặt thêm món
          </Link>
          <Link to="/admin/orders" className="btn btn-secondary">
            Xem trong Admin
          </Link>
        </div>
      </div>
    </div>
  );
}

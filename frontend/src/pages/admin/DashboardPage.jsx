import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { categoryService } from '../../services/categoryService';
import { menuItemService } from '../../services/menuItemService';
import { tableService } from '../../services/tableService';
import { orderService } from '../../services/orderService';
import { formatCurrency, parseApiError } from '../../services/api';

const ORDER_STATUS = {
  PENDING: { label: 'Chờ xác nhận', cls: 'badge-warning' },
  CONFIRMED: { label: 'Đã xác nhận', cls: 'badge-info' },
  COMPLETED: { label: 'Hoàn thành', cls: 'badge-success' },
  CANCELLED: { label: 'Đã hủy', cls: 'badge-danger' },
};

export default function DashboardPage() {
  const [stats, setStats] = useState({
    categories: 0,
    menuItems: 0,
    tables: 0,
    orders: 0,
    revenue: 0,
    recentOrders: [],
  });
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      categoryService.getAll(),
      menuItemService.getAll(),
      tableService.getAll(),
      orderService.getAll(),
    ])
      .then(([cats, items, tbls, orders]) => {
        const revenue = orders
          .filter((o) => o.status !== 'CANCELLED')
          .reduce((sum, o) => sum + Number(o.totalAmount || 0), 0);
        setStats({
          categories: cats.length,
          menuItems: items.length,
          tables: tbls.length,
          orders: orders.length,
          revenue,
          recentOrders: orders.slice(0, 6),
        });
      })
      .catch((err) => setError(parseApiError(err).message));
  }, []);

  return (
    <div>
      <div className="page-header">
        <h1>Tổng quan hệ thống</h1>
        <Link to="/menu" className="btn btn-primary btn-sm">
          + Tạo phiếu gọi món mới
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Danh mục món</div>
          <div className="stat-value">{stats.categories}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Món trong thực đơn</div>
          <div className="stat-value">{stats.menuItems}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Tổng số bàn</div>
          <div className="stat-value">{stats.tables}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Phiếu gọi món</div>
          <div className="stat-value">{stats.orders}</div>
        </div>
        <div className="stat-card">
          <div className="stat-label">Doanh thu (trừ đơn hủy)</div>
          <div className="stat-value" style={{ fontSize: '1.35rem' }}>
            {formatCurrency(stats.revenue)}
          </div>
        </div>
      </div>

      <div className="card">
        <div className="page-header" style={{ marginBottom: 12 }}>
          <h3>Phiếu gọi món gần đây</h3>
          <Link to="/admin/orders" className="btn btn-secondary btn-sm">
            Quản lý tất cả →
          </Link>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Mã</th>
                <th>Bàn</th>
                <th>Khách hàng</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {stats.recentOrders.length === 0 ? (
                <tr>
                  <td colSpan={5} style={{ textAlign: 'center', color: 'var(--muted)' }}>
                    Chưa có phiếu gọi món nào.
                  </td>
                </tr>
              ) : (
                stats.recentOrders.map((o) => (
                  <tr key={o.id}>
                    <td>#{o.id}</td>
                    <td>{o.tableNumber || 'Mang đi'}</td>
                    <td>{o.customerName || 'Khách lẻ'}</td>
                    <td><strong>{formatCurrency(o.totalAmount)}</strong></td>
                    <td>
                      <span className={`badge ${ORDER_STATUS[o.status]?.cls || 'badge-info'}`}>
                        {ORDER_STATUS[o.status]?.label || o.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

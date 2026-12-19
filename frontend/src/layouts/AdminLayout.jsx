import { useState } from 'react';
import { NavLink, Outlet, Link } from 'react-router-dom';
import { getCurrentUser, MOCK_USERS, setMockUser } from '../services/authService';

export default function AdminLayout() {
  const [user, setUser] = useState(getCurrentUser);

  const handleSwitchUser = (e) => {
    setUser(setMockUser(e.target.value));
  };

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">☕ Admin Quán Nước</div>

        <div
          style={{
            background: 'rgba(255,255,255,0.08)',
            borderRadius: 8,
            padding: '8px 10px',
            marginBottom: 10,
            fontSize: '0.82rem',
          }}
        >
          <div style={{ color: '#d8ccc2', marginBottom: 4 }}>
            Tài khoản giả lập (<strong>{user.role}</strong>):
          </div>
          <select
            value={user.username}
            onChange={handleSwitchUser}
            style={{
              width: '100%',
              padding: '4px 6px',
              borderRadius: 6,
              border: 'none',
              fontSize: '0.82rem',
            }}
          >
            {MOCK_USERS.map((u) => (
              <option key={u.username} value={u.username}>
                {u.fullName}
              </option>
            ))}
          </select>
        </div>

        <NavLink to="/admin" end className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          📊 Tổng quan
        </NavLink>
        <NavLink to="/admin/categories" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          📂 Quản lý Danh mục
        </NavLink>
        <NavLink to="/admin/menu-items" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          🥤 Quản lý Thực đơn
        </NavLink>
        <NavLink to="/admin/tables" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          🪑 Quản lý Bàn
        </NavLink>
        <NavLink to="/admin/orders" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          🧾 Quản lý Phiếu gọi món
        </NavLink>
        <NavLink to="/admin/payments" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          💳 Quản lý Thanh toán
        </NavLink>
        <NavLink to="/admin/customers" className={({ isActive }) => `admin-nav-link ${isActive ? 'active' : ''}`}>
          👥 Quản lý Khách hàng
        </NavLink>
        <div style={{ marginTop: 'auto', paddingTop: 16, borderTop: '1px solid rgba(255,255,255,0.12)' }}>
          <Link to="/" className="admin-nav-link">
            ← Về trang khách hàng
          </Link>
        </div>
      </aside>
      <main className="admin-main">
        <Outlet />
      </main>
    </div>
  );
}

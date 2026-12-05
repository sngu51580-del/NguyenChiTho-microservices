import { NavLink, Outlet, Link } from 'react-router-dom';

export default function AdminLayout() {
  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-brand">☕ Admin Quán Nước</div>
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

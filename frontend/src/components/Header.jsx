import { NavLink, Link } from 'react-router-dom';
import { getCurrentUser } from '../services/authService';

export default function Header() {
  const currentUser = getCurrentUser();

  return (
    <header className="site-header">
      <div className="container header-inner">
        <Link to="/" className="brand">
          <span>☕</span>
          <span>Thọ Cafe &amp; Tea</span>
        </Link>
        <nav className="nav-links">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Trang chủ
          </NavLink>
          <NavLink to="/menu" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Thực đơn &amp; Đặt món
          </NavLink>
          <span style={{ fontSize: '0.82rem', opacity: 0.9, padding: '0 6px' }}>
            👤 {currentUser.username} ({currentUser.role})
          </span>
          <NavLink to="/admin" className="nav-link nav-link-admin">
            Quản trị (Admin)
          </NavLink>
        </nav>
      </div>
    </header>
  );
}

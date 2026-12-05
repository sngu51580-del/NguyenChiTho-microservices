import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { categoryService } from '../../services/categoryService';
import { menuItemService } from '../../services/menuItemService';
import { formatCurrency } from '../../services/api';

const FALLBACK_IMG =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="400" height="240" viewBox="0 0 400 240"><rect width="400" height="240" fill="#efe6dd"/><text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" font-size="56">☕</text><text x="50%" y="74%" dominant-baseline="middle" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" fill="#6f4e37">Thọ Cafe &amp; Tea</text></svg>'
  );

export default function HomePage() {
  const [categories, setCategories] = useState([]);
  const [featured, setFeatured] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([categoryService.getAll(), menuItemService.getAll()])
      .then(([cats, items]) => {
        setCategories(cats);
        setFeatured(items.filter((i) => i.available !== false).slice(0, 4));
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <section className="hero">
        <h1>Hương vị Cà Phê &amp; Trà Sữa chuẩn gu mỗi ngày</h1>
        <p>
          Đặt món trực tiếp tại bàn hoặc mang đi thật nhanh chóng. Hệ thống vận hành trên kiến trúc
          Microservices (Menu Service &amp; Order Service) tích hợp ReactJS.
        </p>
        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', marginTop: 6 }}>
          <Link to="/menu" className="btn" style={{ background: '#fff', color: 'var(--primary)' }}>
            Xem thực đơn &amp; Đặt món →
          </Link>
          <Link to="/admin" className="btn" style={{ background: 'rgba(255,255,255,0.18)', color: '#fff' }}>
            Vào trang Quản trị
          </Link>
        </div>
      </section>

      <section style={{ marginBottom: 32 }}>
        <h2 style={{ marginBottom: 14 }}>Danh mục nổi bật</h2>
        {loading ? (
          <p style={{ color: 'var(--muted)' }}>Đang tải dữ liệu...</p>
        ) : (
          <div className="stats-grid">
            {categories.map((cat) => (
              <Link key={cat.id} to={`/menu?categoryId=${cat.id}`} className="stat-card">
                <div style={{ fontWeight: 700, fontSize: '1.05rem', color: 'var(--primary)' }}>
                  {cat.name}
                </div>
                <p style={{ color: 'var(--muted)', fontSize: '0.88rem', marginTop: 4 }}>
                  {cat.description || 'Khám phá các món đặc sắc'}
                </p>
                <div style={{ marginTop: 8, fontSize: '0.82rem', fontWeight: 600 }}>
                  {cat.menuItemCount ?? 0} món
                </div>
              </Link>
            ))}
          </div>
        )}
      </section>

      <section>
        <div className="page-header">
          <h2>Món được yêu thích</h2>
          <Link to="/menu" className="btn btn-secondary btn-sm">
            Xem tất cả →
          </Link>
        </div>
        <div className="menu-grid">
          {featured.map((item) => (
            <div key={item.id} className="menu-card">
              <img
                src={item.imageUrl || FALLBACK_IMG}
                alt={item.name}
                onError={(e) => {
                  e.currentTarget.onerror = null;
                  e.currentTarget.src = FALLBACK_IMG;
                }}
              />
              <div className="menu-card-body">
                <div className="menu-card-title">{item.name}</div>
                <p className="menu-card-desc">{item.description}</p>
                <div className="menu-card-footer">
                  <span className="price">{formatCurrency(item.price)}</span>
                  <Link to="/menu" className="btn btn-primary btn-sm">
                    Đặt ngay
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

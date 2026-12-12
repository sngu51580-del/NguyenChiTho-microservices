import { formatCurrency } from '../services/api';

const FALLBACK_IMG =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="400" height="240" viewBox="0 0 400 240"><rect width="400" height="240" fill="#efe6dd"/><text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" font-size="56">☕</text><text x="50%" y="74%" dominant-baseline="middle" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" fill="#6f4e37">Thọ Cafe &amp; Tea</text></svg>'
  );

export default function MenuItemCard({ item, onAdd }) {
  const unavailable = item.available === false;

  return (
    <div className="menu-card">
      <img
        src={item.imageUrl || FALLBACK_IMG}
        alt={item.name}
        onError={(e) => {
          e.currentTarget.src = FALLBACK_IMG;
        }}
      />
      <div className="menu-card-body">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 6 }}>
          <div className="menu-card-title">{item.name}</div>
          {unavailable ? (
            <span className="badge badge-danger">Tạm hết</span>
          ) : (
            <span className="badge badge-success">Còn món</span>
          )}
        </div>
        {item.categoryName && (
          <div style={{ fontSize: '0.78rem', color: '#8c6b53', fontWeight: 600 }}>
            {item.categoryName}
          </div>
        )}
        <p className="menu-card-desc">{item.description || 'Thức uống pha chế tươi mỗi ngày.'}</p>
        <div style={{ fontSize: '0.8rem', color: 'var(--muted)', display: 'flex', justifyContent: 'space-between' }}>
          <span>Còn: <strong>{item.stockQuantity ?? 50}</strong> suất</span>
          <span>Đã bán: <strong>{item.soldCount ?? 0}</strong></span>
        </div>
        <div className="menu-card-footer">
          <span className="price">{formatCurrency(item.price)}</span>
          <button
            type="button"
            className="btn btn-primary btn-sm"
            disabled={unavailable}
            onClick={() => onAdd(item)}
          >
            + Chọn món
          </button>
        </div>
      </div>
    </div>
  );
}

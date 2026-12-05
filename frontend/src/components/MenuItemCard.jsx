import { formatCurrency } from '../services/api';

const FALLBACK_IMG =
  'https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=400&q=80';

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

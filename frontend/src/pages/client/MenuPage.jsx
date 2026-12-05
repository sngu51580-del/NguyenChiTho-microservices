import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { categoryService } from '../../services/categoryService';
import { menuItemService } from '../../services/menuItemService';
import { tableService } from '../../services/tableService';
import { orderService } from '../../services/orderService';
import { parseApiError } from '../../services/api';
import MenuItemCard from '../../components/MenuItemCard';
import Cart from '../../components/Cart';

export default function MenuPage() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const initialCat = searchParams.get('categoryId') || '';

  const [categories, setCategories] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [tables, setTables] = useState([]);
  const [selectedCat, setSelectedCat] = useState(initialCat);
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  // Cart state
  const [cart, setCart] = useState([]);
  const [tableId, setTableId] = useState('');
  const [customerName, setCustomerName] = useState('');
  const [note, setNote] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState('');

  useEffect(() => {
    Promise.all([categoryService.getAll(), tableService.getAll()])
      .then(([cats, tbls]) => {
        setCategories(cats);
        setTables(tbls);
      })
      .catch((err) => setLoadError(parseApiError(err).message));
  }, []);

  useEffect(() => {
    setLoading(true);
    setLoadError('');
    menuItemService
      .getAll(selectedCat || undefined)
      .then((items) => setMenuItems(items))
      .catch((err) => setLoadError(parseApiError(err).message))
      .finally(() => setLoading(false));
  }, [selectedCat]);

  const handleSelectCategory = (catId) => {
    setSelectedCat(catId);
    if (catId) {
      setSearchParams({ categoryId: catId });
    } else {
      setSearchParams({});
    }
  };

  const handleAddToCart = (item) => {
    setSubmitError('');
    setCart((prev) => {
      const exists = prev.find((i) => i.id === item.id);
      if (exists) {
        return prev.map((i) => (i.id === item.id ? { ...i, quantity: i.quantity + 1 } : i));
      }
      return [...prev, { ...item, quantity: 1, note: '' }];
    });
  };

  const handleChangeQty = (id, qty) => {
    if (qty <= 0) {
      setCart((prev) => prev.filter((i) => i.id !== id));
    } else {
      setCart((prev) => prev.map((i) => (i.id === id ? { ...i, quantity: qty } : i)));
    }
  };

  const handleChangeItemNote = (id, itemNote) => {
    setCart((prev) => prev.map((i) => (i.id === id ? { ...i, note: itemNote } : i)));
  };

  const handleRemove = (id) => {
    setCart((prev) => prev.filter((i) => i.id !== id));
  };

  const handleSubmitOrder = async () => {
    if (cart.length === 0) return;
    setSubmitting(true);
    setSubmitError('');
    try {
      const payload = {
        tableId: tableId ? Number(tableId) : null,
        customerName: customerName.trim() || null,
        note: note.trim() || null,
        items: cart.map((it) => ({
          menuItemId: it.id,
          quantity: it.quantity,
          note: it.note?.trim() || null,
        })),
      };
      const created = await orderService.create(payload);
      setCart([]);
      navigate('/order-success', { state: { order: created } });
    } catch (err) {
      const parsed = parseApiError(err);
      const detail = Object.values(parsed.errors).join('; ');
      setSubmitError(detail ? `${parsed.message}: ${detail}` : parsed.message);
    } finally {
      setSubmitting(false);
    }
  };

  const filteredItems = menuItems.filter((item) =>
    item.name.toLowerCase().includes(keyword.trim().toLowerCase())
  );

  return (
    <div className="menu-layout">
      <div>
        <div className="page-header">
          <h1>Thực đơn quán</h1>
          <input
            type="text"
            className="form-control"
            style={{ maxWidth: 260 }}
            placeholder="Tìm kiếm món nước..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
        </div>

        <div className="filter-bar">
          <button
            type="button"
            className={`pill ${selectedCat === '' ? 'active' : ''}`}
            onClick={() => handleSelectCategory('')}
          >
            Tất cả
          </button>
          {categories.map((c) => (
            <button
              key={c.id}
              type="button"
              className={`pill ${String(selectedCat) === String(c.id) ? 'active' : ''}`}
              onClick={() => handleSelectCategory(String(c.id))}
            >
              {c.name}
            </button>
          ))}
        </div>

        {loadError && <div className="alert alert-error">{loadError}</div>}

        {loading ? (
          <p style={{ color: 'var(--muted)' }}>Đang tải thực đơn...</p>
        ) : filteredItems.length === 0 ? (
          <div className="card">Không tìm thấy món nào phù hợp.</div>
        ) : (
          <div className="menu-grid">
            {filteredItems.map((item) => (
              <MenuItemCard key={item.id} item={item} onAdd={handleAddToCart} />
            ))}
          </div>
        )}
      </div>

      <Cart
        items={cart}
        tables={tables}
        tableId={tableId}
        setTableId={setTableId}
        customerName={customerName}
        setCustomerName={setCustomerName}
        note={note}
        setNote={setNote}
        onChangeQty={handleChangeQty}
        onChangeItemNote={handleChangeItemNote}
        onRemove={handleRemove}
        onSubmit={handleSubmitOrder}
        submitting={submitting}
        error={submitError}
      />
    </div>
  );
}

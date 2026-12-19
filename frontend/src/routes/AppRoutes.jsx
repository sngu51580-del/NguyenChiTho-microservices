import { Routes, Route, Navigate } from 'react-router-dom';
import ClientLayout from '../layouts/ClientLayout';
import AdminLayout from '../layouts/AdminLayout';
import HomePage from '../pages/client/HomePage';
import MenuPage from '../pages/client/MenuPage';
import OrderSuccessPage from '../pages/client/OrderSuccessPage';
import DashboardPage from '../pages/admin/DashboardPage';
import CategoriesPage from '../pages/admin/CategoriesPage';
import MenuItemsPage from '../pages/admin/MenuItemsPage';
import TablesPage from '../pages/admin/TablesPage';
import OrdersPage from '../pages/admin/OrdersPage';
import PaymentsPage from '../pages/admin/PaymentsPage';
import CustomersPage from '../pages/admin/CustomersPage';

export default function AppRoutes() {
  return (
    <Routes>
      {/* Client Routes */}
      <Route element={<ClientLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/menu" element={<MenuPage />} />
        <Route path="/order-success" element={<OrderSuccessPage />} />
      </Route>

      {/* Admin Routes */}
      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="categories" element={<CategoriesPage />} />
        <Route path="menu-items" element={<MenuItemsPage />} />
        <Route path="tables" element={<TablesPage />} />
        <Route path="orders" element={<OrdersPage />} />
        <Route path="payments" element={<PaymentsPage />} />
        <Route path="customers" element={<CustomersPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

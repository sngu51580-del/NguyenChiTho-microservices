import axios from 'axios';

export const menuApi = axios.create({
  baseURL: import.meta.env.VITE_MENU_API_URL || 'http://localhost:8081/api',
  headers: { 'Content-Type': 'application/json' },
});

export const orderApi = axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL || 'http://localhost:8082/api',
  headers: { 'Content-Type': 'application/json' },
});

export const paymentApi = axios.create({
  baseURL: import.meta.env.VITE_PAYMENT_API_URL || 'http://localhost:8083/api',
  headers: { 'Content-Type': 'application/json' },
});

export const customerApi = axios.create({
  baseURL: import.meta.env.VITE_CUSTOMER_API_URL || 'http://localhost:8084/api',
  headers: { 'Content-Type': 'application/json' },
});

export function parseApiError(err) {
  const data = err?.response?.data;
  if (data && typeof data === 'object') {
    return {
      message: data.message || 'Đã xảy ra lỗi từ máy chủ',
      errors: data.errors || {},
    };
  }
  return {
    message: 'Không thể kết nối đến máy chủ. Vui lòng kiểm tra Backend đã chạy chưa.',
    errors: {},
  };
}

export function formatCurrency(amount) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(Number(amount || 0));
}

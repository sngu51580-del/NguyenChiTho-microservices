import { paymentApi } from './api';

export const paymentService = {
  getAll: (method) =>
    paymentApi
      .get('/payments', { params: method ? { method } : {} })
      .then((res) => res.data),
  getById: (id) => paymentApi.get(`/payments/${id}`).then((res) => res.data),
  getByOrderId: (orderId) => paymentApi.get(`/payments/order/${orderId}`).then((res) => res.data),
  create: (data) => paymentApi.post('/payments', data).then((res) => res.data),
  refund: (id) => paymentApi.patch(`/payments/${id}/refund`).then((res) => res.data),
};

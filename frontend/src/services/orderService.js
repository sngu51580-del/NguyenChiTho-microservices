import { orderApi } from './api';

export const orderService = {
  getAll: () => orderApi.get('/orders').then((res) => res.data),
  getById: (id) => orderApi.get(`/orders/${id}`).then((res) => res.data),
  create: (data) => orderApi.post('/orders', data).then((res) => res.data),
  update: (id, data) => orderApi.put(`/orders/${id}`, data).then((res) => res.data),
  updateStatus: (id, status) =>
    orderApi.patch(`/orders/${id}/status`, { status }).then((res) => res.data),
  delete: (id) => orderApi.delete(`/orders/${id}`),
};

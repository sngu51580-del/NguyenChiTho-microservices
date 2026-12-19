import { customerApi } from './api';

export const customerService = {
  getAll: (keyword) =>
    customerApi
      .get('/customers', { params: keyword ? { keyword } : {} })
      .then((res) => res.data),
  getById: (id) => customerApi.get(`/customers/${id}`).then((res) => res.data),
  create: (data) => customerApi.post('/customers', data).then((res) => res.data),
  update: (id, data) => customerApi.put(`/customers/${id}`, data).then((res) => res.data),
  delete: (id) => customerApi.delete(`/customers/${id}`),
};

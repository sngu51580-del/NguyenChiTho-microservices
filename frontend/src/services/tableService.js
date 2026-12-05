import { orderApi } from './api';

export const tableService = {
  getAll: () => orderApi.get('/tables').then((res) => res.data),
  getById: (id) => orderApi.get(`/tables/${id}`).then((res) => res.data),
  create: (data) => orderApi.post('/tables', data).then((res) => res.data),
  update: (id, data) => orderApi.put(`/tables/${id}`, data).then((res) => res.data),
  delete: (id) => orderApi.delete(`/tables/${id}`),
};

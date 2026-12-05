import { menuApi } from './api';

export const categoryService = {
  getAll: () => menuApi.get('/categories').then((res) => res.data),
  getById: (id) => menuApi.get(`/categories/${id}`).then((res) => res.data),
  create: (data) => menuApi.post('/categories', data).then((res) => res.data),
  update: (id, data) => menuApi.put(`/categories/${id}`, data).then((res) => res.data),
  delete: (id) => menuApi.delete(`/categories/${id}`),
};

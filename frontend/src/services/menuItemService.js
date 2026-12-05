import { menuApi } from './api';

export const menuItemService = {
  getAll: (categoryId) =>
    menuApi
      .get('/menu-items', { params: categoryId ? { categoryId } : {} })
      .then((res) => res.data),
  getById: (id) => menuApi.get(`/menu-items/${id}`).then((res) => res.data),
  create: (data) => menuApi.post('/menu-items', data).then((res) => res.data),
  update: (id, data) => menuApi.put(`/menu-items/${id}`, data).then((res) => res.data),
  delete: (id) => menuApi.delete(`/menu-items/${id}`),
};

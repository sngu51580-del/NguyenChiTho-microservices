/**
 * Giả lập thông tin tài khoản đăng nhập (Mock Authentication - Lab 05).
 * Tập trung tại một file duy nhất để dễ dàng thay thế bằng JWT/Auth Service ở các Lab sau.
 */
const STORAGE_KEY = 'cafe_mock_user';

export const MOCK_USERS = [
  { id: 1, username: 'admin', fullName: 'Nguyễn Chí Thọ (Quản trị viên)', role: 'Admin' },
  { id: 2, username: 'staff', fullName: 'Trần Minh Khang (Thu ngân)', role: 'Staff' },
  { id: 3, username: 'customer', fullName: 'Lê Thị Mai (Khách hàng)', role: 'Customer' },
];

export const getCurrentUser = () => {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved) {
      const parsed = JSON.parse(saved);
      if (parsed && parsed.username) return parsed;
    }
  } catch {
    // ignore storage errors
  }
  return MOCK_USERS[0];
};

export const setMockUser = (username) => {
  const found = MOCK_USERS.find((u) => u.username === username) || MOCK_USERS[0];
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(found));
  } catch {
    // ignore storage errors
  }
  return found;
};

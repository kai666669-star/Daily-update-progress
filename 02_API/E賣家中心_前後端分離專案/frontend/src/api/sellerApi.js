import { request } from './http.js';

export function applySeller(data) {
  return request('/api/sellers/apply', {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export function getSellerProfile() {
  return request('/api/seller/profile');
}

export function updateSellerProfile(data) {
  return request('/api/seller/profile', {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}


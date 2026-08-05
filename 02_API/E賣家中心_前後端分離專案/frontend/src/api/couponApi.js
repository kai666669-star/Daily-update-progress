import { request } from './http.js';

export function listSellerCoupons() {
  return request('/api/seller/coupons');
}

export function getSellerCoupon(couponId) {
  return request(`/api/seller/coupons/${couponId}`);
}

export function createCoupon(data) {
  return request('/api/seller/coupons', {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export function updateCoupon(couponId, data) {
  return request(`/api/seller/coupons/${couponId}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}

export function disableCoupon(couponId) {
  return request(`/api/seller/coupons/${couponId}/disable`, {
    method: 'PATCH',
  });
}

export function listMemberCoupons() {
  return request('/api/members/me/coupons');
}

export function claimCoupon(couponId) {
  return request(`/api/members/me/coupons/${couponId}/claim`, {
    method: 'POST',
  });
}


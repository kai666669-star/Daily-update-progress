import { http } from './http'

export function getCoupons() {
  return http.get('/seller/coupons')
}

export function createCoupon(payload) {
  return http.post('/seller/coupons', payload)
}

export function updateCoupon(couponId, payload) {
  return http.put(`/seller/coupons/${couponId}`, payload)
}

export function activateCoupon(couponId) {
  return http.patch(`/seller/coupons/${couponId}/activate`)
}

export function disableCoupon(couponId) {
  return http.patch(`/seller/coupons/${couponId}/disable`)
}

import { applySeller, getSellerProfile, updateSellerProfile } from '../api/sellerApi.js';
import {
  claimCoupon,
  createCoupon,
  disableCoupon,
  listMemberCoupons,
  listSellerCoupons,
} from '../api/couponApi.js';

const profileForm = document.querySelector('#profileForm');
const couponForm = document.querySelector('#couponForm');
const resultBox = document.querySelector('#resultBox');
const couponList = document.querySelector('#couponList');
const memberCouponList = document.querySelector('#memberCouponList');

function showResult(data) {
  resultBox.textContent = JSON.stringify(data, null, 2);
}

function getFormData(form) {
  return Object.fromEntries(new FormData(form).entries());
}

function normalizeCouponForm(data) {
  return {
    ...data,
    discountAmount: Number(data.discountAmount),
    minSpend: Number(data.minSpend),
    quantity: Number(data.quantity),
    startAt: new Date(data.startAt).toISOString().slice(0, 19),
    endAt: new Date(data.endAt).toISOString().slice(0, 19),
  };
}

function renderCoupons(coupons) {
  couponList.innerHTML = coupons.map((coupon) => `
    <article class="item">
      <strong>${coupon.name}</strong>
      <span>${coupon.code}</span>
      <span>折扣 ${coupon.discountAmount}</span>
      <span>數量 ${coupon.quantity}</span>
      <button data-disable-id="${coupon.couponId}">停用</button>
    </article>
  `).join('');
}

function renderMemberCoupons(coupons) {
  memberCouponList.innerHTML = coupons.map((coupon) => `
    <article class="item">
      <strong>${coupon.couponName}</strong>
      <span>${coupon.couponCode}</span>
      <span>折扣 ${coupon.discountAmount}</span>
      <span>${coupon.used ? '已使用' : '未使用'}</span>
    </article>
  `).join('');
}

document.querySelector('#loadProfileBtn').addEventListener('click', async () => {
  const profile = await getSellerProfile();
  profileForm.shopName.value = profile.shopName ?? '';
  profileForm.contactEmail.value = profile.contactEmail ?? '';
  profileForm.contactPhone.value = profile.contactPhone ?? '';
  profileForm.description.value = profile.description ?? '';
  showResult(profile);
});

document.querySelector('#applySellerBtn').addEventListener('click', async () => {
  const data = getFormData(profileForm);
  showResult(await applySeller(data));
});

profileForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = getFormData(profileForm);
  showResult(await updateSellerProfile(data));
});

document.querySelector('#loadCouponsBtn').addEventListener('click', async () => {
  const coupons = await listSellerCoupons();
  renderCoupons(coupons);
  showResult(coupons);
});

couponForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = normalizeCouponForm(getFormData(couponForm));
  showResult(await createCoupon(data));
});

couponList.addEventListener('click', async (event) => {
  const couponId = event.target.dataset.disableId;
  if (!couponId) {
    return;
  }
  showResult(await disableCoupon(couponId));
});

document.querySelector('#loadMemberCouponsBtn').addEventListener('click', async () => {
  const coupons = await listMemberCoupons();
  renderMemberCoupons(coupons);
  showResult(coupons);
});

document.querySelector('#claimCouponBtn').addEventListener('click', async () => {
  const couponId = document.querySelector('#claimCouponIdInput').value;
  showResult(await claimCoupon(couponId));
});


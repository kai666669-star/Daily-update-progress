<template>
  <section>
    <header class="page-header">
      <h2>優惠券管理</h2>
      <p>新增、查詢、啟用與停用優惠券</p>
    </header>

    <CouponForm @submit="handleCreate" />
    <CouponTable :coupons="coupons" @activate="handleActivate" @disable="handleDisable" />
    <p v-if="message" class="message">{{ message }}</p>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { activateCoupon, createCoupon, disableCoupon, getCoupons } from '../../api/couponApi'
import CouponForm from '../../components/seller/CouponForm.vue'
import CouponTable from '../../components/seller/CouponTable.vue'

const coupons = ref([])
const message = ref('')

onMounted(loadCoupons)

async function loadCoupons() {
  const response = await getCoupons()
  coupons.value = response.data
}

async function handleCreate(payload) {
  await createCoupon(payload)
  message.value = '優惠券已新增'
  await loadCoupons()
}

async function handleActivate(couponId) {
  await activateCoupon(couponId)
  await loadCoupons()
}

async function handleDisable(couponId) {
  await disableCoupon(couponId)
  await loadCoupons()
}
</script>

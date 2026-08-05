<template>
  <table class="data-table">
    <thead>
      <tr>
        <th>優惠碼</th>
        <th>名稱</th>
        <th>類型</th>
        <th>折扣</th>
        <th>狀態</th>
        <th>操作</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="coupon in coupons" :key="coupon.couponId">
        <td>{{ coupon.couponCode }}</td>
        <td>{{ coupon.couponName }}</td>
        <td>{{ coupon.discountType }}</td>
        <td>{{ coupon.discountValue }}</td>
        <td>
          <span class="status-pill">{{ coupon.status }}</span>
        </td>
        <td class="table-actions">
          <button v-if="coupon.status !== 'ACTIVE'" type="button" @click="$emit('activate', coupon.couponId)">
            啟用
          </button>
          <button v-if="coupon.status !== 'DISABLED'" type="button" @click="$emit('disable', coupon.couponId)">
            停用
          </button>
        </td>
      </tr>
      <tr v-if="coupons.length === 0">
        <td colspan="6" class="empty-row">目前沒有優惠券</td>
      </tr>
    </tbody>
  </table>
</template>

<script setup>
defineProps({
  coupons: {
    type: Array,
    default: () => [],
  },
})

defineEmits(['activate', 'disable'])
</script>

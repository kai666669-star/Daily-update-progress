<template>
  <form class="form-grid" @submit.prevent="submit">
    <label>
      優惠碼
      <input v-model.trim="form.couponCode" required />
    </label>
    <label>
      優惠券名稱
      <input v-model.trim="form.couponName" required />
    </label>
    <label>
      折扣類型
      <select v-model="form.discountType">
        <option value="PERCENT">PERCENT</option>
        <option value="AMOUNT">AMOUNT</option>
      </select>
    </label>
    <label>
      折扣值
      <input v-model.number="form.discountValue" type="number" min="1" required />
    </label>
    <label>
      最低消費
      <input v-model.number="form.minPurchaseAmount" type="number" min="0" />
    </label>
    <label>
      發放上限
      <input v-model.number="form.limitCount" type="number" min="1" />
    </label>
    <label>
      開始時間
      <input v-model="form.startAt" type="datetime-local" required />
    </label>
    <label>
      結束時間
      <input v-model="form.endAt" type="datetime-local" required />
    </label>
    <label>
      適用範圍
      <select v-model="form.scopeType">
        <option value="ALL">ALL</option>
        <option value="CATEGORY">CATEGORY</option>
        <option value="PRODUCT">PRODUCT</option>
      </select>
    </label>
    <button type="submit">新增優惠券</button>
  </form>
</template>

<script setup>
import { reactive } from 'vue'

const emit = defineEmits(['submit'])

const form = reactive({
  couponCode: '',
  couponName: '',
  discountType: 'PERCENT',
  discountValue: 10,
  minPurchaseAmount: 0,
  startAt: '',
  endAt: '',
  limitCount: 100,
  scopeType: 'ALL',
  categoryId: null,
  productId: null,
})

function submit() {
  emit('submit', {
    ...form,
    startAt: toApiDateTime(form.startAt),
    endAt: toApiDateTime(form.endAt),
  })
}

function toApiDateTime(value) {
  return value ? `${value}:00` : value
}
</script>

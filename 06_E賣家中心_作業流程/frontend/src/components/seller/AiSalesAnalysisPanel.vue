<template>
  <section class="analysis-panel">
    <div class="analysis-header">
      <div>
        <h2>AI 銷售分析</h2>
        <p v-if="analysis">
          {{ analysis.analysisPeriodStart }} ~ {{ analysis.analysisPeriodEnd }}
        </p>
      </div>
      <button type="button" :disabled="loading" @click="$emit('generate')">
        {{ loading ? '產生中...' : '重新分析' }}
      </button>
    </div>

    <div v-if="analysis" class="analysis-grid">
      <DashboardStatCard label="營收" :value="analysis.revenueAmount ?? 0" />
      <DashboardStatCard label="訂單數" :value="analysis.orderCount ?? 0" />
      <DashboardStatCard label="商品數" :value="analysis.productCount ?? 0" />
      <DashboardStatCard label="優惠券使用" :value="analysis.usedCouponCount ?? 0" />
    </div>

    <article v-if="analysis" class="analysis-copy">
      <h3>摘要</h3>
      <p>{{ analysis.aiSummary }}</p>
      <h3>建議</h3>
      <p>{{ analysis.aiRecommendation }}</p>
    </article>
    <p v-else class="empty-row">尚未產生分析</p>
  </section>
</template>

<script setup>
import DashboardStatCard from './DashboardStatCard.vue'

defineProps({
  analysis: {
    type: Object,
    default: null,
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['generate'])
</script>

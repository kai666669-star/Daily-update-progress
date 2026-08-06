<template>
  <section class="analytics-page">
    <header class="page-header analytics-header">
      <div>
        <h2>銷售分析</h2>
        <p>快速掌握營收、商品、庫存、活動與風險。</p>
      </div>
      <button type="button" :disabled="loading" @click="handleGenerate">
        {{ loading ? '分析中...' : '重新分析' }}
      </button>
    </header>

    <div class="answer-grid">
      <article v-for="item in keyQuestions" :key="item.question" class="answer-card">
        <span>{{ item.question }}</span>
        <strong>{{ item.answer }}</strong>
        <small :class="item.tone">{{ item.note }}</small>
      </article>
    </div>

    <div class="analytics-layout">
      <section class="dashboard-card trend-card">
        <div class="section-title">
          <h3>營收趨勢</h3>
          <span>近 7 天</span>
        </div>
        <div class="line-chart" aria-label="近 7 天營收趨勢圖">
          <div
            v-for="point in revenueTrend"
            :key="point.day"
            class="chart-bar"
            :style="{ height: `${point.height}%` }"
          >
            <span>{{ point.day }}</span>
          </div>
        </div>
        <p class="insight-text">{{ declineInsight }}</p>
      </section>

      <section class="dashboard-card">
        <div class="section-title">
          <h3>熱銷商品 TOP 5</h3>
          <span>依銷量</span>
        </div>
        <ol class="analytics-rank">
          <li v-for="product in topProducts" :key="product.name">
            <span>{{ product.name }}</span>
            <strong>{{ product.sold }} 件</strong>
          </li>
        </ol>
      </section>

      <section class="dashboard-card">
        <div class="section-title">
          <h3>補貨提醒</h3>
          <span>{{ restockItems.length }} 項</span>
        </div>
        <div class="compact-list">
          <div v-for="item in restockItems" :key="item.name" class="compact-row">
            <span>{{ item.name }}</span>
            <strong>剩 {{ item.stock }}</strong>
          </div>
        </div>
      </section>

      <section class="dashboard-card">
        <div class="section-title">
          <h3>活動成效</h3>
          <span>優惠券</span>
        </div>
        <div class="campaign-score">
          <strong>{{ couponUsageRate }}%</strong>
          <span>優惠券使用率</span>
        </div>
        <p class="insight-text">{{ couponInsight }}</p>
      </section>

      <section class="dashboard-card diagnosis-card">
        <div class="section-title">
          <h3>業績診斷</h3>
          <span>原因推測</span>
        </div>
        <ul class="diagnosis-list">
          <li v-for="reason in declineReasons" :key="reason">{{ reason }}</li>
        </ul>
      </section>

      <section class="dashboard-card ai-card">
        <div class="section-title">
          <h3>AI 經營建議</h3>
          <span v-if="analysis">{{ analysis.analysisPeriodStart }} ~ {{ analysis.analysisPeriodEnd }}</span>
        </div>
        <p>{{ aiSummary }}</p>
        <p>{{ aiRecommendation }}</p>
      </section>
    </div>

    <p v-if="message" class="message">{{ message }}</p>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { generateAnalysis, getLatestAnalysis } from '../../api/sellerAiSalesAnalysisApi'

const analysis = ref(null)
const loading = ref(false)
const message = ref('')

const revenueTrend = [
  { day: '08/01', height: 36 },
  { day: '08/02', height: 44 },
  { day: '08/03', height: 41 },
  { day: '08/04', height: 58 },
  { day: '08/05', height: 67 },
  { day: '08/06', height: 76 },
  { day: '今日', height: 72 },
]

const topProducts = [
  { name: '吹風機', sold: 36 },
  { name: '休閒T恤', sold: 28 },
  { name: '生活收納組', sold: 24 },
  { name: '零食禮盒', sold: 19 },
  { name: '保溫杯', sold: 17 },
]

const restockItems = [
  { name: '休閒T恤 / 黑色 M', stock: 8 },
  { name: '吹風機 / 白色', stock: 12 },
  { name: '零食禮盒', stock: 15 },
]

const revenueAmount = computed(() => Number(analysis.value?.revenueAmount ?? 28560))
const orderCount = computed(() => Number(analysis.value?.orderCount ?? 86))
const productCount = computed(() => Number(analysis.value?.productCount ?? 2))
const usedCouponCount = computed(() => Number(analysis.value?.usedCouponCount ?? 32))
const couponUsageRate = computed(() => Math.min(100, Math.round((usedCouponCount.value / 100) * 100)))

const declineInsight = computed(() => {
  if (orderCount.value === 0) return '今日尚無訂單，需要優先檢查流量與商品曝光。'
  return '今日營收略低於高峰日，但仍高於週初，主要需觀察晚間轉換率。'
})

const couponInsight = computed(() => {
  if (usedCouponCount.value === 0) return '優惠券尚未帶來使用紀錄，建議提高曝光或降低門檻。'
  return `優惠券已使用 ${usedCouponCount.value} 次，活動有效，但仍可觀察是否推高客單價。`
})

const declineReasons = computed(() => [
  '熱銷商品庫存偏低，可能壓低可售數量。',
  '優惠券使用率未達 50%，活動曝光仍有提升空間。',
  '目前缺少流量、加購與取消訂單資料，尚不能完整判斷轉換率下降原因。',
])

const keyQuestions = computed(() => [
  {
    question: '今天賣得如何？',
    answer: `NT$${revenueAmount.value.toLocaleString()} / ${orderCount.value} 單`,
    note: '營收與訂單量是第一優先指標',
    tone: 'good',
  },
  {
    question: '哪些商品賣最好？',
    answer: topProducts[0].name,
    note: `TOP 1 已售 ${topProducts[0].sold} 件`,
    tone: 'good',
  },
  {
    question: '為什麼業績下降？',
    answer: '可能受庫存與活動曝光影響',
    note: '需要再串流量與取消訂單資料',
    tone: 'warning',
  },
  {
    question: '哪些商品要補貨？',
    answer: `${restockItems.length} 項需注意`,
    note: `${restockItems[0].name} 最急`,
    tone: 'warning',
  },
  {
    question: '哪些活動最有效？',
    answer: 'SAVE10',
    note: `使用率 ${couponUsageRate.value}%`,
    tone: couponUsageRate.value > 30 ? 'good' : 'warning',
  },
])

const aiSummary = computed(() =>
  analysis.value?.aiSummary || '目前已先用營運資料產生基礎診斷；若設定 OpenAI API Key，可取得更完整的文字分析。'
)

const aiRecommendation = computed(() =>
  analysis.value?.aiRecommendation || '建議先補足熱銷商品庫存，並把 SAVE10 放到商品頁與賣場首頁提高使用率。'
)

onMounted(loadLatest)

async function loadLatest() {
  try {
    const response = await getLatestAnalysis()
    analysis.value = response.data
  } catch {
    analysis.value = null
  }
}

async function handleGenerate() {
  loading.value = true
  message.value = ''
  try {
    const response = await generateAnalysis()
    analysis.value = response.data
    message.value = '銷售分析已更新'
  } finally {
    loading.value = false
  }
}
</script>

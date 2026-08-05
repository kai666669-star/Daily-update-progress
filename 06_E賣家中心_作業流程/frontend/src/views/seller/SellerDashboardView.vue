<template>
  <section class="dashboard-page">
    <header class="dashboard-title">
      <span>Dashboard</span>
      <h2>歡迎回來，森林選物！</h2>
    </header>

    <div class="dashboard-stats">
      <DashboardStatCard label="今日營收" value="NT$28,560" />
      <DashboardStatCard label="訂單數" value="86" />
      <DashboardStatCard label="商品數" value="126" />
      <DashboardStatCard label="待出貨" value="15" />
      <DashboardStatCard label="優惠券使用數" value="32" />
    </div>

    <div class="dashboard-grid">
      <section class="dashboard-card revenue-card">
        <h3>營收趨勢</h3>
        <div class="chart-placeholder" aria-label="營收趨勢折線圖預留區">
          <span>折線圖區域，本週營收 vs 上週營收</span>
        </div>
      </section>

      <section class="dashboard-card hot-products-card">
        <h3>熱銷商品 TOP 5</h3>
        <ol class="product-rank">
          <li v-for="item in hotProducts" :key="item.name">
            <span>{{ item.name }}</span>
            <span>已售出 {{ item.sold }}</span>
          </li>
        </ol>
      </section>

      <section class="dashboard-card orders-card">
        <h3>最新訂單</h3>
        <div class="order-list">
          <div v-for="order in latestOrders" :key="order.id" class="order-row">
            <span>{{ order.id }}</span>
            <span>{{ order.customer }}</span>
            <span>{{ order.amount }}</span>
            <span>{{ order.status }}</span>
            <button type="button">查看</button>
          </div>
        </div>
      </section>

      <section class="dashboard-card performance-card">
        <h3>商店表現總覽</h3>
        <dl>
          <div v-for="item in performance" :key="item.label">
            <dt>{{ item.label }}</dt>
            <dd>{{ item.value }}</dd>
          </div>
        </dl>
      </section>
    </div>
  </section>
</template>

<script setup>
import DashboardStatCard from '../../components/seller/DashboardStatCard.vue'

const hotProducts = [
  { name: '真皮斜背包', sold: 36 },
  { name: '輕量後背包', sold: 28 },
  { name: '多功能托特包', sold: 24 },
  { name: '簡約長夾', sold: 19 },
  { name: '真皮零錢包', sold: 17 },
]

const latestOrders = [
  { id: '202506040001', customer: '王小明', amount: 'NT$1,580', status: '待出貨' },
  { id: '202506040002', customer: '李美玲', amount: 'NT$2,970', status: '處理中' },
  { id: '202506040003', customer: '陳大文', amount: 'NT$1,180', status: '待出貨' },
]

const performance = [
  { label: '回購率', value: '18.6%' },
  { label: '平均出貨天數', value: '1.8 天' },
  { label: '商品評價', value: '4.8 / 5' },
  { label: '即時回覆率', value: '98.2%' },
]
</script>

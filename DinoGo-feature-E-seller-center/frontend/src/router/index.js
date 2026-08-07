import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import SellerLayout from '../layouts/SellerLayout.vue'
import CouponManagementView from '../views/seller/CouponManagementView.vue'
import PlaceholderView from '../views/seller/PlaceholderView.vue'
import SellerAiSalesAnalysisView from '../views/seller/SellerAiSalesAnalysisView.vue'
import SellerDashboardView from '../views/seller/SellerDashboardView.vue'
import SellerProfileView from '../views/seller/SellerProfileView.vue'

const routes = [
  { path: '/', name: 'home', component: HomeView },
  {
    path: '/seller',
    component: SellerLayout,
    children: [
      { path: '', name: 'dashboard', component: SellerDashboardView },
      { path: 'profile', name: 'profile', component: SellerProfileView },
      {
        path: 'products',
        name: 'products',
        component: PlaceholderView,
        props: { title: '商品管理', description: '管理商品上下架、價格與庫存。' },
      },
      {
        path: 'orders',
        name: 'orders',
        component: PlaceholderView,
        props: { title: '訂單管理', description: '查看訂單狀態、付款與出貨進度。' },
      },
      { path: 'coupons', name: 'coupons', component: CouponManagementView },
      { path: 'ai-sales-analysis', name: 'aiSalesAnalysis', component: SellerAiSalesAnalysisView },
      {
        path: 'messages',
        name: 'messages',
        component: PlaceholderView,
        props: { title: '訊息中心', description: '查看買家訊息與客服回覆狀態。' },
      },
    ],
  },
]

export default createRouter({
  history: createWebHistory(),
  routes,
})

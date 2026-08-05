<template>
  <div class="app-shell">
    <SellerSidebar />
    <main class="main-panel">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import SellerSidebar from '../components/seller/SellerSidebar.vue'
</script>

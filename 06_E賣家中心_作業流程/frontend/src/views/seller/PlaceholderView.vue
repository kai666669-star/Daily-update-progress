<template>
  <section>
    <header class="page-header">
      <h2>{{ title }}</h2>
      <p>{{ description }}</p>
    </header>
    <div class="placeholder-panel">
      <strong>{{ title }}功能待實作</strong>
      <span>可依照作業流程逐步補上 Entity、Service、Controller 與 Vue 畫面。</span>
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true,
  },
  description: {
    type: String,
    default: '此區塊保留給下一階段開發。',
  },
})
</script>

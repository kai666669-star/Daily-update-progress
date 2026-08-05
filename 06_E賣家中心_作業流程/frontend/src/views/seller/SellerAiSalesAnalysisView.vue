<template>
  <section>
    <header class="page-header">
      <h2>AI 銷售分析</h2>
      <p>由後端統計資料並透過 Spring AI 產生營運建議</p>
    </header>

    <AiSalesAnalysisPanel :analysis="analysis" :loading="loading" @generate="handleGenerate" />
    <p v-if="message" class="message">{{ message }}</p>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { generateAnalysis, getLatestAnalysis } from '../../api/sellerAiSalesAnalysisApi'
import AiSalesAnalysisPanel from '../../components/seller/AiSalesAnalysisPanel.vue'

const analysis = ref(null)
const loading = ref(false)
const message = ref('')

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
    message.value = 'AI 分析已產生'
  } finally {
    loading.value = false
  }
}
</script>

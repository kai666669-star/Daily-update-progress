import { http } from './http'

export function getLatestAnalysis() {
  return http.get('/seller/ai-sales-analysis/latest')
}

export function getAnalysisHistory() {
  return http.get('/seller/ai-sales-analysis')
}

export function generateAnalysis() {
  return http.post('/seller/ai-sales-analysis/generate')
}

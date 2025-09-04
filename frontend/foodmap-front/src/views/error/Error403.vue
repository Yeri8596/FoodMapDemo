<!-- src/views/Forbidden403.vue -->
<template>
  <div style="padding:2rem;">
    <h1>403 Forbidden</h1>
    <p>您沒有存取此頁面的權限。</p>

    <!-- ✅ 新增倒數顯示（保持原本 RouterLink） -->
    <p>將在 {{ seconds }} 秒後自動回首頁</p>
    <RouterLink to="/">回首頁</RouterLink>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const seconds = ref(5)
let timerId = null

onMounted(() => {
  timerId = setInterval(() => {
    seconds.value--
    if (seconds.value <= 0) {
      clearInterval(timerId)
      router.replace({ name: 'Home' }) // 既有首頁路由名稱請保持一致
    }
  }, 1000)
})

onBeforeUnmount(() => {
  if (timerId) clearInterval(timerId)
})
</script>

<style>
/* 可維持原樣 */
</style>



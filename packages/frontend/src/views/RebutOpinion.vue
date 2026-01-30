<script setup lang="ts">
import { useRouter } from 'vue-router'
import { NavBar } from 'vant'

const router = useRouter()
const goBack = () => router.back()
</script>

<template>
  <div class="rebut-page">
    <NavBar title="反驳观点" left-arrow @click-left="goBack" />
    <div class="main-content">
      <p>反驳观点页面开发中...</p>
    </div>
  </div>
</template>

<style scoped>
.rebut-page {
  min-height: 100vh;
  background: #f5f7fa;
}
.main-content {
  padding: 16px;
}
</style>

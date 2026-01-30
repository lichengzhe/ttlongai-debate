<script setup lang="ts">
import type { Opinion } from '../api/opinion'

defineProps<{
  opinion: Opinion
}>()
</script>

<template>
  <div class="opinion-card" :class="opinion.stance">
    <div class="opinion-header">
      <div class="user-avatar">{{ opinion.userName?.charAt(0) || '?' }}</div>
      <div class="user-info">
        <div class="user-name">{{ opinion.userName }}</div>
        <div class="user-level">{{ opinion.userLevel }}</div>
      </div>
      <span class="stance-badge" :class="opinion.stance">
        {{ opinion.stance === 'support' ? '支持' : '反对' }}
      </span>
    </div>
    <div class="opinion-content">{{ opinion.content }}</div>
    <div class="opinion-meta">
      <span>{{ opinion.likeCount }} 赞</span>
      <span>{{ opinion.replyCount }} 回复</span>
    </div>
  </div>
</template>

<style scoped>
.opinion-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e0e0e0;
  cursor: pointer;
}

.opinion-card.support {
  border-left: 4px solid #4caf50;
}

.opinion-card.oppose {
  border-left: 4px solid #f44336;
}

.opinion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #226b68;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
}

.user-level {
  font-size: 10px;
  color: #999;
}

.stance-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: bold;
}

.stance-badge.support {
  background: #e8f5e8;
  color: #4caf50;
}

.stance-badge.oppose {
  background: #ffebee;
  color: #f44336;
}

.opinion-content {
  font-size: 13px;
  color: #333;
  line-height: 1.4;
  margin-bottom: 10px;
}

.opinion-meta {
  display: flex;
  gap: 15px;
  font-size: 11px;
  color: #999;
}
</style>

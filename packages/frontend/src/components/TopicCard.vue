<script setup lang="ts">
import type { Topic } from '../api/topic'

defineProps<{
  topic: Topic
}>()
</script>

<template>
  <div class="topic-card" :class="{ hot: topic.isHot }">
    <div class="card-header">
      <span class="difficulty" :class="topic.difficulty">
        {{ topic.difficulty === 'easy' ? '简单' : topic.difficulty === 'medium' ? '中等' : '困难' }}
      </span>
    </div>
    <div class="card-title">{{ topic.title }}</div>
    <div class="card-desc">{{ topic.description }}</div>
    <div class="card-meta">
      <span>{{ topic.participantCount }}人参与</span>
      <span>{{ topic.opinionCount }}条观点</span>
    </div>
  </div>
</template>

<style scoped>
.topic-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.topic-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(34, 107, 104, 0.15);
}

.topic-card.hot {
  border-color: #226b68;
}

.card-header {
  margin-bottom: 8px;
}

.difficulty {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: bold;
}

.difficulty.easy {
  background: #e8f5e8;
  color: #4caf50;
}

.difficulty.medium {
  background: #fff3e0;
  color: #ff9800;
}

.difficulty.hard {
  background: #ffebee;
  color: #f44336;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
  line-height: 1.3;
}

.card-desc {
  font-size: 11px;
  color: #666;
  line-height: 1.3;
  margin-bottom: 8px;
}

.card-meta {
  display: flex;
  gap: 8px;
  font-size: 9px;
  color: #888;
}
</style>

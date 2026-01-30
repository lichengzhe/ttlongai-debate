<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NavBar, Tab, Tabs, Loading } from 'vant'
import TopicCard from '../components/TopicCard.vue'
import { useTopicStore } from '../stores/topic'

const router = useRouter()
const topicStore = useTopicStore()
const activeTab = ref(0)

onMounted(() => {
  topicStore.fetchTopics()
})

const goToTopic = (id: number) => {
  router.push(`/topic/${id}`)
}

const goBack = () => {
  router.back()
}
</script>

<template>
  <div class="square-page">
    <NavBar title="思辩广场" left-arrow @click-left="goBack" />

    <div class="main-content">
      <Tabs v-model:active="activeTab" sticky>
        <Tab title="热门">
          <div class="topic-grid">
            <TopicCard
              v-for="topic in topicStore.topics"
              :key="topic.id"
              :topic="topic"
              @click="goToTopic(topic.id)"
            />
          </div>
        </Tab>
        <Tab title="挑战">
          <div class="topic-grid">
            <TopicCard
              v-for="topic in topicStore.topics"
              :key="topic.id"
              :topic="topic"
              @click="goToTopic(topic.id)"
            />
          </div>
        </Tab>
      </Tabs>

      <Loading v-if="topicStore.loading" class="loading" />
    </div>
  </div>
</template>

<style scoped>
.square-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.main-content {
  padding: 16px;
}

.topic-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  padding: 16px 0;
}

.loading {
  text-align: center;
  padding: 20px;
}
</style>

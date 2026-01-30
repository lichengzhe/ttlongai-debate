<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NavBar, Button, Loading } from 'vant'
import { useTopicStore } from '../stores/topic'
import { useOpinionStore } from '../stores/opinion'
import OpinionCard from '../components/OpinionCard.vue'

const route = useRoute()
const router = useRouter()
const topicStore = useTopicStore()
const opinionStore = useOpinionStore()
const filter = ref('all')

const topicId = Number(route.params.id)

onMounted(() => {
  topicStore.fetchTopic(topicId)
  opinionStore.fetchOpinions(topicId)
})

const filterOpinions = (stance: string) => {
  filter.value = stance
  opinionStore.fetchOpinions(topicId, stance === 'all' ? undefined : stance)
}

const goToPublish = () => {
  router.push(`/topic/${topicId}/publish`)
}

const goToOpinion = (id: number) => {
  router.push(`/opinion/${id}`)
}

const goBack = () => {
  router.back()
}
</script>

<template>
  <div class="topic-room">
    <NavBar title="辩论房间" left-arrow @click-left="goBack" />

    <div class="main-content">
      <div class="topic-card" v-if="topicStore.currentTopic">
        <div class="topic-title">{{ topicStore.currentTopic.title }}</div>
        <div class="topic-desc">{{ topicStore.currentTopic.description }}</div>
      </div>

      <div class="filter-tabs">
        <span :class="{ active: filter === 'all' }" @click="filterOpinions('all')">全部</span>
        <span :class="{ active: filter === 'support' }" @click="filterOpinions('support')">支持</span>
        <span :class="{ active: filter === 'oppose' }" @click="filterOpinions('oppose')">反对</span>
      </div>

      <div class="opinions-list">
        <OpinionCard
          v-for="opinion in opinionStore.opinions"
          :key="opinion.id"
          :opinion="opinion"
          @click="goToOpinion(opinion.id)"
        />
      </div>

      <Loading v-if="opinionStore.loading" />
    </div>

    <div class="publish-btn">
      <Button type="primary" block round @click="goToPublish">发表我的观点</Button>
    </div>
  </div>
</template>

<style scoped>
.topic-room {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px;
}

.main-content {
  padding: 16px;
}

.topic-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
  border-left: 4px solid #226b68;
}

.topic-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}

.topic-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

.filter-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-tabs span {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  background: #f5f5f5;
  cursor: pointer;
}

.filter-tabs span.active {
  background: #226b68;
  color: #fff;
}

.opinions-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.publish-btn {
  position: fixed;
  bottom: 20px;
  left: 16px;
  right: 16px;
  max-width: 382px;
  margin: 0 auto;
}
</style>

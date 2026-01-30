import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Topic } from '../api/topic'
import { getTopics, getTopic, getDailyChallenge } from '../api/topic'

export const useTopicStore = defineStore('topic', () => {
  const topics = ref<Topic[]>([])
  const currentTopic = ref<Topic | null>(null)
  const dailyChallenge = ref<Topic | null>(null)
  const loading = ref(false)

  const fetchTopics = async (category?: string) => {
    loading.value = true
    try {
      const res = await getTopics(category)
      topics.value = res.data
    } finally {
      loading.value = false
    }
  }

  const fetchTopic = async (id: number) => {
    loading.value = true
    try {
      const res = await getTopic(id)
      currentTopic.value = res.data
    } finally {
      loading.value = false
    }
  }

  const fetchDailyChallenge = async () => {
    try {
      const res = await getDailyChallenge()
      dailyChallenge.value = res.data
    } catch (e) {
      console.error(e)
    }
  }

  return {
    topics,
    currentTopic,
    dailyChallenge,
    loading,
    fetchTopics,
    fetchTopic,
    fetchDailyChallenge
  }
})

import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Opinion } from '../api/opinion'
import { getOpinions, getOpinion, createOpinion, likeOpinion } from '../api/opinion'

export const useOpinionStore = defineStore('opinion', () => {
  const opinions = ref<Opinion[]>([])
  const currentOpinion = ref<Opinion | null>(null)
  const loading = ref(false)

  const fetchOpinions = async (topicId: number, stance?: string) => {
    loading.value = true
    try {
      const res = await getOpinions(topicId, stance)
      opinions.value = res.data
    } finally {
      loading.value = false
    }
  }

  const fetchOpinion = async (id: number) => {
    loading.value = true
    try {
      const res = await getOpinion(id)
      currentOpinion.value = res.data
    } finally {
      loading.value = false
    }
  }

  const submitOpinion = async (topicId: number, data: { stance: string; content: string }) => {
    await createOpinion(topicId, data)
  }

  const like = async (id: number) => {
    await likeOpinion(id)
  }

  return { opinions, currentOpinion, loading, fetchOpinions, fetchOpinion, submitOpinion, like }
})

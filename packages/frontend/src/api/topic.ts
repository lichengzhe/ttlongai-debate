import api from './index'

export interface Topic {
  id: number
  title: string
  description: string
  difficulty: 'easy' | 'medium' | 'hard'
  category: string
  isHot: boolean
  isDailyChallenge: boolean
  participantCount: number
  opinionCount: number
  createdAt: string
}

export const getTopics = (category?: string) => {
  return api.get<Topic[]>('/topics', { params: { category } })
}

export const getTopic = (id: number) => {
  return api.get<Topic>(`/topics/${id}`)
}

export const getDailyChallenge = () => {
  return api.get<Topic>('/topics/daily')
}

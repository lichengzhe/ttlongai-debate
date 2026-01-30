import api from './index'

export interface Opinion {
  id: number
  topicId: number
  userId: number
  userName: string
  userAvatar: string
  userLevel: string
  stance: 'support' | 'oppose'
  content: string
  likeCount: number
  replyCount: number
  createdAt: string
}

export const getOpinions = (topicId: number, stance?: string) => {
  return api.get<Opinion[]>(`/topics/${topicId}/opinions`, { params: { stance } })
}

export const getOpinion = (id: number) => {
  return api.get<Opinion>(`/opinions/${id}`)
}

export const createOpinion = (topicId: number, data: { stance: string; content: string }) => {
  return api.post(`/topics/${topicId}/opinions`, data)
}

export const likeOpinion = (id: number) => {
  return api.post(`/opinions/${id}/like`)
}

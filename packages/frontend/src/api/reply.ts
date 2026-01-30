import api from './index'

export interface Reply {
  id: number
  opinionId: number
  userId: number
  userName: string
  userAvatar: string
  userLevel: string
  content: string
  likeCount: number
  createdAt: string
}

export const getReplies = (opinionId: number) => {
  return api.get<Reply[]>(`/opinions/${opinionId}/replies`)
}

export const createReply = (opinionId: number, content: string) => {
  return api.post(`/opinions/${opinionId}/replies`, { content })
}

import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/square'
    },
    {
      path: '/square',
      name: 'Square',
      component: () => import('../views/Square.vue')
    },
    {
      path: '/topic/:id',
      name: 'TopicRoom',
      component: () => import('../views/TopicRoom.vue')
    },
    {
      path: '/topic/:id/publish',
      name: 'PublishOpinion',
      component: () => import('../views/PublishOpinion.vue')
    },
    {
      path: '/opinion/:id',
      name: 'OpinionDetail',
      component: () => import('../views/OpinionDetail.vue')
    },
    {
      path: '/opinion/:id/rebut',
      name: 'RebutOpinion',
      component: () => import('../views/RebutOpinion.vue')
    },
    {
      path: '/topic/:id/summary',
      name: 'TopicSummary',
      component: () => import('../views/TopicSummary.vue')
    }
  ]
})

export default router

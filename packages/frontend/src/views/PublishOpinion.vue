<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NavBar, Button, Field, RadioGroup, Radio, showToast } from 'vant'
import { useOpinionStore } from '../stores/opinion'

const route = useRoute()
const router = useRouter()
const opinionStore = useOpinionStore()

const topicId = Number(route.params.id)
const stance = ref('')
const content = ref('')

const submit = async () => {
  if (!stance.value) {
    showToast('请选择立场')
    return
  }
  if (content.value.length < 20) {
    showToast('观点内容至少20个字')
    return
  }
  await opinionStore.submitOpinion(topicId, {
    stance: stance.value,
    content: content.value
  })
  showToast('发表成功')
  router.back()
}

const goBack = () => {
  router.back()
}
</script>

<template>
  <div class="publish-page">
    <NavBar title="发表观点" left-arrow @click-left="goBack" />

    <div class="main-content">
      <div class="section">
        <div class="section-title">选择你的立场</div>
        <RadioGroup v-model="stance" direction="horizontal">
          <Radio name="support" class="stance-radio support">支持</Radio>
          <Radio name="oppose" class="stance-radio oppose">反对</Radio>
        </RadioGroup>
      </div>

      <div class="section">
        <div class="section-title">表达你的观点</div>
        <Field
          v-model="content"
          type="textarea"
          rows="6"
          maxlength="500"
          show-word-limit
          placeholder="请详细阐述你的观点..."
        />
      </div>

      <Button type="primary" block round @click="submit">发布观点</Button>
    </div>
  </div>
</template>

<style scoped>
.publish-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.main-content {
  padding: 16px;
}

.section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 12px;
}

.stance-radio {
  padding: 12px 24px;
  border-radius: 8px;
  margin-right: 12px;
}
</style>

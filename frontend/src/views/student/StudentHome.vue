<template>
  <section>
    <div class="section-head">
      <div>
        <h2>考试中心</h2>
        <p>选择已发布的考试，进入后系统会创建答题记录。</p>
      </div>
      <el-button :icon="Refresh" @click="load" circle />
    </div>
    <div class="exam-grid" v-loading="loading">
      <article v-for="exam in exams" :key="exam.id" class="exam-card">
        <div style="display:flex;align-items:center;gap:12px;margin-bottom:14px;">
          <span class="exam-icon">📄</span>
          <div class="exam-title">{{ exam.title }}</div>
        </div>
        <p>{{ exam.description || '暂无说明' }}</p>
        <div class="exam-meta">
          <span class="meta-tag">⏱️ {{ exam.durationMinutes }} 分钟</span>
          <span class="meta-tag">📊 {{ exam.totalScore }} 分</span>
          <span v-if="exam.passScore" class="meta-tag" style="background:#e8f0fe;color:#0071e3;">✅ {{ exam.passScore }} 分及格</span>
        </div>
        <el-button type="primary" @click="router.push(`/student/exam/${exam.id}`)">
          开始考试
          <el-icon style="margin-left:4px;"><Right /></el-icon>
        </el-button>
      </article>
      <div v-if="!loading && exams.length === 0" style="grid-column:1/-1;text-align:center;padding:80px 0;color:var(--text-tertiary);">
        <div style="font-size:56px;margin-bottom:16px;">📭</div>
        <p style="font-size:16px;">暂无可用考试</p>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Right } from '@element-plus/icons-vue'
import { getStudentExams } from '../../api/exam'

const router = useRouter()
const exams = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await getStudentExams()
    exams.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

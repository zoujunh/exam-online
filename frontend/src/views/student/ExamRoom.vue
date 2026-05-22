<template>
  <section v-if="paper" class="exam-room">
    <div class="section-head sticky-head" style="display: flex; align-items: center; justify-content: space-between;">
      <div>
        <h2>{{ paper.exam.title }}</h2>
        <p style="color:var(--text-tertiary);font-size:13px;">{{ paper.exam.durationMinutes }} 分钟 · 总分 {{ paper.exam.totalScore }}</p>
      </div>
      <div style="display: flex; align-items: center; gap: 12px;">
        <div :class="['countdown', { warning: remainingMinutes <= 5, danger: remainingMinutes <= 1 }]">
          {{ formattedTime }}
        </div>
        <el-button type="primary" @click="handleSubmit">
          交卷
          <el-icon style="margin-left:4px;"><CircleCheck /></el-icon>
        </el-button>
      </div>
    </div>
    <div class="question-list">
      <article v-for="(question, index) in paper.questions" :key="question.id" class="question-card" style="padding:24px 28px;">
        <div class="question-head">
          <strong style="font-size:16px;">{{ index + 1 }}. {{ question.content }}</strong>
          <el-tag :type="question.type === 'SUBJECTIVE' ? 'warning' : 'primary'" effect="plain" round>
            {{ question.type === 'SUBJECTIVE' ? '主观题' : '客观题' }} · {{ question.score }} 分
          </el-tag>
        </div>
        <el-input
          v-if="question.type === 'SUBJECTIVE'"
          v-model="answers[question.id]"
          class="subjective-answer"
          type="textarea"
          :rows="6"
          placeholder="请输入你的作答内容"
        />
        <el-radio-group v-else v-model="answers[question.id]" class="option-list">
          <el-radio v-for="option in question.options" :key="option" :label="option" style="padding:8px 12px;border-radius:8px;border:1px solid var(--border);width:100%;margin-right:0;">
            {{ option }}
          </el-radio>
        </el-radio-group>
      </article>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { startExam, submitExam } from '../../api/exam'

const route = useRoute()
const router = useRouter()
const paper = ref(null)
const answers = reactive({})
const remainingSeconds = ref(0)
let timer = null

const formattedTime = computed(() => {
  const m = Math.floor(remainingSeconds.value / 60)
  const s = remainingSeconds.value % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})

const remainingMinutes = computed(() => Math.floor(remainingSeconds.value / 60))

const autoSubmit = async () => {
  ElMessage.warning('考试时间已到，系统自动交卷')
  try {
    const res = await submitExam(route.params.id, {
      recordId: paper.value.recordId,
      answers
    })
    ElMessage.success(`交卷成功，当前得分 ${res.data.score}/${res.data.totalScore}`)
    router.replace(`/student/records/${res.data.recordId}`)
  } catch {
    router.replace('/student')
  }
}

onMounted(async () => {
  const res = await startExam(route.params.id)
  paper.value = res.data
  const deadline = new Date(res.data.deadline).getTime()
  const tick = () => {
    const diff = Math.max(0, Math.floor((deadline - Date.now()) / 1000))
    remainingSeconds.value = diff
    if (diff <= 0) {
      clearInterval(timer)
      autoSubmit()
    }
  }
  tick()
  timer = setInterval(tick, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const handleSubmit = async () => {
  await ElMessageBox.confirm('确认交卷后不可再次修改答案。', '交卷确认', { type: 'warning' })
  clearInterval(timer)
  const res = await submitExam(route.params.id, {
    recordId: paper.value.recordId,
    answers
  })
  ElMessage.success(`交卷成功，当前得分 ${res.data.score}/${res.data.totalScore}`)
  router.push(`/student/records/${res.data.recordId}`)
}
</script>

<style scoped>
.countdown {
  padding: 6px 18px;
  border-radius: 100px;
  background: rgba(0,113,227,.08);
  color: var(--primary);
  font-size: 20px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  letter-spacing: 1px;
  backdrop-filter: blur(10px);
}
.countdown.warning {
  background: rgba(255,149,0,.1);
  color: var(--warning);
}
.countdown.danger {
  background: rgba(255,59,48,.1);
  color: var(--danger);
  animation: pulse 1s ease infinite;
}
@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: .7; transform: scale(1.04); }
}
</style>

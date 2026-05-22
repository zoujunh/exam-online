<template>
  <section>
    <div class="section-head">
      <div>
        <h2>人工阅卷</h2>
        <p>处理主观题评分，查看不及格记录，并生成补考试卷。</p>
      </div>
      <div class="action-row">
        <el-select v-model="status" style="width: 160px" @change="load">
          <el-option label="全部记录" value="" />
          <el-option label="待人工阅卷" value="PENDING_REVIEW" />
          <el-option label="已完成" value="SUBMITTED" />
        </el-select>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
        <el-button :icon="Download" @click="handleExport">导出 CSV</el-button>
      </div>
    </div>

    <el-table :data="records" stripe v-loading="loading">
      <el-table-column prop="examTitle" label="考试" min-width="180" />
      <el-table-column prop="studentName" label="学生" width="120" />
      <el-table-column prop="username" label="账号" width="140" />
      <el-table-column label="得分" width="120">
        <template #default="{ row }">{{ row.score }}/{{ row.totalScore }}</template>
      </el-table-column>
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PENDING_REVIEW' ? 'warning' : 'success'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="结果" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'SUBMITTED'" :type="row.failFlag === 1 ? 'danger' : 'success'">
            {{ row.failFlag === 1 ? '不及格' : '及格' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">查看/评分</el-button>
          <el-button link type="warning" :disabled="row.failFlag !== 1" @click="makeup(row.examId)">生成补考</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="阅卷详情" width="860px">
      <div v-if="detail" class="question-list">
        <article v-for="(question, index) in detail.questions" :key="question.id" class="question-card">
          <div class="question-head">
            <strong>{{ index + 1 }}. {{ question.content }}</strong>
            <el-tag>{{ question.type === 'SUBJECTIVE' ? '主观题' : '客观题' }} / {{ question.score }} 分</el-tag>
          </div>
          <div class="review-block">
            <p><b>学生答案：</b>{{ question.userAnswer || '未作答' }}</p>
            <p v-if="question.correctAnswer"><b>标准答案：</b>{{ question.correctAnswer }}</p>
            <p v-if="question.analysis"><b>参考解析：</b>{{ question.analysis }}</p>
          </div>
          <div v-if="question.type === 'SUBJECTIVE'" class="grade-row">
            <el-input-number v-model="gradeForm[question.id].score" :min="0" :max="question.score" />
            <el-input v-model="gradeForm[question.id].comment" placeholder="输入给学生看的评语或批注" />
          </div>
          <el-alert
            v-else
            :type="question.correct ? 'success' : 'error'"
            :title="question.correct ? `系统判定正确，得 ${question.earnedScore} 分` : '系统判定错误'"
            show-icon
            :closable="false"
          />
        </article>
      </div>
      <template #footer>
        <el-button @click="visible = false">关闭</el-button>
        <el-button v-if="detail?.record.status === 'PENDING_REVIEW'" type="primary" @click="submitGrade">提交评分</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Refresh } from '@element-plus/icons-vue'
import { exportRecords, generateMakeupExam, getAdminRecordDetail, getAdminRecords, gradeAdminRecord } from '../../api/exam'

const status = ref('PENDING_REVIEW')
const records = ref([])
const loading = ref(false)
const visible = ref(false)
const detail = ref(null)
const gradeForm = reactive({})

const load = async () => {
  loading.value = true
  try {
    const res = await getAdminRecords(status.value)
    records.value = res.data
  } finally {
    loading.value = false
  }
}

const statusText = (value) => {
  if (value === 'PENDING_REVIEW') return '待人工阅卷'
  if (value === 'SUBMITTED') return '已完成'
  return value
}

const handleExport = () => {
  exportRecords(status.value)
}

const openDetail = async (row) => {
  const res = await getAdminRecordDetail(row.id)
  detail.value = res.data
  Object.keys(gradeForm).forEach((key) => delete gradeForm[key])
  detail.value.questions
    .filter((question) => question.type === 'SUBJECTIVE')
    .forEach((question) => {
      gradeForm[question.id] = {
        questionId: question.id,
        score: question.earnedScore || 0,
        comment: question.comment || ''
      }
    })
  visible.value = true
}

const submitGrade = async () => {
  const grades = Object.values(gradeForm)
  await gradeAdminRecord(detail.value.record.id, { grades })
  ElMessage.success('评分已保存')
  visible.value = false
  load()
}

const makeup = async (examId) => {
  await ElMessageBox.confirm('系统会为该考试的不及格学生生成补考试卷，并发送站内信通知。', '生成补考', { type: 'warning' })
  const res = await generateMakeupExam(examId)
  ElMessage.success(`补考试卷已生成，已通知 ${res.data.notifiedStudents} 名学生`)
  load()
}

onMounted(load)
</script>

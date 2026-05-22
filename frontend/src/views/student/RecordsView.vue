<template>
  <section>
    <div class="section-head">
      <div>
        <h2>📊 成绩记录</h2>
        <p>查看历史考试提交状态、分数和阅卷详情。</p>
      </div>
      <el-button :icon="Refresh" @click="load" circle />
    </div>
    <el-table :data="records" stripe v-loading="loading" style="border-radius:12px;box-shadow:var(--shadow-sm);">
      <el-table-column prop="examId" label="考试ID" width="110" />
      <el-table-column label="开始时间" width="180">
        <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="提交时间" width="180">
        <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
      </el-table-column>
      <el-table-column label="得分" width="120">
        <template #default="{ row }">
          <span :class="row.failFlag === 1 ? 'wrong-text' : 'right-text'">{{ row.score }} 分</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PENDING_REVIEW' ? 'warning' : 'success'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/student/records/${row.id}`)">查看阅卷</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="!loading && records.length === 0" style="text-align:center;padding:60px 0;color:var(--text-secondary);">
      <div style="font-size:48px;margin-bottom:12px;">📝</div>
      <p>暂无考试记录</p>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { getMyRecords } from '../../api/exam'

const router = useRouter()
const records = ref([])
const loading = ref(false)

const formatTime = (t) => t ? t.replace('T', ' ').substring(0, 19) : ''

const load = async () => {
  loading.value = true
  try {
    const res = await getMyRecords()
    records.value = res.data
  } finally {
    loading.value = false
  }
}
const statusText = (status) => {
  if (status === 'PENDING_REVIEW') return '待人工阅卷'
  if (status === 'SUBMITTED') return '已完成'
  return status
}
onMounted(load)
</script>

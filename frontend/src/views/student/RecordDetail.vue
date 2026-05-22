<template>
  <section v-if="detail">
    <div class="section-head">
      <div>
        <h2>{{ detail.exam.title }} 阅卷详情</h2>
        <p>
          总分 {{ detail.record.score }}/{{ detail.exam.totalScore }}，
          客观题 {{ detail.objectiveScore }} 分，主观题 {{ detail.subjectiveScore }} 分
        </p>
      </div>
      <el-tag v-if="detail.record.status === 'PENDING_REVIEW'" type="warning">主观题待阅卷</el-tag>
      <el-tag v-else :type="detail.failed ? 'danger' : 'success'">{{ detail.failed ? '未及格' : '已及格' }}</el-tag>
    </div>

    <div class="question-list">
      <article v-for="(question, index) in detail.questions" :key="question.id" class="question-card">
        <div class="question-head">
          <strong>{{ index + 1 }}. {{ question.content }}</strong>
          <el-tag :type="tagType(question)">
            {{ scoreText(question) }}
          </el-tag>
        </div>
        <div class="review-block">
          <p><b>你的答案：</b>{{ question.userAnswer || '未作答' }}</p>
          <p v-if="detail.record.status === 'SUBMITTED' && question.correctAnswer"><b>正确答案：</b>{{ question.correctAnswer }}</p>
          <p v-if="question.pendingReview" class="warning-text">这道主观题正在等待老师评分。</p>
          <p v-else-if="question.correct === false" class="wrong-text">这题错了，请重点复习。</p>
          <p v-else-if="question.correct === true" class="right-text">回答正确。</p>
          <p v-if="detail.record.status === 'SUBMITTED' && question.analysis"><b>解析：</b>{{ question.analysis }}</p>
          <p v-if="detail.record.status === 'SUBMITTED' && question.comment"><b>老师评语：</b>{{ question.comment }}</p>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getRecordDetail } from '../../api/exam'

const route = useRoute()
const detail = ref(null)

const load = async () => {
  const res = await getRecordDetail(route.params.id)
  detail.value = res.data
}

const tagType = (question) => {
  if (question.pendingReview) return 'warning'
  if (question.correct === false) return 'danger'
  return 'success'
}

const scoreText = (question) => {
  if (question.pendingReview) return `待阅卷 / ${question.score} 分`
  return `${question.earnedScore}/${question.score} 分`
}

onMounted(load)
</script>

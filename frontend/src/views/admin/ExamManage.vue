<template>
  <section>
    <div class="section-head">
      <div>
        <h2>考试管理</h2>
        <p>创建考试并关联题库题目，发布后学生可进入答题。</p>
      </div>
      <div class="action-row">
        <el-button :icon="Upload" @click="openImport('json')">JSON 导入</el-button>
        <el-button :icon="Link" @click="openImport('url')">URL 导入</el-button>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增考试</el-button>
      </div>
    </div>
    <el-table :data="exams" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="考试名称" min-width="180" />
      <el-table-column prop="durationMinutes" label="时长" width="100" />
      <el-table-column prop="totalScore" label="总分" width="100" />
      <el-table-column prop="passScore" label="及格线" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="warning" @click="makeup(row.id)">生成补考</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="考试" width="780px">
      <el-form label-width="90px" :model="form">
        <el-form-item label="名称"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="时长"><el-input-number v-model="form.durationMinutes" :min="1" /> 分钟</el-form-item>
        <el-form-item label="及格线"><el-input-number v-model="form.passScore" :min="0" /> 分</el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="草稿" />
        </el-form-item>
        <el-form-item label="组卷方式">
          <el-radio-group v-model="form.mode">
            <el-radio-button label="MANUAL">手动选题</el-radio-button>
            <el-radio-button label="AUTO">自动抽题</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.mode === 'MANUAL'" label="题目">
          <el-select v-model="form.questionIds" multiple filterable placeholder="从题库选择题目" class="full-width">
            <el-option v-for="question in questions" :key="question.id" :label="question.content" :value="question.id" />
          </el-select>
        </el-form-item>

        <el-form-item v-else label="抽题规则">
          <div style="margin-bottom: 8px;">
            <el-button size="small" :icon="Plus" @click="addCategoryRule">添加分类抽题</el-button>
          </div>
          <div v-for="(rule, index) in categoryRules" :key="index" style="margin-bottom: 8px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
            <el-select v-model="rule.categoryId" placeholder="选择分类" style="width: 160px; margin-right: 8px;">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <span style="margin-right: 8px;">选择题</span>
            <el-input v-model="rule.singleCount" type="number" min="0" style="width: 80px;" />
            <span style="margin: 0 8px;">道，主观题</span>
            <el-input v-model="rule.subjectiveCount" type="number" min="0" style="width: 80px;" />
            <span style="margin: 0 8px;">道</span>
            <el-button link type="danger" size="small" @click="removeCategoryRule(index)">删除</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importVisible" title="导入考试" width="760px">
      <el-tabs v-model="importMode">
        <el-tab-pane label="JSON" name="json">
          <el-input v-model="importJson" type="textarea" :rows="14" placeholder='{"exams":[{"title":"Java 基础测试","description":"导入示例","durationMinutes":45,"passScore":60,"status":1,"questions":[{"type":"SINGLE","content":"Java 类关键字？","options":["A. class","B. import"],"answer":"A. class","score":10}]}]}' />
        </el-tab-pane>
        <el-tab-pane label="URL" name="url">
          <el-input v-model="importUrl" placeholder="https://example.com/exams.json" />
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport">开始导入</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, toRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Link, Plus, Upload } from '@element-plus/icons-vue'
import { deleteAdminExam, generateMakeupExam, getAdminExams, getCategories, getQuestions, importExamsJson, importExamsUrl, saveAdminExam } from '../../api/exam'

const exams = ref([])
const loading = ref(false)
const questions = ref([])
const categories = ref([])
const visible = ref(false)
const importVisible = ref(false)
const importMode = ref('json')
const importJson = ref('')
const importUrl = ref('')
const form = reactive(defaultForm())
const categoryRules = ref([])

function defaultForm() {
  return { id: null, title: '', description: '', durationMinutes: 60, passScore: 0, status: 0, mode: 'MANUAL', questionIds: [] }
}

const load = async () => {
  loading.value = true
  try {
    const [examRes, questionRes, categoryRes] = await Promise.all([getAdminExams(), getQuestions(), getCategories()])
    exams.value = examRes.data
    questions.value = questionRes.data
    categories.value = categoryRes.data
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, row ? { ...row } : defaultForm())
  categoryRules.value = []
  visible.value = true
}

const save = async () => {
  if (form.mode === 'AUTO' && categoryRules.value.length === 0) {
    ElMessage.warning('自动抽题模式下请至少添加一条抽题规则')
    return
  }
  const payload = { ...form }
  if (form.mode === 'AUTO') {
    payload.categoryQuestions = categoryRules.value.map(r => ({ ...r }))
  }
  await saveAdminExam(payload)
  ElMessage.success('考试已保存')
  visible.value = false
  load()
}

const addCategoryRule = () => {
  categoryRules.value.push(reactive({ categoryId: null, singleCount: 0, subjectiveCount: 0 }))
}

const removeCategoryRule = (index) => {
  categoryRules.value.splice(index, 1)
}

const remove = async (id) => {
  await ElMessageBox.confirm('确认删除这场考试？', '删除确认', { type: 'warning' })
  await deleteAdminExam(id)
  load()
}

const makeup = async (id) => {
  await ElMessageBox.confirm('系统将根据本场考试的不及格学生生成补考试卷，并发送站内信通知。', '生成补考', { type: 'warning' })
  const res = await generateMakeupExam(id)
  ElMessage.success(`补考试卷已生成，已通知 ${res.data.notifiedStudents} 名学生`)
  load()
}

const openImport = (mode) => {
  importMode.value = mode
  importVisible.value = true
}

const handleImport = async () => {
  try {
    const res = importMode.value === 'json'
      ? await importExamsJson(JSON.parse(importJson.value))
      : await importExamsUrl({ url: importUrl.value })
    ElMessage.success(`导入成功：${res.data.success} 场`)
    importVisible.value = false
    load()
  } catch (error) {
    if (error instanceof SyntaxError) {
      ElMessage.error('JSON 格式不正确')
    }
  }
}

onMounted(load)
</script>
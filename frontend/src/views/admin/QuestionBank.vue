<template>
  <section>
    <div class="section-head">
      <div>
        <h2>题库管理</h2>
        <p>维护客观选择题和主观大题，考试发布时从题库中选择题目。</p>
      </div>
      <div class="action-row">
        <el-select v-model="filterCategory" clearable placeholder="全部分类" style="width: 140px; margin-right: 8px;">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button :icon="FolderAdd" @click="catVisible = true">分类管理</el-button>
        <el-button :icon="Upload" @click="openImport('json')">JSON 导入</el-button>
        <el-button :icon="Link" @click="openImport('url')">URL 导入</el-button>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增题目</el-button>
      </div>
    </div>

    <el-table :data="filteredQuestions" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="分类" width="120">
        <template #default="{ row }">
          <el-popover trigger="click" placement="right" :width="160">
            <template #reference>
              <el-tag v-if="row.categoryName" type="info" style="cursor:pointer">{{ row.categoryName }}</el-tag>
              <span v-else style="color:#999;cursor:pointer">未分类</span>
            </template>
            <div style="display:flex;flex-direction:column;gap:6px;">
              <el-button v-for="c in categories" :key="c.id" size="small" @click="quickSetCategory(row.id, c.id)">
                {{ c.name }}
              </el-button>
              <el-button v-if="row.category" size="small" type="danger" plain @click="quickSetCategory(row.id, null)">
                清除分类
              </el-button>
            </div>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column label="类型" width="110">
        <template #default="{ row }">
          <el-tag :type="row.type === 'SUBJECTIVE' ? 'warning' : 'primary'">{{ row.type === 'SUBJECTIVE' ? '主观题' : '选择题' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="题干" min-width="220" show-overflow-tooltip />
      <el-table-column prop="answer" label="参考答案" min-width="160" show-overflow-tooltip />
      <el-table-column prop="score" label="分值" width="80" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="题目" width="720px">
      <el-form label-width="90px" :model="form">
        <el-form-item label="分类">
          <el-select v-model="form.category" clearable placeholder="选择分类（可选）" style="width: 100%;">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型">
          <el-radio-group v-model="form.type">
            <el-radio-button label="SINGLE">选择题</el-radio-button>
            <el-radio-button label="SUBJECTIVE">主观题</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题干"><el-input v-model="form.content" type="textarea" :rows="3" /></el-form-item>
        <el-form-item v-if="form.type !== 'SUBJECTIVE'" label="选项">
          <div class="option-editor">
            <el-input v-for="(_, index) in form.options" :key="index" v-model="form.options[index]" />
          </div>
        </el-form-item>
        <el-form-item :label="form.type === 'SUBJECTIVE' ? '参考答案' : '正确答案'">
          <el-input v-model="form.answer" :type="form.type === 'SUBJECTIVE' ? 'textarea' : 'text'" :rows="4" />
        </el-form-item>
        <el-form-item label="分值"><el-input-number v-model="form.score" :min="1" /></el-form-item>
        <el-form-item label="解析"><el-input v-model="form.analysis" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="catVisible" title="分类管理" width="520px">
      <div style="margin-bottom: 12px; display: flex; gap: 8px;">
        <el-input v-model="newCatName" placeholder="新分类名称" style="width: 160px;" />
        <el-input v-model="newCatDesc" placeholder="描述（可选）" style="flex: 1;" />
        <el-button type="primary" @click="addCategory">添加</el-button>
      </div>
      <el-table :data="categories" stripe>
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="danger" @click="removeCategory(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="importVisible" title="导入题库" width="720px">
      <el-tabs v-model="importMode">
        <el-tab-pane label="JSON" name="json">
          <el-input v-model="importJson" type="textarea" :rows="12" placeholder='{"questions":[{"type":"SINGLE","content":"题干","options":["A. 选项","B. 选项"],"answer":"A. 选项","score":5,"category":"Java 基础"},{"type":"SUBJECTIVE","content":"简答题","answer":"参考答案","score":20}]}' />
        </el-tab-pane>
        <el-tab-pane label="URL" name="url">
          <el-input v-model="importUrl" placeholder="https://example.com/questions.json" />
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
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { FolderAdd, Link, Plus, Upload } from '@element-plus/icons-vue'
import { deleteCategory, deleteQuestion, getCategories, getQuestions, importQuestionsJson, importQuestionsUrl, saveCategory, saveQuestion, updateQuestionCategory } from '../../api/exam'

const questions = ref([])
const categories = ref([])
const loading = ref(false)
const visible = ref(false)
const catVisible = ref(false)
const importVisible = ref(false)
const importMode = ref('json')
const importJson = ref('')
const importUrl = ref('')
const filterCategory = ref(null)
const newCatName = ref('')
const newCatDesc = ref('')
const form = reactive(defaultForm())

const filteredQuestions = computed(() => {
  if (!filterCategory.value) return questions.value
  return questions.value.filter(q => String(q.category) === String(filterCategory.value))
})

function defaultForm() {
  return { id: null, category: null, type: 'SINGLE', content: '', options: ['A. ', 'B. ', 'C. ', 'D. '], answer: '', score: 5, analysis: '' }
}

function reset(data = defaultForm()) {
  Object.assign(form, defaultForm(), data)
  if (typeof form.optionsJson === 'string') {
    try { form.options = JSON.parse(form.optionsJson) } catch { form.options = ['A. ', 'B. ', 'C. ', 'D. '] }
  }
  if (!form.options || form.options.length === 0) {
    form.options = ['A. ', 'B. ', 'C. ', 'D. ']
  }
  if (data.id && data.category !== null && data.category !== undefined) {
    form.category = String(data.category)
  }
}

const loadCategories = async () => {
  const res = await getCategories()
  categories.value = res.data
}

const load = async () => {
  loading.value = true
  try {
    const res = await getQuestions()
    questions.value = res.data.map(q => ({
      ...q,
      categoryName: q.category ? (categories.value.find(c => c.id === Number(q.category))?.name || '') : ''
    }))
  } finally {
    loading.value = false
  }
}

watch(categories, () => {
  questions.value = questions.value.map(q => ({
    ...q,
    categoryName: q.category ? (categories.value.find(c => c.id === Number(q.category))?.name || q.category) : ''
  }))
})

const openDialog = (row) => {
  reset(row ? { ...row } : defaultForm())
  visible.value = true
}

const save = async () => {
  const payload = { ...form }
  if (payload.type === 'SUBJECTIVE') {
    payload.options = []
  }
  await saveQuestion(payload)
  ElMessage.success('题目已保存')
  visible.value = false
  load()
}

const remove = async (id) => {
  await ElMessageBox.confirm('确认删除这道题？', '删除确认', { type: 'warning' })
  await deleteQuestion(id)
  load()
}

const quickSetCategory = async (questionId, categoryId) => {
  await updateQuestionCategory(questionId, categoryId ? String(categoryId) : null)
  ElMessage.success('分类已更新')
  load()
}

const addCategory = async () => {
  if (!newCatName.value.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  await saveCategory({ name: newCatName.value.trim(), description: newCatDesc.value.trim() })
  ElMessage.success('分类已添加')
  newCatName.value = ''
  newCatDesc.value = ''
  await loadCategories()
}

const removeCategory = async (id) => {
  await ElMessageBox.confirm('确认删除该分类？', '删除确认', { type: 'warning' })
  await deleteCategory(id)
  await loadCategories()
  if (filterCategory.value === id) {
    filterCategory.value = null
  }
}

const openImport = (mode) => {
  importMode.value = mode
  importVisible.value = true
}

const handleImport = async () => {
  try {
    const res = importMode.value === 'json'
      ? await importQuestionsJson(JSON.parse(importJson.value))
      : await importQuestionsUrl({ url: importUrl.value })
    ElMessage.success(`导入成功：${res.data.success} 条`)
    importVisible.value = false
    load()
  } catch (error) {
    if (error instanceof SyntaxError) {
      ElMessage.error('JSON 格式不正确')
    }
  }
}

onMounted(async () => {
  await loadCategories()
  await load()
})
</script>
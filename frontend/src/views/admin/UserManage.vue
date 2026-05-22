<template>
  <section>
    <div class="section-head">
      <div>
        <h2>考生用户管理</h2>
        <p>查看学生注册账号，维护手机号、邮箱和账号状态。</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>

    <el-table :data="students" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="username" label="登录账号" min-width="150" />
      <el-table-column prop="realName" label="姓名" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="150" />
      <el-table-column prop="email" label="邮箱号" min-width="190" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.enabled === 1 ? 'success' : 'danger'">{{ row.enabled === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="230">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="warning" @click="toggle(row)">{{ row.enabled === 1 ? '禁用' : '启用' }}</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="考生信息" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="登录账号"><el-input v-model="form.username" disabled /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { deleteStudent, getStudents, saveStudent } from '../../api/exam'

const students = ref([])
const loading = ref(false)
const visible = ref(false)
const form = reactive({})

const load = async () => {
  loading.value = true
  try {
    const res = await getStudents()
    students.value = res.data
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, row)
  visible.value = true
}

const save = async () => {
  if (!/^1\d{10}$/.test(form.phone)) {
    ElMessage.warning('手机号必须是 11 位')
    return
  }
  await saveStudent(form)
  ElMessage.success('考生信息已保存')
  visible.value = false
  load()
}

const toggle = async (row) => {
  await saveStudent({ ...row, enabled: row.enabled === 1 ? 0 : 1 })
  load()
}

const remove = async (id) => {
  await ElMessageBox.confirm('确认删除这个学生账号？', '删除确认', { type: 'warning' })
  await deleteStudent(id)
  load()
}

onMounted(load)
</script>

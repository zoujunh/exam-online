<template>
  <section>
    <div class="section-head">
      <div>
        <h2>📬 站内信</h2>
        <p>查看系统发送的考试和补考通知。</p>
      </div>
      <el-button :icon="Refresh" @click="load" circle />
    </div>
    <el-table :data="messages" stripe style="border-radius:12px;box-shadow:var(--shadow-sm);">
      <el-table-column label="标题" width="180">
        <template #default="{ row }">
          <span :style="{ fontWeight: row.readFlag === 0 ? 700 : 400 }">{{ row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="200" />
      <el-table-column label="时间" width="190">
        <template #default="{ row }">{{ row.createdAt?.replace('T', ' ').substring(0, 19) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.readFlag === 1 ? 'info' : 'danger'">{{ row.readFlag === 1 ? '已读' : '未读' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button link type="primary" :disabled="row.readFlag === 1" @click="markRead(row.id)">标为已读</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="messages.length === 0" style="text-align:center;padding:60px 0;color:var(--text-secondary);">
      <div style="font-size:48px;margin-bottom:12px;">🔔</div>
      <p>暂无消息</p>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getMessages, readMessage } from '../../api/exam'

const messages = ref([])

const load = async () => {
  const res = await getMessages()
  messages.value = res.data
}

const markRead = async (id) => {
  await readMessage(id)
  load()
}

onMounted(load)
</script>

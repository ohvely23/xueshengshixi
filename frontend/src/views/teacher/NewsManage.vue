<template>
  <div class="page-container">
    <el-card>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>发布新闻
      </el-button>
      
      <el-table :data="newsList" style="margin-top: 20px">
        <el-table-column prop="title" label="标题" width="300" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ getNewsType(row.newsType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100" />
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadNews"
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" @close="resetForm">
      <el-form :model="newsForm" :rules="newsRules" ref="newsFormRef" label-width="100px">
        <el-form-item label="新闻标题" prop="title">
          <el-input v-model="newsForm.title" placeholder="请输入新闻标题" />
        </el-form-item>
        <el-form-item label="新闻类型" prop="newsType">
          <el-select v-model="newsForm.newsType" placeholder="请选择类型" style="width: 100%">
            <el-option label="招聘推荐" :value="1" />
            <el-option label="实习指导" :value="2" />
            <el-option label="通知公告" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="新闻内容" prop="content">
          <el-input
            v-model="newsForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入新闻内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getNewsList, createNews, updateNews, deleteNews } from '@/api/news'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const newsList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const newsFormRef = ref(null)

const newsForm = reactive({
  id: null,
  title: '',
  newsType: 1,
  content: ''
})

const newsRules = {
  title: [
    { required: true, message: '请输入新闻标题', trigger: 'blur' },
    { min: 5, message: '标题至少5个字', trigger: 'blur' }
  ],
  newsType: [
    { required: true, message: '请选择新闻类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入新闻内容', trigger: 'blur' },
    { min: 20, message: '内容至少20个字', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑新闻' : '发布新闻')

onMounted(() => {
  loadNews()
})

const loadNews = async () => {
  try {
    const res = await getNewsList({
      current: pagination.current,
      size: pagination.size,
      publisherId: userStore.userInfo.userId
    })
    newsList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载新闻列表失败：', error)
  }
}

const getNewsType = (type) => {
  return { 1: '招聘推荐', 2: '实习指导', 3: '通知公告' }[type]
}

const showAddDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(newsForm, {
    id: row.id,
    title: row.title,
    newsType: row.newsType,
    content: row.content
  })
  dialogVisible.value = true
}

const resetForm = () => {
  if (newsFormRef.value) {
    newsFormRef.value.resetFields()
  }
  Object.assign(newsForm, {
    id: null,
    title: '',
    newsType: 1,
    content: ''
  })
}

const handleSubmit = async () => {
  if (!newsFormRef.value) return
  
  await newsFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateNews(newsForm.id, newsForm)
          ElMessage.success('更新成功')
        } else {
          await createNews(newsForm)
          ElMessage.success('发布成功')
        }
        dialogVisible.value = false
        loadNews()
      } catch (error) {
        console.error('操作失败：', error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该新闻吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteNews(row.id)
      ElMessage.success('删除成功')
      loadNews()
    } catch (error) {
      console.error('删除失败：', error)
    }
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

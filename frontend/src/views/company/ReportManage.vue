<template>
  <div class="page-container">
    <el-card>
      <el-table :data="reportList">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="title" label="周报标题" width="180" show-overflow-tooltip />
        <el-table-column label="周期" width="200">
          <template #default="{ row }">
            {{ row.weekStartDate }} ~ {{ row.weekEndDate }}
          </template>
        </el-table-column>
        <el-table-column prop="workContent" label="工作内容" width="180" show-overflow-tooltip />
        <el-table-column prop="gains" label="收获体会" width="180" show-overflow-tooltip />
        <el-table-column prop="problems" label="遇到的问题" width="150" show-overflow-tooltip />
        <el-table-column prop="nextWeekPlan" label="下周计划" width="150" show-overflow-tooltip />
        <el-table-column prop="teacherComment" label="导师评语" width="150" show-overflow-tooltip />
        <el-table-column prop="companyComment" label="企业评价" width="150" show-overflow-tooltip />
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="addComment(row)">
              {{ row.companyComment ? '修改评价' : '添加评价' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadReports"
        />
      </div>
    </el-card>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="commentDialogVisible" title="周报详情与评价" width="800px" @close="resetCommentForm">
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="学生姓名">{{ currentReport.studentName }}</el-descriptions-item>
        <el-descriptions-item label="周报标题">{{ currentReport.title }}</el-descriptions-item>
        <el-descriptions-item label="周期" :span="2">
          {{ currentReport.weekStartDate }} ~ {{ currentReport.weekEndDate }}
        </el-descriptions-item>
        <el-descriptions-item label="工作内容" :span="2">
          <div style="white-space: pre-wrap">{{ currentReport.workContent || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="收获体会" :span="2">
          <div style="white-space: pre-wrap">{{ currentReport.gains || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="遇到的问题" :span="2">
          <div style="white-space: pre-wrap">{{ currentReport.problems || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="下周计划" :span="2">
          <div style="white-space: pre-wrap">{{ currentReport.nextWeekPlan || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="导师评语" :span="2">
          <div style="white-space: pre-wrap">{{ currentReport.teacherComment || '暂无评语' }}</div>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef" label-width="100px">
        <el-form-item label="企业评价" prop="comment">
          <el-input
            v-model="commentForm.comment"
            type="textarea"
            :rows="6"
            placeholder="请输入对该周报的评价"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitComment">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReportsByCompany, addCompanyComment } from '@/api/report'
import { getCurrentCompany } from '@/api/company'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const reportList = ref([])
const commentDialogVisible = ref(false)
const commentFormRef = ref(null)
const currentReport = ref({})
const companyId = ref(null)

const commentForm = reactive({
  comment: ''
})

const commentRules = {
  comment: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

onMounted(async () => {
  await loadCompanyInfo()
  loadReports()
})

const loadCompanyInfo = async () => {
  try {
    const res = await getCurrentCompany()
    companyId.value = res.data.id
  } catch (error) {
    console.error('加载企业信息失败：', error)
  }
}

const loadReports = async () => {
  if (!companyId.value) return
  
  try {
    const res = await getReportsByCompany({
      companyId: companyId.value,
      current: pagination.current,
      size: pagination.size
    })
    reportList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载周报列表失败：', error)
  }
}

const addComment = (row) => {
  currentReport.value = { ...row }
  commentForm.comment = row.companyComment || ''
  commentDialogVisible.value = true
}

const resetCommentForm = () => {
  if (commentFormRef.value) {
    commentFormRef.value.resetFields()
  }
  commentForm.comment = ''
  currentReport.value = {}
}

const handleSubmitComment = async () => {
  if (!commentFormRef.value) return
  
  await commentFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await addCompanyComment(currentReport.value.id, commentForm.comment)
        ElMessage.success('评价提交成功')
        commentDialogVisible.value = false
        loadReports()
      } catch (error) {
        console.error('提交评价失败：', error)
      }
    }
  })
}
</script>

<style scoped lang="scss">
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

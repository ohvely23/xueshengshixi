<template>
  <div class="page-container">
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="已查看" name="1" />
        <el-tab-pane label="面试通知" name="2" />
        <el-tab-pane label="已录用" name="3" />
        <el-tab-pane label="已拒绝" name="4" />
        <el-tab-pane label="实习结束待确认" name="5" />
        <el-tab-pane label="实习已完成" name="6" />
      </el-tabs>
      
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="positionName" label="申请岗位" width="180" />
        <el-table-column prop="coverLetter" label="求职信" show-overflow-tooltip />
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350">
          <template #default="{ row }">
            <!-- 所有状态都可以查看详情 -->
            <el-button size="small" type="info" @click="handleViewDetail(row)">查看详情</el-button>
            
            <!-- 待审核状态：可以查看、面试、录用、拒绝 -->
            <template v-if="row.status === 0">
              <el-button size="small" @click="handleView(row)">标记已读</el-button>
              <el-button size="small" type="success" @click="handleInterview(row)">面试通知</el-button>
              <el-button size="small" type="primary" @click="handleHire(row)">录用</el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            
            <!-- 已查看状态：可以面试、录用、拒绝 -->
            <template v-else-if="row.status === 1">
              <el-button size="small" type="success" @click="handleInterview(row)">面试通知</el-button>
              <el-button size="small" type="primary" @click="handleHire(row)">录用</el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            
            <!-- 面试通知状态：可以录用、拒绝 -->
            <template v-else-if="row.status === 2">
              <el-button size="small" type="primary" @click="handleHire(row)">录用</el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            
            <!-- 已录用状态：可以结束实习 -->
            <template v-else-if="row.status === 3">
              <el-button size="small" type="warning" @click="handleEndInternship(row)">结束实习</el-button>
            </template>
            
            <!-- 已拒绝状态：无操作 -->
            <template v-else-if="row.status === 4">
              <el-tag type="info">已拒绝</el-tag>
            </template>
            
            <!-- 实习结束待确认状态：等待导师确认 -->
            <template v-else-if="row.status === 5">
              <el-tag type="warning">等待导师确认</el-tag>
            </template>
            
            <!-- 实习已完成状态：已完成 -->
            <template v-else-if="row.status === 6">
              <el-tag type="success">实习已完成</el-tag>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 申请详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="申请详情" width="70%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学生姓名">{{ currentDetail.studentName }}</el-descriptions-item>
        <el-descriptions-item label="申请岗位">{{ currentDetail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="求职信" :span="2">
          <div style="white-space: pre-wrap;">{{ currentDetail.coverLetter }}</div>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">导师信息</el-divider>
      <el-descriptions v-if="currentDetail.teacherInfo" :column="2" border>
        <el-descriptions-item label="导师姓名">{{ currentDetail.teacherInfo.teacherName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentDetail.teacherInfo.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱" :span="2">{{ currentDetail.teacherInfo.email }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="暂无导师信息" />
      
      <el-divider content-position="left">导师对学生的评价</el-divider>
      <el-table v-if="currentDetail.teacherEvaluations && currentDetail.teacherEvaluations.length > 0" 
                :data="currentDetail.teacherEvaluations" 
                style="width: 100%">
        <el-table-column prop="evaluatorName" label="评价人" width="120" />
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无导师评价" />
      
      <el-divider content-position="left">学生对导师的评价</el-divider>
      <el-table v-if="currentDetail.studentEvaluations && currentDetail.studentEvaluations.length > 0" 
                :data="currentDetail.studentEvaluations" 
                style="width: 100%">
        <el-table-column prop="evaluatedName" label="被评价导师" width="120" />
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无学生评价" />
      
      <el-divider content-position="left">前企业对学生的评价</el-divider>
      <el-table v-if="currentDetail.companyEvaluations && currentDetail.companyEvaluations.length > 0" 
                :data="currentDetail.companyEvaluations" 
                style="width: 100%">
        <el-table-column prop="evaluatorName" label="评价企业" width="150" />
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无企业评价（首次求职）" />
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 结束实习并评价对话框 -->
    <el-dialog v-model="evaluationDialogVisible" title="结束实习并评价学生" width="600px" @close="resetEvaluationForm">
      <el-form :model="evaluationForm" :rules="evaluationRules" ref="evaluationFormRef" label-width="100px">
        <el-form-item label="学生姓名">
          <el-input :value="currentApplication.studentName" disabled />
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="evaluationForm.rating" :texts="['很差', '较差', '一般', '满意', '非常满意']" show-text />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="evaluationForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入对该学生实习期间的评价，包括工作态度、专业能力、团队协作等方面"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEndInternship">提交评价并结束实习</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getApplicationsByCompany, updateApplicationStatus, getApplicationDetail } from '@/api/application'
import { getCurrentCompany } from '@/api/company'
import { createEvaluation } from '@/api/evaluation'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()
const activeTab = ref('0')
const applicationList = ref([])
const companyId = ref(null)
const detailDialogVisible = ref(false)
const evaluationDialogVisible = ref(false)
const evaluationFormRef = ref(null)
const currentApplication = ref({})
const currentDetail = ref({
  studentName: '',
  positionName: '',
  coverLetter: '',
  createTime: '',
  teacherInfo: null,
  teacherEvaluations: [],
  studentEvaluations: [],
  companyEvaluations: []
})

const evaluationForm = reactive({
  rating: 5,
  content: ''
})

const evaluationRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

onMounted(async () => {
  await loadCompanyInfo()
  loadApplications()
})

const loadCompanyInfo = async () => {
  try {
    const res = await getCurrentCompany()
    companyId.value = res.data.id
  } catch (error) {
    console.error('加载企业信息失败：', error)
  }
}

const loadApplications = async () => {
  if (!companyId.value) return
  
  try {
    const res = await getApplicationsByCompany({
      companyId: companyId.value,
      status: Number(activeTab.value)
    })
    applicationList.value = res.data.records
  } catch (error) {
    console.error('加载申请列表失败：', error)
  }
}

const handleTabChange = () => {
  loadApplications()
}

const handleViewDetail = async (row) => {
  try {
    // 获取申请详情
    const detailRes = await getApplicationDetail(row.id)
    currentDetail.value = detailRes.data
    detailDialogVisible.value = true
    
    // 如果是待审核状态，自动标记为已查看
    if (row.status === 0) {
      await updateApplicationStatus(row.id, 1, '')
      loadApplications()
    }
  } catch (error) {
    console.error('加载详情失败：', error)
    ElMessage.error('加载详情失败')
  }
}

const handleView = async (row) => {
  try {
    // 将状态从待审核改为已查看
    await updateApplicationStatus(row.id, 1, '')
    ElMessage.success('已标记为已查看')
    loadApplications()
  } catch (error) {
    console.error('操作失败：', error)
  }
}

const handleInterview = async (row) => {
  try {
    await updateApplicationStatus(row.id, 2, '请于XX时间来公司面试')
    ElMessage.success('面试通知已发送')
    loadApplications()
  } catch (error) {
    console.error('操作失败：', error)
  }
}

const handleHire = async (row) => {
  ElMessageBox.confirm('确定录用该学生吗？', '提示', {
    type: 'success'
  }).then(async () => {
    try {
      await updateApplicationStatus(row.id, 3, '恭喜您被录用！')
      ElMessage.success('录用成功')
      loadApplications()
    } catch (error) {
      console.error('操作失败：', error)
    }
  })
}

const handleReject = async (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async ({ value }) => {
    try {
      await updateApplicationStatus(row.id, 4, value || '很抱歉，您的申请未通过')
      ElMessage.success('已拒绝')
      loadApplications()
    } catch (error) {
      console.error('操作失败：', error)
    }
  })
}

const handleEndInternship = (row) => {
  currentApplication.value = row
  evaluationDialogVisible.value = true
}

const resetEvaluationForm = () => {
  if (evaluationFormRef.value) {
    evaluationFormRef.value.resetFields()
  }
  evaluationForm.rating = 5
  evaluationForm.content = ''
}

const submitEndInternship = async () => {
  if (!evaluationFormRef.value) return

  await evaluationFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 1. 先创建对学生的评价
        await createEvaluation({
          evaluatedId: currentApplication.value.studentId,
          evaluationType: 3, // 企业评价学生
          rating: evaluationForm.rating,
          content: evaluationForm.content,
          relatedId: companyId.value // 关联企业ID
        })
        
        // 2. 更新申请状态为"实习结束待确认"
        await updateApplicationStatus(currentApplication.value.id, 5, '实习结束，等待导师确认')
        
        ElMessage.success('评价提交成功，已通知导师确认')
        evaluationDialogVisible.value = false
        loadApplications()
      } catch (error) {
        console.error('操作失败：', error)
        ElMessage.error(error.response?.data?.message || '操作失败，请稍后重试')
      }
    }
  })
}
</script>


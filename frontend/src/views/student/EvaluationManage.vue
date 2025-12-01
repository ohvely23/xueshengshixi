<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>评价导师</span>
      </template>

      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="导师姓名">{{ teacherInfo.teacherName || '暂无导师' }}</el-descriptions-item>
        <el-descriptions-item label="职称">{{ teacherInfo.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ teacherInfo.department || '-' }}</el-descriptions-item>
        <el-descriptions-item label="专业领域">{{ teacherInfo.expertise || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-button v-if="teacherInfo.teacherId" type="primary" @click="openEvaluationDialog">
        {{ hasEvaluated ? '修改评价' : '评价导师' }}
      </el-button>
      <el-empty v-else description="您还没有分配导师" />

      <!-- 我的评价历史 -->
      <el-divider v-if="evaluationList.length > 0">评价历史</el-divider>
      <el-table v-if="evaluationList.length > 0" :data="evaluationList" style="width: 100%; margin-top: 20px">
        <el-table-column prop="rating" label="评分" width="100">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 评价对话框 -->
    <el-dialog v-model="dialogVisible" title="评价导师" width="600px" @close="resetForm">
      <el-form :model="evaluationForm" :rules="evaluationRules" ref="evaluationFormRef" label-width="100px">
        <el-form-item label="导师姓名">
          <el-input v-model="teacherInfo.teacherName" disabled />
        </el-form-item>
        <el-form-item label="评分" prop="score">
          <el-rate v-model="evaluationForm.score" :texts="['很差', '较差', '一般', '满意', '非常满意']" show-text />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="evaluationForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入对导师的评价，包括指导质量、沟通效果、专业水平等方面"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUserProfile } from '@/api/user'
import { createEvaluation, updateEvaluation, getEvaluationsByEvaluator } from '@/api/evaluation'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()
const dialogVisible = ref(false)
const evaluationFormRef = ref(null)
const hasEvaluated = ref(false)
const currentEvaluationId = ref(null)  // 当前编辑的评价ID

const teacherInfo = reactive({
  teacherId: null,
  teacherName: '',
  title: '',
  department: '',
  expertise: ''
})

const evaluationForm = reactive({
  score: 5,
  content: ''
})

const evaluationRules = {
  score: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

const evaluationList = ref([])

onMounted(() => {
  loadTeacherInfo()
  loadEvaluations()
})

const loadTeacherInfo = async () => {
  try {
    const res = await getUserProfile()
    if (res.data.teacherId) {
      teacherInfo.teacherId = res.data.teacherId
      teacherInfo.teacherName = res.data.teacherName
      teacherInfo.title = res.data.title || '-'
      teacherInfo.department = res.data.department || '-'
      teacherInfo.expertise = res.data.expertise || '-'
    }
  } catch (error) {
    console.error('加载导师信息失败：', error)
  }
}

const loadEvaluations = async () => {
  try {
    const res = await getEvaluationsByEvaluator(
      userStore.userInfo.userId,
      2 // 学生评价导师
    )
    evaluationList.value = res.data || []
    hasEvaluated.value = evaluationList.value.length > 0
  } catch (error) {
    console.error('加载评价历史失败：', error)
  }
}

const openEvaluationDialog = () => {
  // 如果已经有评价，加载最新的评价内容
  if (hasEvaluated.value && evaluationList.value.length > 0) {
    const latestEvaluation = evaluationList.value[0]  // 假设列表按时间倒序
    currentEvaluationId.value = latestEvaluation.id
    evaluationForm.score = latestEvaluation.rating || 5
    evaluationForm.content = latestEvaluation.content || ''
  } else {
    currentEvaluationId.value = null
    evaluationForm.score = 5
    evaluationForm.content = ''
  }
  dialogVisible.value = true
}

const resetForm = () => {
  if (evaluationFormRef.value) {
    evaluationFormRef.value.resetFields()
  }
  currentEvaluationId.value = null
  evaluationForm.score = 5
  evaluationForm.content = ''
}

const submitEvaluation = async () => {
  if (!evaluationFormRef.value) return

  await evaluationFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const evaluationData = {
          evaluatedId: teacherInfo.teacherId,
          evaluationType: 2, // 学生评价导师
          rating: evaluationForm.score,  // 前端用score，后端用rating
          content: evaluationForm.content
        }
        
        if (currentEvaluationId.value) {
          // 修改已有评价
          await updateEvaluation(currentEvaluationId.value, evaluationData)
          ElMessage.success('评价修改成功')
        } else {
          // 创建新评价
          await createEvaluation(evaluationData)
          ElMessage.success('评价提交成功')
        }
        
        dialogVisible.value = false
        loadEvaluations()
      } catch (error) {
        console.error('提交评价失败：', error)
        ElMessage.error(error.response?.data?.message || '提交评价失败，请稍后重试')
      }
    }
  })
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
}
</style>


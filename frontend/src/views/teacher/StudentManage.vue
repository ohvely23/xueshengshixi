<template>
  <div class="page-container">
    <el-card>
      <el-table :data="studentList">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="major" label="专业" width="180" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="实习状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.internshipStatus)">
              {{ getStatusText(row.internshipStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button size="small" type="success" @click="viewReports(row)">查看周报</el-button>
            <el-button size="small" type="primary" @click="evaluate(row)">评价</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadStudents"
        />
      </div>
    </el-card>
    
    <!-- 学生详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="学生详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ studentDetail.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ studentDetail.realName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ studentDetail.gender === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ studentDetail.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱" :span="2">{{ studentDetail.email }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ studentDetail.major }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ studentDetail.className }}</el-descriptions-item>
        <el-descriptions-item label="入学年份">{{ studentDetail.enrollmentYear }}</el-descriptions-item>
        <el-descriptions-item label="实习状态">
          <el-tag :type="getStatusType(studentDetail.internshipStatus)">
            {{ getStatusText(studentDetail.internshipStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 周报列表对话框 -->
    <el-dialog v-model="reportsDialogVisible" title="学生周报列表" width="90%">
      <el-table :data="reportsList" style="width: 100%">
        <el-table-column prop="title" label="周报标题" width="200" show-overflow-tooltip />
        <el-table-column prop="workContent" label="本周工作" width="200" show-overflow-tooltip />
        <el-table-column prop="gains" label="收获体会" width="200" show-overflow-tooltip />
        <el-table-column prop="problems" label="遇到的问题" width="150" show-overflow-tooltip />
        <el-table-column prop="nextWeekPlan" label="下周计划" width="150" show-overflow-tooltip />
        <el-table-column label="周报时间" width="200">
          <template #default="{ row }">
            {{ row.weekStartDate }} 至 {{ row.weekEndDate }}
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="teacherComment" label="导师评语" width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="commentReport(row)">
              {{ row.teacherComment ? '修改评语' : '添加评语' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button type="primary" @click="reportsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 周报评语对话框 -->
    <el-dialog v-model="commentDialogVisible" title="添加导师评语" width="600px">
      <el-form :model="commentForm" ref="commentFormRef" label-width="100px">
        <el-form-item label="周报标题">
          <el-input :value="currentReport.title" disabled />
        </el-form-item>
        <el-form-item label="导师评语" prop="teacherComment">
          <el-input
            v-model="commentForm.teacherComment"
            type="textarea"
            :rows="6"
            placeholder="请输入对该周报的评价和建议"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComment">提交</el-button>
      </template>
    </el-dialog>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="evaluateDialogVisible" title="评价学生" width="600px" @close="resetEvaluateForm">
      <el-form :model="evaluateForm" :rules="evaluateRules" ref="evaluateFormRef" label-width="100px">
        <el-form-item label="学生姓名">
          <el-input :value="currentStudent.realName" disabled />
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="evaluateForm.rating" show-text />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="evaluateForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入评价内容"
          />
        </el-form-item>
        <el-form-item label="是否匿名" prop="isAnonymous">
          <el-switch v-model="evaluateForm.isAnonymous" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEvaluateSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStudentList } from '@/api/student'
import { createEvaluation } from '@/api/evaluation'
import { getReportsByStudent, addTeacherComment } from '@/api/report'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const studentList = ref([])
const detailDialogVisible = ref(false)
const evaluateDialogVisible = ref(false)
const reportsDialogVisible = ref(false)
const commentDialogVisible = ref(false)
const reportsList = ref([])
const studentDetail = ref({})
const currentStudent = ref({})
const currentReport = ref({})
const evaluateFormRef = ref(null)
const commentFormRef = ref(null)

const evaluateForm = reactive({
  rating: 5,
  content: '',
  isAnonymous: false
})

const commentForm = reactive({
  teacherComment: ''
})

const evaluateRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadStudents()
})

const loadStudents = async () => {
  try {
    const res = await getStudentList({
      current: pagination.current,
      size: pagination.size,
      teacherId: userStore.userInfo.userId
    })
    studentList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载学生列表失败：', error)
  }
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'primary', 2: 'success' }[status]
}

const getStatusText = (status) => {
  return { 0: '未开始', 1: '实习中', 2: '已完成' }[status]
}

const viewDetail = (row) => {
  studentDetail.value = { ...row }
  detailDialogVisible.value = true
}

const viewReports = async (row) => {
  try {
    const res = await getReportsByStudent({
      studentId: row.id,
      current: 1,
      size: 100
    })
    reportsList.value = res.data.records || []
    reportsDialogVisible.value = true
  } catch (error) {
    console.error('加载周报失败：', error)
    ElMessage.error('加载周报失败')
  }
}

const evaluate = (row) => {
  currentStudent.value = row
  evaluateDialogVisible.value = true
}

const resetEvaluateForm = () => {
  if (evaluateFormRef.value) {
    evaluateFormRef.value.resetFields()
  }
  Object.assign(evaluateForm, {
    rating: 5,
    content: '',
    isAnonymous: false
  })
}

const handleEvaluateSubmit = async () => {
  if (!evaluateFormRef.value) return
  
  await evaluateFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await createEvaluation({
          evaluatorId: userStore.userInfo.userId,
          evaluatedId: currentStudent.value.userId,
          evaluationType: 1, // 导师评价学生
          relatedId: currentStudent.value.id,
          rating: evaluateForm.rating,
          content: evaluateForm.content,
          isAnonymous: evaluateForm.isAnonymous ? 1 : 0
        })
        ElMessage.success('评价提交成功')
        evaluateDialogVisible.value = false
      } catch (error) {
        console.error('提交评价失败：', error)
      }
    }
  })
}

const commentReport = (row) => {
  currentReport.value = row
  commentForm.teacherComment = row.teacherComment || ''
  commentDialogVisible.value = true
}

const submitComment = async () => {
  if (!commentForm.teacherComment || commentForm.teacherComment.trim() === '') {
    ElMessage.warning('请输入评语内容')
    return
  }
  
  try {
    await addTeacherComment(currentReport.value.id, commentForm.teacherComment)
    ElMessage.success('评语提交成功')
    commentDialogVisible.value = false
    // 重新加载周报列表
    const res = await getReportsByStudent({
      studentId: currentReport.value.studentId,
      current: 1,
      size: 100
    })
    reportsList.value = res.data.records || []
  } catch (error) {
    console.error('提交评语失败：', error)
    ElMessage.error('提交失败，请稍后重试')
  }
}
</script>

<style scoped lang="scss">
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

<template>
  <div class="page-container">
    <el-card>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>创建实习计划
      </el-button>
      
      <el-table :data="planList" style="margin-top: 20px">
        <el-table-column prop="planName" label="计划名称" width="200" />
        <el-table-column prop="studentName" label="学生" width="120" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column label="进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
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
          @current-change="loadPlans"
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form :model="planForm" :rules="planRules" ref="planFormRef" label-width="100px">
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="planForm.planName" placeholder="请输入计划名称" />
        </el-form-item>
        <el-form-item label="选择学生" prop="studentId">
          <el-select v-model="planForm.studentId" placeholder="请选择学生" filterable style="width: 100%">
            <el-option
              v-for="student in studentList"
              :key="student.id"
              :label="student.realName"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker
                v-model="planForm.startDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker
                v-model="planForm.endDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="计划目标" prop="targets">
          <el-input v-model="planForm.targets" type="textarea" :rows="4" placeholder="请输入计划目标" />
        </el-form-item>
        <el-form-item label="计划内容" prop="planContent">
          <el-input v-model="planForm.planContent" type="textarea" :rows="5" placeholder="请输入计划内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getPlanList, createPlan, updatePlan, deletePlan } from '@/api/plan'
import { getStudentList } from '@/api/student'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const planList = ref([])
const studentList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const planFormRef = ref(null)

const planForm = reactive({
  id: null,
  planName: '',
  studentId: null,
  startDate: '',
  endDate: '',
  targets: '',
  planContent: ''
})

const planRules = {
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  targets: [{ required: true, message: '请输入计划目标', trigger: 'blur' }],
  planContent: [{ required: true, message: '请输入计划内容', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑实习计划' : '创建实习计划')

onMounted(() => {
  loadPlans()
  loadStudents()
})

const loadPlans = async () => {
  try {
    const res = await getPlanList({
      current: pagination.current,
      size: pagination.size,
      teacherId: userStore.userInfo.userId
    })
    planList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载计划列表失败：', error)
  }
}

const loadStudents = async () => {
  try {
    const res = await getStudentList({
      teacherId: userStore.userInfo.userId,
      current: 1,
      size: 100
    })
    studentList.value = res.data.records
  } catch (error) {
    console.error('加载学生列表失败：', error)
  }
}

const getStatusType = (status) => {
  return { 0: 'info', 1: 'primary', 2: 'success', 3: 'warning', 4: 'success' }[status]
}

const getStatusText = (status) => {
  return { 0: '未开始', 1: '进行中', 2: '超前', 3: '落后', 4: '已完成' }[status]
}

const showAddDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(planForm, {
    id: row.id,
    planName: row.planName,
    studentId: row.studentId,
    startDate: row.startDate,
    endDate: row.endDate,
    targets: row.targets,
    planContent: row.planContent
  })
  dialogVisible.value = true
}

const resetForm = () => {
  if (planFormRef.value) {
    planFormRef.value.resetFields()
  }
  Object.assign(planForm, {
    id: null,
    planName: '',
    studentId: null,
    startDate: '',
    endDate: '',
    targets: '',
    planContent: ''
  })
}

const handleSubmit = async () => {
  if (!planFormRef.value) return
  
  await planFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const submitData = {
          ...planForm,
          teacherId: userStore.userInfo.userId
        }
        if (isEdit.value) {
          await updatePlan(planForm.id, submitData)
          ElMessage.success('更新成功')
        } else {
          await createPlan(submitData)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadPlans()
      } catch (error) {
        console.error('操作失败：', error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该计划吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deletePlan(row.id)
      ElMessage.success('删除成功')
      loadPlans()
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

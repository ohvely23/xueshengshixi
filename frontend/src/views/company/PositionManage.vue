<template>
  <div class="page-container">
    <el-card>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>发布岗位
      </el-button>
      
      <el-table :data="positionList" style="width: 100%; margin-top: 20px">
        <el-table-column prop="positionName" label="岗位名称" width="180" />
        <el-table-column prop="workLocation" label="工作地点" width="120" />
        <el-table-column prop="salaryRange" label="薪资范围" width="150" />
        <el-table-column label="招聘进度" width="150">
          <template #default="{ row }">
            {{ row.hiredNumber }} / {{ row.recruitNumber }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)" :disabled="row.status === 2">编辑</el-button>
            <el-button 
              v-if="row.status !== 2"
              size="small" 
              type="warning" 
              @click="handleStatus(row)"
            >
              {{ row.status === 0 ? '暂停' : '启用' }}
            </el-button>
            <el-button 
              v-if="row.status !== 2"
              size="small" 
              type="danger" 
              @click="handleDelete(row)"
            >
              下架
            </el-button>
            <el-button 
              v-if="row.status === 2"
              size="small" 
              type="success" 
              @click="handleRelist(row)"
            >
              重新上架
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="resetForm">
      <el-form :model="positionForm" :rules="positionRules" ref="positionFormRef" label-width="100px">
        <el-form-item label="岗位名称" prop="positionName">
          <el-input v-model="positionForm.positionName" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-form-item label="岗位类型" prop="positionType">
          <el-input v-model="positionForm.positionType" placeholder="如：技术类、市场类等" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资范围" prop="salaryRange">
              <el-input v-model="positionForm.salaryRange" placeholder="如：5000-8000元/月" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作地点" prop="workLocation">
              <el-input v-model="positionForm.workLocation" placeholder="请输入工作地点" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="岗位要求" prop="requirements">
          <el-input
            v-model="positionForm.requirements"
            type="textarea"
            :rows="4"
            placeholder="请输入岗位要求"
          />
        </el-form-item>
        <el-form-item label="岗位职责" prop="responsibilities">
          <el-input
            v-model="positionForm.responsibilities"
            type="textarea"
            :rows="5"
            placeholder="请输入岗位职责"
          />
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
import { getPositionList, updatePositionStatus, deletePosition, createPosition, updatePosition } from '@/api/position'
import { getCurrentCompany } from '@/api/company'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const positionList = ref([])
const companyId = ref(null)

onMounted(async () => {
  await loadCompanyInfo()
  loadPositions()
})

const loadCompanyInfo = async () => {
  try {
    const res = await getCurrentCompany()
    companyId.value = res.data.id
  } catch (error) {
    console.error('加载企业信息失败：', error)
  }
}

const loadPositions = async () => {
  if (!companyId.value) {
    return
  }
  
  try {
    const res = await getPositionList({
      companyId: companyId.value,
      status: -1, // -1 表示显示所有状态（包括已下架）
      current: 1,
      size: 100
    })
    positionList.value = res.data.records || []
  } catch (error) {
    console.error('加载岗位列表失败：', error)
  }
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const positionFormRef = ref(null)

const positionForm = reactive({
  id: null,
  positionName: '',
  positionType: '',
  salaryRange: '',
  workLocation: '',
  requirements: '',
  responsibilities: ''
})

const positionRules = {
  positionName: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  positionType: [{ required: true, message: '请输入岗位类型', trigger: 'blur' }],
  salaryRange: [{ required: true, message: '请输入薪资范围', trigger: 'blur' }],
  workLocation: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  requirements: [{ required: true, message: '请输入岗位要求', trigger: 'blur' }],
  responsibilities: [{ required: true, message: '请输入岗位职责', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑岗位' : '发布岗位')

const showAddDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(positionForm, {
    id: row.id,
    positionName: row.positionName,
    positionType: row.positionType,
    salaryRange: row.salaryRange,
    workLocation: row.workLocation,
    requirements: row.requirements,
    responsibilities: row.responsibilities
  })
  dialogVisible.value = true
}

const resetForm = () => {
  if (positionFormRef.value) {
    positionFormRef.value.resetFields()
  }
  Object.assign(positionForm, {
    id: null,
    positionName: '',
    positionType: '',
    salaryRange: '',
    workLocation: '',
    requirements: '',
    responsibilities: ''
  })
}

const handleSubmit = async () => {
  if (!positionFormRef.value) return
  
  await positionFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const submitData = {
          ...positionForm,
          companyId: companyId.value
        }
        if (isEdit.value) {
          await updatePosition(positionForm.id, submitData)
          ElMessage.success('更新成功')
        } else {
          await createPosition(submitData)
          ElMessage.success('发布成功')
        }
        dialogVisible.value = false
        loadPositions()
      } catch (error) {
        console.error('操作失败：', error)
      }
    }
  })
}

const handleStatus = async (row) => {
  try {
    const newStatus = row.status === 0 ? 1 : 0
    await updatePositionStatus(row.id, newStatus)
    ElMessage.success('状态更新成功')
    loadPositions()
  } catch (error) {
    console.error('更新状态失败：', error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要下架该岗位吗？下架后可以重新上架。', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deletePosition(row.id)
      ElMessage.success('岗位已下架')
      loadPositions()
    } catch (error) {
      console.error('下架失败：', error)
    }
  })
}

const handleRelist = (row) => {
  ElMessageBox.confirm('确定要重新上架该岗位吗？', '提示', {
    type: 'success'
  }).then(async () => {
    try {
      await updatePositionStatus(row.id, 0) // 重新上架，状态改为招聘中
      ElMessage.success('岗位已重新上架')
      loadPositions()
    } catch (error) {
      console.error('重新上架失败：', error)
    }
  })
}

const getStatusType = (status) => {
  return { 0: 'success', 1: 'warning', 2: 'info' }[status]
}

const getStatusText = (status) => {
  return { 0: '招聘中', 1: '暂停投递', 2: '已下架' }[status]
}
</script>


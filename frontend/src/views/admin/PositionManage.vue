<template>
  <div class="page-container">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="企业">
          <el-select v-model="searchForm.companyId" clearable placeholder="选择企业" filterable style="width: 200px">
            <el-option 
              v-for="company in companyList" 
              :key="company.id" 
              :label="company.companyName" 
              :value="company.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="岗位名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option label="全部" :value="-1" />
            <el-option label="招聘中" :value="0" />
            <el-option label="暂停投递" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <el-table :data="positionList">
        <el-table-column prop="companyName" label="企业名称" width="180" />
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
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)" :disabled="row.status === 2">编辑</el-button>
            <el-button 
              v-if="row.status !== 2"
              size="small" 
              type="danger" 
              @click="offlinePosition(row)"
            >
              下架
            </el-button>
            <el-tag v-if="row.status === 2" type="info">已下架</el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
        />
      </div>
    </el-card>
    
    <!-- 编辑岗位对话框 -->
    <el-dialog v-model="dialogVisible" title="编辑岗位信息" width="700px" @close="resetForm">
      <el-form :model="positionForm" :rules="positionRules" ref="positionFormRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="positionName">
              <el-input v-model="positionForm.positionName" placeholder="请输入岗位名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位类型" prop="positionType">
              <el-select v-model="positionForm.positionType" placeholder="请选择岗位类型" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作地点" prop="workLocation">
              <el-input v-model="positionForm.workLocation" placeholder="请输入工作地点" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资范围" prop="salaryRange">
              <el-input v-model="positionForm.salaryRange" placeholder="如：5000-8000" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="招聘人数" prop="recruitNumber">
              <el-input-number v-model="positionForm.recruitNumber" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位状态" prop="status">
              <el-select v-model="positionForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="招聘中" :value="0" />
                <el-option label="暂停投递" :value="1" />
                <el-option label="已下架" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="岗位要求" prop="requirements">
          <el-input v-model="positionForm.requirements" type="textarea" :rows="3" placeholder="请输入岗位要求" />
        </el-form-item>
        
        <el-form-item label="岗位描述" prop="description">
          <el-input v-model="positionForm.description" type="textarea" :rows="4" placeholder="请输入岗位描述" />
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
import { ref, reactive, onMounted } from 'vue'
import { getPositionList, deletePosition, updatePosition } from '@/api/position'
import { getCompanyList } from '@/api/company'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'

const route = useRoute()

const searchForm = reactive({
  companyId: null,
  keyword: '',
  status: -1 // 默认显示所有状态
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const positionList = ref([])
const companyList = ref([])
const dialogVisible = ref(false)
const positionFormRef = ref(null)

const positionForm = reactive({
  id: null,
  positionName: '',
  positionType: '',
  workLocation: '',
  salaryRange: '',
  recruitNumber: 1,
  status: 0,
  requirements: '',
  description: ''
})

const positionRules = {
  positionName: [
    { required: true, message: '请输入岗位名称', trigger: 'blur' }
  ],
  positionType: [
    { required: true, message: '请选择岗位类型', trigger: 'change' }
  ],
  workLocation: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  salaryRange: [
    { required: true, message: '请输入薪资范围', trigger: 'blur' }
  ],
  recruitNumber: [
    { required: true, message: '请输入招聘人数', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

onMounted(() => {
  // 如果从企业管理页面跳转过来，自动筛选该企业的岗位
  if (route.query.companyId) {
    searchForm.companyId = Number(route.query.companyId)
  }
  loadPositions()
  loadCompanies()
})

// 加载企业列表
const loadCompanies = async () => {
  try {
    const res = await getCompanyList({
      current: 1,
      size: 100
    })
    companyList.value = res.data.records
  } catch (error) {
    console.error('加载企业列表失败：', error)
  }
}

const loadPositions = async () => {
  try {
    const res = await getPositionList({
      current: pagination.current,
      size: pagination.size,
      companyId: searchForm.companyId,
      keyword: searchForm.keyword,
      status: searchForm.status
    })
    positionList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载岗位列表失败：', error)
  }
}

const getStatusType = (status) => {
  return { 0: 'success', 1: 'warning', 2: 'info' }[status]
}

const getStatusText = (status) => {
  return { 0: '招聘中', 1: '暂停投递', 2: '已下架' }[status]
}

const handleSearch = () => {
  pagination.current = 1
  loadPositions()
}

const handleReset = () => {
  searchForm.companyId = null
  searchForm.keyword = ''
  searchForm.status = -1 // 重置为显示所有状态
  handleSearch()
}

const handleEdit = (row) => {
  Object.assign(positionForm, {
    id: row.id,
    positionName: row.positionName,
    positionType: row.positionType,
    workLocation: row.workLocation,
    salaryRange: row.salaryRange,
    recruitNumber: row.recruitNumber,
    status: row.status,
    requirements: row.requirements,
    description: row.description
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
    workLocation: '',
    salaryRange: '',
    recruitNumber: 1,
    status: 0,
    requirements: '',
    description: ''
  })
}

const handleSubmit = async () => {
  if (!positionFormRef.value) return
  
  await positionFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updatePosition(positionForm.id, positionForm)
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadPositions()
      } catch (error) {
        console.error('更新失败：', error)
      }
    }
  })
}

const offlinePosition = (row) => {
  ElMessageBox.confirm('确定要下架该岗位吗？下架后只有企业可以重新上架。', '警告', {
    type: 'warning',
    confirmButtonText: '确定下架',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      await deletePosition(row.id)
      ElMessage.success('岗位已下架')
      loadPositions()
    } catch (error) {
      console.error('下架岗位失败：', error)
    }
  }).catch(() => {})
}
</script>


<template>
  <div class="page-container">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="企业名称/行业" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <el-table :data="companyList">
        <el-table-column prop="companyName" label="企业名称" width="200" />
        <el-table-column prop="industry" label="行业" width="120" />
        <el-table-column prop="scale" label="规模" width="120" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="primary" @click="viewPositions(row)">
              查看岗位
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
        />
      </div>
    </el-card>
    
    <!-- 编辑企业对话框 -->
    <el-dialog v-model="dialogVisible" title="编辑企业信息" width="600px" @close="resetForm">
      <el-form :model="companyForm" :rules="companyRules" ref="companyFormRef" label-width="100px">
        <el-form-item label="企业名称" prop="companyName">
          <el-input v-model="companyForm.companyName" placeholder="请输入企业名称" />
        </el-form-item>
        <el-form-item label="行业" prop="industry">
          <el-input v-model="companyForm.industry" placeholder="请输入行业" />
        </el-form-item>
        <el-form-item label="规模" prop="scale">
          <el-select v-model="companyForm.scale" placeholder="请选择规模" style="width: 100%">
            <el-option label="0-20人" value="0-20人" />
            <el-option label="20-99人" value="20-99人" />
            <el-option label="100-499人" value="100-499人" />
            <el-option label="500-999人" value="500-999人" />
            <el-option label="1000人以上" value="1000人以上" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="companyForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="companyForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="companyForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="企业简介" prop="description">
          <el-input v-model="companyForm.description" type="textarea" :rows="4" placeholder="请输入企业简介" />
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
import { getCompanyList, updateCompany } from '@/api/company'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const companyList = ref([])
const dialogVisible = ref(false)
const companyFormRef = ref(null)

const companyForm = reactive({
  id: null,
  companyName: '',
  industry: '',
  scale: '',
  address: '',
  contactPerson: '',
  contactPhone: '',
  description: ''
})

const companyRules = {
  companyName: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: '请输入行业', trigger: 'blur' }
  ],
  scale: [
    { required: true, message: '请选择规模', trigger: 'change' }
  ],
  address: [
    { required: true, message: '请输入地址', trigger: 'blur' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadCompanies()
})

const loadCompanies = async () => {
  try {
    const res = await getCompanyList({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword
    })
    companyList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载企业列表失败：', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadCompanies()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

const handleEdit = (row) => {
  Object.assign(companyForm, {
    id: row.id,
    companyName: row.companyName,
    industry: row.industry,
    scale: row.scale,
    address: row.address,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    description: row.description
  })
  dialogVisible.value = true
}

const resetForm = () => {
  if (companyFormRef.value) {
    companyFormRef.value.resetFields()
  }
  Object.assign(companyForm, {
    id: null,
    companyName: '',
    industry: '',
    scale: '',
    address: '',
    contactPerson: '',
    contactPhone: '',
    description: ''
  })
}

const handleSubmit = async () => {
  if (!companyFormRef.value) return
  
  await companyFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateCompany(companyForm.id, companyForm)
        ElMessage.success('更新成功')
        dialogVisible.value = false
        loadCompanies()
      } catch (error) {
        console.error('更新失败：', error)
      }
    }
  })
}

const viewPositions = (row) => {
  // 跳转到岗位管理页面，并筛选该企业的岗位
  router.push({
    path: '/admin/positions',
    query: { companyId: row.id }
  })
}
</script>


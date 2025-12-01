<template>
  <div class="page-container">
    <el-card>
      <el-button type="primary" @click="showAddDialog" :disabled="companyList.length === 0">
        <el-icon><Plus /></el-icon>提交周报
      </el-button>
      <el-alert 
        v-if="companyList.length === 0" 
        title="提示：您还没有被任何企业录用，无法提交周报" 
        type="warning" 
        :closable="false"
        style="margin-top: 10px"
      />
      
      <el-table :data="reportList" style="width: 100%; margin-top: 20px">
        <el-table-column prop="title" label="周报标题" width="200" show-overflow-tooltip />
        <el-table-column label="周期" width="220">
          <template #default="{ row }">
            {{ row.weekStartDate }} ~ {{ row.weekEndDate }}
          </template>
        </el-table-column>
        <el-table-column prop="workContent" label="工作内容" width="180" show-overflow-tooltip />
        <el-table-column prop="gains" label="收获体会" width="180" show-overflow-tooltip />
        <el-table-column prop="problems" label="遇到的问题" width="180" show-overflow-tooltip />
        <el-table-column prop="nextWeekPlan" label="下周计划" width="180" show-overflow-tooltip />
        <el-table-column prop="companyComment" label="企业评价" width="180" show-overflow-tooltip />
        <el-table-column prop="teacherComment" label="导师评价" width="180" show-overflow-tooltip />
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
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
    
    <!-- 提交周报对话框 -->
    <el-dialog v-model="dialogVisible" title="提交周报" width="700px" @close="resetForm">
      <el-form :model="reportForm" :rules="reportRules" ref="reportFormRef" label-width="100px">
        <el-form-item label="实习企业" prop="companyId">
          <el-select v-model="reportForm.companyId" placeholder="请选择实习企业" filterable style="width: 100%">
            <el-option 
              v-for="company in companyList" 
              :key="company.id" 
              :label="company.companyName" 
              :value="company.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="周报标题" prop="title">
          <el-input v-model="reportForm.title" placeholder="请输入周报标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="weekStartDate">
              <el-date-picker
                v-model="reportForm.weekStartDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="weekEndDate">
              <el-date-picker
                v-model="reportForm.weekEndDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="工作内容" prop="workContent">
          <el-input
            v-model="reportForm.workContent"
            type="textarea"
            :rows="5"
            placeholder="请描述本周的工作内容"
          />
        </el-form-item>
        <el-form-item label="工作总结" prop="workSummary">
          <el-input
            v-model="reportForm.workSummary"
            type="textarea"
            :rows="4"
            placeholder="请总结本周的工作收获"
          />
        </el-form-item>
        <el-form-item label="遇到问题" prop="problems">
          <el-input
            v-model="reportForm.problems"
            type="textarea"
            :rows="3"
            placeholder="请描述遇到的问题（选填）"
          />
        </el-form-item>
        <el-form-item label="下周计划" prop="nextWeekPlan">
          <el-input
            v-model="reportForm.nextWeekPlan"
            type="textarea"
            :rows="3"
            placeholder="请描述下周的工作计划"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReportsByStudent, createReport } from '@/api/report'
import { getHiredCompanies } from '@/api/application'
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
const companyList = ref([])
const dialogVisible = ref(false)
const reportFormRef = ref(null)

const reportForm = reactive({
  companyId: undefined,
  title: '',
  weekStartDate: '',
  weekEndDate: '',
  workContent: '',
  workSummary: '',
  problems: '',
  nextWeekPlan: ''
})

const reportRules = {
  companyId: [
    { required: true, message: '请选择实习企业', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入周报标题', trigger: 'blur' }
  ],
  weekStartDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  weekEndDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ],
  workContent: [
    { required: true, message: '请输入工作内容', trigger: 'blur' }
  ],
  workSummary: [
    { required: true, message: '请输入工作总结', trigger: 'blur' }
  ],
  nextWeekPlan: [
    { required: true, message: '请输入下周计划', trigger: 'blur' }
  ]
}

onMounted(() => {
  loadReports()
  loadCompanies()
})

const loadCompanies = async () => {
  try {
    const res = await getHiredCompanies()
    companyList.value = res.data || []
    
    if (companyList.value.length === 0) {
      ElMessage.warning('您还没有被任何企业录用，无法提交周报')
    }
  } catch (error) {
    console.error('加载企业列表失败：', error)
  }
}

const loadReports = async () => {
  try {
    const res = await getReportsByStudent({
      current: pagination.current,
      size: pagination.size
    })
    reportList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载周报列表失败：', error)
  }
}

const showAddDialog = () => {
  dialogVisible.value = true
}

const resetForm = () => {
  if (reportFormRef.value) {
    reportFormRef.value.resetFields()
  }
  Object.assign(reportForm, {
    companyId: undefined,
    title: '',
    weekStartDate: '',
    weekEndDate: '',
    workContent: '',
    workSummary: '',
    problems: '',
    nextWeekPlan: ''
  })
}

const handleSubmit = async () => {
  if (!reportFormRef.value) return
  
  await reportFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 转换字段名以匹配后端
        const submitData = {
          companyId: reportForm.companyId,
          title: reportForm.title,
          weekStartDate: reportForm.weekStartDate,
          weekEndDate: reportForm.weekEndDate,
          workContent: reportForm.workContent,
          gains: reportForm.workSummary, // workSummary -> gains
          problems: reportForm.problems,
          nextWeekPlan: reportForm.nextWeekPlan
        }
        await createReport(submitData)
        ElMessage.success('周报提交成功')
        dialogVisible.value = false
        loadReports()
      } catch (error) {
        console.error('提交周报失败：', error)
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

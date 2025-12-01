<template>
  <div class="page-container">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="学号/姓名" clearable />
        </el-form-item>
        <el-form-item label="导师">
          <el-select v-model="searchForm.teacherId" clearable placeholder="选择导师" filterable style="width: 150px">
            <el-option 
              v-for="teacher in teacherList" 
              :key="teacher.id" 
              :label="teacher.realName" 
              :value="teacher.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <el-button type="primary" @click="showAssignDialog">
        <el-icon><Connection /></el-icon>批量分配导师
      </el-button>
      
      <el-table :data="studentList" style="margin-top: 20px" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="major" label="专业" width="180" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="teacherName" label="导师" width="120" />
        <el-table-column label="实习状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.internshipStatus)">
              {{ getStatusText(row.internshipStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="assignTeacherSingle(row)">
              分配导师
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
    
    <!-- 分配导师对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配导师" width="400px">
      <el-form :model="assignForm">
        <el-form-item label="选择导师">
          <el-select v-model="assignForm.teacherId" placeholder="请选择导师" filterable style="width: 100%">
            <el-option 
              v-for="teacher in teacherList" 
              :key="teacher.id" 
              :label="teacher.realName" 
              :value="teacher.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssign">确定</el-button>
      </template>
    </el-dialog>
    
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
        <el-descriptions-item label="导师">{{ studentDetail.teacherName || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="实习状态" :span="2">
          <el-tag :type="getStatusType(studentDetail.internshipStatus)">
            {{ getStatusText(studentDetail.internshipStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStudentList, assignTeacher } from '@/api/student'
import { getUserList } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({
  keyword: '',
  teacherId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const studentList = ref([])
const teacherList = ref([])
const selectedStudents = ref([])
const assignDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const studentDetail = ref({})

const assignForm = reactive({
  teacherId: undefined
})

onMounted(() => {
  loadStudents()
  loadTeachers()
})

// 加载导师列表
const loadTeachers = async () => {
  try {
    const res = await getUserList({
      current: 1,
      size: 100,
      roleCode: 'TEACHER'
    })
    teacherList.value = res.data.records
  } catch (error) {
    console.error('加载导师列表失败：', error)
  }
}

const loadStudents = async () => {
  try {
    const res = await getStudentList({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword,
      teacherId: searchForm.teacherId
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

const handleSearch = () => {
  pagination.current = 1
  loadStudents()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.teacherId = null
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedStudents.value = selection
}

const viewDetail = (row) => {
  studentDetail.value = { ...row }
  detailDialogVisible.value = true
}

const showAssignDialog = () => {
  if (selectedStudents.value.length === 0) {
    ElMessage.warning('请先选择学生')
    return
  }
  assignForm.teacherId = undefined
  assignDialogVisible.value = true
}

const assignTeacherSingle = (row) => {
  selectedStudents.value = [row]
  assignForm.teacherId = undefined
  assignDialogVisible.value = true
}

const confirmAssign = async () => {
  if (!assignForm.teacherId) {
    ElMessage.warning('请选择导师')
    return
  }
  
  try {
    // 批量分配
    for (const student of selectedStudents.value) {
      await assignTeacher(student.id, assignForm.teacherId)
    }
    ElMessage.success('导师分配成功')
    assignDialogVisible.value = false
    loadStudents()
  } catch (error) {
    console.error('分配导师失败：', error)
  }
}
</script>


<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
          <el-button v-if="!isEditing" type="primary" @click="startEdit">编辑资料</el-button>
          <div v-else>
            <el-button @click="cancelEdit">取消</el-button>
            <el-button type="primary" @click="saveProfile">保存</el-button>
          </div>
        </div>
      </template>

      <el-form :model="profileForm" :rules="profileRules" ref="profileFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色">
              <el-input v-model="roleText" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="profileForm.realName" :disabled="!isEditing" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" :disabled="!isEditing" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" :disabled="!isEditing" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 学生特有字段 -->
        <template v-if="userStore.userInfo.roleCode === 'STUDENT'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="学号">
                <el-input v-model="profileForm.studentNo" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="专业" prop="major">
                <el-input v-model="profileForm.major" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="班级" prop="className">
                <el-input v-model="profileForm.className" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="年级" prop="grade">
                <el-input v-model="profileForm.grade" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="导师">
            <el-input v-model="profileForm.teacherName" disabled />
          </el-form-item>
        </template>

        <!-- 导师特有字段 -->
        <template v-if="userStore.userInfo.roleCode === 'TEACHER'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工号">
                <el-input v-model="profileForm.teacherNo" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="职称" prop="title">
                <el-input v-model="profileForm.title" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="部门" prop="department">
                <el-input v-model="profileForm.department" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="专业领域" prop="expertise">
                <el-input v-model="profileForm.expertise" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- 企业特有字段 -->
        <template v-if="userStore.userInfo.roleCode === 'COMPANY'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="企业名称" prop="companyName">
                <el-input v-model="profileForm.companyName" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="统一社会信用代码">
                <el-input v-model="profileForm.creditCode" disabled />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="企业类型" prop="companyType">
                <el-input v-model="profileForm.companyType" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属行业" prop="industry">
                <el-input v-model="profileForm.industry" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="企业规模" prop="scale">
                <el-input v-model="profileForm.scale" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="企业地址" prop="address">
                <el-input v-model="profileForm.address" :disabled="!isEditing" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <el-form-item label="创建时间">
          <el-input :value="formatDateTime(profileForm.createTime)" disabled />
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 修改密码卡片 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <span>修改密码</span>
      </template>

      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="120px" style="max-width: 600px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="changePassword">修改密码</el-button>
          <el-button @click="resetPasswordForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUserProfile, updateUserProfile, changeUserPassword } from '@/api/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()
const isEditing = ref(false)
const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const profileForm = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  createTime: '',
  // 学生特有
  studentId: null,
  studentNo: '',
  major: '',
  className: '',
  grade: '',
  teacherId: null,
  teacherName: '',
  // 导师特有
  teacherInfoId: null,
  teacherNo: '',
  title: '',
  department: '',
  expertise: '',
  // 企业特有
  companyId: null,
  companyName: '',
  creditCode: '',
  companyType: '',
  industry: '',
  scale: '',
  address: ''
})

const originalProfile = ref({})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const roleText = computed(() => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '导师',
    'STUDENT': '学生',
    'COMPANY': '企业'
  }
  return roleMap[userStore.userInfo.roleCode] || '未知'
})

onMounted(() => {
  loadProfile()
})

const loadProfile = async () => {
  try {
    const res = await getUserProfile()
    Object.assign(profileForm, res.data)
    originalProfile.value = JSON.parse(JSON.stringify(res.data))
  } catch (error) {
    console.error('加载个人信息失败：', error)
    ElMessage.error('加载个人信息失败')
  }
}

const startEdit = () => {
  isEditing.value = true
}

const cancelEdit = () => {
  isEditing.value = false
  Object.assign(profileForm, originalProfile.value)
  if (profileFormRef.value) {
    profileFormRef.value.clearValidate()
  }
}

const saveProfile = async () => {
  if (!profileFormRef.value) return

  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateUserProfile(profileForm)
        ElMessage.success('保存成功')
        isEditing.value = false
        loadProfile()
        // 更新store中的用户信息
        userStore.userInfo.realName = profileForm.realName
      } catch (error) {
        console.error('保存失败：', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

const changePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await changeUserPassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        resetPasswordForm()
        // 3秒后跳转到登录页
        setTimeout(() => {
          userStore.logout()
        }, 3000)
      } catch (error) {
        console.error('修改密码失败：', error)
        ElMessage.error(error.response?.data?.message || '修改密码失败')
      }
    }
  })
}

const resetPasswordForm = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
  Object.assign(passwordForm, {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  })
}
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-input.is-disabled .el-input__inner) {
  color: #606266;
}
</style>


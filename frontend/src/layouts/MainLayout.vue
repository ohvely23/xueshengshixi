<template>
  <el-container class="main-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <img v-if="!isCollapse" src="../assets/logo.svg" alt="Logo" class="logo-img" />
        <span v-if="!isCollapse" class="logo-text">实习管理系统</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        class="el-menu-vertical"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <template v-for="item in menuList" :key="item.path">
          <el-menu-item v-if="!item.children" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
          
          <el-sub-menu v-else :index="item.path">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="35">{{ userStore.userInfo.realName?.[0] }}</el-avatar>
              <span class="username">{{ userStore.userInfo.realName }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Key /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ]
}

const activeMenu = computed(() => route.path)

// 根据角色显示不同菜单
const menuList = computed(() => {
  const role = userStore.userInfo.roleCode
  const menus = {
    ADMIN: [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/admin/users', title: '用户管理', icon: 'User' },
      { path: '/admin/students', title: '学生管理', icon: 'Reading' },
      { path: '/admin/companies', title: '企业管理', icon: 'OfficeBuilding' },
      { path: '/admin/positions', title: '岗位管理', icon: 'Briefcase' },
      { path: '/admin/evaluations', title: '评价管理', icon: 'ChatDotSquare' },
      { path: '/admin/logs', title: '操作日志', icon: 'Document' }
    ],
    STUDENT: [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/student/positions', title: '岗位信息', icon: 'Briefcase' },
      { path: '/student/applications', title: '我的申请', icon: 'Document' },
      { path: '/student/reports', title: '实习周报', icon: 'Notebook' },
      { path: '/student/news', title: '招聘资讯', icon: 'Reading' },
      { path: '/student/evaluations', title: '评价导师', icon: 'ChatDotSquare' }
    ],
    TEACHER: [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/teacher/students', title: '学生管理', icon: 'User' },
      { path: '/teacher/plans', title: '实习计划', icon: 'Calendar' },
      { path: '/teacher/applications', title: '学生申请', icon: 'Document' },
      { path: '/teacher/news', title: '新闻管理', icon: 'Reading' },
      { path: '/teacher/evaluations', title: '学生评价', icon: 'ChatDotSquare' },
      { path: '/teacher/internship-confirm', title: '实习结束确认', icon: 'CircleCheck' }
    ],
    COMPANY: [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/company/info', title: '企业信息', icon: 'OfficeBuilding' },
      { path: '/company/positions', title: '岗位管理', icon: 'Briefcase' },
      { path: '/company/applications', title: '求职申请', icon: 'Document' },
      { path: '/company/reports', title: '学生周报', icon: 'Notebook' }
    ]
  }
  return menus[role] || []
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
    })
  } else if (command === 'password') {
    passwordDialogVisible.value = true
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await changePassword(passwordForm)
        ElMessage.success('密码修改成功，请重新登录')
        passwordDialogVisible.value = false
        userStore.logout()
      } catch (error) {
        console.error('修改密码失败：', error)
      }
    }
  })
}
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid #1f2d3d;
    padding: 0 10px;
    
    .logo-img {
      width: 40px;
      height: 40px;
      margin-right: 12px;
      flex-shrink: 0;
    }
    
    .logo-text {
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
}

.el-menu-vertical {
  border: none;
  height: calc(100vh - 60px);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 20px;
  
  .header-left {
    .collapse-icon {
      font-size: 24px;
      cursor: pointer;
      transition: color 0.3s;
      
      &:hover {
        color: #409eff;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin-left: 10px;
        font-size: 14px;
      }
    }
  }
}

.main-content {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

// 过渡动画
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>


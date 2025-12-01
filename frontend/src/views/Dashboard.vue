<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statistics" :key="item.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: item.color }">
              <el-icon :size="30"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-title">{{ item.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card class="welcome-card">
          <template #header>
            <div class="card-header">
              <span>欢迎使用</span>
            </div>
          </template>
          <div class="welcome-content">
            <h2>你好，{{ userStore.userInfo.realName }}！</h2>
            <p>当前角色：{{ getRoleName() }}</p>
            <p>系统时间：{{ currentTime }}</p>
            <el-divider />
            <div class="quick-actions">
              <h3>快捷操作</h3>
              <el-space wrap>
                <el-button
                  v-for="action in quickActions"
                  :key="action.path"
                  :type="action.type"
                  @click="$router.push(action.path)"
                >
                  <el-icon><component :is="action.icon" /></el-icon>
                  {{ action.title }}
                </el-button>
              </el-space>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getDashboardStatistics } from '@/api/dashboard'

const userStore = useUserStore()
const currentTime = ref('')
const statisticsData = ref({})

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getDashboardStatistics()
    statisticsData.value = res.data
  } catch (error) {
    console.error('加载统计数据失败：', error)
  }
}

let timer = null
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  loadStatistics()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

// 获取角色名称
const getRoleName = () => {
  const roleNames = {
    'ADMIN': '系统管理员',
    'STUDENT': '学生',
    'TEACHER': '导师',
    'COMPANY': '企业负责人'
  }
  return roleNames[userStore.userInfo.roleCode] || '未知'
}

// 统计数据（根据角色显示不同数据）
const statistics = computed(() => {
  const role = userStore.userInfo.roleCode
  const data = statisticsData.value
  
  const stats = {
    ADMIN: [
      { title: '用户总数', value: data.userCount || 0, icon: 'User', color: '#409eff' },
      { title: '学生数', value: data.studentCount || 0, icon: 'Reading', color: '#67c23a' },
      { title: '企业数', value: data.companyCount || 0, icon: 'OfficeBuilding', color: '#e6a23c' },
      { title: '岗位数', value: data.positionCount || 0, icon: 'Briefcase', color: '#f56c6c' }
    ],
    STUDENT: [
      { title: '已投递', value: data.appliedCount || 0, icon: 'Document', color: '#409eff' },
      { title: '面试通知', value: data.interviewCount || 0, icon: 'Bell', color: '#67c23a' },
      { title: '已录用', value: data.hiredCount || 0, icon: 'Check', color: '#67c23a' },
      { title: '已拒绝', value: data.rejectedCount || 0, icon: 'Close', color: '#f56c6c' }
    ],
    TEACHER: [
      { title: '学生数', value: data.studentCount || 0, icon: 'User', color: '#409eff' },
      { title: '实习计划', value: data.planCount || 0, icon: 'Calendar', color: '#67c23a' },
      { title: '发布新闻', value: data.newsCount || 0, icon: 'Reading', color: '#e6a23c' },
      { title: '评价数', value: data.evaluationCount || 0, icon: 'Edit', color: '#f56c6c' }
    ],
    COMPANY: [
      { title: '发布岗位', value: data.positionCount || 0, icon: 'Briefcase', color: '#409eff' },
      { title: '收到简历', value: data.applicationCount || 0, icon: 'Document', color: '#67c23a' },
      { title: '已录用', value: data.hiredCount || 0, icon: 'Check', color: '#67c23a' },
      { title: '在职学生', value: data.workingCount || 0, icon: 'User', color: '#e6a23c' }
    ]
  }
  return stats[role] || []
})

// 快捷操作
const quickActions = computed(() => {
  const role = userStore.userInfo.roleCode
  const actions = {
    ADMIN: [
      { title: '用户管理', path: '/admin/users', icon: 'User', type: 'primary' },
      { title: '操作日志', path: '/admin/logs', icon: 'Document', type: 'info' }
    ],
    STUDENT: [
      { title: '浏览岗位', path: '/student/positions', icon: 'Briefcase', type: 'primary' },
      { title: '我的申请', path: '/student/applications', icon: 'Document', type: 'success' },
      { title: '提交周报', path: '/student/reports', icon: 'Notebook', type: 'warning' }
    ],
    TEACHER: [
      { title: '学生管理', path: '/teacher/students', icon: 'User', type: 'primary' },
      { title: '实习计划', path: '/teacher/plans', icon: 'Calendar', type: 'success' },
      { title: '发布新闻', path: '/teacher/news', icon: 'Reading', type: 'warning' }
    ],
    COMPANY: [
      { title: '发布岗位', path: '/company/positions', icon: 'Briefcase', type: 'primary' },
      { title: '查看申请', path: '/company/applications', icon: 'Document', type: 'success' },
      { title: '学生周报', path: '/company/reports', icon: 'Notebook', type: 'info' }
    ]
  }
  return actions[role] || []
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-card {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-4px);
    }
    
    :deep(.el-card__body) {
      padding: 20px;
    }
  }
  
  .stat-content {
    display: flex;
    align-items: center;
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      margin-right: 20px;
    }
    
    .stat-info {
      flex: 1;
      
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #303133;
      }
      
      .stat-title {
        font-size: 14px;
        color: #909399;
        margin-top: 5px;
      }
    }
  }
  
  .welcome-card {
    .welcome-content {
      h2 {
        color: #303133;
        margin-bottom: 15px;
      }
      
      p {
        color: #606266;
        margin: 8px 0;
      }
      
      .quick-actions {
        margin-top: 20px;
        
        h3 {
          color: #303133;
          margin-bottom: 15px;
          font-size: 16px;
        }
      }
    }
  }
  
  .card-header {
    font-weight: 600;
    color: #303133;
  }
}
</style>


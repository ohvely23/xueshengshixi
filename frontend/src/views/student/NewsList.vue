<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="24" v-for="news in newsList" :key="news.id">
        <el-card class="news-card" shadow="hover" @click="viewDetail(news)">
          <el-row :gutter="20">
            <el-col :span="20">
              <h3>{{ news.title }}</h3>
              <p class="news-content">{{ news.content }}</p>
              <div class="news-meta">
                <el-tag size="small" type="primary">{{ getNewsType(news.newsType) }}</el-tag>
                <span class="meta-item">
                  <el-icon><View /></el-icon>{{ news.viewCount || 0 }}
                </span>
                <span class="meta-item">
                  <el-icon><User /></el-icon>{{ news.publisherName }}
                </span>
                <span class="meta-item">{{ news.createTime }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    
    <div class="pagination-container" v-if="newsList.length > 0">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadNews"
      />
    </div>
    
    <el-empty v-if="newsList.length === 0" description="暂无招聘资讯" />
    
    <!-- 新闻详情对话框 -->
    <el-dialog v-model="detailDialogVisible" :title="currentNews.title" width="800px">
      <div class="news-detail">
        <div class="news-header">
          <el-tag type="primary">{{ getNewsType(currentNews.newsType) }}</el-tag>
          <span class="news-time">{{ formatDateTime(currentNews.createTime) }}</span>
        </div>
        <el-divider />
        <div class="news-body" v-html="currentNews.content"></div>
      </div>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getNewsList } from '@/api/news'
import { formatDateTime } from '@/utils/date'

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const newsList = ref([])
const detailDialogVisible = ref(false)
const currentNews = ref({})

onMounted(() => {
  loadNews()
})

const loadNews = async () => {
  try {
    const res = await getNewsList({
      current: pagination.current,
      size: pagination.size
    })
    newsList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载新闻列表失败：', error)
  }
}

const getNewsType = (type) => {
  const types = { 1: '招聘推荐', 2: '实习指导', 3: '通知公告' }
  return types[type] || '其他'
}

const viewDetail = (news) => {
  currentNews.value = news
  detailDialogVisible.value = true
}
</script>

<style scoped lang="scss">
.news-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  
  h3 {
    margin: 0 0 10px 0;
    color: #303133;
    font-size: 18px;
  }
  
  .news-content {
    color: #606266;
    margin: 10px 0;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    line-height: 1.6;
  }
  
  .news-meta {
    display: flex;
    align-items: center;
    gap: 15px;
    color: #909399;
    font-size: 13px;
    margin-top: 15px;
    
    .meta-item {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.news-detail {
  .news-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .news-time {
      color: #909399;
      font-size: 14px;
    }
  }
  
  .news-body {
    line-height: 1.8;
    color: #303133;
    font-size: 15px;
    white-space: pre-wrap;
  }
}
</style>

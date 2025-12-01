<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>企业信息管理</span>
      </template>
      <el-form :model="companyForm" label-width="120px">
        <el-form-item label="企业名称">
          <el-input v-model="companyForm.companyName" />
        </el-form-item>
        <el-form-item label="企业类型">
          <el-input v-model="companyForm.companyType" />
        </el-form-item>
        <el-form-item label="所属行业">
          <el-input v-model="companyForm.industry" />
        </el-form-item>
        <el-form-item label="企业规模">
          <el-input v-model="companyForm.scale" />
        </el-form-item>
        <el-form-item label="企业地址">
          <el-input v-model="companyForm.address" />
        </el-form-item>
        <el-form-item label="企业介绍">
          <el-input type="textarea" :rows="5" v-model="companyForm.introduction" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCurrentCompany, updateCompany } from '@/api/company'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const companyForm = reactive({
  id: null,
  companyName: '',
  companyType: '',
  industry: '',
  scale: '',
  address: '',
  introduction: ''
})

const loadCompanyInfo = async () => {
  try {
    const res = await getCurrentCompany()
    Object.assign(companyForm, res.data)
  } catch (error) {
    console.error('加载企业信息失败：', error)
  }
}

const handleSave = async () => {
  try {
    await updateCompany(companyForm.id, companyForm)
    ElMessage.success('保存成功')
    loadCompanyInfo()
  } catch (error) {
    console.error('保存失败：', error)
  }
}

onMounted(() => {
  loadCompanyInfo()
})
</script>


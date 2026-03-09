<template>
  <div class="admin-dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statistics" :key="item.title">
        <el-card shadow="hover">
          <template #header><span class="card-label">{{ item.title }}</span></template>
          <div class="card-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="mt-20" header="最近预订概览">
      <el-table :data="recentBookings" style="width: 100%">
        <el-table-column prop="date" label="日期" width="180" />
        <el-table-column prop="name" label="客户名" width="180" />
        <el-table-column prop="hotel" label="酒店名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === '已支付' ? 'success' : 'warning'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
const statistics = [
  { title: '今日预订', value: '42' },
  { title: '待审核酒店', value: '5' },
  { title: '今日营收', value: '￥12,800' },
  { title: '活跃用户', value: '1,200' }
]

const recentBookings = [
  { date: '2025-05-20', name: '张三', hotel: '希尔顿大酒店', status: '已支付' },
  { date: '2025-05-20', name: '李四', hotel: '如家精选', status: '待确认' }
]
</script>

<style scoped>
.mt-20 { margin-top: 20px; }
.card-label { color: #666; font-size: 14px; }
.card-value { font-size: 24px; font-weight: bold; color: #409EFF; }
</style>
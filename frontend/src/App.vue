<template>
  <!-- 主路由视图 -->
  <router-view />
</template>

<script setup lang="ts">
// Vue 全局入口
</script>

<style>
/* 重置默认边框与边距 */
body {
  margin: 0;
  padding: 0;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background-color: #f5f7fa;
}

#app {
  width: 100vw;
  height: 100vh;
}
</style>

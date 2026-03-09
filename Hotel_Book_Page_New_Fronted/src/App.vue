<script setup>
import { onMounted, onUnmounted, watch } from 'vue';
import { useNotificationSocket } from '@/api/useWebSocket.js';
import { useTokenStore } from '@/stores/token.js';

const tokenStore = useTokenStore();
const { connect, close } = useNotificationSocket(tokenStore.userInfo?.id);

onMounted(() => {
    // 初始挂载时检查
    if (tokenStore.userInfo?.id) {
        connect();
    }
});

watch(() => tokenStore.userInfo?.id, (newId) => {
    if (newId) {
        connect(newId); 
    } else {
        close();
    }
}, { immediate: true });
onUnmounted(() => {
    close();
});
</script>

<template>
  <router-view></router-view>
</template>
import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
    plugins: [
        vue(),
        vueDevTools(),
    ],
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url))
        },
    },
    server: {
        proxy: {
            '/api': {
                target: 'http://localhost:8088',//网关所在端口
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/api/, ''),
                followRedirects: true,
                secure: false
            },
            '/hotel/upload': {
                target: 'http://localhost:8082',
                changeOrigin: true,
                secure: false,
            },
        }
    }
})

import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus' // 引入
import 'element-plus/dist/index.css'    // 引入样式
import zhCn from 'element-plus/dist/locale/zh-cn.mjs' // 导入中文语言包
import router from './router'          // 导入路由

const app = createApp(App)
app.use(ElementPlus, {
  locale: zhCn // 配置中文语言
})
app.use(router)      // 使用路由
app.mount('#app')
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import './assets/style/main.css'
import request, { BASE_URL } from './utils/request'

const app = createApp(App)
app.config.globalProperties.$request = request
app.config.globalProperties.$BASE_URL = BASE_URL
app.use(router)
app.use(createPinia())
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
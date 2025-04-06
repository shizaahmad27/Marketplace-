import './assets/main.css'
import '@fortawesome/fontawesome-free/css/all.min.css';
import "leaflet/dist/leaflet.css";


import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import { i18n, loadLanguage } from './i18n/i18nConfig'

const app = createApp(App)

app.use(createPinia())
app.use(i18n)
app.use(router)

app.mount('#app')

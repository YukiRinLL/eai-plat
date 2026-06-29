import { createApp } from 'vue'
import router from './router'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import App from './App.vue' 
import './assets/css/common.css'
import "./assets/css/default_theme.css"
import "./assets/css/ford_theme.css"
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { library } from '@fortawesome/fontawesome-svg-core'
import { fas } from '@fortawesome/free-solid-svg-icons'
import { far } from '@fortawesome/free-regular-svg-icons'
import { fab } from '@fortawesome/free-brands-svg-icons'
import './assets/css/tailwind.css'
import { useThemeStore } from './stores/theme'
import { setupPermissionDirective } from './directives/permission'
import 'core-js/stable'; 
import 'regenerator-runtime/runtime';
import { debounce } from './utils'
import i18n from './i18n'
window.debounce = debounce

library.add(fas, far, fab)

const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

const app = createApp(App)
  .use(pinia)
  .use(router)
  .use(i18n)
  .component("font-awesome-icon", FontAwesomeIcon)
  
setupPermissionDirective(app)

useThemeStore().setTheme(import.meta.env.VITE_THEME)
app.mount('#app')

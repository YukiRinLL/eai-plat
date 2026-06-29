import axios from './axios'
import config from './config'
import router from '@/router'
import {useCommonStore} from "@/stores/modules/common";

function isJSON(response) {
  const contentType = response.headers && response.headers['content-type']
  if (contentType && contentType.includes('application/json')) return true
  if (typeof response.data === 'object') return true
  return false
}

export default (dataHandler) => {
  const http = axios(config)
  let activeRequests = 0
  http.interceptors.request.use(config => {
    if (config.url.startsWith('/')) {
      config.url = window.location.origin+config.url
    }else{
      config.url = window.location.origin+"/"+config.url
    }
    const commonStore = useCommonStore();
    if (activeRequests === 0) {
      commonStore.setLoading(true)
    }
    activeRequests++
    return config
  })

  http.interceptors.response.use(
    (response) => {
      activeRequests--
      if (activeRequests === 0) {
        const commonStore = useCommonStore();
        commonStore.setLoading(false)
      }
      if (!isJSON(response)) {
        const commonStore = useCommonStore();
        commonStore.setLoading(false)
        router.replace({ path: '/mobile/login' })
        return Promise.reject(new Error('Not JSON, redirect to login'))
      }
      return dataHandler(response)
    },
    (error) => {
      activeRequests--
      if (activeRequests === 0) {
        const commonStore = useCommonStore();
        commonStore.setLoading(false)
      }
      const response = error.response
      if (response && !isJSON(response)) {
        const commonStore = useCommonStore();
        commonStore.setLoading(false)
        router.replace({ path:'/mobile/login' })
      }
      return Promise.reject(error)
    }
  )

  return http
}
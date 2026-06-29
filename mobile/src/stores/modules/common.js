import { set } from 'nprogress'
import { defineStore } from 'pinia'

function getCookie(name) {
  const match = document.cookie.match(new RegExp('(^| )' + name + '=([^;]+)'))
  return match ? match[2] : null
}

export const useCommonStore = defineStore('common', {
  state: () => ({
    whlist: [],
    csrfToken: getCookie('_PREVENT_CSRF_TOKEN'),
    userInfo: {},
    JSESSIONID: '',
    whseid:'',
    loading:false,
    appConfig:{},
    messageVisible: false,
    currentMessageId: null
  }),
  actions: {
    setWhList(whlist) {
      this.whlist = whlist
    },
    clearWhList() {
      this.whlist = []
    },
    setToken(csrfToken) {
      this.csrfToken = csrfToken
    },
    setUserInfo(userInfo){
      this.userInfo = userInfo
    },
    setJSESSIONID(JSESSIONID) {
      localStorage.setItem('JSESSIONID', JSESSIONID)
      this.JSESSIONID = JSESSIONID
    },
    setWhseid(whseid){
      localStorage.setItem("whseid", whseid) 
      this.userInfo.whseid = whseid;
      this.whseid = whseid
    },
    setAppConfig(appConfig){
      this.appConfig = appConfig
    },
    logout(){
      this.csrfToken = ''
      this.userInfo = {}
      this.JSESSIONID = ''
      this.whlist = []
    },
    setLoading(val){
      this.loading = val;
    },
    showMessage(messageId = null) {
      this.messageVisible = true
      this.currentMessageId = messageId
    },
    closeMessage() {
      this.messageVisible = false
      this.currentMessageId = null
    }
  },
  persist: true
})
import { defineStore } from 'pinia'

export const useHistoryStore = defineStore('history', {
  state: () => ({
    visitedMenus: []
  }),
  actions: {
    addMenu(menu) {
      const index = this.visitedMenus.findIndex(m => m.path === menu.path)
      if (index === -1) {
        this.visitedMenus.push(menu)
      } else {
        this.visitedMenus[index] = menu
      }
    },
    removeMenu(path) {
      this.visitedMenus = this.visitedMenus.filter(m => m.path !== path)
    },
    visitTime(path) {      
      this.visitedMenus.forEach(m => {
        if (m.path == path) {
          m.vTime = m.vTime ? m.vTime + 1 : 1;
        }
      })
    },
    closeOthersTags(tag){
      this.visitedMenus = this.visitedMenus.filter(m => m.meta && m.meta?.affix || m.path === tag.path)
    }, 
    closeRightTags(tag){
      const index = this.visitedMenus.findIndex(m => m.path === tag.path)
      if (index !== -1) {
        this.visitedMenus = this.visitedMenus.filter((m, i) => i <= index || (m.meta && m.meta.affix))
      }
    },
    closeAllTags() {
      this.visitedMenus = []
    }
  },

  persist: true
})
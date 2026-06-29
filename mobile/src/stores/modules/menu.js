import { defineStore } from 'pinia'

export const useMenuStore = defineStore('menu', {
  state: () => ({
    menus: [],
    loading: false,
  }),

  actions: {
    loadMenus() {
      this.menus = [
        {
          id: '1',
          name: 'workbench',
          title: '工作台',
          path: '/layout/dashboard',
          menu_icon: 'icon-dashboard',
          label: '工作台',
          children: []
        },
        {
          id: '2',
          name: 'service',
          title: '服务管理',
          path: '/layout/service',
          menu_icon: 'icon-service',
          label: '服务管理',
          children: []
        },
        {
          id: '3',
          name: 'process',
          title: '流程管理',
          path: '/layout/process',
          menu_icon: 'icon-process',
          label: '流程管理',
          children: []
        }
      ]
      return Promise.resolve(this.menus)
    },

    clearMenus() {
      this.menus = []
      this.loading = false
    }
  },

  persist: true,

  getters: {
    getMenuTree: (state) => state.menus,
    isLoading: (state) => state.loading
  }
})
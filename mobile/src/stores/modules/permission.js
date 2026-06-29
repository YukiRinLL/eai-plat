import { t } from '@opentiny/vue-locale'
import { defineStore } from 'pinia'

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    menu: [],
    element: [],
    button: [],
  }),
  getters: {
    hasMenuPermission: (state) => (aclId) => {
      if (state.menu.includes('*:*:*')) return true
      return state.menu.includes(aclId)
    },
    hasButtonPermission: (state) => (aclId, aclType) => {
      if (state.button.some(p => p.aclId === '*:*:*')) return true
      return state.button.some(p => p.aclId === aclId && p.aclType === aclType)
    },
    hasElementPermission: (state) => (aclId, aclType) => {
      if (state.element.some(p => p.aclId === '*:*:*')) return true
      return state.element.some(p => p.aclId === aclId && p.aclType === aclType)
    }
  },
  actions: {
    clearPermissions() {
      this.menu = []
      this.button = []
      this.element = []
    },
    
    setPermissions(permissions) {
      if (permissions.menu) {
        this.menu = permissions.menu
      }
      if (permissions.button) {
        this.button = permissions.button
      }
      if (permissions.element) {
        this.element = permissions.element
      }
    },
    
    setPermissionsFromResponse(permissionItems) {
      const menuPerms = []
      const buttonPerms = []
      const elementPerms = []
      
      permissionItems.forEach(item => {
        const { acl_id, acl_type, resource_type } = item
        
        if (resource_type === 1) {
          menuPerms.push(acl_id)
        } else if (resource_type === 2) {
          buttonPerms.push({ aclId: acl_id, aclType: acl_type })
        } else if (resource_type === 3) {
          elementPerms.push({ aclId: acl_id, aclType: acl_type })
        }
      })
      
      this.setPermissions({
        menu: menuPerms,
        button: buttonPerms,
        element: elementPerms
      })
    },
    
    loadPermissions() {
      this.menu = ['*:*:*']
      this.button = [{ aclId: '*:*:*', aclType: '*' }]
      this.element = [{ aclId: '*:*:*', aclType: '*' }]
      return Promise.resolve([])
    }
  },
  persist: true
})
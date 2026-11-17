import { defineStore } from 'pinia'
import { getChildren } from '@/api/family'

export const useChildrenStore = defineStore('children', {
  state: () => ({
    list: [],
    currentId: localStorage.getItem('currentChildId') || '',
  }),
  getters: {
    // 当前选中的孩子（全局切换后各模块联动）
    current: (state) =>
      state.list.find((c) => c.id === state.currentId) || state.list[0] || null,
  },
  actions: {
    async fetchChildren() {
      this.list = await getChildren()
      if (!this.currentId || !this.list.find((c) => c.id === this.currentId)) {
        this.currentId = this.list[0]?.id || ''
      }
    },
    switchChild(id) {
      this.currentId = id
      localStorage.setItem('currentChildId', id)
    },
  },
})

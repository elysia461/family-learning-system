import { defineStore } from 'pinia'

const DEFAULT_SUBJECTS = ['语文', '数学', '英语']
const STORAGE_KEY = 'subjectList'

export const useSubjectsStore = defineStore('subjects', {
  state: () => ({
    list: JSON.parse(
      localStorage.getItem(STORAGE_KEY) || JSON.stringify(DEFAULT_SUBJECTS),
    ),
  }),
  actions: {
    addSubject(name) {
      const n = String(name || '').trim()
      if (!n || this.list.includes(n)) return false
      this.list.push(n)
      this.persist()
      return true
    },
    persist() {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.list))
    },
  },
})

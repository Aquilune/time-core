import dayjs from 'dayjs'
import { useEffect, useMemo, useState } from 'react'
import { scheduleApi } from '../api/schedule'
import type { ScheduleCategory, ScheduleDraft, ScheduleItem } from '../types/schedule'

export function useSchedule() {
  const [items, setItems] = useState<ScheduleItem[]>([])
  const [activeCategory, setActiveCategory] = useState<ScheduleCategory | 'all'>('all')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadSchedules = async () => {
    setLoading(true)
    setError(null)

    try {
      const schedules = await scheduleApi.list()
      setItems(schedules)
    } catch (err) {
      const message = err instanceof Error ? err.message : '加载日程失败'
      setError(message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void loadSchedules()
  }, [])

  const filteredItems = useMemo(() => {
    return items.filter((item) => activeCategory === 'all' || item.category === activeCategory)
  }, [activeCategory, items])

  const todayItems = useMemo(() => {
    return filteredItems
      .filter((item) => dayjs(item.start).isSame(dayjs(), 'day'))
      .sort((a, b) => a.start.getTime() - b.start.getTime())
  }, [filteredItems])

  const createSchedule = async (draft: ScheduleDraft) => {
    setError(null)

    try {
      const nextItem = await scheduleApi.create(draft)
      setItems((current) => [nextItem, ...current])
    } catch (err) {
      const message = err instanceof Error ? err.message : '创建日程失败'
      setError(message)
      throw err
    }
  }

  const toggleComplete = async (id: string) => {
    setError(null)

    try {
      const updatedItem = await scheduleApi.toggleCompleted(id)
      setItems((current) => current.map((item) => (item.id === id ? updatedItem : item)))
    } catch (err) {
      const message = err instanceof Error ? err.message : '更新日程状态失败'
      setError(message)
    }
  }

  return {
    items,
    filteredItems,
    todayItems,
    activeCategory,
    loading,
    error,
    setActiveCategory,
    createSchedule,
    toggleComplete,
    reload: loadSchedules,
  }
}

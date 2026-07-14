import { useEffect, useMemo, useState } from 'react'
import { dailyTaskApi } from '../api/schedule'
import type { DailyTask, DailyTaskDraft, ReminderMessage } from '../types/schedule'

export function useDailyTasks() {
  const [tasks, setTasks] = useState<DailyTask[]>([])
  const [reminders, setReminders] = useState<ReminderMessage[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const unfinishedCount = useMemo(
    () => tasks.filter((task) => task.enabled && !task.completedToday).length,
    [tasks],
  )

  const load = async () => {
    setLoading(true)
    setError(null)

    try {
      const [nextTasks, nextReminders] = await Promise.all([
        dailyTaskApi.list(),
        dailyTaskApi.listReminders(true),
      ])
      setTasks(nextTasks)
      setReminders(nextReminders)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load daily tasks')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void load()
  }, [])

  const createTask = async (draft: DailyTaskDraft) => {
    setError(null)

    try {
      const task = await dailyTaskApi.create(draft)
      setTasks((current) => [...current, task])
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create daily task')
      throw err
    }
  }

  const toggleTask = async (id: string) => {
    setError(null)

    try {
      const task = await dailyTaskApi.toggleCompleted(id)
      setTasks((current) => current.map((item) => (item.id === id ? task : item)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update daily task')
    }
  }

  const updateTask = async (task: DailyTask) => {
    setError(null)

    try {
      const nextTask = await dailyTaskApi.update(task)
      setTasks((current) => current.map((item) => (item.id === task.id ? nextTask : item)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update daily task')
      throw err
    }
  }

  const deleteTask = async (id: string) => {
    setError(null)

    try {
      await dailyTaskApi.delete(id)
      setTasks((current) => current.filter((item) => item.id !== id))
      setReminders(await dailyTaskApi.listReminders(true))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete daily task')
    }
  }

  const scanReminders = async () => {
    setError(null)

    try {
      await dailyTaskApi.scanReminders()
      setReminders(await dailyTaskApi.listReminders(true))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to scan reminders')
    }
  }

  const markAllRead = async () => {
    setError(null)

    try {
      await dailyTaskApi.markAllReminderRead()
      setReminders([])
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to mark reminders read')
    }
  }

  return {
    tasks,
    reminders,
    loading,
    error,
    unfinishedCount,
    createTask,
    updateTask,
    deleteTask,
    toggleTask,
    scanReminders,
    markAllRead,
    reload: load,
  }
}

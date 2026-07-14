import dayjs from 'dayjs'
import { useEffect, useMemo, useState } from 'react'
import { dailyTaskApi } from '../api/schedule'
import type { DailyTask, DailyTaskCompletion, DailyTaskDraft, ReminderMessage } from '../types/schedule'

export function useDailyTasks() {
  const [tasks, setTasks] = useState<DailyTask[]>([])
  const [reminders, setReminders] = useState<ReminderMessage[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const today = dayjs().format('YYYY-MM-DD')

  const unfinishedCount = useMemo(
    () => tasks.filter((task) => task.enabled && !task.completedToday).length,
    [tasks],
  )

  const load = async () => {
    setLoading(true)
    setError(null)

    try {
      const [nextTasks, nextReminders] = await Promise.all([
        dailyTaskApi.list(today),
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
      const nextTask = await dailyTaskApi.toggleCompleted(id, today)
      setTasks((current) =>
        current.map((item) => {
          if (item.id !== id) {
            return item
          }

          const previousStreakDays = item.streakDays ?? 0
          const apiStreakDays = nextTask.streakDays ?? 0
          const fallbackStreakDays = nextTask.completedToday
            ? item.completedToday
              ? Math.max(previousStreakDays, 1)
              : previousStreakDays + 1
            : apiStreakDays

          return {
            ...item,
            ...nextTask,
            taskDate: nextTask.taskDate ?? today,
            streakDays: nextTask.completedToday ? Math.max(apiStreakDays, fallbackStreakDays, 1) : apiStreakDays,
          }
        }),
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update daily task')
    }
  }

  const useProtectionCard = async (id: string, date: string) => {
    setError(null)

    try {
      const nextTask = await dailyTaskApi.useProtectionCard(id, date)
      setTasks((current) => current.map((item) => (item.id === id ? { ...item, ...nextTask } : item)))
      return nextTask
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to use protection card')
      throw err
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

  const loadCompletions = async (id: string, start: string, end: string): Promise<DailyTaskCompletion[]> => {
    setError(null)

    try {
      return await dailyTaskApi.completions(id, start, end)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load completion calendar')
      return []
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
    useProtectionCard,
    scanReminders,
    markAllRead,
    loadCompletions,
    reload: load,
  }
}

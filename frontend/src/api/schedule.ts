import { request } from './request'
import type {
  DailyTask,
  DailyTaskCompletion,
  DailyTaskDraft,
  ReminderMessage,
  ScheduleDraft,
  ScheduleItem,
} from '../types/schedule'

interface ApiResult<T> {
  code: number
  message: string
  data: T
}

interface ScheduleResponse {
  id: string
  title: string
  description: string | null
  location: string | null
  category: ScheduleItem['category']
  priority: ScheduleItem['priority']
  start: string
  end: string
  completed: boolean
}

function toScheduleItem(response: ScheduleResponse): ScheduleItem {
  return {
    id: response.id,
    title: response.title,
    description: response.description ?? '',
    location: response.location ?? '',
    category: response.category,
    priority: response.priority,
    start: new Date(response.start),
    end: new Date(response.end),
    completed: response.completed,
  }
}

function assertSuccess<T>(result: ApiResult<T>): T {
  if (result.code !== 0) {
    throw new Error(result.message || '请求失败')
  }

  return result.data
}

export const scheduleApi = {
  async list(): Promise<ScheduleItem[]> {
    const result = await request.get<unknown, ApiResult<ScheduleResponse[]>>('/schedules')
    return assertSuccess(result).map(toScheduleItem)
  },

  async get(id: string): Promise<ScheduleItem> {
    const result = await request.get<unknown, ApiResult<ScheduleResponse>>(`/schedules/${id}`)
    return toScheduleItem(assertSuccess(result))
  },

  async create(draft: ScheduleDraft): Promise<ScheduleItem> {
    const result = await request.post<unknown, ApiResult<ScheduleResponse>>('/schedules', draft)
    return toScheduleItem(assertSuccess(result))
  },

  async update(id: string, draft: ScheduleDraft): Promise<ScheduleItem> {
    const result = await request.put<unknown, ApiResult<ScheduleResponse>>(`/schedules/${id}`, draft)
    return toScheduleItem(assertSuccess(result))
  },

  async delete(id: string): Promise<void> {
    const result = await request.delete<unknown, ApiResult<null>>(`/schedules/${id}`)
    assertSuccess(result)
  },

  async toggleCompleted(id: string): Promise<ScheduleItem> {
    const result = await request.patch<unknown, ApiResult<ScheduleResponse>>(`/schedules/${id}/toggle-completed`)
    return toScheduleItem(assertSuccess(result))
  },
}

export const dailyTaskApi = {
  async list(date?: string): Promise<DailyTask[]> {
    const result = await request.get<unknown, ApiResult<DailyTask[]>>('/daily-tasks', {
      params: date ? { date } : undefined,
    })
    return assertSuccess(result)
  },

  async create(draft: DailyTaskDraft): Promise<DailyTask> {
    const result = await request.post<unknown, ApiResult<DailyTask>>('/daily-tasks', draft)
    return assertSuccess(result)
  },

  async update(task: DailyTask): Promise<DailyTask> {
    const result = await request.put<unknown, ApiResult<DailyTask>>(`/daily-tasks/${task.id}`, {
      title: task.title,
      description: task.description,
      enabled: task.enabled,
    })
    return assertSuccess(result)
  },

  async delete(id: string): Promise<void> {
    const result = await request.delete<unknown, ApiResult<null>>(`/daily-tasks/${id}`)
    assertSuccess(result)
  },

  async toggleCompleted(id: string, date?: string): Promise<DailyTask> {
    const result = await request.patch<unknown, ApiResult<DailyTask>>(`/daily-tasks/${id}/toggle-completed`, null, {
      params: date ? { date } : undefined,
    })
    return assertSuccess(result)
  },

  async useProtectionCard(id: string, date: string): Promise<DailyTask> {
    const result = await request.patch<unknown, ApiResult<DailyTask>>(`/daily-tasks/${id}/protection-card`, null, {
      params: { date },
    })
    return assertSuccess(result)
  },

  async completions(id: string, start: string, end: string): Promise<DailyTaskCompletion[]> {
    const result = await request.get<unknown, ApiResult<DailyTaskCompletion[]>>(`/daily-tasks/${id}/completions`, {
      params: { start, end },
    })
    return assertSuccess(result)
  },

  async scanReminders(): Promise<ReminderMessage[]> {
    const result = await request.post<unknown, ApiResult<ReminderMessage[]>>('/daily-tasks/reminders/scan')
    return assertSuccess(result)
  },

  async listReminders(unreadOnly = true): Promise<ReminderMessage[]> {
    const result = await request.get<unknown, ApiResult<ReminderMessage[]>>('/daily-tasks/reminders', {
      params: { unreadOnly },
    })
    return assertSuccess(result)
  },

  async markAllReminderRead(): Promise<void> {
    const result = await request.patch<unknown, ApiResult<null>>('/daily-tasks/reminders/read-all')
    assertSuccess(result)
  },
}

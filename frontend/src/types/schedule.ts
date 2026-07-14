export type SchedulePriority = 'low' | 'medium' | 'high'

export type ScheduleCategory = 'study' | 'work' | 'life' | 'community'

export interface ScheduleItem {
  id: string
  title: string
  description: string
  location: string
  category: ScheduleCategory
  priority: SchedulePriority
  start: Date
  end: Date
  completed: boolean
}

export interface ScheduleDraft {
  title: string
  description: string
  location: string
  category: ScheduleCategory
  priority: SchedulePriority
  date: string
  startTime: string
  endTime: string
}

export interface DailyTask {
  id: string
  title: string
  description: string
  enabled: boolean
  taskDate: string
  completedToday: boolean
  streakDays: number
  protectionCardCount: number
  completedAt: string | null
}

export interface DailyTaskDraft {
  title: string
  description: string
}

export interface ReminderMessage {
  id: string
  dailyTaskId: string
  reminderDate: string
  title: string
  content: string
  read: boolean
  createdAt: string
}

export interface DailyTaskCompletion {
  taskId: string
  taskDate: string
  completed: boolean
  protectedCompletion: boolean
  completedAt: string | null
}

import type { ScheduleCategory, SchedulePriority } from './schedule'

export interface LearningPlanItem {
  id: string
  dayIndex: number
  planDate: string
  title: string
  description: string
  startTime: string
  endTime: string
  category: ScheduleCategory
  priority: SchedulePriority
  dailyTask: boolean
  applied: boolean
  scheduleId?: string | null
}

export interface LearningPlan {
  id: string
  title: string
  summary: string
  sourceFilename: string
  goal: string
  startDate: string
  days: number
  dailyMinutes: number
  difficulty: string
  status: 'DRAFT' | 'APPLIED' | string
  dailyTaskId?: string | null
  createdAt?: string
  updatedAt?: string
  items: LearningPlanItem[]
}

export interface GenerateLearningPlanPayload {
  file: File
  goal: string
  startDate: string
  days: number
  dailyMinutes: number
  difficulty: string
}

export interface UpdateLearningPlanPayload {
  title: string
  summary: string
  goal: string
  startDate: string
  days: number
  dailyMinutes: number
  difficulty: string
  items: LearningPlanItem[]
}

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

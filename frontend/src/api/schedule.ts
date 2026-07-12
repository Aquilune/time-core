import type { ScheduleDraft, ScheduleItem } from '../types/schedule'

export const scheduleApi = {
  async list(): Promise<ScheduleItem[]> {
    return []
  },

  async create(_draft: ScheduleDraft): Promise<ScheduleItem | null> {
    return null
  },
}

import { request } from './request'
import type { GenerateLearningPlanPayload, LearningPlan, UpdateLearningPlanPayload } from '../types/aiPlan'

interface ApiResult<T> {
  code: number
  message: string
  data: T
}

function assertSuccess<T>(result: ApiResult<T>): T {
  if (result.code !== 0) {
    throw new Error(result.message || '请求失败')
  }

  return result.data
}

export const aiPlanApi = {
  async list(): Promise<LearningPlan[]> {
    const result = await request.get<unknown, ApiResult<LearningPlan[]>>('/ai-plans')
    return assertSuccess(result)
  },

  async getById(id: string): Promise<LearningPlan> {
    const result = await request.get<unknown, ApiResult<LearningPlan>>(`/ai-plans/${id}`)
    return assertSuccess(result)
  },

  async generate(payload: GenerateLearningPlanPayload): Promise<LearningPlan> {
    const formData = new FormData()
    formData.append('file', payload.file)
    formData.append('goal', payload.goal)
    formData.append('startDate', payload.startDate)
    formData.append('days', String(payload.days))
    formData.append('dailyMinutes', String(payload.dailyMinutes))
    formData.append('difficulty', payload.difficulty)

    const result = await request.post<unknown, ApiResult<LearningPlan>>('/ai-plans/generate', formData, {
      timeout: 300000,
    })
    return assertSuccess(result)
  },

  async update(id: string, payload: UpdateLearningPlanPayload): Promise<LearningPlan> {
    const result = await request.put<unknown, ApiResult<LearningPlan>>(`/ai-plans/${id}`, payload)
    return assertSuccess(result)
  },

  async apply(id: string, applyDailyTasks = false): Promise<LearningPlan> {
    const result = await request.post<unknown, ApiResult<LearningPlan>>(`/ai-plans/${id}/apply`, {
      applySchedules: true,
      applyDailyTasks,
    })
    return assertSuccess(result)
  },

  async delete(id: string): Promise<void> {
    const result = await request.delete<unknown, ApiResult<void>>(`/ai-plans/${id}`)
    assertSuccess(result)
  },
}

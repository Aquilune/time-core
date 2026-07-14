import { request } from './request'
import type { Profile } from '../types/profile'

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

export const profileApi = {
  async get(): Promise<Profile> {
    const result = await request.get<unknown, ApiResult<Profile>>('/profile')
    return assertSuccess(result)
  },

  async update(profile: Profile): Promise<Profile> {
    const result = await request.put<unknown, ApiResult<Profile>>('/profile', profile)
    return assertSuccess(result)
  },
}

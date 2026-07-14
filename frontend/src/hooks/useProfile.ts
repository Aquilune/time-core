import { useEffect, useState } from 'react'
import { profileApi } from '../api/profile'
import type { Profile } from '../types/profile'

export function useProfile() {
  const [profile, setProfile] = useState<Profile | null>(null)
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const load = async () => {
    setLoading(true)
    setError(null)

    try {
      setProfile(await profileApi.get())
    } catch (err) {
      setError(err instanceof Error ? err.message : '加载个人主页失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void load()
  }, [])

  const save = async (nextProfile: Profile) => {
    setSaving(true)
    setError(null)

    try {
      const saved = await profileApi.update(nextProfile)
      setProfile(saved)
      return saved
    } catch (err) {
      setError(err instanceof Error ? err.message : '保存个人主页失败')
      throw err
    } finally {
      setSaving(false)
    }
  }

  return { profile, loading, saving, error, save, reload: load }
}

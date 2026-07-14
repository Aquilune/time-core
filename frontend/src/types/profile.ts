export type ProfileItemType =
  | 'skill'
  | 'strength'
  | 'goal'
  | 'milestone'
  | 'showcase'
  | 'value'
  | 'affirmation'

export interface ProfileItem {
  id?: string
  type: ProfileItemType
  title: string
  description: string
  tag: string
  sortOrder: number
  visible: boolean
}

export interface Profile {
  id?: string
  displayName: string
  headline: string
  location: string
  role: string
  education: string
  bio: string
  vision: string
  currentFocus: string
  longTermGoal: string
  confidenceNote: string
  items: ProfileItem[]
}

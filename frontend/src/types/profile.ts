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
  gender: string
  age: string
  phone: string
  email: string
  organization: string
  location: string
  role: string
  degree: string
  education: string
  bio: string
  vision: string
  currentFocus: string
  longTermGoal: string
  confidenceNote: string
  items: ProfileItem[]
}

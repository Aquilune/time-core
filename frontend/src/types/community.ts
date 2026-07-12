export interface CommunityPost {
  id: string
  author: string
  avatar: string
  title: string
  content: string
  tags: string[]
  likes: number
  comments: number
  createdAt: string
}

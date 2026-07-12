import { Heart, MessageCircle, Tag } from 'lucide-react'
import type { CommunityPost } from '../../types/community'

interface PostCardProps {
  post: CommunityPost
}

export default function PostCard({ post }: PostCardProps) {
  return (
    <article className="surface p-5">
      <div className="flex items-start gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-lg bg-primary-100 text-sm font-bold text-primary-700 dark:bg-primary-950 dark:text-primary-300">
          {post.avatar}
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h3 className="font-bold text-slate-900 dark:text-white">{post.title}</h3>
              <p className="text-sm text-slate-500 dark:text-slate-400">{post.author} · {post.createdAt}</p>
            </div>
          </div>

          <p className="mt-3 text-sm leading-6 text-slate-600 dark:text-slate-300">{post.content}</p>

          <div className="mt-4 flex flex-wrap gap-2">
            {post.tags.map((tag) => (
              <span key={tag} className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-500 dark:bg-slate-800 dark:text-slate-300">
                <Tag className="h-3 w-3" />
                {tag}
              </span>
            ))}
          </div>

          <div className="mt-4 flex items-center gap-4 text-sm font-semibold text-slate-500">
            <span className="inline-flex items-center gap-1.5">
              <Heart className="h-4 w-4" />
              {post.likes}
            </span>
            <span className="inline-flex items-center gap-1.5">
              <MessageCircle className="h-4 w-4" />
              {post.comments}
            </span>
          </div>
        </div>
      </div>
    </article>
  )
}

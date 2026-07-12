import { PenLine, TrendingUp, UsersRound } from 'lucide-react'
import PostCard from '../components/community/PostCard'
import type { CommunityPost } from '../types/community'

const posts: CommunityPost[] = [
  {
    id: '1',
    author: '计划研究员',
    avatar: '计',
    title: '我用时间块把一周学习任务拆成了 12 个小目标',
    content: '先把目标拆到 60-90 分钟，再给每个时间块绑定明确产出。这样复盘的时候不会只剩一句“今天学了很多”。',
    tags: ['时间管理', '学习计划', '复盘'],
    likes: 128,
    comments: 18,
    createdAt: '10 分钟前',
  },
  {
    id: '2',
    author: '前端练习生',
    avatar: '前',
    title: '日程系统第一版应该先做哪些页面？',
    content: '我会先做日历视图、今日列表、新建表单和个人主页。后端可以等交互模型稳定后再接，避免接口反复改。',
    tags: ['React', '项目架构', '前端'],
    likes: 96,
    comments: 12,
    createdAt: '1 小时前',
  },
  {
    id: '3',
    author: '效率工具爱好者',
    avatar: '效',
    title: '社区分享模块可以变成公开复盘墙',
    content: '用户发布的不只是动态，也可以是计划模板、任务清单和阶段总结。这样社区会和日程管理形成闭环。',
    tags: ['社区', '产品设计', '模板'],
    likes: 72,
    comments: 9,
    createdAt: '昨天',
  },
]

export default function CommunityPage() {
  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-primary-700 dark:text-primary-300">Community</p>
          <h1 className="mt-1 text-3xl font-bold text-slate-950 dark:text-white">社区分享</h1>
          <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">沉淀计划模板、学习方法和阶段复盘。</p>
        </div>
        <button className="btn-primary">
          <PenLine className="h-4 w-4" />
          发布分享
        </button>
      </div>

      <div className="grid gap-6 lg:grid-cols-[1fr_320px]">
        <div className="space-y-4">
          {posts.map((post) => (
            <PostCard key={post.id} post={post} />
          ))}
        </div>

        <aside className="space-y-4">
          <section className="surface p-5">
            <div className="flex items-center gap-3">
              <TrendingUp className="h-5 w-5 text-primary-600" />
              <h2 className="font-bold text-slate-900 dark:text-white">热门话题</h2>
            </div>
            <div className="mt-4 space-y-2">
              {['# 一周计划模板', '# React 项目拆分', '# 学习复盘', '# 公开打卡'].map((topic) => (
                <button key={topic} className="block w-full rounded-lg bg-slate-50 px-3 py-2 text-left text-sm font-semibold text-slate-600 hover:bg-slate-100 dark:bg-slate-800 dark:text-slate-300 dark:hover:bg-slate-700">
                  {topic}
                </button>
              ))}
            </div>
          </section>

          <section className="surface p-5">
            <div className="flex items-center gap-3">
              <UsersRound className="h-5 w-5 text-primary-600" />
              <h2 className="font-bold text-slate-900 dark:text-white">社区数据</h2>
            </div>
            <div className="mt-4 grid grid-cols-2 gap-3">
              <div className="rounded-lg bg-slate-50 p-4 dark:bg-slate-800">
                <p className="text-2xl font-bold text-slate-900 dark:text-white">248</p>
                <p className="text-xs text-slate-500">分享数</p>
              </div>
              <div className="rounded-lg bg-slate-50 p-4 dark:bg-slate-800">
                <p className="text-2xl font-bold text-slate-900 dark:text-white">1.2k</p>
                <p className="text-xs text-slate-500">互动数</p>
              </div>
            </div>
          </section>
        </aside>
      </div>
    </div>
  )
}

import { Link, Outlet, useLocation } from 'react-router-dom'
import { motion } from 'framer-motion'
import { BrainCircuit, CalendarDays, ChevronRight, Compass, Moon, Share2, Sun, UserRound } from 'lucide-react'
import { useTheme } from '../hooks/useTheme'
import { ROUTES } from '../constants/routes'

const navGroups = [
  {
    id: 'core',
    title: '核心功能',
    items: [
      {
        id: 'schedule',
        path: ROUTES.schedule,
        label: '日程管理',
        description: '安排任务、会议和学习计划',
        icon: CalendarDays,
      },
      {
        id: 'aiPlans',
        path: ROUTES.aiPlans,
        label: 'AI 学习计划',
        description: '资料解析、计划生成与应用',
        icon: BrainCircuit,
      },
      {
        id: 'profile',
        path: ROUTES.profile,
        label: '个人主页',
        description: '展示个人经历与能力画像',
        icon: UserRound,
      },
      {
        id: 'community',
        path: ROUTES.community,
        label: '社区分享',
        description: '发布计划、方法和复盘',
        icon: Share2,
      },
    ],
  },
]

export default function Layout() {
  const location = useLocation()
  const { theme, toggleTheme } = useTheme()

  const isActive = (path: string) => location.pathname === path || location.pathname.startsWith(`${path}/`)

  return (
    <div className="flex min-h-screen bg-slate-50 dark:bg-slate-950">
      <aside className="fixed left-0 top-0 z-40 flex h-screen w-64 flex-col border-r border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="border-b border-slate-200 p-6 dark:border-slate-800">
          <Link to={ROUTES.schedule} className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary-600 text-white shadow-lg shadow-primary-600/20">
              <Compass className="h-5 w-5" />
            </div>
            <div>
              <span className="block text-lg font-bold text-slate-900 dark:text-white">Schedule Hub</span>
              <span className="block text-xs text-slate-500 dark:text-slate-400">个人日程管理系统</span>
            </div>
          </Link>
        </div>

        <div className="px-4 py-3">
          <button onClick={toggleTheme} className="btn-secondary w-full px-3 py-2">
            {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            {theme === 'dark' ? '浅色模式' : '深色模式'}
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto p-4">
          {navGroups.map((group) => (
            <div key={group.id} className="space-y-2">
              <div className="px-3 text-xs font-bold uppercase tracking-wide text-slate-400">{group.title}</div>
              {group.items.map((item) => {
                const active = isActive(item.path)
                const Icon = item.icon

                return (
                  <Link
                    key={item.id}
                    to={item.path}
                    className={`group flex items-center gap-3 rounded-lg px-3 py-2.5 transition ${
                      active
                        ? 'bg-primary-50 text-primary-700 dark:bg-primary-950/50 dark:text-primary-300'
                        : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white'
                    }`}
                  >
                    <span
                      className={`flex h-9 w-9 items-center justify-center rounded-lg ${
                        active ? 'bg-primary-100 dark:bg-primary-900' : 'bg-slate-100 dark:bg-slate-800'
                      }`}
                    >
                      <Icon className="h-5 w-5" />
                    </span>
                    <span className="min-w-0 flex-1">
                      <span className="block text-sm font-semibold">{item.label}</span>
                      <span className="block truncate text-xs text-slate-400 dark:text-slate-500">
                        {item.description}
                      </span>
                    </span>
                    {active && <ChevronRight className="h-4 w-4" />}
                  </Link>
                )
              })}
            </div>
          ))}
        </nav>

        <div className="border-t border-slate-200 p-4 dark:border-slate-800">
          <div className="rounded-lg bg-slate-100 px-3 py-2 dark:bg-slate-800">
            <p className="text-xs font-semibold text-slate-700 dark:text-slate-200">下一步可扩展</p>
            <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">登录、提醒、好友、AI 计划助手</p>
          </div>
        </div>
      </aside>

      <main className="ml-64 min-h-screen flex-1 overflow-y-auto p-8">
        <motion.div
          key={location.pathname}
          initial={{ opacity: 0, y: 14 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.25 }}
        >
          <Outlet />
        </motion.div>
      </main>
    </div>
  )
}

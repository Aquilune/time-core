import { Code2, Layers3, Rocket } from 'lucide-react'

const experiences = [
  {
    icon: Code2,
    title: '前端基础建设',
    description: '学习 React、TypeScript、路由、组件拆分和工程化配置。',
  },
  {
    icon: Layers3,
    title: '业务模块建模',
    description: '围绕日程、个人主页、社区分享抽象页面、类型、状态和 API 层。',
  },
  {
    icon: Rocket,
    title: '未来功能扩展',
    description: '计划加入提醒通知、好友关注、数据统计、AI 计划建议等能力。',
  },
]

export default function ProfileTimeline() {
  return (
    <section className="surface p-6">
      <h2 className="text-lg font-bold text-slate-900 dark:text-white">成长路线</h2>
      <div className="mt-5 space-y-4">
        {experiences.map((item) => (
          <div key={item.title} className="flex gap-4">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary-50 text-primary-700 dark:bg-primary-950 dark:text-primary-300">
              <item.icon className="h-5 w-5" />
            </div>
            <div>
              <h3 className="font-semibold text-slate-900 dark:text-white">{item.title}</h3>
              <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{item.description}</p>
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}

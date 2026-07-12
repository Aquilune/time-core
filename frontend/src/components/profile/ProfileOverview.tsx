import { BriefcaseBusiness, GraduationCap, MapPin, Sparkles } from 'lucide-react'

export default function ProfileOverview() {
  return (
    <section className="surface overflow-hidden">
      <div className="grid gap-0 lg:grid-cols-[1.1fr_0.9fr]">
        <div className="p-8">
          <p className="text-sm font-semibold text-primary-700 dark:text-primary-300">Personal Homepage</p>
          <h1 className="mt-2 text-3xl font-bold text-slate-950 dark:text-white">你好，我是这个系统的主人</h1>
          <p className="mt-4 max-w-2xl text-slate-600 dark:text-slate-300">
            这里会作为个人主页，集中展示学习方向、项目经历、技能标签、当前目标和公开分享内容。
            后续可以接入登录用户信息，变成每个用户自己的展示页。
          </p>

          <div className="mt-6 grid gap-3 sm:grid-cols-3">
            {[
              { icon: GraduationCap, label: '学习方向', value: '前端工程 / 全栈开发' },
              { icon: BriefcaseBusiness, label: '项目定位', value: '效率工具与社区平台' },
              { icon: MapPin, label: '当前状态', value: '持续迭代中' },
            ].map((item) => (
              <div key={item.label} className="rounded-lg bg-slate-50 p-4 dark:bg-slate-800">
                <item.icon className="h-5 w-5 text-primary-600" />
                <p className="mt-3 text-xs font-semibold text-slate-400">{item.label}</p>
                <p className="mt-1 text-sm font-bold text-slate-900 dark:text-white">{item.value}</p>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-slate-900 p-8 text-white">
          <div className="flex h-full min-h-72 flex-col justify-between rounded-lg border border-white/10 bg-white/5 p-6">
            <Sparkles className="h-8 w-8 text-primary-300" />
            <div>
              <p className="text-sm text-slate-300">本月目标</p>
              <p className="mt-2 text-2xl font-bold">完成日程、主页、社区三大模块的前后端闭环。</p>
            </div>
            <div className="grid grid-cols-3 gap-3 text-center">
              <div>
                <p className="text-2xl font-bold">3</p>
                <p className="text-xs text-slate-400">核心模块</p>
              </div>
              <div>
                <p className="text-2xl font-bold">12</p>
                <p className="text-xs text-slate-400">技能标签</p>
              </div>
              <div>
                <p className="text-2xl font-bold">28</p>
                <p className="text-xs text-slate-400">计划任务</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}

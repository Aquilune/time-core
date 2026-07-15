import { BrainCircuit } from 'lucide-react'
import AiLearningPlanPanel from '../components/schedule/AiLearningPlanPanel'
import { useSchedule } from '../hooks/useSchedule'

export default function AiPlansPage() {
  const { reload } = useSchedule()

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <div className="flex items-center gap-3 text-primary-700 dark:text-primary-300">
            <BrainCircuit className="h-7 w-7" />
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">AI 学习计划</h1>
          </div>
          <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
            上传学习资料，生成可管理、可编辑、可一键应用到日程的学习计划。
          </p>
        </div>
      </header>

      <div className="max-w-6xl">
        <AiLearningPlanPanel onApplied={reload} />
      </div>
    </div>
  )
}

import { CalendarPlus, Filter } from 'lucide-react'
import type { ScheduleCategory } from '../../types/schedule'

const filters: Array<{ value: ScheduleCategory | 'all'; label: string }> = [
  { value: 'all', label: '全部' },
  { value: 'study', label: '学习' },
  { value: 'work', label: '工作' },
  { value: 'life', label: '生活' },
  { value: 'community', label: '社区' },
]

interface ScheduleHeaderProps {
  activeCategory: ScheduleCategory | 'all'
  onCategoryChange: (category: ScheduleCategory | 'all') => void
  onCreate: () => void
}

export default function ScheduleHeader({ activeCategory, onCategoryChange, onCreate }: ScheduleHeaderProps) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div>
        <p className="text-sm font-semibold text-primary-700 dark:text-primary-300">Schedule</p>
        <h1 className="mt-1 text-3xl font-bold text-slate-950 dark:text-white">日程管理</h1>
        <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
          把学习、工作、生活和社区分享放在同一个节奏里。
        </p>
      </div>

      <div className="flex flex-wrap items-center gap-3">
        <div className="surface flex items-center gap-2 px-2 py-2">
          <Filter className="ml-1 h-4 w-4 text-slate-400" />
          {filters.map((filter) => (
            <button
              key={filter.value}
              onClick={() => onCategoryChange(filter.value)}
              className={`rounded-md px-3 py-1.5 text-sm font-semibold transition ${
                activeCategory === filter.value
                  ? 'bg-primary-600 text-white'
                  : 'text-slate-500 hover:bg-slate-100 hover:text-slate-900 dark:text-slate-400 dark:hover:bg-slate-800 dark:hover:text-white'
              }`}
            >
              {filter.label}
            </button>
          ))}
        </div>
        <button onClick={onCreate} className="btn-primary">
          <CalendarPlus className="h-4 w-4" />
          新建日程
        </button>
      </div>
    </div>
  )
}

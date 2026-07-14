import { CheckCircle2, Circle, Clock, Eye, MapPin } from 'lucide-react'
import type { ScheduleItem } from '../../types/schedule'
import { formatDateLabel, formatTimeRange } from '../../utils/date'

const priorityStyles = {
  high: 'bg-rose-50 text-rose-700 dark:bg-rose-950/50 dark:text-rose-300',
  medium: 'bg-amber-50 text-amber-700 dark:bg-amber-950/50 dark:text-amber-300',
  low: 'bg-emerald-50 text-emerald-700 dark:bg-emerald-950/50 dark:text-emerald-300',
}

const categoryLabels = {
  study: '学习',
  work: '工作',
  life: '生活',
  community: '社区',
}

interface ScheduleListProps {
  items: ScheduleItem[]
  title?: string
  emptyText?: string
  onToggleComplete: (id: string) => void | Promise<void>
  onOpenDetail: (item: ScheduleItem) => void
}

export default function ScheduleList({
  items,
  title = '今日日程',
  emptyText = '当前没有日程。',
  onToggleComplete,
  onOpenDetail,
}: ScheduleListProps) {
  return (
    <div className="surface p-5">
      <div className="mb-4 flex items-center justify-between">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white">{title}</h2>
        <span className="text-sm text-slate-500">{items.length} 项</span>
      </div>

      <div className="max-h-[520px] space-y-3 overflow-y-auto pr-1">
        {items.map((item) => (
          <div key={item.id} className="rounded-lg border border-slate-200 p-4 dark:border-slate-800">
            <div className="flex items-start gap-3">
              <button
                onClick={() => onToggleComplete(item.id)}
                className="mt-0.5 text-slate-400 transition hover:text-primary-600"
                aria-label={item.completed ? '标记为未完成' : '标记为完成'}
              >
                {item.completed ? <CheckCircle2 className="h-5 w-5 text-primary-600" /> : <Circle className="h-5 w-5" />}
              </button>
              <div className="min-w-0 flex-1">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className={`font-semibold ${item.completed ? 'text-slate-400 line-through' : 'text-slate-900 dark:text-white'}`}>
                    {item.title}
                  </h3>
                  <span className={`rounded-full px-2 py-1 text-xs font-bold ${priorityStyles[item.priority]}`}>
                    {item.priority === 'high' ? '高优先级' : item.priority === 'medium' ? '中优先级' : '低优先级'}
                  </span>
                  <span className="rounded-full bg-slate-100 px-2 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">
                    {categoryLabels[item.category]}
                  </span>
                </div>
                {item.description && <p className="mt-2 line-clamp-2 text-sm text-slate-500 dark:text-slate-400">{item.description}</p>}
                <div className="mt-3 flex flex-wrap gap-4 text-xs font-medium text-slate-400">
                  <span className="flex items-center gap-1.5">
                    <Clock className="h-4 w-4" />
                    {formatDateLabel(item.start)} {formatTimeRange(item.start, item.end)}
                  </span>
                  {item.location && (
                    <span className="flex items-center gap-1.5">
                      <MapPin className="h-4 w-4" />
                      {item.location}
                    </span>
                  )}
                </div>
              </div>
              <button
                type="button"
                onClick={() => onOpenDetail(item)}
                className="rounded-lg p-2 text-slate-400 transition hover:bg-slate-100 hover:text-primary-600 dark:hover:bg-slate-800"
                title="查看详情"
              >
                <Eye className="h-4 w-4" />
              </button>
            </div>
          </div>
        ))}

        {items.length === 0 && (
          <div className="rounded-lg border border-dashed border-slate-300 px-4 py-10 text-center text-sm text-slate-500 dark:border-slate-700">
            {emptyText}
          </div>
        )}
      </div>
    </div>
  )
}

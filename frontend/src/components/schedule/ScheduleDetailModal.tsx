import dayjs from 'dayjs'
import { CheckCircle2, Clock, Edit3, MapPin, Trash2, X } from 'lucide-react'
import type { ScheduleItem } from '../../types/schedule'
import { formatDateLabel, formatTimeRange } from '../../utils/date'

const categoryLabels = {
  study: '学习',
  work: '工作',
  life: '生活',
  community: '社区',
}

const priorityLabels = {
  high: '高优先级',
  medium: '中优先级',
  low: '低优先级',
}

interface ScheduleDetailModalProps {
  item: ScheduleItem | null
  onClose: () => void
  onEdit: (item: ScheduleItem) => void
  onDelete: (item: ScheduleItem) => void
  onToggleComplete: (item: ScheduleItem) => void | Promise<void>
}

export default function ScheduleDetailModal({
  item,
  onClose,
  onEdit,
  onDelete,
  onToggleComplete,
}: ScheduleDetailModalProps) {
  if (!item) {
    return null
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-lg rounded-lg bg-white shadow-2xl dark:bg-slate-900">
        <div className="flex items-start justify-between gap-4 border-b border-slate-200 px-6 py-5 dark:border-slate-800">
          <div>
            <div className="mb-2 flex flex-wrap gap-2">
              <span className="rounded-full bg-primary-50 px-2.5 py-1 text-xs font-bold text-primary-700 dark:bg-primary-950 dark:text-primary-300">
                {categoryLabels[item.category]}
              </span>
              <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">
                {priorityLabels[item.priority]}
              </span>
              {item.completed && (
                <span className="rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-bold text-emerald-700 dark:bg-emerald-950 dark:text-emerald-300">
                  已完成
                </span>
              )}
            </div>
            <h2 className="text-xl font-bold text-slate-950 dark:text-white">{item.title}</h2>
          </div>
          <button onClick={onClose} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-5 p-6">
          <div className="grid gap-3 text-sm text-slate-600 dark:text-slate-300">
            <div className="flex items-center gap-2">
              <Clock className="h-4 w-4 text-slate-400" />
              {formatDateLabel(item.start)} {formatTimeRange(item.start, item.end)}
              <span className="text-slate-400">({dayjs(item.start).format('YYYY-MM-DD')})</span>
            </div>
            {item.location && (
              <div className="flex items-center gap-2">
                <MapPin className="h-4 w-4 text-slate-400" />
                {item.location}
              </div>
            )}
          </div>

          <div>
            <p className="text-xs font-bold uppercase text-slate-400">描述</p>
            <p className="mt-2 min-h-20 rounded-lg bg-slate-50 p-4 text-sm leading-6 text-slate-600 dark:bg-slate-950 dark:text-slate-300">
              {item.description || '暂无描述'}
            </p>
          </div>
        </div>

        <div className="flex flex-wrap justify-between gap-3 border-t border-slate-200 px-6 py-4 dark:border-slate-800">
          <button type="button" onClick={() => onDelete(item)} className="btn-secondary text-rose-600 hover:text-rose-700">
            <Trash2 className="h-4 w-4" />
            删除
          </button>
          <div className="flex gap-3">
            <button type="button" onClick={() => onToggleComplete(item)} className="btn-secondary">
              <CheckCircle2 className="h-4 w-4" />
              {item.completed ? '标记未完成' : '标记完成'}
            </button>
            <button type="button" onClick={() => onEdit(item)} className="btn-primary">
              <Edit3 className="h-4 w-4" />
              编辑
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}

import dayjs from 'dayjs'
import { X } from 'lucide-react'
import { useEffect, useState, type FormEvent } from 'react'
import type { ScheduleDraft } from '../../types/schedule'

const initialDraft: ScheduleDraft = {
  title: '',
  description: '',
  location: '',
  category: 'study',
  priority: 'medium',
  date: dayjs().format('YYYY-MM-DD'),
  startTime: '09:00',
  endTime: '10:00',
}

interface ScheduleFormModalProps {
  open: boolean
  mode?: 'create' | 'edit'
  initialValue?: ScheduleDraft | null
  onClose: () => void
  onSubmit: (draft: ScheduleDraft) => void | Promise<void>
}

export default function ScheduleFormModal({
  open,
  mode = 'create',
  initialValue,
  onClose,
  onSubmit,
}: ScheduleFormModalProps) {
  const [draft, setDraft] = useState<ScheduleDraft>(initialValue ?? initialDraft)

  useEffect(() => {
    if (open) {
      setDraft(initialValue ?? initialDraft)
    }
  }, [initialValue, open])

  if (!open) {
    return null
  }

  const updateDraft = <K extends keyof ScheduleDraft>(key: K, value: ScheduleDraft[K]) => {
    setDraft((current) => ({ ...current, [key]: value }))
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    await onSubmit(draft)
    setDraft(initialDraft)
    onClose()
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 p-4 backdrop-blur-sm">
      <div className="w-full max-w-xl rounded-lg bg-white shadow-2xl dark:bg-slate-900">
        <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4 dark:border-slate-800">
          <div>
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">
              {mode === 'edit' ? '编辑日程' : '新建日程'}
            </h2>
            <p className="text-sm text-slate-500 dark:text-slate-400">
              保存后会同步到后端和 PostgreSQL 数据库。
            </p>
          </div>
          <button onClick={onClose} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4 p-6">
          <label className="block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">标题</span>
            <input
              required
              value={draft.title}
              onChange={(event) => updateDraft('title', event.target.value)}
              className="field w-full"
              placeholder="例如：完成日程模块页面优化"
            />
          </label>

          <label className="block">
            <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">描述</span>
            <textarea
              value={draft.description}
              onChange={(event) => updateDraft('description', event.target.value)}
              className="field min-h-24 w-full resize-none"
              placeholder="补充目标、产出或备注"
            />
          </label>

          <div className="grid gap-4 md:grid-cols-2">
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">日期</span>
              <input
                type="date"
                value={draft.date}
                onChange={(event) => updateDraft('date', event.target.value)}
                className="field w-full"
              />
            </label>
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">地点</span>
              <input
                value={draft.location}
                onChange={(event) => updateDraft('location', event.target.value)}
                className="field w-full"
                placeholder="书房 / 公司 / 线上"
              />
            </label>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">开始时间</span>
              <input
                type="time"
                value={draft.startTime}
                onChange={(event) => updateDraft('startTime', event.target.value)}
                className="field w-full"
              />
            </label>
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">结束时间</span>
              <input
                type="time"
                value={draft.endTime}
                onChange={(event) => updateDraft('endTime', event.target.value)}
                className="field w-full"
              />
            </label>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">分类</span>
              <select
                value={draft.category}
                onChange={(event) => updateDraft('category', event.target.value as ScheduleDraft['category'])}
                className="field w-full"
              >
                <option value="study">学习</option>
                <option value="work">工作</option>
                <option value="life">生活</option>
                <option value="community">社区</option>
              </select>
            </label>
            <label className="block">
              <span className="mb-1.5 block text-sm font-semibold text-slate-700 dark:text-slate-200">优先级</span>
              <select
                value={draft.priority}
                onChange={(event) => updateDraft('priority', event.target.value as ScheduleDraft['priority'])}
                className="field w-full"
              >
                <option value="high">高</option>
                <option value="medium">中</option>
                <option value="low">低</option>
              </select>
            </label>
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <button type="button" onClick={onClose} className="btn-secondary">
              取消
            </button>
            <button type="submit" className="btn-primary">
              保存日程
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

import dayjs from 'dayjs'
import {
  Bell,
  CalendarDays,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Circle,
  Flame,
  Pencil,
  Plus,
  RefreshCw,
  Save,
  ShieldCheck,
  Trash2,
  X,
} from 'lucide-react'
import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { useDailyTasks } from '../../hooks/useDailyTasks'
import type { DailyTask, DailyTaskCompletion } from '../../types/schedule'

export default function DailyTaskPanel() {
  const {
    tasks,
    reminders,
    loading,
    error,
    unfinishedCount,
    createTask,
    updateTask,
    deleteTask,
    toggleTask,
    useProtectionCard,
    scanReminders,
    markAllRead,
    loadCompletions,
  } = useDailyTasks()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editingTitle, setEditingTitle] = useState('')
  const [editingDescription, setEditingDescription] = useState('')
  const [calendarOpen, setCalendarOpen] = useState(false)
  const [calendarRefreshKey, setCalendarRefreshKey] = useState(0)

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    await createTask({ title, description })
    setTitle('')
    setDescription('')
  }

  const startEdit = (task: DailyTask) => {
    setEditingId(task.id)
    setEditingTitle(task.title)
    setEditingDescription(task.description)
  }

  const cancelEdit = () => {
    setEditingId(null)
    setEditingTitle('')
    setEditingDescription('')
  }

  const saveEdit = async (task: DailyTask) => {
    await updateTask({ ...task, title: editingTitle, description: editingDescription })
    cancelEdit()
  }

  const toggleEnabled = async (task: DailyTask) => {
    await updateTask({ ...task, enabled: !task.enabled })
  }

  const handleToggleTask = async (id: string) => {
    await toggleTask(id)
    setCalendarRefreshKey((current) => current + 1)
  }

  return (
    <div className="surface p-5">
      <div className="mb-4 flex items-start justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">每日任务</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">今日还有 {unfinishedCount} 项未完成</p>
        </div>
        <div className="flex gap-2">
          <button
            type="button"
            onClick={() => setCalendarOpen(true)}
            className="btn-secondary px-3 py-2"
            title="查看打卡日历"
            aria-label="查看打卡日历"
          >
            <CalendarDays className="h-4 w-4" />
          </button>
          <button type="button" onClick={scanReminders} className="btn-secondary px-3 py-2" title="立即扫描未完成任务并生成提醒">
            <RefreshCw className="h-4 w-4" />
          </button>
        </div>
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/40 dark:text-rose-300">
          {error}
        </div>
      )}

      {reminders.length > 0 && (
        <div className="mb-4 rounded-lg border border-amber-200 bg-amber-50 p-3 dark:border-amber-900 dark:bg-amber-950/40">
          <div className="mb-2 flex items-center justify-between gap-3">
            <div className="flex items-center gap-2 text-sm font-bold text-amber-800 dark:text-amber-200">
              <Bell className="h-4 w-4" />
              未读提醒 {reminders.length}
            </div>
            <button type="button" onClick={markAllRead} className="text-xs font-semibold text-amber-700 dark:text-amber-200">
              全部已读
            </button>
          </div>
          <div className="space-y-2">
            {reminders.map((message) => (
              <div key={message.id} className="text-sm text-amber-800 dark:text-amber-100">
                {message.content}
              </div>
            ))}
          </div>
        </div>
      )}

      <form onSubmit={handleSubmit} className="mb-4 space-y-3">
        <input
          required
          value={title}
          onChange={(event) => setTitle(event.target.value)}
          className="field w-full"
          placeholder="例如：背 20 个英语单词"
        />
        <input
          value={description}
          onChange={(event) => setDescription(event.target.value)}
          className="field w-full"
          placeholder="备注，可不填"
        />
        <button type="submit" className="btn-primary w-full" disabled={loading}>
          <Plus className="h-4 w-4" />
          添加每日任务
        </button>
      </form>

      <div className="space-y-3">
        {tasks.map((task) => {
          const isEditing = editingId === task.id

          return (
            <div
              key={task.id}
              className={`rounded-lg border p-3 ${
                task.enabled
                  ? 'border-slate-200 dark:border-slate-800'
                  : 'border-slate-200 bg-slate-50 opacity-75 dark:border-slate-800 dark:bg-slate-950'
              }`}
            >
              <div className="flex items-start gap-3">
                <div className="min-w-0 flex-1">
                  {isEditing ? (
                    <div className="space-y-2">
                      <input required value={editingTitle} onChange={(event) => setEditingTitle(event.target.value)} className="field w-full" />
                      <input value={editingDescription} onChange={(event) => setEditingDescription(event.target.value)} className="field w-full" />
                    </div>
                  ) : (
                    <>
                      <div className="flex flex-col items-start gap-2">
                        <h3 className={`font-semibold ${task.completedToday ? 'text-slate-400 line-through' : 'text-slate-900 dark:text-white'}`}>
                          {task.title}
                        </h3>
                        <div className="flex flex-wrap items-center gap-2">
                          <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2 py-1 text-xs font-bold text-amber-700 dark:bg-amber-950/50 dark:text-amber-300">
                            <Flame className="h-3.5 w-3.5" />
                            连续打卡 {task.streakDays ?? 0} 天
                          </span>
                          <span className="inline-flex items-center gap-1 rounded-full bg-sky-50 px-2 py-1 text-xs font-bold text-sky-700 dark:bg-sky-950/50 dark:text-sky-300">
                            <ShieldCheck className="h-3.5 w-3.5" />
                            保护卡 {task.protectionCardCount ?? 0} 张
                          </span>
                          {!task.enabled && (
                            <span className="rounded-full bg-slate-100 px-2 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">
                              已停用
                            </span>
                          )}
                        </div>
                      </div>
                      {task.description && <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{task.description}</p>}
                    </>
                  )}
                </div>

                <div className="flex shrink-0 items-center gap-1">
                  {isEditing ? (
                    <>
                      <button type="button" onClick={() => saveEdit(task)} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-primary-600 dark:hover:bg-slate-800" title="保存">
                        <Save className="h-4 w-4" />
                      </button>
                      <button type="button" onClick={cancelEdit} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800" title="取消">
                        <X className="h-4 w-4" />
                      </button>
                    </>
                  ) : (
                    <>
                      <button
                        type="button"
                        onClick={() => handleToggleTask(task.id)}
                        className={`inline-flex items-center gap-1 rounded-lg px-3 py-2 text-xs font-bold transition disabled:cursor-not-allowed disabled:opacity-40 ${
                          task.completedToday
                            ? 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100 dark:bg-emerald-950/50 dark:text-emerald-200'
                            : 'bg-primary-50 text-primary-700 hover:bg-primary-100 dark:bg-primary-950/50 dark:text-primary-200'
                        }`}
                        title={task.completedToday ? '取消今日打卡' : '完成今日打卡'}
                        disabled={!task.enabled}
                      >
                        {task.completedToday ? <CheckCircle2 className="h-4 w-4" /> : <Circle className="h-4 w-4" />}
                        {task.completedToday ? '取消打卡' : '打卡'}
                      </button>
                      <button type="button" onClick={() => startEdit(task)} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-primary-600 dark:hover:bg-slate-800" title="编辑">
                        <Pencil className="h-4 w-4" />
                      </button>
                      <button type="button" onClick={() => toggleEnabled(task)} className="rounded-lg px-2 py-1 text-xs font-semibold text-slate-500 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-slate-800 dark:hover:text-slate-200" title={task.enabled ? '停用' : '启用'}>
                        {task.enabled ? '停用' : '启用'}
                      </button>
                      <button type="button" onClick={() => deleteTask(task.id)} className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/40" title="删除">
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </>
                  )}
                </div>
              </div>
            </div>
          )
        })}

        {tasks.length === 0 && (
          <div className="rounded-lg border border-dashed border-slate-300 px-4 py-8 text-center text-sm text-slate-500 dark:border-slate-700">
            还没有每日任务。
          </div>
        )}
      </div>

      <DailyTaskCalendarModal
        open={calendarOpen}
        tasks={tasks}
        refreshKey={calendarRefreshKey}
        onClose={() => setCalendarOpen(false)}
        loadCompletions={loadCompletions}
        useProtectionCard={useProtectionCard}
        onProtected={() => setCalendarRefreshKey((current) => current + 1)}
      />
    </div>
  )
}

function DailyTaskCalendarModal({
  open,
  tasks,
  refreshKey,
  onClose,
  loadCompletions,
  useProtectionCard,
  onProtected,
}: {
  open: boolean
  tasks: DailyTask[]
  refreshKey: number
  onClose: () => void
  loadCompletions: (id: string, start: string, end: string) => Promise<DailyTaskCompletion[]>
  useProtectionCard: (id: string, date: string) => Promise<DailyTask>
  onProtected: () => void
}) {
  const [selectedTaskId, setSelectedTaskId] = useState<string | null>(null)
  const [visibleMonth, setVisibleMonth] = useState(() => dayjs().startOf('month'))
  const [completions, setCompletions] = useState<DailyTaskCompletion[]>([])

  const selectedTask = tasks.find((task) => task.id === selectedTaskId) ?? tasks[0]
  const calendarStart = visibleMonth.startOf('month').startOf('week')
  const calendarEnd = visibleMonth.endOf('month').endOf('week')
  const rangeStart = calendarStart.format('YYYY-MM-DD')
  const rangeEnd = calendarEnd.format('YYYY-MM-DD')

  const days = useMemo(() => {
    const result: dayjs.Dayjs[] = []
    let cursor = calendarStart
    while (cursor.isBefore(calendarEnd) || cursor.isSame(calendarEnd, 'day')) {
      result.push(cursor)
      cursor = cursor.add(1, 'day')
    }
    return result
  }, [rangeStart, rangeEnd])

  const completedDates = useMemo(
    () => {
      const dates = new Set(completions.filter((item) => item.completed).map((item) => item.taskDate))
      if (selectedTask?.completedToday && selectedTask.taskDate) {
        dates.add(selectedTask.taskDate)
      }
      return dates
    },
    [completions, selectedTask?.completedToday, selectedTask?.taskDate],
  )

  useEffect(() => {
    if (!open || !selectedTask) return

    setSelectedTaskId(selectedTask.id)
    void loadCompletions(selectedTask.id, rangeStart, rangeEnd).then(setCompletions)
  }, [open, selectedTask?.id, rangeStart, rangeEnd, refreshKey])

  if (!open) return null

  const selectTask = async (task: DailyTask) => {
    setSelectedTaskId(task.id)
    setCompletions(await loadCompletions(task.id, rangeStart, rangeEnd))
  }

  const protectMissedDay = async (date: string) => {
    if (!selectedTask) return

    await useProtectionCard(selectedTask.id, date)
    setCompletions(await loadCompletions(selectedTask.id, rangeStart, rangeEnd))
    onProtected()
  }

  const previousMonth = () => setVisibleMonth((current) => current.subtract(1, 'month'))
  const nextMonth = () => setVisibleMonth((current) => current.add(1, 'month'))

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center overflow-hidden bg-slate-950/50 p-4 backdrop-blur-sm">
      <div
        className="grid overflow-hidden rounded-lg bg-white shadow-2xl dark:bg-slate-900"
        style={{
          width: '88vw',
          height: '82vh',
          maxWidth: 1200,
          maxHeight: 'calc(100vh - 56px)',
          gridTemplateColumns: 'minmax(0, 1fr) 280px',
          gridTemplateRows: 'minmax(0, 1fr)',
        }}
      >
        <div className="min-h-0 min-w-0 overflow-y-auto p-4">
          <div className="mb-5 flex items-start justify-between gap-4">
            <div>
              <h2 className="text-xl font-bold text-slate-950 dark:text-white">每日任务打卡日历</h2>
              <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
                当前查看：{selectedTask?.title ?? '暂无任务'}
              </p>
            </div>
            <button onClick={onClose} className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800">
              <X className="h-5 w-5" />
            </button>
          </div>

          <div className="mx-auto w-full max-w-[650px]">
            <div className="mb-4 flex items-center justify-between rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 dark:border-slate-800 dark:bg-slate-950">
              <button type="button" onClick={previousMonth} className="rounded-md p-2 text-slate-500 hover:bg-white hover:text-slate-900 dark:hover:bg-slate-900 dark:hover:text-white">
                <ChevronLeft className="h-4 w-4" />
              </button>
              <div className="font-bold text-slate-900 dark:text-white">{visibleMonth.format('YYYY 年 M 月')}</div>
              <button type="button" onClick={nextMonth} className="rounded-md p-2 text-slate-500 hover:bg-white hover:text-slate-900 dark:hover:bg-slate-900 dark:hover:text-white">
                <ChevronRight className="h-4 w-4" />
              </button>
            </div>

            <div
              className="grid w-full gap-1.5 text-center text-xs font-bold text-slate-400"
              style={{ gridTemplateColumns: 'repeat(7, minmax(0, 1fr))' }}
            >
              {['日', '一', '二', '三', '四', '五', '六'].map((label) => (
                <div key={label} className="py-1">
                  {label}
                </div>
              ))}
            </div>

            <div
              className="mt-2 grid w-full gap-1"
              style={{ gridTemplateColumns: 'repeat(7, minmax(0, 1fr))' }}
            >
              {days.map((day) => {
                const key = day.format('YYYY-MM-DD')
                const completed = completedDates.has(key)
                const isCurrentMonth = day.isSame(visibleMonth, 'month')
                const isFuture = day.isAfter(dayjs(), 'day')
                const isToday = day.isSame(dayjs(), 'day')
                const missed = !completed && !isFuture && isCurrentMonth
                const canProtect = missed && selectedTask && (selectedTask.protectionCardCount ?? 0) > 0

                const colorClass = completed
                  ? 'border-emerald-200 bg-emerald-50 text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/50 dark:text-emerald-200'
                  : missed
                    ? 'border-amber-200 bg-amber-50 text-amber-800 dark:border-amber-900 dark:bg-amber-950/50 dark:text-amber-200'
                    : 'border-slate-200 bg-white text-slate-400 dark:border-slate-800 dark:bg-slate-950 dark:text-slate-500'

                return (
                  <div
                    key={key}
                    data-checkin-day="true"
                    className={`h-[54px] min-h-0 rounded-md border px-2 py-1.5 ${colorClass} ${!isCurrentMonth ? 'opacity-40' : ''}`}
                  >
                    <div className="flex items-center justify-between">
                      <span className={`text-sm font-bold ${isToday ? 'rounded-full bg-slate-900 px-1.5 py-0.5 text-white dark:bg-white dark:text-slate-900' : ''}`}>
                        {day.date()}
                      </span>
                      {completed && <CheckCircle2 className="h-3.5 w-3.5" />}
                    </div>
                    {(completed || missed) && (
                      <div className="truncate text-xs font-semibold leading-5">
                        {completed ? (completions.find((item) => item.taskDate === key)?.protectedCompletion ? '保护卡' : '已打卡') : '未打卡'}
                      </div>
                    )}
                    {canProtect && (
                      <button
                        type="button"
                        onClick={() => protectMissedDay(key)}
                        className="mt-0.5 rounded bg-sky-100 px-1.5 py-0.5 text-[10px] font-bold text-sky-700 hover:bg-sky-200"
                        title="使用断电保护卡补签这一天"
                      >
                        补签
                      </button>
                    )}
                  </div>
                )
              })}
            </div>

            <div className="mt-4 flex flex-wrap gap-3 text-xs font-semibold text-slate-500 dark:text-slate-400">
              <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2 py-1 text-emerald-700 ring-1 ring-emerald-200">
                <span className="h-3 w-3 rounded bg-emerald-300" />已打卡
              </span>
              <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2 py-1 text-amber-700 ring-1 ring-amber-200">
                <span className="h-3 w-3 rounded bg-amber-300" />未打卡
              </span>
              <span className="inline-flex items-center gap-1 rounded-full bg-white px-2 py-1 text-slate-500 ring-1 ring-slate-200">
                <span className="h-3 w-3 rounded bg-white ring-1 ring-slate-200" />未开始
              </span>
            </div>
          </div>
        </div>

        <aside
          className="flex min-h-0 min-w-0 flex-col overflow-hidden border-l border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-slate-950"
          style={{ height: '100%' }}
        >
          <h3 className="shrink-0 font-bold text-slate-900 dark:text-white">每日任务列表</h3>
          <div className="mt-4 min-h-0 flex-1 space-y-2 overflow-y-auto overscroll-contain pr-1">
            {tasks.map((task) => (
              <button
                key={task.id}
                type="button"
                onClick={() => selectTask(task)}
                className={`w-full rounded-lg border p-3 text-left transition ${
                  selectedTask?.id === task.id
                    ? 'border-primary-500 bg-primary-50 text-primary-900 dark:bg-primary-950/50 dark:text-primary-100'
                    : 'border-slate-200 bg-white text-slate-600 hover:border-primary-200 dark:border-slate-800 dark:bg-slate-900 dark:text-slate-300'
                }`}
              >
                <div className="font-semibold">{task.title}</div>
                <div className="mt-1 flex flex-wrap items-center gap-2 text-xs">
                  <span className="inline-flex items-center gap-1">
                    <Flame className="h-3.5 w-3.5" />
                    连续 {task.streakDays ?? 0} 天
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <ShieldCheck className="h-3.5 w-3.5" />
                    {task.protectionCardCount ?? 0} 张
                  </span>
                </div>
              </button>
            ))}

            {tasks.length === 0 && (
              <div className="rounded-lg border border-dashed border-slate-300 px-3 py-8 text-center text-sm text-slate-500 dark:border-slate-700">
                还没有每日任务。
              </div>
            )}
          </div>
        </aside>
      </div>
    </div>
  )
}

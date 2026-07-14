import { Bell, CheckCircle2, Circle, Pencil, Plus, RefreshCw, Save, Trash2, X } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { useDailyTasks } from '../../hooks/useDailyTasks'
import type { DailyTask } from '../../types/schedule'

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
    scanReminders,
    markAllRead,
  } = useDailyTasks()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editingTitle, setEditingTitle] = useState('')
  const [editingDescription, setEditingDescription] = useState('')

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
    await updateTask({
      ...task,
      title: editingTitle,
      description: editingDescription,
    })
    cancelEdit()
  }

  const toggleEnabled = async (task: DailyTask) => {
    await updateTask({
      ...task,
      enabled: !task.enabled,
    })
  }

  return (
    <div className="surface p-5">
      <div className="mb-4 flex items-start justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">每日任务</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">今日还有 {unfinishedCount} 项未完成</p>
        </div>
        <button
          type="button"
          onClick={scanReminders}
          className="btn-secondary px-3 py-2"
          title="立即扫描未完成任务并生成提醒"
        >
          <RefreshCw className="h-4 w-4" />
        </button>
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
            <div key={task.id} className={`rounded-lg border p-3 ${task.enabled ? 'border-slate-200 dark:border-slate-800' : 'border-slate-200 bg-slate-50 opacity-75 dark:border-slate-800 dark:bg-slate-950'}`}>
              <div className="flex items-start gap-3">
                <button
                  type="button"
                  onClick={() => toggleTask(task.id)}
                  className="mt-0.5 text-slate-400 transition hover:text-primary-600 disabled:cursor-not-allowed disabled:opacity-40"
                  title={task.completedToday ? '标记为未完成' : '标记为完成'}
                  disabled={!task.enabled || isEditing}
                >
                  {task.completedToday ? (
                    <CheckCircle2 className="h-5 w-5 text-primary-600" />
                  ) : (
                    <Circle className="h-5 w-5" />
                  )}
                </button>

                <div className="min-w-0 flex-1">
                  {isEditing ? (
                    <div className="space-y-2">
                      <input
                        required
                        value={editingTitle}
                        onChange={(event) => setEditingTitle(event.target.value)}
                        className="field w-full"
                      />
                      <input
                        value={editingDescription}
                        onChange={(event) => setEditingDescription(event.target.value)}
                        className="field w-full"
                      />
                    </div>
                  ) : (
                    <>
                      <div className="flex flex-wrap items-center gap-2">
                        <h3 className={`font-semibold ${task.completedToday ? 'text-slate-400 line-through' : 'text-slate-900 dark:text-white'}`}>
                          {task.title}
                        </h3>
                        {!task.enabled && (
                          <span className="rounded-full bg-slate-100 px-2 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">
                            已停用
                          </span>
                        )}
                      </div>
                      {task.description && (
                        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{task.description}</p>
                      )}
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
    </div>
  )
}

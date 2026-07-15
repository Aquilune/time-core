import dayjs from 'dayjs'
import {
  BrainCircuit,
  CalendarCheck,
  FileText,
  ListChecks,
  Loader2,
  Pencil,
  RefreshCw,
  Save,
  Sparkles,
  Trash2,
  X,
} from 'lucide-react'
import { useEffect, useState, type FormEvent } from 'react'
import { aiPlanApi } from '../../api/aiPlan'
import type { LearningPlan, LearningPlanItem } from '../../types/aiPlan'

interface AiLearningPlanPanelProps {
  onApplied: () => Promise<void> | void
}

function shortTime(value: string) {
  return value ? value.slice(0, 5) : ''
}

function planTimeLabel(plan: LearningPlan) {
  return plan.createdAt ? dayjs(plan.createdAt).format('MM-DD HH:mm') : '刚刚生成'
}

export default function AiLearningPlanPanel({ onApplied }: AiLearningPlanPanelProps) {
  const [file, setFile] = useState<File | null>(null)
  const [goal, setGoal] = useState('')
  const [startDate, setStartDate] = useState(dayjs().format('YYYY-MM-DD'))
  const [days, setDays] = useState(14)
  const [dailyMinutes, setDailyMinutes] = useState(90)
  const [difficulty, setDifficulty] = useState('beginner')
  const [plans, setPlans] = useState<LearningPlan[]>([])
  const [plan, setPlan] = useState<LearningPlan | null>(null)
  const [draftPlan, setDraftPlan] = useState<LearningPlan | null>(null)
  const [applyDailyTasks, setApplyDailyTasks] = useState(false)
  const [loading, setLoading] = useState(false)
  const [listLoading, setListLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [applying, setApplying] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadPlans = async () => {
    setListLoading(true)
    try {
      const nextPlans = await aiPlanApi.list()
      setPlans(nextPlans)
      if (!plan && nextPlans.length > 0) {
        setPlan(nextPlans[0])
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : '加载学习计划列表失败')
    } finally {
      setListLoading(false)
    }
  }

  useEffect(() => {
    void loadPlans()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const generate = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    if (!file) {
      setError('请先选择学习资料文件')
      return
    }

    setLoading(true)
    setError(null)
    try {
      const nextPlan = await aiPlanApi.generate({ file, goal, startDate, days, dailyMinutes, difficulty })
      setPlan(nextPlan)
      setDraftPlan(null)
      await loadPlans()
    } catch (err) {
      setError(err instanceof Error ? err.message : '生成学习计划失败')
    } finally {
      setLoading(false)
    }
  }

  const selectPlan = async (id: string) => {
    setError(null)
    setDraftPlan(null)
    try {
      setPlan(await aiPlanApi.getById(id))
    } catch (err) {
      setError(err instanceof Error ? err.message : '加载学习计划失败')
    }
  }

  const apply = async () => {
    if (!plan) return

    setApplying(true)
    setError(null)
    try {
      const nextPlan = await aiPlanApi.apply(plan.id, applyDailyTasks)
      setPlan(nextPlan)
      await loadPlans()
      await onApplied()
    } catch (err) {
      setError(err instanceof Error ? err.message : '应用学习计划失败')
    } finally {
      setApplying(false)
    }
  }

  const saveDraft = async () => {
    if (!draftPlan) return

    setSaving(true)
    setError(null)
    try {
      const nextPlan = await aiPlanApi.update(draftPlan.id, {
        title: draftPlan.title,
        summary: draftPlan.summary,
        goal: draftPlan.goal,
        startDate: draftPlan.startDate,
        days: draftPlan.days,
        dailyMinutes: draftPlan.dailyMinutes,
        difficulty: draftPlan.difficulty,
        items: draftPlan.items,
      })
      setPlan(nextPlan)
      setDraftPlan(null)
      await loadPlans()
      await onApplied()
    } catch (err) {
      setError(err instanceof Error ? err.message : '保存学习计划失败')
    } finally {
      setSaving(false)
    }
  }

  const deletePlan = async () => {
    if (!plan) return
    if (!window.confirm(`确定删除「${plan.title}」吗？对应由它生成的日程也会一起删除。`)) return

    setDeleting(true)
    setError(null)
    try {
      await aiPlanApi.delete(plan.id)
      setPlan(null)
      setDraftPlan(null)
      await loadPlans()
      await onApplied()
    } catch (err) {
      setError(err instanceof Error ? err.message : '删除学习计划失败')
    } finally {
      setDeleting(false)
    }
  }

  const updateDraftField = <K extends keyof LearningPlan>(key: K, value: LearningPlan[K]) => {
    setDraftPlan((current) => (current ? { ...current, [key]: value } : current))
  }

  const updateDraftItem = <K extends keyof LearningPlanItem>(index: number, key: K, value: LearningPlanItem[K]) => {
    setDraftPlan((current) => {
      if (!current) return current
      const items = [...current.items]
      items[index] = { ...items[index], [key]: value }
      return { ...current, items }
    })
  }

  const activePlan = draftPlan ?? plan
  const editing = Boolean(draftPlan)

  return (
    <section className="surface p-5">
      <div className="mb-4 flex items-start justify-between gap-3">
        <div>
          <div className="flex items-center gap-2 text-primary-700 dark:text-primary-300">
            <BrainCircuit className="h-5 w-5" />
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">AI 学习计划</h2>
          </div>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">上传资料生成计划，也可以管理历史生成记录和对应日程。</p>
        </div>
        <button type="button" className="btn-secondary px-3 py-2" onClick={loadPlans} title="刷新学习计划列表">
          {listLoading ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
        </button>
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/40 dark:text-rose-300">
          {error}
        </div>
      )}

      <form onSubmit={generate} className="space-y-4">
        <div>
          <div className="mb-2 text-sm font-semibold text-slate-700 dark:text-slate-200">学习资料文件 <span className="text-rose-500">*</span></div>
          <label className="flex cursor-pointer items-center gap-3 rounded-lg border border-dashed border-slate-300 bg-slate-50 px-3 py-4 text-sm text-slate-600 hover:border-primary-300 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-300">
            <FileText className="h-5 w-5 text-primary-600" />
            <span className="min-w-0 flex-1 truncate">{file ? file.name : '点击选择 PDF、Markdown、Word 或 TXT 文件'}</span>
            <input
              type="file"
              accept=".pdf,.md,.txt,.doc,.docx"
              className="hidden"
              onChange={(event) => setFile(event.target.files?.[0] ?? null)}
            />
          </label>
          <p className="mt-1 text-xs text-slate-400">AI 会根据这份资料提取主题并生成分天学习安排。</p>
        </div>

        <label className="block">
          <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">学习目标 <span className="text-slate-400">可选</span></span>
          <input
            className="field w-full"
            value={goal}
            onChange={(event) => setGoal(event.target.value)}
            placeholder="例如：两周内掌握 Spring Boot 基础，并能独立完成一个小项目"
          />
          <span className="mt-1 block text-xs text-slate-400">告诉 AI 你希望达到什么结果；不填时会按“掌握资料内容”生成。</span>
        </label>

        <div className="grid gap-3 sm:grid-cols-2">
          <label className="block">
            <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">开始日期</span>
            <input className="field w-full" type="date" value={startDate} onChange={(event) => setStartDate(event.target.value)} />
            <span className="mt-1 block text-xs text-slate-400">第一天学习任务从这一天开始。</span>
          </label>

          <label className="block">
            <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">学习难度</span>
            <select className="field w-full" value={difficulty} onChange={(event) => setDifficulty(event.target.value)}>
              <option value="beginner">入门：解释更细，节奏更慢</option>
              <option value="intermediate">进阶：理解和实践并重</option>
              <option value="advanced">冲刺：重点复盘和输出</option>
            </select>
            <span className="mt-1 block text-xs text-slate-400">影响 AI 拆分任务时的深度和节奏。</span>
          </label>

          <label className="block">
            <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">计划天数</span>
            <input className="field w-full" type="number" min={1} max={60} value={days} onChange={(event) => setDays(Number(event.target.value))} />
            <span className="mt-1 block text-xs text-slate-400">生成多少天的学习安排，范围 1-60 天。</span>
          </label>

          <label className="block">
            <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">每天学习时长</span>
            <input className="field w-full" type="number" min={20} max={360} value={dailyMinutes} onChange={(event) => setDailyMinutes(Number(event.target.value))} />
            <span className="mt-1 block text-xs text-slate-400">单位是分钟，范围 20-360。生成日程时会按这个时长安排。</span>
          </label>
        </div>

        <button type="submit" className="btn-primary w-full" disabled={loading}>
          {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Sparkles className="h-4 w-4" />}
          生成新的学习计划
        </button>
      </form>

      <div className="mt-5 rounded-lg border border-slate-200 p-3 dark:border-slate-800">
        <div className="mb-3 flex items-center gap-2 text-sm font-bold text-slate-700 dark:text-slate-200">
          <ListChecks className="h-4 w-4" />
          历史学习计划
        </div>
        <div className="max-h-40 space-y-2 overflow-y-auto pr-1">
          {plans.length === 0 && <p className="text-sm text-slate-500">还没有生成过学习计划。</p>}
          {plans.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => selectPlan(item.id)}
              className={`w-full rounded-lg px-3 py-2 text-left text-sm transition ${
                activePlan?.id === item.id
                  ? 'bg-primary-50 text-primary-800 dark:bg-primary-950/50 dark:text-primary-200'
                  : 'bg-slate-50 text-slate-600 hover:bg-slate-100 dark:bg-slate-950 dark:text-slate-300 dark:hover:bg-slate-900'
              }`}
            >
              <div className="flex items-center justify-between gap-2">
                <span className="min-w-0 truncate font-semibold">{item.title}</span>
                <span className="shrink-0 text-xs opacity-70">{planTimeLabel(item)}</span>
              </div>
              <div className="mt-1 text-xs opacity-70">{item.days} 天 · {item.status === 'APPLIED' ? '已应用' : '草稿'}</div>
            </button>
          ))}
        </div>
      </div>

      {activePlan && (
        <div className="mt-5 rounded-lg border border-slate-200 p-4 dark:border-slate-800">
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0 flex-1">
              {editing ? (
                <label className="block">
                  <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">计划标题</span>
                  <input className="field w-full font-bold" value={activePlan.title} onChange={(event) => updateDraftField('title', event.target.value)} />
                </label>
              ) : (
                <h3 className="font-bold text-slate-900 dark:text-white">{activePlan.title}</h3>
              )}
              <div className="mt-1 text-xs text-slate-400">{planTimeLabel(activePlan)} · {activePlan.sourceFilename}</div>
              {editing ? (
                <label className="mt-2 block">
                  <span className="mb-1 block text-sm font-semibold text-slate-700 dark:text-slate-200">计划摘要</span>
                  <textarea className="field min-h-24 w-full" value={activePlan.summary} onChange={(event) => updateDraftField('summary', event.target.value)} />
                </label>
              ) : (
                <p className="mt-1 text-sm leading-6 text-slate-500 dark:text-slate-400">{activePlan.summary}</p>
              )}
            </div>
            <span className="shrink-0 rounded-full bg-primary-50 px-2 py-1 text-xs font-bold text-primary-700 dark:bg-primary-950/50 dark:text-primary-300">
              {activePlan.items.length} 项
            </span>
          </div>

          <div className="mt-3 flex flex-wrap gap-2">
            {editing ? (
              <>
                <button type="button" className="btn-primary" onClick={saveDraft} disabled={saving}>
                  {saving ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
                  保存
                </button>
                <button type="button" className="btn-secondary" onClick={() => setDraftPlan(null)} disabled={saving}>
                  <X className="h-4 w-4" />
                  取消
                </button>
              </>
            ) : (
              <>
                <button type="button" className="btn-secondary" onClick={() => setDraftPlan(JSON.parse(JSON.stringify(activePlan)))}>
                  <Pencil className="h-4 w-4" />
                  编辑
                </button>
                <button type="button" className="btn-secondary text-rose-600" onClick={deletePlan} disabled={deleting}>
                  {deleting ? <Loader2 className="h-4 w-4 animate-spin" /> : <Trash2 className="h-4 w-4" />}
                  删除
                </button>
              </>
            )}
          </div>

          <div className="mt-4 max-h-80 space-y-2 overflow-y-auto pr-1">
            {activePlan.items.map((item, index) => (
              <div key={item.id} className="rounded-lg bg-slate-50 p-3 text-sm dark:bg-slate-950">
                <div className="flex items-center justify-between gap-2">
                  <span className="font-bold text-slate-900 dark:text-white">第 {item.dayIndex} 天</span>
                  <span className="text-xs text-slate-500">
                    {item.scheduleId ? `日程 #${item.scheduleId}` : '未应用'}
                  </span>
                </div>
                {editing ? (
                  <div className="mt-2 space-y-2">
                    <label className="block">
                      <span className="mb-1 block text-xs font-semibold text-slate-500">当天任务标题</span>
                      <input className="field w-full" value={item.title} onChange={(event) => updateDraftItem(index, 'title', event.target.value)} />
                    </label>
                    <div className="grid grid-cols-3 gap-2">
                      <label className="block">
                        <span className="mb-1 block text-xs font-semibold text-slate-500">日期</span>
                        <input className="field w-full" type="date" value={item.planDate} onChange={(event) => updateDraftItem(index, 'planDate', event.target.value)} />
                      </label>
                      <label className="block">
                        <span className="mb-1 block text-xs font-semibold text-slate-500">开始</span>
                        <input className="field w-full" type="time" value={shortTime(item.startTime)} onChange={(event) => updateDraftItem(index, 'startTime', event.target.value)} />
                      </label>
                      <label className="block">
                        <span className="mb-1 block text-xs font-semibold text-slate-500">结束</span>
                        <input className="field w-full" type="time" value={shortTime(item.endTime)} onChange={(event) => updateDraftItem(index, 'endTime', event.target.value)} />
                      </label>
                    </div>
                    <label className="block">
                      <span className="mb-1 block text-xs font-semibold text-slate-500">任务说明</span>
                      <textarea className="field min-h-20 w-full" value={item.description} onChange={(event) => updateDraftItem(index, 'description', event.target.value)} />
                    </label>
                  </div>
                ) : (
                  <>
                    <div className="mt-1 text-xs text-slate-500">{item.planDate} {shortTime(item.startTime)}-{shortTime(item.endTime)}</div>
                    <p className="mt-1 font-semibold text-primary-700 dark:text-primary-300">{item.title}</p>
                    <p className="mt-1 text-xs leading-5 text-slate-500 dark:text-slate-400">{item.description}</p>
                  </>
                )}
              </div>
            ))}
          </div>

          {!editing && (
            <>
              <label className="mt-4 flex items-start gap-2 text-sm font-semibold text-slate-600 dark:text-slate-300">
                <input className="mt-1" type="checkbox" checked={applyDailyTasks} onChange={(event) => setApplyDailyTasks(event.target.checked)} />
                <span>同时创建每日任务</span>
              </label>
              <button type="button" onClick={apply} className="btn-secondary mt-3 w-full" disabled={applying || activePlan.status === 'APPLIED'}>
                {applying ? <Loader2 className="h-4 w-4 animate-spin" /> : <CalendarCheck className="h-4 w-4" />}
                {activePlan.status === 'APPLIED' ? '已应用到日程' : '一键应用到日程'}
              </button>
            </>
          )}
        </div>
      )}
    </section>
  )
}

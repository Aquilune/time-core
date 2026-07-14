import {
  BadgeInfo,
  Building2,
  Cake,
  Edit3,
  Eye,
  GraduationCap,
  Mail,
  MapPin,
  Phone,
  Plus,
  Save,
  Sparkles,
  Target,
  Trash2,
  UserRound,
  X,
} from 'lucide-react'
import { useMemo, useState } from 'react'
import { useProfile } from '../hooks/useProfile'
import type { Profile, ProfileItem, ProfileItemType } from '../types/profile'

const itemTypeLabels: Record<ProfileItemType, string> = {
  skill: '技能',
  strength: '优势',
  goal: '目标',
  milestone: '成长记录',
  showcase: '展示作品',
  value: '价值观',
  affirmation: '自我肯定',
}

const editableTypes: ProfileItemType[] = ['goal', 'showcase', 'strength', 'skill', 'milestone', 'value', 'affirmation']

function itemsOf(profile: Profile, type: ProfileItemType) {
  return profile.items
    .filter((item) => item.type === type && item.visible)
    .sort((a, b) => a.sortOrder - b.sortOrder)
}

export default function ProfilePage() {
  const { profile, loading, saving, error, save } = useProfile()
  const [editing, setEditing] = useState(false)
  const [draft, setDraft] = useState<Profile | null>(null)

  const current = draft ?? profile
  const stats = useMemo(() => {
    if (!current) return { goals: 0, showcases: 0, strengths: 0 }
    return {
      goals: itemsOf(current, 'goal').length,
      showcases: itemsOf(current, 'showcase').length,
      strengths: itemsOf(current, 'strength').length,
    }
  }, [current])

  if (loading || !current) {
    return <div className="surface p-8 text-slate-500">正在加载个人主页...</div>
  }

  const startEdit = () => {
    setDraft(JSON.parse(JSON.stringify(profile)))
    setEditing(true)
  }

  const cancelEdit = () => {
    setDraft(null)
    setEditing(false)
  }

  const saveProfile = async () => {
    if (!draft) return
    await save({
      ...draft,
      items: draft.items.map((item, index) => ({ ...item, sortOrder: item.sortOrder ?? index })),
    })
    setDraft(null)
    setEditing(false)
  }

  const updateField = (key: keyof Profile, value: string) => {
    if (!draft) return
    setDraft({ ...draft, [key]: value })
  }

  const updateItem = (index: number, key: keyof ProfileItem, value: string | boolean | number | ProfileItemType) => {
    if (!draft) return
    const nextItems = [...draft.items]
    nextItems[index] = { ...nextItems[index], [key]: value }
    setDraft({ ...draft, items: nextItems })
  }

  const addItem = (type: ProfileItemType) => {
    if (!draft) return
    setDraft({
      ...draft,
      items: [
        ...draft.items,
        {
          type,
          title: '',
          description: '',
          tag: itemTypeLabels[type],
          sortOrder: draft.items.length + 1,
          visible: true,
        },
      ],
    })
  }

  const removeItem = (index: number) => {
    if (!draft) return
    setDraft({ ...draft, items: draft.items.filter((_, itemIndex) => itemIndex !== index) })
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-primary-700 dark:text-primary-300">Personal Homepage</p>
          <h1 className="mt-1 text-2xl font-bold text-slate-950 dark:text-white">个人主页</h1>
        </div>
        <div className="flex gap-2">
          {editing ? (
            <>
              <button type="button" onClick={cancelEdit} className="btn-secondary">
                <X className="h-4 w-4" />
                取消
              </button>
              <button type="button" onClick={saveProfile} className="btn-primary" disabled={saving}>
                <Save className="h-4 w-4" />
                保存
              </button>
            </>
          ) : (
            <button type="button" onClick={startEdit} className="btn-primary">
              <Edit3 className="h-4 w-4" />
              编辑主页
            </button>
          )}
        </div>
      </div>

      {error && <div className="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">{error}</div>}

      <section className="surface overflow-hidden">
        <div className="grid gap-0 lg:grid-cols-[1.05fr_0.95fr]">
          <div className="p-8">
            {editing ? (
              <div className="grid gap-4 md:grid-cols-2">
                <input className="field" value={current.displayName} onChange={(event) => updateField('displayName', event.target.value)} placeholder="姓名" />
                <input className="field" value={current.headline} onChange={(event) => updateField('headline', event.target.value)} placeholder="一句话介绍" />
                <input className="field" value={current.role} onChange={(event) => updateField('role', event.target.value)} placeholder="身份/角色" />
                <input className="field" value={current.location} onChange={(event) => updateField('location', event.target.value)} placeholder="所在地" />
                <input className="field" value={current.gender ?? ''} onChange={(event) => updateField('gender', event.target.value)} placeholder="性别" />
                <input className="field" value={current.age ?? ''} onChange={(event) => updateField('age', event.target.value)} placeholder="年龄/阶段，例如：21 岁、年轻" />
                <input className="field" value={current.phone ?? ''} onChange={(event) => updateField('phone', event.target.value)} placeholder="电话" />
                <input className="field" value={current.email ?? ''} onChange={(event) => updateField('email', event.target.value)} placeholder="邮箱" />
                <input className="field" value={current.organization ?? ''} onChange={(event) => updateField('organization', event.target.value)} placeholder="学校或公司" />
                <input className="field" value={current.degree ?? ''} onChange={(event) => updateField('degree', event.target.value)} placeholder="学历" />
                <input className="field md:col-span-2" value={current.education} onChange={(event) => updateField('education', event.target.value)} placeholder="教育/学习背景补充" />
                <textarea className="field min-h-28 md:col-span-2" value={current.bio} onChange={(event) => updateField('bio', event.target.value)} placeholder="自我介绍" />
              </div>
            ) : (
              <>
                <h2 className="text-4xl font-bold text-slate-950 dark:text-white">{current.displayName}</h2>
                <p className="mt-3 text-xl font-semibold text-primary-700 dark:text-primary-300">{current.headline}</p>
                <p className="mt-5 max-w-3xl leading-7 text-slate-600 dark:text-slate-300">{current.bio}</p>
                <div className="mt-6 grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                  <InfoCard icon={UserRound} label="当前身份" value={current.role} />
                  <InfoCard icon={BadgeInfo} label="性别" value={current.gender} />
                  <InfoCard icon={Cake} label="年龄" value={current.age} />
                  <InfoCard icon={Phone} label="电话" value={current.phone} />
                  <InfoCard icon={Mail} label="邮箱" value={current.email} />
                  <InfoCard icon={Building2} label="学校/公司" value={current.organization} />
                  <InfoCard icon={GraduationCap} label="学历" value={current.degree} />
                  <InfoCard icon={MapPin} label="所在地" value={current.location} />
                  <InfoCard icon={Eye} label="学习背景" value={current.education} />
                </div>
              </>
            )}
          </div>
          <div className="bg-slate-900 p-8 text-white">
            <div className="flex h-full min-h-80 flex-col justify-between rounded-lg border border-white/10 bg-white/5 p-6">
              <Sparkles className="h-8 w-8 text-primary-300" />
              <div className="space-y-5">
                <TextBlock editing={editing} title="我想成为" value={current.vision} onChange={(value) => updateField('vision', value)} />
                <TextBlock editing={editing} title="当前重点" value={current.currentFocus} onChange={(value) => updateField('currentFocus', value)} />
                <TextBlock editing={editing} title="长期目标" value={current.longTermGoal} onChange={(value) => updateField('longTermGoal', value)} />
              </div>
              <div className="grid grid-cols-3 gap-3 pt-5 text-center">
                <Stat value={stats.goals} label="目标" />
                <Stat value={stats.showcases} label="展示" />
                <Stat value={stats.strengths} label="优势" />
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="surface p-6">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary-50 text-primary-700 dark:bg-primary-950 dark:text-primary-300">
            <Target className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">目标规划与自信锚点</h2>
            <p className="text-sm text-slate-500">把未来拆成可描述、可展示、可继续推进的证据。</p>
          </div>
        </div>
        {editing ? (
          <textarea className="field mt-5 min-h-24 w-full" value={current.confidenceNote} onChange={(event) => updateField('confidenceNote', event.target.value)} />
        ) : (
          <p className="mt-5 rounded-lg bg-primary-50 p-4 leading-7 text-primary-900 dark:bg-primary-950/40 dark:text-primary-100">{current.confidenceNote}</p>
        )}
      </section>

      {editing ? (
        <EditItems profile={current} addItem={addItem} updateItem={updateItem} removeItem={removeItem} />
      ) : (
        <DisplayItems profile={current} />
      )}
    </div>
  )
}

function InfoCard({ icon: Icon, label, value }: { icon: typeof Eye; label: string; value?: string }) {
  return (
    <div className="rounded-lg bg-slate-50 p-4 dark:bg-slate-800">
      <Icon className="h-5 w-5 text-primary-600" />
      <p className="mt-3 text-xs font-semibold text-slate-400">{label}</p>
      <p className="mt-1 break-words text-sm font-bold text-slate-900 dark:text-white">{value || '待补充'}</p>
    </div>
  )
}

function TextBlock({ editing, title, value, onChange }: { editing: boolean; title: string; value: string; onChange: (value: string) => void }) {
  return (
    <div>
      <p className="text-sm text-slate-300">{title}</p>
      {editing ? (
        <textarea className="field mt-2 min-h-20 w-full border-white/20 bg-slate-950 text-white" value={value} onChange={(event) => onChange(event.target.value)} />
      ) : (
        <p className="mt-2 text-lg font-bold leading-7">{value}</p>
      )}
    </div>
  )
}

function Stat({ value, label }: { value: number; label: string }) {
  return (
    <div>
      <p className="text-2xl font-bold">{value}</p>
      <p className="text-xs text-slate-400">{label}</p>
    </div>
  )
}

function DisplayItems({ profile }: { profile: Profile }) {
  return (
    <div className="grid gap-6 lg:grid-cols-2">
      {editableTypes.map((type) => (
        <section key={type} className="surface p-6">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">{itemTypeLabels[type]}</h2>
          <div className="mt-5 space-y-3">
            {itemsOf(profile, type).map((item) => (
              <div key={`${item.type}-${item.title}`} className="rounded-lg border border-slate-200 p-4 dark:border-slate-800">
                <div className="flex items-center gap-2">
                  {item.tag && <span className="rounded-full bg-slate-100 px-2 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">{item.tag}</span>}
                  <h3 className="font-semibold text-slate-900 dark:text-white">{item.title}</h3>
                </div>
                {item.description && <p className="mt-2 text-sm leading-6 text-slate-500 dark:text-slate-400">{item.description}</p>}
              </div>
            ))}
          </div>
        </section>
      ))}
    </div>
  )
}

function EditItems({
  profile,
  addItem,
  updateItem,
  removeItem,
}: {
  profile: Profile
  addItem: (type: ProfileItemType) => void
  updateItem: (index: number, key: keyof ProfileItem, value: string | boolean | number | ProfileItemType) => void
  removeItem: (index: number) => void
}) {
  return (
    <section className="surface p-6">
      <h2 className="text-lg font-bold text-slate-900 dark:text-white">编辑展示内容</h2>
      <div className="mt-4 flex flex-wrap gap-2">
        {editableTypes.map((type) => (
          <button key={type} type="button" onClick={() => addItem(type)} className="btn-secondary px-3 py-2">
            <Plus className="h-4 w-4" />
            {itemTypeLabels[type]}
          </button>
        ))}
      </div>
      <div className="mt-5 space-y-4">
        {profile.items.map((item, index) => (
          <div key={index} className="grid gap-3 rounded-lg border border-slate-200 p-4 dark:border-slate-800 md:grid-cols-[160px_1fr_1fr_90px_44px]">
            <select className="field" value={item.type} onChange={(event) => updateItem(index, 'type', event.target.value as ProfileItemType)}>
              {editableTypes.map((type) => (
                <option key={type} value={type}>{itemTypeLabels[type]}</option>
              ))}
            </select>
            <input className="field" value={item.title} onChange={(event) => updateItem(index, 'title', event.target.value)} placeholder="标题" />
            <input className="field" value={item.description} onChange={(event) => updateItem(index, 'description', event.target.value)} placeholder="说明" />
            <input className="field" value={item.tag} onChange={(event) => updateItem(index, 'tag', event.target.value)} placeholder="标签" />
            <button type="button" onClick={() => removeItem(index)} className="rounded-lg p-2 text-slate-400 hover:bg-rose-50 hover:text-rose-600">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        ))}
      </div>
    </section>
  )
}

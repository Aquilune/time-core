import dayjs from 'dayjs'
import { useMemo, useState } from 'react'
import ScheduleCalendar from '../components/schedule/ScheduleCalendar'
import DailyTaskPanel from '../components/schedule/DailyTaskPanel'
import ScheduleDetailModal from '../components/schedule/ScheduleDetailModal'
import ScheduleFormModal from '../components/schedule/ScheduleFormModal'
import ScheduleHeader from '../components/schedule/ScheduleHeader'
import ScheduleList from '../components/schedule/ScheduleList'
import { useSchedule } from '../hooks/useSchedule'
import type { ScheduleDraft, ScheduleItem } from '../types/schedule'

function toDraft(item: ScheduleItem): ScheduleDraft {
  return {
    title: item.title,
    description: item.description,
    location: item.location,
    category: item.category,
    priority: item.priority,
    date: dayjs(item.start).format('YYYY-MM-DD'),
    startTime: dayjs(item.start).format('HH:mm'),
    endTime: dayjs(item.end).format('HH:mm'),
  }
}

export default function SchedulePage() {
  const [formOpen, setFormOpen] = useState(false)
  const [editingItem, setEditingItem] = useState<ScheduleItem | null>(null)
  const [selectedItem, setSelectedItem] = useState<ScheduleItem | null>(null)
  const {
    filteredItems,
    todayItems,
    activeCategory,
    loading,
    error,
    setActiveCategory,
    createSchedule,
    updateSchedule,
    deleteSchedule,
    toggleComplete,
    reload,
  } = useSchedule()

  const sortedFilteredItems = useMemo(
    () => [...filteredItems].sort((a, b) => a.start.getTime() - b.start.getTime()),
    [filteredItems],
  )

  const openCreate = () => {
    setEditingItem(null)
    setFormOpen(true)
  }

  const openEdit = (item: ScheduleItem) => {
    setSelectedItem(null)
    setEditingItem(item)
    setFormOpen(true)
  }

  const handleSubmit = async (draft: ScheduleDraft) => {
    if (editingItem) {
      await updateSchedule(editingItem.id, draft)
      setEditingItem(null)
      return
    }

    await createSchedule(draft)
  }

  const handleDelete = async (item: ScheduleItem) => {
    const confirmed = window.confirm(`确定删除「${item.title}」吗？`)
    if (!confirmed) return

    await deleteSchedule(item.id)
    setSelectedItem(null)
    if (editingItem?.id === item.id) {
      setEditingItem(null)
      setFormOpen(false)
    }
  }

  const handleToggleComplete = async (item: ScheduleItem) => {
    const updated = await toggleComplete(item.id)
    if (selectedItem?.id === item.id && updated) {
      setSelectedItem(updated)
    }
  }

  return (
    <>
      <ScheduleHeader activeCategory={activeCategory} onCategoryChange={setActiveCategory} onCreate={openCreate} />

      {error && (
        <div className="mb-6 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:border-rose-900 dark:bg-rose-950/40 dark:text-rose-300">
          {error}
        </div>
      )}

      {loading && (
        <div className="mb-6 rounded-lg border border-slate-200 bg-white px-4 py-3 text-sm text-slate-500 dark:border-slate-800 dark:bg-slate-900">
          正在加载日程...
        </div>
      )}

      <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_420px]">
        <ScheduleCalendar items={sortedFilteredItems} onSelectItem={setSelectedItem} />
        <div className="space-y-6">
          <ScheduleList
            title="今日日程"
            emptyText="今天暂时没有日程。"
            items={todayItems}
            onToggleComplete={toggleComplete}
            onOpenDetail={setSelectedItem}
          />
          <ScheduleList
            title="全部日程"
            emptyText="当前分类下还没有日程。"
            items={sortedFilteredItems}
            onToggleComplete={toggleComplete}
            onOpenDetail={setSelectedItem}
          />
          <DailyTaskPanel />
        </div>
      </div>

      <ScheduleDetailModal
        item={selectedItem}
        onClose={() => setSelectedItem(null)}
        onEdit={openEdit}
        onDelete={handleDelete}
        onToggleComplete={handleToggleComplete}
      />

      <ScheduleFormModal
        open={formOpen}
        mode={editingItem ? 'edit' : 'create'}
        initialValue={editingItem ? toDraft(editingItem) : null}
        onClose={() => {
          setFormOpen(false)
          setEditingItem(null)
        }}
        onSubmit={handleSubmit}
      />
    </>
  )
}

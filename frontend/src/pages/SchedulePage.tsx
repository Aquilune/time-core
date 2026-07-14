import { useState } from 'react'
import ScheduleCalendar from '../components/schedule/ScheduleCalendar'
import DailyTaskPanel from '../components/schedule/DailyTaskPanel'
import ScheduleFormModal from '../components/schedule/ScheduleFormModal'
import ScheduleHeader from '../components/schedule/ScheduleHeader'
import ScheduleList from '../components/schedule/ScheduleList'
import { useSchedule } from '../hooks/useSchedule'

export default function SchedulePage() {
  const [modalOpen, setModalOpen] = useState(false)
  const {
    filteredItems,
    todayItems,
    activeCategory,
    setActiveCategory,
    createSchedule,
    toggleComplete,
  } = useSchedule()

  return (
    <>
      <ScheduleHeader
        activeCategory={activeCategory}
        onCategoryChange={setActiveCategory}
        onCreate={() => setModalOpen(true)}
      />

      <div className="grid gap-6 xl:grid-cols-[1fr_390px]">
        <ScheduleCalendar items={filteredItems} />
        <div className="space-y-6">
          <ScheduleList items={todayItems} onToggleComplete={toggleComplete} />
          <DailyTaskPanel />
        </div>
      </div>

      <ScheduleFormModal open={modalOpen} onClose={() => setModalOpen(false)} onSubmit={createSchedule} />
    </>
  )
}

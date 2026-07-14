import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import { useState } from 'react'
import { Calendar as BigCalendar, dayjsLocalizer, type EventProps, type View } from 'react-big-calendar'
import type { ScheduleItem } from '../../types/schedule'

dayjs.locale('zh-cn')

const localizer = dayjsLocalizer(dayjs)

const categoryColors = {
  study: '#0891b2',
  work: '#4f46e5',
  life: '#16a34a',
  community: '#db2777',
}

function ScheduleEvent({ event }: EventProps<ScheduleItem>) {
  return (
    <div className="min-w-0 leading-tight">
      <div className="truncate text-[11px] font-bold">{event.title}</div>
      <div className="truncate text-[10px] opacity-90">
        {dayjs(event.start).format('HH:mm')} - {dayjs(event.end).format('HH:mm')}
      </div>
    </div>
  )
}

interface ScheduleCalendarProps {
  items: ScheduleItem[]
  onSelectItem: (item: ScheduleItem) => void
}

export default function ScheduleCalendar({ items, onSelectItem }: ScheduleCalendarProps) {
  const [view, setView] = useState<View>('week')
  const calendarHeight = view === 'week' || view === 'day' ? 'h-[1500px]' : 'h-[700px]'

  return (
    <div className="surface p-5">
      <div className="mb-4 flex items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">日历视图</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            点击日程查看详情。同一时段较多时，可切换到“列表”视图查看。
          </p>
        </div>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-bold text-slate-500 dark:bg-slate-800">
          {items.length} 项
        </span>
      </div>

      <div className={`schedule-calendar ${calendarHeight}`}>
        <BigCalendar
          localizer={localizer}
          events={items}
          startAccessor="start"
          endAccessor="end"
          titleAccessor="title"
          defaultView="week"
          view={view}
          onView={setView}
          views={['month', 'week', 'day', 'agenda']}
          culture="zh-cn"
          popup
          showMultiDayTimes
          step={30}
          timeslots={2}
          dayLayoutAlgorithm="no-overlap"
          onSelectEvent={onSelectItem}
          messages={{
            today: '今天',
            previous: '上一页',
            next: '下一页',
            month: '月',
            week: '周',
            day: '日',
            agenda: '列表',
            date: '日期',
            time: '时间',
            event: '日程',
            noEventsInRange: '这个时间段暂无日程',
            showMore: (total) => `还有 ${total} 项`,
          }}
          components={{ event: ScheduleEvent }}
          eventPropGetter={(event) => ({
            style: {
              backgroundColor: categoryColors[event.category],
              borderColor: categoryColors[event.category],
              borderRadius: 6,
              padding: '2px 6px',
            },
          })}
        />
      </div>
    </div>
  )
}

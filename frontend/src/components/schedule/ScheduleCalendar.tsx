import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import { Calendar as BigCalendar, dayjsLocalizer, type EventProps } from 'react-big-calendar'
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
    <div className="truncate">
      <span className="font-semibold">{event.title}</span>
    </div>
  )
}

interface ScheduleCalendarProps {
  items: ScheduleItem[]
}

export default function ScheduleCalendar({ items }: ScheduleCalendarProps) {
  return (
    <div className="surface min-h-[650px] p-5">
      <BigCalendar
        localizer={localizer}
        events={items}
        startAccessor="start"
        endAccessor="end"
        titleAccessor="title"
        defaultView="week"
        views={['month', 'week', 'day', 'agenda']}
        culture="zh-cn"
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
        }}
        components={{ event: ScheduleEvent }}
        eventPropGetter={(event) => ({
          style: {
            backgroundColor: categoryColors[event.category],
            borderColor: categoryColors[event.category],
          },
        })}
      />
    </div>
  )
}

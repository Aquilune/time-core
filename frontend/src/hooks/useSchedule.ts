import dayjs from 'dayjs'
import { useMemo, useState } from 'react'
import type { ScheduleCategory, ScheduleDraft, ScheduleItem } from '../types/schedule'

const defaultSchedules: ScheduleItem[] = [
  {
    id: '1',
    title: '复习 React 路由设计',
    description: '整理页面入口、懒加载和布局组件的实现方式。',
    location: '书房',
    category: 'study',
    priority: 'high',
    start: dayjs().hour(9).minute(0).second(0).toDate(),
    end: dayjs().hour(10).minute(30).second(0).toDate(),
    completed: false,
  },
  {
    id: '2',
    title: '个人主页内容梳理',
    description: '补充技能、项目经历和近期目标。',
    location: '线上文档',
    category: 'work',
    priority: 'medium',
    start: dayjs().hour(14).minute(0).second(0).toDate(),
    end: dayjs().hour(15).minute(0).second(0).toDate(),
    completed: false,
  },
  {
    id: '3',
    title: '社区分享：时间块方法',
    description: '发布一篇关于学习计划拆分的分享。',
    location: '社区',
    category: 'community',
    priority: 'low',
    start: dayjs().add(1, 'day').hour(19).minute(30).second(0).toDate(),
    end: dayjs().add(1, 'day').hour(20).minute(30).second(0).toDate(),
    completed: true,
  },
]

export function useSchedule() {
  const [items, setItems] = useState<ScheduleItem[]>(defaultSchedules)
  const [activeCategory, setActiveCategory] = useState<ScheduleCategory | 'all'>('all')

  const filteredItems = useMemo(() => {
    return items.filter((item) => activeCategory === 'all' || item.category === activeCategory)
  }, [activeCategory, items])

  const todayItems = useMemo(() => {
    return filteredItems
      .filter((item) => dayjs(item.start).isSame(dayjs(), 'day'))
      .sort((a, b) => a.start.getTime() - b.start.getTime())
  }, [filteredItems])

  const createSchedule = (draft: ScheduleDraft) => {
    const start = dayjs(`${draft.date} ${draft.startTime}`).toDate()
    const end = dayjs(`${draft.date} ${draft.endTime}`).toDate()
    const nextItem: ScheduleItem = {
      id: crypto.randomUUID(),
      title: draft.title,
      description: draft.description,
      location: draft.location,
      category: draft.category,
      priority: draft.priority,
      start,
      end,
      completed: false,
    }

    setItems((current) => [nextItem, ...current])
  }

  const toggleComplete = (id: string) => {
    setItems((current) =>
      current.map((item) => (item.id === id ? { ...item, completed: !item.completed } : item)),
    )
  }

  return {
    items,
    filteredItems,
    todayItems,
    activeCategory,
    setActiveCategory,
    createSchedule,
    toggleComplete,
  }
}

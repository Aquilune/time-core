import dayjs from 'dayjs'

export function formatTimeRange(start: Date, end: Date) {
  return `${dayjs(start).format('HH:mm')} - ${dayjs(end).format('HH:mm')}`
}

export function formatDateLabel(date: Date) {
  return dayjs(date).format('M月D日 ddd')
}

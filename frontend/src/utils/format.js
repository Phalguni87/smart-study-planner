export const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

export function prettyDay(day) {
  return day.charAt(0) + day.slice(1).toLowerCase();
}

export function priorityClass(priority) {
  return {
    HIGH: 'bg-red-100 text-red-700 dark:bg-red-950 dark:text-red-200',
    MEDIUM: 'bg-amber-100 text-amber-700 dark:bg-amber-950 dark:text-amber-200',
    LOW: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-200'
  }[priority];
}

export function percent(value) {
  return `${Math.round(value)}%`;
}

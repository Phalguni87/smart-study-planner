import { useEffect, useState } from 'react';
import { AlertTriangle, CalendarCheck, CheckSquare, GraduationCap, Target } from 'lucide-react';
import api from '../api/client';
import Spinner from '../components/Spinner';
import StatCard from '../components/StatCard';
import ProgressBar from '../components/ProgressBar';
import { percent, priorityClass } from '../utils/format';

export default function Dashboard() {
  const [data, setData] = useState(null);

  useEffect(() => {
    api.get('/dashboard').then(({ data }) => setData(data));
  }, []);

  if (!data) return <Spinner label="Preparing your dashboard" />;

  return (
    <div>
      <section className="mb-6 rounded-lg bg-blue-600 p-6 text-white">
        <p className="text-sm font-medium text-blue-100">Study command center</p>
        <h1 className="mt-2 text-2xl font-bold sm:text-3xl">Your next exam is in {data.daysUntilExam} days</h1>
        <p className="mt-2 max-w-2xl text-blue-100">Keep assignments, attendance, and goals moving together so your week stays readable.</p>
      </section>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard icon={CheckSquare} label="Pending assignments" value={data.pendingAssignments} tone="orange" />
        <StatCard icon={CalendarCheck} label="Classes today" value={data.todayClasses} tone="blue" />
        <StatCard icon={GraduationCap} label="Average attendance" value={percent(data.averageAttendance)} tone="green" />
        <StatCard icon={Target} label="Active goals" value={data.activeGoals} tone="purple" />
      </div>

      <div className="mt-6 grid gap-6 xl:grid-cols-3">
        <section className="card xl:col-span-2">
          <h2 className="font-bold text-slate-950 dark:text-white">Upcoming tasks</h2>
          <div className="mt-4 space-y-3">
            {data.upcomingAssignments.map((item) => (
              <div key={item.id} className="flex flex-col gap-3 rounded-lg border border-slate-100 p-4 dark:border-slate-800 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <p className="font-semibold">{item.title}</p>
                  <p className="text-sm text-slate-500 dark:text-slate-400">{item.subject.name} · Due {item.dueDate}</p>
                </div>
                <span className={`badge ${priorityClass(item.priority)}`}>{item.priority}</span>
              </div>
            ))}
          </div>
        </section>
        <section className="card">
          <h2 className="font-bold text-slate-950 dark:text-white">Attendance overview</h2>
          <div className="mt-4 space-y-4">
            {data.attendance.map((item) => (
              <div key={item.id}>
                <div className="mb-2 flex items-center justify-between text-sm">
                  <span>{item.subject.name}</span>
                  <span className={item.lowAttendance ? 'text-red-600' : 'text-slate-500 dark:text-slate-400'}>{percent(item.percentage)}</span>
                </div>
                <ProgressBar value={item.percentage} danger={item.lowAttendance} />
                {item.lowAttendance && <p className="mt-1 flex items-center gap-1 text-xs text-red-600"><AlertTriangle size={13} /> Below 75%</p>}
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}

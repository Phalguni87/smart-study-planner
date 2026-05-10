import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus, Trash2 } from 'lucide-react';
import api from '../api/client';
import PageHeader from '../components/PageHeader';
import ProgressBar from '../components/ProgressBar';
import Spinner from '../components/Spinner';
import EmptyState from '../components/EmptyState';

const blank = { title: '', type: 'DAILY', targetHours: 1, completedHours: 0, targetDate: '', completed: false };

export default function Goals() {
  const [items, setItems] = useState(null);
  const [form, setForm] = useState(blank);

  const load = async () => {
    const { data } = await api.get('/goals');
    setItems(data);
  };
  useEffect(() => { load(); }, []);

  const add = async (event) => {
    event.preventDefault();
    await api.post('/goals', { ...form, targetHours: Number(form.targetHours), completedHours: Number(form.completedHours) });
    toast.success('Goal added');
    setForm(blank);
    load();
  };

  const remove = async (id) => {
    await api.delete(`/goals/${id}`);
    toast.success('Goal deleted');
    load();
  };

  const updateProgress = async (goal, completedHours) => {
    await api.put(`/goals/${goal.id}`, {
      title: goal.title,
      type: goal.type,
      targetHours: Number(goal.targetHours),
      completedHours: Number(completedHours),
      targetDate: goal.targetDate,
      completed: Number(completedHours) >= Number(goal.targetHours)
    });
    load();
  };

  if (!items) return <Spinner label="Loading goals" />;

  return (
    <div>
      <PageHeader title="Study goals" description="Set daily or weekly targets and track completion." />
      <form onSubmit={add} className="card mb-6 grid gap-3 lg:grid-cols-6">
        <input className="input lg:col-span-2" placeholder="Goal title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
        <select className="input" value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}><option>DAILY</option><option>WEEKLY</option></select>
        <input className="input" type="number" min="0.25" step="0.25" value={form.targetHours} onChange={(e) => setForm({ ...form, targetHours: e.target.value })} />
        <input className="input" type="date" value={form.targetDate} onChange={(e) => setForm({ ...form, targetDate: e.target.value })} required />
        <button className="btn-primary"><Plus size={18} /> Add</button>
      </form>
      <div className="grid gap-4 md:grid-cols-2">
        {items.map((goal) => (
          <section key={goal.id} className="card">
            <div className="flex items-start justify-between gap-3">
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <h2 className="font-bold">{goal.title}</h2>
                  <span className="badge bg-sky-100 text-sky-700 dark:bg-sky-950 dark:text-sky-200">{goal.type}</span>
                </div>
                <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">Target {goal.targetHours}h by {goal.targetDate}</p>
              </div>
              <button onClick={() => remove(goal.id)} className="text-slate-400 hover:text-red-600" aria-label="Delete goal"><Trash2 size={17} /></button>
            </div>
            <div className="mt-5 flex items-center gap-3">
              <input className="input max-w-28" type="number" min="0" step="0.25" defaultValue={goal.completedHours} onBlur={(e) => updateProgress(goal, e.target.value)} />
              <span className="text-sm text-slate-500">hours done</span>
            </div>
            <div className="mt-4"><ProgressBar value={goal.progress} /></div>
            <p className="mt-2 text-sm font-semibold text-slate-600 dark:text-slate-300">{Math.round(goal.progress)}% complete</p>
          </section>
        ))}
      </div>
      {!items.length && <EmptyState title="No goals yet" text="Add a daily or weekly target to track progress." />}
    </div>
  );
}

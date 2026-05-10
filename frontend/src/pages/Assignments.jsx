import { useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import { Check, Plus, Trash2 } from 'lucide-react';
import api from '../api/client';
import PageHeader from '../components/PageHeader';
import Spinner from '../components/Spinner';
import EmptyState from '../components/EmptyState';
import { priorityClass } from '../utils/format';

const blank = { title: '', description: '', dueDate: '', priority: 'MEDIUM', subjectId: '' };

export default function Assignments() {
  const [items, setItems] = useState(null);
  const [subjects, setSubjects] = useState([]);
  const [filter, setFilter] = useState('ALL');
  const [form, setForm] = useState(blank);

  const load = async () => {
    const [assignmentsRes, subjectsRes] = await Promise.all([api.get('/assignments'), api.get('/subjects')]);
    setItems(assignmentsRes.data);
    setSubjects(subjectsRes.data);
    if (!form.subjectId && subjectsRes.data[0]) setForm((value) => ({ ...value, subjectId: subjectsRes.data[0].id }));
  };
  useEffect(() => { load(); }, []);

  const filtered = useMemo(() => (items || []).filter((item) => filter === 'ALL' || (filter === 'DONE' ? item.completed : !item.completed)), [items, filter]);

  const add = async (event) => {
    event.preventDefault();
    await api.post('/assignments', { ...form, subjectId: Number(form.subjectId), completed: false });
    toast.success('Assignment added');
    setForm(blank);
    load();
  };

  const toggle = async (id) => {
    await api.patch(`/assignments/${id}/toggle`);
    load();
  };

  const remove = async (id) => {
    await api.delete(`/assignments/${id}`);
    toast.success('Assignment deleted');
    load();
  };

  if (!items) return <Spinner label="Loading assignments" />;

  return (
    <div>
      <PageHeader title="Assignment tracker" description="Prioritize due dates and check off completed work." action={<select className="input w-40" value={filter} onChange={(e) => setFilter(e.target.value)}><option value="ALL">All</option><option value="OPEN">Open</option><option value="DONE">Completed</option></select>} />
      <form onSubmit={add} className="card mb-6 grid gap-3 lg:grid-cols-6">
        <input className="input lg:col-span-2" placeholder="Assignment title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
        <input className="input" type="date" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} required />
        <select className="input" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select>
        <select className="input" value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })}>{subjects.map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}</select>
        <button className="btn-primary"><Plus size={18} /> Add</button>
      </form>
      <div className="space-y-3">
        {filtered.map((item) => (
          <section key={item.id} className="card flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h2 className={`font-bold ${item.completed ? 'line-through text-slate-400' : ''}`}>{item.title}</h2>
                <span className={`badge ${priorityClass(item.priority)}`}>{item.priority}</span>
              </div>
              <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{item.subject.name} · Due {item.dueDate}</p>
            </div>
            <div className="flex gap-2">
              <button className="btn-muted px-3" onClick={() => toggle(item.id)}><Check size={17} /></button>
              <button className="btn-muted px-3" onClick={() => remove(item.id)}><Trash2 size={17} /></button>
            </div>
          </section>
        ))}
      </div>
      {!filtered.length && <EmptyState title="Nothing in this view" text="Add assignments or switch the filter." />}
    </div>
  );
}

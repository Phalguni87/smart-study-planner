import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { AlertTriangle, Plus, Trash2 } from 'lucide-react';
import api from '../api/client';
import PageHeader from '../components/PageHeader';
import ProgressBar from '../components/ProgressBar';
import Spinner from '../components/Spinner';
import EmptyState from '../components/EmptyState';
import { percent } from '../utils/format';

const blank = { totalClasses: 0, attendedClasses: 0, subjectId: '' };

export default function Attendance() {
  const [items, setItems] = useState(null);
  const [subjects, setSubjects] = useState([]);
  const [form, setForm] = useState(blank);

  const load = async () => {
    const [attendanceRes, subjectsRes] = await Promise.all([api.get('/attendance'), api.get('/subjects')]);
    setItems(attendanceRes.data);
    setSubjects(subjectsRes.data);
    if (!form.subjectId && subjectsRes.data[0]) setForm((value) => ({ ...value, subjectId: subjectsRes.data[0].id }));
  };
  useEffect(() => { load(); }, []);

  const add = async (event) => {
    event.preventDefault();
    await api.post('/attendance', { ...form, totalClasses: Number(form.totalClasses), attendedClasses: Number(form.attendedClasses), subjectId: Number(form.subjectId) });
    toast.success('Attendance saved');
    setForm(blank);
    load();
  };

  const remove = async (id) => {
    await api.delete(`/attendance/${id}`);
    toast.success('Attendance removed');
    load();
  };

  if (!items) return <Spinner label="Loading attendance" />;

  return (
    <div>
      <PageHeader title="Attendance tracker" description="Watch percentages and stay above the safe line." />
      <form onSubmit={add} className="card mb-6 grid gap-3 md:grid-cols-4">
        <select className="input" value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })}>{subjects.map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}</select>
        <input className="input" type="number" min="0" placeholder="Total classes" value={form.totalClasses} onChange={(e) => setForm({ ...form, totalClasses: e.target.value })} />
        <input className="input" type="number" min="0" placeholder="Attended classes" value={form.attendedClasses} onChange={(e) => setForm({ ...form, attendedClasses: e.target.value })} />
        <button className="btn-primary"><Plus size={18} /> Add</button>
      </form>
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {items.map((item) => (
          <section key={item.id} className="card">
            <div className="flex items-start justify-between">
              <div>
                <h2 className="font-bold">{item.subject.name}</h2>
                <p className="text-sm text-slate-500 dark:text-slate-400">{item.attendedClasses}/{item.totalClasses} classes attended</p>
              </div>
              <button onClick={() => remove(item.id)} className="text-slate-400 hover:text-red-600" aria-label="Delete attendance"><Trash2 size={17} /></button>
            </div>
            <div className="mt-5 flex items-end justify-between">
              <span className="text-3xl font-bold">{percent(item.percentage)}</span>
              {item.lowAttendance && <span className="flex items-center gap-1 text-sm font-semibold text-red-600"><AlertTriangle size={16} /> Low</span>}
            </div>
            <div className="mt-3"><ProgressBar value={item.percentage} danger={item.lowAttendance} /></div>
          </section>
        ))}
      </div>
      {!items.length && <EmptyState title="No attendance records" text="Add a subject record to see progress bars." />}
    </div>
  );
}

import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { Plus, Trash2 } from 'lucide-react';
import api from '../api/client';
import PageHeader from '../components/PageHeader';
import Spinner from '../components/Spinner';
import EmptyState from '../components/EmptyState';
import { days, prettyDay } from '../utils/format';

const blank = { dayOfWeek: 'MONDAY', startTime: '09:00', endTime: '10:00', room: '', subjectId: '' };

export default function Timetable() {
  const [entries, setEntries] = useState(null);
  const [subjects, setSubjects] = useState([]);
  const [form, setForm] = useState(blank);
  const [editingId, setEditingId] = useState(null);
  const [subjectForm, setSubjectForm] = useState({ name: '', color: '#2563eb' });

  const load = async () => {
    const [timetableRes, subjectsRes] = await Promise.all([api.get('/timetable'), api.get('/subjects')]);
    setEntries(timetableRes.data);
    setSubjects(subjectsRes.data);
    if (!form.subjectId && subjectsRes.data[0]) setForm((value) => ({ ...value, subjectId: subjectsRes.data[0].id }));
  };

  useEffect(() => { load(); }, []);

  const add = async (event) => {
    event.preventDefault();
    const payload = { ...form, subjectId: Number(form.subjectId) };
    if (editingId) {
      await api.put(`/timetable/${editingId}`, payload);
      toast.success('Class updated');
    } else {
      await api.post('/timetable', payload);
      toast.success('Class added');
    }
    setForm(blank);
    setEditingId(null);
    load();
  };

  const addSubject = async (event) => {
    event.preventDefault();
    await api.post('/subjects', subjectForm);
    toast.success('Subject added');
    setSubjectForm({ name: '', color: '#2563eb' });
    load();
  };

  const edit = (entry) => {
    setEditingId(entry.id);
    setForm({
      dayOfWeek: entry.dayOfWeek,
      startTime: entry.startTime.slice(0, 5),
      endTime: entry.endTime.slice(0, 5),
      room: entry.room || '',
      subjectId: entry.subject.id
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const remove = async (id) => {
    await api.delete(`/timetable/${id}`);
    toast.success('Class removed');
    load();
  };

  if (!entries) return <Spinner label="Loading timetable" />;

  return (
    <div>
      <PageHeader title="Weekly timetable" description="Plan class blocks across the week." />
      <form onSubmit={addSubject} className="card mb-4 grid gap-3 md:grid-cols-[1fr_120px_auto]">
        <input className="input" placeholder="New subject name" value={subjectForm.name} onChange={(e) => setSubjectForm({ ...subjectForm, name: e.target.value })} required />
        <input className="input h-10" type="color" value={subjectForm.color} onChange={(e) => setSubjectForm({ ...subjectForm, color: e.target.value })} aria-label="Subject color" />
        <button className="btn-muted"><Plus size={18} /> Subject</button>
      </form>
      <form onSubmit={add} className="card mb-6 grid gap-3 md:grid-cols-6">
        <select className="input" value={form.dayOfWeek} onChange={(e) => setForm({ ...form, dayOfWeek: e.target.value })}>{days.map((day) => <option key={day}>{day}</option>)}</select>
        <input className="input" type="time" value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} />
        <input className="input" type="time" value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} />
        <input className="input" placeholder="Room" value={form.room} onChange={(e) => setForm({ ...form, room: e.target.value })} />
        <select className="input" value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })} required>
          {subjects.map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}
        </select>
        <button className="btn-primary"><Plus size={18} /> {editingId ? 'Update' : 'Add'}</button>
      </form>
      <div className="grid gap-4 lg:grid-cols-7">
        {days.map((day) => (
          <section key={day} className="card min-h-44">
            <h2 className="mb-3 font-bold">{prettyDay(day)}</h2>
            <div className="space-y-3">
              {entries.filter((entry) => entry.dayOfWeek === day).map((entry) => (
                <div key={entry.id} className="rounded-lg border border-slate-100 p-3 dark:border-slate-800">
                  <div className="flex items-start justify-between gap-2">
                    <p className="font-semibold">{entry.subject.name}</p>
                    <div className="flex gap-2">
                      <button onClick={() => edit(entry)} className="text-slate-400 hover:text-blue-600" aria-label="Edit class">Edit</button>
                      <button onClick={() => remove(entry.id)} className="text-slate-400 hover:text-red-600" aria-label="Delete class"><Trash2 size={16} /></button>
                    </div>
                  </div>
                  <p className="text-sm text-slate-500 dark:text-slate-400">{entry.startTime.slice(0, 5)}-{entry.endTime.slice(0, 5)}</p>
                  {entry.room && <p className="mt-1 text-xs text-slate-500">{entry.room}</p>}
                </div>
              ))}
            </div>
          </section>
        ))}
      </div>
      {!entries.length && <div className="mt-6"><EmptyState title="No classes yet" text="Add your first subject block to build a week view." /></div>}
    </div>
  );
}

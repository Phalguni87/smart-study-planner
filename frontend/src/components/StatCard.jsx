export default function StatCard({ icon: Icon, label, value, hint, tone = 'blue' }) {
  const tones = {
    blue: 'bg-blue-50 text-blue-700 dark:bg-blue-950 dark:text-blue-200',
    green: 'bg-emerald-50 text-emerald-700 dark:bg-emerald-950 dark:text-emerald-200',
    orange: 'bg-orange-50 text-orange-700 dark:bg-orange-950 dark:text-orange-200',
    purple: 'bg-violet-50 text-violet-700 dark:bg-violet-950 dark:text-violet-200'
  };
  return (
    <section className="card">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-sm text-slate-500 dark:text-slate-400">{label}</p>
          <p className="mt-2 text-3xl font-bold text-slate-950 dark:text-white">{value}</p>
        </div>
        <div className={`rounded-lg p-3 ${tones[tone]}`}>
          <Icon size={22} />
        </div>
      </div>
      {hint && <p className="mt-4 text-sm text-slate-500 dark:text-slate-400">{hint}</p>}
    </section>
  );
}

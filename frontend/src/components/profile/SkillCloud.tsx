const skills = [
  'React',
  'TypeScript',
  'Vite',
  'Tailwind CSS',
  'React Router',
  '组件设计',
  '接口封装',
  '状态管理',
  '页面布局',
  '项目复盘',
  '学习计划',
  '社区运营',
]

export default function SkillCloud() {
  return (
    <section className="surface p-6">
      <h2 className="text-lg font-bold text-slate-900 dark:text-white">技能标签</h2>
      <div className="mt-5 flex flex-wrap gap-2">
        {skills.map((skill) => (
          <span key={skill} className="rounded-full bg-slate-100 px-3 py-1.5 text-sm font-semibold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
            {skill}
          </span>
        ))}
      </div>
    </section>
  )
}

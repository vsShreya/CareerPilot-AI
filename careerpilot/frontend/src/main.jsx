import React, { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Link, Navigate, NavLink, Route, Routes, useNavigate, useParams } from 'react-router-dom'
import { AreaChart, Area, BarChart, Bar, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import {
  Bell, BriefcaseBusiness, CheckCircle2, ChevronLeft, ChevronRight, FileText, Gauge, LayoutDashboard,
  LogOut, Menu, Moon, Plus, Search, ShieldCheck, Sparkles, Trash2, Upload, UserRound, X
} from 'lucide-react'
import './styles.css'
import api, { setAuthToken } from './services/api'

const AuthContext = createContext(null)
const ToastContext = createContext(null)
const statuses = ['APPLIED', 'ASSESSMENT', 'INTERVIEW', 'OFFER', 'REJECTED', 'WITHDRAWN']

function useAuth() { return useContext(AuthContext) }
function useToast() { return useContext(ToastContext) }

function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const push = (message, type = 'success') => {
    const id = Date.now()
    setToasts((t) => [...t, { id, message, type }])
    setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 3500)
  }
  return <ToastContext.Provider value={push}>{children}<div className="fixed right-4 top-4 z-50 space-y-3">{toasts.map(t => <div key={t.id} className={`rounded-lg border px-4 py-3 shadow-soft ${t.type === 'error' ? 'border-red-200 bg-red-50 text-red-700' : 'border-emerald-200 bg-emerald-50 text-emerald-700'}`}>{t.message}</div>)}</div></ToastContext.Provider>
}

function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('careerpilot_user') || 'null'))
  const [token, setToken] = useState(() => localStorage.getItem('careerpilot_token'))
  useEffect(() => setAuthToken(token), [token])
  const value = useMemo(() => ({
    user, token,
    login: (payload) => {
    localStorage.setItem('careerpilot_token', payload.token);
    localStorage.setItem('careerpilot_user', JSON.stringify(payload.user));
    setAuthToken(payload.token);
    setToken(payload.token);
    setUser(payload.user);
},
    logout: () => { localStorage.removeItem('careerpilot_token'); localStorage.removeItem('careerpilot_user'); setToken(null); setUser(null) }
  }), [user, token])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

function Button({ children, variant = 'primary', className = '', loading, ...props }) {
  const styles = {
    primary: 'bg-brand-600 text-white hover:bg-brand-700',
    secondary: 'bg-slate-900 text-white hover:bg-slate-800 dark:bg-white dark:text-slate-950',
    outline: 'border border-slate-200 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100',
    ghost: 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800',
    danger: 'bg-red-600 text-white hover:bg-red-700'
  }
  return <button className={`inline-flex h-10 items-center justify-center gap-2 rounded-lg px-4 text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-60 ${styles[variant]} ${className}`} disabled={loading || props.disabled} {...props}>{loading && <span className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent" />} {children}</button>
}

function Card({ children, className = '' }) { return <section className={`rounded-lg border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900 ${className}`}>{children}</section> }
function Badge({ status }) {
  const map = { APPLIED: 'bg-blue-50 text-blue-700', ASSESSMENT: 'bg-amber-50 text-amber-700', INTERVIEW: 'bg-violet-50 text-violet-700', OFFER: 'bg-emerald-50 text-emerald-700', REJECTED: 'bg-red-50 text-red-700', WITHDRAWN: 'bg-slate-100 text-slate-600' }
  return <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${map[status] || map.APPLIED}`}>{label(status)}</span>
}
function PageHeader({ title, subtitle, actions }) { return <div className="mb-6 flex flex-col gap-4 md:flex-row md:items-end md:justify-between"><div><h1 className="text-2xl font-semibold tracking-normal text-slate-950 dark:text-white">{title}</h1>{subtitle && <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{subtitle}</p>}</div><div className="flex flex-wrap gap-2">{actions}</div></div> }
function EmptyState({ icon: Icon = Sparkles, title, text, action }) { return <div className="rounded-lg border border-dashed border-slate-300 bg-white p-10 text-center dark:border-slate-700 dark:bg-slate-900"><Icon className="mx-auto mb-4 h-10 w-10 text-brand-500" /><h3 className="font-semibold text-slate-950 dark:text-white">{title}</h3><p className="mx-auto mt-2 max-w-md text-sm text-slate-500">{text}</p>{action && <div className="mt-5">{action}</div>}</div> }
function LoadError({ title = 'Unable to load data', text = 'The requested information could not be loaded.', onRetry }) { return <EmptyState icon={Gauge} title={title} text={text} action={onRetry && <Button onClick={onRetry}>Try Again</Button>} /> }
function Input({ label, error, ...props }) { return <label className="block text-sm font-medium text-slate-700 dark:text-slate-200">{label}<input className="mt-1 h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-slate-900 outline-none transition focus:border-brand-500 focus:ring-4 focus:ring-brand-100 dark:border-slate-700 dark:bg-slate-950 dark:text-white" {...props} />{error && <span className="mt-1 block text-xs text-red-600">{error}</span>}</label> }
function Textarea({ label, ...props }) { return <label className="block text-sm font-medium text-slate-700 dark:text-slate-200">{label}<textarea className="mt-1 min-h-32 w-full rounded-lg border border-slate-200 bg-white px-3 py-2 text-slate-900 outline-none transition focus:border-brand-500 focus:ring-4 focus:ring-brand-100 dark:border-slate-700 dark:bg-slate-950 dark:text-white" {...props} /></label> }
function Select({ label, children, ...props }) { return <label className="block text-sm font-medium text-slate-700 dark:text-slate-200">{label}<select className="mt-1 h-11 w-full rounded-lg border border-slate-200 bg-white px-3 text-slate-900 outline-none focus:border-brand-500 focus:ring-4 focus:ring-brand-100 dark:border-slate-700 dark:bg-slate-950 dark:text-white" {...props}>{children}</select></label> }
function Progress({ value }) { return <div className="h-2 overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800"><div className="h-full rounded-full bg-brand-600 transition-all" style={{ width: `${Math.min(100, value)}%` }} /></div> }
function CircularProgress({ value, size = 148 }) {
  const r = 54, c = 2 * Math.PI * r
  return <svg width={size} height={size} viewBox="0 0 140 140"><circle cx="70" cy="70" r={r} stroke="#e2e8f0" strokeWidth="12" fill="none" /><circle cx="70" cy="70" r={r} stroke="#4f46e5" strokeWidth="12" fill="none" strokeLinecap="round" strokeDasharray={c} strokeDashoffset={c - (value / 100) * c} transform="rotate(-90 70 70)" /><text x="70" y="68" textAnchor="middle" className="fill-slate-950 text-3xl font-semibold dark:fill-white">{value}</text><text x="70" y="92" textAnchor="middle" className="fill-slate-500 text-xs">/ 100</text></svg>
}

function Protected({ children }) { return useAuth().token ? children : <Navigate to="/login" replace /> }
function Shell() {
  const [collapsed, setCollapsed] = useState(false), [open, setOpen] = useState(false)
  const { user, logout } = useAuth()
  const nav = [[LayoutDashboard, 'Dashboard', '/dashboard'], [BriefcaseBusiness, 'Jobs', '/jobs'], [FileText, 'Resumes', '/resumes'], [Sparkles, 'AI Resume Analyzer', '/resume-analyzer'], [ShieldCheck, 'Interview Prep', '/interviews']]
  return <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
    <aside className={`${open ? 'translate-x-0' : '-translate-x-full'} fixed inset-y-0 left-0 z-40 w-72 border-r border-slate-200 bg-white p-4 transition md:translate-x-0 dark:border-slate-800 dark:bg-slate-900 ${collapsed ? 'md:w-20' : 'md:w-72'}`}>
      <div className="mb-8 flex items-center justify-between"><Link to="/dashboard" className="flex items-center gap-3"><span className="grid h-10 w-10 place-items-center rounded-lg bg-brand-600 text-white"><Sparkles size={20}/></span>{!collapsed && <span className="font-semibold">CareerPilot AI</span>}</Link><button aria-label="Close navigation" className="md:hidden" onClick={() => setOpen(false)}><X /></button></div>
      <nav className="space-y-1">{nav.map(([Icon, name, to]) => <NavLink key={to} to={to} className={({ isActive }) => `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition ${isActive ? 'bg-brand-50 text-brand-700 dark:bg-brand-500/10 dark:text-brand-100' : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'}`}><Icon size={18}/>{!collapsed && name}</NavLink>)}</nav>
      <div className="absolute bottom-4 left-4 right-4 space-y-3"><div className="flex items-center gap-3 rounded-lg bg-slate-50 p-3 dark:bg-slate-800"><span className="grid h-9 w-9 place-items-center rounded-full bg-slate-900 text-white"><UserRound size={16}/></span>{!collapsed && <div className="min-w-0"><p className="truncate text-sm font-medium">{user?.name}</p><p className="truncate text-xs text-slate-500">{user?.email}</p></div>}</div><div className="flex gap-2"><Button variant="ghost" className="flex-1" onClick={logout}><LogOut size={16}/>{!collapsed && 'Logout'}</Button><Button variant="ghost" className="hidden md:inline-flex" onClick={() => setCollapsed(!collapsed)}>{collapsed ? <ChevronRight size={16}/> : <ChevronLeft size={16}/>}</Button></div></div>
    </aside>
    <main className={`${collapsed ? 'md:pl-20' : 'md:pl-72'} transition`}><header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/85 px-4 backdrop-blur dark:border-slate-800 dark:bg-slate-950/85"><button className="md:hidden" onClick={() => setOpen(true)}><Menu /></button><span className="text-sm text-slate-500">Workspace</span><div className="flex items-center gap-2"><ThemeToggle/><Button variant="ghost" aria-label="Notifications"><Bell size={18}/></Button></div></header><div className="mx-auto max-w-7xl p-4 md:p-8"><Routes><Route path="/dashboard" element={<Dashboard/>}/><Route path="/jobs" element={<Jobs/>}/><Route path="/jobs/new" element={<JobForm/>}/><Route path="/jobs/:id" element={<JobDetail/>}/><Route path="/resumes" element={<Resumes/>}/><Route path="/resume-analyzer" element={<ResumeAnalyzer/>}/><Route path="/analysis/:id" element={<AnalysisResult/>}/><Route path="/interviews" element={<Interviews/>}/><Route path="/interviews/:id" element={<MockInterview/>}/><Route path="/interviews/:id/report" element={<InterviewReport/>}/><Route path="*" element={<Navigate to="/dashboard"/>}/></Routes></div></main>
  </div>
}

function ThemeToggle() {
  const [dark, setDark] = useState(() => localStorage.theme === 'dark')
  useEffect(() => { document.documentElement.classList.toggle('dark', dark); localStorage.theme = dark ? 'dark' : 'light' }, [dark])
  return <Button variant="ghost" aria-label="Toggle dark mode" onClick={() => setDark(!dark)}><Moon size={18}/></Button>
}

function AuthPage({ mode }) {
  const [form, setForm] = useState({ name: '', email: '', password: '', confirm: '' }), [loading, setLoading] = useState(false), [error, setError] = useState('')
  const auth = useAuth(), navigate = useNavigate()
  const submit = async (e) => { e.preventDefault(); setError(''); if (mode === 'register' && form.password !== form.confirm) return setError('Passwords do not match'); setLoading(true); try { const { data } = await api.post(`/auth/${mode}`, form); auth.login(data); navigate('/dashboard') } catch (ex) { setError(err(ex)) } finally { setLoading(false) } }
  return <div className="grid min-h-screen place-items-center bg-slate-50 p-4 dark:bg-slate-950"><Card className="w-full max-w-md p-8"><div className="mb-8"><div className="mb-4 grid h-12 w-12 place-items-center rounded-lg bg-brand-600 text-white"><Sparkles /></div><h1 className="text-2xl font-semibold">{mode === 'login' ? 'Welcome back' : 'Create your account'}</h1><p className="mt-1 text-sm text-slate-500">Build sharper applications with AI-guided career workflows.</p></div><form onSubmit={submit} className="space-y-4">{mode === 'register' && <Input label="Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required />}<Input label="Email" type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required /><Input label="Password" type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} required />{mode === 'register' && <Input label="Confirm password" type="password" value={form.confirm} onChange={e => setForm({ ...form, confirm: e.target.value })} required />}{error && <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}<Button className="w-full" loading={loading}>{mode === 'login' ? 'Login' : 'Register'}</Button></form><p className="mt-6 text-center text-sm text-slate-500">{mode === 'login' ? 'New here?' : 'Already registered?'} <Link className="font-medium text-brand-600" to={mode === 'login' ? '/register' : '/login'}>{mode === 'login' ? 'Create account' : 'Login'}</Link></p></Card></div>
}

function Dashboard() {
  const { user } = useAuth(), navigate = useNavigate()
  const { data, loading, error, reload } = useLoad('/dashboard/stats')
  if (loading) {
    return <><PageHeader title={`Good morning, ${user?.name || 'there'}`} subtitle="Here's an overview of your career progress." actions={<><Button onClick={() => navigate('/resume-analyzer')}><Sparkles size={16}/>Analyze Resume</Button><Button variant="outline" onClick={() => navigate('/jobs/new')}><Plus size={16}/>Add Application</Button></>} /><SkeletonGrid/></>
  }
  if (error || !data) {
    return <><PageHeader title={`Good morning, ${user?.name || 'there'}`} subtitle="Here's an overview of your career progress." actions={<><Button onClick={() => navigate('/resume-analyzer')}><Sparkles size={16}/>Analyze Resume</Button><Button variant="outline" onClick={() => navigate('/jobs/new')}><Plus size={16}/>Add Application</Button></>} /><EmptyState icon={Gauge} title="Unable to load dashboard" text="The dashboard statistics could not be loaded." action={<Button onClick={reload}>Try Again</Button>}/></>
  }
  const chart = data ? [{ name: 'Applied', value: data.applied }, { name: 'Assessment', value: data.assessments }, { name: 'Interview', value: data.interviews }, { name: 'Offer', value: data.offers }, { name: 'Rejected', value: data.rejected }] : []
  return <><PageHeader title={`Good morning, ${user?.name || 'there'}`} subtitle="Here's an overview of your career progress." actions={<><Button onClick={() => navigate('/resume-analyzer')}><Sparkles size={16}/>Analyze Resume</Button><Button variant="outline" onClick={() => navigate('/jobs/new')}><Plus size={16}/>Add Application</Button></>} />{loading ? <SkeletonGrid/> : <div className="space-y-6"><div className="grid gap-4 md:grid-cols-4"><Stat icon={BriefcaseBusiness} label="Total Applications" value={data.totalApplications}/><Stat icon={ShieldCheck} label="Interviews" value={data.interviews}/><Stat icon={CheckCircle2} label="Offers" value={data.offers}/><Stat icon={Gauge} label="Average Match Score" value={`${data.averageResumeScore || 0}%`}/></div><div className="grid gap-6 lg:grid-cols-5"><Card className="p-5 lg:col-span-3"><h2 className="mb-4 font-semibold">Application Status</h2><div className="h-72"><ResponsiveContainer><BarChart data={chart}><CartesianGrid strokeDasharray="3 3" vertical={false}/><XAxis dataKey="name"/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey="value" fill="#4f46e5" radius={[8,8,0,0]}/></BarChart></ResponsiveContainer></div></Card><Card className="p-5 lg:col-span-2"><h2 className="mb-4 font-semibold">Match Score History</h2>{data.recentAnalyses?.length ? <ResponsiveContainer height={288}><AreaChart data={data.recentAnalyses.map((a, i) => ({ name: `A${i+1}`, score: a.matchScore }))}><Area type="monotone" dataKey="score" stroke="#10b981" fill="#d1fae5"/><Tooltip/></AreaChart></ResponsiveContainer> : <EmptyState icon={Sparkles} title="No analyses yet" text="Run your first resume comparison to start tracking score history."/>}</Card></div><Recent jobs={data.recentApplications}/></div>}</>
}
function Stat({ icon: Icon, label, value }) { return <Card className="p-5"><div className="mb-5 flex items-center justify-between"><span className="grid h-10 w-10 place-items-center rounded-lg bg-brand-50 text-brand-600"><Icon size={20}/></span></div><p className="text-3xl font-semibold">{value}</p><p className="mt-1 text-sm text-slate-500">{label}</p></Card> }
function Recent({ jobs }) { return <Card className="overflow-hidden"><div className="border-b p-5 dark:border-slate-800"><h2 className="font-semibold">Recent Applications</h2></div>{jobs?.length ? <div className="overflow-x-auto"><table className="w-full text-sm"><tbody>{jobs.map(j => <tr key={j.id} className="border-b last:border-0 dark:border-slate-800"><td className="p-4"><Link to={`/jobs/${j.id}`} className="font-medium">{j.company}</Link><p className="text-slate-500">{j.jobTitle}</p></td><td className="p-4"><Badge status={j.status}/></td><td className="p-4">{fmt(j.applicationDate)}</td><td className="p-4">{j.latestMatchScore ? `${j.latestMatchScore}%` : 'Not analyzed'}</td></tr>)}</tbody></table></div> : <div className="p-5"><EmptyState icon={BriefcaseBusiness} title="Start tracking your applications" text="Keep all opportunities organized in one place." action={<Button as={Link} onClick={() => location.href='/jobs/new'}>Add Your First Job</Button>}/></div>}</Card> }

function Jobs() {
  const [q, setQ] = useState(''), [status, setStatus] = useState('')
  const { data, loading, error, reload } = useLoad('/jobs')
  const toast = useToast(), navigate = useNavigate()
  const jobs = (data || []).filter(j => (!q || `${j.company} ${j.jobTitle}`.toLowerCase().includes(q.toLowerCase())) && (!status || j.status === status))
  const del = async (id) => { if (!confirm('Delete this application? This action cannot be undone.')) return; await api.delete(`/jobs/${id}`); toast('Application deleted.'); reload() }
  if (!loading && error) return <><PageHeader title="Jobs" subtitle="Track every opportunity in one place." actions={<Button onClick={() => navigate('/jobs/new')}><Plus size={16}/>Add Job</Button>} /><LoadError title="Unable to load jobs" text="Your job applications could not be loaded." onRetry={reload}/></>
  return <><PageHeader title="Jobs" subtitle="Track every opportunity in one place." actions={<Button onClick={() => navigate('/jobs/new')}><Plus size={16}/>Add Job</Button>} /><div className="mb-4 grid gap-3 md:grid-cols-[1fr_220px]"><div className="relative"><Search className="absolute left-3 top-3 h-5 w-5 text-slate-400"/><input className="h-11 w-full rounded-lg border border-slate-200 bg-white pl-10 pr-3 dark:border-slate-700 dark:bg-slate-900" placeholder="Search company or role" value={q} onChange={e => setQ(e.target.value)}/></div><select className="h-11 rounded-lg border border-slate-200 bg-white px-3 dark:border-slate-700 dark:bg-slate-900" value={status} onChange={e => setStatus(e.target.value)}><option value="">All statuses</option>{statuses.map(s => <option key={s}>{s}</option>)}</select></div>{loading ? <SkeletonGrid/> : jobs.length ? <div className="grid gap-4">{jobs.map(j => <Card key={j.id} className="p-4 transition hover:-translate-y-0.5 hover:shadow-soft"><div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"><div className="flex items-center gap-4"><span className="grid h-12 w-12 place-items-center rounded-lg bg-slate-100 font-semibold text-slate-700">{j.company?.[0]}</span><div><Link to={`/jobs/${j.id}`} className="font-semibold">{j.company}</Link><p className="text-sm text-slate-500">{j.jobTitle} • {j.location || 'Remote'} • {fmt(j.applicationDate)}</p></div></div><div className="flex items-center gap-3"><Badge status={j.status}/><Button variant="ghost" onClick={() => navigate(`/jobs/${j.id}`)}>Edit</Button><Button variant="ghost" onClick={() => del(j.id)} aria-label="Delete"><Trash2 size={16}/></Button></div></div></Card>)}</div> : <EmptyState icon={BriefcaseBusiness} title="No job applications yet" text="Start with one opportunity and CareerPilot will help you compare resumes and prepare for interviews." action={<Button onClick={() => navigate('/jobs/new')}>Add Your First Job</Button>}/>}</>
}

function JobForm() { return <JobEditor/> }
function JobDetail() { return <JobEditor edit/> }
function JobEditor({ edit }) {
  const { id } = useParams(), navigate = useNavigate(), toast = useToast()
  const [form, setForm] = useState({ company:'', jobTitle:'', location:'', applicationDate: new Date().toISOString().slice(0,10), status:'APPLIED', jobDescription:'' }), [loading, setLoading] = useState(false)
  useEffect(() => { if (edit) api.get(`/jobs/${id}`).then(({data}) => setForm(data)) }, [edit, id])
  const submit = async e => { e.preventDefault(); setLoading(true); try { edit ? await api.put(`/jobs/${id}`, form) : await api.post('/jobs', form); toast(edit ? 'Application updated.' : 'Job application added successfully.'); navigate('/jobs') } catch (ex) { toast(err(ex), 'error') } finally { setLoading(false) } }
  return <><PageHeader title={edit ? 'Edit Application' : 'Add Application'} subtitle="Capture the role details CareerPilot needs for analysis and interview practice."/><Card className="p-6"><form className="grid gap-5 md:grid-cols-2" onSubmit={submit}><Input label="Company" value={form.company} onChange={e=>setForm({...form,company:e.target.value})} required/><Input label="Job Title" value={form.jobTitle} onChange={e=>setForm({...form,jobTitle:e.target.value})} required/><Input label="Location" value={form.location || ''} onChange={e=>setForm({...form,location:e.target.value})}/><Input label="Application Date" type="date" value={form.applicationDate || ''} onChange={e=>setForm({...form,applicationDate:e.target.value})} required/><Select label="Status" value={form.status} onChange={e=>setForm({...form,status:e.target.value})}>{statuses.map(s => <option key={s}>{s}</option>)}</Select><div className="md:col-span-2"><Textarea label="Job Description" value={form.jobDescription} onChange={e=>setForm({...form,jobDescription:e.target.value})} required/></div><div className="md:col-span-2 flex justify-end gap-3"><Button variant="outline" type="button" onClick={()=>navigate('/jobs')}>Cancel</Button><Button loading={loading}>Save Application</Button></div></form></Card></>
}

function Resumes() {
  const { data, loading, error, reload } = useLoad('/resumes'), [uploading, setUploading] = useState(false), toast = useToast(), navigate = useNavigate()
  const upload = async e => { const file = e.target.files?.[0]; if (!file) return; const fd = new FormData(); fd.append('file', file); setUploading(true); try { await api.post('/resumes/upload', fd); toast('Resume uploaded successfully.'); reload() } catch(ex) { toast(err(ex),'error') } finally { setUploading(false); e.target.value='' } }
  const del = async id => { if (!confirm('Delete this resume?')) return; await api.delete(`/resumes/${id}`); toast('Resume deleted.'); reload() }
  if (!loading && error) return <><PageHeader title="My Resumes" subtitle="Manage your resumes and analyze them against specific roles."/><LoadError title="Unable to load resumes" text="Your resumes could not be loaded." onRetry={reload}/></>
  return <><PageHeader title="My Resumes" subtitle="Manage your resumes and analyze them against specific roles."/><label className="mb-6 block cursor-pointer rounded-lg border-2 border-dashed border-brand-200 bg-brand-50/50 p-10 text-center transition hover:bg-brand-50 dark:border-brand-500/30 dark:bg-brand-500/5"><Upload className="mx-auto mb-3 h-10 w-10 text-brand-600"/><h2 className="font-semibold">Upload Resume</h2><p className="mt-1 text-sm text-slate-500">Drag and drop is supported by your browser. Choose a PDF up to 5 MB.</p><input type="file" accept="application/pdf" className="sr-only" onChange={upload}/><Button className="mt-5" type="button" loading={uploading}>Choose PDF</Button></label>{loading ? <SkeletonGrid/> : data?.length ? <div className="grid gap-4 md:grid-cols-2">{data.map(r => <Card key={r.id} className="p-5"><div className="flex items-start justify-between gap-4"><div><FileText className="mb-3 text-brand-600"/><h3 className="font-semibold">{r.fileName}</h3><p className="text-sm text-slate-500">Uploaded {fmt(r.createdAt)}</p></div><Button variant="ghost" onClick={() => del(r.id)}><Trash2 size={16}/></Button></div><Button className="mt-5" variant="outline" onClick={()=>navigate('/resume-analyzer')}>Analyze</Button></Card>)}</div> : <EmptyState icon={FileText} title="No resumes uploaded" text="Upload your first PDF resume to unlock AI resume matching."/>}</>
}

function ResumeAnalyzer() {
  const resumes = useLoad('/resumes'), jobs = useLoad('/jobs'), navigate = useNavigate(), toast = useToast()
  const [resumeId,setResumeId]=useState(''), [jobId,setJobId]=useState(''), [loading,setLoading]=useState(false)
  const analyze = async () => { if(!resumeId || !jobId) return toast('Choose a resume and a job first.','error'); setLoading(true); try { const {data}=await api.post('/analysis/resume',{resumeId:Number(resumeId),jobId:Number(jobId)}); toast('Analysis completed.'); navigate(`/analysis/${data.id}`) } catch(ex){ toast(err(ex),'error') } finally { setLoading(false) } }
  if (!resumes.loading && resumes.error) return <><PageHeader title="AI Resume Analyzer" subtitle="Compare a resume against a target role and get practical recommendations."/><LoadError title="Unable to load resumes" text="Resumes could not be loaded for analysis." onRetry={resumes.reload}/></>
  if (!jobs.loading && jobs.error) return <><PageHeader title="AI Resume Analyzer" subtitle="Compare a resume against a target role and get practical recommendations."/><LoadError title="Unable to load jobs" text="Jobs could not be loaded for analysis." onRetry={jobs.reload}/></>
  return <><PageHeader title="AI Resume Analyzer" subtitle="Compare a resume against a target role and get practical recommendations."/><div className="grid gap-6 lg:grid-cols-3"><Card className="p-5"><p className="mb-2 text-sm font-semibold text-brand-600">Step 1</p><Select label="Select Resume" value={resumeId} onChange={e=>setResumeId(e.target.value)}><option value="">Choose resume</option>{resumes.data?.map(r=><option key={r.id} value={r.id}>{r.fileName}</option>)}</Select></Card><Card className="p-5"><p className="mb-2 text-sm font-semibold text-brand-600">Step 2</p><Select label="Select Job" value={jobId} onChange={e=>setJobId(e.target.value)}><option value="">Choose job</option>{jobs.data?.map(j=><option key={j.id} value={j.id}>{j.company} - {j.jobTitle}</option>)}</Select></Card><Card className="p-5"><p className="mb-2 text-sm font-semibold text-brand-600">Step 3</p><Button className="mt-6 w-full" loading={loading} onClick={analyze}><Sparkles size={16}/>Analyze</Button></Card></div>{loading && <Card className="mt-6 p-6"><h2 className="font-semibold">Analyzing your resume...</h2><div className="mt-4 space-y-3 text-sm text-slate-600"><p>Reading resume</p><p>Understanding job requirements</p><p>Comparing skills</p><p>Preparing recommendations</p></div><div className="mt-5"><Progress value={72}/></div></Card>}</>
}

function AnalysisResult() {
  const { id } = useParams(), { data, loading, error, reload } = useLoad(`/analysis/${id}`)
  if (loading) return <SkeletonGrid/>
  if (error || !data) return <><PageHeader title="AI Resume Match" subtitle="Review your resume analysis."/><LoadError title="Unable to load analysis" text="This resume analysis could not be loaded." onRetry={reload}/></>
  const status = data.matchScore >= 90 ? 'Excellent' : data.matchScore >= 75 ? 'Strong' : data.matchScore >= 60 ? 'Good' : data.matchScore >= 40 ? 'Needs Improvement' : 'Poor'
  return <><PageHeader title="AI Resume Match" subtitle={`${data.company} • ${data.jobTitle}`}/><div className="grid gap-6 lg:grid-cols-[320px_1fr]"><Card className="grid place-items-center p-6 text-center"><CircularProgress value={data.matchScore}/><h2 className="mt-2 text-xl font-semibold">{status} Match</h2><p className="mt-2 text-sm text-slate-500">This is an AI Resume Match Score, not an official ATS score.</p></Card><div className="space-y-6"><SkillPanel title="Matched Skills" items={data.matchedSkills} tone="good"/><SkillPanel title="Missing Skills" items={data.missingSkills} tone="warn"/><Card className="p-5"><h2 className="font-semibold">Experience Analysis</h2><p className="mt-3 text-sm leading-6 text-slate-600 dark:text-slate-300">{data.experienceAnalysis}</p></Card><Card className="p-5"><h2 className="font-semibold">Recommendations</h2><div className="mt-4 grid gap-3">{data.recommendations?.map((r,i)=><div key={r} className="rounded-lg border border-slate-200 p-4 dark:border-slate-800"><span className="text-xs font-semibold text-brand-600">{String(i+1).padStart(2,'0')}</span><p className="mt-1 text-sm">{r}</p></div>)}</div></Card><SkillPanel title="Interview Topics" items={data.interviewTopics} tone="info"/></div></div></>
}
function SkillPanel({ title, items = [], tone }) { const styles = tone === 'good' ? 'bg-emerald-50 text-emerald-700' : tone === 'warn' ? 'bg-amber-50 text-amber-700' : 'bg-blue-50 text-blue-700'; return <Card className="p-5"><h2 className="mb-4 font-semibold">{title}</h2><div className="flex flex-wrap gap-2">{items.length ? items.map(x => <span key={x} className={`rounded-full px-3 py-1 text-sm ${styles}`}>{x}</span>) : <p className="text-sm text-slate-500">No items returned.</p>}</div></Card> }

function Interviews() {
  const jobs = useLoad('/jobs'), interviews = useLoad('/interviews'), toast = useToast(), navigate = useNavigate()
  const start = async jobId => { try { const {data}=await api.post('/interviews/generate',{jobId}); toast('Mock interview created.'); navigate(`/interviews/${data.id}`) } catch(ex){ toast(err(ex),'error') } }
  if (!jobs.loading && jobs.error) return <><PageHeader title="Interview Prep" subtitle="Prepare for your next interview with AI-powered practice."/><LoadError title="Unable to load jobs" text="Jobs could not be loaded for interview preparation." onRetry={jobs.reload}/></>
  if (!interviews.loading && interviews.error) return <><PageHeader title="Interview Prep" subtitle="Prepare for your next interview with AI-powered practice."/><LoadError title="Unable to load interviews" text="Your interview history could not be loaded." onRetry={interviews.reload}/></>
  return <><PageHeader title="Interview Prep" subtitle="Prepare for your next interview with AI-powered practice."/><div className="grid gap-6 lg:grid-cols-2"><Card className="p-5"><h2 className="mb-4 font-semibold">Start New Preparation</h2><div className="space-y-3">{jobs.data?.length ? jobs.data.map(j => <div key={j.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-4 dark:border-slate-800"><div><p className="font-medium">{j.jobTitle}</p><p className="text-sm text-slate-500">{j.company}</p></div><Button onClick={()=>start(j.id)}>Start</Button></div>) : <EmptyState title="No jobs yet" text="Add a job application before generating role-specific interview questions."/>}</div></Card><Card className="p-5"><h2 className="mb-4 font-semibold">Recent Interviews</h2><div className="space-y-3">{interviews.data?.length ? interviews.data.map(i => <Link key={i.id} to={`/interviews/${i.id}`} className="block rounded-lg border border-slate-200 p-4 transition hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-800"><p className="font-medium">{i.jobTitle}</p><p className="text-sm text-slate-500">{i.company} • {i.status}</p></Link>) : <p className="text-sm text-slate-500">No interviews created yet.</p>}</div></Card></div></>
}

function MockInterview() {
  const { id } = useParams(), navigate = useNavigate(), toast = useToast()
  const { data, loading, error, reload } = useLoad(`/interviews/${id}`), [answer,setAnswer]=useState(''), [submitting,setSubmitting]=useState(false)
  if (loading) return <SkeletonGrid/>
  if (error || !data) return <><PageHeader title="Mock Interview" subtitle="Practice your interview answers."/><LoadError title="Unable to load interview" text="This mock interview could not be loaded." onRetry={reload}/></>
  const current = data.questions.find(q => !q.answer) || data.questions[data.questions.length-1]
  const index = data.questions.findIndex(q => q.id === current.id)
  const submit = async () => { if(!answer.trim()) return toast('Write an answer before submitting.','error'); setSubmitting(true); try { await api.post(`/interviews/${id}/questions/${current.id}/answer`,{answer}); setAnswer(''); toast('Answer evaluated.'); reload() } catch(ex){ toast(err(ex),'error') } finally { setSubmitting(false) } }
  const done = data.status === 'COMPLETED'
  return <><PageHeader title="Mock Interview" subtitle={`${data.company} • ${data.jobTitle}`} actions={done && <Button onClick={()=>navigate(`/interviews/${id}/report`)}>View Interview Report</Button>}/><Card className="p-6"><div className="mb-5 flex items-center justify-between"><span className="text-sm font-medium">Question {index+1} of {data.questions.length}</span><Badge status={data.status}/></div><Progress value={((index+1)/data.questions.length)*100}/><div className="mt-6 rounded-lg bg-slate-50 p-5 dark:bg-slate-800"><p className="text-lg font-medium">{current.question}</p></div>{current.answer ? <Evaluation q={current}/> : <><Textarea label="Your Answer" value={answer} onChange={e=>setAnswer(e.target.value)} placeholder="Structure your answer with reasoning, examples, and trade-offs."/><div className="mt-4 flex justify-end"><Button loading={submitting} onClick={submit}>Submit Answer</Button></div></>}</Card></>
}
function Evaluation({ q }) { return <div className="mt-6 grid gap-4 md:grid-cols-2"><Card className="p-4"><h3 className="font-semibold">Score</h3><p className="mt-2 text-3xl font-semibold">{q.score?.toFixed(1)} / 10</p></Card><Card className="p-4"><h3 className="font-semibold">AI Feedback</h3><p className="mt-2 text-sm text-slate-600">{q.feedback}</p></Card><SkillPanel title="Strengths" items={q.strengths} tone="good"/><SkillPanel title="Improve" items={q.weaknesses} tone="warn"/><Card className="p-4 md:col-span-2"><h3 className="font-semibold">Ideal Answer</h3><p className="mt-2 text-sm text-slate-600">{q.idealAnswer}</p></Card></div> }

function InterviewReport() {
  const { id } = useParams(), { data, loading, error, reload } = useLoad(`/interviews/${id}/report`)
  if (loading) return <SkeletonGrid/>
  if (error || !data) return <><PageHeader title="Interview Report" subtitle="Review your performance and focus your next practice session."/><LoadError title="Unable to load report" text="This interview report could not be loaded." onRetry={reload}/></>
  return <><PageHeader title="Interview Report" subtitle="Review your performance and focus your next practice session."/><div className="grid gap-6 lg:grid-cols-4"><Stat label="Overall" value={`${Math.round(data.overallScore)}%`} icon={Gauge}/><Stat label="Technical" value={`${Math.round(data.technicalScore)}%`} icon={ShieldCheck}/><Stat label="Coding" value={`${Math.round(data.codingScore)}%`} icon={Sparkles}/><Stat label="HR" value={`${Math.round(data.hrScore)}%`} icon={UserRound}/></div><div className="mt-6 grid gap-6 lg:grid-cols-2"><SkillPanel title="Strengths" items={data.strengths} tone="good"/><SkillPanel title="Areas to Improve" items={data.weaknesses} tone="warn"/></div><Card className="mt-6 overflow-hidden"><div className="border-b p-5 dark:border-slate-800"><h2 className="font-semibold">Question Performance</h2></div>{data.questions.map(q => <div key={q.id} className="border-b p-5 last:border-0 dark:border-slate-800"><div className="flex items-center justify-between gap-4"><p className="font-medium">{q.question}</p><span className="font-semibold">{q.score?.toFixed(1) || 0}/10</span></div><p className="mt-2 text-sm text-slate-500">{q.feedback}</p></div>)}</Card></>
}

function useLoad(path) {
  const [state, setState] = useState({ data: null, loading: true })
  const load = () => { setState(s => ({ ...s, loading: true })); api.get(path).then(({data}) => setState({data, loading:false})).catch(error => setState({data:null, error, loading:false})) }
  useEffect(load, [path])
  return { ...state, reload: load }
}
function SkeletonGrid() { return <div className="grid gap-4 md:grid-cols-3">{[1,2,3].map(i => <div key={i} className="h-36 animate-pulse rounded-lg bg-slate-200 dark:bg-slate-800"/>)}</div> }
function err(ex) { return ex?.response?.data?.message || 'Unable to connect to server.' }
function fmt(value) { return value ? new Intl.DateTimeFormat('en', { month:'short', day:'numeric', year:'numeric' }).format(new Date(value)) : '-' }
function label(value) { return value?.replaceAll('_',' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase()) }

function App() { return <BrowserRouter><ToastProvider><AuthProvider><Routes><Route path="/login" element={<AuthPage mode="login"/>}/><Route path="/register" element={<AuthPage mode="register"/>}/><Route path="/*" element={<Protected><Shell/></Protected>}/></Routes></AuthProvider></ToastProvider></BrowserRouter> }

createRoot(document.getElementById('root')).render(<App />)

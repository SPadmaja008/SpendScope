import { useCallback, useEffect, useState } from 'react'
import { Chart as ChartJS, ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement } from 'chart.js'
import { Doughnut, Bar } from 'react-chartjs-2'
import './App.css'

ChartJS.register(ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement)
const API = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081'
const categories = ['Food', 'Bills', 'Transport', 'Shopping', 'Health', 'Entertainment', 'Other']
const wallets = ['UPI', 'CASH', 'BANK']
const today = () => new Date().toISOString().slice(0, 10)
const monthNow = () => today().slice(0, 7)
const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0))

async function csrfToken() {
  const response = await fetch(`${API}/api/auth/csrf`, { credentials: 'include' })
  if (!response.ok) throw new Error('Could not connect to the backend.')
  return response.json()
}

function App() {
  const [csrf, setCsrf] = useState(null)
  const [user, setUser] = useState(null)
  const [mode, setMode] = useState('login')
  const [auth, setAuth] = useState({ displayName: '', email: '', password: '' })
  const [page, setPage] = useState('Overview')
  const [month, setMonth] = useState(monthNow())
  const [summary, setSummary] = useState(null)
  const [expenses, setExpenses] = useState([])
  const [incomes, setIncomes] = useState([])
  const [transfers, setTransfers] = useState([])
  const [bills, setBills] = useState([])
  const [budgets, setBudgets] = useState([])
  const [filter, setFilter] = useState({ category: '', paymentMode: '', keyword: '' })
  const [expense, setExpense] = useState({ name: '', amount: '', category: 'Food', paymentMode: 'UPI', expenseDate: today(), note: '' })
  const [income, setIncome] = useState({ source: '', amount: '', paymentMode: 'BANK', incomeDate: today(), description: '' })
  const [incomeEditingId, setIncomeEditingId] = useState(null)
  const [budget, setBudget] = useState({ category: 'Food', amount: '' })
  const [bill, setBill] = useState({ name: '', amount: '', category: 'Bills', paymentMode: 'BANK', dayOfMonth: '1', note: '' })
  const [transfer, setTransfer] = useState({ fromWallet: 'BANK', toWallet: 'CASH', amount: '', transferDate: today(), note: '' })
  const [editingId, setEditingId] = useState(null)
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  const [starting, setStarting] = useState(true)

  useEffect(() => {
    (async () => {
      try {
        setCsrf(await csrfToken())
        const response = await fetch(`${API}/api/auth/me`, { credentials: 'include' })
        if (response.ok) setUser(await response.json())
      } catch (error) { setNotice(error.message) } finally { setStarting(false) }
    })()
  }, [])

  const fetchAll = useCallback(async () => {
    const query = new URLSearchParams({ month })
    if (filter.category) query.set('category', filter.category)
    if (filter.paymentMode) query.set('paymentMode', filter.paymentMode)
    if (filter.keyword) query.set('keyword', filter.keyword)
    const options = { credentials: 'include' }
    const [s, e, i, t, b, bu] = await Promise.all([
      fetch(`${API}/api/dashboard?month=${month}`, options),
      fetch(`${API}/api/expenses?${query}`, options),
      fetch(`${API}/api/incomes`, options),
      fetch(`${API}/api/transfers`, options),
      fetch(`${API}/api/recurring-bills`, options),
      fetch(`${API}/api/budgets?month=${month}`, options),
    ])
    if ([s, e, i, t, b, bu].some((r) => !r.ok)) throw new Error('Could not load account data. Check that the backend is running.')
    return { summary: await s.json(), expenses: await e.json(), incomes: await i.json(), transfers: await t.json(), bills: await b.json(), budgets: await bu.json() }
  }, [month, filter.category, filter.paymentMode, filter.keyword])
  async function loadAll() {
    const data = await fetchAll()
    setSummary(data.summary); setExpenses(data.expenses); setIncomes(data.incomes); setTransfers(data.transfers); setBills(data.bills); setBudgets(data.budgets)
  }
  useEffect(() => {
    if (!user) return
    let cancelled = false
    async function refresh() {
      try {
        const data = await fetchAll()
        if (cancelled) return
        setSummary(data.summary); setExpenses(data.expenses); setIncomes(data.incomes); setTransfers(data.transfers); setBills(data.bills); setBudgets(data.budgets)
      } catch (error) { if (!cancelled) setNotice(error.message) }
    }
    refresh()
    return () => { cancelled = true }
  }, [user, fetchAll])

  async function send(path, method, data) {
    if (!csrf) throw new Error('Security token is not ready. Reload and try again.')
    const response = await fetch(API + path, { method, credentials: 'include', headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token }, body: data === undefined ? undefined : JSON.stringify(data) })
    if (!response.ok) { const error = await response.json().catch(() => null); throw new Error(error?.message || 'Request failed.') }
    return response.status === 204 ? null : response.json()
  }
  async function submitAuth(event) {
    event.preventDefault(); setBusy(true); setNotice('')
    try {
      const registering = mode === 'register'
      const response = await fetch(`${API}/api/auth/${registering ? 'register' : 'login'}`, { method: 'POST', credentials: 'include', headers: { [csrf.headerName]: csrf.token, 'Content-Type': registering ? 'application/json' : 'application/x-www-form-urlencoded' }, body: registering ? JSON.stringify(auth) : new URLSearchParams({ email: auth.email, password: auth.password }) })
      if (!response.ok) { const err = await response.json().catch(() => null); throw new Error(err?.message || 'Sign in failed. Check your details.') }
      if (registering) { setMode('login'); setNotice('Account created. Sign in now.'); setAuth((x) => ({ ...x, password: '' })); return }
      const profile = await fetch(`${API}/api/auth/me`, { credentials: 'include' }); setUser(await profile.json()); setCsrf(await csrfToken())
    } catch (e) { setNotice(e.message) } finally { setBusy(false) }
  }
  async function submitExpense(event) {
    event.preventDefault(); setBusy(true)
    try { await send(`/api/expenses${editingId ? `/${editingId}` : ''}`, editingId ? 'PUT' : 'POST', { ...expense, amount: Number(expense.amount) }); setExpense({ name: '', amount: '', category: 'Food', paymentMode: 'UPI', expenseDate: today(), note: '' }); setEditingId(null); setNotice('Saved!'); await loadAll() } catch (e) { setNotice(e.message) } finally { setBusy(false) }
  }
  async function submitOther(event, path, data, message) { event.preventDefault(); setBusy(true); try { await send(path, 'POST', data); setNotice(message); await loadAll() } catch (e) { setNotice(e.message) } finally { setBusy(false) } }
  async function saveIncome(event) {
    event.preventDefault()
    try {
      await send(`/api/incomes${incomeEditingId ? `/${incomeEditingId}` : ''}`, incomeEditingId ? 'PUT' : 'POST', { ...income, amount: Number(income.amount) })
      setIncome({ source: '', amount: '', paymentMode: 'BANK', incomeDate: today(), description: '' })
      setIncomeEditingId(null)
      setNotice(incomeEditingId ? 'Income updated.' : 'Income saved.')
      await loadAll()
    } catch (error) { setNotice(error.message) }
  }
  async function removeIncome(id) {
    if (!window.confirm('Delete this income entry?')) return
    try { await send(`/api/incomes/${id}`, 'DELETE'); setNotice('Income deleted.'); await loadAll() }
    catch (error) { setNotice(error.message) }
  }
  async function logout() { try { await send('/api/auth/logout', 'POST'); setUser(null); setSummary(null); setNotice('Signed out.'); setCsrf(await csrfToken()) } catch (e) { setNotice(e.message) } }
  async function removeExpense(id) { if (!window.confirm('Delete this expense?')) return; try { await send(`/api/expenses/${id}`, 'DELETE'); setNotice('Expense deleted.'); await loadAll() } catch (e) { setNotice(e.message) } }
  async function runBill(id) { try { await send(`/api/recurring-bills/${id}/run`, 'POST'); setNotice('Recurring bill added to expenses.'); await loadAll() } catch (e) { setNotice(e.message) } }
  async function exportCsv() { try { const r = await fetch(`${API}/api/expenses/export.csv`, { credentials: 'include' }); if (!r.ok) throw new Error('Could not export CSV.'); const blob = await r.blob(); const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'expense-tracker.csv'; a.click(); URL.revokeObjectURL(a.href) } catch (e) { setNotice(e.message) } }
  async function importCsv(event) { const file = event.target.files?.[0]; if (!file) return; try { const r = await fetch(`${API}/api/expenses/import.csv`, { method: 'POST', credentials: 'include', headers: { [csrf.headerName]: csrf.token, 'Content-Type': 'text/plain' }, body: await file.text() }); if (!r.ok) throw new Error('CSV import failed. Use columns name,amount,category,expenseDate,paymentMode,note.'); const data = await r.json(); setNotice(`Imported ${data.importedRows} expense rows.`); await loadAll() } catch (e) { setNotice(e.message) } event.target.value = '' }

  if (starting) return <main className="auth-layout"><p>Connecting to Expense Tracker…</p></main>
  if (!user) return <main className="auth-layout"><section className="auth-card"><p className="eyebrow">PERSONAL FINANCE</p><h1>Expense Tracker</h1><p>Keep your monthly money clear and organized.</p><div className="mode-switch"><button onClick={() => setMode('login')}>Sign in</button><button onClick={() => setMode('register')}>Create account</button></div><form onSubmit={submitAuth}>{mode === 'register' && <Field label="Name"><input required value={auth.displayName} onChange={(e) => setAuth({ ...auth, displayName: e.target.value })} /></Field>}<Field label="Email"><input type="email" required value={auth.email} onChange={(e) => setAuth({ ...auth, email: e.target.value })} /></Field><Field label="Password"><input type="password" minLength="12" required value={auth.password} onChange={(e) => setAuth({ ...auth, password: e.target.value })} /></Field><button disabled={busy || !csrf}>{busy ? 'Please wait…' : mode === 'register' ? 'Create account' : 'Sign in'}</button></form><p role="status">{notice}</p></section></main>

  const chartColors = ['#7294b5', '#9bb2c8', '#526d88', '#c8a66a', '#8a9876', '#9b7e91', '#68747f']
  const doughnutData = { labels: (summary?.expensesByCategory || []).map((x) => x.category), datasets: [{ data: (summary?.expensesByCategory || []).map((x) => Number(x.amount)), backgroundColor: chartColors, borderWidth: 0 }] }
  const barData = { labels: [month], datasets: [{ label: 'Income', data: [Number(summary?.totalIncome || 0)], backgroundColor: '#8a9876' }, { label: 'Expenses', data: [Number(summary?.totalExpenses || 0)], backgroundColor: '#7294b5' }] }
  return <main className="app">
    <header className="page-header"><div><p className="eyebrow">PERSONAL FINANCE</p><h1>Expense Tracker</h1><p>Welcome, {user.displayName}</p></div><label className="month-picker">Month<input type="month" value={month} onChange={(e) => setMonth(e.target.value)} /></label><button onClick={logout}>Log out</button></header>
    <nav className="nav-tabs">{['Overview', 'Expenses', 'Budgets', 'Income', 'Wallets', 'Recurring'].map((item) => <button className={page === item ? 'active' : ''} onClick={() => setPage(item)} key={item}>{item}</button>)}</nav>
    <p className="notice" role="status">{notice}</p>
    {page === 'Overview' && <><section className="summary-grid">{[['Spent this month', money(summary?.totalExpenses)], ['Income this month', money(summary?.totalIncome)], ['Net', money(summary?.net)]].map(([label, value]) => <article className="panel" key={label}><p>{label}</p><strong>{value}</strong></article>)}</section><section className="summary-grid"><article className="panel chart-panel"><h2>Spending by category</h2>{summary?.expensesByCategory?.length ? <Doughnut data={doughnutData} options={{ plugins: { legend: { position: 'bottom', labels: { color: '#d6dbe1' } } }, maintainAspectRatio: false }} /> : <p>No expense data for this month.</p>}</article><article className="panel chart-panel"><h2>Income and expenses</h2><Bar data={barData} options={{ scales: { x: { ticks: { color: '#a4adb8' }, grid: { display: false } }, y: { ticks: { color: '#a4adb8' }, grid: { color: '#30353b' } } }, plugins: { legend: { labels: { color: '#d6dbe1' } } }, maintainAspectRatio: false }} /></article></section><section className="panel"><h2>Wallet balances</h2><div className="wallet-grid">{Object.entries(summary?.walletBalances || {}).map(([name, value]) => <article className="wallet-card" key={name}><p>{name}</p><strong>{money(value)}</strong></article>)}</div></section><section className="panel"><h2>Budget check</h2>{budgets.length ? budgets.map((b) => <BudgetRow key={b.id} budget={b} />) : <p>No budgets set for this month.</p>}</section></>}
    {page === 'Expenses' && <section className="panel"><div className="page-header"><h2>Expenses</h2><div className="button-row"><button onClick={exportCsv}>Export CSV</button><label className="file-button">Import CSV<input type="file" accept=".csv,text/csv" onChange={importCsv} /></label><button onClick={() => { setEditingId(null); setExpense({ name: '', amount: '', category: 'Food', paymentMode: 'UPI', expenseDate: today(), note: '' }) }}>New expense</button></div></div><form className="form-grid" onSubmit={submitExpense}><Field label="Name"><input required value={expense.name} onChange={(e) => setExpense({ ...expense, name: e.target.value })} /></Field><Field label="Amount"><input type="number" min="0.01" step="0.01" required value={expense.amount} onChange={(e) => setExpense({ ...expense, amount: e.target.value })} /></Field><Field label="Category"><select value={expense.category} onChange={(e) => setExpense({ ...expense, category: e.target.value })}>{categories.map((c) => <option key={c}>{c}</option>)}</select></Field><Field label="Wallet"><select value={expense.paymentMode} onChange={(e) => setExpense({ ...expense, paymentMode: e.target.value })}>{wallets.map((w) => <option key={w}>{w}</option>)}</select></Field><Field label="Date"><input type="date" required value={expense.expenseDate} onChange={(e) => setExpense({ ...expense, expenseDate: e.target.value })} /></Field><Field label="Note"><input value={expense.note} onChange={(e) => setExpense({ ...expense, note: e.target.value })} /></Field><button disabled={busy}>{editingId ? 'Update expense' : 'Add expense'}</button></form><div className="filter-row"><input placeholder="Search keyword" value={filter.keyword} onChange={(e) => setFilter({ ...filter, keyword: e.target.value })} /><select value={filter.category} onChange={(e) => setFilter({ ...filter, category: e.target.value })}><option value="">All categories</option>{categories.map((c) => <option key={c}>{c}</option>)}</select><select value={filter.paymentMode} onChange={(e) => setFilter({ ...filter, paymentMode: e.target.value })}><option value="">All wallets</option>{wallets.map((w) => <option key={w}>{w}</option>)}</select></div>{expenses.length ? expenses.map((x) => <article className="expense-row" key={x.id}><div><strong>{x.name}</strong><p>{x.category} · {x.paymentMode} · {x.expenseDate}</p>{x.note && <p>{x.note}</p>}</div><strong>{money(x.amount)}</strong><div className="expense-actions"><button onClick={() => { setExpense({ name: x.name, amount: x.amount, category: x.category, paymentMode: x.paymentMode || 'CASH', expenseDate: x.expenseDate, note: x.note || '' }); setEditingId(x.id) }}>Edit</button><button onClick={() => removeExpense(x.id)}>Delete</button></div></article>) : <p>No matching expenses found.</p>}</section>}
    {page === 'Budgets' && <section className="panel"><h2>Monthly category budgets</h2><form className="form-grid" onSubmit={(e) => submitOther(e, '/api/budgets', { category: budget.category, amount: Number(budget.amount), monthStart: `${month}-01` }, 'Budget saved.')}><Field label="Category"><select value={budget.category} onChange={(e) => setBudget({ ...budget, category: e.target.value })}>{categories.map((c) => <option key={c}>{c}</option>)}</select></Field><Field label="Monthly limit"><input type="number" min="1" step="0.01" required value={budget.amount} onChange={(e) => setBudget({ ...budget, amount: e.target.value })} /></Field><button disabled={busy}>Save budget</button></form>{budgets.map((b) => <BudgetRow key={b.id} budget={b} />)}</section>}
    {page === 'Income' && <section className="panel"><h2>Income</h2><form className="form-grid" onSubmit={saveIncome}><Field label="Source"><input required value={income.source} onChange={(e) => setIncome({ ...income, source: e.target.value })} /></Field><Field label="Amount"><input type="number" min="0.01" step="0.01" required value={income.amount} onChange={(e) => setIncome({ ...income, amount: e.target.value })} /></Field><Field label="Wallet"><select value={income.paymentMode} onChange={(e) => setIncome({ ...income, paymentMode: e.target.value })}>{wallets.map((w) => <option key={w}>{w}</option>)}</select></Field><Field label="Date"><input type="date" value={income.incomeDate} onChange={(e) => setIncome({ ...income, incomeDate: e.target.value })} /></Field><button disabled={busy}>{incomeEditingId ? 'Update income' : 'Add income'}</button>{incomeEditingId && <button type="button" onClick={() => { setIncomeEditingId(null); setIncome({ source: '', amount: '', paymentMode: 'BANK', incomeDate: today(), description: '' }) }}>Cancel</button>}</form>{incomes.length ? incomes.map((x) => <article className="expense-row" key={x.id}><span>{x.source} · {x.paymentMode} · {x.incomeDate}</span><strong>{money(x.amount)}</strong><div className="expense-actions"><button onClick={() => { setIncome({ source: x.source, amount: String(x.amount), paymentMode: x.paymentMode || 'BANK', incomeDate: x.incomeDate, description: x.description || '' }); setIncomeEditingId(x.id) }}>Edit</button><button onClick={() => removeIncome(x.id)}>Delete</button></div></article>) : <p>No income entries yet.</p>}</section>}
    {page === 'Wallets' && <section className="panel"><h2>Wallet balances</h2><div className="wallet-grid">{Object.entries(summary?.walletBalances || {}).map(([name, value]) => <article className="wallet-card" key={name}><p>{name}</p><strong>{money(value)}</strong></article>)}</div><h2 className="section-gap">Transfer between wallets</h2><form className="form-grid" onSubmit={(e) => submitOther(e, '/api/transfers', { ...transfer, amount: Number(transfer.amount) }, 'Transfer recorded. It is not counted as spending.')}><Field label="From"><select value={transfer.fromWallet} onChange={(e) => setTransfer({ ...transfer, fromWallet: e.target.value })}>{wallets.map((w) => <option key={w}>{w}</option>)}</select></Field><Field label="To"><select value={transfer.toWallet} onChange={(e) => setTransfer({ ...transfer, toWallet: e.target.value })}>{wallets.map((w) => <option key={w}>{w}</option>)}</select></Field><Field label="Amount"><input type="number" min="0.01" step="0.01" required value={transfer.amount} onChange={(e) => setTransfer({ ...transfer, amount: e.target.value })} /></Field><Field label="Date"><input type="date" value={transfer.transferDate} onChange={(e) => setTransfer({ ...transfer, transferDate: e.target.value })} /></Field><Field label="Note"><input value={transfer.note} onChange={(e) => setTransfer({ ...transfer, note: e.target.value })} /></Field><button disabled={busy}>Record transfer</button></form>{transfers.map((x) => <article className="expense-row" key={x.id}><span>{x.fromWallet} to {x.toWallet} · {x.transferDate}</span><strong>{money(x.amount)}</strong></article>)}</section>}
    {page === 'Recurring' && <section className="panel"><h2>Recurring bills</h2><p>Set a monthly bill and use Run now to add it immediately.</p><form className="form-grid" onSubmit={(e) => submitOther(e, '/api/recurring-bills', { ...bill, amount: Number(bill.amount), dayOfMonth: Number(bill.dayOfMonth) }, 'Recurring bill saved.')}><Field label="Bill name"><input required value={bill.name} onChange={(e) => setBill({ ...bill, name: e.target.value })} /></Field><Field label="Amount"><input type="number" min="0.01" step="0.01" required value={bill.amount} onChange={(e) => setBill({ ...bill, amount: e.target.value })} /></Field><Field label="Category"><select value={bill.category} onChange={(e) => setBill({ ...bill, category: e.target.value })}>{categories.map((c) => <option key={c}>{c}</option>)}</select></Field><Field label="Wallet"><select value={bill.paymentMode} onChange={(e) => setBill({ ...bill, paymentMode: e.target.value })}>{wallets.map((w) => <option key={w}>{w}</option>)}</select></Field><Field label="Day each month"><input type="number" min="1" max="28" value={bill.dayOfMonth} onChange={(e) => setBill({ ...bill, dayOfMonth: e.target.value })} /></Field><Field label="Note"><input value={bill.note} onChange={(e) => setBill({ ...bill, note: e.target.value })} /></Field><button disabled={busy}>Save recurring bill</button></form>{bills.length ? bills.map((x) => <article className="expense-row" key={x.id}><div><strong>{x.name}</strong><p>{x.category} · day {x.dayOfMonth} · {x.paymentMode}</p></div><strong>{money(x.amount)}</strong><button onClick={() => runBill(x.id)}>Run now</button></article>) : <p>No recurring bills set up.</p>}</section>}
  </main>
}
function Field({ label, children }) { return <label>{label}{children}</label> }
function BudgetRow({ budget }) { const percent = Math.min(100, Number(budget.percent || 0)); return <article className={`budget-row ${budget.status?.toLowerCase()}`}><div className="budget-copy"><strong>{budget.category}</strong><span>{money(budget.spent)} of {money(budget.limit)} · {Number(budget.percent || 0).toFixed(0)}%</span></div><div className="progress-track"><div className="progress-fill" style={{ width: `${percent}%` }} /></div><small>{budget.status === 'OVER' ? 'Over budget' : budget.status === 'WARNING' ? 'Near 80% of budget' : 'Within budget'}</small></article> }
export default App





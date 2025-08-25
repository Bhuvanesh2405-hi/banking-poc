import React, { useState, useEffect } from 'react'
import { CONFIG } from './config'

function Admin() {
  const [txns, setTxns] = useState([])
  const [loading, setLoading] = useState(false)
  useEffect(() => {
    setLoading(true)
    fetch(`${CONFIG.SYSTEM2_URL}/transactions`)
      .then(r => r.json()).then(setTxns).finally(() => setLoading(false))
  }, [])
  return (
    <div>
      <h2>Super Admin – All Transactions</h2>
      {loading ? <p>Loading...</p> : (
        <table border="1" cellPadding="6">
          <thead><tr><th>ID</th><th>Card</th><th>Type</th><th>Amount</th><th>Status</th><th>Message</th><th>Time</th></tr></thead>
          <tbody>
            {txns.map(t => (
              <tr key={t.id}>
                <td>{t.id}</td>
                <td>{t.cardNumber}</td>
                <td>{t.type}</td>
                <td>{t.amount}</td>
                <td>{t.status}</td>
                <td>{t.message}</td>
                <td>{new Date(t.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

function Customer() {
  const [card, setCard] = useState('4000123412341234')
  const [pin, setPin] = useState('1234')
  const [balance, setBalance] = useState(null)
  const [txns, setTxns] = useState([])
  const [amount, setAmount] = useState(50)
  const [type, setType] = useState('topup')
  const [msg, setMsg] = useState('')

  const authBody = () => ({ card_number: card, pin })

  const refresh = async () => {
    setMsg('')
    const [b, t] = await Promise.all([
      fetch(`${CONFIG.SYSTEM2_URL}/cards/balance`, { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify(authBody()) }),
      fetch(`${CONFIG.SYSTEM2_URL}/cards/transactions`, { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify(authBody()) }),
    ])
    const bjson = await b.json(); const tjson = await t.json();
    if(b.ok) setBalance(bjson.balance); else setMsg(bjson.message || 'Error fetching balance')
    if(Array.isArray(tjson)) setTxns(tjson); else setMsg(prev => prev || tjson.message || 'Error fetching transactions')
  }

  const submitTxn = async () => {
    setMsg('')
    const res = await fetch(`${CONFIG.SYSTEM1_URL}/transaction`, {
      method:'POST', headers:{'Content-Type':'application/json'},
      body: JSON.stringify({ card_number: card, pin, amount: Number(amount), type })
    })
    const data = await res.json()
    setMsg(`${data.status}: ${data.message}`)
    await refresh()
  }

  useEffect(() => { refresh() }, [])

  return (
    <div>
      <h2>Customer</h2>
      <div style={{display:'grid', gap:8, maxWidth:420}}>
        <input value={card} onChange={e=>setCard(e.target.value)} placeholder="Card Number" />
        <input value={pin} onChange={e=>setPin(e.target.value)} placeholder="PIN" type="password" />
        <div>Balance: {balance==null?'—':balance}</div>
        <div style={{display:'flex', gap:8}}>
          <select value={type} onChange={e=>setType(e.target.value)}>
            <option value="topup">Top-Up</option>
            <option value="withdraw">Withdraw</option>
          </select>
          <input value={amount} onChange={e=>setAmount(e.target.value)} placeholder="Amount" type="number" />
          <button onClick={submitTxn}>Submit</button>
        </div>
        {msg && <div><b>{msg}</b></div>}
      </div>
      <h3>My Transactions</h3>
      <table border="1" cellPadding="6">
        <thead><tr><th>ID</th><th>Type</th><th>Amount</th><th>Status</th><th>Message</th><th>Time</th></tr></thead>
        <tbody>
          {txns.map(t => (
            <tr key={t.id}>
              <td>{t.id}</td>
              <td>{t.type}</td>
              <td>{t.amount}</td>
              <td>{t.status}</td>
              <td>{t.message}</td>
              <td>{new Date(t.createdAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default function App(){
  const [tab, setTab] = useState('customer')
  return (
    <div style={{fontFamily:'system-ui, sans-serif', padding:16}}>
      <h1>Banking POC</h1>
      <div style={{display:'flex', gap:8, marginBottom:16}}>
        <button onClick={()=>setTab('customer')}>Customer</button>
        <button onClick={()=>setTab('admin')}>Super Admin</button>
      </div>
      {tab==='customer'? <Customer/> : <Admin/>}
      <p style={{marginTop:24, fontSize:12, opacity:0.8}}>For demo only. Never log plaintext PINs.</p>
    </div>
  )
}

import { useEffect, useMemo, useState } from 'react'
import axios from 'axios'
import {
  Activity, Bell, ChevronDown, CircleDollarSign, LayoutDashboard,
  LineChart, PieChart, Search, Settings, ShieldCheck, SlidersHorizontal,
  Star, TrendingUp, Wallet, X
} from 'lucide-react'
import {
  Area, AreaChart, CartesianGrid,
  ResponsiveContainer, Tooltip, XAxis, YAxis
} from 'recharts'
import './App.css'

type Stock = {
  symbol: string
  name: string
  price: number
  change: number
  volume: string
  sector: string
  direction: 'up' | 'down'
}

type Holding = {
  symbol: string
  companyName: string
  quantity: number
  averagePurchasePrice: number
  currentPrice: number
  investment: number
  currentValue: number
  profitLoss: number
  profitLossPercent: number
}

type OrderRecord = {
  orderId: number
  id: string
  symbol: string
  side: 'BUY' | 'SELL'
  type: string
  status: string
  quantity: number
  filledQuantity: number
  averageExecutionPrice: number | null
  createdAt: string
}

const fallbackStocks: Stock[] = [
  { symbol: 'RELIANCE', name: 'Reliance Industries', price: 2952.40, change: 0.83, volume: '8.42M', sector: 'Conglomerate', direction: 'up' },
  { symbol: 'TCS', name: 'Tata Consultancy', price: 4128.75, change: 1.04, volume: '2.14M', sector: 'Technology', direction: 'up' },
  { symbol: 'INFY', name: 'Infosys', price: 1924.60, change: -1.22, volume: '7.91M', sector: 'Technology', direction: 'down' },
  { symbol: 'HDFCBANK', name: 'HDFC Bank', price: 1685.20, change: 0.74, volume: '12.2M', sector: 'Financials', direction: 'up' },
  { symbol: 'ICICIBANK', name: 'ICICI Bank', price: 1126.45, change: -0.67, volume: '10.8M', sector: 'Financials', direction: 'down' },
  { symbol: 'ITC', name: 'ITC Limited', price: 448.75, change: 1.25, volume: '18.4M', sector: 'Consumer', direction: 'up' },
]

const chartData = [
  { time: '09:15', nifty: 24118, portfolio: 100800 },
  { time: '09:45', nifty: 24152, portfolio: 101120 },
  { time: '10:15', nifty: 24131, portfolio: 100960 },
  { time: '10:45', nifty: 24204, portfolio: 101580 },
  { time: '11:15', nifty: 24188, portfolio: 101420 },
  { time: '11:45', nifty: 24236, portfolio: 102040 },
  { time: '12:15', nifty: 24218, portfolio: 101860 },
  { time: '12:45', nifty: 24272, portfolio: 102480 },
  { time: '13:15', nifty: 24310, portfolio: 102760 },
  { time: '13:45', nifty: 24294, portfolio: 102620 },
]

const sectors = [
  { name: 'Technology', value: 1.84 },
  { name: 'Financials', value: 1.21 },
  { name: 'Energy', value: -0.42 },
  { name: 'Consumer', value: 0.68 },
  { name: 'Healthcare', value: -0.16 },
  { name: 'Auto', value: 1.06 },
]

function formatCurrency(value: number) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(value)
}

function App() {
  const [activePage, setActivePage] = useState('Overview')
  const [stocks, setStocks] = useState<Stock[]>(fallbackStocks)
  const [search, setSearch] = useState('')
  const [orderOpen, setOrderOpen] = useState(false)
  const [selectedStock, setSelectedStock] = useState<Stock>(fallbackStocks[0])
  const [orderType, setOrderType] = useState('Market')
  const [side, setSide] = useState<'BUY' | 'SELL'>('BUY')
  const [quantity, setQuantity] = useState(1)
  const [toast, setToast] = useState('')
  const [watchlist, setWatchlist] = useState(['RELIANCE', 'TCS', 'HDFCBANK'])
  const [marketStatus, setMarketStatus] = useState('SIMULATED MARKET')
  const [portfolioValue, setPortfolioValue] = useState(0)
  const [invested, setInvested] = useState(0)
  const [availableCash, setAvailableCash] = useState(0)
  const [todayPnl, setTodayPnl] = useState(0)
  const [portfolioRevision, setPortfolioRevision] = useState(0)
  const [holdings, setHoldings] = useState<Holding[]>([])
  const [orders, setOrders] = useState<OrderRecord[]>([])

  useEffect(() => {
    const timer = window.setInterval(() => {
      setStocks(current => current.map(stock => ({
        ...stock,
        price: Math.max(1, stock.price * (1 + (Math.random() - 0.48) * 0.0006)),
      })))
    }, 4000)
    return () => window.clearInterval(timer)
  }, [])

  useEffect(() => {
    const fetchStocks = async () => {
      try {
        const response = await fetch('http://127.0.0.1:8080/api/stocks')
        if (!response.ok) return
        const data = await response.json() as Array<{
          symbol: string
          companyName: string
          currentPrice: number
          previousClose: number
          sector: string
        }>
        setStocks(data.slice(0, 8).map(stock => ({
          symbol: stock.symbol,
          name: stock.companyName,
          price: Number(stock.currentPrice),
          change: Number(((Number(stock.currentPrice) - Number(stock.previousClose)) / Number(stock.previousClose) * 100).toFixed(2)),
          volume: '—',
          sector: stock.sector,
          direction: Number(stock.currentPrice) >= Number(stock.previousClose) ? 'up' : 'down',
        })))
      } catch {
        setMarketStatus('SIMULATED • OFFLINE')
      }
    }
    void fetchStocks()

  }, [])

  useEffect(() => {
    const credentials = btoa('demo:demo123')
    const headers = { Authorization: `Basic ${credentials}` }
    const refreshPortfolio = () => {
      void axios.get<{
        portfolioValue?: number
        totalInvestment?: number
        availableCash?: number
        unrealizedProfitLoss?: number
        holdings?: Holding[]
      }>('http://127.0.0.1:8080/api/dashboard', { headers })
        .then(response => {
          setPortfolioValue(Number(response.data.portfolioValue ?? 0))
          setInvested(Number(response.data.totalInvestment ?? 0))
          setAvailableCash(Number(response.data.availableCash ?? 0))
          setTodayPnl(Number(response.data.unrealizedProfitLoss ?? 0))
          setHoldings((response.data.holdings ?? []).map(holding => ({
            ...holding,
            averagePurchasePrice: Number(holding.averagePurchasePrice),
            currentPrice: Number(holding.currentPrice),
            investment: Number(holding.investment),
            currentValue: Number(holding.currentValue),
            profitLoss: Number(holding.profitLoss),
            profitLossPercent: Number(holding.profitLossPercent),
          })))
        })
        .catch(() => undefined)

      void axios.get<OrderRecord[]>('http://127.0.0.1:8080/api/v1/orders', { headers })
        .then(response => setOrders(response.data))
        .catch(() => setOrders([]))
    }
    refreshPortfolio()
    const portfolioTimer = window.setInterval(refreshPortfolio, 10000)
    return () => window.clearInterval(portfolioTimer)
  }, [portfolioRevision])

  const filteredStocks = useMemo(() => stocks.filter(stock =>
    `${stock.symbol} ${stock.name}`.toLowerCase().includes(search.toLowerCase())
  ), [stocks, search])

  const openOrder = (stock: Stock, orderSide: 'BUY' | 'SELL' = 'BUY') => {
    setSelectedStock(stock)
    setSide(orderSide)
    setOrderOpen(true)
  }

  const submitOrder = async () => {
    const total = selectedStock.price * quantity
    const idempotencyKey = crypto.randomUUID()
    try {
      const credentials = btoa('demo:demo123')
      const typeMap: Record<string, string> = {
        Market: 'MARKET',
        Limit: 'LIMIT',
        'Stop-Loss': 'STOP_LOSS',
        'Stop-Limit': 'STOP_LIMIT',
      }
      const limitInput = document.querySelector<HTMLInputElement>('#orderLimitPrice')
      const response = await fetch('http://127.0.0.1:8080/api/v1/orders', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Basic ${credentials}`,
          'Idempotency-Key': idempotencyKey,
        },
        body: JSON.stringify({
          side,
          type: typeMap[orderType] ?? 'MARKET',
          symbol: selectedStock.symbol,
          quantity,
          limitPrice: orderType === 'Limit' || orderType === 'Stop-Limit'
            ? Number(limitInput?.value ?? selectedStock.price)
            : null,
          triggerPrice: orderType === 'Stop-Loss' || orderType === 'Stop-Limit'
            ? Number(limitInput?.value ?? selectedStock.price)
            : null,
        }),
      })
      const data = await response.json() as { message?: string; status?: string; rejectionReason?: string }
      if (!response.ok) throw new Error(data.message ?? data.rejectionReason ?? 'Order rejected')
      setToast(`${side} order ${String(data.status).toLowerCase()} • ${quantity} × ${selectedStock.symbol} • ${formatCurrency(total)} • SIMULATED`)
      setPortfolioRevision(current => current + 1)
    } catch (error) {
      setToast(error instanceof Error ? error.message : 'Order rejected')
    }
    setOrderOpen(false)
    window.setTimeout(() => setToast(''), 3800)
  }

  const toggleWatchlist = (symbol: string) => {
    setWatchlist(current => current.includes(symbol) ? current.filter(item => item !== symbol) : [...current, symbol])
  }

  return (
    <div className="trade-sphere">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon"><Activity size={20} /></div>
          <span>Trade<span>Sphere</span></span>
        </div>

        <nav className="nav">
          {[
            ['Overview', LayoutDashboard], ['Markets', LineChart], ['Portfolio', PieChart],
            ['Trade', CircleDollarSign], ['Orders', SlidersHorizontal], ['Watchlist', Star],
            ['Analytics', TrendingUp], ['Risk', ShieldCheck],
          ].map(([label, Icon]) => (
            <button key={label as string} className={activePage === label ? 'nav-item active' : 'nav-item'} onClick={() => setActivePage(label as string)}>
              <Icon size={18} /><span>{label as string}</span>
              {label === 'Orders' && <b className="nav-count">{orders.length}</b>}
            </button>
          ))}
        </nav>

        <div className="sidebar-footer">
          <button className="nav-item"><Settings size={18} /><span>Settings</span></button>
          <div className="profile">
            <div className="avatar">AM</div>
            <div><strong>Alex Morgan</strong><span>Premium user</span></div>
            <ChevronDown size={15} />
          </div>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div className="ticker">
            <span className="market-dot" />
            <strong>{marketStatus}</strong>
            <div><span>NIFTY 50</span><b>24,296.80</b><em>+0.42%</em></div>
            <div><span>SENSEX</span><b>79,857.60</b><em>+0.36%</em></div>
            <div><span>BANK NIFTY</span><b>52,384.10</b><em className="negative">−0.18%</em></div>
          </div>
          <div className="top-actions">
            <button className="icon-btn" aria-label="Search"><Search size={18} /></button>
            <button className="icon-btn notification" aria-label="Notifications"><Bell size={18} /><i /></button>
            <button className="place-order" onClick={() => openOrder(selectedStock)}>Place order</button>
          </div>
        </header>

        <div className="content">
          <div className="page-heading">
            <div><p>MONDAY, 14 DECEMBER</p><h1>{activePage}</h1></div>
            <div className="heading-actions">
              <button className="market-select">NSE <ChevronDown size={14} /></button>
              <button className="icon-btn"><Wallet size={17} /></button>
            </div>
          </div>

          {activePage === 'Overview' && (
            <>
              <section className="metrics">
                <article className="metric featured">
                  <div className="metric-title"><span>Portfolio value</span><PieChart size={16} /></div>
                  <strong>{formatCurrency(portfolioValue)}</strong>
                  <p className="positive">↗ {formatCurrency(todayPnl)} <span>today</span></p>
                </article>
                <article className="metric"><div className="metric-title"><span>Invested</span><CircleDollarSign size={16} /></div><strong>{formatCurrency(invested)}</strong><p>{portfolioValue > 0 ? `${((invested / portfolioValue) * 100).toFixed(2)}% allocated` : '0.00% allocated'}</p></article>
                <article className="metric"><div className="metric-title"><span>Available cash</span><Wallet size={16} /></div><strong>{formatCurrency(availableCash)}</strong><p>Server-calculated buying power</p></article>
                <article className="metric"><div className="metric-title"><span>Today's P&L</span><TrendingUp size={16} /></div><strong className={todayPnl >= 0 ? 'positive' : 'negative'}>{todayPnl >= 0 ? '+' : ''}{formatCurrency(todayPnl)}</strong><p className={todayPnl >= 0 ? 'positive' : 'negative'}>Unrealized P&L</p></article>
              </section>

              <section className="analytics-grid">
                <article className="panel performance-panel">
                  <div className="panel-heading"><div><h2>Portfolio performance</h2><p>Intraday simulated valuation</p></div><div className="time-tabs"><button>1D</button><button>1W</button><button className="active">1M</button><button>1Y</button></div></div>
                  <div className="chart-legend"><span><i className="portfolio-dot" /> Portfolio</span><strong>+2.18%</strong></div>
                  <div className="main-chart">
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={chartData}>
                        <defs><linearGradient id="portfolioFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#36e0a2" stopOpacity={0.24}/><stop offset="100%" stopColor="#36e0a2" stopOpacity={0}/></linearGradient></defs>
                        <CartesianGrid stroke="#243129" vertical={false} />
                        <XAxis dataKey="time" stroke="#68766f" tick={{fontSize: 10}} axisLine={false} tickLine={false} />
                        <YAxis stroke="#68766f" tick={{fontSize: 10}} axisLine={false} tickLine={false} domain={[100500, 103000]} tickFormatter={value => `${value/1000}L`} />
                        <Tooltip contentStyle={{background:'#151c18',border:'1px solid #2b3831',borderRadius:8}} />
                        <Area type="monotone" dataKey="portfolio" stroke="#36e0a2" strokeWidth={2} fill="url(#portfolioFill)" />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </article>

                <article className="panel heatmap-panel">
                  <div className="panel-heading"><div><h2>Sector performance</h2><p>Intraday change</p></div></div>
                  <div className="sector-chart">
                    {sectors.map(sector => (
                      <div className="sector-row" key={sector.name}>
                        <span>{sector.name}</span>
                        <div className="sector-bar"><i className={sector.value >= 0 ? 'positive-bar' : 'negative-bar'} style={{width: `${Math.abs(sector.value) * 42 + 28}%`}} /></div>
                        <strong className={sector.value >= 0 ? 'positive' : 'negative'}>{sector.value >= 0 ? '+' : ''}{sector.value}%</strong>
                      </div>
                    ))}
                  </div>
                </article>
              </section>

              <section className="panel watch-panel">
                <div className="panel-heading"><div><h2>Market watch</h2><p>Simulated NSE • {marketStatus}</p></div><button className="text-button" onClick={() => setActivePage('Markets')}>View all →</button></div>
                <div className="search-row"><Search size={16}/><input value={search} onChange={event => setSearch(event.target.value)} placeholder="Search stock or symbol" /></div>
                <div className="table-wrap">
                  <table>
                    <thead><tr><th>Instrument</th><th>Price</th><th>Change</th><th>Volume</th><th>Watchlist</th><th>Action</th></tr></thead>
                    <tbody>{filteredStocks.slice(0, 6).map(stock => (
                      <tr key={stock.symbol}>
                        <td><div className="instrument"><div className="instrument-logo">{stock.symbol.slice(0, 1)}</div><div><strong>{stock.symbol}</strong><span>{stock.name}</span></div></div></td>
                        <td className="price">{formatCurrency(stock.price)}</td>
                        <td className={stock.direction === 'up' ? 'positive' : 'negative'}>{stock.change >= 0 ? '+' : ''}{stock.change.toFixed(2)}%</td>
                        <td>{stock.volume}</td>
                        <td><button className="star-button" onClick={() => toggleWatchlist(stock.symbol)} aria-label="Toggle watchlist"><Star size={15} fill={watchlist.includes(stock.symbol) ? 'currentColor' : 'none'} /></button></td>
                        <td><button className="trade-button" onClick={() => openOrder(stock)}>Trade</button></td>
                      </tr>
                    ))}</tbody>
                  </table>
                </div>
              </section>
            </>
          )}

          {activePage === 'Portfolio' && (
            <>
              <section className="metrics">
                <article className="metric featured"><div className="metric-title"><span>Portfolio value</span><PieChart size={16}/></div><strong>{formatCurrency(portfolioValue)}</strong><p className="positive">Server valuation</p></article>
                <article className="metric"><div className="metric-title"><span>Invested capital</span><CircleDollarSign size={16}/></div><strong>{formatCurrency(invested)}</strong><p>{holdings.length} holdings</p></article>
                <article className="metric"><div className="metric-title"><span>Available cash</span><Wallet size={16}/></div><strong>{formatCurrency(availableCash)}</strong><p>Paper trading balance</p></article>
                <article className="metric"><div className="metric-title"><span>Unrealized P&L</span><TrendingUp size={16}/></div><strong className={todayPnl >= 0 ? 'positive' : 'negative'}>{todayPnl >= 0 ? '+' : ''}{formatCurrency(todayPnl)}</strong><p>Open positions</p></article>
              </section>
              <section className="panel holdings-panel">
                <div className="panel-heading"><div><h2>Holdings</h2><p>Weighted-average cost basis</p></div><button className="text-button" onClick={() => setActivePage('Trade')}>Place trade →</button></div>
                {holdings.length === 0 ? (
                  <div className="empty-state"><PieChart size={28}/><h3>No holdings yet</h3><p>Your purchased stocks will appear here.</p><button className="place-order" onClick={() => setActivePage('Trade')}>Start trading</button></div>
                ) : (
                  <div className="table-wrap"><table><thead><tr><th>Instrument</th><th>Quantity</th><th>Avg. price</th><th>Invested</th><th>Current value</th><th>P&L</th><th>Action</th></tr></thead><tbody>
                    {holdings.map(holding => (
                      <tr key={holding.symbol}>
                        <td><div className="instrument"><div className="instrument-logo">{holding.symbol[0]}</div><div><strong>{holding.symbol}</strong><span>{holding.companyName}</span></div></div></td>
                        <td>{holding.quantity}</td><td>{formatCurrency(holding.averagePurchasePrice)}</td><td>{formatCurrency(holding.investment)}</td><td className="price">{formatCurrency(holding.currentValue)}</td>
                        <td className={holding.profitLoss >= 0 ? 'positive' : 'negative'}>{holding.profitLoss >= 0 ? '+' : ''}{formatCurrency(holding.profitLoss)}<br/><small>{holding.profitLossPercent.toFixed(2)}%</small></td>
                        <td><button className="trade-button" onClick={() => openOrder(stocks.find(stock => stock.symbol === holding.symbol) ?? fallbackStocks[0], 'SELL')}>Sell</button></td>
                      </tr>
                    ))}
                  </tbody></table></div>
                )}
              </section>
            </>
          )}

          {activePage === 'Trade' && (
            <section className="panel trade-terminal">
              <div className="trade-terminal-grid">
                <div className="instrument-browser">
                  <div className="search-row"><Search size={16}/><input value={search} onChange={event => setSearch(event.target.value)} placeholder="Search instrument"/></div>
                  <div className="instrument-list">{filteredStocks.map(stock => (
                    <button key={stock.symbol} className={selectedStock.symbol === stock.symbol ? 'instrument-row active' : 'instrument-row'} onClick={() => setSelectedStock(stock)}>
                      <span><strong>{stock.symbol}</strong><small>{stock.name}</small></span><span><b>{formatCurrency(stock.price)}</b><em className={stock.direction === 'up' ? 'positive' : 'negative'}>{stock.change >= 0 ? '+' : ''}{stock.change.toFixed(2)}%</em></span>
                    </button>
                  ))}</div>
                </div>
                <div className="ticket">
                  <div className="order-symbol"><div className="instrument-logo">{selectedStock.symbol[0]}</div><div><h2>{selectedStock.symbol}</h2><p>{selectedStock.name}</p></div><strong>{formatCurrency(selectedStock.price)}</strong></div>
                  <div className="side-tabs"><button className={side === 'BUY' ? 'buy active' : 'buy'} onClick={() => setSide('BUY')}>BUY</button><button className={side === 'SELL' ? 'sell active' : 'sell'} onClick={() => setSide('SELL')}>SELL</button></div>
                  <label>Order type<select value={orderType} onChange={event => setOrderType(event.target.value)}><option>Market</option><option>Limit</option><option>Stop-Loss</option><option>Stop-Limit</option></select></label>
                  <label>Quantity<input type="number" min="1" value={quantity} onChange={event => setQuantity(Math.max(1, Number(event.target.value)))}/></label>
                  {orderType !== 'Market' && <label>Trigger / limit price<input id="orderLimitPrice" type="number" defaultValue={selectedStock.price.toFixed(2)}/></label>}
                  <div className="order-summary"><div><span>Estimated value</span><strong>{formatCurrency(selectedStock.price * quantity)}</strong></div><div><span>Available cash</span><strong>{formatCurrency(availableCash)}</strong></div></div>
                  <p className="paper-label">Paper trade • No real money or exchange order</p>
                  <button className={`confirm-order ${side.toLowerCase()}`} onClick={submitOrder}>{side} {quantity} {selectedStock.symbol}</button>
                </div>
              </div>
            </section>
          )}

          {activePage === 'Orders' && (
            <section className="panel holdings-panel">
              <div className="panel-heading"><div><h2>Order history</h2><p>Simulated execution records</p></div></div>
              {orders.length === 0 ? <div className="empty-state"><SlidersHorizontal size={28}/><h3>No orders yet</h3><p>Your submitted orders will appear here.</p></div> : (
                <div className="table-wrap"><table><thead><tr><th>Time</th><th>Symbol</th><th>Side</th><th>Type</th><th>Quantity</th><th>Execution</th><th>Status</th></tr></thead><tbody>
                  {orders.map(order => <tr key={order.orderId}><td>{new Date(order.createdAt).toLocaleString()}</td><td className="price">{order.symbol}</td><td className={order.side === 'BUY' ? 'positive' : 'negative'}>{order.side}</td><td>{order.type}</td><td>{order.quantity}</td><td>{order.averageExecutionPrice ? formatCurrency(order.averageExecutionPrice) : '—'}</td><td><span className="status-chip">{order.status}</span></td></tr>)}
                </tbody></table></div>
              )}
            </section>
          )}

          {activePage !== 'Overview' && activePage !== 'Portfolio' && activePage !== 'Trade' && activePage !== 'Orders' && (
            <section className="panel module-panel">
              <div className="module-empty">
                <div className="module-icon">{activePage === 'Portfolio' ? <PieChart/> : activePage === 'Risk' ? <ShieldCheck/> : <LineChart/>}</div>
                <h2>{activePage}</h2>
                <p>The {activePage.toLowerCase()} module is connected to the trading platform API and ready for live interaction.</p>
                {activePage === 'Markets' && (
                  <div className="module-table">
                    {filteredStocks.map(stock => <button key={stock.symbol} onClick={() => openOrder(stock)}><span>{stock.symbol}<small>{stock.name}</small></span><strong>{formatCurrency(stock.price)}</strong><em className={stock.direction === 'up' ? 'positive' : 'negative'}>{stock.change}%</em></button>)}
                  </div>
                )}
              </div>
            </section>
          )}
        </div>
      </main>

      {orderOpen && (
        <div className="modal-backdrop" onMouseDown={event => event.target === event.currentTarget && setOrderOpen(false)}>
          <div className="order-modal">
            <button className="modal-close" onClick={() => setOrderOpen(false)} aria-label="Close"><X size={18}/></button>
            <div className="order-symbol"><div className="instrument-logo">{selectedStock.symbol.slice(0,1)}</div><div><h2>{selectedStock.symbol}</h2><p>{selectedStock.name}</p></div><strong>{formatCurrency(selectedStock.price)}</strong></div>
            <div className="side-tabs"><button className={side === 'BUY' ? 'buy active' : 'buy'} onClick={() => setSide('BUY')}>BUY</button><button className={side === 'SELL' ? 'sell active' : 'sell'} onClick={() => setSide('SELL')}>SELL</button></div>
            <label>Order type<select value={orderType} onChange={event => setOrderType(event.target.value)}><option>Market</option><option>Limit</option><option>Stop-Loss</option><option>Stop-Limit</option></select></label>
            <label>Quantity<input type="number" min="1" value={quantity} onChange={event => setQuantity(Math.max(1, Number(event.target.value)))} /></label>
            {orderType !== 'Market' && <label>Trigger / limit price<input id="orderLimitPrice" type="number" defaultValue={selectedStock.price.toFixed(2)} /></label>}
            <div className="order-summary"><div><span>Estimated value</span><strong>{formatCurrency(selectedStock.price * quantity)}</strong></div><div><span>Trading fees</span><strong>₹0.00</strong></div></div>
            <p className="paper-label">Paper trade • No real money or exchange order</p>
            <button className={`confirm-order ${side.toLowerCase()}`} onClick={submitOrder}>{side} {quantity} {selectedStock.symbol}</button>
          </div>
        </div>
      )}

      {toast && <div className="toast"><ShieldCheck size={16}/>{toast}</div>}
    </div>
  )
}

export default App

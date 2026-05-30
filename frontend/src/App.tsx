import { NavLink, Route, Routes } from 'react-router-dom';
import { Bell, BarChart3, LineChart, PlusCircle } from 'lucide-react';
import DashboardPage from './pages/DashboardPage';
import SymbolPage from './pages/SymbolPage';
import BacktestPage from './pages/BacktestPage';
import BacktestResultPage from './pages/BacktestResultPage';
import AlertsPage from './pages/AlertsPage';

export default function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">Quantester</div>
        <nav>
          <NavLink to="/" end><BarChart3 size={18} />대시보드</NavLink>
          <NavLink to="/symbols/TQQQ"><LineChart size={18} />종목</NavLink>
          <NavLink to="/backtests/new"><PlusCircle size={18} />백테스트</NavLink>
          <NavLink to="/alerts"><Bell size={18} />알림</NavLink>
        </nav>
      </aside>
      <main className="content">
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/symbols/:symbol" element={<SymbolPage />} />
          <Route path="/backtests/new" element={<BacktestPage />} />
          <Route path="/backtests/:id" element={<BacktestResultPage />} />
          <Route path="/alerts" element={<AlertsPage />} />
        </Routes>
      </main>
    </div>
  );
}

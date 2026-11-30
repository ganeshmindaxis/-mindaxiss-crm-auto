import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { 
  LayoutDashboard, 
  Users, 
  PhoneCall, 
  Zap, 
  Smartphone, 
  MessageSquare, 
  Bot, 
  CreditCard, 
  ShieldCheck, 
  Settings, 
  Sparkles,
  Building2,
  ExternalLink,
  Sun,
  Moon
} from 'lucide-react';

export default function Sidebar() {
  const { user } = useAuth();
  const { theme, toggleTheme, isDark } = useTheme();

  const links = [
    { to: '/dashboard', label: 'Executive Dashboard', icon: LayoutDashboard },
    { to: '/crm', label: 'CRM & Pipeline', icon: Users },
    { to: '/calls', label: 'Call Intelligence', icon: PhoneCall },
    { to: '/auto-message', label: 'Post-Call Automation', icon: Zap, badge: 'AUTO' },
    { to: '/devices', label: 'Telephony Hardware', icon: Smartphone },
    { to: '/automation', label: 'Rule Engine & Workflows', icon: Sparkles },
    { to: '/messaging', label: 'WhatsApp & SMS Hub', icon: MessageSquare },
    { to: '/ai', label: 'AI Knowledge & Agents', icon: Bot, badge: 'LLaMA 3.3' },
    { to: '/billing', label: 'Billing & Licenses', icon: CreditCard },
    { to: '/team', label: 'Team & Role Access', icon: ShieldCheck },
    { to: '/settings', label: 'Organization Settings', icon: Settings },
  ];

  return (
    <aside className="w-64 bg-[#090d16] border-r border-slate-800/80 text-slate-300 flex flex-col h-screen sticky top-0 select-none z-30">
      {/* Brand Header with MindAxiss Official Logo */}
      <div className="p-5 border-b border-slate-800/80 bg-gradient-to-b from-slate-900/60 to-transparent">
        <div className="flex items-center space-x-3">
          <div className="relative flex-shrink-0">
            <img 
              src="/LOGO1-removebg-preview.png" 
              alt="MindAxiss Logo" 
              className="h-10 w-auto object-contain drop-shadow-[0_0_12px_rgba(99,102,241,0.35)]"
              onError={(e) => {
                e.target.onerror = null;
                e.target.src = '/chat_logo-icon.png';
              }}
            />
          </div>
          <div className="min-w-0 flex-1">
            <div className="flex items-center space-x-1.5">
              <span className="text-base font-extrabold text-white tracking-tight bg-gradient-to-r from-white via-indigo-100 to-indigo-300 bg-clip-text text-transparent">
                MindAxiss
              </span>
              <span className="px-1.5 py-0.2 rounded text-[9px] font-bold bg-indigo-500/20 text-indigo-300 border border-indigo-500/30">
                PRO
              </span>
            </div>
            <p className="text-[11px] text-slate-400 font-medium truncate">
              Telephony &amp; AI Suite
            </p>
          </div>
        </div>

        {/* Active Client / Tenant Pill */}
        <div className="mt-3.5 p-2 rounded-xl bg-slate-950/70 border border-slate-800/80 flex items-center justify-between">
          <div className="flex items-center space-x-2 min-w-0">
            <Building2 className="w-3.5 h-3.5 text-indigo-400 flex-shrink-0" />
            <div className="truncate">
              <span className="text-[10px] text-slate-500 uppercase tracking-wider block font-semibold leading-tight">Client Account</span>
              <span className="text-xs font-bold text-white truncate block">
                {user?.businessName || 'MindAxiss Innovations'}
              </span>
            </div>
          </div>
          <span className="w-2 h-2 rounded-full bg-emerald-400 shadow-[0_0_8px_rgba(52,211,153,0.6)] flex-shrink-0" title="Online & Connected" />
        </div>
      </div>

      {/* Navigation Menu */}
      <nav className="flex-1 p-3 space-y-1 overflow-y-auto scrollbar-thin scrollbar-thumb-slate-800">
        <div className="px-3 pt-2 pb-1 text-[10px] font-bold tracking-wider text-slate-500 uppercase">
          Core Modules
        </div>
        {links.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) => `
                group flex items-center justify-between px-3 py-2.5 rounded-xl text-xs font-semibold transition-all duration-200
                ${isActive 
                  ? 'bg-gradient-to-r from-indigo-600 to-indigo-700 text-white shadow-lg shadow-indigo-600/25 border border-indigo-500/40' 
                  : 'text-slate-400 hover:text-white hover:bg-slate-900/80 border border-transparent'}
              `}
            >
              {({ isActive }) => (
                <>
                  <div className="flex items-center space-x-2.5 min-w-0">
                    <Icon className={`w-4 h-4 flex-shrink-0 transition-colors ${isActive ? 'text-white' : 'text-slate-400 group-hover:text-indigo-400'}`} />
                    <span className="truncate">{link.label}</span>
                  </div>
                  {link.badge && (
                    <span className={`text-[9px] font-bold px-1.5 py-0.5 rounded-md uppercase tracking-wider ${
                      isActive 
                        ? 'bg-white/20 text-white' 
                        : 'bg-indigo-500/10 text-indigo-400 border border-indigo-500/20'
                    }`}>
                      {link.badge}
                    </span>
                  )}
                </>
              )}
            </NavLink>
          );
        })}
      </nav>

      {/* Theme Toggle Pill */}
      <div className="px-3.5 py-2 border-t border-slate-800/80">
        <button
          onClick={toggleTheme}
          className="w-full flex items-center justify-between p-2 rounded-xl bg-slate-950/60 hover:bg-slate-900 border border-slate-800/80 text-xs font-semibold text-slate-300 transition cursor-pointer"
        >
          <span className="flex items-center space-x-2">
            {isDark ? <Moon className="w-3.5 h-3.5 text-indigo-400" /> : <Sun className="w-3.5 h-3.5 text-amber-500" />}
            <span>{isDark ? 'Dark Theme' : 'Light Theme'}</span>
          </span>
          <span className="text-[10px] uppercase font-mono px-1.5 py-0.5 rounded bg-indigo-500/10 text-indigo-400">
            {isDark ? 'Switch to Light' : 'Switch to Dark'}
          </span>
        </button>
      </div>

      {/* Footer Branding */}
      <div className="p-3.5 border-t border-slate-800/80 bg-slate-950/40 text-[11px] text-slate-400">
        <div className="flex items-center justify-between">
          <span className="text-slate-500 font-medium">Enterprise Engine</span>
          <span className="font-mono text-emerald-400 flex items-center space-x-1">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            <span>v2.4.0</span>
          </span>
        </div>
        <p className="text-[10px] text-slate-500 mt-1 truncate">
          Developed for MindAxiss Clients
        </p>
      </div>
    </aside>
  );
}

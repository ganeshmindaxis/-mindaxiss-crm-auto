import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { 
  Bell, 
  Search, 
  LogOut, 
  Sparkles, 
  Radio, 
  ChevronDown, 
  Building2, 
  CheckCircle2, 
  ExternalLink,
  ShieldCheck,
  Sun,
  Moon
} from 'lucide-react';

export default function Navbar() {
  const { user, logout } = useAuth();
  const { theme, toggleTheme, isDark } = useTheme();
  const [showProfileMenu, setShowProfileMenu] = useState(false);

  return (
    <header className="h-16 bg-[#090d16]/95 backdrop-blur-md border-b border-slate-800/80 px-6 flex items-center justify-between sticky top-0 z-20 transition-colors">
      {/* Left: System Status & Client Breadcrumb */}
      <div className="flex items-center space-x-4">
        {/* Real-time Engine Status Pill */}
        <div className="hidden sm:inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-500 text-xs font-semibold">
          <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" />
          <span>MindAxiss Gateway: Online</span>
        </div>

        <div className="hidden md:flex items-center space-x-2 text-xs text-slate-400">
          <span>Tenant:</span>
          <span className="px-2 py-0.5 rounded-lg bg-slate-800 border border-slate-700 font-semibold text-slate-300">
            {user?.businessName || 'MindAxiss Innovations'}
          </span>
        </div>
      </div>

      {/* Right: Theme Toggle, Quick Actions & Profile */}
      <div className="flex items-center space-x-3.5">
        {/* Live Channel Indicators */}
        <div className="hidden lg:flex items-center space-x-2 text-[11px] text-slate-400 bg-slate-950/60 border border-slate-800/80 px-3 py-1 rounded-xl">
          <span className="flex items-center space-x-1 text-emerald-500 font-medium">
            <Radio className="w-3 h-3 animate-pulse" />
            <span>WhatsApp Gateway</span>
          </span>
          <span className="text-slate-500">•</span>
          <span className="text-indigo-400 font-medium">Dual SIM SMS Hub</span>
        </div>

        {/* ☀️ / 🌙 Light & Dark Theme Toggle Button */}
        <button
          onClick={toggleTheme}
          title={isDark ? "Switch to Light Mode" : "Switch to Dark Mode"}
          className="flex items-center space-x-1.5 px-3 py-1.5 rounded-xl bg-slate-800/80 hover:bg-slate-700 text-slate-300 hover:text-white border border-slate-700/60 transition shadow-sm text-xs font-semibold cursor-pointer"
        >
          {isDark ? (
            <>
              <Sun className="w-4 h-4 text-amber-400 animate-spin-slow" />
              <span className="hidden sm:inline">Light</span>
            </>
          ) : (
            <>
              <Moon className="w-4 h-4 text-indigo-500" />
              <span className="hidden sm:inline">Dark</span>
            </>
          )}
        </button>

        {/* User Profile & Logout Dropdown */}
        <div className="relative">
          <button
            onClick={() => setShowProfileMenu(!showProfileMenu)}
            className="flex items-center space-x-2.5 p-1.5 rounded-xl hover:bg-slate-800/70 border border-transparent hover:border-slate-700/60 transition cursor-pointer"
          >
            <div className="w-8 h-8 rounded-full bg-gradient-to-tr from-indigo-600 to-indigo-400 flex items-center justify-center text-white font-bold text-xs shadow-md shadow-indigo-600/30">
              {(user?.firstName?.[0] || user?.name?.[0] || 'M').toUpperCase()}
            </div>
            <div className="hidden sm:block text-left">
              <span className="text-xs font-bold text-white block leading-tight">
                {user?.firstName ? `${user.firstName} ${user?.lastName || ''}` : (user?.name || 'Administrator')}
              </span>
              <span className="text-[10px] text-indigo-400 block font-medium">
                {user?.role || 'ORGANIZATION_ADMIN'}
              </span>
            </div>
            <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
          </button>

          {showProfileMenu && (
            <div className="absolute right-0 mt-2 w-56 rounded-2xl bg-[#0f172a] border border-slate-800 shadow-2xl p-2 z-50 animate-in fade-in zoom-in-95 duration-100">
              <div className="p-3 border-b border-slate-800">
                <p className="text-xs font-bold text-white truncate">
                  {user?.firstName ? `${user.firstName} ${user?.lastName || ''}` : 'MindAxiss Admin'}
                </p>
                <p className="text-[11px] text-slate-400 truncate mt-0.5">
                  {user?.email || 'admin@mindaxiss.com'}
                </p>
                <span className="inline-block mt-2 px-2 py-0.5 rounded text-[10px] font-bold bg-indigo-500/20 text-indigo-300 border border-indigo-500/30">
                  MindAxiss Enterprise License
                </span>
              </div>

              <div className="p-1 space-y-0.5 text-xs">
                <div className="px-3 py-2 text-slate-300 flex items-center justify-between">
                  <span>Organization</span>
                  <span className="text-slate-400 font-semibold">{user?.businessName || 'MindAxiss'}</span>
                </div>
                <button
                  onClick={toggleTheme}
                  className="w-full flex items-center justify-between px-3 py-2 text-slate-300 hover:bg-slate-800/60 rounded-xl transition cursor-pointer"
                >
                  <span className="flex items-center space-x-2">
                    {isDark ? <Sun className="w-3.5 h-3.5 text-amber-400" /> : <Moon className="w-3.5 h-3.5 text-indigo-400" />}
                    <span>Theme</span>
                  </span>
                  <span className="font-semibold text-indigo-400 uppercase text-[10px]">{theme}</span>
                </button>
              </div>

              <div className="pt-1 border-t border-slate-800">
                <button
                  onClick={() => {
                    setShowProfileMenu(false);
                    logout();
                  }}
                  className="w-full flex items-center space-x-2 px-3 py-2 text-xs font-semibold text-rose-400 hover:bg-rose-500/10 rounded-xl transition cursor-pointer"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  <span>Sign Out of Account</span>
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}

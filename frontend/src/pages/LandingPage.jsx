import React from 'react';
import { Link } from 'react-router-dom';
import { 
  Building2, PhoneCall, Zap, MessageSquare, Bot, 
  ShieldCheck, BarChart3, Users, ArrowRight, CheckCircle2, 
  Sparkles, Check, ChevronRight, Smartphone, Star
} from 'lucide-react';

export default function LandingPage() {
  const plans = [
    {
      name: 'Starter',
      price: '₹999',
      period: '/month',
      desc: 'Ideal for solo entrepreneurs and micro businesses.',
      features: ['Up to 500 Customers', '1 Android Device Sync', '100 WhatsApp Messages', 'Standard Automation Rules', 'Community Support'],
      popular: false,
    },
    {
      name: 'Professional',
      price: '₹2,499',
      period: '/month',
      desc: 'Designed for growing sales and service teams.',
      features: ['Up to 5,000 Customers', '3 Android Devices Sync', '1,000 WhatsApp Messages', 'AI Knowledge Assistant (Groq)', 'Multi-Branch Support (Up to 3)', 'Priority Email Support'],
      popular: true,
    },
    {
      name: 'Business',
      price: '₹4,999',
      period: '/month',
      desc: 'Comprehensive automation for established Indian SMEs.',
      features: ['Unlimited Customers', '10 Android Devices Sync', '5,000 WhatsApp Messages', 'Custom DLT SMS Gateway', 'Unlimited Multi-Branch & Depts', 'Advanced Analytics & Webhooks', 'Dedicated Account Manager'],
      popular: false,
    },
    {
      name: 'Enterprise',
      price: '₹9,999',
      period: '/month',
      desc: 'Custom scaling, on-premise sync, and bespoke integrations.',
      features: ['Unlimited Everything', 'Unlimited Companion Devices', 'Custom AI Model Tuning', 'SLA 99.9% Uptime Guarantee', 'Custom Webhooks & ERP Sync', '24/7 Phone & WhatsApp Support'],
      popular: false,
    }
  ];

  return (
    <div className="min-h-screen bg-slate-900 text-white selection:bg-brand-500 selection:text-white">
      {/* Top Banner */}
      <div className="bg-gradient-to-r from-indigo-700 via-indigo-600 to-indigo-800 px-4 py-2 text-center text-xs font-semibold tracking-wide">
        🚀 MindAxiss Telephony Suite: Automated Post-Call Follow-Ups, SIM ₹0 SMS, &amp; LLaMA 3.3 Website AI Chatbot!
      </div>

      {/* Navigation */}
      <header className="sticky top-0 z-50 backdrop-blur-md bg-[#090d16]/90 border-b border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-20 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <img 
              src="/LOGO1-removebg-preview.png" 
              alt="MindAxiss Logo" 
              className="h-11 w-auto object-contain drop-shadow-[0_0_12px_rgba(99,102,241,0.4)]"
              onError={(e) => {
                e.target.onerror = null;
                e.target.src = '/chat_logo-icon.png';
              }}
            />
            <div className="flex flex-col">
              <span className="text-xl font-extrabold tracking-tight bg-gradient-to-r from-white via-indigo-100 to-indigo-300 bg-clip-text text-transparent">
                MindAxiss
              </span>
              <span className="text-[10px] text-indigo-400 font-bold uppercase tracking-wider -mt-1">
                Telephony &amp; AI Suite
              </span>
            </div>
          </div>

          <nav className="hidden md:flex items-center space-x-8 text-sm font-medium text-slate-300">
            <a href="#features" className="hover:text-white transition">Features</a>
            <a href="#telephony" className="hover:text-white transition">Telephony Sync</a>
            <a href="#automation" className="hover:text-white transition">Automation</a>
            <a href="#pricing" className="hover:text-white transition">Pricing</a>
          </nav>

          <div className="flex items-center space-x-4">
            <Link 
              to="/login" 
              className="text-sm font-semibold text-slate-300 hover:text-white transition px-4 py-2 rounded-xl hover:bg-slate-800"
            >
              Sign In
            </Link>
            <Link 
              to="/login" 
              className="inline-flex items-center space-x-2 text-xs font-bold bg-indigo-600 hover:bg-indigo-500 text-white px-5 py-2.5 rounded-xl shadow-lg shadow-indigo-600/30 transition transform hover:-translate-y-0.5"
            >
              <span>Client Portal</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative overflow-hidden pt-20 pb-32">
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_80%_80%_at_50%_-20%,rgba(99,102,241,0.25),rgba(255,255,255,0))] pointer-events-none" />
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 relative text-center">
          <div className="inline-flex items-center space-x-2 px-4 py-1.5 rounded-full bg-slate-800/80 border border-slate-700/80 text-brand-400 text-sm font-medium mb-8">
            <Sparkles className="w-4 h-4" />
            <span>Complete Business Operating System for Bharat</span>
          </div>

          <h1 className="text-5xl md:text-7xl font-extrabold tracking-tight max-w-4xl mx-auto leading-tight md:leading-tight">
            Stop Losing Leads. <br />
            <span className="bg-gradient-to-r from-brand-400 via-purple-300 to-indigo-400 bg-clip-text text-transparent">
              Automate Calls, CRM & WhatsApp
            </span> in One Place.
          </h1>

          <p className="mt-8 text-xl text-slate-300 max-w-2xl mx-auto leading-relaxed">
            Connect Android phones to instantly log customer calls, trigger instant WhatsApp missed-call replies, track deals across multi-branch teams, and chat with custom AI trained on your catalog.
          </p>

          <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
            <Link 
              to="/onboard" 
              className="w-full sm:w-auto inline-flex items-center justify-center space-x-2 text-base font-semibold bg-brand-600 hover:bg-brand-500 text-white px-8 py-4 rounded-xl shadow-xl shadow-brand-600/40 transition transform hover:-translate-y-0.5"
            >
              <span>Create Free Account (14-Day Trial)</span>
              <ArrowRight className="w-5 h-5" />
            </Link>
            <Link 
              to="/login" 
              className="w-full sm:w-auto inline-flex items-center justify-center space-x-2 text-base font-semibold bg-slate-800 hover:bg-slate-700 text-white border border-slate-700 px-8 py-4 rounded-xl transition"
            >
              <span>Live Interactive Demo</span>
            </Link>
          </div>

          {/* Social Proof */}
          <div className="mt-16 pt-10 border-t border-slate-800/60 max-w-4xl mx-auto flex flex-wrap items-center justify-center gap-8 text-slate-400 text-sm">
            <div className="flex items-center space-x-2">
              <CheckCircle2 className="w-5 h-5 text-emerald-400" />
              <span>100% Strict Server Multi-Tenant</span>
            </div>
            <div className="flex items-center space-x-2">
              <CheckCircle2 className="w-5 h-5 text-emerald-400" />
              <span>DLT-Compliant Indian SMS</span>
            </div>
            <div className="flex items-center space-x-2">
              <CheckCircle2 className="w-5 h-5 text-emerald-400" />
              <span>Official Meta WhatsApp Cloud API</span>
            </div>
            <div className="flex items-center space-x-2">
              <CheckCircle2 className="w-5 h-5 text-emerald-400" />
              <span>Razorpay Verified Billing</span>
            </div>
          </div>
        </div>
      </section>

      {/* Feature Grid */}
      <section id="features" className="py-24 bg-slate-950/60 border-t border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-3xl mx-auto mb-16">
            <h2 className="text-base font-semibold text-brand-400 uppercase tracking-wider">Everything Included</h2>
            <p className="mt-2 text-3xl md:text-4xl font-bold tracking-tight">Engineered for Indian Businesses, Built to Scale Globally</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
            {/* Card 1 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-brand-500/10 text-brand-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <Smartphone className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">Android Telephony Sync</h3>
              <p className="text-slate-400 leading-relaxed">
                Turn staff mobile phones into enterprise telephony endpoints. Log incoming, outgoing, and missed calls directly into customer timelines with duration and timestamps.
              </p>
            </div>

            {/* Card 2 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-purple-500/10 text-purple-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <Zap className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">Automated Workflows</h3>
              <p className="text-slate-400 leading-relaxed">
                Build triggers on missed calls, new inquiries, or closed deals. Send instant WhatsApp apologies, assign follow-up tasks to executives, or notify managers.
              </p>
            </div>

            {/* Card 3 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <MessageSquare className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">WhatsApp & DLT SMS</h3>
              <p className="text-slate-400 leading-relaxed">
                Connect official Meta Cloud API credentials or DLT headers. Dispatch transactional notifications, brochures, and payment reminders at scale.
              </p>
            </div>

            {/* Card 4 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-blue-500/10 text-blue-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <Users className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">Modern Visual CRM</h3>
              <p className="text-slate-400 leading-relaxed">
                Manage Customers, Leads, and Kanban Deals. Track customer lifetime values, communication logs, assigned sales reps, and deal probabilities.
              </p>
            </div>

            {/* Card 5 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-amber-500/10 text-amber-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <Bot className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">Groq AI Knowledge Engine</h3>
              <p className="text-slate-400 leading-relaxed">
                Upload price lists, product specs, and warranty policies. The integrated Groq AI (Llama 3.3 70B) provides instant, tenant-isolated answers to your team and customers.
              </p>
            </div>

            {/* Card 6 */}
            <div className="p-8 rounded-2xl bg-slate-900 border border-slate-800 hover:border-brand-500/50 transition group">
              <div className="w-12 h-12 rounded-xl bg-rose-500/10 text-rose-400 flex items-center justify-center mb-6 group-hover:scale-110 transition">
                <ShieldCheck className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold mb-3">Multi-Branch Architecture</h3>
              <p className="text-slate-400 leading-relaxed">
                Scale across Mumbai, Bangalore, Delhi, or international locations with isolated branches, departmental routing, role-based access control, and unified audits.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Pricing Section */}
      <section id="pricing" className="py-24 border-t border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-3xl mx-auto mb-16">
            <h2 className="text-base font-semibold text-brand-400 uppercase tracking-wider">Transparent Pricing</h2>
            <p className="mt-2 text-3xl md:text-4xl font-bold tracking-tight">Affordable Plans Tailored for Indian Businesses</p>
            <p className="mt-4 text-slate-400">All plans come with a 14-day free trial. No credit card required to start.</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
            {plans.map((p, idx) => (
              <div 
                key={idx} 
                className={`relative p-8 rounded-2xl flex flex-col justify-between transition ${
                  p.popular 
                    ? 'bg-slate-800/90 border-2 border-brand-500 shadow-2xl shadow-brand-500/20' 
                    : 'bg-slate-900/60 border border-slate-800 hover:border-slate-700'
                }`}
              >
                {p.popular && (
                  <div className="absolute -top-3 left-1/2 transform -translate-x-1/2 bg-gradient-to-r from-brand-500 to-purple-600 text-white px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider">
                    Most Popular
                  </div>
                )}
                <div>
                  <h3 className="text-xl font-bold text-white mb-2">{p.name}</h3>
                  <p className="text-sm text-slate-400 mb-6">{p.desc}</p>
                  <div className="flex items-baseline mb-6">
                    <span className="text-4xl font-extrabold text-white">{p.price}</span>
                    <span className="text-slate-400 ml-1 text-sm">{p.period}</span>
                  </div>
                  <ul className="space-y-3 mb-8">
                    {p.features.map((f, i) => (
                      <li key={i} className="flex items-center text-sm text-slate-300">
                        <Check className="w-4 h-4 text-brand-400 mr-2.5 flex-shrink-0" />
                        <span>{f}</span>
                      </li>
                    ))}
                  </ul>
                </div>
                <Link
                  to="/onboard"
                  className={`w-full py-3 px-4 rounded-xl text-center text-sm font-semibold transition ${
                    p.popular
                      ? 'bg-brand-600 hover:bg-brand-500 text-white shadow-lg shadow-brand-600/30'
                      : 'bg-slate-800 hover:bg-slate-700 text-white'
                  }`}
                >
                  Start 14-Day Free Trial
                </Link>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-800 bg-[#090d16] py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between text-slate-400 text-xs">
          <div className="flex items-center space-x-3 mb-4 sm:mb-0">
            <img 
              src="/LOGO1-removebg-preview.png" 
              alt="MindAxiss" 
              className="h-8 w-auto object-contain"
              onError={(e) => { e.target.onerror = null; e.target.src = '/chat_logo-icon.png'; }}
            />
            <span className="font-bold text-white">MindAxiss Innovations Pvt Ltd</span>
            <span>&copy; {new Date().getFullYear()} Telephony &amp; AI Enterprise Suite.</span>
          </div>
          <div className="flex items-center space-x-6 text-slate-500">
            <span>Client Onboarding</span>
            <span>Multi-Tenant Cloud</span>
            <span>Pune, Maharashtra, India</span>
          </div>
        </div>
      </footer>
    </div>
  );
}

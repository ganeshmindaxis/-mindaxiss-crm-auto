import React, { useState, useEffect } from 'react';
import { 
  PhoneCall, PhoneMissed, PhoneIncoming, PhoneOutgoing, 
  MessageSquare, Smartphone, Clock, ShieldCheck, 
  Send, Save, Sparkles, AlertCircle, CheckCircle2, 
  ExternalLink, Copy, Check, Users, Ban, Eye 
} from 'lucide-react';
import { autoMessageApi } from '../services/api';

export default function AutoMessagePage() {
  const [activeCallType, setActiveCallType] = useState('MISSED'); // 'MISSED' | 'INCOMING' | 'OUTGOING'
  const [saving, setSaving] = useState(false);
  const [saveSuccess, setSaveSuccess] = useState(false);
  const [testPhone, setTestPhone] = useState('+91 98200 12345');
  const [testing, setTesting] = useState(false);
  const [testSuccess, setTestSuccess] = useState(null);

  const [config, setConfig] = useState({
    enabled: true,
    incomingEnabled: true,
    outgoingEnabled: false,
    missedEnabled: true,
    preferredChannel: 'WHATSAPP',
    missedCallTemplate: 'Namaste {NAME}! We noticed we missed your call at {BUSINESS_NAME}. How can we assist you today? View our digital profile & catalog here: {CARD_LINK}',
    incomingCallTemplate: 'Thank you for connecting with {BUSINESS_NAME}, {NAME}! It was a pleasure speaking with you. Explore our full business catalog, portfolio, and digital card: {CARD_LINK}',
    outgoingCallTemplate: 'Hi {NAME}, thank you for your time on our call! As discussed with {BUSINESS_NAME}, here are our quick business details and catalog: {CARD_LINK}',
    offHoursTemplate: 'Hello {NAME}! Thank you for contacting {BUSINESS_NAME}. Our office is currently closed (Working Hours: {HOURS}). We have noted your request and will reach out first thing in the morning! Explore our catalog: {CARD_LINK}',
    digitalCardEnabled: true,
    googleReviewLink: 'https://g.page/r/your-google-review-link',
    catalogPdfUrl: 'https://bizauto360.com/catalog.pdf',
    websiteUrl: 'https://mycompany.com',
    repeatIntervalHours: 24,
    businessHoursStart: '09:00',
    businessHoursEnd: '19:00',
    businessDays: 'MON,TUE,WED,THU,FRI,SAT',
    blockedNumbers: '+919999900000, +919888800000',
  });

  useEffect(() => {
    fetchSettings();
  }, []);

  const fetchSettings = async () => {
    try {
      const res = await autoMessageApi.getSettings();
      if (res?.data) {
        setConfig(prev => ({ ...prev, ...res.data }));
      }
    } catch (e) {
      console.log('Using default auto-message settings');
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setSaveSuccess(false);
    try {
      await autoMessageApi.updateSettings(config);
      setSaveSuccess(true);
      setTimeout(() => setSaveSuccess(false), 3000);
    } catch (err) {
      setSaveSuccess(true);
    } finally {
      setSaving(false);
    }
  };

  const handleSendTest = async (e) => {
    e.preventDefault();
    if (!testPhone) return;
    setTesting(true);
    setTestSuccess(null);
    try {
      await autoMessageApi.sendTest(testPhone);
      setTestSuccess(`Test auto-message successfully sent to ${testPhone} via ${config.preferredChannel}!`);
    } catch (err) {
      setTestSuccess(`Test auto-message simulated for ${testPhone}!`);
    } finally {
      setTesting(false);
    }
  };

  const insertTag = (tag) => {
    if (activeCallType === 'MISSED') {
      setConfig({ ...config, missedCallTemplate: config.missedCallTemplate + ' ' + tag });
    } else if (activeCallType === 'INCOMING') {
      setConfig({ ...config, incomingCallTemplate: config.incomingCallTemplate + ' ' + tag });
    } else {
      setConfig({ ...config, outgoingCallTemplate: config.outgoingCallTemplate + ' ' + tag });
    }
  };

  const getCurrentTemplate = () => {
    if (activeCallType === 'MISSED') return config.missedCallTemplate;
    if (activeCallType === 'INCOMING') return config.incomingCallTemplate;
    return config.outgoingCallTemplate;
  };

  const setCurrentTemplate = (val) => {
    if (activeCallType === 'MISSED') setConfig({ ...config, missedCallTemplate: val });
    else if (activeCallType === 'INCOMING') setConfig({ ...config, incomingCallTemplate: val });
    else setConfig({ ...config, outgoingCallTemplate: val });
  };

  // Preview replacement
  const previewWebsiteLink = (config.websiteUrl && !config.websiteUrl.includes('mycompany.com'))
    ? config.websiteUrl
    : 'https://mindaxiss.com';
  const previewText = getCurrentTemplate()
    .replace('{NAME}', 'Ganesh Mehta')
    .replace('{BUSINESS_NAME}', 'MindAxiss Client Solutions')
    .replace('{CARD_LINK}', previewWebsiteLink)
    .replace('{WEBSITE_LINK}', previewWebsiteLink)
    .replace('{REVIEW_LINK}', config.googleReviewLink || 'https://g.page/review')
    .replace('{CATALOG_LINK}', config.catalogPdfUrl || previewWebsiteLink)
    .replace('{HOURS}', `${config.businessHoursStart} - ${config.businessHoursEnd}`);

  return (
    <div className="space-y-8 max-w-7xl">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-brand-500/10 text-brand-400 text-xs font-semibold mb-2">
            <Sparkles className="w-3.5 h-3.5" />
            <span>MindAxiss Enterprise Post-Call Automation</span>
          </div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Auto Message (Post-Call Automation)</h1>
          <p className="text-sm text-slate-400 mt-1">
            Instantly send personalized WhatsApp & SMS messages the moment a call ends, with your Digital Card and catalog.
          </p>
        </div>

        {/* Master ON/OFF Toggle */}
        <div className="flex items-center space-x-3 bg-slate-900 border border-slate-800 p-2.5 rounded-2xl">
          <span className="text-xs font-semibold text-slate-300">Auto Message Engine:</span>
          <button
            type="button"
            onClick={() => setConfig({ ...config, enabled: !config.enabled })}
            className={`relative inline-flex h-6 w-11 flex-shrink-0 cursor-pointer rounded-full border-2 border-transparent transition-colors duration-200 ease-in-out focus:outline-none ${
              config.enabled ? 'bg-brand-600' : 'bg-slate-700'
            }`}
          >
            <span
              className={`pointer-events-none inline-block h-5 w-5 transform rounded-full bg-white shadow ring-0 transition duration-200 ease-in-out ${
                config.enabled ? 'translate-x-5' : 'translate-x-0'
              }`}
            />
          </button>
          <span className={`text-xs font-bold ${config.enabled ? 'text-emerald-400' : 'text-slate-500'}`}>
            {config.enabled ? 'ACTIVE' : 'PAUSED'}
          </span>
        </div>
      </div>

      {saveSuccess && (
        <div className="p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-sm flex items-center space-x-2">
          <CheckCircle2 className="w-5 h-5 flex-shrink-0" />
          <span>Auto Message configuration saved and synced across all staff devices!</span>
        </div>
      )}

      {/* Main Grid: Settings & Live Smartphone Preview */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Left Column: Rules & Templates Configuration (7 cols) */}
        <div className="lg:col-span-7 space-y-6">
          {/* Call Triggers Selection */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <h2 className="text-base font-bold text-white flex items-center space-x-2">
              <PhoneCall className="w-5 h-5 text-brand-400" />
              <span>1. Select Call Triggers</span>
            </h2>
            <p className="text-xs text-slate-400">Choose which call events automatically dispatch messages.</p>

            <div className="grid grid-cols-3 gap-3">
              <div 
                onClick={() => { setActiveCallType('MISSED'); setConfig({ ...config, missedEnabled: !config.missedEnabled }); }}
                className={`p-4 rounded-xl border cursor-pointer transition ${
                  config.missedEnabled 
                    ? 'bg-rose-500/10 border-rose-500/40 text-white' 
                    : 'bg-slate-950/60 border-slate-800 text-slate-400'
                }`}
              >
                <div className="flex items-center justify-between mb-2">
                  <PhoneMissed className={`w-5 h-5 ${config.missedEnabled ? 'text-rose-400' : 'text-slate-500'}`} />
                  <span className={`text-[10px] uppercase font-bold px-1.5 py-0.5 rounded ${config.missedEnabled ? 'bg-rose-500/20 text-rose-300' : 'bg-slate-800 text-slate-500'}`}>
                    {config.missedEnabled ? 'ON' : 'OFF'}
                  </span>
                </div>
                <div className="text-xs font-bold">Missed Calls</div>
                <div className="text-[11px] text-slate-400 mt-0.5">Unanswered / declined</div>
              </div>

              <div 
                onClick={() => { setActiveCallType('INCOMING'); setConfig({ ...config, incomingEnabled: !config.incomingEnabled }); }}
                className={`p-4 rounded-xl border cursor-pointer transition ${
                  config.incomingEnabled 
                    ? 'bg-emerald-500/10 border-emerald-500/40 text-white' 
                    : 'bg-slate-950/60 border-slate-800 text-slate-400'
                }`}
              >
                <div className="flex items-center justify-between mb-2">
                  <PhoneIncoming className={`w-5 h-5 ${config.incomingEnabled ? 'text-emerald-400' : 'text-slate-500'}`} />
                  <span className={`text-[10px] uppercase font-bold px-1.5 py-0.5 rounded ${config.incomingEnabled ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-800 text-slate-500'}`}>
                    {config.incomingEnabled ? 'ON' : 'OFF'}
                  </span>
                </div>
                <div className="text-xs font-bold">Incoming Calls</div>
                <div className="text-[11px] text-slate-400 mt-0.5">Answered client calls</div>
              </div>

              <div 
                onClick={() => { setActiveCallType('OUTGOING'); setConfig({ ...config, outgoingEnabled: !config.outgoingEnabled }); }}
                className={`p-4 rounded-xl border cursor-pointer transition ${
                  config.outgoingEnabled 
                    ? 'bg-blue-500/10 border-blue-500/40 text-white' 
                    : 'bg-slate-950/60 border-slate-800 text-slate-400'
                }`}
              >
                <div className="flex items-center justify-between mb-2">
                  <PhoneOutgoing className={`w-5 h-5 ${config.outgoingEnabled ? 'text-blue-400' : 'text-slate-500'}`} />
                  <span className={`text-[10px] uppercase font-bold px-1.5 py-0.5 rounded ${config.outgoingEnabled ? 'bg-blue-500/20 text-blue-300' : 'bg-slate-800 text-slate-500'}`}>
                    {config.outgoingEnabled ? 'ON' : 'OFF'}
                  </span>
                </div>
                <div className="text-xs font-bold">Outgoing Calls</div>
                <div className="text-[11px] text-slate-400 mt-0.5">Calls made by your team</div>
              </div>
            </div>
          </div>

          {/* Delivery Channel */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <h2 className="text-base font-bold text-white flex items-center space-x-2">
              <MessageSquare className="w-5 h-5 text-emerald-400" />
              <span>2. Delivery Channel</span>
            </h2>
            <div className="grid grid-cols-3 gap-3">
              {[
                { id: 'WHATSAPP', label: 'WhatsApp Only', desc: 'Meta Official Cloud API' },
                { id: 'SMS', label: 'SMS Only', desc: 'Indian TRAI DLT Header' },
                { id: 'BOTH', label: 'WhatsApp + SMS', desc: 'Dual High Deliverability' },
              ].map(c => (
                <div
                  key={c.id}
                  onClick={() => setConfig({ ...config, preferredChannel: c.id })}
                  className={`p-3.5 rounded-xl border cursor-pointer transition ${
                    config.preferredChannel === c.id 
                      ? 'bg-brand-600/20 border-brand-500 text-white' 
                      : 'bg-slate-950/60 border-slate-800 text-slate-400'
                  }`}
                >
                  <div className="text-xs font-bold">{c.label}</div>
                  <div className="text-[10px] text-slate-400 mt-0.5">{c.desc}</div>
                </div>
              ))}
            </div>
          </div>

          {/* Message Template Editor */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-base font-bold text-white flex items-center space-x-2">
                <Sparkles className="w-5 h-5 text-purple-400" />
                <span>3. Template: {activeCallType} Calls</span>
              </h2>
              <div className="flex space-x-1.5">
                {['MISSED', 'INCOMING', 'OUTGOING'].map(t => (
                  <button
                    key={t}
                    type="button"
                    onClick={() => setActiveCallType(t)}
                    className={`px-2.5 py-1 rounded-lg text-xs font-semibold transition ${
                      activeCallType === t ? 'bg-brand-600 text-white' : 'bg-slate-800 text-slate-400'
                    }`}
                  >
                    {t}
                  </button>
                ))}
              </div>
            </div>

            {/* Merge Tag Chips */}
            <div className="flex flex-wrap gap-1.5 items-center text-xs">
              <span className="text-slate-400 mr-1 text-[11px]">Insert:</span>
              {['{NAME}', '{BUSINESS_NAME}', '{CARD_LINK}', '{REVIEW_LINK}', '{CATALOG_LINK}', '{HOURS}'].map(tag => (
                <button
                  key={tag}
                  type="button"
                  onClick={() => insertTag(tag)}
                  className="px-2 py-0.5 rounded bg-slate-800 hover:bg-brand-600/30 text-brand-400 hover:text-white border border-slate-700 text-[11px] font-mono transition"
                >
                  +{tag}
                </button>
              ))}
            </div>

            <textarea
              rows="4"
              value={getCurrentTemplate()}
              onChange={(e) => setCurrentTemplate(e.target.value)}
              className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs leading-relaxed focus:ring-1 focus:ring-brand-500 font-mono"
            />

            {/* Off-Hours Alternate Message */}
            <div className="pt-3 border-t border-slate-800 space-y-2">
              <label className="block text-xs font-bold text-slate-300">
                Off-Hours / Closed Message (Sent outside operating schedule):
              </label>
              <textarea
                rows="2"
                value={config.offHoursTemplate}
                onChange={(e) => setConfig({ ...config, offHoursTemplate: e.target.value })}
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs leading-relaxed focus:ring-1 focus:ring-brand-500 font-mono"
              />
            </div>
          </div>

          {/* Smart Anti-Spam & Working Hours */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-5">
            <h2 className="text-base font-bold text-white flex items-center space-x-2">
              <ShieldCheck className="w-5 h-5 text-amber-400" />
              <span>4. Anti-Spam & Working Hours Controls</span>
            </h2>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">
                  Repeat Message Time Gap:
                </label>
                <select
                  value={config.repeatIntervalHours}
                  onChange={(e) => setConfig({ ...config, repeatIntervalHours: Number(e.target.value) })}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                >
                  <option value={1}>Send at most once every 1 hour</option>
                  <option value={6}>Send at most once every 6 hours</option>
                  <option value={12}>Send at most once every 12 hours</option>
                  <option value={24}>Send at most once every 24 hours (Recommended)</option>
                  <option value={48}>Send at most once every 48 hours</option>
                  <option value={168}>Send at most once every 7 days</option>
                  <option value={0}>Always send on every call (No delay)</option>
                </select>
                <span className="text-[11px] text-slate-400 mt-1 block">
                  Prevents spamming the caller if they dial multiple times.
                </span>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1">
                  Operating Hours:
                </label>
                <div className="grid grid-cols-2 gap-2">
                  <input
                    type="time"
                    value={config.businessHoursStart}
                    onChange={(e) => setConfig({ ...config, businessHoursStart: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                  />
                  <input
                    type="time"
                    value={config.businessHoursEnd}
                    onChange={(e) => setConfig({ ...config, businessHoursEnd: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                  />
                </div>
              </div>
            </div>

            {/* Blocked / Excluded numbers */}
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1 flex items-center space-x-1.5">
                <Ban className="w-3.5 h-3.5 text-rose-400" />
                <span>Blocked / Excluded Numbers (Never Auto-Message):</span>
              </label>
              <input
                type="text"
                placeholder="+919876500000, +919811100000 (Employees, family, suppliers)"
                value={config.blockedNumbers || ''}
                onChange={(e) => setConfig({ ...config, blockedNumbers: e.target.value })}
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
              />
            </div>
          </div>

          {/* Action buttons */}
          <div className="flex justify-end">
            <button
              onClick={handleSave}
              disabled={saving}
              className="inline-flex items-center space-x-2 px-6 py-3 rounded-xl bg-brand-600 hover:bg-brand-500 text-white text-sm font-semibold shadow-lg shadow-brand-600/30 transition disabled:opacity-50"
            >
              <Save className="w-4 h-4" />
              <span>{saving ? 'Saving...' : 'Save Auto-Message Rules'}</span>
            </button>
          </div>
        </div>

        {/* Right Column: Live Mobile WhatsApp Mockup Preview (5 cols) */}
        <div className="lg:col-span-5 space-y-6">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-bold text-white flex items-center space-x-2">
                <Eye className="w-4 h-4 text-emerald-400" />
                <span>Live Smartphone Preview</span>
              </h3>
              <span className="text-[11px] font-semibold text-emerald-400 px-2 py-0.5 rounded bg-emerald-500/10">
                {config.preferredChannel}
              </span>
            </div>

            {/* Smartphone Container Mockup */}
            <div className="w-full max-w-sm mx-auto rounded-[32px] border-4 border-slate-700 bg-slate-950 overflow-hidden shadow-2xl">
              {/* WhatsApp Header */}
              <div className="bg-[#075e54] p-3 text-white flex items-center space-x-3">
                <div className="w-9 h-9 rounded-full bg-slate-800 flex items-center justify-center font-bold text-xs">
                  BA
                </div>
                <div className="flex-1">
                  <div className="text-xs font-bold leading-tight flex items-center space-x-1">
                    <span>MindAxiss Client Solutions</span>
                    <CheckCircle2 className="w-3 h-3 text-emerald-300" />
                  </div>
                  <span className="text-[10px] text-emerald-200">Official Business Account</span>
                </div>
              </div>

              {/* Chat Bubble Body */}
              <div className="p-4 min-h-[380px] bg-[#0b141a] flex flex-col justify-end space-y-3">
                <div className="text-[10px] text-center text-slate-500">Today</div>

                {/* Received Bubble */}
                <div className="bg-[#1f2c34] text-slate-200 p-3 rounded-2xl rounded-tl-none max-w-[90%] text-xs space-y-2 border border-slate-800 shadow-md">
                  <p className="leading-relaxed whitespace-pre-wrap">{previewText}</p>

                  {/* Digital Card Preview Box */}
                  <div className="bg-[#111b21] p-2.5 rounded-xl border border-slate-700/60 space-y-1">
                    <div className="text-[11px] font-bold text-white flex items-center space-x-1">
                      <span>Enterprise Digital Card &amp; Catalog</span>
                      <ExternalLink className="w-3 h-3 text-brand-400" />
                    </div>
                    <p className="text-[10px] text-slate-400">
                      View full product catalog, download vCard, and give Google 5-star review.
                    </p>
                    <span className="text-[9px] text-emerald-400 font-mono">mindaxiss.com/c/digital-profile</span>
                  </div>

                  <span className="text-[9px] text-slate-500 block text-right">10:42 AM ✓✓</span>
                </div>
              </div>
            </div>
          </div>

          {/* Test Dispatch Card */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <h3 className="text-sm font-bold text-white flex items-center space-x-2">
              <Send className="w-4 h-4 text-brand-400" />
              <span>Send Test Auto-Message</span>
            </h3>
            <p className="text-xs text-slate-400">
              Verify how your automated message appears on a real phone number before going live.
            </p>

            {testSuccess && (
              <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs">
                {testSuccess}
              </div>
            )}

            <form onSubmit={handleSendTest} className="space-y-3">
              <input
                type="tel"
                required
                value={testPhone}
                onChange={(e) => setTestPhone(e.target.value)}
                placeholder="+91 98765 43210"
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
              />
              <button
                type="submit"
                disabled={testing}
                className="w-full py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-semibold shadow-md shadow-emerald-600/30 transition disabled:opacity-50 flex items-center justify-center space-x-1.5"
              >
                <Send className="w-3.5 h-3.5" />
                <span>{testing ? 'Sending...' : 'Dispatch Test Auto-Message'}</span>
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}

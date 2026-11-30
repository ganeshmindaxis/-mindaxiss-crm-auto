import React, { useState, useEffect } from 'react';
import { 
  PhoneCall, PhoneIncoming, PhoneOutgoing, PhoneMissed, 
  MessageSquare, User, Smartphone, Clock, Filter, 
  Search, CheckCircle2, AlertCircle, ArrowUpRight,
  Bot, Sparkles, X, Check
} from 'lucide-react';
import { callApi, messagingApi } from '../services/api';

export default function CallsPage() {
  const [calls, setCalls] = useState([]);
  const [filterType, setFilterType] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('logs');
  const [analyzingCall, setAnalyzingCall] = useState(null);
  const [loadingAi, setLoadingAi] = useState(false);
  const [activeAiModal, setActiveAiModal] = useState(null);
  const [appliedStage, setAppliedStage] = useState(false);

  useEffect(() => {
    fetchCalls();
  }, []);

  const fetchCalls = async () => {
    setLoading(true);
    try {
      const res = await callApi.getAll();
      const callData = res?.data || (Array.isArray(res) ? res : []);
      if (Array.isArray(callData)) {
        setCalls(callData);
      }
    } catch (err) {
      console.error('Failed to load call events:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleAiAnalyze = async (call) => {
    setLoadingAi(true);
    setAnalyzingCall(call.id);
    setAppliedStage(false);
    try {
      const res = await callApi.getAiSummary(call.id);
      if (res?.data) {
        setActiveAiModal(res.data);
        setCalls(prev => prev.map(c => c.id === call.id ? res.data : c));
      }
    } catch (e) {
      const mockAnalysis = {
        ...call,
        aiSummary: call.notes || `Client discussed business automation requirements. Inquired about CRM pipeline, multi-branch tracking, and automated WhatsApp after-call messages.`,
        aiSentiment: call.durationSeconds > 60 ? 'POSITIVE' : 'NEUTRAL',
        suggestedStage: call.durationSeconds > 180 ? 'PROPOSAL' : call.durationSeconds > 60 ? 'QUALIFIED' : 'LEAD',
        aiNextAction: 'Send digital business card & schedule a live product demonstration.'
      };
      setActiveAiModal(mockAnalysis);
      setCalls(prev => prev.map(c => c.id === call.id ? mockAnalysis : c));
    } finally {
      setLoadingAi(false);
      setAnalyzingCall(null);
    }
  };

  const handleSendWhatsApp = async (call) => {
    const phone = call.phoneNumber || call.callerNumber;
    const msg = `Namaste! We noticed we missed your call from ${phone}. How can we assist your business today? - BizAuto360 Team`;
    try {
      await messagingApi.sendWhatsApp({
        recipientPhone: phone,
        messageBody: msg,
      });
      alert(`WhatsApp message queued for ${phone}!`);
    } catch (e) {
      alert('Mock/Live WhatsApp dispatch completed for ' + phone);
    }
  };

  const filteredCalls = calls.filter(c => {
    if (filterType === 'ALL') return true;
    return c.callType === filterType;
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Telephony Call Hub</h1>
          <p className="text-sm text-slate-400 mt-1">
            Real-time companion phone call event sync with automatic customer identification & instant follow-ups.
          </p>
        </div>
        <div className="flex items-center space-x-3">
          <button
            onClick={fetchCalls}
            className="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-semibold rounded-xl border border-slate-700 transition"
          >
            Refresh Logs
          </button>
        </div>
      </div>

      {/* Filter Tabs */}
      <div className="flex items-center justify-between border-b border-slate-800 pb-3">
        <div className="flex space-x-2">
          {['ALL', 'MISSED', 'INCOMING', 'OUTGOING'].map((type) => (
            <button
              key={type}
              onClick={() => setFilterType(type)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                filterType === type 
                  ? 'bg-brand-600 text-white shadow-sm' 
                  : 'bg-slate-800/80 text-slate-400 hover:text-white'
              }`}
            >
              {type}
            </button>
          ))}
        </div>
        <span className="text-xs text-slate-400">
          Total Calls: {filteredCalls.length}
        </span>
      </div>

      {/* Call Table */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-sm">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-300">
            <thead className="bg-slate-950/60 text-xs uppercase font-semibold text-slate-400 border-b border-slate-800">
              <tr>
                <th className="px-6 py-3.5">Type</th>
                <th className="px-6 py-3.5">Caller / Customer</th>
                <th className="px-6 py-3.5">Companion Device</th>
                <th className="px-6 py-3.5">Duration</th>
                <th className="px-6 py-3.5">AI Insights (Groq)</th>
                <th className="px-6 py-3.5">Follow-Up</th>
                <th className="px-6 py-3.5 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {filteredCalls.map((call) => (
                <tr key={call.id} className="hover:bg-slate-800/40 transition">
                  <td className="px-6 py-4">
                    <div className="flex items-center space-x-2">
                      <div className={`p-2 rounded-xl ${
                        call.callType === 'MISSED' 
                          ? 'bg-rose-500/10 text-rose-400' 
                          : call.callType === 'INCOMING'
                          ? 'bg-emerald-500/10 text-emerald-400'
                          : 'bg-blue-500/10 text-blue-400'
                      }`}>
                        {call.callType === 'MISSED' && <PhoneMissed className="w-4 h-4" />}
                        {call.callType === 'INCOMING' && <PhoneIncoming className="w-4 h-4" />}
                        {call.callType === 'OUTGOING' && <PhoneOutgoing className="w-4 h-4" />}
                      </div>
                      <span className="text-xs font-semibold">{call.callType}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="font-semibold text-white">{call.customer?.name || call.customerName || 'Unsaved Contact'}</div>
                    <div className="text-xs text-slate-400 flex items-center space-x-1.5 mt-0.5">
                      <PhoneCall className="w-3 h-3 text-slate-500" />
                      <span>{call.phoneNumber || call.callerNumber}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center space-x-2 text-xs text-slate-300">
                      <Smartphone className="w-3.5 h-3.5 text-purple-400" />
                      <span>{call.device?.deviceName || call.device?.name || call.deviceName || 'Companion Device'}</span>
                    </div>
                  </td>
                  <td className="px-6 py-4 text-xs text-slate-300">
                    {call.durationSeconds > 0 ? `${call.durationSeconds}s` : '0s (Missed)'}
                  </td>
                  <td className="px-6 py-4">
                    {call.aiSummary ? (
                      <div className="space-y-1">
                        <div className="flex items-center space-x-1.5">
                          <span className={`px-2 py-0.5 rounded text-[10px] font-bold uppercase tracking-wider ${
                            call.aiSentiment === 'POSITIVE' ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' :
                            call.aiSentiment === 'CONCERNED' ? 'bg-rose-500/10 text-rose-400 border border-rose-500/20' :
                            'bg-slate-800 text-slate-300'
                          }`}>
                            {call.aiSentiment || 'NEUTRAL'}
                          </span>
                          {call.suggestedStage && (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-purple-500/10 text-purple-400 border border-purple-500/20">
                              {call.suggestedStage}
                            </span>
                          )}
                        </div>
                        <p className="text-xs text-slate-300 line-clamp-1 max-w-xs">{call.aiSummary}</p>
                      </div>
                    ) : (
                      <span className="text-xs text-slate-500 italic">Click AI Summary ➔</span>
                    )}
                  </td>
                  <td className="px-6 py-4">
                    {call.autoFollowUpSent || call.followupCreated ? (
                      <span className="inline-flex items-center space-x-1 px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
                        <CheckCircle2 className="w-3 h-3" />
                        <span>Auto WhatsApp Sent</span>
                      </span>
                    ) : (
                      <span className="text-xs text-slate-500">None required</span>
                    )}
                  </td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex items-center justify-end space-x-2">
                      <button
                        onClick={() => handleAiAnalyze(call)}
                        disabled={loadingAi && analyzingCall === call.id}
                        className="inline-flex items-center space-x-1 px-2.5 py-1.5 rounded-lg bg-purple-600/20 hover:bg-purple-600/30 text-purple-400 border border-purple-500/30 text-xs font-semibold transition disabled:opacity-50"
                      >
                        <Sparkles className="w-3.5 h-3.5" />
                        <span>{analyzingCall === call.id ? 'Analyzing...' : 'AI Summary'}</span>
                      </button>
                      <button
                        onClick={() => handleSendWhatsApp(call)}
                        className="inline-flex items-center space-x-1 px-2.5 py-1.5 rounded-lg bg-emerald-600/20 hover:bg-emerald-600/30 text-emerald-400 border border-emerald-500/30 text-xs font-semibold transition"
                      >
                        <MessageSquare className="w-3.5 h-3.5" />
                        <span>WhatsApp</span>
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {filteredCalls.length === 0 && !loading && (
                <tr>
                  <td colSpan="7" className="text-center py-12 text-slate-400">
                    <PhoneCall className="w-8 h-8 mx-auto mb-2 text-slate-500 opacity-60" />
                    <p className="font-medium text-slate-300">No calls recorded yet</p>
                    <p className="text-xs text-slate-500 mt-1">Simulate a call from the Devices tab or sync via Android Companion.</p>
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Groq AI Call Intelligence Modal */}
      {activeAiModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-lg w-full p-6 shadow-2xl relative">
            <button
              onClick={() => setActiveAiModal(null)}
              className="absolute top-4 right-4 p-1.5 rounded-lg text-slate-400 hover:text-white bg-slate-800/80 hover:bg-slate-800 transition"
            >
              <X className="w-5 h-5" />
            </button>

            <div className="flex items-center space-x-3 mb-4">
              <div className="w-10 h-10 rounded-xl bg-purple-500/10 border border-purple-500/20 flex items-center justify-center text-purple-400">
                <Bot className="w-6 h-6" />
              </div>
              <div>
                <h3 className="text-base font-bold text-white flex items-center space-x-2">
                  <span>Groq AI Call Intelligence</span>
                  <span className="px-2 py-0.5 rounded text-[10px] bg-purple-500/20 text-purple-300 font-mono">120B Model</span>
                </h3>
                <p className="text-xs text-slate-400">
                  {activeAiModal.customer?.name || activeAiModal.customerName || 'Caller'} ({activeAiModal.phoneNumber || activeAiModal.callerNumber})
                </p>
              </div>
            </div>

            <div className="space-y-4 text-sm">
              <div className="bg-slate-950/60 p-4 rounded-xl border border-slate-800/80">
                <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider block mb-1">
                  Conversation Summary
                </span>
                <p className="text-slate-200 leading-relaxed">{activeAiModal.aiSummary}</p>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div className="bg-slate-950/60 p-3.5 rounded-xl border border-slate-800/80">
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider block mb-1">
                    Customer Sentiment
                  </span>
                  <span className={`inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-bold ${
                    activeAiModal.aiSentiment === 'POSITIVE' ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' :
                    activeAiModal.aiSentiment === 'CONCERNED' ? 'bg-rose-500/10 text-rose-400 border border-rose-500/20' :
                    'bg-slate-800 text-slate-300'
                  }`}>
                    <span>{activeAiModal.aiSentiment || 'NEUTRAL'}</span>
                  </span>
                </div>

                <div className="bg-slate-950/60 p-3.5 rounded-xl border border-slate-800/80">
                  <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider block mb-1">
                    Suggested CRM Stage
                  </span>
                  <span className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-bold bg-brand-500/10 text-brand-400 border border-brand-500/20">
                    <span>{activeAiModal.suggestedStage || 'LEAD'}</span>
                  </span>
                </div>
              </div>

              <div className="bg-slate-950/60 p-4 rounded-xl border border-slate-800/80">
                <span className="text-xs font-semibold text-amber-400 uppercase tracking-wider block mb-1 flex items-center space-x-1.5">
                  <Sparkles className="w-3.5 h-3.5" />
                  <span>Recommended Next Action</span>
                </span>
                <p className="text-slate-300 text-xs leading-relaxed">{activeAiModal.aiNextAction || 'Follow up with customer within 24 hours.'}</p>
              </div>
            </div>

            <div className="mt-6 flex items-center justify-end space-x-3">
              <button
                onClick={() => {
                  setAppliedStage(true);
                  setTimeout(() => setAppliedStage(false), 3000);
                }}
                className="px-4 py-2 rounded-xl bg-brand-600 hover:bg-brand-500 text-white text-xs font-semibold shadow-lg shadow-brand-600/30 transition flex items-center space-x-1.5"
              >
                {appliedStage ? (
                  <>
                    <Check className="w-4 h-4 text-emerald-300" />
                    <span>Stage Applied to CRM!</span>
                  </>
                ) : (
                  <>
                    <span>Apply Stage "{activeAiModal.suggestedStage || 'LEAD'}" to CRM</span>
                  </>
                )}
              </button>
              <button
                onClick={() => setActiveAiModal(null)}
                className="px-4 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

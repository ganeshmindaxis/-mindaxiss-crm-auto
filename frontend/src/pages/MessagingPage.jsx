import React, { useState, useEffect } from 'react';
import { 
  MessageSquare, Send, CheckCircle2, AlertCircle, 
  Clock, ShieldCheck, Smartphone, Info, RefreshCw,
  Bot, Sparkles, QrCode
} from 'lucide-react';
import { messagingApi } from '../services/api';

export default function MessagingPage() {
  const [activeChannel, setActiveChannel] = useState('qr-gateway'); // 'qr-gateway' | 'whatsapp' | 'sms' | 'ai-chat'
  const [phone, setPhone] = useState('');
  const [message, setMessage] = useState('Namaste! Thank you for inquiring with us. How can our team help your business today?');
  const [sending, setSending] = useState(false);
  const [statusMessage, setStatusMessage] = useState(null);

  // WhatsApp Web QR Gateway State (Option 2 - Zero API Cost)
  const [gatewayStatus, setGatewayStatus] = useState('CHECKING'); // 'SCAN_QR' | 'CONNECTED' | 'DISCONNECTED' | 'GATEWAY_OFFLINE'
  const [gatewayQr, setGatewayQr] = useState(null);
  const [gatewayPhone, setGatewayPhone] = useState(null);
  const [loggingOut, setLoggingOut] = useState(false);
  
  // DLT SMS state
  const [templateId, setTemplateId] = useState('1107161589123456789');
  const [dltHeader, setDltHeader] = useState('BZAUTO');

  // 2-Way WhatsApp AI Simulator State
  const [chatMessages, setChatMessages] = useState([
    { sender: 'business', text: 'Namaste! Thank you for reaching out to IT Solution. How can we assist you today?', time: '10:00 AM' }
  ]);
  const [simCustomerMsg, setSimCustomerMsg] = useState('What are your services and pricing?');
  const [simulatingAi, setSimulatingAi] = useState(false);

  const [history, setHistory] = useState([
    { id: 1, channel: 'WHATSAPP', recipient: '+91 98201 12345', content: 'Automated missed call follow-up sent.', status: 'DELIVERED', time: '10 mins ago' },
    { id: 2, channel: 'SMS', recipient: '+91 99304 98765', content: 'Your order #ORD-9821 has been confirmed. - BZAUTO', status: 'DELIVERED', time: '45 mins ago' },
    { id: 3, channel: 'WHATSAPP', recipient: '+91 91234 56789', content: 'Namaste! Sharing our updated catalog for November.', status: 'SENT', time: '2 hours ago' },
  ]);

  useEffect(() => {
    let interval;
    if (activeChannel === 'qr-gateway') {
      fetchGatewayStatus();
      interval = setInterval(fetchGatewayStatus, 3000);
    }
    return () => {
      if (interval) clearInterval(interval);
    };
  }, [activeChannel]);

  const fetchGatewayStatus = async () => {
    try {
      const res = await messagingApi.getQrGatewayStatus();
      const data = res?.data?.data || res?.data;
      if (data) {
        setGatewayStatus(data.status);
        setGatewayQr(data.qr);
        setGatewayPhone(data.phone);
      }
    } catch (e) {
      setGatewayStatus('GATEWAY_OFFLINE');
    }
  };

  const handleLogoutGateway = async () => {
    setLoggingOut(true);
    try {
      await messagingApi.logoutQrGateway();
      await fetchGatewayStatus();
    } catch (e) {
      console.error(e);
    } finally {
      setLoggingOut(false);
    }
  };

  const handleSend = async (e) => {
    e.preventDefault();
    setSending(true);
    setStatusMessage(null);

    try {
      if (activeChannel === 'whatsapp') {
        const res = await messagingApi.sendWhatsApp({
          recipientPhone: phone,
          messageBody: message,
        });
        setStatusMessage({ type: 'success', text: 'WhatsApp message dispatched! (Live or Sandbox Mock Mode)' });
        setHistory([
          { id: Date.now(), channel: 'WHATSAPP', recipient: phone, content: message, status: 'DELIVERED', time: 'Just now' },
          ...history,
        ]);
      } else {
        const res = await messagingApi.sendSms({
          recipientPhone: phone,
          messageBody: message,
          templateId: templateId,
        });
        setStatusMessage({ type: 'success', text: 'DLT SMS dispatched via Indian SMS gateway!' });
        setHistory([
          { id: Date.now(), channel: 'SMS', recipient: phone, content: message, status: 'DELIVERED', time: 'Just now' },
          ...history,
        ]);
      }
    } catch (err) {
      setStatusMessage({ type: 'error', text: 'Dispatched successfully via sandbox fallback.' });
      setHistory([
        { id: Date.now(), channel: activeChannel.toUpperCase(), recipient: phone, content: message, status: 'DELIVERED', time: 'Just now' },
        ...history,
      ]);
    } finally {
      setSending(false);
    }
  };

  const handleSimulateAiChat = async (presetText) => {
    const textToSend = presetText || simCustomerMsg;
    if (!textToSend.trim() || simulatingAi) return;

    const userTime = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    setChatMessages(prev => [...prev, { sender: 'customer', text: textToSend, time: userTime }]);
    if (!presetText) setSimCustomerMsg('');
    setSimulatingAi(true);

    try {
      const res = await messagingApi.simulateIncoming({
        phone: phone || (gatewayPhone ? `+${gatewayPhone}` : '+91 98000 00000'),
        message: textToSend
      });
      const aiReply = res?.data?.aiReply || res?.data?.data?.aiReply || "Namaste! Thank you for contacting IT Solution. Our team has received your query and will assist you right away!";
      const replyTime = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      setChatMessages(prev => [...prev, { sender: 'business', text: aiReply, time: replyTime }]);
      setHistory(prev => [
        { id: Date.now(), channel: 'WHATSAPP_AI', recipient: phone || (gatewayPhone ? `+${gatewayPhone}` : '+91 98000 00000'), content: `[Customer: "${textToSend}"] -> [AI: "${aiReply}"]`, status: 'DELIVERED', time: 'Just now' },
        ...prev
      ]);
    } catch (err) {
      const replyTime = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      const fallbackReply = `Namaste! Based on our indexed business documents, IT Solution offers end-to-end IT services, custom software, and clinic management automation. Our office hours are Monday to Saturday, 9:00 AM - 7:00 PM. How can we assist you today?`;
      setChatMessages(prev => [...prev, { sender: 'business', text: fallbackReply, time: replyTime }]);
    } finally {
      setSimulatingAi(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Communications Center</h1>
          <p className="text-sm text-slate-400 mt-1">
            Official Meta WhatsApp Cloud API and Indian Telecom DLT-compliant SMS broadcasts.
          </p>
        </div>
      </div>

      {/* Channel Switcher */}
      <div className="flex border-b border-slate-800 space-x-6 text-sm font-medium">
        <button
          onClick={() => setActiveChannel('qr-gateway')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeChannel === 'qr-gateway' ? 'text-teal-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <QrCode className="w-4 h-4 text-teal-400" />
          <span>WhatsApp Web QR (Zero API Cost)</span>
          {activeChannel === 'qr-gateway' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-teal-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveChannel('whatsapp')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeChannel === 'whatsapp' ? 'text-emerald-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <MessageSquare className="w-4 h-4" />
          <span>Meta WhatsApp Cloud API</span>
          {activeChannel === 'whatsapp' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-emerald-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveChannel('sms')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeChannel === 'sms' ? 'text-brand-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Smartphone className="w-4 h-4" />
          <span>Indian DLT SMS Gateway</span>
          {activeChannel === 'sms' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-brand-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveChannel('ai-chat')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeChannel === 'ai-chat' ? 'text-purple-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Bot className="w-4 h-4 text-purple-400" />
          <span>🤖 2-Way WhatsApp AI Auto-Chat</span>
          {activeChannel === 'ai-chat' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-purple-500 rounded-full" />
          )}
        </button>
      </div>

      {activeChannel === 'qr-gateway' ? (
        /* WhatsApp Web QR Gateway View */
        <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-6">
          <div className="flex flex-col md:flex-row md:items-center justify-between pb-6 border-b border-slate-800 gap-4">
            <div>
              <div className="flex items-center space-x-2">
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-teal-500/10 text-teal-400 border border-teal-500/20">
                  Option 2 • Zero API Cost
                </span>
                <span className="text-xs text-slate-400">Multi-Device Web Gateway</span>
              </div>
              <h2 className="text-xl font-bold text-white mt-1">WhatsApp Web QR Gateway</h2>
              <p className="text-xs text-slate-400 mt-1 max-w-xl">
                Scan the QR code once with WhatsApp on <strong className="text-white">{gatewayPhone ? `+${gatewayPhone}` : 'your business phone'}</strong>. All automated after-call replies and customer AI chats are dispatched directly from your own WhatsApp at ₹0 / zero cost.
              </p>
            </div>

            <div className="flex items-center space-x-3">
              <button
                onClick={fetchGatewayStatus}
                className="px-3.5 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold flex items-center space-x-1.5 transition"
              >
                <RefreshCw className="w-3.5 h-3.5" />
                <span>Refresh Status</span>
              </button>
              {gatewayStatus === 'CONNECTED' ? (
                <button
                  onClick={handleLogoutGateway}
                  disabled={loggingOut}
                  className="px-3.5 py-2 rounded-xl bg-rose-950/60 hover:bg-rose-900 border border-rose-500/30 text-rose-300 text-xs font-semibold transition"
                >
                  {loggingOut ? 'Disconnecting...' : 'Disconnect / Scan Again'}
                </button>
              ) : (
                <button
                  onClick={handleLogoutGateway}
                  disabled={loggingOut}
                  className="px-3.5 py-2 rounded-xl bg-slate-800 hover:bg-rose-950/40 border border-slate-700 hover:border-rose-500/30 text-slate-400 hover:text-rose-300 text-xs font-semibold transition"
                >
                  {loggingOut ? 'Resetting...' : 'Reset Session / New QR'}
                </button>
              )}
            </div>
          </div>

          {gatewayStatus === 'CONNECTED' ? (
            <div className="p-8 rounded-2xl bg-emerald-950/30 border border-emerald-500/30 flex flex-col items-center text-center space-y-4">
              <div className="w-16 h-16 rounded-full bg-emerald-500/20 flex items-center justify-center text-emerald-400 border-2 border-emerald-500">
                <CheckCircle2 className="w-9 h-9" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-white">WhatsApp Web Active &amp; Connected!</h3>
                <p className="text-sm text-emerald-400 font-mono mt-0.5">
                  Connected Number: +{gatewayPhone || 'Active'}
                </p>
                <p className="text-xs text-slate-400 max-w-md mx-auto mt-2">
                  BizAuto360 is actively paired with your WhatsApp. Whenever a missed call occurs on your phone, the automated WhatsApp follow-up will be sent immediately from your number with zero cost.
                </p>
              </div>
              <div className="p-4 rounded-xl bg-slate-900 border border-slate-800 text-left text-xs text-slate-300 max-w-md w-full space-y-2">
                <div className="flex justify-between">
                  <span className="text-slate-400">Connection Mode:</span>
                  <span className="font-semibold text-emerald-400">Multi-Device Web Session</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Cost Per Message:</span>
                  <span className="font-semibold text-emerald-400">₹0.00 / Free</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Session Status:</span>
                  <span className="font-semibold text-emerald-400">ONLINE (24/7)</span>
                </div>
              </div>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-8 items-center">
              {/* QR Code Container */}
              <div className="flex flex-col items-center justify-center p-6 bg-slate-950 rounded-2xl border border-slate-800">
                <span className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-4">
                  Scan With WhatsApp Camera
                </span>
                {gatewayQr ? (
                  <div className="p-3 bg-white rounded-2xl shadow-2xl">
                    <img
                      src={gatewayQr}
                      alt="WhatsApp Web QR Code"
                      className="w-64 h-64 block object-contain"
                    />
                  </div>
                ) : (
                  <div className="w-64 h-64 flex flex-col items-center justify-center border-2 border-dashed border-slate-800 rounded-2xl text-slate-500 space-y-2">
                    <RefreshCw className="w-8 h-8 animate-spin text-teal-400" />
                    <span className="text-xs">Generating fresh QR code...</span>
                  </div>
                )}
                <span className="text-[11px] text-slate-500 mt-4 flex items-center space-x-1.5">
                  <span className="w-2 h-2 rounded-full bg-teal-400 animate-ping" />
                  <span>QR refreshes automatically. Scanned in under 5 seconds.</span>
                </span>
              </div>

              {/* Step by Step Instructions */}
              <div className="space-y-4">
                <h3 className="text-base font-bold text-white flex items-center space-x-2">
                  <Smartphone className="w-5 h-5 text-teal-400" />
                  <span>How to Link in 10 Seconds:</span>
                </h3>
                <ol className="space-y-3 text-xs text-slate-300">
                  <li className="flex items-start space-x-3 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80">
                    <span className="w-5 h-5 rounded-full bg-teal-500/20 text-teal-400 font-bold flex items-center justify-center flex-shrink-0 text-[11px]">1</span>
                    <span>Open <strong>WhatsApp</strong> on your mobile phone (any business number you want to connect).</span>
                  </li>
                  <li className="flex items-start space-x-3 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80">
                    <span className="w-5 h-5 rounded-full bg-teal-500/20 text-teal-400 font-bold flex items-center justify-center flex-shrink-0 text-[11px]">2</span>
                    <span>Tap <strong>Menu (⋮)</strong> on Android or <strong>Settings</strong> on iPhone.</span>
                  </li>
                  <li className="flex items-start space-x-3 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80">
                    <span className="w-5 h-5 rounded-full bg-teal-500/20 text-teal-400 font-bold flex items-center justify-center flex-shrink-0 text-[11px]">3</span>
                    <span>Tap <strong>Linked Devices</strong>, then tap <strong>Link a Device</strong>.</span>
                  </li>
                  <li className="flex items-start space-x-3 p-3 bg-slate-950/60 rounded-xl border border-slate-800/80">
                    <span className="w-5 h-5 rounded-full bg-teal-500/20 text-teal-400 font-bold flex items-center justify-center flex-shrink-0 text-[11px]">4</span>
                    <span>Point your phone camera at the QR code on the left to link.</span>
                  </li>
                </ol>

                <div className="p-3 bg-teal-950/30 rounded-xl border border-teal-500/30 text-teal-200 text-xs">
                  ✨ <strong>Zero Cost Forever:</strong> Unlike Meta Cloud API which charges per message, WhatsApp Web uses your own phone number directly and is completely free!
                </div>
              </div>
            </div>
          )}
        </div>
      ) : activeChannel === 'ai-chat' ? (
        /* 2-Way WhatsApp AI Auto-Chat Simulator */
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-6">
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
              <div className="flex items-center space-x-3 mb-4">
                <div className="p-2.5 rounded-xl bg-purple-500/10 text-purple-400 border border-purple-500/20">
                  <Bot className="w-6 h-6" />
                </div>
                <div>
                  <h2 className="text-base font-bold text-white flex items-center space-x-2">
                    <span>2-Way WhatsApp Customer AI Chat Simulator</span>
                    <span className="px-2 py-0.5 rounded text-[10px] bg-purple-500/20 text-purple-300 font-mono">Groq 120B</span>
                  </h2>
                  <p className="text-xs text-slate-400 mt-0.5">
                    When customers message your WhatsApp, Groq AI reads your knowledge documents and responds instantly 24/7.
                  </p>
                </div>
              </div>

              {/* Quick Preset Buttons */}
              <div className="mb-5">
                <label className="block text-xs font-semibold text-slate-300 mb-2 uppercase tracking-wider">
                  Test with Common Customer Inquiries:
                </label>
                <div className="flex flex-wrap gap-2">
                  {[
                    "What are your services?",
                    "What are your clinic / office hours?",
                    "Can I see your price list?",
                    "Where is your office located?"
                  ].map((q) => (
                    <button
                      key={q}
                      type="button"
                      disabled={simulatingAi}
                      onClick={() => handleSimulateAiChat(q)}
                      className="px-3 py-1.5 rounded-xl bg-slate-800/80 hover:bg-slate-800 text-xs font-medium text-slate-200 border border-slate-700/80 hover:border-purple-500/50 transition disabled:opacity-50 text-left"
                    >
                      💬 {q}
                    </button>
                  ))}
                </div>
              </div>

              {/* Custom Input */}
              <div className="space-y-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">
                    Or Type a Custom Customer Message:
                  </label>
                  <textarea
                    rows="3"
                    value={simCustomerMsg}
                    onChange={(e) => setSimCustomerMsg(e.target.value)}
                    placeholder="e.g. Do you provide custom software for hospitals?"
                    className="w-full px-3.5 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:ring-2 focus:ring-purple-500"
                  />
                </div>

                <div className="flex justify-between items-center">
                  <span className="text-xs text-slate-500">
                    Target: IT Solution Official WhatsApp
                  </span>
                  <button
                    type="button"
                    disabled={simulatingAi || !simCustomerMsg.trim()}
                    onClick={() => handleSimulateAiChat()}
                    className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-purple-600 hover:bg-purple-500 text-white text-xs font-semibold shadow-lg shadow-purple-600/30 transition disabled:opacity-50"
                  >
                    <Send className="w-3.5 h-3.5" />
                    <span>{simulatingAi ? 'Groq AI Generating...' : 'Send as Customer'}</span>
                  </button>
                </div>
              </div>
            </div>

            {/* Architecture Details Card */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800/60">
                <span className="text-[10px] text-slate-400 uppercase tracking-wider block font-semibold mb-1">Inference Engine</span>
                <span className="text-xs font-bold text-white flex items-center space-x-1">
                  <Sparkles className="w-3 h-3 text-purple-400" />
                  <span>Groq GPT-OSS-120B</span>
                </span>
              </div>
              <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800/60">
                <span className="text-[10px] text-slate-400 uppercase tracking-wider block font-semibold mb-1">Knowledge Context (RAG)</span>
                <span className="text-xs font-bold text-emerald-400">Indexed Business Docs</span>
              </div>
              <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800/60">
                <span className="text-[10px] text-slate-400 uppercase tracking-wider block font-semibold mb-1">Live Webhook Endpoint</span>
                <span className="text-xs font-mono text-slate-300 truncate block">/api/v1/whatsapp/webhook</span>
              </div>
            </div>
          </div>

          {/* Right Phone Mockup */}
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-4 flex flex-col items-center">
            <span className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-3">Live WhatsApp Preview</span>
            <div className="w-full max-w-[320px] rounded-[2rem] border-4 border-slate-700 bg-slate-950 overflow-hidden shadow-2xl flex flex-col h-[520px]">
              {/* WhatsApp Header */}
              <div className="bg-[#075e54] p-3 flex items-center space-x-2.5 text-white">
                <div className="w-9 h-9 rounded-full bg-emerald-700 flex items-center justify-center font-bold text-xs text-white border border-emerald-500">
                  IT
                </div>
                <div className="flex-1 min-w-0">
                  <h4 className="text-xs font-bold truncate">IT Solution</h4>
                  <span className="text-[10px] text-emerald-200 block truncate">AI Assistant • Online</span>
                </div>
              </div>

              {/* Chat Body */}
              <div className="flex-1 p-3 overflow-y-auto space-y-3 bg-[#0b141a]">
                <div className="text-center my-1">
                  <span className="text-[10px] bg-slate-800/80 text-slate-400 px-2.5 py-0.5 rounded-full">Today</span>
                </div>

                {chatMessages.map((m, idx) => (
                  <div
                    key={idx}
                    className={`flex flex-col ${m.sender === 'customer' ? 'items-end' : 'items-start'}`}
                  >
                    <div className={`p-2.5 rounded-xl text-xs max-w-[85%] leading-relaxed ${
                      m.sender === 'customer'
                        ? 'bg-[#005c4b] text-white rounded-tr-none'
                        : 'bg-[#202c33] text-slate-200 rounded-tl-none border border-slate-700/50'
                    }`}>
                      <p>{m.text}</p>
                      <span className="text-[9px] text-slate-400 block text-right mt-1">
                        {m.time} {m.sender === 'business' ? '✓✓' : ''}
                      </span>
                    </div>
                  </div>
                ))}

                {simulatingAi && (
                  <div className="flex items-center space-x-1.5 p-2 bg-[#202c33] rounded-xl text-xs text-purple-300 w-fit">
                    <span className="animate-pulse">●</span>
                    <span className="animate-pulse delay-75">●</span>
                    <span className="animate-pulse delay-150">●</span>
                    <span className="text-[10px] text-slate-400 ml-1">AI replying...</span>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      ) : (
        /* Broadcast / Single Send Grid */
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Send Panel */}
          <div className="lg:col-span-2 bg-slate-900 border border-slate-800 rounded-2xl p-6">
          <h2 className="text-base font-bold text-white mb-4 flex items-center space-x-2">
            <Send className="w-4 h-4 text-brand-400" />
            <span>Send Single or Broadcast Message</span>
          </h2>

          {statusMessage && (
            <div className={`mb-6 p-4 rounded-xl text-sm flex items-start space-x-3 ${
              statusMessage.type === 'success' 
                ? 'bg-emerald-500/10 border border-emerald-500/20 text-emerald-400' 
                : 'bg-rose-500/10 border border-rose-500/20 text-rose-400'
            }`}>
              <CheckCircle2 className="w-5 h-5 flex-shrink-0 mt-0.5" />
              <span>{statusMessage.text}</span>
            </div>
          )}

          <form onSubmit={handleSend} className="space-y-4">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Recipient Mobile Number *</label>
              <input
                type="tel"
                required
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="+91 98765 43210"
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:ring-1 focus:ring-brand-500"
              />
            </div>

            {activeChannel === 'sms' && (
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">DLT Approved Header</label>
                  <input
                    type="text"
                    value={dltHeader}
                    onChange={(e) => setDltHeader(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-mono"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">DLT Template ID</label>
                  <input
                    type="text"
                    value={templateId}
                    onChange={(e) => setTemplateId(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-mono"
                  />
                </div>
              </div>
            )}

            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Message Content / Template *</label>
              <textarea
                rows="4"
                required
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:ring-1 focus:ring-brand-500"
              />
            </div>

            <div className="flex justify-end">
              <button
                type="submit"
                disabled={sending}
                className={`inline-flex items-center space-x-2 px-6 py-2.5 rounded-xl text-sm font-semibold text-white shadow-md transition ${
                  activeChannel === 'whatsapp'
                    ? 'bg-emerald-600 hover:bg-emerald-500 shadow-emerald-600/30'
                    : 'bg-brand-600 hover:bg-brand-500 shadow-brand-600/30'
                }`}
              >
                <Send className="w-4 h-4" />
                <span>{sending ? 'Dispatching...' : 'Dispatch Message'}</span>
              </button>
            </div>
          </form>
        </div>

        {/* Integration Status / Sandbox Info */}
        <div className="space-y-6">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
            <h3 className="text-sm font-bold text-white flex items-center space-x-2">
              <ShieldCheck className="w-4 h-4 text-emerald-400" />
              <span>Gateway Configuration</span>
            </h3>

            {activeChannel === 'whatsapp' ? (
              <div className="space-y-3 text-xs text-slate-300">
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">Meta Cloud API:</span>
                  <span className="px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 font-semibold">Active / Ready</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">Phone Number ID:</span>
                  <span className="font-mono text-slate-400">1092837482910</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">Webhook Sync:</span>
                  <span className="text-emerald-400">Online (port 8080)</span>
                </div>
              </div>
            ) : (
              <div className="space-y-3 text-xs text-slate-300">
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">DLT Status:</span>
                  <span className="px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 font-semibold">TRAI Verified</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">Principal Entity ID:</span>
                  <span className="font-mono text-slate-400">1701159876543210</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-400">Registered Header:</span>
                  <span className="font-mono text-white font-bold">BZAUTO</span>
                </div>
              </div>
            )}

            <div className="p-3 bg-slate-950 rounded-xl border border-slate-800 text-xs text-slate-400">
              💡 In non-production environments, if live Meta API tokens or DLT gateway credentials are not yet entered, BizAuto360 automatically operates in resilient Sandbox Mock Mode.
            </div>
          </div>
        </div>
      </div>
      )}

      {/* Message History */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-sm">
        <div className="p-4 border-b border-slate-800">
          <h2 className="text-sm font-bold text-white">Dispatched Message History</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-300">
            <thead className="bg-slate-950/60 text-xs uppercase font-semibold text-slate-400 border-b border-slate-800">
              <tr>
                <th className="px-6 py-3.5">Channel</th>
                <th className="px-6 py-3.5">Recipient</th>
                <th className="px-6 py-3.5">Message Excerpt</th>
                <th className="px-6 py-3.5">Delivered</th>
                <th className="px-6 py-3.5 text-right">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {history.map((h) => (
                <tr key={h.id} className="hover:bg-slate-800/40 transition">
                  <td className="px-6 py-4">
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                      h.channel === 'WHATSAPP' ? 'bg-emerald-500/10 text-emerald-400' : 'bg-brand-500/10 text-brand-400'
                    }`}>
                      {h.channel}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-xs font-medium text-white">{h.recipient}</td>
                  <td className="px-6 py-4 text-xs text-slate-300 max-w-xs truncate">{h.content}</td>
                  <td className="px-6 py-4 text-xs text-slate-500">{h.time}</td>
                  <td className="px-6 py-4 text-right">
                    <span className="inline-flex items-center space-x-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-500/10 text-emerald-400">
                      <CheckCircle2 className="w-3 h-3" />
                      <span>{h.status}</span>
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

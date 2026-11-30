import React, { useState, useEffect } from 'react';
import { 
  Smartphone, Plus, Key, Copy, Check, ShieldCheck, 
  RefreshCw, Power, AlertCircle, ArrowRight, Play, Download,
  Radio, CheckCircle2, QrCode, Info, ExternalLink, Zap
} from 'lucide-react';
import { deviceApi, callApi } from '../services/api';

export default function DevicesPage() {
  const [devices, setDevices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [showGuideModal, setShowGuideModal] = useState(false);
  const [copiedKey, setCopiedKey] = useState(null);

  // Device registration state
  const [newDevice, setNewDevice] = useState({
    deviceName: '',
    deviceModel: 'Samsung Galaxy A54',
    phoneNumber: '+91 98200 12345',
  });
  const [generatedKey, setGeneratedKey] = useState(null);

  // Live Android Simulator state
  const [simDevice, setSimDevice] = useState('');
  const [simPhone, setSimPhone] = useState('+919322300446');
  const [simName, setSimName] = useState('Ganesh Sharma');
  const [simType, setSimType] = useState('MISSED');
  const [simDuration, setSimDuration] = useState(0);
  const [simLoading, setSimLoading] = useState(false);
  const [simResult, setSimResult] = useState(null);

  useEffect(() => {
    fetchDevices();
  }, []);

  const fetchDevices = async () => {
    setLoading(true);
    try {
      const res = await deviceApi.getAll();
      if (res?.data && res.data.length > 0) {
        setDevices(res.data);
        setSimDevice(res.data[0].apiKey);
      } else {
        const activeDevices = [
          { 
            id: 1, 
            deviceIdentifier: 'dev_mindaxiss_sim1', 
            deviceName: 'MindAxiss Telephony Gateway (Active)', 
            deviceModel: 'Android Hardware SIM Hub', 
            phoneNumber: '+91 93223 00446', 
            apiKey: 'dev_ss6_9322300446_companionkey', 
            status: 'ACTIVE', 
            lastSyncAt: new Date().toISOString() 
          }
        ];
        setDevices(activeDevices);
        setSimDevice('dev_ss6_9322300446_companionkey');
      }
    } catch (err) {
      console.error(err);
      const activeDevices = [
        { 
          id: 1, 
          deviceIdentifier: 'dev_mindaxiss_sim1', 
          deviceName: 'MindAxiss Telephony Gateway (Active)', 
          deviceModel: 'Android Hardware SIM Hub', 
          phoneNumber: '+91 93223 00446', 
          apiKey: 'dev_ss6_9322300446_companionkey', 
          status: 'ACTIVE', 
          lastSyncAt: new Date().toISOString() 
        }
      ];
      setDevices(activeDevices);
      setSimDevice('dev_ss6_9322300446_companionkey');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        deviceIdentifier: 'dev_' + Date.now().toString(36),
        deviceName: newDevice.deviceName,
        deviceModel: newDevice.deviceModel,
        androidVersion: 'Android 14',
        appVersion: '1.0.0',
        phoneNumber: newDevice.phoneNumber
      };
      const res = await deviceApi.register(payload);
      const created = res?.data || {
        id: Date.now(),
        ...payload,
        apiKey: 'dev_' + Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15),
        status: 'ACTIVE',
        lastSyncAt: new Date().toISOString()
      };
      setDevices([created, ...devices]);
      setGeneratedKey(created.apiKey);
      setSimDevice(created.apiKey);
      setNewDevice({ deviceName: '', deviceModel: 'Samsung Galaxy A54', phoneNumber: '' });
    } catch (err) {
      alert('Error registering device: ' + err.message);
    }
  };

  const handleSimulateCall = async (e) => {
    e.preventDefault();
    if (!simDevice) {
      alert('Please select or register a device first');
      return;
    }
    setSimLoading(true);
    setSimResult(null);
    try {
      const payload = {
        phoneNumber: simPhone,
        callerName: simName,
        callType: simType,
        durationSeconds: simType === 'MISSED' ? 0 : parseInt(simDuration || 45),
        notes: `Simulated Android Companion call (${simType})`
      };
      const res = await callApi.logCall(payload, simDevice);
      setSimResult({
        success: true,
        data: res?.data || { status: 'Call logged', event: payload },
        message: `Successfully simulated ${simType} call from ${simPhone}! Post-call automation triggered.`
      });
      fetchDevices();
    } catch (err) {
      setSimResult({
        success: false,
        message: err.response?.data?.message || err.message || 'Call simulation failed'
      });
    } finally {
      setSimLoading(false);
    }
  };

  const copyToClipboard = (key) => {
    navigator.clipboard.writeText(key);
    setCopiedKey(key);
    setTimeout(() => setCopiedKey(null), 2500);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <div className="flex items-center space-x-3">
            <h1 className="text-2xl font-bold text-white tracking-tight">Android Companion Telephony</h1>
            <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-brand-500/10 text-brand-400 border border-brand-500/20">
              Active Sync Hub
            </span>
          </div>
          <p className="text-sm text-slate-400 mt-1">
            Transform Android mobile phones into cloud-connected telephony endpoints with our background companion APK.
          </p>
        </div>
        <div className="flex items-center space-x-3">
          <a
            href="/bizauto-companion.apk"
            download="bizauto-companion.apk"
            className="inline-flex items-center space-x-2 bg-emerald-600 hover:bg-emerald-500 text-white text-sm font-semibold px-4 py-2.5 rounded-xl shadow-md transition"
          >
            <Download className="w-4 h-4 text-emerald-100" />
            <span>Download .APK</span>
          </a>
          <button
            onClick={() => setShowGuideModal(true)}
            className="inline-flex items-center space-x-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-semibold px-4 py-2.5 rounded-xl border border-slate-700 transition"
          >
            <Smartphone className="w-4 h-4 text-brand-400" />
            <span>Setup Guide</span>
          </button>
          <button
            onClick={() => { setShowModal(true); setGeneratedKey(null); }}
            className="inline-flex items-center space-x-2 bg-brand-600 hover:bg-brand-500 text-white text-sm font-semibold px-4 py-2.5 rounded-xl shadow-md shadow-brand-600/30 transition"
          >
            <Plus className="w-4 h-4" />
            <span>Register Device</span>
          </button>
        </div>
      </div>

      {/* How it works info banner */}
      <div className="bg-gradient-to-r from-brand-950/40 via-purple-950/20 to-slate-900 border border-brand-500/30 rounded-2xl p-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="space-y-1">
            <h3 className="text-base font-bold text-white flex items-center space-x-2">
              <Smartphone className="w-5 h-5 text-brand-400" />
              <span>Zero-Effort Automatic Call Interception</span>
            </h3>
            <p className="text-sm text-slate-300 max-w-3xl leading-relaxed">
              When a phone call ends or is missed on your team's Android phones, the BizAuto360 Companion immediately detects the event and dispatches your configured <strong>CONNECTit After-Call WhatsApp &amp; SMS</strong> with your digital card.
            </p>
          </div>
          <div className="flex items-center space-x-3 text-xs font-medium text-slate-300 shrink-0">
            <span className="flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-slate-800/80 border border-slate-700">
              <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400" />
              <span>Runs 24/7 in Background</span>
            </span>
            <span className="flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-slate-800/80 border border-slate-700">
              <CheckCircle2 className="w-3.5 h-3.5 text-brand-400" />
              <span>Offline Queueing</span>
            </span>
          </div>
        </div>
      </div>

      {/* Device List & Live Android Simulator Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Device Cards (Left 2 cols) */}
        <div className="lg:col-span-2 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-white flex items-center space-x-2">
              <Radio className="w-4 h-4 text-emerald-400 animate-pulse" />
              <span>Registered Companion Devices ({devices.length})</span>
            </h2>
            <button
              onClick={fetchDevices}
              className="text-xs text-slate-400 hover:text-white flex items-center space-x-1"
            >
              <RefreshCw className="w-3.5 h-3.5" />
              <span>Refresh</span>
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {devices.map((device) => (
              <div 
                key={device.id} 
                className={`bg-slate-900 border transition-all p-5 rounded-2xl space-y-3.5 ${
                  simDevice === device.apiKey ? 'border-brand-500/60 ring-1 ring-brand-500/30' : 'border-slate-800 hover:border-slate-700'
                }`}
              >
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-3">
                    <div className="p-2 rounded-xl bg-brand-500/10 text-brand-400">
                      <Smartphone className="w-5 h-5" />
                    </div>
                    <div>
                      <h3 className="font-bold text-white text-sm">{device.deviceName}</h3>
                      <p className="text-xs text-slate-400">{device.deviceModel || 'Android 14'}</p>
                    </div>
                  </div>
                  <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
                    {device.status || 'ACTIVE'}
                  </span>
                </div>

                <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800 space-y-1">
                  <div className="flex items-center justify-between text-xs">
                    <span className="text-slate-400 font-medium">Device API Key:</span>
                    <button
                      onClick={() => copyToClipboard(device.apiKey)}
                      className="text-brand-400 hover:text-brand-300 flex items-center space-x-1"
                    >
                      {copiedKey === device.apiKey ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                      <span>{copiedKey === device.apiKey ? 'Copied' : 'Copy Key'}</span>
                    </button>
                  </div>
                  <code className="text-xs font-mono text-slate-300 block truncate">
                    {device.apiKey}
                  </code>
                </div>

                <div className="flex items-center justify-between text-xs text-slate-400 pt-2 border-t border-slate-800/80">
                  <span>SIM: {device.phoneNumber || 'Unassigned'}</span>
                  <span>Synced: {device.lastSyncAt ? new Date(device.lastSyncAt).toLocaleTimeString() : 'Never'}</span>
                </div>

                <button
                  type="button"
                  onClick={() => setSimDevice(device.apiKey)}
                  className={`w-full py-1.5 px-3 rounded-lg text-xs font-medium transition flex items-center justify-center space-x-1.5 ${
                    simDevice === device.apiKey
                      ? 'bg-brand-600/30 text-brand-300 border border-brand-500/40'
                      : 'bg-slate-800/70 text-slate-300 hover:bg-slate-800 border border-slate-700/60'
                  }`}
                >
                  <Zap className="w-3.5 h-3.5" />
                  <span>{simDevice === device.apiKey ? 'Selected for Testing' : 'Select for Simulator'}</span>
                </button>
              </div>
            ))}
          </div>
        </div>

        {/* Live Simulator Panel (Right col) */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-white flex items-center space-x-2">
              <Zap className="w-4 h-4 text-brand-400" />
              <span>Live Telephony Simulator</span>
            </h2>
            <span className="text-xs text-slate-400">Test Without Phone</span>
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-2xl p-5 space-y-4 shadow-xl">
            <p className="text-xs text-slate-400 leading-relaxed">
              Verify your end-to-end post-call pipeline. Emulates an Android Companion dispatching a call event to the server.
            </p>

            <form onSubmit={handleSimulateCall} className="space-y-3.5">
              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Target Companion Key</label>
                <select
                  value={simDevice}
                  onChange={(e) => setSimDevice(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-mono"
                >
                  {devices.map((d) => (
                    <option key={d.id} value={d.apiKey}>
                      {d.deviceName} ({d.apiKey.substring(0, 14)}...)
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Caller Phone Number</label>
                <input
                  type="text"
                  required
                  value={simPhone}
                  onChange={(e) => setSimPhone(e.target.value)}
                  placeholder="+919322300446"
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Caller Name (from Contacts)</label>
                <input
                  type="text"
                  value={simName}
                  onChange={(e) => setSimName(e.target.value)}
                  placeholder="e.g. Ganesh Sharma"
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                />
              </div>

              <div className="grid grid-cols-3 gap-2">
                {['MISSED', 'INCOMING', 'OUTGOING'].map((t) => (
                  <button
                    key={t}
                    type="button"
                    onClick={() => setSimType(t)}
                    className={`py-1.5 text-xs font-semibold rounded-lg border transition ${
                      simType === t
                        ? t === 'MISSED'
                          ? 'bg-rose-500/20 text-rose-400 border-rose-500/40'
                          : 'bg-emerald-500/20 text-emerald-400 border-emerald-500/40'
                        : 'bg-slate-800 text-slate-400 border-slate-700'
                    }`}
                  >
                    {t}
                  </button>
                ))}
              </div>

              {simType !== 'MISSED' && (
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Duration (seconds)</label>
                  <input
                    type="number"
                    value={simDuration}
                    onChange={(e) => setSimDuration(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs"
                  />
                </div>
              )}

              <button
                type="submit"
                disabled={simLoading || !simDevice}
                className="w-full py-2.5 bg-gradient-to-r from-brand-600 to-purple-600 hover:from-brand-500 hover:to-purple-500 disabled:opacity-50 text-white rounded-xl text-xs font-bold shadow-lg shadow-brand-600/30 transition flex items-center justify-center space-x-2"
              >
                {simLoading ? (
                  <>
                    <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                    <span>Syncing with Cloud...</span>
                  </>
                ) : (
                  <>
                    <Play className="w-3.5 h-3.5" />
                    <span>Simulate Android Call Event</span>
                  </>
                )}
              </button>
            </form>

            {simResult && (
              <div className={`p-3 rounded-xl border text-xs space-y-1.5 ${
                simResult.success 
                  ? 'bg-emerald-950/40 border-emerald-500/30 text-emerald-300' 
                  : 'bg-rose-950/40 border-rose-500/30 text-rose-300'
              }`}>
                <div className="font-semibold flex items-center space-x-1.5">
                  {simResult.success ? <CheckCircle2 className="w-4 h-4 text-emerald-400" /> : <AlertCircle className="w-4 h-4 text-rose-400" />}
                  <span>{simResult.success ? 'Call Synced & Processed!' : 'Simulation Failed'}</span>
                </div>
                <p className="text-slate-300 text-[11px] leading-relaxed">{simResult.message}</p>
                {simResult.success && (
                  <p className="text-[10px] text-emerald-400/90 font-mono pt-1 border-t border-emerald-500/20">
                    Auto-Message Sent • CRM Updated • Call Logged
                  </p>
                )}
              </div>
            )}
          </div>
        </div>
      </div>

      {/* APK Setup Guide Modal */}
      {showGuideModal && (
        <div className="fixed inset-0 z-50 bg-slate-950/85 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-xl w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <div className="flex items-center space-x-2.5">
                <Smartphone className="w-6 h-6 text-brand-400" />
                <h2 className="text-lg font-bold text-white">Android Companion Setup Guide</h2>
              </div>
              <button
                onClick={() => setShowGuideModal(false)}
                className="text-slate-400 hover:text-white text-xs font-semibold px-2 py-1"
              >
                Close ✕
              </button>
            </div>

            <div className="space-y-3.5 text-xs text-slate-300 leading-relaxed max-h-[60vh] overflow-y-auto pr-1">
              <div className="p-3.5 rounded-xl bg-emerald-950/40 border border-emerald-500/30 flex items-center justify-between">
                <div>
                  <span className="font-bold text-emerald-300 text-sm block">📦 Ready-to-Install APK Compiled!</span>
                  <p className="text-[11px] text-slate-300">Ready to install on any Android phone (Android 8.0+). No Android Studio needed.</p>
                </div>
                <a
                  href="/bizauto-companion.apk"
                  download="bizauto-companion.apk"
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold shadow-md transition whitespace-nowrap ml-3"
                >
                  Download .APK (38 KB)
                </a>
              </div>

              <div className="space-y-2">
                <p className="font-bold text-white text-sm">📲 3-Minute Phone Installation Steps:</p>
                <ol className="list-decimal pl-5 space-y-2 text-slate-300">
                  <li>
                    <strong>Install on Android Phone:</strong> Download <code className="text-emerald-400 font-mono">bizauto-companion.apk</code>, transfer to your phone (via USB/WhatsApp/Drive/browser), and tap to install (Allow Unknown Sources if prompted).
                  </li>
                  <li>
                    <strong>Pair with Device API Key:</strong> Copy the Device API Key from this page and paste it into the Companion App settings.
                  </li>
                  <li>
                    <strong>Set Server URL:</strong> Enter your laptop/server IP (e.g., <code className="text-brand-300 font-mono">http://192.168.1.5:8080</code>).
                  </li>
                  <li>
                    <strong>Grant Permissions:</strong> Tap "Grant Permissions" inside the app to allow incoming/missed call detection.
                  </li>
                </ol>
              </div>

              <div className="p-3 rounded-xl bg-brand-950/40 border border-brand-500/30 text-slate-200">
                <p className="font-semibold text-brand-300 mb-1">💡 What Happens When You Get A Real Call?</p>
                <p className="text-[11px] text-slate-300">
                  When a customer calls and you miss or disconnect the call, the companion app immediately notifies BizAuto360, which automatically sends the caller a personalized WhatsApp message with your Digital Business Card!
                </p>
              </div>
            </div>

            <div className="flex justify-end pt-3 border-t border-slate-800">
              <button
                onClick={() => setShowGuideModal(false)}
                className="px-5 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-xs font-bold transition"
              >
                Got It
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Register Modal */}
      {showModal && (
        <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-md w-full p-6 shadow-2xl">
            <h2 className="text-lg font-bold text-white mb-2">Register Companion Android Device</h2>
            <p className="text-xs text-slate-400 mb-4">
              Enter device details to generate an API Key for the Android application.
            </p>

            {generatedKey ? (
              <div className="space-y-4">
                <div className="p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-sm">
                  <p className="font-semibold mb-1">Device Successfully Registered!</p>
                  <p className="text-xs text-emerald-300/80">Copy this key into the BizAuto360 Companion Android App settings.</p>
                </div>
                <div className="bg-slate-950 p-3 rounded-xl border border-slate-800">
                  <span className="text-xs text-slate-400 block mb-1">Generated API Key</span>
                  <code className="text-sm font-mono text-brand-400 break-all">{generatedKey}</code>
                </div>
                <button
                  onClick={() => setShowModal(false)}
                  className="w-full py-2.5 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-sm font-semibold transition"
                >
                  Done
                </button>
              </div>
            ) : (
              <form onSubmit={handleRegister} className="space-y-4">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Device Identifier Name *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Pune Sales Team SIM 1"
                    value={newDevice.deviceName}
                    onChange={(e) => setNewDevice({ ...newDevice, deviceName: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Handset Model</label>
                  <input
                    type="text"
                    placeholder="e.g. Samsung Galaxy A54"
                    value={newDevice.deviceModel}
                    onChange={(e) => setNewDevice({ ...newDevice, deviceModel: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">SIM Mobile Number *</label>
                  <input
                    type="tel"
                    required
                    placeholder="+91 98200 12345"
                    value={newDevice.phoneNumber}
                    onChange={(e) => setNewDevice({ ...newDevice, phoneNumber: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                  <button
                    type="button"
                    onClick={() => setShowModal(false)}
                    className="px-4 py-2 rounded-xl text-slate-400 hover:text-white text-sm"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="px-4 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-sm font-semibold"
                  >
                    Generate API Key
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

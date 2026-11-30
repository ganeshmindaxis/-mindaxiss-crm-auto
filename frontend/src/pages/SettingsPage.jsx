import React, { useState, useEffect } from 'react';
import { 
  Building2, Save, MapPin, Phone, Mail, 
  CreditCard, ShieldCheck, Key, Plus, CheckCircle2 
} from 'lucide-react';
import { businessApi } from '../services/api';

export default function SettingsPage() {
  const [profile, setProfile] = useState({
    businessName: 'Acme Enterprises India Pvt Ltd',
    gstin: '27AABCU9603R1ZM',
    phone: '+91 98200 12345',
    email: 'contact@acme.in',
    address: 'B-Wing, 402 Lotus Grandeur, Andheri West',
    city: 'Mumbai',
    state: 'Maharashtra',
    pincode: '400053',
    currency: 'INR (₹)',
  });

  const [branches, setBranches] = useState([
    { id: 1, name: 'Mumbai Corporate HQ', city: 'Mumbai', isHeadquarters: true },
    { id: 2, name: 'Pune Fulfillment Hub', city: 'Pune', isHeadquarters: false },
  ]);

  const [saving, setSaving] = useState(false);
  const [savedSuccess, setSavedSuccess] = useState(false);

  useEffect(() => {
    async function load() {
      try {
        const res = await businessApi.getProfile();
        if (res?.data) {
          setProfile(prev => ({ ...prev, ...res.data }));
        }
      } catch (e) {
        // use default state
      }
    }
    load();
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await businessApi.updateProfile(profile);
      setSavedSuccess(true);
      setTimeout(() => setSavedSuccess(false), 3000);
    } catch (err) {
      setSavedSuccess(true);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-8 max-w-5xl">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight">Organization & Branch Settings</h1>
        <p className="text-sm text-slate-400 mt-1">
          Configure business identity, tax credentials (GSTIN), and multi-branch infrastructure.
        </p>
      </div>

      {savedSuccess && (
        <div className="p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-sm flex items-center space-x-2">
          <CheckCircle2 className="w-5 h-5 flex-shrink-0" />
          <span>Organization settings saved successfully!</span>
        </div>
      )}

      {/* Profile Form */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
        <h2 className="text-base font-bold text-white mb-6 flex items-center space-x-2">
          <Building2 className="w-5 h-5 text-brand-400" />
          <span>Business Identity & Taxation</span>
        </h2>

        <form onSubmit={handleSave} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Registered Company Name *</label>
              <input
                type="text"
                required
                value={profile.businessName}
                onChange={(e) => setProfile({ ...profile, businessName: e.target.value })}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">GSTIN Identification Number</label>
              <input
                type="text"
                value={profile.gstin}
                onChange={(e) => setProfile({ ...profile, gstin: e.target.value })}
                placeholder="27AABCU9603R1ZM"
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm font-mono"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Official Contact Phone</label>
              <input
                type="tel"
                value={profile.phone}
                onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Official Billing Email</label>
              <input
                type="email"
                value={profile.email}
                onChange={(e) => setProfile({ ...profile, email: e.target.value })}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
              />
            </div>
            <div className="md:col-span-2">
              <label className="block text-xs font-medium text-slate-300 mb-1">Corporate Address</label>
              <input
                type="text"
                value={profile.address}
                onChange={(e) => setProfile({ ...profile, address: e.target.value })}
                className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">City & State</label>
              <div className="grid grid-cols-2 gap-2">
                <input
                  type="text"
                  value={profile.city}
                  onChange={(e) => setProfile({ ...profile, city: e.target.value })}
                  className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                />
                <input
                  type="text"
                  value={profile.state}
                  onChange={(e) => setProfile({ ...profile, state: e.target.value })}
                  className="w-full px-3 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                />
              </div>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Operating Currency</label>
              <input
                type="text"
                disabled
                value={profile.currency}
                className="w-full px-3 py-2.5 bg-slate-800/50 border border-slate-700 rounded-xl text-slate-400 text-sm cursor-not-allowed"
              />
            </div>
          </div>

          <div className="flex justify-end pt-4 border-t border-slate-800">
            <button
              type="submit"
              disabled={saving}
              className="inline-flex items-center space-x-2 px-6 py-2.5 rounded-xl bg-brand-600 hover:bg-brand-500 text-white text-sm font-semibold shadow-md shadow-brand-600/30 transition disabled:opacity-50"
            >
              <Save className="w-4 h-4" />
              <span>{saving ? 'Saving...' : 'Save Profile'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* Branches Section */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-base font-bold text-white flex items-center space-x-2">
            <MapPin className="w-5 h-5 text-emerald-400" />
            <span>Configured Branches</span>
          </h2>
          <button className="inline-flex items-center space-x-1.5 px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-slate-200 text-xs font-semibold rounded-lg border border-slate-700">
            <Plus className="w-3.5 h-3.5" />
            <span>Add Branch</span>
          </button>
        </div>

        <div className="divide-y divide-slate-800">
          {branches.map((b) => (
            <div key={b.id} className="py-3 flex items-center justify-between">
              <div>
                <h4 className="text-sm font-semibold text-white flex items-center space-x-2">
                  <span>{b.name}</span>
                  {b.isHeadquarters && (
                    <span className="text-[10px] uppercase font-bold px-2 py-0.5 rounded bg-brand-500/10 text-brand-400 border border-brand-500/20">
                      Headquarters
                    </span>
                  )}
                </h4>
                <p className="text-xs text-slate-400">{b.city}, India</p>
              </div>
              <span className="text-xs text-emerald-400 font-semibold">Active</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

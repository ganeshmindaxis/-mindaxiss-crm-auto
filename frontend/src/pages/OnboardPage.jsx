import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Building2, CheckCircle2, ArrowRight, Loader2, AlertCircle, Sparkles } from 'lucide-react';

export default function OnboardPage() {
  const navigate = useNavigate();
  const { onboard } = useAuth();

  const [formData, setFormData] = useState({
    businessName: '',
    slug: '',
    ownerName: '',
    email: '',
    phone: '',
    password: '',
    industry: 'Retail & Distribution',
    branchName: 'Main Headquarters',
    city: 'Mumbai',
    state: 'Maharashtra',
  });

  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleNameChange = (e) => {
    const val = e.target.value;
    const autoSlug = val.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
    setFormData({
      ...formData,
      businessName: val,
      slug: autoSlug
    });
    if (error) setError('');
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    if (error) setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    const nameParts = (formData.ownerName || '').trim().split(/\s+/);
    const firstName = nameParts[0] || 'Owner';
    const lastName = nameParts.slice(1).join(' ');

    try {
      const res = await onboard({
        businessName: formData.businessName.trim(),
        slug: formData.slug.trim().toLowerCase(),
        firstName: firstName,
        lastName: lastName,
        ownerName: formData.ownerName.trim(),
        email: formData.email.trim(),
        phone: formData.phone.trim(),
        businessEmail: formData.email.trim(),
        businessPhone: formData.phone.trim(),
        password: formData.password,
        industry: formData.industry,
        businessType: formData.industry,
        branchName: formData.branchName,
        city: formData.city,
        state: formData.state,
      });

      if (res && (res.success || res.accessToken || res.data)) {
        navigate('/dashboard');
      } else {
        setError(res?.message || 'Onboarding failed. Please review your information.');
      }
    } catch (err) {
      let errMsg = err?.response?.data?.message || err.message || 'Error communicating with server.';
      if (err?.response?.data?.errors && typeof err.response.data.errors === 'object') {
        const details = Object.entries(err.response.data.errors)
          .map(([f, m]) => `${f}: ${m}`)
          .join(', ');
        errMsg = `${errMsg} (${details})`;
      }
      setError(errMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
      <div className="sm:mx-auto sm:w-full sm:max-w-2xl text-center">
        <Link to="/" className="inline-flex items-center space-x-3 mb-4">
          <div className="w-12 h-12 rounded-xl bg-gradient-to-tr from-brand-600 to-purple-500 flex items-center justify-center shadow-lg shadow-brand-500/30">
            <Building2 className="w-7 h-7 text-white" />
          </div>
          <span className="text-3xl font-extrabold text-white tracking-tight">
            BizAuto<span className="text-brand-400">360</span>
          </span>
        </Link>
        <h2 className="text-3xl font-bold tracking-tight text-white">
          Launch Your Automation Stack in 60 Seconds
        </h2>
        <p className="mt-2 text-sm text-slate-400">
          Get started with a 14-day fully featured trial. No credit card required.
        </p>
      </div>

      <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-2xl">
        <div className="bg-slate-900 py-8 px-6 shadow-2xl rounded-2xl sm:px-10 border border-slate-800">
          {error && (
            <div className="mb-6 p-4 rounded-xl bg-rose-500/10 border border-rose-500/20 text-rose-400 text-sm flex items-start space-x-3">
              <AlertCircle className="w-5 h-5 flex-shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          <form className="space-y-6" onSubmit={handleSubmit}>
            <div className="border-b border-slate-800 pb-4">
              <h3 className="text-sm font-semibold text-brand-400 uppercase tracking-wider mb-4 flex items-center space-x-2">
                <Sparkles className="w-4 h-4" />
                <span>1. Business Details</span>
              </h3>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Company / Business Name *</label>
                  <input
                    name="businessName"
                    type="text"
                    required
                    placeholder="Sharma Logistics & Co"
                    value={formData.businessName}
                    onChange={handleNameChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Tenant Subdomain / Slug *</label>
                  <div className="flex">
                    <input
                      name="slug"
                      type="text"
                      required
                      placeholder="sharma-logistics"
                      value={formData.slug}
                      onChange={handleChange}
                      className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                    />
                  </div>
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Industry Sector</label>
                  <select
                    name="industry"
                    value={formData.industry}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  >
                    <option value="Retail & Distribution">Retail & Distribution</option>
                    <option value="Manufacturing & Wholesale">Manufacturing & Wholesale</option>
                    <option value="Real Estate & Infrastructure">Real Estate & Infrastructure</option>
                    <option value="Healthcare & Clinics">Healthcare & Clinics</option>
                    <option value="Automobile Dealership">Automobile Dealership</option>
                    <option value="Professional Services">Professional Services</option>
                    <option value="Education & Coaching">Education & Coaching</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Default Branch Name</label>
                  <input
                    name="branchName"
                    type="text"
                    value={formData.branchName}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
              </div>
            </div>

            <div>
              <h3 className="text-sm font-semibold text-brand-400 uppercase tracking-wider mb-4 flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4" />
                <span>2. Owner / Administrator Credentials</span>
              </h3>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Full Name *</label>
                  <input
                    name="ownerName"
                    type="text"
                    required
                    placeholder="Rajesh Sharma"
                    value={formData.ownerName}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Official Email Address *</label>
                  <input
                    name="email"
                    type="email"
                    required
                    placeholder="rajesh@sharmalogistics.com"
                    value={formData.email}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Mobile Phone (Calling & OTP) *</label>
                  <input
                    name="phone"
                    type="tel"
                    required
                    placeholder="+91 98765 43210"
                    value={formData.phone}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-300 mb-1">Secure Password *</label>
                  <input
                    name="password"
                    type="password"
                    required
                    placeholder="At least 8 characters"
                    value={formData.password}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-brand-500 text-sm"
                  />
                </div>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full flex items-center justify-center space-x-2 py-3.5 px-4 rounded-xl bg-brand-600 hover:bg-brand-500 text-white text-base font-semibold shadow-lg shadow-brand-600/30 transition disabled:opacity-50"
            >
              {loading ? (
                <>
                  <Loader2 className="w-5 h-5 animate-spin" />
                  <span>Configuring isolated workspace...</span>
                </>
              ) : (
                <>
                  <span>Create Workspace & Start 14-Day Free Trial</span>
                  <ArrowRight className="w-5 h-5" />
                </>
              )}
            </button>
          </form>

          <div className="mt-6 text-center text-sm text-slate-400">
            Already registered?{' '}
            <Link to="/login" className="font-medium text-brand-400 hover:text-brand-300">
              Sign in here
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}

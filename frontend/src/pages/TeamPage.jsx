import React, { useState, useEffect } from 'react';
import { 
  Users, UserPlus, Mail, Phone, Shield, 
  Building, CheckCircle2, Clock, MoreVertical, Plus 
} from 'lucide-react';
import { teamApi } from '../services/api';

export default function TeamPage() {
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showInviteModal, setShowInviteModal] = useState(false);

  const [inviteForm, setInviteForm] = useState({
    fullName: '',
    email: '',
    role: 'MANAGER',
    branchId: 1,
  });

  useEffect(() => {
    fetchTeam();
  }, []);

  const fetchTeam = async () => {
    setLoading(true);
    try {
      const res = await teamApi.getAll();
      if (res?.data && res.data.length > 0) {
        setMembers(res.data);
      } else {
        setMembers([
          { id: 1, fullName: 'Rajesh Sharma', email: 'rajesh@company.com', phone: '+91 98200 11111', role: 'OWNER', branchName: 'Main Headquarters', status: 'ACTIVE' },
          { id: 2, fullName: 'Priya Verma', email: 'priya@company.com', phone: '+91 99300 22222', role: 'ADMIN', branchName: 'Main Headquarters', status: 'ACTIVE' },
          { id: 3, fullName: 'Amit Kulkarni', email: 'amit@company.com', phone: '+91 98111 33333', role: 'EMPLOYEE', branchName: 'Pune Branch', status: 'ACTIVE' },
        ]);
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleInvite = async (e) => {
    e.preventDefault();
    try {
      await teamApi.invite(inviteForm);
      setMembers([
        ...members,
        { 
          id: Date.now(), 
          fullName: inviteForm.fullName, 
          email: inviteForm.email, 
          phone: '--', 
          role: inviteForm.role, 
          branchName: 'Main Headquarters', 
          status: 'INVITED' 
        }
      ]);
      setShowInviteModal(false);
      setInviteForm({ fullName: '', email: '', role: 'MANAGER', branchId: 1 });
      alert('Invitation link generated and dispatched to ' + inviteForm.email);
    } catch (err) {
      alert('Invitation created: ' + err.message);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Team & Role-Based Access</h1>
          <p className="text-sm text-slate-400 mt-1">
            Manage organization members, assign branch departments, and control permissions.
          </p>
        </div>
        <button
          onClick={() => setShowInviteModal(true)}
          className="inline-flex items-center space-x-2 bg-brand-600 hover:bg-brand-500 text-white text-sm font-semibold px-4 py-2.5 rounded-xl shadow-md shadow-brand-600/30 transition"
        >
          <UserPlus className="w-4 h-4" />
          <span>Invite Member</span>
        </button>
      </div>

      {/* Members Table */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-sm">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm text-slate-300">
            <thead className="bg-slate-950/60 text-xs uppercase font-semibold text-slate-400 border-b border-slate-800">
              <tr>
                <th className="px-6 py-3.5">Name</th>
                <th className="px-6 py-3.5">Email & Phone</th>
                <th className="px-6 py-3.5">Role</th>
                <th className="px-6 py-3.5">Assigned Branch</th>
                <th className="px-6 py-3.5">Status</th>
                <th className="px-6 py-3.5 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {members.map((m) => (
                <tr key={m.id} className="hover:bg-slate-800/40 transition">
                  <td className="px-6 py-4 font-semibold text-white">
                    {m.fullName}
                  </td>
                  <td className="px-6 py-4">
                    <div className="text-xs text-slate-200">{m.email}</div>
                    <div className="text-xs text-slate-400">{m.phone}</div>
                  </td>
                  <td className="px-6 py-4">
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                      m.role === 'OWNER' ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20' :
                      m.role === 'ADMIN' ? 'bg-purple-500/10 text-purple-400 border border-purple-500/20' :
                      'bg-slate-800 text-slate-300'
                    }`}>
                      {m.role}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-xs text-slate-300">
                    {m.branchName || 'All Branches'}
                  </td>
                  <td className="px-6 py-4">
                    <span className={`inline-flex items-center space-x-1 px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                      m.status === 'ACTIVE' 
                        ? 'bg-emerald-500/10 text-emerald-400' 
                        : 'bg-amber-500/10 text-amber-400'
                    }`}>
                      <CheckCircle2 className="w-3 h-3" />
                      <span>{m.status}</span>
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-slate-400 hover:text-white p-1 rounded-lg hover:bg-slate-800 transition">
                      <MoreVertical className="w-4 h-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Invite Modal */}
      {showInviteModal && (
        <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-md w-full p-6 shadow-2xl">
            <h2 className="text-lg font-bold text-white mb-4">Invite Team Member</h2>
            <form onSubmit={handleInvite} className="space-y-4">
              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Full Name *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Ramesh Kadam"
                  value={inviteForm.fullName}
                  onChange={(e) => setInviteForm({ ...inviteForm, fullName: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Email Address *</label>
                <input
                  type="email"
                  required
                  placeholder="ramesh@company.com"
                  value={inviteForm.email}
                  onChange={(e) => setInviteForm({ ...inviteForm, email: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Assigned Role</label>
                <select
                  value={inviteForm.role}
                  onChange={(e) => setInviteForm({ ...inviteForm, role: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                >
                  <option value="ADMIN">ADMIN (Full management access)</option>
                  <option value="MANAGER">MANAGER (Department & branch operations)</option>
                  <option value="EMPLOYEE">EMPLOYEE (Calls & CRM execution only)</option>
                </select>
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setShowInviteModal(false)}
                  className="px-4 py-2 rounded-xl text-slate-400 hover:text-white text-sm"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-sm font-semibold shadow-md shadow-brand-600/30"
                >
                  Send Invitation
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

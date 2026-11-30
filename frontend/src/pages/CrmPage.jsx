import React, { useState, useEffect } from 'react';
import { 
  Users, UserPlus, Search, Filter, Phone, Mail, 
  Building, Calendar, CheckSquare, Plus, MoreVertical,
  CheckCircle2, Clock, AlertCircle, ArrowRight
} from 'lucide-react';
import { crmApi } from '../services/api';

export default function CrmPage() {
  const [activeTab, setActiveTab] = useState('customers'); // 'customers' | 'leads' | 'deals' | 'tasks'
  const [customers, setCustomers] = useState([]);
  const [leads, setLeads] = useState([]);
  const [deals, setDeals] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [showAddModal, setShowAddModal] = useState(false);

  // New Customer Form State
  const [newCustomer, setNewCustomer] = useState({
    name: '',
    phone: '',
    email: '',
    company: '',
    city: 'Mumbai',
    tags: 'VIP, Retail'
  });

  useEffect(() => {
    fetchCrmData();
  }, [activeTab]);

  const fetchCrmData = async () => {
    setLoading(true);
    try {
      if (activeTab === 'customers') {
        const res = await crmApi.getCustomers();
        if (res?.data && res.data.length > 0) {
          setCustomers(res.data);
        } else {
          setCustomers([
            { id: 1, name: 'Anil Ambani & Co', phone: '+91 98200 11111', email: 'contact@anilcorp.in', company: 'Anil Enterprises', city: 'Mumbai', status: 'ACTIVE', totalOrders: 14, totalSpend: '₹12,40,000' },
            { id: 2, name: 'Radhika Jewellers', phone: '+91 97654 22222', email: 'sales@radhikajewels.com', company: 'Radhika Ltd', city: 'Surat', status: 'ACTIVE', totalOrders: 6, totalSpend: '₹8,90,000' },
            { id: 3, name: 'Modern Auto Ancillaries', phone: '+91 99887 33333', email: 'procure@modernauto.com', company: 'Modern Group', city: 'Pune', status: 'ACTIVE', totalOrders: 3, totalSpend: '₹4,10,000' }
          ]);
        }
      } else if (activeTab === 'leads') {
        const res = await crmApi.getLeads();
        if (res?.data && res.data.length > 0) {
          setLeads(res.data);
        } else {
          setLeads([
            { id: 1, contactName: 'Gaurav Singhal', phone: '+91 98111 44444', companyName: 'Singhal Steels', status: 'NEW', source: 'INCOMING_CALL', estimatedValue: '₹5,00,000' },
            { id: 2, contactName: 'Neha Kapoor', phone: '+91 98777 55555', companyName: 'Kapoor Logistics', status: 'QUALIFIED', source: 'WEBSITE', estimatedValue: '₹3,50,000' },
            { id: 3, contactName: 'Dinesh Patel', phone: '+91 99222 66666', companyName: 'Patel Agro Exports', status: 'PROPOSAL', source: 'WHATSAPP', estimatedValue: '₹12,00,000' }
          ]);
        }
      } else if (activeTab === 'deals') {
        const res = await crmApi.getDeals();
        if (res?.data && res.data.length > 0) {
          setDeals(res.data);
        } else {
          setDeals([
            { id: 1, title: 'Annual Enterprise Logistics Contract', dealValue: '₹15,00,000', stage: 'NEGOTIATION', probability: 80, expectedCloseDate: '2026-12-15' },
            { id: 2, title: 'Commercial Equipment Supply', dealValue: '₹4,50,000', stage: 'PROPOSAL', probability: 60, expectedCloseDate: '2026-12-05' },
            { id: 3, title: 'Fleet Automation Implementation', dealValue: '₹8,00,000', stage: 'QUALIFIED', probability: 40, expectedCloseDate: '2026-12-28' }
          ]);
        }
      } else if (activeTab === 'tasks') {
        const res = await crmApi.getTasks();
        if (res?.data && res.data.length > 0) {
          setTasks(res.data);
        } else {
          setTasks([
            { id: 1, title: 'Follow-up on missed call from Dinesh Patel', priority: 'HIGH', status: 'PENDING', dueDate: 'Today, 4:00 PM', assignedTo: 'Rajesh Sharma' },
            { id: 2, title: 'Send GST quotation to Singhal Steels', priority: 'MEDIUM', status: 'PENDING', dueDate: 'Tomorrow, 11:00 AM', assignedTo: 'Priya Verma' },
            { id: 3, title: 'Contract renewal verification for Anil Corp', priority: 'LOW', status: 'COMPLETED', dueDate: 'Yesterday', assignedTo: 'Rajesh Sharma' }
          ]);
        }
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCustomer = async (e) => {
    e.preventDefault();
    try {
      const res = await crmApi.createCustomer(newCustomer);
      if (res?.data) {
        setCustomers([res.data, ...customers]);
      } else {
        setCustomers([{ id: Date.now(), ...newCustomer, status: 'ACTIVE', totalOrders: 0, totalSpend: '₹0' }, ...customers]);
      }
      setShowAddModal(false);
      setNewCustomer({ name: '', phone: '', email: '', company: '', city: 'Mumbai', tags: '' });
    } catch (err) {
      alert('Failed to create customer: ' + (err.message || 'Error'));
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight">Customer Relationship Management</h1>
          <p className="text-sm text-slate-400 mt-1">
            Complete database of accounts, leads pipeline, multi-branch deals, and staff action items.
          </p>
        </div>
        <button
          onClick={() => setShowAddModal(true)}
          className="inline-flex items-center space-x-2 bg-brand-600 hover:bg-brand-500 text-white text-sm font-semibold px-4 py-2.5 rounded-xl shadow-md shadow-brand-600/30 transition"
        >
          <Plus className="w-4 h-4" />
          <span>Add {activeTab.slice(0, -1)}</span>
        </button>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-slate-800 space-x-8 text-sm font-medium">
        <button
          onClick={() => setActiveTab('customers')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'customers' ? 'text-brand-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Users className="w-4 h-4" />
          <span>Customers</span>
          {activeTab === 'customers' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-brand-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveTab('leads')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'leads' ? 'text-brand-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Filter className="w-4 h-4" />
          <span>Leads Pipeline</span>
          {activeTab === 'leads' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-brand-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveTab('deals')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'deals' ? 'text-brand-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Building className="w-4 h-4" />
          <span>Deals</span>
          {activeTab === 'deals' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-brand-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveTab('tasks')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'tasks' ? 'text-brand-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <CheckSquare className="w-4 h-4" />
          <span>Action Tasks</span>
          {activeTab === 'tasks' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-brand-500 rounded-full" />
          )}
        </button>
      </div>

      {/* Main Tab Content */}
      {activeTab === 'customers' && (
        <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-800 flex items-center justify-between">
            <div className="relative w-72">
              <Search className="w-4 h-4 text-slate-500 absolute left-3 top-3" />
              <input
                type="text"
                placeholder="Search customers by name, phone..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full pl-9 pr-4 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs placeholder-slate-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
              />
            </div>
            <span className="text-xs text-slate-400 font-medium">
              Showing {customers.length} verified accounts
            </span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-300">
              <thead className="bg-slate-950/50 text-xs uppercase font-semibold text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="px-6 py-3.5">Customer Name</th>
                  <th className="px-6 py-3.5">Contact Details</th>
                  <th className="px-6 py-3.5">Location</th>
                  <th className="px-6 py-3.5">Orders & Spend</th>
                  <th className="px-6 py-3.5">Status</th>
                  <th className="px-6 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {customers.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-800/40 transition">
                    <td className="px-6 py-4">
                      <div className="font-semibold text-white">{c.name}</div>
                      <div className="text-xs text-slate-400">{c.company}</div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-xs text-slate-200 flex items-center space-x-1.5">
                        <Phone className="w-3.5 h-3.5 text-brand-400" />
                        <span>{c.phone}</span>
                      </div>
                      <div className="text-xs text-slate-400 flex items-center space-x-1.5 mt-1">
                        <Mail className="w-3.5 h-3.5 text-slate-500" />
                        <span>{c.email}</span>
                      </div>
                    </td>
                    <td className="px-6 py-4 text-xs text-slate-300">
                      {c.city || 'India'}
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-xs font-semibold text-emerald-400">{c.totalSpend || '₹0'}</div>
                      <div className="text-xs text-slate-500">{c.totalOrders || 0} orders</div>
                    </td>
                    <td className="px-6 py-4">
                      <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
                        {c.status || 'ACTIVE'}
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
      )}

      {/* Leads Tab */}
      {activeTab === 'leads' && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {leads.map((lead) => (
            <div key={lead.id} className="bg-slate-900 border border-slate-800 p-5 rounded-2xl space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold px-2.5 py-1 rounded-full bg-brand-500/10 text-brand-400 border border-brand-500/20">
                  {lead.status}
                </span>
                <span className="text-sm font-bold text-emerald-400">{lead.estimatedValue}</span>
              </div>
              <div>
                <h3 className="font-bold text-white text-base">{lead.contactName}</h3>
                <p className="text-xs text-slate-400">{lead.companyName}</p>
              </div>
              <div className="text-xs text-slate-400 space-y-1 pt-2 border-t border-slate-800">
                <div className="flex items-center space-x-1.5">
                  <Phone className="w-3.5 h-3.5 text-brand-400" />
                  <span>{lead.phone}</span>
                </div>
                <div className="flex items-center space-x-1.5">
                  <Clock className="w-3.5 h-3.5 text-slate-500" />
                  <span>Source: {lead.source}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Deals Tab */}
      {activeTab === 'deals' && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {deals.map((deal) => (
            <div key={deal.id} className="bg-slate-900 border border-slate-800 p-5 rounded-2xl space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold px-2.5 py-1 rounded-full bg-purple-500/10 text-purple-400">
                  {deal.stage}
                </span>
                <span className="text-sm font-bold text-emerald-400">{deal.dealValue}</span>
              </div>
              <h3 className="font-bold text-white text-base">{deal.title}</h3>
              <div className="space-y-1 text-xs text-slate-400 pt-2 border-t border-slate-800">
                <div>Win Probability: <span className="text-white font-semibold">{deal.probability}%</span></div>
                <div>Expected Close: <span className="text-white font-semibold">{deal.expectedCloseDate}</span></div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Tasks Tab */}
      {activeTab === 'tasks' && (
        <div className="bg-slate-900 border border-slate-800 rounded-2xl divide-y divide-slate-800">
          {tasks.map((task) => (
            <div key={task.id} className="p-4 flex items-center justify-between">
              <div className="flex items-start space-x-3">
                <input
                  type="checkbox"
                  checked={task.status === 'COMPLETED'}
                  readOnly
                  className="mt-1 rounded bg-slate-800 border-slate-700 text-brand-500 focus:ring-0"
                />
                <div>
                  <h4 className={`text-sm font-semibold ${task.status === 'COMPLETED' ? 'line-through text-slate-500' : 'text-white'}`}>
                    {task.title}
                  </h4>
                  <div className="text-xs text-slate-400 mt-1 flex items-center space-x-3">
                    <span>Due: {task.dueDate}</span>
                    <span>•</span>
                    <span>Assigned to: {task.assignedTo}</span>
                  </div>
                </div>
              </div>
              <span className={`text-xs px-2.5 py-1 rounded-full font-medium ${
                task.priority === 'HIGH' ? 'bg-rose-500/10 text-rose-400' : 'bg-slate-800 text-slate-300'
              }`}>
                {task.priority}
              </span>
            </div>
          ))}
        </div>
      )}

      {/* Add Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-lg w-full p-6 shadow-2xl">
            <h2 className="text-lg font-bold text-white mb-4">Add New Customer Account</h2>
            <form onSubmit={handleCreateCustomer} className="space-y-4">
              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Full Name / Key Contact *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Ramesh Patel"
                  value={newCustomer.name}
                  onChange={(e) => setNewCustomer({ ...newCustomer, name: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Mobile Phone *</label>
                  <input
                    type="tel"
                    required
                    placeholder="+91 98765 43210"
                    value={newCustomer.phone}
                    onChange={(e) => setNewCustomer({ ...newCustomer, phone: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Email Address</label>
                  <input
                    type="email"
                    placeholder="contact@business.com"
                    value={newCustomer.email}
                    onChange={(e) => setNewCustomer({ ...newCustomer, email: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Company Name</label>
                  <input
                    type="text"
                    placeholder="Patel Agro Traders"
                    value={newCustomer.company}
                    onChange={(e) => setNewCustomer({ ...newCustomer, company: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">City</label>
                  <input
                    type="text"
                    value={newCustomer.city}
                    onChange={(e) => setNewCustomer({ ...newCustomer, city: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="px-4 py-2 rounded-xl text-slate-400 hover:text-white text-sm"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-brand-600 hover:bg-brand-500 text-white rounded-xl text-sm font-semibold shadow-md shadow-brand-600/30"
                >
                  Save Customer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

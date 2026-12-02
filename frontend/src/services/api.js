import axios from 'axios';

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
});

// Request interceptor: automatically attaches JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor: automatically handles expired tokens
api.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    if (error.response && error.response.status === 401) {
      const refreshToken = localStorage.getItem('refreshToken');
      if (refreshToken && !error.config._retry) {
        error.config._retry = true;
        try {
          const res = await axios.post('/api/v1/auth/refresh', { refreshToken });
          if (res.data && res.data.data) {
            const newAccess = res.data.data.accessToken;
            const newRefresh = res.data.data.refreshToken;
            localStorage.setItem('token', newAccess);
            if (newRefresh) {
              localStorage.setItem('refreshToken', newRefresh);
            }
            error.config.headers.Authorization = `Bearer ${newAccess}`;
            return axios(error.config);
          }
        } catch (e) {
          localStorage.clear();
          window.location.href = '/login';
        }
      }
    }
    const message = error.response?.data?.message || error.message || 'An error occurred';
    return Promise.reject(new Error(message));
  }
);

// CRM API
export const crmApi = {
  getCustomers: (params) => api.get('/crm/customers', { params }),
  getCustomer: (id) => api.get(`/crm/customers/${id}`),
  createCustomer: (data) => api.post('/crm/customers', data),
  updateCustomer: (id, data) => api.put(`/crm/customers/${id}`, data),
  getLeads: (params) => api.get('/crm/leads', { params }),
  createLead: (data) => api.post('/crm/leads', data),
  getDeals: () => api.get('/crm/deals'),
  createDeal: (data) => api.post('/crm/deals', data),
  getTasks: () => api.get('/crm/tasks'),
  createTask: (data) => api.post('/crm/tasks', data),
  getStats: () => api.get('/crm/analytics'),
};

// Calls & Telephony API
export const callApi = {
  getAll: (params) => api.get('/calls', { params }),
  logCall: (data, apiKey) => api.post('/calls/log', data, {
    headers: apiKey ? { 'X-Device-Api-Key': apiKey } : {}
  }),
  getAiSummary: (id) => api.post(`/calls/${id}/ai-summary`),
};

// Android Devices API
export const deviceApi = {
  getAll: () => api.get('/devices'),
  register: (data) => api.post('/devices/register', data),
};

// Automation Engine API
export const automationApi = {
  getAllRules: () => api.get('/automation/rules'),
  createRule: (data) => api.post('/automation/rules', data),
  getExecutions: () => api.get('/automation/executions'),
};

// Messaging API (WhatsApp & SMS)
export const messagingApi = {
  sendWhatsApp: (data) => api.post('/whatsapp/send', data),
  getWhatsAppMessages: () => api.get('/whatsapp/messages'),
  sendSms: (data) => api.post('/sms/send', data),
  getSmsMessages: () => api.get('/sms/messages'),
  simulateIncoming: (data) => api.post('/whatsapp/simulate-incoming', data),
  getQrGatewayStatus: () => api.get('/whatsapp/qr-gateway/status'),
  logoutQrGateway: () => api.post('/whatsapp/qr-gateway/logout'),
};

// Groq AI API
export const aiApi = {
  chat: (data) => api.post('/ai/chat', data),
  getKnowledgeDocs: () => api.get('/ai/knowledge'),
  addKnowledgeDoc: (data) => api.post('/ai/knowledge', data),
  syncWebsite: (websiteUrl) => api.post('/ai/knowledge/sync-website', { websiteUrl }),
  deleteKnowledgeDoc: (docId) => api.delete(`/ai/knowledge/${docId}`),
  getConversations: () => api.get('/ai/conversations'),
};

// Tenant Profile API
export const tenantApi = {
  getCurrent: () => api.get('/tenants/current'),
  updateCurrent: (data) => api.patch('/tenants/current', data),
};

// Subscriptions & Billing API
export const subscriptionApi = {
  getPlans: () => api.get('/billing/plans'),
  getSubscription: () => api.get('/billing/subscription'),
  createOrder: (data) => api.post('/billing/order', data),
  verifyPayment: (data) => api.post('/billing/verify', data),
  getPayments: () => api.get('/billing/payments'),
};

// Team & Users API
export const teamApi = {
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  invite: (data) => api.post('/users/invite', data),
};

// Business Profile & Branches API
export const businessApi = {
  getProfile: () => api.get('/business/profile'),
  updateProfile: (data) => api.put('/business/profile', data),
  getBranches: () => api.get('/business/branches'),
  createBranch: (data) => api.post('/business/branches', data),
  getDepartments: () => api.get('/business/departments'),
  createDepartment: (data) => api.post('/business/departments', data),
};

// Auto Message (Post-Call Automation) & Digital Card API
export const autoMessageApi = {
  getSettings: () => api.get('/auto-message/settings'),
  updateSettings: (data) => api.put('/auto-message/settings', data),
  sendTest: (phone) => api.post('/auto-message/test', { phone }),
  getPublicCard: (slug) => api.get(`/public/c/${slug}`),
};

export default api;

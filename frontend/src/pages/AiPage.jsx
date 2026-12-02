import React, { useState, useEffect } from 'react';
import {
  Bot, Send, Sparkles, BookOpen, Upload, Trash2,
  CheckCircle2, FileText, Loader2, MessageSquare,
  Globe, Copy, Check, RefreshCw, AlertCircle
} from 'lucide-react';
import { aiApi, businessApi, tenantApi } from '../services/api';

export default function AiPage() {
  const [activeTab, setActiveTab] = useState('knowledge'); // 'knowledge' | 'chat'

  // Tenant & Website Sync state
  const [tenantSlug, setTenantSlug] = useState('');
  const [businessName, setBusinessName] = useState('Your Business');
  const [websiteUrl, setWebsiteUrl] = useState('');
  const [syncingWebsite, setSyncingWebsite] = useState(false);
  const [syncStatus, setSyncStatus] = useState(null);
  const [copiedEmbed, setCopiedEmbed] = useState(false);

  // Chat state
  const [conversationId, setConversationId] = useState(null);
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      content: 'Namaste! I am your MindAxiss AI Assistant. Connect your live website domain in the Website & Knowledge tab, and I will answer customer queries directly from your hosted website!'
    }
  ]);
  const [inputMessage, setInputMessage] = useState('');
  const [loadingAi, setLoadingAi] = useState(false);

  // Knowledge base state
  const [documents, setDocuments] = useState([]);
  const [docTitle, setDocTitle] = useState('');
  const [docContent, setDocContent] = useState('');
  const [uploadingDoc, setUploadingDoc] = useState(false);

  useEffect(() => {
    loadInitialData();
  }, []);

  const loadInitialData = async () => {
    try {
      const [docsRes, tenantRes, bizRes] = await Promise.all([
        aiApi.getKnowledgeDocs().catch(() => null),
        tenantApi.getCurrent().catch(() => null),
        businessApi.getProfile().catch(() => null)
      ]);

      if (docsRes?.data) {
        setDocuments(docsRes.data);
      }
      if (tenantRes?.data) {
        setTenantSlug(tenantRes.data.slug || '');
        if (tenantRes.data.businessName) {
          setBusinessName(tenantRes.data.businessName);
        }
      }
      if (bizRes?.data?.website) {
        setWebsiteUrl(bizRes.data.website);
      }
    } catch (e) {
      console.error(e);
    }
  };

  const fetchDocuments = async () => {
    try {
      const res = await aiApi.getKnowledgeDocs();
      if (res?.data) {
        setDocuments(res.data);
      }
    } catch (e) {
      console.error(e);
    }
  };

  const handleSyncWebsite = async (e) => {
    e.preventDefault();
    if (!websiteUrl.trim() || syncingWebsite) return;

    setSyncingWebsite(true);
    setSyncStatus(null);
    try {
      const res = await aiApi.syncWebsite(websiteUrl.trim());
      const data = res?.data;
      if (data?.websiteUrl) {
        setWebsiteUrl(data.websiteUrl);
      }
      await fetchDocuments();
      setSyncStatus({
        type: 'success',
        text: `Synced ${data?.pagesCrawled || 1} page(s) from ${data?.websiteUrl || websiteUrl} (${(data?.characterCount || 0).toLocaleString()} characters indexed into AI memory)!`
      });
    } catch (err) {
      setSyncStatus({
        type: 'error',
        text: err.message || 'Could not crawl website. Please check that the domain is public and online.'
      });
    } finally {
      setSyncingWebsite(false);
    }
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!inputMessage.trim() || loadingAi) return;

    const userMsg = inputMessage.trim();
    setMessages((prev) => [...prev, { role: 'user', content: userMsg }]);
    setInputMessage('');
    setLoadingAi(true);

    try {
      const res = await aiApi.chat({ prompt: userMsg, conversationId });
      const msgObj = res?.data;
      if (msgObj?.conversation?.id) {
        setConversationId(msgObj.conversation.id);
      }
      const reply =
        msgObj?.content ||
        msgObj?.reply ||
        (typeof msgObj === 'string' ? msgObj : 'AI processed your query against your website & knowledge base.');
      setMessages((prev) => [...prev, { role: 'assistant', content: reply }]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        {
          role: 'assistant',
          content: `Could not reach AI service: ${err.message || 'Please check your server connection.'}`
        }
      ]);
    } finally {
      setLoadingAi(false);
    }
  };

  const handleUploadDoc = async (e) => {
    e.preventDefault();
    if (!docTitle.trim() || !docContent.trim()) return;
    setUploadingDoc(true);

    try {
      await aiApi.addKnowledgeDoc({ title: docTitle.trim(), content: docContent.trim(), sourceType: 'TEXT' });
      await fetchDocuments();
      setDocTitle('');
      setDocContent('');
      setSyncStatus({ type: 'success', text: 'Custom note added to AI knowledge base!' });
    } catch (err) {
      setSyncStatus({ type: 'error', text: err.message || 'Failed to add document.' });
    } finally {
      setUploadingDoc(false);
    }
  };

  const handleDeleteDoc = async (docId) => {
    try {
      await aiApi.deleteKnowledgeDoc(docId);
      setDocuments((prev) => prev.filter((d) => d.id !== docId));
    } catch (err) {
      console.error(err);
    }
  };

  const publicOrigin = window.location.origin.includes('localhost')
    ? 'https://mindaxiss-crm-auto.onrender.com'
    : window.location.origin;

  const embedSnippet = `<script src="${publicOrigin}/chatbot.js" data-tenant="${tenantSlug || 'your-slug'}"></script>`;

  const handleCopyEmbed = () => {
    navigator.clipboard.writeText(embedSnippet);
    setCopiedEmbed(true);
    setTimeout(() => setCopiedEmbed(false), 2000);
  };

  const websiteDoc = documents.find((d) => d.sourceType === 'WEBSITE');

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white tracking-tight flex items-center space-x-2">
            <Bot className="w-6 h-6 text-purple-400" />
            <span>MindAxiss AI Chatbot &amp; Website Training</span>
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Connect any live hosted website domain — our AI reads the site automatically and answers visitors &amp; WhatsApp leads for {businessName}.
          </p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-slate-800 space-x-6 text-sm font-medium">
        <button
          onClick={() => setActiveTab('knowledge')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'knowledge' ? 'text-purple-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <Globe className="w-4 h-4" />
          <span>Website AI Sync &amp; Embed ({documents.length})</span>
          {activeTab === 'knowledge' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-purple-500 rounded-full" />
          )}
        </button>
        <button
          onClick={() => setActiveTab('chat')}
          className={`pb-3 transition relative flex items-center space-x-2 ${
            activeTab === 'chat' ? 'text-purple-400 font-semibold' : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          <MessageSquare className="w-4 h-4" />
          <span>Test AI Assistant</span>
          {activeTab === 'chat' && (
            <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-purple-500 rounded-full" />
          )}
        </button>
      </div>

      {activeTab === 'knowledge' ? (
        <div className="space-y-6">
          {syncStatus && (
            <div
              className={`p-4 rounded-xl border text-sm flex items-start space-x-2 ${
                syncStatus.type === 'success'
                  ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-400'
                  : 'bg-rose-500/10 border-rose-500/30 text-rose-400'
              }`}
            >
              {syncStatus.type === 'success' ? (
                <CheckCircle2 className="w-4 h-4 mt-0.5 flex-shrink-0" />
              ) : (
                <AlertCircle className="w-4 h-4 mt-0.5 flex-shrink-0" />
              )}
              <span>{syncStatus.text}</span>
            </div>
          )}

          {/* Top Row: Live Website Crawler + 1-Line Embed Code */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Live Website Auto-Trainer */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
              <div className="flex items-center justify-between">
                <h2 className="text-base font-bold text-white flex items-center space-x-2">
                  <Globe className="w-5 h-5 text-cyan-400" />
                  <span>Train AI from Live Website Domain</span>
                </h2>
                {websiteDoc && (
                  <span className="inline-flex items-center space-x-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-500/10 text-emerald-400">
                    <CheckCircle2 className="w-3 h-3" />
                    <span>Synced</span>
                  </span>
                )}
              </div>
              <p className="text-xs text-slate-400 leading-relaxed">
                No manual typing needed. Enter the client&apos;s hosted website domain below — MindAxiss automatically scans up to 6 key pages (Home, Services, Pricing, About, Contact) and trains both your Website Chatbot and WhatsApp AI.
              </p>
              <form onSubmit={handleSyncWebsite} className="space-y-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">
                    Hosted Website Domain / URL *
                  </label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. https://mindaxiss.com or clientwebsite.in"
                    value={websiteUrl}
                    onChange={(e) => setWebsiteUrl(e.target.value)}
                    className="w-full px-3.5 py-2.5 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:ring-1 focus:ring-cyan-500"
                  />
                </div>
                <button
                  type="submit"
                  disabled={syncingWebsite || !websiteUrl.trim()}
                  className="w-full py-2.5 bg-gradient-to-r from-cyan-600 to-indigo-600 hover:from-cyan-500 hover:to-indigo-500 text-white rounded-xl text-sm font-semibold shadow-md transition flex items-center justify-center space-x-2 disabled:opacity-50"
                >
                  {syncingWebsite ? (
                    <>
                      <Loader2 className="w-4 h-4 animate-spin" />
                      <span>Crawling Website &amp; Training AI...</span>
                    </>
                  ) : (
                    <>
                      <RefreshCw className="w-4 h-4" />
                      <span>{websiteDoc ? 'Re-Scan & Update AI from Website' : 'Scan & Train AI from Website'}</span>
                    </>
                  )}
                </button>
              </form>
            </div>

            {/* 1-Line Embed Script Card */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4 flex flex-col justify-between">
              <div className="space-y-3">
                <h2 className="text-base font-bold text-white flex items-center space-x-2">
                  <Sparkles className="w-5 h-5 text-purple-400" />
                  <span>1-Line Website Chatbot Embed Code</span>
                </h2>
                <p className="text-xs text-slate-400 leading-relaxed">
                  Paste this single line right before <code className="text-cyan-400">&lt;/body&gt;</code> on any website (HTML, React, WordPress, Shopify) to activate your trained AI chat widget:
                </p>
                <div className="p-3.5 bg-slate-950 border border-slate-800 rounded-xl font-mono text-xs text-cyan-300 break-all">
                  {embedSnippet}
                </div>
              </div>

              <div className="flex items-center justify-between pt-2">
                <span className="text-xs text-slate-400">
                  Tenant Slug: <strong className="text-white">{tenantSlug || 'loading...'}</strong>
                </span>
                <button
                  type="button"
                  onClick={handleCopyEmbed}
                  className="px-4 py-2 bg-purple-600 hover:bg-purple-500 text-white rounded-xl text-xs font-semibold transition flex items-center space-x-1.5"
                >
                  {copiedEmbed ? <Check className="w-4 h-4" /> : <Copy className="w-4 h-4" />}
                  <span>{copiedEmbed ? 'Copied!' : 'Copy Embed Code'}</span>
                </button>
              </div>
            </div>
          </div>

          {/* Bottom Row: Indexed Knowledge + Optional Manual Note */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Existing Indexed Documents */}
            <div className="lg:col-span-2 bg-slate-900 border border-slate-800 rounded-2xl p-6 space-y-4">
              <h2 className="text-base font-bold text-white flex items-center space-x-2">
                <BookOpen className="w-4 h-4 text-purple-400" />
                <span>Active AI Knowledge Memory ({documents.length})</span>
              </h2>
              {documents.length === 0 ? (
                <div className="p-6 rounded-xl border border-dashed border-slate-800 text-center text-xs text-slate-400">
                  No website or notes indexed yet. Enter your website domain above and click <strong>Scan &amp; Train AI from Website</strong>!
                </div>
              ) : (
                <div className="divide-y divide-slate-800">
                  {documents.map((doc) => (
                    <div key={doc.id} className="py-3.5 flex items-center justify-between gap-3">
                      <div className="flex items-center space-x-3 min-w-0">
                        <div
                          className={`p-2 rounded-xl flex-shrink-0 ${
                            doc.sourceType === 'WEBSITE'
                              ? 'bg-cyan-500/10 text-cyan-400'
                              : 'bg-purple-500/10 text-purple-400'
                          }`}
                        >
                          {doc.sourceType === 'WEBSITE' ? (
                            <Globe className="w-5 h-5" />
                          ) : (
                            <FileText className="w-5 h-5" />
                          )}
                        </div>
                        <div className="min-w-0">
                          <h4 className="text-sm font-semibold text-white truncate">{doc.title}</h4>
                          <p className="text-xs text-slate-400">
                            {(doc.content?.length || 0).toLocaleString()} characters •{' '}
                            {doc.sourceType === 'WEBSITE' ? 'Live Website Crawl' : 'Custom Note'}
                            {doc.updatedAt ? ` • Updated: ${new Date(doc.updatedAt).toLocaleString()}` : ''}
                          </p>
                        </div>
                      </div>
                      <div className="flex items-center space-x-2 flex-shrink-0">
                        <span className="inline-flex items-center space-x-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-500/10 text-emerald-400">
                          <CheckCircle2 className="w-3 h-3" />
                          <span>Live</span>
                        </span>
                        <button
                          type="button"
                          onClick={() => handleDeleteDoc(doc.id)}
                          title="Delete knowledge source"
                          className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Optional Extra Manual Note */}
            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6">
              <h2 className="text-base font-bold text-white mb-1 flex items-center space-x-2">
                <Upload className="w-4 h-4 text-purple-400" />
                <span>Add Extra Note (Optional)</span>
              </h2>
              <p className="text-xs text-slate-400 mb-4">
                Add private offers, scripts, or pricing not listed on your public website.
              </p>
              <form onSubmit={handleUploadDoc} className="space-y-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Title *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Festive Discount Offer"
                    value={docTitle}
                    onChange={(e) => setDocTitle(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Extra Details *</label>
                  <textarea
                    rows="4"
                    required
                    placeholder="Optional notes, special pricing, or FAQs..."
                    value={docContent}
                    onChange={(e) => setDocContent(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-xl text-white text-xs font-mono"
                  />
                </div>
                <button
                  type="submit"
                  disabled={uploadingDoc}
                  className="w-full py-2.5 bg-slate-800 hover:bg-slate-700 border border-slate-700 text-white rounded-xl text-sm font-semibold transition"
                >
                  {uploadingDoc ? 'Saving...' : 'Save Extra Note'}
                </button>
              </form>
            </div>
          </div>
        </div>
      ) : (
        <div className="bg-slate-900 border border-slate-800 rounded-2xl flex flex-col h-[620px] shadow-sm overflow-hidden">
          <div className="flex-1 p-6 overflow-y-auto space-y-4">
            {messages.map((m, idx) => (
              <div
                key={idx}
                className={`flex items-start space-x-3 ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}
              >
                {m.role === 'assistant' && (
                  <div className="w-8 h-8 rounded-xl bg-purple-500/20 text-purple-400 flex items-center justify-center flex-shrink-0">
                    <Bot className="w-5 h-5" />
                  </div>
                )}
                <div
                  className={`p-4 rounded-2xl max-w-xl text-sm leading-relaxed whitespace-pre-wrap ${
                    m.role === 'user'
                      ? 'bg-brand-600 text-white rounded-tr-none'
                      : 'bg-slate-800/90 text-slate-200 border border-slate-700/60 rounded-tl-none'
                  }`}
                >
                  {m.content}
                </div>
              </div>
            ))}
            {loadingAi && (
              <div className="flex items-center space-x-3 text-slate-400 text-xs">
                <Loader2 className="w-4 h-4 animate-spin text-purple-400" />
                <span>MindAxiss AI is reading your website knowledge...</span>
              </div>
            )}
          </div>

          <form onSubmit={handleSendMessage} className="p-4 bg-slate-950/70 border-t border-slate-800 flex items-center space-x-3">
            <input
              type="text"
              value={inputMessage}
              onChange={(e) => setInputMessage(e.target.value)}
              placeholder="Test a question your website visitor would ask..."
              className="flex-1 px-4 py-3 bg-slate-900 border border-slate-700 rounded-xl text-white text-sm focus:outline-none focus:ring-1 focus:ring-purple-500 placeholder-slate-500"
            />
            <button
              type="submit"
              disabled={loadingAi || !inputMessage.trim()}
              className="p-3 bg-purple-600 hover:bg-purple-500 text-white rounded-xl shadow-md shadow-purple-600/30 transition disabled:opacity-50"
            >
              <Send className="w-4 h-4" />
            </button>
          </form>
        </div>
      )}
    </div>
  );
}

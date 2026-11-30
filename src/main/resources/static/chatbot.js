/**
 * BizAuto360 Multi-Tenant AI Website Chatbot Widget
 * Usage:
 *   <script src="https://YOUR-DOMAIN/chatbot.js" data-tenant="s-it"></script>
 */
(function () {
  'use strict';

  // Prevent multiple initializations
  if (window.__bizauto_chatbot_initialized) return;
  window.__bizauto_chatbot_initialized = true;

  // Find script element and extract configuration
  var script = document.currentScript || (function () {
    var scripts = document.getElementsByTagName('script');
    for (var i = scripts.length - 1; i >= 0; i--) {
      if (scripts[i].src && scripts[i].src.indexOf('chatbot.js') !== -1) {
        return scripts[i];
      }
    }
    return null;
  })();

  var tenant = (script && script.getAttribute('data-tenant')) || 's-it';
  var scriptSrc = (script && script.src) || window.location.origin;
  var apiUrl = scriptSrc.substring(0, scriptSrc.lastIndexOf('/'));
  if (apiUrl.endsWith('/api/v1/public')) {
    apiUrl = apiUrl.substring(0, apiUrl.indexOf('/api/v1/public'));
  }

  var state = {
    isOpen: false,
    config: null,
    messages: [],
    isLoading: false,
    conversationId: 'vis_' + Math.random().toString(36).substring(2, 10)
  };

  // Restore messages from sessionStorage
  try {
    var saved = sessionStorage.getItem('bizauto_chat_' + tenant);
    if (saved) state.messages = JSON.parse(saved);
  } catch (e) {}

  // Inject Styles
  var style = document.createElement('style');
  style.id = 'bizauto-chatbot-styles';
  style.innerHTML = `
    .bizauto-chat-btn {
      position: fixed;
      bottom: 24px;
      right: 24px;
      width: 60px;
      height: 60px;
      border-radius: 50%;
      background: linear-gradient(135deg, #4f46e5 0%, #06b6d4 100%);
      box-shadow: 0 10px 25px -5px rgba(79, 70, 229, 0.5), 0 8px 10px -6px rgba(79, 70, 229, 0.4);
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      z-index: 999998;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      border: none;
      outline: none;
    }
    .bizauto-chat-btn:hover {
      transform: scale(1.08) translateY(-2px);
      box-shadow: 0 15px 30px -5px rgba(79, 70, 229, 0.6);
    }
    .bizauto-chat-badge {
      position: absolute;
      top: -2px;
      right: -2px;
      width: 14px;
      height: 14px;
      border-radius: 50%;
      background: #10b981;
      border: 2px solid #ffffff;
      box-shadow: 0 0 8px #10b981;
      animation: bizauto-pulse 2s infinite;
    }
    @keyframes bizauto-pulse {
      0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.7); }
      70% { transform: scale(1); box-shadow: 0 0 0 8px rgba(16, 185, 129, 0); }
      100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
    }
    .bizauto-chat-window {
      position: fixed;
      bottom: 96px;
      right: 24px;
      width: 380px;
      max-width: calc(100vw - 32px);
      height: 580px;
      max-height: calc(100vh - 120px);
      background: #0f172a;
      border: 1px solid #1e293b;
      border-radius: 20px;
      box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.7), 0 0 0 1px rgba(255, 255, 255, 0.05);
      display: none;
      flex-direction: column;
      overflow: hidden;
      z-index: 999999;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      animation: bizauto-slide-up 0.25s ease-out;
    }
    @keyframes bizauto-slide-up {
      from { opacity: 0; transform: translateY(20px) scale(0.96); }
      to { opacity: 1; transform: translateY(0) scale(1); }
    }
    .bizauto-chat-header {
      background: linear-gradient(135deg, #1e1b4b 0%, #0f172a 100%);
      padding: 16px 20px;
      border-bottom: 1px solid #1e293b;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
    .bizauto-header-info h4 {
      margin: 0;
      color: #f8fafc;
      font-size: 15px;
      font-weight: 700;
    }
    .bizauto-header-info p {
      margin: 3px 0 0 0;
      color: #10b981;
      font-size: 11px;
      display: flex;
      align-items: center;
      gap: 5px;
    }
    .bizauto-header-info p::before {
      content: "";
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: #10b981;
      display: inline-block;
    }
    .bizauto-header-actions {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    .bizauto-header-btn {
      background: rgba(255, 255, 255, 0.08);
      border: 1px solid rgba(255, 255, 255, 0.1);
      color: #cbd5e1;
      border-radius: 8px;
      padding: 6px 10px;
      font-size: 12px;
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 4px;
      text-decoration: none;
      transition: background 0.2s;
    }
    .bizauto-header-btn:hover {
      background: rgba(255, 255, 255, 0.15);
      color: #ffffff;
    }
    .bizauto-chat-messages {
      flex: 1;
      padding: 16px;
      overflow-y: auto;
      display: flex;
      flex-direction: column;
      gap: 12px;
      background: #0b0f19;
    }
    .bizauto-msg {
      max-width: 82%;
      padding: 10px 14px;
      border-radius: 14px;
      font-size: 13.5px;
      line-height: 1.45;
      word-break: break-word;
      white-space: pre-wrap;
    }
    .bizauto-msg-bot {
      align-self: flex-start;
      background: #1e293b;
      color: #f1f5f9;
      border-bottom-left-radius: 3px;
      border: 1px solid rgba(255, 255, 255, 0.04);
    }
    .bizauto-msg-user {
      align-self: flex-end;
      background: linear-gradient(135deg, #4f46e5 0%, #4338ca 100%);
      color: #ffffff;
      border-bottom-right-radius: 3px;
    }
    .bizauto-typing {
      display: flex;
      gap: 4px;
      padding: 12px 16px;
      align-self: flex-start;
      background: #1e293b;
      border-radius: 14px;
      border-bottom-left-radius: 3px;
    }
    .bizauto-typing-dot {
      width: 6px;
      height: 6px;
      background: #94a3b8;
      border-radius: 50%;
      animation: bizauto-bounce 1.4s infinite ease-in-out both;
    }
    .bizauto-typing-dot:nth-child(1) { animation-delay: -0.32s; }
    .bizauto-typing-dot:nth-child(2) { animation-delay: -0.16s; }
    @keyframes bizauto-bounce {
      0%, 80%, 100% { transform: scale(0); }
      40% { transform: scale(1); }
    }
    .bizauto-chips {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;
      margin-top: 8px;
    }
    .bizauto-chip {
      background: #1e293b;
      border: 1px solid #334155;
      color: #93c5fd;
      font-size: 12px;
      padding: 6px 12px;
      border-radius: 20px;
      cursor: pointer;
      transition: all 0.2s;
    }
    .bizauto-chip:hover {
      background: #334155;
      border-color: #60a5fa;
      color: #ffffff;
    }
    .bizauto-chat-input-area {
      padding: 12px 14px;
      background: #0f172a;
      border-top: 1px solid #1e293b;
      display: flex;
      flex-direction: column;
      gap: 6px;
    }
    .bizauto-input-row {
      display: flex;
      gap: 8px;
    }
    .bizauto-chat-input {
      flex: 1;
      background: #1e293b;
      border: 1px solid #334155;
      border-radius: 10px;
      padding: 10px 14px;
      color: #f8fafc;
      font-size: 13px;
      outline: none;
      transition: border 0.2s;
    }
    .bizauto-chat-input:focus {
      border-color: #6366f1;
    }
    .bizauto-send-btn {
      background: #4f46e5;
      border: none;
      color: #ffffff;
      padding: 0 16px;
      border-radius: 10px;
      cursor: pointer;
      font-weight: 600;
      transition: background 0.2s;
    }
    .bizauto-send-btn:hover {
      background: #4338ca;
    }
    .bizauto-powered-by {
      font-size: 10px;
      color: #64748b;
      text-align: center;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
    }
    .bizauto-powered-by a {
      color: #818cf8;
      text-decoration: none;
    }
  `;
  document.head.appendChild(style);

  // Create Chat Button
  var btn = document.createElement('button');
  btn.className = 'bizauto-chat-btn';
  btn.setAttribute('aria-label', 'Open Business AI Chat');
  btn.innerHTML = `
    <span class="bizauto-chat-badge"></span>
    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="#ffffff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
    </svg>
  `;
  document.body.appendChild(btn);

  // Create Chat Window
  var chatWindow = document.createElement('div');
  chatWindow.className = 'bizauto-chat-window';
  chatWindow.innerHTML = `
    <div class="bizauto-chat-header">
      <div class="bizauto-header-info">
        <h4 id="bizauto-title">AI Assistant</h4>
        <p>Online &bull; Powered by Groq AI</p>
      </div>
      <div class="bizauto-header-actions">
        <a id="bizauto-wa-btn" href="#" target="_blank" class="bizauto-header-btn" title="Chat directly on WhatsApp">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2"><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"></path></svg>
          WhatsApp
        </a>
        <button id="bizauto-close-btn" class="bizauto-header-btn" style="padding:6px 8px;">✕</button>
      </div>
    </div>
    <div class="bizauto-chat-messages" id="bizauto-messages"></div>
    <div class="bizauto-chat-input-area">
      <div class="bizauto-input-row">
        <input type="text" class="bizauto-chat-input" id="bizauto-input" placeholder="Type a message or share number..." />
        <button class="bizauto-send-btn" id="bizauto-send">Send</button>
      </div>
      <div class="bizauto-powered-by">
        ⚡ Powered by <a href="https://bizauto360.com" target="_blank">BizAuto360</a>
      </div>
    </div>
  `;
  document.body.appendChild(chatWindow);

  var msgContainer = chatWindow.querySelector('#bizauto-messages');
  var inputEl = chatWindow.querySelector('#bizauto-input');
  var sendBtn = chatWindow.querySelector('#bizauto-send');
  var titleEl = chatWindow.querySelector('#bizauto-title');
  var waBtn = chatWindow.querySelector('#bizauto-wa-btn');
  var closeBtn = chatWindow.querySelector('#bizauto-close-btn');

  // Toggle Chat
  btn.onclick = function () {
    state.isOpen = !state.isOpen;
    chatWindow.style.display = state.isOpen ? 'flex' : 'none';
    if (state.isOpen) {
      inputEl.focus();
      scrollToBottom();
    }
  };
  closeBtn.onclick = function () {
    state.isOpen = false;
    chatWindow.style.display = 'none';
  };

  // Fetch Config
  function loadConfig() {
    fetch(apiUrl + '/api/v1/public/chat/config?tenant=' + encodeURIComponent(tenant))
      .then(function (r) { return r.json(); })
      .then(function (res) {
        if (res && res.success && res.data) {
          state.config = res.data;
          titleEl.textContent = res.data.businessName || 'AI Assistant';
          if (res.data.whatsAppUrl) {
            waBtn.href = res.data.whatsAppUrl;
            waBtn.style.display = 'flex';
          } else {
            waBtn.style.display = 'none';
          }

          if (state.messages.length === 0) {
            appendMessage('bot', res.data.greeting || 'Hello! How can I assist you with our services today?');
            renderQuickChips(res.data.quickPrompts || []);
          } else {
            renderAllMessages();
          }
        }
      })
      .catch(function () {
        if (state.messages.length === 0) {
          appendMessage('bot', 'Hello! Welcome to our website. How can I assist you today?');
        }
      });
  }

  function appendMessage(role, text) {
    state.messages.push({ role: role, text: text, time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) });
    try {
      sessionStorage.setItem('bizauto_chat_' + tenant, JSON.stringify(state.messages.slice(-20)));
    } catch (e) {}
    renderMessageEl(role, text);
    scrollToBottom();
  }

  function renderMessageEl(role, text) {
    var el = document.createElement('div');
    el.className = 'bizauto-msg ' + (role === 'user' ? 'bizauto-msg-user' : 'bizauto-msg-bot');
    el.textContent = text;
    msgContainer.appendChild(el);
  }

  function renderAllMessages() {
    msgContainer.innerHTML = '';
    state.messages.forEach(function (m) {
      renderMessageEl(m.role, m.text);
    });
    scrollToBottom();
  }

  function renderQuickChips(prompts) {
    if (!prompts || prompts.length === 0) return;
    var chipContainer = document.createElement('div');
    chipContainer.className = 'bizauto-chips';
    prompts.forEach(function (prompt) {
      var chip = document.createElement('button');
      chip.className = 'bizauto-chip';
      chip.textContent = prompt;
      chip.onclick = function () {
        chipContainer.remove();
        sendMessage(prompt);
      };
      chipContainer.appendChild(chip);
    });
    msgContainer.appendChild(chipContainer);
    scrollToBottom();
  }

  function scrollToBottom() {
    setTimeout(function () {
      msgContainer.scrollTop = msgContainer.scrollHeight;
    }, 50);
  }

  function sendMessage(text) {
    var msg = text || inputEl.value.trim();
    if (!msg || state.isLoading) return;

    appendMessage('user', msg);
    inputEl.value = '';
    state.isLoading = true;

    // Show Typing Indicator
    var typing = document.createElement('div');
    typing.className = 'bizauto-typing';
    typing.innerHTML = '<span class="bizauto-typing-dot"></span><span class="bizauto-typing-dot"></span><span class="bizauto-typing-dot"></span>';
    msgContainer.appendChild(typing);
    scrollToBottom();

    fetch(apiUrl + '/api/v1/public/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        tenant: tenant,
        message: msg,
        conversationId: state.conversationId
      })
    })
      .then(function (r) { return r.json(); })
      .then(function (res) {
        typing.remove();
        state.isLoading = false;
        if (res && res.success && res.data) {
          appendMessage('bot', res.data.reply);
          if (res.data.whatsAppUrl) {
            waBtn.href = res.data.whatsAppUrl;
          }
        } else {
          appendMessage('bot', "Thank you! I've noted that. Please feel free to connect directly via our WhatsApp button above!");
        }
      })
      .catch(function () {
        typing.remove();
        state.isLoading = false;
        appendMessage('bot', "Thank you for reaching out! Please click the WhatsApp button above to chat with our team directly.");
      });
  }

  sendBtn.onclick = function () { sendMessage(); };
  inputEl.onkeydown = function (e) {
    if (e.key === 'Enter') {
      sendMessage();
    }
  };

  loadConfig();
})();

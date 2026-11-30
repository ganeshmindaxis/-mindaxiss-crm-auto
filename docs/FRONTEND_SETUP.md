# BizAuto360 — Frontend Dashboard Setup Guide

The BizAuto360 Web Dashboard is a single-page application (SPA) built with **React 18**, **Vite**, **Tailwind CSS**, and **Lucide Icons**.

---

## 1. Project Directory Structure

```
frontend/
├── index.html
├── package.json
├── vite.config.js
├── tailwind.config.js
├── postcss.config.js
└── src/
    ├── App.jsx             # React Router v6 route configuration
    ├── main.jsx            # Application mount point
    ├── index.css           # Tailwind CSS directives
    ├── context/
    │   └── AuthContext.jsx # JWT session provider & auth state
    ├── components/
    │   ├── Layout.jsx      # Top navbar + collapsible sidebar shell
    │   ├── Navbar.jsx      # Header with user menu & notifications
    │   └── Sidebar.jsx     # Navigation menu items
    ├── services/
    │   └── api.js          # Axios client with interceptors
    └── pages/
        ├── LandingPage.jsx
        ├── LoginPage.jsx
        ├── OnboardPage.jsx
        ├── DashboardPage.jsx
        ├── CrmPage.jsx
        ├── CallsPage.jsx
        ├── DevicesPage.jsx
        ├── AutomationPage.jsx
        ├── MessagingPage.jsx
        ├── AiPage.jsx
        ├── BillingPage.jsx
        ├── TeamPage.jsx
        └── SettingsPage.jsx
```

---

## 2. Prerequisites
- **Node.js**: v18.0.0 or higher (v22 LTS recommended).
- **Package Manager**: `npm` or `pnpm`.

---

## 3. Installation & Local Development

1. Open terminal and navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install npm dependencies:
   ```bash
   npm install
   ```
3. Start the Vite development server:
   ```bash
   npm run dev
   ```
4. Access the application in your browser at `http://localhost:5173`.

---

## 4. Production Build

To compile and optimize the frontend for production deployment:
```bash
npm run build
```
The optimized HTML, CSS, and JS bundles will be output to `frontend/dist/`. These files can be served directly via Nginx, Cloudflare Pages, Vercel, or bundled into Spring Boot's `src/main/resources/static`.

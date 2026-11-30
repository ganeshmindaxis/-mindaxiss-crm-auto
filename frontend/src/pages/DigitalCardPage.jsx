import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { 
  Building2, Phone, Mail, MapPin, Globe, 
  Star, Download, ExternalLink, QrCode, Clock, 
  CheckCircle2, Share2, MessageSquare, ArrowRight 
} from 'lucide-react';
import { autoMessageApi } from '../services/api';

export default function DigitalCardPage() {
  const { slug } = useParams();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    async function loadCard() {
      try {
        const res = await autoMessageApi.getPublicCard(slug);
        if (res?.data) {
          setData(res.data);
        } else {
          setData({
            businessName: 'Sharma Logistics & Distribution',
            slug: slug || 'sharma-logistics',
            industry: 'Logistics & Supply Chain',
            phone: '+91 98200 12345',
            email: 'contact@sharmalogistics.com',
            address: 'Plot 42, Transport Nagar, Andheri West, Mumbai, Maharashtra 400053',
            website: 'https://sharmalogistics.com',
            workingHours: '09:00 - 19:00',
            workingDays: 'MON,TUE,WED,THU,FRI,SAT',
            googleReviewLink: 'https://g.page/r/your-review-link',
            catalogPdfUrl: 'https://bizauto360.com/catalog.pdf',
            gstin: '27AABCU9603R1ZM',
          });
        }
      } catch (e) {
        setData({
          businessName: 'Sharma Logistics & Distribution',
          slug: slug || 'sharma-logistics',
          industry: 'Logistics & Supply Chain',
          phone: '+91 98200 12345',
          email: 'contact@sharmalogistics.com',
          address: 'Plot 42, Transport Nagar, Andheri West, Mumbai, Maharashtra 400053',
          website: 'https://sharmalogistics.com',
          workingHours: '09:00 - 19:00',
          workingDays: 'MON,TUE,WED,THU,FRI,SAT',
          googleReviewLink: 'https://g.page/r/your-review-link',
          catalogPdfUrl: 'https://bizauto360.com/catalog.pdf',
          gstin: '27AABCU9603R1ZM',
        });
      } finally {
        setLoading(false);
      }
    }
    loadCard();
  }, [slug]);

  const handleShare = () => {
    if (navigator.share) {
      navigator.share({
        title: data?.businessName,
        text: `Connect with ${data?.businessName}`,
        url: window.location.href,
      }).catch(() => {});
    } else {
      navigator.clipboard.writeText(window.location.href);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  const handleDownloadVCard = () => {
    if (!data) return;
    const vcard = `BEGIN:VCARD
VERSION:3.0
FN:${data.businessName}
ORG:${data.businessName}
TEL;TYPE=WORK,VOICE:${data.phone || ''}
EMAIL;TYPE=PREF,INTERNET:${data.email || ''}
ADR;TYPE=WORK:;;${data.address || ''};${data.city || ''};${data.state || ''};${data.pincode || ''};India
URL:${data.website || window.location.href}
END:VCARD`;

    const blob = new Blob([vcard], { type: 'text/vcard;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `${data.slug || 'business'}-contact.vcf`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center text-slate-400 text-sm">
        Loading Digital Profile...
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 text-white flex flex-col items-center justify-center p-4 sm:p-6">
      {/* Mobile-Friendly Mini Website Card Container */}
      <div className="w-full max-w-md bg-slate-900 border border-slate-800 rounded-3xl overflow-hidden shadow-2xl space-y-6 pb-8">
        {/* Banner with Logo */}
        <div className="relative bg-gradient-to-r from-brand-600 via-indigo-600 to-purple-600 h-36 flex items-end p-6">
          <button
            onClick={handleShare}
            className="absolute top-4 right-4 p-2 rounded-full bg-slate-900/60 backdrop-blur-md text-white hover:bg-slate-900 transition"
            title="Share Profile"
          >
            {copied ? <Check className="w-4 h-4 text-emerald-400" /> : <Share2 className="w-4 h-4" />}
          </button>

          <div className="absolute -bottom-8 left-6 w-20 h-20 rounded-2xl bg-slate-900 border-4 border-slate-900 p-1 shadow-xl flex items-center justify-center bg-gradient-to-tr from-brand-500 to-purple-500">
            <Building2 className="w-10 h-10 text-white" />
          </div>
        </div>

        {/* Business Identity */}
        <div className="pt-6 px-6 space-y-1">
          <div className="flex items-center space-x-1.5">
            <h1 className="text-xl font-extrabold text-white">{data.businessName}</h1>
            <CheckCircle2 className="w-4 h-4 text-emerald-400 flex-shrink-0" />
          </div>
          <p className="text-xs text-brand-400 font-semibold">{data.industry || 'Verified Business'}</p>
          {data.gstin && (
            <span className="inline-block text-[10px] text-slate-400 font-mono mt-1">
              GSTIN: {data.gstin}
            </span>
          )}
        </div>

        {/* Quick Contact Action Buttons */}
        <div className="px-6 grid grid-cols-3 gap-2.5">
          <a
            href={`tel:${data.phone}`}
            className="flex flex-col items-center justify-center p-3 rounded-2xl bg-slate-800/80 hover:bg-slate-800 border border-slate-700/80 text-center transition group"
          >
            <div className="p-2 rounded-xl bg-blue-500/10 text-blue-400 group-hover:scale-110 transition mb-1">
              <Phone className="w-4 h-4" />
            </div>
            <span className="text-[11px] font-semibold text-slate-200">Call Now</span>
          </a>

          <a
            href={`https://wa.me/${(data.phone || '').replace(/[^0-9]/g, '')}?text=Hello%20${encodeURIComponent(data.businessName)}!`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex flex-col items-center justify-center p-3 rounded-2xl bg-emerald-950/30 hover:bg-emerald-950/50 border border-emerald-500/30 text-center transition group"
          >
            <div className="p-2 rounded-xl bg-emerald-500/20 text-emerald-400 group-hover:scale-110 transition mb-1">
              <MessageSquare className="w-4 h-4" />
            </div>
            <span className="text-[11px] font-semibold text-emerald-300">WhatsApp</span>
          </a>

          <a
            href={`mailto:${data.email}`}
            className="flex flex-col items-center justify-center p-3 rounded-2xl bg-slate-800/80 hover:bg-slate-800 border border-slate-700/80 text-center transition group"
          >
            <div className="p-2 rounded-xl bg-purple-500/10 text-purple-400 group-hover:scale-110 transition mb-1">
              <Mail className="w-4 h-4" />
            </div>
            <span className="text-[11px] font-semibold text-slate-200">Email Us</span>
          </a>
        </div>

        {/* Action List (Save Contact, Google Review, Catalog) */}
        <div className="px-6 space-y-3">
          {/* Save to Phone Button */}
          <button
            onClick={handleDownloadVCard}
            className="w-full flex items-center justify-between p-3.5 rounded-2xl bg-brand-600 hover:bg-brand-500 text-white font-semibold text-xs shadow-lg shadow-brand-600/30 transition"
          >
            <div className="flex items-center space-x-2.5">
              <Download className="w-4 h-4" />
              <span>Save Business Contact (vCard)</span>
            </div>
            <ArrowRight className="w-4 h-4" />
          </button>

          {/* Google Review 5-Star Button */}
          <a
            href={data.googleReviewLink || 'https://google.com'}
            target="_blank"
            rel="noopener noreferrer"
            className="w-full flex items-center justify-between p-3.5 rounded-2xl bg-amber-500/10 hover:bg-amber-500/20 border border-amber-500/30 text-amber-300 font-semibold text-xs transition"
          >
            <div className="flex items-center space-x-2.5">
              <Star className="w-4 h-4 fill-amber-400 text-amber-400" />
              <span>Rate Us on Google (5-Stars)</span>
            </div>
            <ExternalLink className="w-3.5 h-3.5" />
          </a>

          {/* Catalog & Brochure */}
          {data.catalogPdfUrl && (
            <a
              href={data.catalogPdfUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full flex items-center justify-between p-3.5 rounded-2xl bg-slate-800 hover:bg-slate-750 border border-slate-700 text-slate-200 font-semibold text-xs transition"
            >
              <div className="flex items-center space-x-2.5">
                <Globe className="w-4 h-4 text-brand-400" />
                <span>View Product Catalog & Price List</span>
              </div>
              <ExternalLink className="w-3.5 h-3.5" />
            </a>
          )}
        </div>

        {/* Business Address & Operating Hours */}
        <div className="px-6 pt-4 border-t border-slate-800 space-y-3 text-xs text-slate-300">
          <div className="flex items-start space-x-2.5">
            <MapPin className="w-4 h-4 text-brand-400 flex-shrink-0 mt-0.5" />
            <span className="leading-relaxed">{data.address || 'India'}</span>
          </div>
          <div className="flex items-center space-x-2.5">
            <Clock className="w-4 h-4 text-emerald-400 flex-shrink-0" />
            <span>Open: {data.workingHours || '09:00 - 19:00'} ({data.workingDays || 'Mon-Sat'})</span>
          </div>
        </div>

        {/* UPI Payment Section */}
        <div className="px-6 pt-2">
          <div className="bg-slate-950 p-4 rounded-2xl border border-slate-800 flex items-center space-x-4">
            <div className="p-2.5 rounded-xl bg-purple-500/10 text-purple-400">
              <QrCode className="w-8 h-8" />
            </div>
            <div className="space-y-0.5">
              <div className="text-xs font-bold text-white">Instant UPI Payments Accepted</div>
              <p className="text-[10px] text-slate-400">Google Pay, PhonePe, Paytm, BHIM</p>
            </div>
          </div>
        </div>

        {/* Powered by BizAuto360 Footer */}
        <div className="text-center pt-2">
          <Link to="/" className="text-[10px] text-slate-500 hover:text-slate-400 transition font-medium">
            Powered by BizAuto360 • Automation Platform
          </Link>
        </div>
      </div>
    </div>
  );
}

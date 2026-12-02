package com.bizauto360.ai;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class WebsiteCrawlerService {

    private static final int MAX_PAGES = 6;
    private static final int MAX_PAGE_CHARS = 3500;
    private static final int MAX_TOTAL_CHARS = 16000;

    private static final Pattern TITLE_PATTERN = Pattern.compile("<title[^>]*>(.*?)</title>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern META_DESC_PATTERN = Pattern.compile(
            "<meta[^>]+name=[\"']description[\"'][^>]+content=[\"'](.*?)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern LINK_PATTERN = Pattern.compile(
            "<a[^>]+href=[\"']([^\"'#]+)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern STRIP_BLOCK_PATTERN = Pattern.compile(
            "(?is)<(script|style|noscript|svg|iframe|canvas)[^>]*>.*?</\\1>|<!--.*?-->");
    private static final Pattern TAG_PATTERN = Pattern.compile("<[^>]+>");

    private static final List<String> PRIORITY_KEYWORDS = List.of(
            "about", "service", "product", "price", "pricing", "plan",
            "solution", "feature", "faq", "contact", "portfolio", "work", "course"
    );

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    public static class CrawlResult {
        private final String normalizedUrl;
        private final String siteTitle;
        private final List<String> crawledUrls;
        private final String combinedContent;

        public CrawlResult(String normalizedUrl, String siteTitle, List<String> crawledUrls, String combinedContent) {
            this.normalizedUrl = normalizedUrl;
            this.siteTitle = siteTitle;
            this.crawledUrls = crawledUrls;
            this.combinedContent = combinedContent;
        }

        public String getNormalizedUrl() {
            return normalizedUrl;
        }

        public String getSiteTitle() {
            return siteTitle;
        }

        public List<String> getCrawledUrls() {
            return crawledUrls;
        }

        public String getCombinedContent() {
            return combinedContent;
        }
    }

    public CrawlResult crawlWebsite(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("Website URL or domain is required");
        }

        boolean hadScheme = rawUrl.trim().toLowerCase(Locale.ROOT).startsWith("http://")
                || rawUrl.trim().toLowerCase(Locale.ROOT).startsWith("https://");
        URI rootUri = parseAndValidateUri(rawUrl);

        String homeHtml = fetchHtml(rootUri);
        if (homeHtml == null && !hadScheme) {
            // Fallback from https:// to http:// if user only entered bare domain
            try {
                URI httpUri = new URI("http", rootUri.getUserInfo(), rootUri.getHost(), rootUri.getPort(),
                        rootUri.getPath(), rootUri.getQuery(), null);
                validateHostSafety(httpUri);
                homeHtml = fetchHtml(httpUri);
                if (homeHtml != null) {
                    rootUri = httpUri;
                }
            } catch (Exception ignored) {
            }
        }

        if (homeHtml == null || homeHtml.isBlank()) {
            throw new IllegalArgumentException("Could not reach website: " + rootUri + ". Please make sure it is publicly hosted and accessible.");
        }

        String siteTitle = extractTitle(homeHtml);
        if (siteTitle.isBlank()) {
            siteTitle = rootUri.getHost();
        }

        List<String> crawledUrls = new ArrayList<>();
        StringBuilder combined = new StringBuilder();
        combined.append("Website Domain: ").append(rootUri).append("\n");
        combined.append("Site Title: ").append(siteTitle).append("\n");

        appendPageSection(combined, rootUri.toString(), homeHtml);
        crawledUrls.add(rootUri.toString());

        // Discover and crawl key internal pages on the same host
        List<URI> candidateLinks = extractPriorityInternalLinks(rootUri, homeHtml);
        for (URI nextUri : candidateLinks) {
            if (crawledUrls.size() >= MAX_PAGES || combined.length() >= MAX_TOTAL_CHARS) {
                break;
            }
            if (crawledUrls.contains(nextUri.toString())) {
                continue;
            }
            try {
                validateHostSafety(nextUri);
                String pageHtml = fetchHtml(nextUri);
                if (pageHtml != null && !pageHtml.isBlank()) {
                    appendPageSection(combined, nextUri.toString(), pageHtml);
                    crawledUrls.add(nextUri.toString());
                }
            } catch (Exception ignored) {
            }
        }

        String finalContent = combined.toString().trim();
        if (finalContent.length() > MAX_TOTAL_CHARS) {
            finalContent = finalContent.substring(0, MAX_TOTAL_CHARS);
        }

        return new CrawlResult(rootUri.toString(), siteTitle, crawledUrls, finalContent);
    }

    private URI parseAndValidateUri(String rawUrl) {
        String candidate = rawUrl.trim();
        if (!candidate.toLowerCase(Locale.ROOT).startsWith("http://")
                && !candidate.toLowerCase(Locale.ROOT).startsWith("https://")) {
            candidate = "https://" + candidate;
        }
        try {
            URI uri = URI.create(candidate);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                throw new IllegalArgumentException("Only http:// or https:// website URLs are supported");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("Invalid website domain: " + rawUrl);
            }
            if (uri.getPath() == null || uri.getPath().isEmpty()) {
                uri = new URI(uri.getScheme(), uri.getUserInfo(), uri.getHost(), uri.getPort(), "/", uri.getQuery(), null);
            }
            validateHostSafety(uri);
            return uri;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid website URL: " + rawUrl);
        }
    }

    private void validateHostSafety(URI uri) {
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Invalid host in URL");
        }
        String lowerHost = host.toLowerCase(Locale.ROOT);
        if ("localhost".equals(lowerHost) || lowerHost.endsWith(".local") || lowerHost.endsWith(".internal")) {
            throw new IllegalArgumentException("Local or private hosts cannot be crawled");
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(host);
            for (InetAddress addr : addresses) {
                if (addr.isAnyLocalAddress()
                        || addr.isLoopbackAddress()
                        || addr.isLinkLocalAddress()
                        || addr.isSiteLocalAddress()
                        || addr.isMulticastAddress()) {
                    throw new IllegalArgumentException("Private or internal network addresses cannot be crawled");
                }
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not resolve domain: " + host);
        }
    }

    private String fetchHtml(URI uri) {
        try {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(7))
                    .header("User-Agent", "MindAxiss-AI-Bot/1.0 (+https://mindaxiss-crm-auto.onrender.com)")
                    .header("Accept", "text/html,application/xhtml+xml")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 400) {
                String contentType = response.headers().firstValue("content-type").orElse("text/html");
                if (contentType.toLowerCase(Locale.ROOT).contains("text/html")
                        || contentType.toLowerCase(Locale.ROOT).contains("text/plain")
                        || contentType.toLowerCase(Locale.ROOT).contains("xhtml")) {
                    return response.body();
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void appendPageSection(StringBuilder sb, String pageUrl, String html) {
        String title = extractTitle(html);
        String desc = extractMetaDescription(html);
        String text = extractVisibleText(html);

        if (text.isBlank() && desc.isBlank()) {
            return;
        }

        sb.append("\n--- Page: ").append(pageUrl);
        if (!title.isBlank()) {
            sb.append(" (").append(title).append(")");
        }
        sb.append(" ---\n");
        if (!desc.isBlank()) {
            sb.append("Summary: ").append(desc).append("\n");
        }
        if (text.length() > MAX_PAGE_CHARS) {
            text = text.substring(0, MAX_PAGE_CHARS);
        }
        sb.append(text).append("\n");
    }

    private List<URI> extractPriorityInternalLinks(URI rootUri, String html) {
        Set<URI> prioritized = new LinkedHashSet<>();
        Set<URI> others = new LinkedHashSet<>();
        String rootHost = rootUri.getHost().toLowerCase(Locale.ROOT);

        Matcher matcher = LINK_PATTERN.matcher(html);
        while (matcher.find()) {
            String href = matcher.group(1).trim();
            if (href.isEmpty()
                    || href.startsWith("mailto:")
                    || href.startsWith("tel:")
                    || href.startsWith("javascript:")) {
                continue;
            }
            String lowerHref = href.toLowerCase(Locale.ROOT);
            if (lowerHref.matches(".*\\.(png|jpg|jpeg|gif|webp|svg|pdf|css|js|ico|zip|mp4)(\\?.*)?$")) {
                continue;
            }
            try {
                URI resolved = rootUri.resolve(href);
                if (resolved.getHost() == null || !resolved.getHost().toLowerCase(Locale.ROOT).equals(rootHost)) {
                    continue;
                }
                URI clean = new URI(resolved.getScheme(), null, resolved.getHost(), resolved.getPort(),
                        resolved.getPath(), null, null);
                String pathLower = (clean.getPath() != null ? clean.getPath() : "").toLowerCase(Locale.ROOT);
                boolean isPriority = PRIORITY_KEYWORDS.stream().anyMatch(pathLower::contains);
                if (isPriority) {
                    prioritized.add(clean);
                } else {
                    others.add(clean);
                }
            } catch (Exception ignored) {
            }
        }

        List<URI> result = new ArrayList<>(prioritized);
        for (URI uri : others) {
            if (result.size() >= MAX_PAGES * 2) break;
            result.add(uri);
        }
        return result;
    }

    private String extractTitle(String html) {
        Matcher m = TITLE_PATTERN.matcher(html);
        return m.find() ? decodeAndClean(m.group(1)) : "";
    }

    private String extractMetaDescription(String html) {
        Matcher m = META_DESC_PATTERN.matcher(html);
        return m.find() ? decodeAndClean(m.group(1)) : "";
    }

    private String extractVisibleText(String html) {
        String noScripts = STRIP_BLOCK_PATTERN.matcher(html).replaceAll(" ");
        String noTags = TAG_PATTERN.matcher(noScripts).replaceAll(" ");
        return decodeAndClean(noTags);
    }

    private String decodeAndClean(String text) {
        if (text == null) return "";
        return text
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'")
                .replaceAll("\\s+", " ")
                .trim();
    }
}

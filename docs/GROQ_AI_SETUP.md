# BizAuto360 — Groq AI Business Intelligence Setup Guide

BizAuto360 integrates Groq's low-latency LPU (Language Processing Unit) inference infrastructure running the state-of-the-art **`llama-3.3-70b-versatile`** model.

---

## 1. Why Groq Llama-3.3-70B?

- **Near-Instant Inference**: Achieves sub-second responses (~300 tokens/second), providing fluid conversational experiences for sales teams and live chat widgets.
- **Enterprise-Grade Reasoning**: High fidelity in understanding commercial price lists, complex tax calculations, and nuanced customer inquiries in Indian business contexts.
- **Tenant Isolation**: Groq inference does not train on tenant data. Each tenant's knowledge documents are retrieved dynamically in context memory.

---

## 2. Obtaining Groq API Credentials

1. Sign up at [console.groq.com](https://console.groq.com).
2. Generate an API Key under **API Keys**.
3. Set the key in `application.properties` or environment variables:

```properties
bizauto.groq.api-key=${GROQ_API_KEY:gsk_mock_development_key}
bizauto.groq.model=llama-3.3-70b-versatile
bizauto.groq.api-url=https://api.groq.com/openai/v1/chat/completions
```

---

## 3. Retrieval-Augmented Generation (RAG) Flow

```mermaid
sequenceDiagram
    participant User
    participant AiController
    participant KnowledgeBase
    participant GroqAPI

    User->>AiController: "What is our warranty policy on brake pads?"
    AiController->>KnowledgeBase: Query indexed documents for current tenantId
    KnowledgeBase-->>AiController: Relevant excerpts & policy text
    AiController->>GroqAPI: Prompt: System + Tenant Context + User Query
    GroqAPI-->>AiController: Fast streaming response (Llama-3.3-70B)
    AiController-->>User: Accurate, business-specific answer
```

---

## 4. Sandbox Fallback
If `GROQ_API_KEY` is not present, `AiService` automatically falls back to an internal heuristic response engine that answers based on indexed knowledge keywords, ensuring offline development is completely functional.

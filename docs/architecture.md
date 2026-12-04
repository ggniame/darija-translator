## Architecture & UML Diagrams

### 1. Use Case Diagram

```mermaid
flowchart LR
    User(["User"])
    subgraph System["Darija Translator System"]
        UC1["Translate typed text"]
        UC2["Translate selected webpage text"]
        UC3["Listen to Arabic pronunciation (TTS)"]
        UC4["Copy translated Darija text"]
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
```

### 2. Class Diagram

```mermaid
classDiagram
    class TranslatorApiApplication {
        <<Jakarta Application>>
    }

    class CorsFilter {
        <<ContainerResponseFilter>>
        +filter(requestContext, responseContext)
    }

    class TranslatorResource {
        <<REST Endpoint>>
        -Translator translator
        +translate(request) Response
    }

    class Translator {
        -GeminiClient geminiClient
        +translate(String text) String
    }

    class GeminiClient {
        -Logger LOG
        -String BASE_URL
        -String[] MODELS
        +translateToDarija(String text) String
    }

    TranslatorApiApplication ..> TranslatorResource : registers
    TranslatorApiApplication ..> CorsFilter : registers
    TranslatorResource --> Translator : delegates
    Translator --> GeminiClient : calls
```

### 3. Sequence Diagram

```mermaid
sequenceDiagram
    actor User
    participant Client as Chrome Extension / Clients
    participant Filter as CorsFilter
    participant Resource as TranslatorResource
    participant Service as Translator
    participant Gemini as GeminiClient
    participant API as Gemini API

    User->>Client: Enter or select text and click Translate
    Client->>Filter: POST JSON { "text": "..." } + Basic Auth
    Filter->>Resource: Forward request
    Resource->>Service: Pass source text
    Service->>Gemini: translateToDarija(text)

    loop For each model in MODELS
        Gemini->>API: POST generateContent (x-goog-api-key)
        alt Success (200 OK)
            API-->>Gemini: Translated Darija text
        else Error / Unavailable
            API-->>Gemini: Try next fallback model
        end
    end

    Gemini-->>Service: Darija translation
    Service-->>Resource: Translation string
    Resource-->>Client: 200 OK { "translation": "..." }
    Client-->>User: Display result (Copy / Speak)
```
### 4. Deployment Diagram

```mermaid
flowchart LR
    subgraph ClientNodes["Client Nodes (User Devices)"]
        Browser["Chrome Browser (chrome-extension)"]
        Mobile["Mobile Device (Expo / React Native)"]
        CLI["Local / Web Host (client-python & client-php)"]
    end

    subgraph ServerNode["Application Server Node (Jakarta EE 11)"]
        WAR["darija-translator.war (Port 8080)"]
    end

    subgraph CloudNode["External Cloud Node"]
        Gemini["Google Gemini API (generativelanguage.googleapis.com)"]
    end

    Browser -- "HTTP/HTTPS POST JSON + Basic Auth" --> WAR
    Mobile -- "HTTP/HTTPS POST JSON + Basic Auth" --> WAR
    CLI -- "HTTP/HTTPS POST JSON + Basic Auth" --> WAR
    WAR -- "HTTPS POST generateContent + x-goog-api-key" --> Gemini
```
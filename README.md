# Darija Translator

A multi-platform Moroccan Darija translator powered by a Jakarta EE backend and clients for Chrome, mobile (Expo), PHP, and Python.

## Project Structure
- `server/` — Java 17 / Jakarta EE 11 REST API (Maven)
- `chrome-extension/` — Chrome Manifest V3 side panel extension
- `mobile-app/` — Expo / React Native mobile client
- `client-php/` — PHP client
- `client-python/` — Python client
- `docs/` — Sample request bodies and Postman collection

See [Architecture & UML Diagrams](docs/architecture.md)

## Setup

### 1. Environment & Config
1. Copy `.env.example` to `.env` and add your Gemini API key.
2. Copy `chrome-extension/config.example.js` to `chrome-extension/config.js`.
3. Copy `mobile-app/config.example.js` to `mobile-app/config.js`.

### 2. Backend (`server/`)
cd server
./mvnw clean package
Deploy the `.war` file from `server/target/` to a Jakarta EE 11 server (such as Payara, WildFly, or GlassFish) on port `8080`.

### 3. Chrome Extension (`chrome-extension/`)
1. Open `chrome://extensions` in Chrome and turn on **Developer mode**.
2. Click **Load unpacked** and select the `chrome-extension/` folder.

### 4. Mobile App (`mobile-app/`)
cd mobile-app
npm install
npx expo start
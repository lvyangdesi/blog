# Blog Project

## Tech Stack
- **Backend**: Spring Boot 4.0.6 / Java 17 / JPA / Security / JWT / MySQL
- **Frontend**: Vue 3 (Composition API, \<script setup>\) / Vite / Element Plus / Axios
- **AI**: DeepSeek (chat + embedding) via Spring AI

## Directory Structure
`
blog/
├── src/main/                     # Backend (Spring Boot)
│   ├── java/com/example/blog/
│   └── resources/
├── frontend/                     # Frontend (Vue 3 + Vite)
│   ├── src/
│   │   ├── APP.vue               # Root SPA page
│   │   ├── main.js               # App entry
│   │   └── components/           # Reusable Vue components
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── pom.xml
└── AGENTS.md
`

## Conventions
- Vue 3 Composition API with \<script setup>\
- Element Plus UI components
- Axios for API calls (base: \http://localhost:8080/api\)
- Token auth via localStorage.blog_token
- Single page app (no vue-router)

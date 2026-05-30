# ── 開発ステージ ──────────────────────────────
FROM node:20-alpine AS dev
WORKDIR /workspace
COPY package*.json ./
RUN npm ci
COPY . .
EXPOSE 5173
CMD ["npm", "run", "dev"]

# ── ビルドステージ ─────────────────────────────
FROM node:20-alpine AS build
WORKDIR /workspace
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# ── 本番ステージ (Nginx) ───────────────────────
FROM nginx:1.27-alpine AS prod
COPY --from=build /workspace/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

# ---------- Etapa 1: compilación (Node compila Angular) ----------
FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
# npm ci instala exactamente lo que dice package-lock.json
RUN npm ci
COPY . .
RUN npm run build

# ---------- Etapa 2: servidor web (Nginx solo sirve los archivos estáticos) ----------
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/bibliotech-v2fe/browser /usr/share/nginx/html
EXPOSE 80

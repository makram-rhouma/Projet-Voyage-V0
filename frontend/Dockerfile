# Frontend Dockerfile (dev-focused)
# Use Debian-based image for more reliable npm installs in containers
FROM node:20-bullseye-slim
WORKDIR /app
ENV CYPRESS_INSTALL_BINARY=0
# Improve npm reliability in CI/containers
RUN npm config set fund false \
 && npm config set audit false \
 && npm config set registry https://registry.npmjs.org/ \
 && npm config set fetch-timeout 600000 \
 && npm config set fetch-retry-maxtimeout 600000
COPY package.json package-lock.json* ./
# Install deps (respect package.json changes even if lockfile is stale)
RUN rm -f package-lock.json \
 && npm install --no-audit --no-fund --legacy-peer-deps --verbose
COPY . .
EXPOSE 4200
CMD ["npm", "run", "start"]

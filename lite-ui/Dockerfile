FROM node:20 AS base
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm install





# Development Stage
FROM base AS development
ENV NODE_ENV=development

COPY . /app

EXPOSE 5173

CMD ["npm", "run", "dev", "--host"]
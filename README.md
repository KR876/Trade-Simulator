# Stocksimulator

An online trading simulator where you can simulate real-time trading activity using live market data. Users are able to create a virtual portfolio, buy and sell a variety of stocks at current market prices, and track their performance over time.

# Run the app
- Clone the project and go to the root directory
- Start the database and yfinance proxy with docker-compose up -d
- Run the backend:
  - go to backend directory
  - ./gradlew bootRun
- Run the frontend:
  - open new terminal 
  - go to frontend directory
  - npm install (first time)
  - npm run dev
  - open the url in browser

# Build the app
- go to the root directory
- Build the backend:
  - go to backend directory
  - ./gradlew build
- Build the frontend:
  - go to frontend directory
  - npm install (first time)
  - npm run build

# How to build and run a Docker container

To deploy the entire application, using docker-compose is recommended.

## Docker Compose

Example docker-compose.yml is provided in the `deploy` folder.

To build and run using docker-compose:
- Go to the `backend` folder and build the backend jar file:
  - run `./gradlew build`
- Go to the `deploy` folder
- Run `docker-compose up --build`
- The application will be available at `http://localhost:3000`

## Individual containers

### Frontend
- To build: `docker build -t egerta/web-project:frontend frontend`
- To run: `docker run --rm -p 3000:80 egerta/web-project:frontend`

### Backend
- To build:
  - Go to `backend` directory
  - Run `./gradlew build` to create the jar file in `build/libs/`
  - Run `docker build -t egerta/web-project:backend .` to build the Docker image
- To run: `docker run --rm -p 8080:8080 egerta/web-project:backend`

### YFinance Proxy
- To build: `docker build -t egerta/web-project:yfinance-proxy yfinance-proxy`
- To run: `docker run --rm -p 8144:80 egerta/web-project:yfinance-proxy`

# Technology stack

- PostgreSQL
- React
- Vite
- Docker
- Gradle
- Spring Boot
- FastAPI

# Requirements

For development:
- NodeJS 24 or newer
- Java 21
- Docker

For deployment:
- Java 21
- Docker
- PostgreSQL 14 (can be run in Docker)
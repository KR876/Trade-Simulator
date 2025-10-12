# iti0302-2025-projekt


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
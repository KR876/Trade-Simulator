from fastapi import FastAPI, Response
import yfinance as yf
from curl_cffi import requests

yf_session = requests.Session(impersonate="chrome", debug=False)

app = FastAPI()


@app.get("/stocks/search")
def search_stocks(q: str):
    stocks = yf.Lookup(q, session=yf_session).stock
    # easiest way to properly handle nulls is to use to_json :(
    stocks_json = stocks.to_json(orient="table")
    return Response(content=stocks_json.encode("utf-8"), media_type="application/json")


@app.get("/stocks/popular")
def get_popular_stocks():
    result = yf.screen(query="most_actives", count=10, session=yf_session)
    return result


@app.get("/tickers/{symbol}/history")
def get_ticker_history(symbol: str):
    ticker = yf.Ticker(symbol, session=yf_session)
    history_df = ticker.history(period="5d", interval="1h")
    df_json = history_df.to_json(orient="table")
    return Response(content=df_json.encode("utf-8"), media_type="application/json")


@app.get("/tickers/{symbol}/info")
def get_ticker_info(symbol: str):
    ticker = yf.Ticker(symbol, session=yf_session)
    info = ticker.info
    return {"info": info}

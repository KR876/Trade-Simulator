import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Search, TrendingDown, TrendingUp } from "lucide-react";
import PropTypes from "prop-types";
import { useEffect, useState } from "react";

StockList.propTypes = {
  onSelectStock: PropTypes.func.isRequired,
  selectedStock: PropTypes.string,
};

export function StockList({ onSelectStock, selectedStock }) {
  const [activeSearchTerm, setActiveSearchTerm] = useState("");
  const [searchTerm, setSearchTerm] = useState("");
  const [stocks, setStocks] = useState([]);

  const fetchStocks = async (maybeQuery) => {
    try {
      setActiveSearchTerm(maybeQuery ?? "");
      if (maybeQuery) {
        const response = await fetch(
          `/api/public/stocks/search?q=${encodeURIComponent(maybeQuery)}`
        );
        const data = await response.json();
        setStocks(data);
      } else {
        const response = await fetch("/api/public/stocks/popular");
        const data = await response.json();
        setStocks(data);
      }
    } catch (error) {
      console.error("Error fetching stocks:", error);
    }
  };

  useEffect(() => {
    fetchStocks();
  }, []);

  useEffect(() => {
    const timeout = setTimeout(() => {
      if (searchTerm === activeSearchTerm) return;
      fetchStocks(searchTerm);
    }, 500);

    return () => clearTimeout(timeout);
  }, [searchTerm]);

  return (
    <Card className="bg-card">
      <CardHeader>
        <CardTitle className="text-card-foreground">Market Watch</CardTitle>
        <div className="relative mt-4">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search stocks..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="pl-10 bg-background text-foreground"
          />
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-2">
          {stocks.map((stock) => {
            const isPositive = stock.changePercent >= 0;

            return (
              <button
                key={stock.identifier}
                onClick={() => onSelectStock(stock.identifier)}
                className={`w-full rounded-lg border border-border bg-background p-4 transition-colors hover:bg-muted text-left ${
                  selectedStock === stock.identifier ? "bg-muted" : ""
                }`}
              >
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <h3 className="font-semibold text-foreground">
                      {stock.ticker}
                    </h3>
                    <p className="text-sm text-muted-foreground">
                      {stock.name}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="text-lg font-bold text-foreground">
                      ${stock.marketPrice.toFixed(2)}
                    </p>
                    <div
                      className={`flex items-center justify-end gap-1 text-sm font-medium ${
                        isPositive ? "text-chart-2" : "text-chart-1"
                      }`}
                    >
                      {isPositive ? (
                        <TrendingUp className="h-3 w-3" />
                      ) : (
                        <TrendingDown className="h-3 w-3" />
                      )}
                      {isPositive ? "+" : ""}
                      {stock.changePercent.toFixed(2)}%
                    </div>
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </CardContent>
    </Card>
  );
}

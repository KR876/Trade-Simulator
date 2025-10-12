import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useState, useEffect } from "react";
import { TrendingUp, TrendingDown } from "lucide-react";
import { Skeleton } from "@/components/ui/skeleton";
import {
  Area,
  AreaChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";

export function TradingPanel({ selectedStock }) {
  const [loading, setLoading] = useState(false);
  const [stock, setStock] = useState(null);

  useEffect(() => {
    async function fetchStockDetails() {
      if (!selectedStock) {
        setStock(null);
        return;
      }

      try {
        setLoading(true);
        const response = await fetch(
          `/api/public/stocks/history/${selectedStock}`
        );
        const data = await response.json();
        setStock(data);
      } catch (error) {
        console.error("Error fetching stock details:", error);
        setStock(null);
      } finally {
        setLoading(false);
      }
    }

    fetchStockDetails();
  }, [selectedStock]);

  const chartData = () => {
    if (!stock || !stock.history) return [];
    const pointCount = stock.history.timestamps.length;
    const data = [];
    for (let i = 0; i < pointCount; i++) {
      data.push({
        time: new Date(stock.history.timestamps[i]),
        price: stock.history.closePrices[i],
      });
    }
    return data;
  };

  if (!selectedStock || !stock) {
    return (
      <Card className="bg-card sticky top-4">
        <CardContent className="flex h-[600px] items-center justify-center">
          <div className="text-center">
            <TrendingUp className="mx-auto h-12 w-12 text-muted-foreground" />
            <p className="mt-4 text-muted-foreground">
              Select a stock to start trading
            </p>
          </div>
        </CardContent>
      </Card>
    );
  }

  const isPositive = stock.info.changePercent >= 0;

  return (
    <Card className="bg-card sticky top-4">
      {loading ? (
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="flex flex-col gap-2">
              <Skeleton className="h-8 w-20 rounded" />
              <Skeleton className="h-4 w-32 rounded" />
            </div>
            <Skeleton className="h-6 w-16 rounded-full" />
          </div>
          <div className="mt-4">
            <Skeleton className="h-10 w-32 rounded" />
          </div>
        </CardHeader>
      ) : (
        <>
          <CardHeader>
            <div className="flex items-start justify-between">
              <div>
                <CardTitle className="text-2xl text-card-foreground">
                  {stock.info.ticker}
                </CardTitle>
                <p className="text-sm text-muted-foreground">
                  {stock.info.name}
                </p>
              </div>
              <div
                className={`flex items-center gap-1 rounded-full px-3 py-1 text-sm font-medium ${
                  isPositive
                    ? "bg-chart-2/10 text-chart-2"
                    : "bg-chart-1/10 text-chart-1"
                }`}
              >
                {isPositive ? (
                  <TrendingUp className="h-4 w-4" />
                ) : (
                  <TrendingDown className="h-4 w-4" />
                )}
                {isPositive ? "+" : ""}
                {stock.info.changePercent.toFixed(2)}%
              </div>
            </div>
            <div className="mt-4">
              <p className="text-4xl font-bold text-card-foreground">
                ${stock.info.marketPrice.toFixed(2)}
              </p>
            </div>
          </CardHeader>
          <CardContent className="space-y-6">
            <div className="h-[150px] w-full">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={chartData()}>
                  <defs>
                    <linearGradient id="colorPrice" x1="0" y1="0" x2="0" y2="1">
                      <stop
                        offset="5%"
                        stopColor={
                          isPositive ? "var(--chart-2)" : "var(--chart-1)"
                        }
                        stopOpacity={0.3}
                      />
                      <stop
                        offset="95%"
                        stopColor={
                          isPositive ? "var(--chart-2)" : "var(--chart-1)"
                        }
                        stopOpacity={0}
                      />
                    </linearGradient>
                  </defs>
                  <XAxis
                    dataKey="time"
                    stroke="var(--muted-foreground)"
                    fontSize={10}
                    tickLine={false}
                    axisLine={false}
                    interval={9}
                    tickFormatter={(date) => date.toLocaleDateString("en-US")}
                  />
                  <YAxis
                    stroke="var(--muted-foreground)"
                    fontSize={10}
                    tickLine={false}
                    axisLine={false}
                    domain={["dataMin", "dataMax"]}
                    tickFormatter={(value) => `$${value.toFixed(0)}`}
                  />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: "var(--card)",
                      border: "1px solid var(--border)",
                      borderRadius: "8px",
                      color: "var(--card-foreground)",
                    }}
                    labelFormatter={(date) => date.toLocaleString("en-US")}
                    formatter={(value) => [`$${value.toFixed(2)}`, "Price"]}
                  />
                  <Area
                    type="monotone"
                    dataKey="price"
                    stroke={isPositive ? "var(--chart-2)" : "var(--chart-1)"}
                    strokeWidth={2}
                    fillOpacity={1}
                    fill="url(#colorPrice)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </>
      )}
    </Card>
  );
}

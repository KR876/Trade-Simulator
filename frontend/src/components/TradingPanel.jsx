import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/card";
import {useState, useEffect} from "react";
import {TrendingUp, TrendingDown} from "lucide-react";
import {Skeleton} from "@/components/ui/skeleton";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";
import {Label} from "@/components/ui/label";
import {
    Area,
    AreaChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from "recharts";
import {apiFetch} from "../lib/api.js";
import PropTypes from "prop-types";
import {useUserInfo} from "@/hooks/useUserInfo.js";
import {usePortfolio} from "@/hooks/usePortfolio.js";

StockChart.propTypes = {
    stock: PropTypes.object.isRequired,
};

function StockChart({stock}) {
    const isPositive = stock.info.changePercent >= 0;

    const chartData = () => {
        if (!stock?.history) return [];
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

    return (
        <div className="h-[150px] w-full">
            <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={chartData()}>
                    <defs>
                        <linearGradient id="colorPrice" x1="0" y1="0" x2="0" y2="1">
                            <stop
                                offset="5%"
                                stopColor={isPositive ? "var(--chart-2)" : "var(--chart-1)"}
                                stopOpacity={0.3}
                            />
                            <stop
                                offset="95%"
                                stopColor={isPositive ? "var(--chart-2)" : "var(--chart-1)"}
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
    );
}

TradeForm.propTypes = {
    selectedStock: PropTypes.string.isRequired,
    stock: PropTypes.object.isRequired,
    onBalanceUpdate: PropTypes.func,
};

function TradeForm({selectedStock, stock, onBalanceUpdate, updatePortfolio}) {
    const [quantity, setQuantity] = useState(1);
    const [tradeLoading, setTradeLoading] = useState(false);
    const [tradeMessage, setTradeMessage] = useState(null);

    const handleTrade = async (type) => {
        if (quantity <= 0) {
            setTradeMessage({type: "error", text: "Quantity must be positive"});
            return;
        }

        try {
            setTradeLoading(true);
            setTradeMessage(null);

            const response = await apiFetch(`/api/trade/${type}`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    symbol: selectedStock,
                    quantity: Number.parseInt(quantity),
                }),
            });

            const data = await response.json();

            if (response.ok && data.success) {
                setTradeMessage({
                    type: "success",
                    text: data.message,
                });
                setQuantity(1);

                onBalanceUpdate();
                updatePortfolio();
            } else {
                setTradeMessage({
                    type: "error",
                    text: data.message || "Trade failed",
                });
            }
        } catch (error) {
            console.error("Trade error:", error);
            setTradeMessage({
                type: "error",
                text: "Failed to execute trade",
            });
        } finally {
            setTradeLoading(false);
        }
    };

    return (
        <div className="space-y-4">
            <div className="space-y-2">
                <Label htmlFor="quantity" className="text-foreground">
                    Quantity
                </Label>
                <Input
                    id="quantity"
                    type="number"
                    min="1"
                    value={quantity}
                    onChange={(e) => setQuantity(e.target.value)}
                    className="bg-background text-foreground"
                    disabled={tradeLoading}
                />
                <p className="text-sm text-muted-foreground">
                    Total: ${(stock.info.marketPrice * quantity).toFixed(2)}
                </p>
            </div>

            {tradeMessage && (
                <div
                    className={`p-3 rounded-lg text-sm ${
                        tradeMessage.type === "success"
                            ? "bg-chart-2/10 text-chart-2 border border-chart-2/20"
                            : "bg-chart-1/10 text-chart-1 border border-chart-1/20"
                    }`}
                >
                    {tradeMessage.text}
                </div>
            )}
            <div className="grid grid-cols-2 gap-3">
                <Button
                    onClick={() => handleTrade("buy")}
                    disabled={tradeLoading}
                    className="bg-chart-2 hover:bg-chart-2/90 text-white"
                >
                    {tradeLoading ? "Processing..." : "Buy"}
                </Button>
                <Button
                    onClick={() => handleTrade("sell")}
                    disabled={tradeLoading}
                    variant="destructive"
                    className="bg-chart-1 hover:bg-chart-1/90 text-white"
                >
                    {tradeLoading ? "Processing..." : "Sell"}
                </Button>
            </div>
        </div>
    );
}

TradingPanel.propTypes = {
    selectedStock: PropTypes.string,
};

export function TradingPanel({selectedStock}) {
    const [loading, setLoading] = useState(false);
    const [stock, setStock] = useState(null);
    const [balance, setBalance] = useState(null);

    const {data: userInfo, refetchUserInfo} = useUserInfo();

    const {data: portfolio, refetchPortfolio} = usePortfolio();

    const holding = portfolio?.holdings.find(holding => holding.stockSymbol === stock?.info.ticker) || null

    useEffect(() => {
        if (userInfo) {
            setBalance(userInfo.balance);
        }
    }, [userInfo]);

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

    if (!selectedStock || !stock) {
        return (
            <Card className="bg-card sticky top-4">
                <CardContent className="flex h-[600px] items-center justify-center">
                    <div className="text-center">
                        <TrendingUp className="mx-auto h-12 w-12 text-muted-foreground"/>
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
                            <Skeleton className="h-8 w-20 rounded"/>
                            <Skeleton className="h-4 w-32 rounded"/>
                        </div>
                        <Skeleton className="h-6 w-16 rounded-full"/>
                    </div>
                    <div className="mt-4">
                        <Skeleton className="h-10 w-32 rounded"/>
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
                                    <TrendingUp className="h-4 w-4"/>
                                ) : (
                                    <TrendingDown className="h-4 w-4"/>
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
                        <StockChart stock={stock}/>
                        <div className="border-t border-border pt-6">
                            <div className="flex justify-between items-center mb-4">
                                <h3 className="text-lg font-semibold text-card-foreground">
                                    Trade
                                </h3>
                                <div className="text-right space-y-1">
                                {balance && (
                                    <p className="text-sm text-muted-foreground">
                                        Cash:{" "}
                                        <span className="font-semibold text-foreground">
                                                ${balance.toFixed(2)}
                                        </span>
                                    </p>
                                )}
                                {holding && (
                                    <p className="text-sm text-muted-foreground">
                                        You own {" "}
                                        <span className="font-semibold text-foreground">
                                            {holding.quantity}
                                        </span>
                                        {" "} shares
                                    </p>
                                )}
                                </div>
                            </div>
                            <TradeForm
                                stock={stock}
                                selectedStock={selectedStock}
                                onBalanceUpdate={refetchUserInfo}
                                updatePortfolio={refetchPortfolio}
                            />
                        </div>
                    </CardContent>
                </>
            )}
        </Card>
    );
}

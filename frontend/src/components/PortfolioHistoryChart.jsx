import {useQuery} from "@tanstack/react-query";
import {apiFetch} from "@/lib/api.js";
import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import React, {useMemo} from "react";
import {Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis} from "recharts";
import {ChartContainer, ChartTooltip, ChartTooltipContent} from "@/components/ui/chart.jsx";
import {Spinner} from "@/components/ui/spinner.jsx";
import {usePortfolio} from "@/hooks/usePortfolio.js";
import {TrendingDown, TrendingUp} from "lucide-react";

export default function PortfolioHistoryChart() {
    const {data: historyData, isLoading: historyIsLoading, error: historyError} = useQuery({
        queryKey: ['portfolioHistory'],
        queryFn: async () => {
            const res = await apiFetch("/api/portfolio/history");
            if (!res.ok) throw new Error('Failed to fetch portfolio history');
            return res.json();
        },

        refetchInterval: 60000 * 30,
    });

    const {data: portfolio, isLoading: portfolioIsLoading, error: portfolioError} = usePortfolio();

    const chartData = useMemo(() => {
        if (!historyData) return [];
        return historyData.dates.map((date, i) => {
            const value = historyData.values[i];
            const prevValue = i > 0 ? historyData.values[i - 1] : value;
            const dailyChange = value - prevValue;
            const dailyChangePercent = prevValue !== 0 ? (dailyChange / prevValue) * 100 : 0;
            return {
                time: date,
                value,
                dailyChangePercent,
            };
        });
    }, [historyData]);

    const INITIAL_VALUE = 100000;

    const portfolioValue = portfolio?.currentValue ?? 0;
    const change = portfolio?.currentValue ? portfolioValue - INITIAL_VALUE : 0;
    const portfolioReturnPercent = portfolio?.currentValue
        ? ((change / INITIAL_VALUE) * 100).toFixed(2)
        : "0.00";

    const isPositive = portfolioReturnPercent >= 0;

    return (
        <Card>
            <CardHeader>
                <CardTitle>Portfolio performance</CardTitle>
                <CardDescription>Your portfolio value over 30 days</CardDescription>
            </CardHeader>
            <CardContent>
                <div className="grid gap-4 md:grid-cols-3">
                    <div>
                        <p className="text-sm text-muted-foreground">Portfolio Value</p>
                        <p className="text-3xl font-bold text-card-foreground">
                            ${portfolioValue.toLocaleString("en-US", {
                            minimumFractionDigits: 2,
                            maximumFractionDigits: 2
                        })}
                        </p>
                    </div>
                    <div>
                        <p className="text-sm text-muted-foreground">Total Return</p>
                        <div className="flex items-center gap-2">
                            <p className={`text-2xl font-semibold ${isPositive ? "text-green-600" : "text-red-600"}`}>
                                {isPositive ? "+" : ""}
                                {change.toLocaleString("en-US", {
                                    minimumFractionDigits: 2,
                                    maximumFractionDigits: 2
                                })}
                            </p>
                            <div
                                className={`flex items-center gap-1 rounded-full px-2 py-1 text-xs font-medium ${isPositive ? "bg-success/10 text-green-600" : "bg-destructive/10 text-red-600"}`}
                            >
                                {isPositive ? <TrendingUp className="h-3 w-3"/> : <TrendingDown className="h-3 w-3"/>}
                                {Math.abs(portfolioReturnPercent).toFixed(2)}%
                            </div>
                        </div>
                    </div>
                </div>
                {historyIsLoading && (
                    <div className="flex justify-center items-center min-h-40">
                        <Spinner className="w-12 h-12"/>
                    </div>
                )}

                {historyError && (
                    <div className="flex justify-center items-center min-h-40 text-red-500">
                        <span>{historyError.message}</span>
                    </div>
                )}

                {historyData && !chartData.length && (
                    <div className="flex justify-center items-center min-h-40 text-gray-500">
                        No portfolio data available
                    </div>
                )}

                {historyData && chartData.length > 0 && (
                    <ChartContainer config={{
                        value: {
                            label: "Value",
                            color: "#3b82f6"
                        },
                    }}
                                    className="h-[300px] w-full"
                    >
                        <ResponsiveContainer width="100%" height="100%">
                            <LineChart data={chartData}>
                                <XAxis
                                    dataKey="time"
                                    className="text-xs"
                                    tick={{fontSize: 12}}
                                />
                                <YAxis
                                    className="text-xs"
                                    tick={{fontSize: 12}}
                                />
                                <Legend verticalAlign="bottom" align="center"/>
                                <ChartTooltip
                                    content={
                                        <ChartTooltipContent
                                            formatter={(value, name, props) => {
                                                const {payload} = props;
                                                const dailyChangePercent = payload?.dailyChangePercent ?? 0;
                                                const sign = dailyChangePercent >= 0 ? "+" : "-";
                                                return [
                                                    `Value: $${value.toLocaleString("en-US", {
                                                        minimumFractionDigits: 2,
                                                        maximumFractionDigits: 2
                                                    })}`,
                                                    ` (${sign}${Math.abs(dailyChangePercent).toFixed(2)}%)`
                                                ];
                                            }}
                                            labelFormatter={(label) => `Date: ${label}`}
                                        />
                                    }
                                />
                                <Line
                                    type="monotone"
                                    dataKey="value"
                                    stroke="#3b82f6"
                                    strokeWidth={3}
                                    dot={false}
                                    name="Portfolio Value"
                                />
                            </LineChart>
                        </ResponsiveContainer>
                    </ChartContainer>
                )}
            </CardContent>
        </Card>
    )
}
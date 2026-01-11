import {useQuery} from "@tanstack/react-query";
import {apiFetch} from "@/lib/api.js";
import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import React, {useMemo} from "react";
import {Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis} from "recharts";
import {ChartContainer, ChartTooltip, ChartTooltipContent} from "@/components/ui/chart.jsx";
import {Spinner} from "@/components/ui/spinner.jsx";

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

    const chartData = useMemo(() => {
        if (!historyData) return [];
        return historyData.dates.map((date, i) => ({
            time: date,
            value: historyData.values[i],
        }));
    }, [historyData]);

    return (
        <Card>
            <CardHeader>
                <CardTitle>Portfolio performance</CardTitle>
                <CardDescription>Your portfolio value over 30 days</CardDescription>
            </CardHeader>
            <CardContent>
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

                {historyData && !historyData.length && (
                     <div className="flex justify-center items-center min-h-40 text-gray-500">
                        No portfolio data available
                    </div>
                )}

                {historyData && historyData.length > 0 && (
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
                                    content={<ChartTooltipContent
                                        formatter={(value) => [
                                            `Value: $${value}`,
                                        ]}
                                        labelFormatter={(label) => `Date: ${label}`}
                                    />}
                                />
                                <Line
                                    type="monotone"
                                    dataKey="value"
                                    stroke="#3b82f6"
                                    strokeWidth={3}
                                    dot={false}
                                    name="Value"
                                />
                            </LineChart>
                        </ResponsiveContainer>
                    </ChartContainer>
                )}
            </CardContent>
        </Card>
    )
}
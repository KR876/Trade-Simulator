import {usePortfolio} from "@/hooks/usePortfolio.js";
import {useMemo, useState} from "react";
import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import {Button} from "@/components/ui/button.jsx";
import {Spinner} from "@/components/ui/spinner.jsx";
import {ChartContainer, ChartTooltip, ChartTooltipContent} from "@/components/ui/chart.jsx";
import {Cell, Pie, PieChart, ResponsiveContainer} from "recharts";
import {ChartPie} from "lucide-react";


export default function AllocationChart() {
    const {data, isLoading, error} = usePortfolio();
    const [selectedChart, setSelectedChart] = useState("sector");

    let holdings = data?.holdings ?? [];

    const createChartData = (groupBy) => {
        const map = {};

        holdings.forEach(holding => {
            const value = holding.currentPrice * holding.quantity;
            const key = holding[groupBy];
            map[key] = (map[key] || 0) + value
        })
        return Object.entries(map).map(([name, value], i) => ({id: i, name, value}));
    }

    const sectorData = createChartData("sector");
    const countryData = createChartData("country");
    const assetData = createChartData("stockSymbol");

    const generateColors = (num) => {
        const colors = [];
        const hueStep = 360 / num;

        for (let i = 0; i < num; i++) {
            const hue = (i * hueStep) % 360;
            const saturation = 60 + (i % 3) * 15; // 60%, 75%, 90%
            const lightness = 45 + (i % 2) * 15;   // 45%, 60%
            colors.push(`hsl(${hue}, ${saturation}%, ${lightness}%)`);
        }
        return colors;
    };

    const handleTabClick = (chartType) => {
        setSelectedChart(chartType);
    };

    const renderChart = () => {
        switch (selectedChart) {
            case "sector":
                return sectorData;
            case "country":
                return countryData;
            case "symbol":
                return assetData;
            default:
                return sectorData;
        }
    };

    const chartData = renderChart();

    const colors = useMemo(() => {
        if (!assetData) {
            return null;
        }

        return generateColors(assetData.length);
    }, [assetData]);


    return (
        <Card>
            <CardHeader>
                <CardTitle className="flex items-center gap-2 text-card-foreground">
                    <ChartPie className="h-5 w-5" />
                    Portfolio Allocation
                </CardTitle>
                <CardDescription>View your portfolio distribution by different categories</CardDescription>
            </CardHeader>
            <CardContent>
                <div className="flex gap-2 mb-6">
                    <Button
                        onClick={() => handleTabClick('symbol')}
                        variant={selectedChart === "symbol" ? "default" : "outlined"}
                        size="sm"
                    >
                        By Assets
                    </Button>
                    <Button
                        onClick={() => handleTabClick('sector')}
                        variant={selectedChart === "sector" ? "default" : "outlined"}
                        size="sm"
                    >
                        By Sectors
                    </Button>
                    <Button
                        onClick={() => handleTabClick('country')}
                        variant={selectedChart === "country" ? "default" : "outlined"}
                        size="sm"
                    >
                        By Countries
                    </Button>
                </div>
                <div className="">
                    <div className="flex justify-center">
                        {isLoading && (
                            <div className="flex justify-center items-center min-h-40">
                                <Spinner className="w-12 h-12"/>
                            </div>
                        )}

                        {error && (
                            <div className="flex justify-center items-center min-h-40 text-red-500 mb-4">
                                <span>{error.message}</span>
                            </div>
                        )}

                        {data && chartData && !chartData.length && (
                            <div className="flex justify-center items-center min-h-40 text-gray-500 mb-4">
                                No portfolio data available
                            </div>
                        )}

                        {data && chartData && chartData.length > 0 && (
                            <ChartContainer
                                config={{}}
                                className="w-full h-[400px]"
                            >
                                <ResponsiveContainer width="100%" height="100%">
                                    <PieChart>
                                        <ChartTooltip
                                            cursor={false}
                                            content={<ChartTooltipContent hideLabel/>}
                                            formatter={(value, name, props) => [`${name}: `, `$${value.toFixed(2)}`]}
                                        />
                                        <Pie
                                            className="outline-none"
                                            data={chartData}
                                            dataKey="value"
                                            nameKey="name"
                                            cx="50%"
                                            cy="50%"
                                            innerRadius={60}
                                            outerRadius={120}
                                            paddingAngle={2}
                                            label={({name, percent}) => ` ${name} ${(percent * 100).toFixed(0)}%`}
                                            labelLine={true}
                                            fontSize={15}
                                        >
                                            {chartData.map((entry, index) => (
                                                <Cell
                                                    key={`cell-${entry.id}`}
                                                    fill={colors[index % colors.length]}
                                                />
                                            ))}
                                        </Pie>
                                    </PieChart>
                                </ResponsiveContainer>
                            </ChartContainer>
                        )}
                    </div>
                </div>
            </CardContent>
        </Card>
    )
}
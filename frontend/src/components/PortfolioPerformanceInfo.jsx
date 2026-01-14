import {usePortfolio} from "@/hooks/usePortfolio.js";
import {usePortfolioMetrics} from "@/hooks/usePortfolioMetrics.js";
import {Card, CardContent, CardDescription, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import {Progress} from "@/components/ui/progress.jsx";


export default function PortfolioPerformanceInfo() {
    const {data: portfolio, isLoading: portfolioIsLoading, error: portfolioError} = usePortfolio();
    const {data: metrics, isLoading: metricsIsLoading, error: metricsError} = usePortfolioMetrics();

    function normalizeProgress(value) {
        const min = -1;
        const max = 2;

        const clamp = Math.min(Math.max(value, min), max);

        const normalizedValue = (clamp - min) / (max - min);

        return normalizedValue * 100;
    }

    const volatility = metrics?.volatility?.toFixed(3);
    const averageDailyGrowth = metrics?.averageDailyGrowth?.toFixed(3);
    const sharpeRatio = metrics?.sharpeRatio?.toFixed(2);

    const totalInvested = portfolio?.totalInvested ?? 0;
    const currentInvestmentValue = portfolio?.currentInvestmentValue ?? 0;

    const investmentReturnPercent = portfolio?.investmentReturnPercent?.toFixed(2) ?? 0;

    return (
        <Card>
            <CardHeader>
                <CardTitle>Performance Metrics</CardTitle>
                <CardDescription>Portfolio performance analysis</CardDescription>
            </CardHeader>
            <CardContent>
                <div className="flex flex-col justify-between gap-10">
                    <div className="grid grid-cols-2 gap-4">
                        <div className="space-y-2">
                            <p className="text-sm font-medium">Total Invested</p>
                            <p className="text-2xl font-bold">
                                {totalInvested.toLocaleString("en-US", {
                                    minimumFractionDigits: 2,
                                    maximumFractionDigits: 2
                                })}
                            </p>
                            <p className="text-xs text-muted-foreground">Total capital invested</p>
                        </div>
                        <div className="space-y-2">
                            <p className="text-sm font-medium">Investments market value</p>
                            <p className={`text-2xl font-bold flex items-center`}>
                                {currentInvestmentValue.toLocaleString("en-US", {
                                    minimumFractionDigits: 2,
                                    maximumFractionDigits: 2
                                })}
                                <span
                                    className={`ml-2 text-sm font-normal ${investmentReturnPercent >= 0 ? "text-green-600" : "text-red-600"}`}>
                                    ({investmentReturnPercent >= 0 ? "" : "-"}{investmentReturnPercent}%)
                            </span>
                            </p>
                            <p className="text-xs text-muted-foreground">Return on invested amount</p>
                        </div>
                    </div>
                    <div className="grid grid-cols-2 gap-4">
                        <div className="space-y-2">
                            <p className="text-sm font-medium">Volatility</p>
                            <p className={`text-2xl font-bold ${volatility == null ? "text-gray-400" : ""}`}>{volatility ? `${volatility}%` : "-"}</p>
                            <p className="text-xs text-muted-foreground">
                                Standard deviation of daily returns over the last 30 days
                            </p>
                        </div>
                        <div className="space-y-2">
                            <p className="text-sm font-medium">Average Daily Growth</p>
                            <p className={`text-2xl font-bold ${averageDailyGrowth == null ? "text-gray-400"
                                : averageDailyGrowth >= 0 ? "text-green-600" : "text-red-600"}`}>
                                {averageDailyGrowth ? `${averageDailyGrowth}%` : "-"}
                            </p>
                            <p className="text-xs text-muted-foreground">Average daily growth over the last 30 days.</p>
                        </div>
                    </div>
                    <div className="space-y-2">
                        <div className="flex justify-between items-center">
                            <p className="text-sm font-medium">Sharpe Ratio</p>
                            <p className={`text-2xl font-bold ${sharpeRatio == null ? "text-gray-400"
                                : sharpeRatio >= 0 ? "text-green-600" : "text-red-600"}`}>
                                {sharpeRatio ? sharpeRatio : "-"}
                            </p>
                        </div>
                        <div className="space-y-2">
                            <div className="flex justify-between text-xs text-muted-foreground">
                                <span>Poor (-1)</span>
                                <span>Good (1)</span>
                                <span>Excellent (2+)</span>
                            </div>
                            <Progress color={sharpeRatio > 0 ? "bg-green-500" : "bg-red-500"}
                                      value={normalizeProgress(sharpeRatio)}/>
                            <p className="text-xs text-muted-foreground">Risk-adjusted return over the last 30 days</p>
                        </div>
                    </div>
                </div>
            </CardContent>
        </Card>
    )
}
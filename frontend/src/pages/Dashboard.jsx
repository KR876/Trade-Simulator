import AllocationChart from "@/components/AllocationChart.jsx";
import PortfolioHistoryChart from "@/components/PortfolioHistoryChart.jsx";
import PortfolioPerformanceInfo from "@/components/PortfolioPerformanceInfo.jsx";
import TradeStatistics from "../components/TradeStatistics.jsx";

export default function Dashboard() {
    return (
        <div className="container mx-auto px-4 py-8 space-y-10">
            <div className="space-y-6 mb-6">
                <div>
                    <h2 className="text-3xl font-bold text-foreground mb-2">Dashboard</h2>
                    <p className="text-muted-foreground">Welcome back! Here's your portfolio overview.</p>
                </div>
            </div>
            <PortfolioHistoryChart/>
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <AllocationChart/>
                <PortfolioPerformanceInfo/>
                <div className="md:col-span-2">
                    <TradeStatistics />
                </div>
            </div>
        </div>
    )
}
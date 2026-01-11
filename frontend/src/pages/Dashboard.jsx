import AllocationChart from "@/components/AllocationChart.jsx";
import PortfolioHistoryChart from "@/components/PortfolioHistoryChart.jsx";

export default function Dashboard() {
    return (
        <div className="container mx-auto px-4 py-8 space-y-10">
            <div className="space-y-6 mb-6">
                <div>
                    <h2 className="text-3xl font-bold text-foreground mb-2">Dashboard</h2>
                    <p className="text-muted-foreground">Welcome back! Here's your portfolio overview.</p>
                </div>
            </div>
            <PortfolioHistoryChart />
            <div className="flex flex-col md:flex-row md:space-x-6 space-y-6 md:space-y-0">
                <AllocationChart/>
            </div>
        </div>
    )
}
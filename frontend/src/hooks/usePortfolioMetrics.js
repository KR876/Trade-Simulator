import {useQuery} from "@tanstack/react-query";
import {apiFetch} from "@/lib/api.js";  // Add this import

const fetchPortfolioMetrics = async () => {
    const res = await apiFetch("/api/portfolio/metrics", {
        method: "GET",
    });
    if (!res.ok) throw new Error("Failed to fetch portfolio metrics");
    return res.json();
}

export function usePortfolioMetrics() {
    return useQuery({
        queryKey: ["portfolioMetrics"],
        queryFn: fetchPortfolioMetrics,
        refetchInterval: 60000 * 30,
    })
}
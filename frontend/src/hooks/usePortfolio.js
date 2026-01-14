import {useQuery} from "@tanstack/react-query";
import {apiFetch} from "@/lib/api.js";  // Add this import

const fetchPortfolio = async () => {
    const res = await apiFetch("/api/portfolio", {
        method: "GET",
    });
    if (!res.ok) throw new Error("Failed to fetch portfolio");
    return res.json();
}

export function usePortfolio() {
    const query = useQuery({
        queryKey: ["portfolio"],
        queryFn: fetchPortfolio,
        refetchInterval: 60000 * 30,
    })

    return {
        ...query,
        refetchPortfolio: query.refetch,
    };
}
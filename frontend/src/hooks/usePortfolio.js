import {useQuery} from "@tanstack/react-query";

const fetchPortfolio = async () => {
    const res = await fetch("api/portfolio", {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
    },
    })
    if (!res.ok) throw new Error("Failed to fetch portfolio");
    return res.json();
}

export function usePortfolio() {
    return useQuery({
        queryKey: ["portfolio"],
        queryFn: fetchPortfolio,
        refetchInterval: 60000 * 30,
    })
}
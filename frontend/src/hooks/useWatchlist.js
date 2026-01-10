import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {apiFetch} from "@/lib/api.js";

const fetchWatchlist = async () => {
    const res = await apiFetch("/api/watchlist", {
        method: "GET",
    });
    if (!res.ok) throw new Error("Failed to fetch portfolio");
    return res.json();
}


async function addToWatchlist(stock) {
    const res = await apiFetch("/api/watchlist", {
        method: "POST",
        body: JSON.stringify({"stockSymbol": stock.identifier})
    });

    if (!res.ok) throw new Error("Failed to add");
}


async function removeFromWatchlist(stock) {
    const res = await apiFetch("/api/watchlist", {
        method: "DELETE",
        body: JSON.stringify({"stockSymbol": stock.identifier})
    });

    if (!res.ok) throw new Error("Failed to remove");
}


export function useWatchlist() {
    const queryClient = useQueryClient();

    const watchlistQuery = useQuery({
        queryKey: ["watchlist"],
        queryFn: fetchWatchlist,
        refetchInterval: 60000 * 30,
    })

    const addMutation = useMutation({
        mutationFn: addToWatchlist,
        onMutate: async (stock) => {
            await queryClient.cancelQueries(["watchlist"]);

            const previous = queryClient.getQueryData(["watchlist"]) ?? [];

            queryClient.setQueryData(["watchlist"], old => [
                ...(old ?? []),
                stock
            ]);

            return {previous};
        },
        onError: (_, __, context) => {
            queryClient.setQueryData(["watchlist"], context.previous);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ["watchlist"]});
        }
    });

    const removeMutation = useMutation({
        mutationFn: removeFromWatchlist,
        onMutate: async (stock) => {
            await queryClient.cancelQueries(["watchlist"]);

            const previous = queryClient.getQueryData(["watchlist"]) ?? [];

            queryClient.setQueryData(
                ["watchlist"],
                old => old.filter(s => s.identifier !== stock.identifier)
            );

            return {previous};
        },
        onError: (_, __, context) => {
            queryClient.setQueryData(["watchlist"], context.previous);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ["watchlist"]});
        }
    });

    return {
        data: watchlistQuery.data ?? [],
        isLoading: watchlistQuery.isLoading,
        error: watchlistQuery.error,
        addToWatchlist: addMutation.mutate,
        removeFromWatchlist: removeMutation.mutate
    };
}
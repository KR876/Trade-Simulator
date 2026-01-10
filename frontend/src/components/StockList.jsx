import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/card";
import {Input} from "@/components/ui/input";
import {Search, Star, TrendingDown, TrendingUp} from "lucide-react";
import PropTypes from "prop-types";
import {useEffect, useMemo, useState} from "react";
import {Button} from "@/components/ui/button.jsx";
import {useWatchlist} from "@/hooks/useWatchlist.js";
import {Spinner} from "@/components/ui/spinner.jsx";

StockList.propTypes = {
  onSelectStock: PropTypes.func.isRequired,
  selectedStock: PropTypes.string,
};

export function StockList({onSelectStock, selectedStock}) {
    const [activeSearchTerm, setActiveSearchTerm] = useState("");
    const [searchTerm, setSearchTerm] = useState("");
    const [stocks, setStocks] = useState([]);
    const [activeTab, setActiveTab] = useState("popular");

    const {
        data: watchlistData,
        isLoading: watchlistIsLoading,
        error: watchlistError,
        addToWatchlist,
        removeFromWatchlist
    } = useWatchlist();

    const MIN_QUERY_LENGTH = 3;

    let watchlist = watchlistData ? watchlistData : [];

    const switchTab = (tab) => {
        setActiveTab(tab);
        onSelectStock("");
    }

    const fetchStocks = async (maybeQuery) => {
        try {
            setActiveSearchTerm(maybeQuery ?? "");
            if (maybeQuery && maybeQuery.length >= MIN_QUERY_LENGTH) {
                const response = await fetch(
                    `/api/public/stocks/search?q=${encodeURIComponent(maybeQuery)}`
                );
                const data = await response.json();
                setStocks(data);
            } else {
                const response = await fetch("/api/public/stocks/popular");
                const data = await response.json();
                setStocks(data);
            }
        } catch (error) {
            console.error("Error fetching stocks:", error);
        }
    };

    useEffect(() => {
        fetchStocks();
    }, []);

    useEffect(() => {
        if (activeTab !== "popular") return;

        const timeout = setTimeout(() => {
            if (searchTerm === activeSearchTerm) return;
            fetchStocks(searchTerm);
        }, 500);

        return () => clearTimeout(timeout);
    }, [searchTerm]);

    const displayedStocks = useMemo(() => {
        if (activeTab === "watchlist") {
            if (!searchTerm) return watchlist;

            const q = searchTerm.toLowerCase();
            return watchlist.filter(
                stock =>
                    stock.ticker.toLowerCase().includes(q) ||
                    stock.name.toLowerCase().includes(q)
            );
        }

        return stocks;
    }, [activeTab, stocks, watchlist, searchTerm]);

    return (
        <Card className="bg-card">
            <CardHeader>
                <CardTitle className="text-card-foreground">Market Watch</CardTitle>
                <div className="relative mt-4">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"/>
                    <Input
                        placeholder="Search stocks..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="pl-10 bg-background text-foreground"
                    />
                </div>
            </CardHeader>
            <CardContent>
                <div className="flex gap-2 mb-6">
                    <Button
                        onClick={() => switchTab("popular")}
                        variant={activeTab === "popular" ? "default" : "outline"}
                        size="sm"
                    >
                        Popular
                    </Button>

                    <Button
                        onClick={() => switchTab("watchlist")}
                        variant={activeTab === "watchlist" ? "default" : "outline"}
                        size="sm"
                    >
                        Watchlist
                    </Button>
                </div>
                <div className="space-y-2">
                    {activeTab === "watchlist" && watchlistIsLoading && (
                        <div className="flex items-center justify-center gap-2 text-sm text-muted-foreground">
                            <Spinner color="gray" size="sm"/>
                            <span>Loading watchlist…</span>
                        </div>

                    )}

                    {activeTab === "watchlist" && !watchlistIsLoading && !watchlistError && displayedStocks.length === 0 && (
                        <p className="text-sm text-muted-foreground text-center py-6">
                            Your watchlist is empty
                        </p>
                    )}

                    {activeTab === "watchlist" && watchlistError && (
                        <p className="text-sm text-red-500 text-center py-6">
                            Error fetching your watchlist
                        </p>
                    )}

                    {displayedStocks.map((stock) => {
                        const isPositive = stock.changePercent >= 0;
                        const isInWatchlist = watchlist.some(
                            s => s.identifier === stock.identifier
                        );

                        return (
                            <button
                                key={stock.identifier}
                                onClick={() => onSelectStock(stock.identifier)}
                                className={`group w-full rounded-lg border border-border bg-background p-4 transition-colors hover:bg-muted text-left ${
                                    selectedStock === stock.identifier ? "bg-muted" : ""
                                }`}
                            >
                                <div className="flex items-center justify-between">
                                    <div className="flex-1">
                                        <h3 className="font-semibold text-foreground">
                                            {stock.ticker}
                                        </h3>
                                        <p className="text-sm text-muted-foreground">
                                            {stock.name}
                                        </p>
                                    </div>
                                    <div className="text-right">
                                        <p className="text-lg font-bold text-foreground">
                                            ${stock.marketPrice.toFixed(2)}
                                        </p>
                                        <div
                                            className={`flex items-center justify-end gap-1 text-sm font-medium ${
                                                isPositive ? "text-chart-2" : "text-chart-1"
                                            }`}
                                        >
                                            {isPositive ? (
                                                <TrendingUp className="h-3 w-3"/>
                                            ) : (
                                                <TrendingDown className="h-3 w-3"/>
                                            )}
                                            {isPositive ? "+" : ""}
                                            {stock.changePercent.toFixed(2)}%
                                        </div>
                                    </div>
                                    <div
                                        onClick={(e) => {
                                            e.stopPropagation();
                                            isInWatchlist
                                                ? removeFromWatchlist(stock)
                                                : addToWatchlist(stock);
                                        }}
                                        className="p-1 ml-2 rounded hover:bg-muted cursor-pointer opacity-0 group-hover:opacity-100 transition-opacity"
                                    >
                                        {isInWatchlist ? (
                                            <Star className="h-4 w-4 text-amber-400"/>
                                        ) : (
                                            <Star className="h-4 w-4 text-gray-400"/>
                                        )}
                                    </div>
                                </div>
                            </button>
                        );
                    })}
                </div>
            </CardContent>
        </Card>
    );
}

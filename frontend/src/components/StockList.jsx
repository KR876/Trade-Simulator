import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/card";
import {Input} from "@/components/ui/input";
import {Search, Star, TrendingDown, TrendingUp, RefreshCw} from "lucide-react";
import PropTypes from "prop-types";
import {useEffect, useMemo, useState} from "react";
import {Button} from "@/components/ui/button.jsx";
import {useWatchlist} from "@/hooks/useWatchlist.js";
import {Spinner} from "@/components/ui/spinner.jsx";

StockList.propTypes = {
    onSelectStock: PropTypes.func.isRequired,
    selectedStock: PropTypes.string,
    onMobileBack: PropTypes.func,
};

export function StockList({onSelectStock, selectedStock, onMobileBack}) {
    const [activeSearchTerm, setActiveSearchTerm] = useState("");
    const [searchTerm, setSearchTerm] = useState("");
    const [stocks, setStocks] = useState([]);
    const [activeTab, setActiveTab] = useState("popular");
    const [lastUpdated, setLastUpdated] = useState(new Date());
    const [isRefreshing, setIsRefreshing] = useState(false);
    const [timeAgo, setTimeAgo] = useState("just now");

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
        onMobileBack?.();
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
            setLastUpdated(new Date());
        } catch (error) {
            console.error("Error fetching stocks:", error);
        }
    };

    const handleManualRefresh = async () => {
        setIsRefreshing(true);
        await fetchStocks(searchTerm);
        setTimeout(() => setIsRefreshing(false), 500);
    };

    // Update "time ago" display every 10 seconds
    useEffect(() => {
        const updateTimeAgo = () => {
            const now = new Date();
            const diffInSeconds = Math.floor((now - lastUpdated) / 1000);

            if (diffInSeconds < 10) {
                setTimeAgo("just now");
            } else if (diffInSeconds < 60) {
                setTimeAgo(`${diffInSeconds}s ago`);
            } else if (diffInSeconds < 3600) {
                const minutes = Math.floor(diffInSeconds / 60);
                setTimeAgo(`${minutes}m ago`);
            } else {
                const hours = Math.floor(diffInSeconds / 3600);
                setTimeAgo(`${hours}h ago`);
            }
        };

        updateTimeAgo();
        const interval = setInterval(updateTimeAgo, 10000); // Update every 10 seconds

        return () => clearInterval(interval);
    }, [lastUpdated]);

    // Auto-refresh every 60 seconds
    useEffect(() => {
        const autoRefreshInterval = setInterval(() => {
            fetchStocks(searchTerm);
        }, 60000); // 60 seconds

        return () => clearInterval(autoRefreshInterval);
    }, [searchTerm]);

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
                <div className="flex items-center justify-between">
                    <CardTitle className="text-card-foreground">Market Watch</CardTitle>
                    <div className="flex items-center gap-2">
                        <span className="text-xs text-muted-foreground">
                            Updated {timeAgo}
                        </span>
                        <Button
                            variant="ghost"
                            size="icon"
                            className="h-8 w-8"
                            onClick={handleManualRefresh}
                            disabled={isRefreshing}
                        >
                            <RefreshCw className={`h-4 w-4 ${isRefreshing ? 'animate-spin' : ''}`} />
                        </Button>
                    </div>
                </div>
                <div className="relative mt-4">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"/>
                    <Input
                        placeholder="Type 3+ letters (AAPL, TSLA, MSFT)..."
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
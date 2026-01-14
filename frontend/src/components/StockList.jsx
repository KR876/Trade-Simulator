import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/card";
import {Input} from "@/components/ui/input";
import {Search, Star, TrendingDown, TrendingUp, RefreshCw, Check, Plus, X} from "lucide-react";
import PropTypes from "prop-types";
import {useEffect, useMemo, useState} from "react";
import {Button} from "@/components/ui/button.jsx";
import {useWatchlist} from "@/hooks/useWatchlist.js";
import {Spinner} from "@/components/ui/spinner.jsx";
import StockComparisonModel from "@/components/StockComparisonModel";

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

    const [selectedForCompare, setSelectedForCompare] = useState([]);
    const [showComparison, setShowComparison] = useState(false);

    const MIN_QUERY_LENGTH = 3;

    let watchlist = watchlistData ? watchlistData : [];

    const switchTab = (tab) => {
        setActiveTab(tab);
        onSelectStock("");
        onMobileBack?.();
    }

    const toggleCompareSelection = (identifier) => {
        setSelectedForCompare(prev => {
            if (prev.includes(identifier)) {
                return prev.filter(id => id !== identifier);
            } else {
                if (prev.length >= 5) {
                    return prev;
                }
                return [...prev, identifier];
            }
        });
    };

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
                <div className="mb-4 space-y-2">
                    <div className="p-3 bg-muted rounded-lg flex items-center justify-between">
                        <p className="text-sm text-muted-foreground">
                            Hover over stocks to add them to the comparison or watchlist
                        </p>
                        {selectedForCompare.length > 0 && (
                            <span className="text-xs bg-primary text-primary-foreground px-3 py-1 rounded-full">
                                {selectedForCompare.length} selected
                            </span>
                        )}
                    </div>

                    {selectedForCompare.length > 0 && (
                        <div className="flex flex-wrap gap-2 p-2 bg-primary/5 rounded-lg border border-primary/20">
                            {selectedForCompare.map(identifier => {
                                const stock = displayedStocks.find(s => s.identifier === identifier);
                                const ticker = stock?.ticker || identifier.split(':')[1];
                                return (
                                    <div
                                        key={identifier}
                                        className="flex items-center gap-1 px-2 py-1 bg-primary text-primary-foreground rounded-full text-xs"
                                    >
                                        <span>{ticker}</span>
                                        <button
                                            onClick={() => toggleCompareSelection(identifier)}
                                            className="hover:bg-primary-foreground/20 rounded-full p-0.5"
                                            title="Remove"
                                        >
                                            <X className="h-3 w-3" />
                                        </button>
                                    </div>
                                );
                            })}
                        </div>
                    )}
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
                        const isSelectedForCompare = selectedForCompare.includes(stock.identifier);

                        return (
                            <button
                                key={stock.identifier}
                                onClick={() => onSelectStock(stock.identifier)}
                                className={`group relative w-full rounded-lg border transition-colors hover:bg-muted text-left p-4 ${
                                    selectedStock === stock.identifier ? "bg-muted" : ""
                                } ${
                                    isSelectedForCompare
                                        ? "border-primary ring-2 ring-primary bg-primary/5"
                                        : "border-border bg-background"
                                }`}
                            >

                                <div
                                    onClick={(e) => {
                                        e.stopPropagation();
                                        toggleCompareSelection(stock.identifier);
                                    }}
                                    className={`absolute left-2 top-2 p-1 rounded cursor-pointer transition-all ${
                                        isSelectedForCompare
                                            ? "opacity-100 bg-primary text-primary-foreground"
                                            : "opacity-0 group-hover:opacity-100 hover:bg-secondary"
                                    }`}
                                    title={isSelectedForCompare ? "Remove from comparison" : "Add to comparison"}
                                >
                                    {isSelectedForCompare ? (
                                        <Check className="h-4 w-4" />
                                    ) : (
                                        <Plus className="h-4 w-4" />
                                    )}
                                </div>

                                <div className="flex items-center justify-between pl-6">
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
                {selectedForCompare.length >= 2 && (
                    <div className="fixed bottom-6 left-1/2 -translate-x-1/2 z-40">
                        <Button
                            onClick={() => setShowComparison(true)}
                            size="lg"
                            className="shadow-2xl"
                        >
                            Compare {selectedForCompare.length} Stocks
                        </Button>
                    </div>
                )}
                <StockComparisonModel
                    open={showComparison}
                    onClose={() => setShowComparison(false)}
                    selectedStocks={selectedForCompare}
                    onSelectStock={onSelectStock}
                />
            </CardContent>
        </Card>
    );
}
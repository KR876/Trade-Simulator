import { useState, useEffect } from "react";
import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { TrendingUp, TrendingDown, X, Trophy } from "lucide-react";
import { apiFetch } from "@/lib/api";
import { Spinner } from "@/components/ui/spinner";
import PropTypes from "prop-types";

StockComparisonModel.propTypes = {
    open: PropTypes.bool.isRequired,
    onClose: PropTypes.func.isRequired,
    selectedStocks: PropTypes.arrayOf(PropTypes.string).isRequired,
    onSelectStock: PropTypes.func,
};

export default function StockComparisonModel({ open, onClose, selectedStocks, onSelectStock }) {
    const [comparison, setComparison] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (open && selectedStocks.length >= 2) {
            fetchComparison();
        }
    }, [open, selectedStocks]);

    const fetchComparison = async () => {
        try {
            setLoading(true);
            setError(null);

            const response = await apiFetch("/api/stocks/compare", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    identifiers: selectedStocks,
                }),
            });

            if (!response.ok) {
                throw new Error("Failed to fetch comparison");
            }

            const data = await response.json();
            setComparison(data);
        } catch (err) {
            console.error("Comparison error:", err);
            setError("Failed to load comparison. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    const handleTrade = (identifier) => {
        onSelectStock?.(identifier);
        onClose();
    };

    const handleClose = () => {
        setComparison(null);
        setError(null);
        onClose();
    };

    return (
        <Dialog open={open} onOpenChange={handleClose}>
            <DialogContent className="max-w-6xl max-h-[90vh] overflow-y-auto">
                <DialogHeader>
                    <DialogTitle className="flex items-center justify-between">
                        <span>Compare Stocks</span>
                    </DialogTitle>
                </DialogHeader>

                {loading && (
                    <div className="flex justify-center items-center py-12">
                        <Spinner className="w-12 h-12" />
                    </div>
                )}

                {error && (
                    <div className="text-center py-12">
                        <p className="text-red-500">{error}</p>
                        <Button onClick={fetchComparison} className="mt-4">
                            Retry
                        </Button>
                    </div>
                )}

                {comparison && !loading && (
                    <div className="space-y-6">
                        {/* Winner Summary */}
                        {comparison.winner && (
                            <Card className="p-4 bg-secondary/50">
                                <div className="flex items-center gap-2 mb-2">
                                    <Trophy className="h-5 w-5 text-yellow-500" />
                                    <h3 className="font-semibold">Winners</h3>
                                </div>
                                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                                    {comparison.winner.bestPerformer && (
                                        <div>
                                            <p className="text-muted-foreground">Best Performer</p>
                                            <p className="font-semibold text-chart-2">
                                                {comparison.winner.bestPerformer}
                                            </p>
                                        </div>
                                    )}
                                    {comparison.winner.highestPrice && (
                                        <div>
                                            <p className="text-muted-foreground">Highest Price</p>
                                            <p className="font-semibold">{comparison.winner.highestPrice}</p>
                                        </div>
                                    )}
                                    {comparison.winner.lowestPrice && (
                                        <div>
                                            <p className="text-muted-foreground">Lowest Price</p>
                                            <p className="font-semibold">{comparison.winner.lowestPrice}</p>
                                        </div>
                                    )}
                                    {comparison.winner.userBestInvestment && (
                                        <div>
                                            <p className="text-muted-foreground">Your Best</p>
                                            <p className="font-semibold text-chart-2">
                                                {comparison.winner.userBestInvestment}
                                            </p>
                                        </div>
                                    )}
                                </div>
                            </Card>
                        )}

                        {/* Comparison Table */}
                        <div className="overflow-x-auto">
                            <table className="w-full border-collapse">
                                <thead>
                                <tr className="border-b border-border">
                                    <th className="text-left p-3 font-semibold bg-muted">Metric</th>
                                    {comparison.stocks.map((stock) => (
                                        <th
                                            key={stock.identifier}
                                            className="text-center p-3 font-semibold bg-muted"
                                        >
                                            <div className="flex flex-col items-center gap-1">
                                                <span className="text-lg">{stock.ticker}</span>
                                                <span className="text-xs text-muted-foreground font-normal">
                                                    {stock.name}
                                                </span>
                                            </div>
                                        </th>
                                    ))}
                                </tr>
                                </thead>
                                <tbody>
                                <tr className="border-b border-border">
                                    <td className="p-3 font-medium">Price</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            <span className="text-lg font-bold">
                                                ${stock.currentPrice.toFixed(2)}
                                            </span>
                                        </td>
                                    ))}
                                </tr>

                                {/* 24h Change */}
                                <tr className="border-b border-border bg-muted/30">
                                    <td className="p-3 font-medium">24h Change</td>
                                    {comparison.stocks.map((stock) => {
                                        const isPositive = stock.changePercent >= 0;
                                        return (
                                            <td key={stock.identifier} className="text-center p-3">
                                                <div
                                                    className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-sm font-semibold ${
                                                        isPositive
                                                            ? "bg-chart-2/10 text-chart-2"
                                                            : "bg-chart-1/10 text-chart-1"
                                                    }`}
                                                >
                                                    {isPositive ? (
                                                        <TrendingUp className="h-3 w-3" />
                                                    ) : (
                                                        <TrendingDown className="h-3 w-3" />
                                                    )}
                                                    {isPositive ? "+" : ""}
                                                    {stock.changePercent.toFixed(2)}%
                                                </div>
                                            </td>
                                        );
                                    })}
                                </tr>

                                <tr className="border-b border-border">
                                    <td className="p-3 font-medium">Sector</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.sector || "-"}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b border-border bg-muted/30">
                                    <td className="p-3 font-medium">Country</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.country || "-"}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b-2 border-border">
                                    <td colSpan={comparison.stocks.length + 1} className="p-3">
                                        <h3 className="font-semibold text-sm text-muted-foreground">
                                            YOUR HOLDINGS
                                        </h3>
                                    </td>
                                </tr>

                                <tr className="border-b border-border">
                                    <td className="p-3 font-medium">You Own</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.userOwns ? (
                                                <span className="text-chart-2 font-semibold">✓ Yes</span>
                                            ) : (
                                                <span className="text-muted-foreground">✗ No</span>
                                            )}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b border-border bg-muted/30">
                                    <td className="p-3 font-medium">Your Quantity</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.userOwns ? (
                                                <span className="font-semibold">{stock.userQuantity}</span>
                                            ) : (
                                                <span className="text-muted-foreground">-</span>
                                            )}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b border-border">
                                    <td className="p-3 font-medium">Your Avg Cost</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.userOwns ? (
                                                <span>${stock.userAverageCost.toFixed(2)}</span>
                                            ) : (
                                                <span className="text-muted-foreground">-</span>
                                            )}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b border-border bg-muted/30">
                                    <td className="p-3 font-medium">Current Value</td>
                                    {comparison.stocks.map((stock) => (
                                        <td key={stock.identifier} className="text-center p-3">
                                            {stock.userOwns ? (
                                                <span className="font-semibold">
                                                    ${stock.userCurrentValue.toFixed(2)}
                                                </span>
                                            ) : (
                                                <span className="text-muted-foreground">-</span>
                                            )}
                                        </td>
                                    ))}
                                </tr>

                                <tr className="border-b border-border">
                                    <td className="p-3 font-medium">Your Gain/Loss</td>
                                    {comparison.stocks.map((stock) => {
                                        if (!stock.userOwns) {
                                            return (
                                                <td key={stock.identifier} className="text-center p-3">
                                                    <span className="text-muted-foreground">-</span>
                                                </td>
                                            );
                                        }
                                        const isGain = stock.userGainLoss >= 0;
                                        return (
                                            <td key={stock.identifier} className="text-center p-3">
                                                <div className="flex flex-col items-center gap-1">
                                                    <span
                                                        className={`font-semibold ${
                                                            isGain ? "text-chart-2" : "text-chart-1"
                                                        }`}
                                                    >
                                                      {isGain ? "+" : ""}${stock.userGainLoss.toFixed(2)}
                                                    </span>
                                                    <span
                                                        className={`text-sm ${
                                                            isGain ? "text-chart-2" : "text-chart-1"
                                                        }`}
                                                        >
                                                        ({isGain ? "+" : ""}
                                                        {stock.userGainLossPercent.toFixed(2)}%)
                                                    </span>
                                                </div>
                                            </td>
                                        );
                                    })}
                                </tr>
                                </tbody>
                            </table>
                        </div>

                        {/* Trade Buttons */}
                        <div className="flex flex-wrap gap-3 justify-center pt-4">
                            {comparison.stocks.map((stock) => (
                                <Button
                                    key={stock.identifier}
                                    onClick={() => handleTrade(stock.identifier)}
                                    className="min-w-[120px]"
                                >
                                    Trade {stock.ticker}
                                </Button>
                            ))}
                        </div>
                    </div>
                )}
            </DialogContent>
        </Dialog>
    );
}
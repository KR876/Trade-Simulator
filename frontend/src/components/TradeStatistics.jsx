import React, { useEffect, useState } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { TrendingUp, TrendingDown, Activity, Target } from 'lucide-react';

const TradeStatistics = () => {
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchStatistics();
    }, []);

    const fetchStatistics = async () => {
        try {
            const response = await fetch('/api/transactions/statistics', {
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('jwt')}`
                }
            });
            const data = await response.json();
            setStats(data);
        } catch (error) {
            console.error('Error fetching trade statistics:', error);
        } finally {
            setLoading(false);
        }
    };

    if (loading) {
        return (
            <Card>
                <CardContent className="p-6">
                    <div>Loading statistics...</div>
                </CardContent>
            </Card>
        );
    }

    if (!stats) return null;

    const hasAnyTrades = stats.totalTrades > 0;

    return (
        <Card>
            <CardHeader>
                <CardTitle className="flex items-center gap-2">
                    <Activity className="h-5 w-5" />
                    Trading Statistics
                </CardTitle>
            </CardHeader>
            <CardContent>
                {!hasAnyTrades ? (
                    <p className="text-muted-foreground text-center py-4">
                        No trades yet. Start trading to see your statistics!
                    </p>
                ) : (
                    <div className="space-y-4">
                        <div className="grid grid-cols-3 gap-4">
                            <div className="text-center p-3 bg-muted rounded-lg">
                                <p className="text-2xl font-bold">{stats.totalTrades}</p>
                                <p className="text-sm text-muted-foreground">Total Trades</p>
                            </div>
                            <div className="text-center p-3 bg-green-500/10 rounded-lg">
                                <p className="text-2xl font-bold text-green-600">{stats.buyTrades}</p>
                                <p className="text-sm text-muted-foreground">Buys</p>
                            </div>
                            <div className="text-center p-3 bg-red-500/10 rounded-lg">
                                <p className="text-2xl font-bold text-red-600">{stats.sellTrades}</p>
                                <p className="text-sm text-muted-foreground">Sells</p>
                            </div>
                        </div>

                        {stats.sellTrades > 0 && (
                            <>
                                <div className="border-t pt-4">
                                    <h3 className="font-semibold mb-3 flex items-center gap-2">
                                        <Target className="h-4 w-4" />
                                        Performance
                                    </h3>
                                    <div className="grid grid-cols-2 gap-4">
                                        <div className="flex items-center justify-between p-3 bg-green-500/10 rounded-lg">
                                            <div>
                                                <p className="text-sm text-muted-foreground">Profitable</p>
                                                <p className="text-xl font-bold text-green-600">
                                                    {stats.profitableTrades}
                                                </p>
                                            </div>
                                            <TrendingUp className="h-8 w-8 text-green-600" />
                                        </div>
                                        <div className="flex items-center justify-between p-3 bg-red-500/10 rounded-lg">
                                            <div>
                                                <p className="text-sm text-muted-foreground">Unprofitable</p>
                                                <p className="text-xl font-bold text-red-600">
                                                    {stats.unprofitableTrades}
                                                </p>
                                            </div>
                                            <TrendingDown className="h-8 w-8 text-red-600" />
                                        </div>
                                    </div>
                                </div>

                                <div className="grid grid-cols-2 gap-4">
                                    <div className="p-3 bg-muted rounded-lg">
                                        <p className="text-sm text-muted-foreground">Win Rate</p>
                                        <p className="text-2xl font-bold">{stats.winRate.toFixed(1)}%</p>
                                    </div>
                                    <div className="p-3 bg-muted rounded-lg">
                                        <p className="text-sm text-muted-foreground">Net P/L</p>
                                        <p className={`text-2xl font-bold ${
                                            stats.netProfitLoss >= 0 ? 'text-green-600' : 'text-red-600'
                                        }`}>
                                            {stats.netProfitLoss >= 0 ? '+' : ''}${stats.netProfitLoss.toFixed(2)}
                                        </p>
                                    </div>
                                </div>

                                <div className="grid grid-cols-2 gap-4">
                                    <div className="p-3 bg-muted rounded-lg">
                                        <p className="text-sm text-muted-foreground">Avg Profit</p>
                                        <p className="text-lg font-semibold text-green-600">
                                            ${stats.averageProfit.toFixed(2)}
                                        </p>
                                    </div>
                                    <div className="p-3 bg-muted rounded-lg">
                                        <p className="text-sm text-muted-foreground">Avg Loss</p>
                                        <p className="text-lg font-semibold text-red-600">
                                            ${stats.averageLoss.toFixed(2)}
                                        </p>
                                    </div>
                                </div>
                            </>
                        )}

                        {stats.mostTradedStock && (
                            <div className="border-t pt-4">
                                <p className="text-sm text-muted-foreground mb-1">Most Traded Stock</p>
                                <p className="text-xl font-bold">
                                    {stats.mostTradedStock.replace('yf:', '')}
                                    <span className="text-sm text-muted-foreground ml-2">
                                        ({stats.mostTradedStockCount} trades)
                                    </span>
                                </p>
                            </div>
                        )}

                        <div className="border-t pt-4">
                            <p className="text-sm text-muted-foreground mb-1">Total Volume Traded</p>
                            <p className="text-2xl font-bold">${stats.totalVolumeTraded.toFixed(2)}</p>
                        </div>
                    </div>
                )}
            </CardContent>
        </Card>
    );
};

export default TradeStatistics;
import {usePortfolio} from "@/hooks/usePortfolio.js";
import {Card, CardContent, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import {Table, TableBody, TableCell, TableHead, TableHeader, TableRow} from "@/components/ui/table.jsx";
import {Badge} from "@/components/ui/badge.jsx";
import {Skeleton} from "@/components/ui/skeleton.jsx";
import {Link, useNavigate} from "react-router-dom";
import {Briefcase} from "lucide-react";

export default function Portfolio() {
    const {data, isLoading, error} = usePortfolio();

    let holdings = data?.holdings ?? [];

    const navigate = useNavigate();

    return (
        <div className="container mx-auto px-4 py-8">
            <div className="space-y-6 mb-6">
                <div>
                    <h2 className="text-3xl font-bold text-foreground mb-2">My Portfolio</h2>
                    <p className="text-muted-foreground">View your current holdings and performance.</p>
                </div>
            </div>
            <Card>
                <CardHeader>
                    <CardTitle className="flex items-center gap-2 text-card-foreground">
                        <Briefcase className="h-5 w-5"/>
                        Holdings
                    </CardTitle>
                </CardHeader>
                <CardContent>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead className="text-left py-3 px-4 font-bold text-lg">Symbol</TableHead>
                                <TableHead className="text-left py-3 px-4 font-bold text-lg">Name</TableHead>
                                <TableHead className="text-right py-3 px-4 font-bold text-lg">Shares</TableHead>
                                <TableHead className="text-right py-3 px-4 font-bold text-lg">Avg Price</TableHead>
                                <TableHead className="text-right py-3 px-4 font-bold text-lg">Current Price</TableHead>
                                <TableHead className="text-right py-3 px-4 font-bold text-lg">Market Value</TableHead>
                                <TableHead className="text-right py-3 px-4 font-bold text-lg">Gain/Loss</TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {isLoading && Array(5).fill().map((_, i) => (
                                <TableRow key={i}>
                                    {Array(7).fill().map((_, j) => (
                                        <TableCell key={j}>
                                            <Skeleton className="h-4 w-full"/>
                                        </TableCell>
                                    ))}
                                </TableRow>
                            ))}

                            {error && (
                                <TableRow>
                                    <TableCell colSpan={7} className="py-12 text-center">
                                        <span className="inline-block text-red-500 mb-4 text-xl">{error.message}</span>
                                    </TableCell>
                                </TableRow>
                            )}

                            {data && holdings.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={7} className="py-12 text-center">
                                        <div className="flex flex-col items-center space-y-2">
                                            <span className="text-muted-foreground mb-4 text-xl">You don't have any holdings yet.</span>
                                            <Link
                                                to="/trade"
                                                className="inline-flex items-center gap-2 rounded-lg bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
                                                Make your first trade!
                                            </Link>
                                        </div>
                                    </TableCell>
                                </TableRow>
                            )}

                            {data && holdings.length > 0 && holdings.map((holding) => {
                                const marketValue = holding.quantity * holding.currentPrice;
                                const cost = holding.quantity * holding.averagePurchasePrice;
                                const gainLoss = marketValue - cost;
                                const gainLossPercentage = (gainLoss / cost) * 100;
                                return (
                                    <TableRow key={holding.id}
                                              className="cursor-pointer font-semibold"
                                              onClick={() => navigate(`/Trade?symbol=${holding.stockSymbol}`)}
                                    >
                                        <TableCell className="text-left py-3 px-4 font-semibold text-base">
                                            {holding.stockSymbol}
                                        </TableCell>
                                        <TableCell className="text-left py-3 px-4 font-muted text-base">
                                            {holding.stockName}
                                        </TableCell>
                                        <TableCell className="text-right py-3 px-4 font-semibold text-base">
                                            {holding.quantity}
                                        </TableCell>
                                        <TableCell className="text-right py-3 px-4 font-semibold text-base">
                                            {holding.averagePurchasePrice}
                                        </TableCell>
                                        <TableCell className="text-right py-3 px-4 font-semibold text-base">
                                            {holding.currentPrice}
                                        </TableCell>
                                        <TableCell className="text-right py-3 px-4 font-semibold text-base">
                                            {marketValue.toFixed(2)}
                                        </TableCell>
                                        <TableCell className="text-right py-3 px-4 flex flex-col items-end">
                                                    <span
                                                        className={`py-3 font-semibold text-base ${gainLoss >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                                                        {`${gainLoss.toFixed(2)}`}
                                                    </span>
                                            <Badge variant={gainLoss >= 0 ? "success" : "destructive"}
                                                   className="text-sm">
                                                {`${gainLossPercentage.toFixed(2)}%`}
                                            </Badge>
                                        </TableCell>
                                    </TableRow>
                                )
                            })
                            }
                        </TableBody>
                    </Table>
                </CardContent>
            </Card>
        </div>
    )
}
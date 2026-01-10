import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import { Skeleton } from "@/components/ui/skeleton";

const fetchTransactionHistory = async () => {
    const response = await apiFetch('/api/transactions');
    if (!response.ok) throw new Error('Failed to fetch transaction history');
    return response.json();
};

export default function TransactionHistory() {
    const { data: transactions, isLoading, error } = useQuery({
        queryKey: ['transactionHistory'],
        queryFn: fetchTransactionHistory,
    });

    const skeleton = (n) => {
        const array = [];
        for (let i = 0; i < n; i++) {
            array.push(i);
        }
        return array;
    }

    return (
        <div className="container mx-auto px-4 py-8">
            <div className="space-y-6 mb-6">
                <div>
                    <h2 className="text-3xl font-bold text-foreground mb-2">
                        Transaction History
                    </h2>
                    <p className="text-muted-foreground">
                        View all your past trades
                    </p>
                </div>
            </div>

            <Card>
                <CardHeader>
                    <CardTitle>All Transactions</CardTitle>
                </CardHeader>
                <CardContent>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Date</TableHead>
                                <TableHead>Symbol</TableHead>
                                <TableHead>Type</TableHead>
                                <TableHead className="text-right">Quantity</TableHead>
                                <TableHead className="text-right">Price/Share</TableHead>
                                <TableHead className="text-right">Total</TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {isLoading && skeleton(5).map((i) => (
                                <TableRow key={i}>
                                    {skeleton(6).map((j) => (
                                        <TableCell key={j}>
                                            <Skeleton className="h-4 w-full" />
                                        </TableCell>
                                    ))}
                                </TableRow>
                            ))}

                            {error && (
                                <TableRow>
                                    <TableCell colSpan={6} className="text-center text-red-500">
                                        {error.message}
                                    </TableCell>
                                </TableRow>
                            )}

                            {!transactions?.length && (
                                <TableRow>
                                    <TableCell colSpan={6} className="text-center py-8">
                                        No transactions yet
                                    </TableCell>
                                </TableRow>
                            )}

                            {transactions?.map((transaction) => (
                                <TableRow key={transaction.id}>
                                    <TableCell>
                                        {new Date(transaction.transactionDate).toLocaleString('en-US', {
                                            year: 'numeric',
                                            month: 'short',
                                            day: 'numeric',
                                            hour: '2-digit',
                                            minute: '2-digit'
                                        })}
                                    </TableCell>
                                    <TableCell className="font-semibold">
                                        {transaction.stockSymbol}
                                    </TableCell>
                                    <TableCell>
                                        <Badge
                                            variant={transaction.type === 'BUY' ? 'default' : 'destructive'}
                                        >
                                            {transaction.type}
                                        </Badge>
                                    </TableCell>
                                    <TableCell className="text-right">
                                        {transaction.quantity}
                                    </TableCell>
                                    <TableCell className="text-right">
                                        ${transaction.pricePerShare.toFixed(2)}
                                    </TableCell>
                                    <TableCell className="text-right font-semibold">
                                        ${transaction.totalAmount.toFixed(2)}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </CardContent>
            </Card>
        </div>
    );
}
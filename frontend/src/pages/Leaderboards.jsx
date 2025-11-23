import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table.jsx";
import { Badge } from "@/components/ui/badge.jsx";
import { Skeleton } from "@/components/ui/skeleton.jsx";
import { User } from "lucide-react";
import { useEffect, useState } from "react";
import { Tabs, TabsList, TabsTrigger, TabsContent } from "@/components/ui/tabs";
import { Button } from "@/components/ui/button";

function LeaderboardTab({ type }) {
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [entries, setEntries] = useState([]);

  const fetchEntries = async () => {
    try {
      const response = await fetch(
        `/api/public/leaderboard/${type}?page=${page}`
      );
      const data = await response.json();
      setEntries(data.entries);
      setTotalPages(data.totalPages ?? 1);
    } catch (error) {
      console.error("Error fetching leaderboards:", error);
    }
  };

  useEffect(() => {
    fetchEntries();
  }, [type, page]);

  const nextPage = () => {
    setPage((prev) => Math.min(prev + 1, totalPages));
    window.scrollTo(0, 0);
  };

  const previousPage = () => {
    setPage((prev) => Math.max(prev - 1, 1));
    window.scrollTo(0, 0);
  };

  return (
    <div>
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead className="text-left py-3 px-4 font-bold text-lg">
              Rank
            </TableHead>
            <TableHead className="text-left py-3 px-4 font-bold text-lg">
              Trader
            </TableHead>
            <TableHead className="text-right py-3 px-4 font-bold text-lg">
              Change (%)
            </TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {entries.length === 0 ? (
            <TableRow>
              <TableCell colSpan={3} className="p-4">
                <Skeleton className="h-8 w-full" />
              </TableCell>
            </TableRow>
          ) : (
            entries.map((entry) => (
              <TableRow key={entry.username}>
                <TableCell className="py-3 px-4">
                  <Badge variant="secondary">#{entry.rank}</Badge>
                </TableCell>
                <TableCell className="py-3 px-4 flex gap-4 items-center">
                  <div className="bg-gray-400 rounded-full w-8 h-8 flex items-center justify-center">
                    <User size={16} color="white" />
                  </div>
                  {entry.username}
                </TableCell>
                <TableCell
                  className={`py-3 px-4 text-right font-medium text-lg ${
                    entry.changePercent >= 0 ? "text-green-600" : "text-red-600"
                  }`}
                >
                  {entry.changePercent >= 0 ? "+" : ""}
                  {entry.changePercent.toFixed(2)}%
                </TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
      <div className="flex">
        <div className="flex-1 flex justify-end">
          <Button
            variant="outline"
            onClick={previousPage}
            disabled={page === 1}
          >
            Previous
          </Button>
        </div>
        <div className="text-sm text-muted-foreground mt-2 px-4">
          Page {page} of {totalPages}
        </div>
        <div className="flex-1">
          <Button
            variant="outline"
            onClick={nextPage}
            disabled={page === totalPages}
          >
            Next
          </Button>
        </div>
      </div>
    </div>
  );
}

export default function Leaderboards() {
  return (
    <div className="container mx-auto px-4 py-8">
      <div className="space-y-6 mb-6">
        <div>
          <h2 className="text-3xl font-bold text-foreground mb-2">
            Leaderboards
          </h2>
          <p className="text-muted-foreground">
            See how you stack up against other traders.
          </p>
        </div>
      </div>
      <Tabs defaultValue="change-1d">
        <TabsList>
          <TabsTrigger value="change-1d">1 Day</TabsTrigger>
          <TabsTrigger value="change-7d">7 Days</TabsTrigger>
          <TabsTrigger value="change-30d">30 Days</TabsTrigger>
        </TabsList>
        <TabsContent value="change-1d">
          <LeaderboardTab type="change-1d" />
        </TabsContent>
        <TabsContent value="change-7d">
          <LeaderboardTab type="change-7d" />
        </TabsContent>
        <TabsContent value="change-30d">
          <LeaderboardTab type="change-30d" />
        </TabsContent>
      </Tabs>
    </div>
  );
}

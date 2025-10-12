import { StockList } from "@/components/StockList";
import { TradingPanel } from "@/components/TradingPanel";
import { useState } from "react";

export default function Trade() {
  const [selectedStock, setSelectedStock] = useState(null);
  return (
    <main className="container mx-auto px-4 py-8">
      <div className="space-y-6 mb-6">
        <div>
          <h2 className="text-3xl font-bold text-foreground mb-2">
            Trade Stocks
          </h2>
          <p className="text-muted-foreground">
            Browse available stocks and execute trades.
          </p>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <StockList
            onSelectStock={setSelectedStock}
            selectedStock={selectedStock}
          />
        </div>

        <div className="lg:col-span-1">
          <TradingPanel selectedStock={selectedStock} />
        </div>
      </div>
    </main>
  );
}

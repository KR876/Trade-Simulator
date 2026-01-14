import {StockList} from "@/components/StockList";
import {TradingPanel} from "@/components/TradingPanel";
import {useEffect, useState} from "react";
import {Button} from "@/components/ui/button";
import {ArrowLeft} from "lucide-react";
import {useNavigate, useSearchParams} from "react-router-dom";

export default function Trade() {
    const [searchParams] = useSearchParams();
    const symbolFromUrl = searchParams.get("symbol");

    const navigate = useNavigate();

    const [selectedStock, setSelectedStock] = useState(null);
    const [showMobileDetail, setShowMobileDetail] = useState(false);

    const handleSelectStock = (stock) => {
        setSelectedStock(stock);
        setShowMobileDetail(true);
    };

    const handleBack = () => {
        setShowMobileDetail(false);
        setSelectedStock(null);
    };

    useEffect(() => {
        if (symbolFromUrl) {
            const symbol = "yf:" + symbolFromUrl;
            handleSelectStock(symbol);

            navigate('/Trade', { replace: true });
        }
    }, [symbolFromUrl, navigate]);

    const shouldHideStockList = selectedStock && showMobileDetail;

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
                {/* Stock List - Hidden on mobile ONLY when stock is selected */}
                <div className={`lg:col-span-2 ${shouldHideStockList ? 'hidden lg:block' : 'block'}`}>
                    <StockList
                        onSelectStock={handleSelectStock}
                        selectedStock={selectedStock}
                        onMobileBack={handleBack}
                    />
                </div>

                {/* Trading Panel - Only show on mobile when stock is selected */}
                <div className={`lg:col-span-1 ${!shouldHideStockList ? 'hidden lg:block' : 'block'}`}>
                    {/* Mobile Back Button */}
                    {selectedStock && (
                        <Button
                            variant="ghost"
                            className="mb-4 lg:hidden"
                            onClick={handleBack}
                        >
                            <ArrowLeft className="h-4 w-4 mr-2"/>
                            Back to Stocks
                        </Button>
                    )}
                    <TradingPanel selectedStock={selectedStock}/>
                </div>
            </div>
        </main>
    );
}
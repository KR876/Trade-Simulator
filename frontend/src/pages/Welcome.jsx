import { useState } from 'react';
import { TrendingUp, DollarSign, BarChart3, Award, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom'

function Welcome() {
    const [hoveredFeature, setHoveredFeature] = useState(null);

    const features = [
        {
            icon: <TrendingUp className="w-8 h-8" />,
            title: "Real-Time Market Data",
            description: "Practice trading with live market simulations and real-time price updates"
        },
        {
            icon: <DollarSign className="w-8 h-8" />,
            title: "Virtual Portfolio",
            description: "Start with $100,000 virtual cash and build your investment portfolio"
        },
        {
            icon: <BarChart3 className="w-8 h-8" />,
            title: "Performance Analytics",
            description: "Track your gains, losses, and overall portfolio performance over time"
        },
        {
            icon: <Award className="w-8 h-8" />,
            title: "Risk-Free Learning",
            description: "Learn investing strategies without risking real money"
        }
    ];


    return (
        <div className="min-h-screen bg-black">
            <nav className="bg-zinc-900 border-b border-zinc-800">
                <div className="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
                    <div className="flex items-center space-x-2">
                        <TrendingUp className="w-8 h-8 text-blue-500" />
                        <span className="text-2xl font-bold text-white">Stocksimulator</span>
                    </div>
                    <div className="flex space-x-4">
                        <Link to="/login">
                            <button className="px-6 py-2 text-white font-medium hover:bg-zinc-800 rounded-lg transition duration-200">
                                Log In
                            </button>
                        </Link>
                        <Link to="/signup">
                            <button className="px-6 py-2 bg-blue-600 text-white font-medium rounded-lg hover:bg-blue-700 transition duration-200">
                                Sign Up
                            </button>
                        </Link>
                    </div>
                </div>
            </nav>
            <div className="max-w-7xl mx-auto px-6 py-20">
                <div className="grid md:grid-cols-2 gap-12 items-center">
                    <div className="space-y-8">
                        <div className="inline-block px-4 py-2 bg-zinc-900 rounded-full border border-zinc-800">
                            <span className="text-gray-400 text-sm font-medium">
                                Practice. Learn. Succeed.
                            </span>
                        </div>
                        <h1 className="text-5xl md:text-6xl font-bold text-white leading-tight">
                            Master the Art of
                            <span className="block text-blue-500">
                                Smart Investing
                            </span>
                        </h1>
                        <p className="text-xl text-gray-400 leading-relaxed">
                            Build your investment skills in a risk-free environment. Trade stocks, track your portfolio,
                            and learn market strategies with virtual currency.
                        </p>
                        <div className="flex flex-col sm:flex-row space-y-4 sm:space-y-0 sm:space-x-4">
                            <Link to="/signup">
                                <button className="group px-8 py-4 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-all duration-300 flex items-center justify-center">
                                    Get Started Free
                                    <ChevronRight className="w-5 h-5 ml-2 group-hover:translate-x-1 transition-transform" />
                                </button>
                            </Link>
                            <button className="px-8 py-4 bg-zinc-900 text-white font-semibold rounded-lg border border-zinc-800 hover:bg-zinc-800 transition duration-200">
                                Watch Demo
                            </button>
                        </div>
                        <div className="flex space-x-8 pt-4">
                            <div>
                                <div className="text-3xl font-bold text-white">10K+</div>
                                <div className="text-gray-500 text-base">Active Traders</div>
                            </div>
                            <div>
                                <div className="text-3xl font-bold text-white">$1M+</div>
                                <div className="text-gray-500 text-base">Virtual Trading Volume</div>
                            </div>
                            <div>
                                <div className="text-3xl font-bold text-white">50+</div>
                                <div className="text-gray-500 text-base">Stocks Available</div>
                            </div>
                        </div>
                    </div>

                    <div className="relative">
                        <div className="relative bg-zinc-900 rounded-3xl border border-zinc-800 p-8 shadow-2xl">
                            <div className="space-y-4">
                                <div className="flex justify-between items-center">
                                    <div>
                                        <div className="text-gray-500 text-sm">Portfolio Value</div>
                                        <div className="text-3xl font-bold text-white">$127,450</div>
                                    </div>
                                    <div className="px-3 py-1 bg-green-500 rounded-full border border-green-900">
                                        <span className="text-white-500 font-semibold">+27.45%</span>
                                    </div>
                                </div>
                                <div className="flex items-end space-x-2 h-48">
                                    {[40, 65, 45, 80, 60, 95, 70, 85, 75, 100, 90, 110].map((height, i) => (
                                        <div
                                            key={i}
                                            className="flex-1 bg-gradient-to-t from-blue-600 to-blue-400 rounded-t-lg transition-all duration-500 hover:from-blue-500 hover:to-blue-300"
                                            style={{ height: `${height}%` }}
                                        ></div>
                                    ))}
                                </div>

                                <div className="space-y-2 pt-4">
                                    {[
                                        { symbol: 'AAPL', change: '+2.3%', positive: true },
                                        { symbol: 'GOOGL', change: '+1.8%', positive: true },
                                        { symbol: 'TSLA', change: '-0.5%', positive: false }
                                        /*
                                            This is just mock data, should probably show the stocks
                                            that have the biggest change(either up or down)that day
                                        */
                                    ].map((stock, i) => (
                                        <div key={i} className="flex justify-between items-center p-3 bg-zinc-800 rounded-lg">
                                            <span className="text-white font-medium">{stock.symbol}</span>
                                            <span className={`font-semibold ${stock.positive ? 'text-green-500' : 'text-red-500'}`}>
                                                {stock.change}
                                            </span>
                                        </div>
                                    ))}
                                </div>
                            </div>
                            <div className="absolute -top-4 -right-4 w-24 h-24 bg-blue-600 rounded-full blur-3xl opacity-20 animate-pulse"></div>
                            <div className="absolute -bottom-4 -left-4 w-32 h-32 bg-blue-600 rounded-full blur-3xl opacity-20 animate-pulse" style={{ animationDelay: '1s' }}></div>
                        </div>
                    </div>
                </div>

                <div className="mt-32">
                    <div className="text-center mb-16">
                        <h2 className="text-4xl font-bold text-white mb-4">Why Choose Stocksimulator</h2>
                        <p className="text-xl text-gray-400">Everything you need to become a confident investor</p>
                    </div>

                    <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6">
                        {features.map((feature, index) => (
                            <div
                                key={index}
                                onMouseEnter={() => setHoveredFeature(index)}
                                onMouseLeave={() => setHoveredFeature(null)}
                                className={`p-6 rounded-2xl border transition-all duration-300 cursor-pointer ${
                                    hoveredFeature === index
                                        ? 'bg-zinc-900 border-blue-500 scale-105 shadow-2xl shadow-blue-500/10'
                                        : 'bg-zinc-900 border-zinc-800 hover:border-zinc-700'
                                }`}
                            >
                                <div className={`w-16 h-16 rounded-xl flex items-center justify-center mb-4 transition-colors ${
                                    hoveredFeature === index
                                        ? 'bg-blue-600 text-white'
                                        : 'bg-zinc-800 text-blue-500'
                                }`}>
                                    {feature.icon}
                                </div>
                                <h3 className="text-xl font-bold text-white mb-2">{feature.title}</h3>
                                <p className="text-gray-400">{feature.description}</p>
                            </div>
                        ))}
                    </div>
                </div>
                <div className="mt-32 text-center">
                    <div className="bg-zinc-900 rounded-3xl border border-zinc-800 p-12">
                        <h2 className="text-4xl font-bold text-white mb-4">Ready to Start Your Investment Journey?</h2>
                        <p className="text-xl text-gray-400 mb-8"> Join thousands of users learning to invest with confidence </p>
                        <Link to="/signup">
                            <button className="px-10 py-4 bg-blue-600 text-white font-bold text-lg rounded-lg hover:bg-blue-700 transition-all duration-300">
                                Create Free Account
                            </button>
                        </Link>
                    </div>
                </div>
            </div>
            <footer className="border-t border-zinc-800 mt-20">
                <div className="max-w-7xl mx-auto px-6 py-8 text-center text-gray-500">
                    <p>&copy; 2025 Stocksimulator. Practice trading with virtual currency. Not real financial advice.</p>
                </div>
            </footer>
        </div>
    );
}

export default Welcome;
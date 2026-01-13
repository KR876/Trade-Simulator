import { useState, useEffect } from "react";
import { Link, useLocation } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { useTheme } from "./ThemeProvider.jsx"
import {
    LayoutDashboard,
    TrendingUp,
    Briefcase,
    History,
    Trophy,
    LogOut,
    User,
    Menu,
    X,
    Moon,
    Sun,
} from "lucide-react";
import { apiFetch, logout } from "@/lib/api.js";

export default function Navigation() {
    const location = useLocation();
    const [user, setUser] = useState(null);
    const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
    const { theme, setTheme } = useTheme();

    useEffect(() => {
        async function fetchUserInfo() {
            try {
                const response = await apiFetch("/api/user/me");
                const data = await response.json();
                setUser(data);
            } catch (error) {
                console.error("Error fetching user info:", error);
            }
        }
        fetchUserInfo();
    }, []);

    const navItems = [
        { path: "/Dashboard", label: "Dashboard", icon: LayoutDashboard },
        { path: "/Trade", label: "Trade", icon: TrendingUp },
        { path: "/Portfolio", label: "Portfolio", icon: Briefcase },
        { path: "/transactions", label: "Transactions", icon: History },
        { path: "/Leaderboards", label: "Leaderboards", icon: Trophy },
    ];

    const isActive = (path) => location.pathname === path;

    const toggleTheme = () => {
        setTheme(theme === "light" ? "dark" : "light");
    };

    return (
        <nav className="bg-card border-b border-border sticky top-0 z-50">
            <div className="container mx-auto px-4">
                <div className="flex items-center justify-between h-16">
                    <div className="flex items-center space-x-8">
                        <Link to="/Dashboard" className="flex items-center space-x-2">
                            <TrendingUp className="h-6 w-6 text-primary" />
                            <span className="text-xl font-bold text-foreground">
                                InvestSim
                             </span>
                        </Link>

                        {/* Desktop Navigation */}
                        <div className="hidden lg:flex space-x-1">
                            {navItems.map((item) => {
                                const Icon = item.icon;
                                return (
                                    <Link key={item.path} to={item.path}>
                                        <Button
                                            variant={isActive(item.path) ? "secondary" : "ghost"}
                                            className={`flex items-center space-x-2 ${
                                                isActive(item.path)
                                                    ? "bg-secondary text-secondary-foreground"
                                                    : "text-muted-foreground hover:text-foreground"
                                            }`}
                                        >
                                            <Icon className="h-4 w-4" />
                                            <span>{item.label}</span>
                                        </Button>
                                    </Link>
                                );
                            })}
                        </div>
                    </div>

                    {/* User Info & Logout */}
                    <div className="hidden lg:flex items-center space-x-4">
                        {user && (
                            <div className="flex items-center space-x-4 px-4 py-2 bg-secondary/50 rounded-lg">
                                <div className="flex items-center space-x-2">
                                    <User className="h-4 w-4 text-muted-foreground" />
                                    <span className="text-sm font-medium text-foreground">
                                        {user.username}
                                    </span>
                                </div>
                                <div className="h-4 w-px bg-border" />
                                <div className="text-sm">
                                    <span className="text-muted-foreground">Balance: </span>
                                    <span className="font-semibold text-foreground">
                                        ${user.balance?.toFixed(2) || "0.00"}
                                    </span>
                                </div>
                            </div>
                        )}
                        <Button
                            variant="outline"
                            size="icon"
                            onClick={toggleTheme}
                        >
                            {theme === "light" ? (
                                <Moon className="h-4 w-4" />
                            ) : (
                                <Sun className="h-4 w-4" />
                            )}
                        </Button>
                        <Button
                            variant="outline"
                            size="sm"
                            onClick={logout}
                            className="flex items-center space-x-2"
                        >
                            <LogOut className="h-4 w-4" />
                            <span>Logout</span>
                        </Button>
                    </div>

                    {/* Mobile Menu Button */}
                    <button
                        className="lg:hidden p-2 rounded-lg hover:bg-secondary"
                        onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                    >
                        {mobileMenuOpen ? (
                            <X className="h-6 w-6 text-foreground" />
                        ) : (
                            <Menu className="h-6 w-6 text-foreground" />
                        )}
                    </button>
                </div>

                {/* Mobile Menu */}
                {mobileMenuOpen && (
                    <div className="lg:hidden py-4 border-t border-border">
                        {/* Mobile User Info */}
                        {user && (
                            <div className="px-4 py-3 mb-4 bg-secondary/50 rounded-lg">
                                <div className="flex items-center space-x-2 mb-2">
                                    <User className="h-4 w-4 text-muted-foreground" />
                                    <span className="text-sm font-medium text-foreground">
                                        {user.username}
                                    </span>
                                </div>
                                <div className="flex items-center justify-between">
                                    <div className="text-sm">
                                        <span className="text-muted-foreground">Balance: </span>
                                        <span className="font-semibold text-foreground">
                                            ${user.balance?.toFixed(2) || "0.00"}
                                        </span>
                                    </div>
                                    <Button
                                        variant="ghost"
                                        size="icon"
                                        className="h-8 w-8"
                                        onClick={toggleTheme}
                                    >
                                        {theme === "light" ? (
                                            <Moon className="h-4 w-4" />
                                        ) : (
                                            <Sun className="h-4 w-4" />
                                        )}
                                    </Button>
                                </div>
                            </div>
                        )}

                        {/* Mobile Navigation Items */}
                        <div className="space-y-1">
                            {navItems.map((item) => {
                                const Icon = item.icon;
                                return (
                                    <Link
                                        key={item.path}
                                        to={item.path}
                                        onClick={() => setMobileMenuOpen(false)}
                                    >
                                        <Button
                                            variant={isActive(item.path) ? "secondary" : "ghost"}
                                            className={`w-full justify-start ${
                                                isActive(item.path)
                                                    ? "bg-secondary text-secondary-foreground"
                                                    : "text-muted-foreground hover:text-foreground"
                                            }`}
                                        >
                                            <Icon className="h-4 w-4 mr-2" />
                                            {item.label}
                                        </Button>
                                    </Link>
                                );
                            })}
                        </div>

                        {/* Mobile Logout */}
                        <div className="mt-4 pt-4 border-t border-border">
                            <Button
                                variant="outline"
                                className="w-full justify-start"
                                onClick={logout}
                            >
                                <LogOut className="h-4 w-4 mr-2" />
                                Logout
                            </Button>
                        </div>
                    </div>
                )}
            </div>
        </nav>
    );
}
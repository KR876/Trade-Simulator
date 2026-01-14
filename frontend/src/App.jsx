import Signup from "@/pages/Signup.jsx";
import {Routes, Route, Navigate} from "react-router-dom";
import Login from "@/pages/Login.jsx";
import Welcome from "@/pages/Welcome.jsx";
import Trade from "@/pages/Trade.jsx";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import Portfolio from "@/pages/Portfolio.jsx";
import Dashboard from "@/pages/Dashboard.jsx";
import Leaderboards from "@/pages/Leaderboards.jsx";
import TransactionHistory from "./pages/TransactionHistory.jsx";
import Navigation from "@/components/Navigation.jsx";
import PropTypes from "prop-types";

const queryClient = new QueryClient();

const isAuthenticated = () => {
    return !!localStorage.getItem('jwt');
};

function ProtectedRoute({ children }) {
    if (!isAuthenticated()) {
        return <Navigate to="/login" replace />;
    }
    return (
        <>
            <Navigation />
            {children}
        </>
    );
}

ProtectedRoute.propTypes = {
    children: PropTypes.node.isRequired
};

function PublicRoute({ children }) {
    if (isAuthenticated()) {
        return <Navigate to="/Trade" replace />;
    }
    return children;
}

PublicRoute.propTypes = {
    children: PropTypes.node.isRequired
};

function App() {
    return (
        <QueryClientProvider client={queryClient}>
            <Routes>
                <Route
                    path="/"
                    element={
                        <PublicRoute>
                            <Welcome/>
                        </PublicRoute>
                    }
                />
                <Route
                    path="/login"
                    element={
                        <PublicRoute>
                            <Login/>
                        </PublicRoute>
                    }
                />
                <Route
                    path="/signup"
                    element={
                        <PublicRoute>
                            <Signup/>
                        </PublicRoute>
                    }
                />
                <Route
                    path="/Trade"
                    element={
                        <ProtectedRoute>
                            <Trade/>
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/transactions"
                    element={
                        <ProtectedRoute>
                            <TransactionHistory/>
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/Portfolio"
                    element={
                        <ProtectedRoute>
                            <Portfolio/>
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/Dashboard"
                    element={
                        <ProtectedRoute>
                            <Dashboard/>
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/Leaderboards"
                    element={
                        <ProtectedRoute>
                            <Leaderboards/>
                        </ProtectedRoute>
                    }
                />
            </Routes>
        </QueryClientProvider>
    );
}

export default App;
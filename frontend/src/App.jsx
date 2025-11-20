import Signup from "@/pages/Signup.jsx";
import {Routes, Route} from "react-router-dom";
import Login from "@/pages/Login.jsx";
import Welcome from "@/pages/Welcome.jsx";
import Trade from "@/pages/Trade.jsx";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import Portfolio from "@/pages/Portfolio.jsx";
import Dashboard from "@/pages/Dashboard.jsx";

const queryClient = new QueryClient();

function App() {
    return (
        <QueryClientProvider client={queryClient}>
            <Routes>
                <Route path="/" element={<Welcome/>}/>
                <Route path="/login" element={<Login/>}/>
                <Route path="/signup" element={<Signup/>}/>
                <Route path="/trade" element={<Trade/>}/>
                <Route path="/portfolio" element={<Portfolio/>}/>
                <Route path="/dashboard" element={<Dashboard/>}/>
            </Routes>
        </QueryClientProvider>
    );
}

export default App;
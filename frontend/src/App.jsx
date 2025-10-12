import Signup from "@/pages/Signup.jsx";
import {Routes, Route} from "react-router-dom";
import Login from "@/pages/Login.jsx";
import Welcome from "@/pages/Welcome.jsx";
import Trade from "@/pages/Trade.jsx";

function App() {
    return (
        <Routes>
            <Route path="/" element={<Welcome/>}/>
            <Route path="/login" element={<Login/>}/>
            <Route path="/signup" element={<Signup/>}/>
            <Route path="/trade" element={<Trade/>}/>
        </Routes>
    );
}

export default App;
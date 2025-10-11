import Signup from "@/pages/Signup.jsx";
import {Routes, Route} from "react-router-dom";
import Login from "@/pages/Login.jsx";
import Welcome from "@/pages/Welcome.jsx";

function App() {
    return (
        <Routes>
            <Route path="/" element={<Welcome/>}/>
            <Route path="/login" element={<Login/>}/>
            <Route path="/signup" element={<Signup/>}/>
        </Routes>
    );
}

export default App;
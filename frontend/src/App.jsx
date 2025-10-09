import Signup from "@/pages/Signup.jsx";
import {Routes, Route} from "react-router-dom";
import Login from "@/pages/Login.jsx";

function App() {
    return (
        <Routes>
            <Route path="/" element={<Signup/>}/>
            <Route path="/login" element={<Login/>}/>
        </Routes>
    );
}

export default App;
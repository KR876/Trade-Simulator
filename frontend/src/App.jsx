import Signup from "@/pages/Signup.jsx";
import {Routes, Route} from "react-router-dom";
import Login from "@/pages/Login.jsx";
import Welcome from "@/pages/Welcome.jsx";

function App() {
    return (
        <Routes>
            <Route path="/" element={<Welcome/>}/>
        </Routes>
    );
}

export default App;
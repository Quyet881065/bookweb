import { BrowserRouter, Route, Routes } from "react-router-dom"
import { Home } from "../components/Home"
import { Login } from "../components/Login"

export const AppRoutes = () => {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/home" element={<Home/>}/>
                <Route path="/" element={<Login/>}/>
            </Routes>
        </BrowserRouter>
    )
}
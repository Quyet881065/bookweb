import { useState } from "react"
import { getToken, setToken } from "../service/localStorage";
import "./Login.css"
import { useNavigate } from "react-router-dom";

export const Login = () => {

    const navigate = useNavigate();

    const [username, setUserName] = useState("");
    const [password, setPassWord] = useState("");

    const handleSubmit = (e) => {
        e.preventDefault();
        fetch("http://localhost:8081/identity/auth/login", {
            method: "POST",
            headers: {"Content-Type" : "application/json"},
            body: JSON.stringify({
                username: username,
                password: password
            })
        })
            .then((data) => {
                setToken(data.result?.token)
                navigate("/home")
            })
    }

    return (
        <div className="container">
            <form onSubmit={handleSubmit}>
                <div>
                    <label>User Name</label>
                    <input type="text" onChange={e => setUserName(e.target.value)} />
                </div>
                <div>
                    <label>Pass Word</label>
                    <input type="password" onChange={e => setPassWord(e.target.value)} />
                </div>
                <button type="submit">Login</button>
            </form>
        </div>
    )
}
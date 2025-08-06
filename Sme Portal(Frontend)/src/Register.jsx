import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import "./Register.css";
import bgImage from "./assets/bg-image02.png";

const Register = () => {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const navigate = useNavigate();

  const handleRegister = async (e) => {
    e.preventDefault();

    if (!name || !email || !password) {
      alert("❌ Please fill all fields");
      return;
    }

    try {
      const response = await fetch("http://localhost:8081/api/sme/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password }),
      });

      if (response.ok) {
        alert("✅ Registered successfully! Please login now.");
        navigate("/login");
      } else {
        alert("❌ Registration failed. Try again.");
      }
    } catch (error) {
      console.error(error);
      alert("❌ Error connecting to server.");
    }
  };

  return (
    <div
      className="register-container"
      style={{ backgroundImage: `url(${bgImage})` }}
    >
      <div className="register-box">
        <button className="close-btn" onClick={() => navigate("/")}>
          &times;
        </button>
        <h2 className="register-title">SME Register</h2>
        <form onSubmit={handleRegister}>
          <input
            type="text"
            placeholder="Full Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
          <input
            type="email"
            placeholder="Email Address"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="Create Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button type="submit">📝 Register</button>
        </form>
      </div>
    </div>
  );
};

export default Register;

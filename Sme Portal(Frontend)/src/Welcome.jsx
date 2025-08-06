import React from "react";
import { useNavigate } from "react-router-dom";
import "./Welcome.css";
import bgImage from "./assets/bg-image02.png";

const Welcome = () => {
  const navigate = useNavigate();

  return (
    <div
      className="welcome-wrapper"
      style={{ backgroundImage: `url(${bgImage})` }}
    >
      <div className="welcome-card">
        <h1>Welcome to SME Portal</h1>
        <p>Please choose an option:</p>
        <div className="welcome-buttons">
          <button onClick={() => navigate("/landing")}>🔐 Login</button>
          <button onClick={() => navigate("/landing")}>📝 Register</button>
        </div>
      </div>
    </div>
  );
};

export default Welcome;

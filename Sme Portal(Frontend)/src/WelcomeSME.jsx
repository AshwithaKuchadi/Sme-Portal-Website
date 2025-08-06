import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./WelcomeSME.css";
import bgImage from "./assets/bg-image01.png";

const WelcomeSME = () => {
  const navigate = useNavigate();
  const smeName = localStorage.getItem("smeName");

  useEffect(() => {
    const smeId = localStorage.getItem("smeId");
    if (!smeId) {
      navigate("/");
    }
  }, [navigate]);

  const handleLogout = () => {
    localStorage.clear();
    navigate("/");
  };

  return (
    <div
      className="welcome-container"
      style={{ backgroundImage: `url(${bgImage})` }}
    >
      <div className="welcome-box">
        <h1 className="sme-heading">
          {smeName ? `${smeName}'s SME Portal` : "Welcome to SME Portal"}
        </h1>

        <div className="chained-roadmap">
          <div className="chained-step">
            <button onClick={() => navigate("/schedule-sme")}>
              📅 Schedule SME
            </button>
          </div>
          <div className="chained-step">
            <button onClick={() => navigate("/view-schedule")}>
              👁️ View Schedule
            </button>
          </div>
          <div className="chained-step">
            <button onClick={() => navigate("/check-availability")}>
              🔍 Check Availability
            </button>
          </div>
        </div>
      </div>

      <div className="logout-container">
        <button onClick={handleLogout} className="logout-button">
          🔓 Logout
        </button>
      </div>
    </div>
  );
};

export default WelcomeSME;

import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./WelcomeSME.css"; // Using the same CSS as SME
import bgImage from "./assets/bg-image01.png";

const WelcomeSupervisor = () => {
  const navigate = useNavigate();
  const supervisorName = localStorage.getItem("supervisorName");

  useEffect(() => {
    const supervisorId = localStorage.getItem("supervisorId");
    if (!supervisorId) {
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
          {supervisorName
            ? `${supervisorName}'s Supervisor Portal`
            : "Welcome to Supervisor Portal"}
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
              ✅ Check Availability
            </button>
          </div>

          <div className="chained-step">
            <button onClick={() => navigate("/sme-report")}>
              📊 SME Report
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

export default WelcomeSupervisor;

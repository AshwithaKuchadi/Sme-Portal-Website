import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./WelcomeSME.css"; // Reuse CSS styling
import bgImage from "./assets/bg-image01.png";

const WelcomeLead = () => {
  const navigate = useNavigate();
  const leadName = localStorage.getItem("leadName");

  useEffect(() => {
    const leadId = localStorage.getItem("leadId");
    if (!leadId) {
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
          {leadName ? `${leadName}'s Lead Portal` : "Welcome to Lead Portal"}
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
            <button onClick={() => navigate("/lead-sme-report")}>
              📊SME Report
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

export default WelcomeLead;

import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./SMEAvailability.css";

const SMEAvailability = () => {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    month: "",
    fromDate: "",
    toDate: "",
    fromTime: "",
    toTime: "",
    currentUserSmeId: "", // ✅ Include current SME ID
  });

  const [availableSMEs, setAvailableSMEs] = useState([]);
  const [checked, setChecked] = useState(false);

  // ✅ On mount, load SME ID from localStorage
  useEffect(() => {
    const smeId = localStorage.getItem("smeId");
    if (smeId) {
      setFormData((prev) => ({ ...prev, currentUserSmeId: smeId }));
    }
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prevData) => ({ ...prevData, [name]: value }));
    setChecked(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      const response = await fetch(
        "http://localhost:8081/api/schedules/availability/month",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(formData),
        }
      );

      if (!response.ok) throw new Error("Failed to fetch availability");

      const data = await response.json();
      setAvailableSMEs(data);
    } catch (error) {
      console.error("Error fetching SME availability:", error);
      setAvailableSMEs([]);
    }

    setChecked(true);
  };

  return (
    <div className="availability-container">
      <button
        className="form-close-btn"
        onClick={() => navigate("/welcome")}
        title="Go back"
      >
        ×
      </button>

      <h2 className="title">📅 SME Availability Status</h2>

      <form className="availability-form" onSubmit={handleSubmit}>
        <div className="month-group">
          <label>Select Month</label>
          <input
            type="month"
            name="month"
            value={formData.month}
            onChange={handleChange}
          />
        </div>

        <div className="row">
          <div className="input-group">
            <label>From Date</label>
            <input
              type="date"
              name="fromDate"
              value={formData.fromDate}
              onChange={handleChange}
              required
            />
          </div>
          <div className="input-group">
            <label>To Date</label>
            <input
              type="date"
              name="toDate"
              value={formData.toDate}
              onChange={handleChange}
              required
            />
          </div>
        </div>

        <div className="row">
          <div className="input-group">
            <label>From Time</label>
            <input
              type="time"
              name="fromTime"
              value={formData.fromTime}
              onChange={handleChange}
              required
            />
          </div>
          <div className="input-group">
            <label>To Time</label>
            <input
              type="time"
              name="toTime"
              value={formData.toTime}
              onChange={handleChange}
              required
            />
          </div>
        </div>

        <button type="submit">🔍 Check Availability</button>
      </form>

      {checked && (
        <>
          {availableSMEs.length > 0 ? (
            <table className="sme-table">
              <thead>
                <tr>
                  <th>SME Name</th>
                </tr>
              </thead>
              <tbody>
                {availableSMEs.map((smeName, index) => (
                  <tr key={index}>
                    <td>{smeName}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <p className="no-available">
              ❌ SMEs are not available in the selected date and time.
            </p>
          )}
        </>
      )}
    </div>
  );
};

export default SMEAvailability;

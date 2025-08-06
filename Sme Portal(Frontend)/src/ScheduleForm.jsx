import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "./ScheduleForm.css";

const ScheduleForm = () => {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    smeId: "",
    month: "",
    fromDate: "",
    toDate: "",
    fromTime: "",
    toTime: "",
    activityId: "",
    description: "",
  });

  const [activities, setActivities] = useState([]);
  const [smeName, setSmeName] = useState("");

  const monthNames = [
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
  ];

  useEffect(() => {
    const role = localStorage.getItem("currentRole");

    if (role === "sme") {
      const smeId = localStorage.getItem("smeId");
      const name = localStorage.getItem("smeName");
      if (smeId) setFormData((prev) => ({ ...prev, smeId }));
      if (name) setSmeName(name);
    } else if (role === "supervisor") {
      const supervisorId = localStorage.getItem("supervisorId");
      const name = localStorage.getItem("supervisorName");
      if (supervisorId)
        setFormData((prev) => ({ ...prev, smeId: supervisorId }));
      if (name) setSmeName(name);
    }

    fetch("http://localhost:8081/api/activities")
      .then((res) => res.json())
      .then((data) => setActivities(data))
      .catch((err) => console.error("Failed to fetch activities", err));
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const {
      smeId,
      activityId,
      fromDate,
      toDate,
      fromTime,
      toTime,
      description,
    } = formData;

    if (
      !smeId ||
      !activityId ||
      !fromDate ||
      !toDate ||
      !fromTime ||
      !toTime ||
      !description
    ) {
      alert("❌ Please fill in all required fields.");
      return;
    }

    const payload = { ...formData, activityId: parseInt(activityId) };

    try {
      const res = await fetch("http://localhost:8081/api/schedules", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (res.ok) {
        const message = await res.text();
        alert("✅ " + message);
        setFormData({
          smeId: formData.smeId,
          month: "",
          fromDate: "",
          toDate: "",
          fromTime: "",
          toTime: "",
          activityId: "",
          description: "",
        });
      } else {
        const error = await res.json();
        alert("❌ " + error.message);
      }
    } catch (err) {
      console.error("Submission error:", err);
      alert("❌ Submission failed. Check console.");
    }
  };

  const handleClose = () => {
    const currentRole = localStorage.getItem("currentRole");
    if (currentRole === "supervisor") {
      navigate("/welcome-supervisor");
    } else if (currentRole === "lead") {
      navigate("/welcome-lead");
    } else {
      navigate("/welcome");
    }
  };

  return (
    <div className="form-bg">
      <div className="form-scroll-wrapper">
        <div className="form-container">
          <div className="form-close-wrapper">
            <button className="form-close-btn" onClick={handleClose}>
              ×
            </button>
          </div>

          <h2 className="form-title">Schedule Entry</h2>
          <h3 className="form-subtitle">Scheduling for: {smeName}</h3>

          <form className="schedule-form" onSubmit={handleSubmit}>
            <label>
              Select Month
              <select
                name="month"
                value={formData.month}
                onChange={handleChange}
                required
              >
                <option value="">-- Select Month --</option>
                {monthNames.map((m, idx) => (
                  <option key={idx} value={m}>
                    {m}
                  </option>
                ))}
              </select>
            </label>

            <label>
              From Date
              <input
                type="date"
                name="fromDate"
                value={formData.fromDate}
                onChange={handleChange}
                required
              />
            </label>

            <label>
              To Date
              <input
                type="date"
                name="toDate"
                value={formData.toDate}
                onChange={handleChange}
                required
              />
            </label>

            <label>
              From Time
              <input
                type="time"
                name="fromTime"
                value={formData.fromTime}
                onChange={handleChange}
                required
              />
            </label>

            <label>
              To Time
              <input
                type="time"
                name="toTime"
                value={formData.toTime}
                onChange={handleChange}
                required
              />
            </label>

            <label>
              Select Activity
              <select
                name="activityId"
                value={formData.activityId}
                onChange={handleChange}
                required
              >
                <option value="">-- Select Activity --</option>
                {activities.map((act) => (
                  <option key={act.id} value={act.id}>
                    {act.name}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Description
              <textarea
                name="description"
                value={formData.description}
                onChange={handleChange}
                required
              />
            </label>

            <button type="submit" className="neon-button">
              Submit
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default ScheduleForm;

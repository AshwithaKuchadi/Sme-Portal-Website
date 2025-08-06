import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./ScheduleViewer.css";

const ScheduleViewer = () => {
  const navigate = useNavigate();

  const smeIdInStorage = localStorage.getItem("smeId");
  const supervisorId = localStorage.getItem("supervisorId");
  const leadId = localStorage.getItem("leadId");
  const currentRole = localStorage.getItem("currentRole"); // 'sme' | 'supervisor' | 'lead'

  const [selectedMonth, setSelectedMonth] = useState("");
  const [schedules, setSchedules] = useState([]);
  const [activities, setActivities] = useState([]);
  const [targetSmeId, setTargetSmeId] = useState("");
  const [showModal, setShowModal] = useState(false);
  const [selectedSchedule, setSelectedSchedule] = useState(null);

  // ✅ Auth Guard
  useEffect(() => {
    if (!smeIdInStorage && !supervisorId && !leadId) {
      navigate("/landing");
    }
  }, [navigate, smeIdInStorage, supervisorId, leadId]);

  // ✅ Set target SME ID for fetching schedules
  useEffect(() => {
    if (currentRole === "sme" && smeIdInStorage) {
      setTargetSmeId(smeIdInStorage);
    } else if (currentRole === "supervisor" && supervisorId) {
      setTargetSmeId(supervisorId);
    } else if (currentRole === "lead" && supervisorId) {
      // Leads check supervisor's availability
      setTargetSmeId(supervisorId);
    }
  }, [currentRole, smeIdInStorage, supervisorId]);

  useEffect(() => {
    if (selectedMonth && targetSmeId) {
      fetchSchedules();
    } else {
      setSchedules([]);
    }
  }, [selectedMonth, targetSmeId]);

  const fetchSchedules = async () => {
    try {
      const response = await fetch(
        `http://localhost:8081/api/schedules/${targetSmeId}/${selectedMonth}`
      );
      if (!response.ok) {
        console.error("Failed to fetch schedules. Status:", response.status);
        return;
      }
      const data = await response.json();
      setSchedules(data);
    } catch (error) {
      console.error("Failed to fetch schedules:", error);
    }
  };

  const fetchActivities = async () => {
    try {
      const res = await fetch("http://localhost:8081/api/activities");
      const data = await res.json();
      setActivities(data);
    } catch (err) {
      console.error("Failed to load activities", err);
    }
  };

  const handleEditClick = (schedule) => {
    setSelectedSchedule(schedule);
    setShowModal(true);
    fetchActivities();
  };

  const handleDeleteClick = async (scheduleId) => {
    if (!window.confirm("Are you sure you want to delete this schedule?"))
      return;

    try {
      const response = await fetch(
        `http://localhost:8081/api/schedules/${scheduleId}`,
        {
          method: "DELETE",
        }
      );

      if (response.ok) {
        alert("✅ Schedule deleted successfully!");
        fetchSchedules();
      } else {
        alert("❌ Failed to delete schedule.");
      }
    } catch (err) {
      console.error("Delete error:", err);
    }
  };

  const handleUpdateSubmit = async () => {
    if (!selectedSchedule?.id) {
      alert("Schedule ID is missing");
      return;
    }

    if (!window.confirm("Are you sure you want to update this schedule?"))
      return;

    try {
      const response = await fetch(
        `http://localhost:8081/api/schedules/${selectedSchedule.id}`,
        {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(selectedSchedule),
        }
      );

      if (response.ok) {
        alert("✅ Schedule updated successfully!");
        setShowModal(false);
        fetchSchedules();
      } else {
        alert("❌ Failed to update schedule.");
      }
    } catch (error) {
      console.error("Update error:", error);
    }
  };

  const handleClose = () => {
    if (currentRole === "lead") {
      navigate("/welcome-lead");
    } else if (currentRole === "supervisor") {
      navigate("/welcome-supervisor");
    } else {
      navigate("/welcome");
    }
  };

  return (
    <div className="viewer-wrapper">
      <div className="viewer-container">
        <button
          className="form-close-btn"
          title="Go Back"
          onClick={handleClose}
        >
          ×
        </button>

        <h2 className="viewer-title">📋 Schedule Viewer</h2>

        <div className="filters-row">
          <div className="month-selector">
            <label>Select Month:</label>
            <input
              type="month"
              value={selectedMonth}
              onChange={(e) => setSelectedMonth(e.target.value)}
            />
          </div>
        </div>

        {schedules.length > 0 ? (
          <table className="viewer-table">
            <thead>
              <tr>
                <th>From Date</th>
                <th>To Date</th>
                <th>From Time</th>
                <th>To Time</th>
                <th>Activity</th>
                <th>Description</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {schedules.map((item) => (
                <tr key={item.id}>
                  <td>{item.fromDate}</td>
                  <td>{item.toDate}</td>
                  <td>{item.fromTime}</td>
                  <td>{item.toTime}</td>
                  <td>{item.activityName}</td>
                  <td>{item.description}</td>
                  <td>
                    <div className="action-buttons">
                      <button
                        className="update-btn"
                        onClick={() => handleEditClick(item)}
                      >
                        Update
                      </button>
                      <button
                        className="delete-btn"
                        onClick={() => handleDeleteClick(item.id)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        ) : selectedMonth && targetSmeId ? (
          <p className="no-data">
            ❌ No schedules available for the selected month.
          </p>
        ) : null}

        {showModal && selectedSchedule && (
          <div className="modal">
            <div className="modal-content">
              <form
                className="update-form"
                onSubmit={(e) => {
                  e.preventDefault();
                  handleUpdateSubmit();
                }}
              >
                <h3>✏️ Update Schedule</h3>

                <div className="form-group">
                  <label>From Date:</label>
                  <input
                    type="date"
                    value={selectedSchedule.fromDate}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        fromDate: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="form-group">
                  <label>To Date:</label>
                  <input
                    type="date"
                    value={selectedSchedule.toDate}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        toDate: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="form-group">
                  <label>From Time:</label>
                  <input
                    type="time"
                    value={selectedSchedule.fromTime}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        fromTime: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="form-group">
                  <label>To Time:</label>
                  <input
                    type="time"
                    value={selectedSchedule.toTime}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        toTime: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="form-group">
                  <label>Activity:</label>
                  <select
                    value={selectedSchedule.activityId}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        activityId: e.target.value,
                      })
                    }
                  >
                    <option value="">Select Activity</option>
                    {activities.map((act) => (
                      <option key={act.id} value={act.id}>
                        {act.name}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label>Description:</label>
                  <textarea
                    value={selectedSchedule.description}
                    onChange={(e) =>
                      setSelectedSchedule({
                        ...selectedSchedule,
                        description: e.target.value,
                      })
                    }
                  ></textarea>
                </div>

                <div className="modal-actions">
                  <button type="submit" className="save-btn">
                    Save
                  </button>
                  <button
                    type="button"
                    className="cancel-btn"
                    onClick={() => setShowModal(false)}
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default ScheduleViewer;

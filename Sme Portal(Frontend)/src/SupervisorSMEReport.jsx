// SupervisorSMEReport.jsx
import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import * as XLSX from "xlsx";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import "./SupervisorSMEReport.css";

const SupervisorSMEReport = () => {
  const navigate = useNavigate();
  const [selectedOption, setSelectedOption] = useState("");
  const [smeName, setSmeName] = useState("");
  const [month, setMonth] = useState("");
  const [suggestions, setSuggestions] = useState([]);
  const [filteredSuggestions, setFilteredSuggestions] = useState([]);
  const [reportees, setReportees] = useState([]);
  const [breakdown, setBreakdown] = useState([]);

  const supervisorId = localStorage.getItem("supervisorId");

  const categories = [
    "Calendar Training",
    "Adhoc Training",
    "Blended Training",
    "Content Development",
    "Time Off",
    "Evaluation",
    "Skill Upgrade",
    "Management",
  ];

  useEffect(() => {
    if (supervisorId) {
      fetch(`http://localhost:8081/api/sme/reportees/${supervisorId}`)
        .then((res) => res.json())
        .then((data) => setSuggestions(data))
        .catch((err) => console.error("Error fetching SMEs:", err));
    }
  }, [supervisorId]);

  useEffect(() => {
    if (smeName.trim() === "") {
      setFilteredSuggestions([]);
    } else {
      setFilteredSuggestions(
        suggestions.filter((s) =>
          s.name.toLowerCase().includes(smeName.toLowerCase())
        )
      );
    }
  }, [smeName, suggestions]);

  const fetchSMEBreakdown = useCallback(async () => {
    try {
      const res = await fetch(
        `http://localhost:8081/api/efforts/${supervisorId}/${month}/reportee-summary?smeName=${encodeURIComponent(
          smeName
        )}`
      );
      if (!res.ok) throw new Error("Failed to fetch SME breakdown");
      const data = await res.json();
      setBreakdown(data);
      setReportees([]);
    } catch (err) {
      console.error("Error fetching SME breakdown:", err);
      alert("❌ Failed to fetch SME breakdown");
    }
  }, [supervisorId, month, smeName]);

  const fetchAllReportees = useCallback(async () => {
    try {
      const res = await fetch(
        `http://localhost:8081/api/efforts/${supervisorId}/${month}/structured`
      );
      if (!res.ok) throw new Error("Failed to fetch reportees");
      const data = await res.json();
      setReportees(data);
      setBreakdown([]);
    } catch (err) {
      console.error("Error fetching reportees:", err);
      alert("❌ Failed to fetch reportees");
    }
  }, [supervisorId, month]);

  const handleSubmit = () => {
    if (!month) {
      alert("❌ Please select a month");
      return;
    }
    if (selectedOption === "get-reportee" && !smeName.trim()) {
      alert("❌ Please enter SME name");
      return;
    }
    selectedOption === "get-reportee"
      ? fetchSMEBreakdown()
      : fetchAllReportees();
  };

  const handleSuggestionClick = (name) => {
    setSmeName(name);
    setFilteredSuggestions([]);
  };

  // Excel Export
  const handleExcelDownload = () => {
    const rows = [];
    reportees.forEach((r) => {
      const row = { "SME Name": r["SME Name"] };
      categories.forEach((cat) => {
        row[`${cat} Hours`] = r[`${cat} Hours`] || 0;
        row[`${cat} Count`] = r[`${cat} Count`] || 0;
      });
      rows.push(row);
    });
    const ws = XLSX.utils.json_to_sheet(rows);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, "Report");
    XLSX.writeFile(wb, `SME_Report_${month}.xlsx`);
  };

  // PDF Export
  const handlePDFDownload = () => {
    const doc = new jsPDF();
    const head = [["SME Name", ...categories.map((c) => `${c} (H|C)`)]];
    const body = reportees.map((r) => {
      return [
        r["SME Name"],
        ...categories.map(
          (cat) =>
            `${(r[`${cat} Hours`] || 0).toFixed(1)} | ${r[`${cat} Count`] || 0}`
        ),
      ];
    });
    autoTable(doc, {
      head,
      body,
      styles: { fontSize: 8 },
      theme: "grid",
    });
    doc.save(`SME_Report_${month}.pdf`);
  };

  return (
    <div className="supervisor-sme-report-container">
      <div className="sme-report-box">
        <button
          className="form-close-btn"
          onClick={() => navigate("/welcome-supervisor")}
        >
          ×
        </button>
        <h2 className="sme-report-title">📊 SME Report</h2>

        <div className="report-section">
          <label>Select Month:</label>
          <input
            type="month"
            value={month}
            onChange={(e) => setMonth(e.target.value)}
            required
          />
        </div>

        <div className="report-options">
          <label>
            <input
              type="radio"
              value="get-reportee"
              checked={selectedOption === "get-reportee"}
              onChange={(e) => setSelectedOption(e.target.value)}
            />
            Get Reportee Effort
          </label>
          <label>
            <input
              type="radio"
              value="all-reportees"
              checked={selectedOption === "all-reportees"}
              onChange={(e) => setSelectedOption(e.target.value)}
            />
            All Reportees Effort
          </label>
        </div>

        {selectedOption === "get-reportee" && (
          <div className="report-section">
            <label>Enter SME Name:</label>
            <input
              type="text"
              placeholder="Start typing SME name..."
              value={smeName}
              onChange={(e) => setSmeName(e.target.value)}
            />
            {filteredSuggestions.length > 0 && (
              <ul className="autocomplete-list">
                {filteredSuggestions.map((s) => (
                  <li key={s.id} onClick={() => handleSuggestionClick(s.name)}>
                    {s.name}
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        <button className="neon-button" onClick={handleSubmit}>
          Submit
        </button>

        {breakdown.length > 0 && (
          <div className="report-table-container">
            <h3>{smeName}</h3>
            <table className="report-table">
              <thead>
                <tr>
                  <th>Category</th>
                  <th>Count</th>
                  <th>Hours</th>
                </tr>
              </thead>
              <tbody>
                {breakdown.map((item, index) => (
                  <tr key={index}>
                    <td>{item.category}</td>
                    <td>{item.activityCount}</td>
                    <td>{item.totalHours}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {reportees.length > 0 && (
          <div className="report-table-container">
            <h3>All Reportees - Detailed Effort</h3>
            <div className="download-buttons">
              <button onClick={handleExcelDownload}>Download Excel</button>
              <button onClick={handlePDFDownload}>Download PDF</button>
            </div>
            <table className="report-table">
              <thead>
                <tr>
                  <th rowSpan="2">SME Name</th>
                  {categories.map((cat, idx) => (
                    <th key={idx} colSpan="2">
                      {cat}
                    </th>
                  ))}
                </tr>
                <tr>
                  {categories.map((cat, idx) => (
                    <React.Fragment key={idx}>
                      <th>Hours</th>
                      <th>Count</th>
                    </React.Fragment>
                  ))}
                </tr>
              </thead>
              <tbody>
                {reportees.map((row, i) => (
                  <tr key={i}>
                    <td>{row["SME Name"]}</td>
                    {categories.map((cat, idx) => (
                      <React.Fragment key={idx}>
                        <td>{(row[`${cat} Hours`] || 0).toFixed(1)}</td>
                        <td>{row[`${cat} Count`] || 0}</td>
                      </React.Fragment>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default SupervisorSMEReport;

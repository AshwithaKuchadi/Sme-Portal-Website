import React, { useEffect, useState, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import "./LeadSMEReport.css";
import * as XLSX from "xlsx";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";

const LeadSMEReport = () => {
  const navigate = useNavigate();
  const [month, setMonth] = useState("");
  const [option, setOption] = useState("");
  const [nameInput, setNameInput] = useState("");
  const [nameSuggestions, setNameSuggestions] = useState([]);
  const [filteredSuggestions, setFilteredSuggestions] = useState([]);
  const [report, setReport] = useState([]);
  const [allReport, setAllReport] = useState([]);

  useEffect(() => {
    fetch("http://localhost:8081/api/lead/all-names")
      .then((res) => res.json())
      .then((data) => setNameSuggestions(data))
      .catch((err) => console.error("❌ Failed to fetch names:", err));
  }, []);

  useEffect(() => {
    if (nameInput.trim() === "") {
      setFilteredSuggestions([]);
    } else {
      setFilteredSuggestions(
        nameSuggestions.filter((n) =>
          n.toLowerCase().includes(nameInput.toLowerCase())
        )
      );
    }
  }, [nameInput, nameSuggestions]);

  const fetchSmeEffort = useCallback(async () => {
    try {
      const res = await fetch(
        `http://localhost:8081/api/lead/effort/${nameInput}/${month}`
      );
      if (!res.ok) throw new Error("Fetch failed");
      const data = await res.json();
      setReport(data);
      setAllReport([]);
      setNameInput("");
    } catch (err) {
      alert("❌ Could not fetch effort.");
      console.error(err);
    }
  }, [nameInput, month]);

  const fetchAllEfforts = useCallback(async () => {
    try {
      const res = await fetch(
        `http://localhost:8081/api/lead/effort/all/${month}`
      );
      if (!res.ok) throw new Error("Fetch failed");
      const data = await res.json();
      setAllReport(data);
      setReport([]);
    } catch (err) {
      alert("❌ Could not fetch all effort data.");
      console.error(err);
    }
  }, [month]);

  const handleSubmit = () => {
    if (!month) return alert("❌ Select a month first.");
    if (option === "get-sme-effort" && !nameInput.trim()) {
      return alert("❌ Enter a valid name.");
    }

    if (option === "get-sme-effort") {
      fetchSmeEffort();
    } else {
      fetchAllEfforts();
    }
  };

  const handleExcelDownload = () => {
    const dataToExport = allReport.length ? allReport : report;
    if (dataToExport.length === 0) return alert("❌ No data to export.");
    const ws = XLSX.utils.json_to_sheet(dataToExport);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, "LeadSMEReport");
    XLSX.writeFile(wb, `Lead_SME_Report_${month}.xlsx`);
  };

  const handlePDFDownload = () => {
    const doc = new jsPDF();
    const dataToExport = allReport.length ? allReport : report;
    if (dataToExport.length === 0) return alert("❌ No data to export.");

    const head = [Object.keys(dataToExport[0] || {})];
    const body = dataToExport.map((row) => Object.values(row));

    autoTable(doc, { head, body });
    doc.save(`Lead_SME_Report_${month}.pdf`);
  };

  return (
    <div className="lead-sme-report-container">
      <button
        className="form-close-btn"
        onClick={() => navigate("/welcome-lead")}
      >
        ×
      </button>
      <h2>📈 Lead SME Report</h2>

      <div className="filters-row">
        <label>Select Month:</label>
        <input
          type="month"
          value={month}
          onChange={(e) => setMonth(e.target.value)}
        />
      </div>

      <div className="options-row">
        <label>
          <input
            type="radio"
            value="get-sme-effort"
            checked={option === "get-sme-effort"}
            onChange={(e) => setOption(e.target.value)}
          />
          Get SME Effort
        </label>
        <label>
          <input
            type="radio"
            value="get-all"
            checked={option === "get-all"}
            onChange={(e) => setOption(e.target.value)}
          />
          All SMEs Effort
        </label>
      </div>

      {option === "get-sme-effort" && (
        <div className="autocomplete-section">
          <label>Enter SME or Supervisor Name:</label>
          <input
            type="text"
            value={nameInput}
            onChange={(e) => setNameInput(e.target.value)}
            placeholder="Type name..."
          />
          {filteredSuggestions.length > 0 && (
            <ul className="autocomplete-list">
              {filteredSuggestions.map((name, idx) => (
                <li
                  key={idx}
                  onClick={() => {
                    setNameInput(name);
                    setFilteredSuggestions([]);
                  }}
                >
                  {name}
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      <button className="neon-button" onClick={handleSubmit}>
        Submit
      </button>

      {(report.length > 0 || allReport.length > 0) && (
        <div className="report-table-container">
          <div className="download-buttons">
            <button onClick={handleExcelDownload}>Download Excel</button>
            <button onClick={handlePDFDownload}>Download PDF</button>
          </div>
          <div className="table-scroll-wrapper">
            <table className="report-table">
              <thead>
                <tr>
                  {Object.keys(report[0] || allReport[0] || {}).map(
                    (col, idx) => (
                      <th key={idx}>{col}</th>
                    )
                  )}
                </tr>
              </thead>
              <tbody>
                {(report.length ? report : allReport).map((row, rIdx) => (
                  <tr key={rIdx}>
                    {Object.values(row).map((val, cIdx) => (
                      <td key={cIdx}>{val}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default LeadSMEReport;

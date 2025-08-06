import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "./LandingPage.css";
import { FaEye, FaEyeSlash } from "react-icons/fa";
import bgImage from "./assets/bg-image02.png";

const LandingPage = () => {
  const [role, setRole] = useState("sme");
  const [isLogin, setIsLogin] = useState(true);
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [supervisors, setSupervisors] = useState([]);
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    name: "",
    email: "",
    password: "",
    supervisor: "",
  });

  useEffect(() => {
    if (role === "sme") {
      fetch("http://localhost:8081/api/supervisor/all")
        .then((res) => res.json())
        .then((data) => {
          if (Array.isArray(data)) setSupervisors(data);
          else setSupervisors([]);
        })
        .catch((err) => {
          console.error("Error fetching supervisors:", err);
          setSupervisors([]);
        });
    }
  }, [role]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((f) => ({ ...f, [name]: value }));
  };

  const togglePassword = () => setShowPassword((p) => !p);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (submitting) return;

    if (!formData.email || !formData.password || (!isLogin && !formData.name)) {
      alert("❌ Please fill all required fields");
      return;
    }

    if (role === "sme" && !isLogin && !formData.supervisor) {
      alert("❌ Please select a supervisor");
      return;
    }

    const payload = {
      email: formData.email.trim(),
      password: formData.password,
      ...(isLogin ? {} : { name: formData.name.trim() }),
      ...(role === "sme" && !isLogin
        ? { supervisorId: formData.supervisor }
        : {}),
    };

    const endpoint = isLogin
      ? `http://localhost:8081/api/${role}/login`
      : `http://localhost:8081/api/${role}/register`;

    try {
      setSubmitting(true);
      const response = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        alert("❌ " + (data.message || "Something went wrong"));
        return;
      }

      if (isLogin) {
        localStorage.setItem(`${role}Id`, data.id);
        localStorage.setItem(`${role}Name`, data.name);
        localStorage.setItem(`${role}Email`, data.email);
        localStorage.setItem("currentRole", role);

        if (role === "sme") navigate("/welcome");
        else if (role === "supervisor") navigate("/welcome-supervisor");
        else if (role === "lead") navigate("/welcome-lead"); // Add route in App.js
      } else {
        alert("✅ Registered successfully. Please login now.");
        setIsLogin(true);
        setFormData((f) => ({ ...f, password: "" }));
      }
    } catch (err) {
      console.error("Error:", err);
      alert("❌ Something went wrong. Please try again.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="landing-wrapper"
      style={{ backgroundImage: `url(${bgImage})` }}
    >
      <div className="landing-card">
        <h2>Welcome to the Portal</h2>

        <div className="role-tabs">
          <button
            className={role === "sme" ? "active" : ""}
            onClick={() => setRole("sme")}
            type="button"
            disabled={submitting}
          >
            SME
          </button>
          <button
            className={role === "supervisor" ? "active" : ""}
            onClick={() => setRole("supervisor")}
            type="button"
            disabled={submitting}
          >
            Supervisor
          </button>
          <button
            className={role === "lead" ? "active" : ""}
            onClick={() => setRole("lead")}
            type="button"
            disabled={submitting}
          >
            Lead
          </button>
        </div>

        <h3>
          {isLogin ? "Login" : "Register"} as {role.toUpperCase()}
        </h3>

        <form onSubmit={handleSubmit}>
          {!isLogin && (
            <input
              type="text"
              name="name"
              placeholder="Full Name"
              value={formData.name}
              onChange={handleChange}
              required
              disabled={submitting}
              autoComplete="name"
            />
          )}

          <input
            type="email"
            name="email"
            placeholder="Email"
            value={formData.email}
            onChange={handleChange}
            required
            disabled={submitting}
            autoComplete="email"
          />

          <div className="password-wrapper">
            <input
              type={showPassword ? "text" : "password"}
              name="password"
              placeholder="Password"
              value={formData.password}
              onChange={handleChange}
              required
              disabled={submitting}
              autoComplete={isLogin ? "current-password" : "new-password"}
            />
            <span
              onClick={!submitting ? togglePassword : undefined}
              className="toggle-icon"
              role="button"
              aria-label={showPassword ? "Hide password" : "Show password"}
            >
              {showPassword ? <FaEyeSlash /> : <FaEye />}
            </span>
          </div>

          {role === "sme" && !isLogin && (
            <select
              name="supervisor"
              value={formData.supervisor}
              onChange={handleChange}
              required
              disabled={submitting}
            >
              <option value="">-- Select Supervisor --</option>
              {Array.isArray(supervisors) &&
                supervisors.map((sup) => (
                  <option key={sup.id} value={sup.id}>
                    {sup.name}
                  </option>
                ))}
            </select>
          )}

          <button type="submit" disabled={submitting}>
            {submitting
              ? isLogin
                ? "Logging in..."
                : "Signing up..."
              : isLogin
              ? "Login"
              : "Sign Up"}
          </button>
        </form>

        <p className="toggle-text">
          {isLogin ? "Don't have an account?" : "Already have an account?"}{" "}
          <span
            onClick={() => !submitting && setIsLogin((p) => !p)}
            style={{ cursor: submitting ? "not-allowed" : "pointer" }}
          >
            {isLogin ? "Register" : "Login"}
          </span>
        </p>
      </div>
    </div>
  );
};

export default LandingPage;

import { Routes, Route } from "react-router-dom";

import Welcome from "./Welcome";
import LandingPage from "./LandingPage";

import WelcomeSME from "./WelcomeSME";
import ScheduleForm from "./ScheduleForm";
import ScheduleViewer from "./ScheduleViewer";
import SMEAvailability from "./SMEAvailability";

import WelcomeSupervisor from "./WelcomeSupervisor";

import SupervisorSMEReport from "./SupervisorSMEReport";
import WelcomeLead from "./WelcomeLead";
import LeadSMEReport from "./LeadSMEReport";

function App() {
  return (
    <Routes>
      <Route path="/" element={<Welcome />} />
      <Route path="/landing" element={<LandingPage />} />
      <Route path="/welcome" element={<WelcomeSME />} />
      <Route path="/schedule-sme" element={<ScheduleForm />} />
      <Route path="/view-schedule" element={<ScheduleViewer />} />
      <Route path="/check-availability" element={<SMEAvailability />} />
      <Route path="/welcome-supervisor" element={<WelcomeSupervisor />} />
      <Route path="/welcome-lead" element={<WelcomeLead />} />
      <Route path="/lead-sme-report" element={<LeadSMEReport />} />
      <Route path="/sme-report" element={<SupervisorSMEReport />} />{" "}
    </Routes>
  );
}

export default App;

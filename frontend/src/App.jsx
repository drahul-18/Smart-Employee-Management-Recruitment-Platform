import { useEffect, useMemo, useState } from "react";
import { BrowserRouter, Navigate, Route, Routes, useNavigate } from "react-router-dom";
import axiosClient from "./api/axiosClient";
import { AuthProvider, useAuth } from "./context/AuthContext";
import "./index.css";

const badgeStyle = (tone) => {
  const map = {
    success: { bg: "#ecfdf5", fg: "#065f46", bd: "#a7f3d0" },
    warn: { bg: "#fffbeb", fg: "#92400e", bd: "#fde68a" },
    danger: { bg: "#fef2f2", fg: "#991b1b", bd: "#fecaca" },
    info: { bg: "#eff6ff", fg: "#1e40af", bd: "#bfdbfe" },
    neutral: { bg: "#f1f5f9", fg: "#334155", bd: "#cbd5e1" },
  };
  const c = map[tone] || map.neutral;
  return {
    display: "inline-block",
    padding: "2px 8px",
    borderRadius: 999,
    fontSize: 12,
    fontWeight: 600,
    backgroundColor: c.bg,
    color: c.fg,
    border: `1px solid ${c.bd}`,
  };
};

function LoginView() {
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("admin@quillance-hr.local");
  const [password, setPassword] = useState("Admin@123");
  const [phone, setPhone] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      if (isRegister) {
        await register({ fullName, email, password, phone });
      } else {
        await login(email, password);
      }
      navigate("/dashboard", { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || "Unable to sign in. Check credentials and backend status.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={{ minHeight: "100vh", background: "#f8fafc", display: "flex", alignItems: "center", justifyContent: "center", padding: 16 }}>
      <div style={{ width: "100%", maxWidth: 420, background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 12, padding: 28, boxShadow: "0 1px 3px rgba(15,23,42,0.06)" }}>
        <div style={{ ...badgeStyle("info"), marginBottom: 10 }}>Quillance HR Analytics</div>
        <h2 style={{ margin: "0 0 6px", color: "#0f172a" }}>
          {isRegister ? "Candidate Account" : "Sign In to Workspace"}
        </h2>
        <p style={{ margin: "0 0 20px", fontSize: 14, color: "#475569" }}>
          {isRegister ? "Create a candidate profile to browse roles and track applications." : "Access workforce metrics, HR workflows, and recruitment pipelines."}
        </p>

        {error && (
          <div style={{ background: "#fef2f2", border: "1px solid #fecaca", color: "#991b1b", padding: 10, borderRadius: 8, marginBottom: 14, fontSize: 13 }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: 12 }}>
          {isRegister && (
            <input type="text" placeholder="Full Name" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
          )}
          <input type="email" placeholder="Email Address" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          {isRegister && (
            <input type="text" placeholder="Phone Number" value={phone} onChange={(e) => setPhone(e.target.value)} />
          )}
          <button
            type="submit"
            disabled={submitting}
            style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "10px 14px", marginTop: 4 }}
          >
            {submitting ? "Signing in..." : isRegister ? "Register & Open Portal" : "Sign In"}
          </button>
        </form>

        <button
          type="button"
          onClick={() => {
            setIsRegister(!isRegister);
            setError("");
          }}
          style={{ marginTop: 16, background: "transparent", border: "none", color: "#1d4ed8", padding: 0 }}
        >
          {isRegister ? "Already have an account? Sign in" : "New candidate? Register here"}
        </button>
      </div>
    </div>
  );
}

function HrDashboard() {
  const { auth, logout } = useAuth();
  const navigate = useNavigate();

  const roles = auth?.roles || [];
  const isStaff = roles.includes("ROLE_ADMIN") || roles.includes("ROLE_HR");

  const [tab, setTab] = useState("overview");
  const [deptFilter, setDeptFilter] = useState("");
  const [searchText, setSearchText] = useState("");
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState("");
  const [toast, setToast] = useState("");

  const [summary, setSummary] = useState(null);
  const [departments, setDepartments] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [leaves, setLeaves] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [applications, setApplications] = useState([]);
  const [interviews, setInterviews] = useState([]);

  // Quick creation forms
  const [deptForm, setDeptForm] = useState({ name: "", code: "", description: "" });
  const [empForm, setEmpForm] = useState({ employeeCode: "", fullName: "", email: "", designation: "Software Engineer", departmentId: "" });
  const [jobForm, setJobForm] = useState({ title: "", location: "Bengaluru", departmentId: "", vacancyCount: 1 });
  const [leaveForm, setLeaveForm] = useState({ leaveType: "CASUAL", startDate: "", endDate: "", reason: "" });
  const [taskForm, setTaskForm] = useState({ title: "", assignedToEmployeeId: "", priority: "MEDIUM", dueDate: "" });

  const loadAll = async () => {
    setLoading(true);
    setErrorMsg("");
    try {
      const [deptRes, jobsRes] = await Promise.all([
        axiosClient.get("/departments"),
        axiosClient.get("/jobs"),
      ]);
      const deptList = deptRes.data || [];
      setDepartments(deptList);
      setJobs(jobsRes.data || []);

      if (isStaff) {
        const [sumRes, empRes, leaveRes, taskRes, appRes, intRes] = await Promise.all([
          axiosClient.get("/dashboard/summary"),
          axiosClient.get("/employees?page=0&size=50"),
          axiosClient.get("/leaves"),
          axiosClient.get("/tasks"),
          axiosClient.get("/applications"),
          axiosClient.get("/interviews"),
        ]);
        setSummary(sumRes.data || {});
        setEmployees(empRes.data?.content || []);
        setLeaves(leaveRes.data || []);
        setTasks(taskRes.data || []);
        setApplications(appRes.data || []);
        setInterviews(intRes.data || []);
      } else {
        const [myLeaveRes, myTaskRes, myAppRes, myIntRes] = await Promise.all([
          axiosClient.get("/leaves/me").catch(() => ({ data: [] })),
          axiosClient.get("/tasks/me").catch(() => ({ data: [] })),
          axiosClient.get("/applications/me").catch(() => ({ data: [] })),
          axiosClient.get("/interviews/me").catch(() => ({ data: [] })),
        ]);
        setLeaves(myLeaveRes.data || []);
        setTasks(myTaskRes.data || []);
        setApplications(myAppRes.data || []);
        setInterviews(myIntRes.data || []);
      }
    } catch (err) {
      setErrorMsg(err.response?.data?.message || "Failed to load dashboard data from backend.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!auth) {
      navigate("/login", { replace: true });
      return;
    }
    loadAll();
  }, [auth]);

  const alerts = useMemo(() => {
    const items = [];
    if ((summary?.pendingLeaves || 0) > 0) {
      items.push({ tone: "warn", text: `${summary.pendingLeaves} leave request(s) awaiting review.` });
    }
    if ((summary?.pendingTasks || 0) > 0) {
      items.push({ tone: "info", text: `${summary.pendingTasks} active task(s) currently pending completion.` });
    }
    if ((summary?.openJobs || 0) > 0 && (summary?.totalApplications || 0) === 0) {
      items.push({ tone: "warn", text: `${summary.openJobs} open job opening(s) have 0 applications yet—check job visibility & candidate outreach.` });
    }
    if (items.length === 0) {
      items.push({ tone: "success", text: "All tracked HR and recruitment metrics are within normal baseline thresholds." });
    }
    return items;
  }, [summary]);

  const filteredJobs = useMemo(() => {
    return jobs.filter((j) => {
      const matchesDept = !deptFilter || String(j.department?.id || "") === deptFilter;
      const q = searchText.trim().toLowerCase();
      const matchesSearch = !q || j.title?.toLowerCase().includes(q) || j.location?.toLowerCase().includes(q);
      return matchesDept && matchesSearch;
    });
  }, [jobs, deptFilter, searchText]);

  const filteredEmployees = useMemo(() => {
    return employees.filter((e) => {
      const matchesDept = !deptFilter || String(e.department?.id || "") === deptFilter;
      const q = searchText.trim().toLowerCase();
      const matchesSearch =
        !q ||
        e.fullName?.toLowerCase().includes(q) ||
        e.email?.toLowerCase().includes(q) ||
        e.employeeCode?.toLowerCase().includes(q);
      return matchesDept && matchesSearch;
    });
  }, [employees, deptFilter, searchText]);

  const notify = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(""), 3500);
  };

  const handleCreateDept = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/departments", deptForm);
      setDeptForm({ name: "", code: "", description: "" });
      notify("Department created.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to create department.");
    }
  };

  const handleCreateEmployee = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/employees", {
        ...empForm,
        departmentId: empForm.departmentId ? Number(empForm.departmentId) : departments[0]?.id || null,
      });
      setEmpForm({ employeeCode: "", fullName: "", email: "", designation: "Software Engineer", departmentId: "" });
      notify("Employee added.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to add employee.");
    }
  };

  const handleCreateJob = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/jobs", {
        ...jobForm,
        departmentId: jobForm.departmentId ? Number(jobForm.departmentId) : departments[0]?.id || null,
        employmentType: "FULL_TIME",
        vacancyCount: Number(jobForm.vacancyCount) || 1,
      });
      setJobForm({ title: "", location: "Bengaluru", departmentId: "", vacancyCount: 1 });
      notify("Job opening published.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to publish job.");
    }
  };

  const handleApplyJob = async (jobId) => {
    try {
      await axiosClient.post("/applications", { jobId, coverLetter: "Interested in this opportunity" });
      notify("Application submitted.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Unable to submit application.");
    }
  };

  const handleLeaveDecision = async (id, approve) => {
    try {
      await axiosClient.put(`/leaves/${id}/${approve ? "approve" : "reject"}`, {
        remarks: approve ? "Approved in HR portal" : "Declined in HR portal",
      });
      notify(`Leave ${approve ? "approved" : "rejected"}.`);
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Leave action failed.");
    }
  };

  const handleApplyLeave = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/leaves", leaveForm);
      setLeaveForm({ leaveType: "CASUAL", startDate: "", endDate: "", reason: "" });
      notify("Leave request submitted.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to submit leave request.");
    }
  };

  const handleCreateTask = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post("/tasks", {
        ...taskForm,
        assignedToEmployeeId: Number(taskForm.assignedToEmployeeId),
      });
      setTaskForm({ title: "", assignedToEmployeeId: "", priority: "MEDIUM", dueDate: "" });
      notify("Task assigned.");
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to create task.");
    }
  };

  const handleTaskStatus = async (id, status) => {
    try {
      await axiosClient.put(`/tasks/${id}/status`, { status });
      notify(`Task marked ${status}.`);
      loadAll();
    } catch (err) {
      notify(err.response?.data?.message || "Failed to update task.");
    }
  };

  const downloadCsv = async (path, filename) => {
    try {
      const res = await axiosClient.get(path, { responseType: "blob" });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement("a");
      a.href = url;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(url);
      notify(`Downloaded ${filename}`);
    } catch {
      notify("CSV download failed.");
    }
  };

  const kpiCards = summary
    ? [
        { label: "Total Headcount", value: summary.totalEmployees ?? 0, sub: `${summary.activeEmployees ?? 0} active`, tone: "info" },
        { label: "Departments", value: summary.totalDepartments ?? departments.length, sub: "Active org units", tone: "neutral" },
        { label: "Pending Leaves", value: summary.pendingLeaves ?? 0, sub: `${summary.approvedLeaves ?? 0} approved`, tone: (summary.pendingLeaves || 0) > 0 ? "warn" : "success" },
        { label: "Open Tasks", value: summary.pendingTasks ?? 0, sub: `${summary.completedTasks ?? 0} completed`, tone: "info" },
        { label: "Open Job Roles", value: summary.openJobs ?? 0, sub: `${jobs.length} total postings`, tone: "success" },
        { label: "Applications", value: summary.totalApplications ?? 0, sub: `${summary.shortlistedApplications ?? 0} shortlisted · ${summary.selectedApplications ?? 0} selected`, tone: "info" },
      ]
    : [];

  return (
    <div style={{ minHeight: "100vh", background: "#f8fafc", color: "#0f172a" }}>
      {/* Top Bar */}
      <header style={{ background: "#ffffff", borderBottom: "1px solid #e2e8f0", padding: "14px 24px", display: "flex", flexWrap: "wrap", gap: 12, justifyContent: "space-between", alignItems: "center" }}>
        <div>
          <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
            <h1 style={{ margin: 0, fontSize: 20, color: "#0f172a" }}>Smart HR & Recruitment Platform</h1>
            <span style={badgeStyle("info")}>{roles.join(", ") || "USER"}</span>
          </div>
          <div style={{ fontSize: 13, color: "#475569", marginTop: 2 }}>
            {auth?.fullName} ({auth?.email})
          </div>
        </div>

        <div style={{ display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" }}>
          {isStaff && (
            <>
              <button
                onClick={() => downloadCsv("/reports/employees/csv", "employees.csv")}
                style={{ background: "#ffffff", color: "#0f172a", border: "1px solid #cbd5e1", padding: "8px 12px" }}
              >
                Export Employees CSV
              </button>
              <button
                onClick={() => downloadCsv("/reports/jobs/csv", "jobs.csv")}
                style={{ background: "#ffffff", color: "#0f172a", border: "1px solid #cbd5e1", padding: "8px 12px" }}
              >
                Export Jobs CSV
              </button>
            </>
          )}
          <button
            onClick={() => {
              logout();
              navigate("/login", { replace: true });
            }}
            style={{ background: "#ffffff", color: "#991b1b", border: "1px solid #fecaca", padding: "8px 12px" }}
          >
            Logout
          </button>
        </div>
      </header>

      <main style={{ maxWidth: 1200, margin: "0 auto", padding: 24 }}>
        {/* Navigation Tabs & Filters */}
        <div style={{ display: "flex", flexWrap: "wrap", gap: 8, justifyContent: "space-between", alignItems: "center", marginBottom: 18 }}>
          <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
            {["overview", "employees", "leaves", "tasks", "recruitment"].map((t) => (
              <button
                key={t}
                onClick={() => setTab(t)}
                style={{
                  background: tab === t ? "#1d4ed8" : "#ffffff",
                  color: tab === t ? "#ffffff" : "#334155",
                  border: `1px solid ${tab === t ? "#1d4ed8" : "#cbd5e1"}`,
                  padding: "8px 14px",
                  textTransform: "capitalize",
                }}
              >
                {t}
              </button>
            ))}
          </div>

          <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
            <input
              type="text"
              placeholder="Search title, name, code..."
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              style={{ width: 210 }}
            />
            <select value={deptFilter} onChange={(e) => setDeptFilter(e.target.value)}>
              <option value="">All Departments</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.name} ({d.code})
                </option>
              ))}
            </select>
          </div>
        </div>

        {toast && (
          <div style={{ background: "#ecfdf5", border: "1px solid #a7f3d0", color: "#065f46", padding: "10px 14px", borderRadius: 8, marginBottom: 16, fontSize: 14 }}>
            {toast}
          </div>
        )}

        {errorMsg && (
          <div style={{ background: "#fef2f2", border: "1px solid #fecaca", color: "#991b1b", padding: 14, borderRadius: 8, marginBottom: 16, display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <span>{errorMsg}</span>
            <button onClick={loadAll} style={{ background: "#ffffff", color: "#991b1b", border: "1px solid #fca5a5", padding: "6px 12px" }}>
              Retry
            </button>
          </div>
        )}

        {loading ? (
          <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: 14 }}>
            {[1, 2, 3, 4, 5, 6].map((n) => (
              <div key={n} style={{ height: 92, background: "#e2e8f0", borderRadius: 10 }} />
            ))}
          </div>
        ) : (
          <>
            {/* KPI Summary Cards */}
            {kpiCards.length > 0 && (
              <section style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: 14, marginBottom: 20 }}>
                {kpiCards.map((card) => (
                  <div key={card.label} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16 }}>
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                      <span style={{ fontSize: 13, fontWeight: 600, color: "#475569" }}>{card.label}</span>
                      <span style={badgeStyle(card.tone)}>Live</span>
                    </div>
                    <div style={{ fontSize: 28, fontWeight: 700, color: "#0f172a", margin: "8px 0 4px" }}>{card.value}</div>
                    <div style={{ fontSize: 12, color: "#64748b" }}>{card.sub}</div>
                  </div>
                ))}
              </section>
            )}

            {/* Smart Alerts Strip */}
            <section style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, marginBottom: 22 }}>
              <h3 style={{ margin: "0 0 10px", fontSize: 15, color: "#0f172a" }}>Smart Operational & Hiring Insights</h3>
              <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
                {alerts.map((a, idx) => (
                  <div key={idx} style={{ display: "flex", alignItems: "center", gap: 10, fontSize: 13, color: "#334155" }}>
                    <span style={badgeStyle(a.tone)}>Alert</span>
                    <span>{a.text}</span>
                  </div>
                ))}
              </div>
            </section>

            {/* OVERVIEW TAB */}
            {tab === "overview" && (
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(320px, 1fr))", gap: 16 }}>
                {isStaff && (
                  <form onSubmit={handleCreateDept} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, display: "flex", flexDirection: "column", gap: 10 }}>
                    <h4 style={{ margin: 0, color: "#0f172a" }}>Create Department</h4>
                    <input placeholder="Department Name (e.g., Engineering)" value={deptForm.name} onChange={(e) => setDeptForm({ ...deptForm, name: e.target.value })} required />
                    <input placeholder="Code (e.g., ENG)" value={deptForm.code} onChange={(e) => setDeptForm({ ...deptForm, code: e.target.value })} required />
                    <input placeholder="Description" value={deptForm.description} onChange={(e) => setDeptForm({ ...deptForm, description: e.target.value })} />
                    <button type="submit" style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "9px 12px" }}>
                      Save Department
                    </button>
                  </form>
                )}

                {isStaff && (
                  <form onSubmit={handleCreateJob} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, display: "flex", flexDirection: "column", gap: 10 }}>
                    <h4 style={{ margin: 0, color: "#0f172a" }}>Publish Job Opening</h4>
                    <input placeholder="Role Title (e.g., Java Full Stack Developer)" value={jobForm.title} onChange={(e) => setJobForm({ ...jobForm, title: e.target.value })} required />
                    <input placeholder="Location (e.g., Bengaluru)" value={jobForm.location} onChange={(e) => setJobForm({ ...jobForm, location: e.target.value })} required />
                    <select value={jobForm.departmentId} onChange={(e) => setJobForm({ ...jobForm, departmentId: e.target.value })}>
                      <option value="">Select Department</option>
                      {departments.map((d) => (
                        <option key={d.id} value={d.id}>{d.name}</option>
                      ))}
                    </select>
                    <button type="submit" style={{ background: "#0f766e", color: "#ffffff", border: "none", padding: "9px 12px" }}>
                      Publish Job
                    </button>
                  </form>
                )}
              </div>
            )}

            {/* EMPLOYEES TAB */}
            {tab === "employees" && (
              <div style={{ display: "grid", gap: 16 }}>
                {isStaff && (
                  <form onSubmit={handleCreateEmployee} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: 10 }}>
                    <input placeholder="Code (e.g., EMP002)" value={empForm.employeeCode} onChange={(e) => setEmpForm({ ...empForm, employeeCode: e.target.value })} required />
                    <input placeholder="Full Name" value={empForm.fullName} onChange={(e) => setEmpForm({ ...empForm, fullName: e.target.value })} required />
                    <input type="email" placeholder="Work Email" value={empForm.email} onChange={(e) => setEmpForm({ ...empForm, email: e.target.value })} required />
                    <input placeholder="Designation" value={empForm.designation} onChange={(e) => setEmpForm({ ...empForm, designation: e.target.value })} />
                    <select value={empForm.departmentId} onChange={(e) => setEmpForm({ ...empForm, departmentId: e.target.value })}>
                      <option value="">Department</option>
                      {departments.map((d) => (
                        <option key={d.id} value={d.id}>{d.name}</option>
                      ))}
                    </select>
                    <button type="submit" style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "9px 12px" }}>
                      Add Employee
                    </button>
                  </form>
                )}

                <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, overflowX: "auto" }}>
                  <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
                    <thead>
                      <tr style={{ background: "#f8fafc", borderBottom: "1px solid #e2e8f0", textAlign: "left", color: "#475569" }}>
                        <th style={{ padding: 12 }}>Code</th>
                        <th style={{ padding: 12 }}>Name</th>
                        <th style={{ padding: 12 }}>Email</th>
                        <th style={{ padding: 12 }}>Department</th>
                        <th style={{ padding: 12 }}>Designation</th>
                        <th style={{ padding: 12 }}>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredEmployees.map((emp) => (
                        <tr key={emp.id} style={{ borderBottom: "1px solid #f1f5f9" }}>
                          <td style={{ padding: 12 }}>{emp.employeeCode}</td>
                          <td style={{ padding: 12, fontWeight: 600 }}>{emp.fullName}</td>
                          <td style={{ padding: 12 }}>{emp.email}</td>
                          <td style={{ padding: 12 }}>{emp.department?.name || "—"}</td>
                          <td style={{ padding: 12 }}>{emp.designation || "—"}</td>
                          <td style={{ padding: 12 }}>
                            <span style={badgeStyle(emp.active ? "success" : "neutral")}>{emp.active ? "ACTIVE" : "INACTIVE"}</span>
                          </td>
                        </tr>
                      ))}
                      {filteredEmployees.length === 0 && (
                        <tr>
                          <td colSpan={6} style={{ padding: 20, textAlign: "center", color: "#64748b" }}>
                            No employee records to display.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* LEAVES TAB */}
            {tab === "leaves" && (
              <div style={{ display: "grid", gap: 16 }}>
                <form onSubmit={handleApplyLeave} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(170px, 1fr))", gap: 10 }}>
                  <select value={leaveForm.leaveType} onChange={(e) => setLeaveForm({ ...leaveForm, leaveType: e.target.value })}>
                    <option value="CASUAL">CASUAL</option>
                    <option value="SICK">SICK</option>
                    <option value="EARNED">EARNED</option>
                    <option value="EMERGENCY">EMERGENCY</option>
                  </select>
                  <input type="date" value={leaveForm.startDate} onChange={(e) => setLeaveForm({ ...leaveForm, startDate: e.target.value })} required />
                  <input type="date" value={leaveForm.endDate} onChange={(e) => setLeaveForm({ ...leaveForm, endDate: e.target.value })} required />
                  <input placeholder="Reason" value={leaveForm.reason} onChange={(e) => setLeaveForm({ ...leaveForm, reason: e.target.value })} required />
                  <button type="submit" style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "9px 12px" }}>
                    Apply Leave
                  </button>
                </form>

                <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, overflowX: "auto" }}>
                  <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
                    <thead>
                      <tr style={{ background: "#f8fafc", borderBottom: "1px solid #e2e8f0", textAlign: "left", color: "#475569" }}>
                        <th style={{ padding: 12 }}>Employee</th>
                        <th style={{ padding: 12 }}>Type</th>
                        <th style={{ padding: 12 }}>Dates</th>
                        <th style={{ padding: 12 }}>Reason</th>
                        <th style={{ padding: 12 }}>Status</th>
                        {isStaff && <th style={{ padding: 12 }}>Actions</th>}
                      </tr>
                    </thead>
                    <tbody>
                      {leaves.map((lv) => (
                        <tr key={lv.id} style={{ borderBottom: "1px solid #f1f5f9" }}>
                          <td style={{ padding: 12 }}>{lv.employee?.fullName || "Self"}</td>
                          <td style={{ padding: 12 }}>{lv.leaveType}</td>
                          <td style={{ padding: 12 }}>{lv.startDate} → {lv.endDate}</td>
                          <td style={{ padding: 12 }}>{lv.reason}</td>
                          <td style={{ padding: 12 }}>
                            <span style={badgeStyle(lv.status === "APPROVED" ? "success" : lv.status === "REJECTED" ? "danger" : "warn")}>
                              {lv.status}
                            </span>
                          </td>
                          {isStaff && (
                            <td style={{ padding: 12, display: "flex", gap: 6 }}>
                              <button onClick={() => handleLeaveDecision(lv.id, true)} style={{ background: "#ecfdf5", color: "#065f46", border: "1px solid #a7f3d0", padding: "5px 10px" }}>
                                Approve
                              </button>
                              <button onClick={() => handleLeaveDecision(lv.id, false)} style={{ background: "#fef2f2", color: "#991b1b", border: "1px solid #fecaca", padding: "5px 10px" }}>
                                Reject
                              </button>
                            </td>
                          )}
                        </tr>
                      ))}
                      {leaves.length === 0 && (
                        <tr>
                          <td colSpan={6} style={{ padding: 20, textAlign: "center", color: "#64748b" }}>
                            No leave requests found.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* TASKS TAB */}
            {tab === "tasks" && (
              <div style={{ display: "grid", gap: 16 }}>
                {isStaff && (
                  <form onSubmit={handleCreateTask} style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16, display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(170px, 1fr))", gap: 10 }}>
                    <input placeholder="Task Title" value={taskForm.title} onChange={(e) => setTaskForm({ ...taskForm, title: e.target.value })} required />
                    <select value={taskForm.assignedToEmployeeId} onChange={(e) => setTaskForm({ ...taskForm, assignedToEmployeeId: e.target.value })} required>
                      <option value="">Assign To Employee</option>
                      {employees.map((e) => (
                        <option key={e.id} value={e.id}>{e.fullName} ({e.employeeCode})</option>
                      ))}
                    </select>
                    <select value={taskForm.priority} onChange={(e) => setTaskForm({ ...taskForm, priority: e.target.value })}>
                      <option value="LOW">LOW</option>
                      <option value="MEDIUM">MEDIUM</option>
                      <option value="HIGH">HIGH</option>
                      <option value="URGENT">URGENT</option>
                    </select>
                    <input type="date" value={taskForm.dueDate} onChange={(e) => setTaskForm({ ...taskForm, dueDate: e.target.value })} />
                    <button type="submit" style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "9px 12px" }}>
                      Assign Task
                    </button>
                  </form>
                )}

                <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, overflowX: "auto" }}>
                  <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 14 }}>
                    <thead>
                      <tr style={{ background: "#f8fafc", borderBottom: "1px solid #e2e8f0", textAlign: "left", color: "#475569" }}>
                        <th style={{ padding: 12 }}>Task</th>
                        <th style={{ padding: 12 }}>Assignee</th>
                        <th style={{ padding: 12 }}>Priority</th>
                        <th style={{ padding: 12 }}>Due Date</th>
                        <th style={{ padding: 12 }}>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {tasks.map((tk) => (
                        <tr key={tk.id} style={{ borderBottom: "1px solid #f1f5f9" }}>
                          <td style={{ padding: 12, fontWeight: 600 }}>{tk.title}</td>
                          <td style={{ padding: 12 }}>{tk.assignedTo?.fullName || "—"}</td>
                          <td style={{ padding: 12 }}><span style={badgeStyle("info")}>{tk.priority}</span></td>
                          <td style={{ padding: 12 }}>{tk.dueDate || "—"}</td>
                          <td style={{ padding: 12 }}>
                            <select value={tk.status} onChange={(e) => handleTaskStatus(tk.id, e.target.value)}>
                              <option value="PENDING">PENDING</option>
                              <option value="IN_PROGRESS">IN_PROGRESS</option>
                              <option value="COMPLETED">COMPLETED</option>
                              <option value="OVERDUE">OVERDUE</option>
                            </select>
                          </td>
                        </tr>
                      ))}
                      {tasks.length === 0 && (
                        <tr>
                          <td colSpan={5} style={{ padding: 20, textAlign: "center", color: "#64748b" }}>
                            No tasks available.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {/* RECRUITMENT TAB */}
            {tab === "recruitment" && (
              <div style={{ display: "grid", gap: 18 }}>
                <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16 }}>
                  <h3 style={{ margin: "0 0 12px", fontSize: 16 }}>Open Job Openings ({filteredJobs.length})</h3>
                  <div style={{ display: "grid", gap: 10 }}>
                    {filteredJobs.map((job) => (
                      <div key={job.id} style={{ border: "1px solid #e2e8f0", borderRadius: 8, padding: 12, display: "flex", justifyContent: "space-between", alignItems: "center", gap: 12 }}>
                        <div>
                          <div style={{ fontWeight: 600, color: "#0f172a" }}>{job.title}</div>
                          <div style={{ fontSize: 13, color: "#475569" }}>
                            {job.location} · {job.department?.name || "General"} · <span style={badgeStyle("success")}>{job.status}</span>
                          </div>
                        </div>
                        <button
                          onClick={() => handleApplyJob(job.id)}
                          style={{ background: "#1d4ed8", color: "#ffffff", border: "none", padding: "8px 14px" }}
                        >
                          Apply Now
                        </button>
                      </div>
                    ))}
                    {filteredJobs.length === 0 && (
                      <div style={{ padding: 16, textAlign: "center", color: "#64748b" }}>
                        No matching job openings found.
                      </div>
                    )}
                  </div>
                </div>

                <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: 10, padding: 16 }}>
                  <h3 style={{ margin: "0 0 12px", fontSize: 16 }}>Applications ({applications.length}) & Interviews ({interviews.length})</h3>
                  <div style={{ display: "grid", gap: 8, fontSize: 14 }}>
                    {applications.map((app) => (
                      <div key={app.id} style={{ padding: 10, border: "1px solid #f1f5f9", borderRadius: 8, display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                        <div>
                          <strong>{app.candidate?.fullName || "Candidate"}</strong> → {app.job?.title || "Role"}
                        </div>
                        <span style={badgeStyle("info")}>{app.status}</span>
                      </div>
                    ))}
                    {applications.length === 0 && <div style={{ color: "#64748b" }}>No applications recorded yet.</div>}
                  </div>
                </div>
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginView />} />
          <Route path="/dashboard" element={<HrDashboard />} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { useAuth } from "../context/AuthContext";

export default function DashboardPage() {
  const { auth, logout } = useAuth();
  const navigate = useNavigate();

  const [metrics, setMetrics] = useState(null);
  const [departments, setDepartments] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [applications, setApplications] = useState([]);

  const [deptName, setDeptName] = useState("");
  const [deptCode, setDeptCode] = useState("");
  const [jobTitle, setJobTitle] = useState("");
  const [jobLocation, setJobLocation] = useState("Bengaluru");
  const [banner, setBanner] = useState("");

  const isStaff = auth?.roles?.some((r) => r === "ROLE_ADMIN" || r === "ROLE_HR");

  const loadWorkspace = async () => {
    try {
      const [deptRes, jobsRes] = await Promise.all([
        axiosClient.get("/departments"),
        axiosClient.get("/jobs"),
      ]);
      setDepartments(deptRes.data || []);
      setJobs(jobsRes.data || []);

      if (isStaff) {
        const [sumRes, empRes, appRes] = await Promise.all([
          axiosClient.get("/dashboard/summary"),
          axiosClient.get("/employees?page=0&size=10"),
          axiosClient.get("/applications"),
        ]);
        setMetrics(sumRes.data);
        setEmployees(empRes.data?.content || []);
        setApplications(appRes.data || []);
      } else {
        const myApps = await axiosClient.get("/applications/me");
        setApplications(myApps.data || []);
      }
    } catch (err) {
      setBanner(err.response?.data?.message || "Failed to load workspace data");
    }
  };

  useEffect(() => {
    if (!auth) {
      navigate("/login");
      return;
    }
    loadWorkspace();
  }, [auth]);

  const handleCreateDepartment = async (e) => {
    e.preventDefault();
    setBanner("");
    try {
      await axiosClient.post("/departments", {
        name: deptName,
        code: deptCode,
        description: `${deptName} department`,
      });
      setDeptName("");
      setDeptCode("");
      setBanner("Department created.");
      loadWorkspace();
    } catch (err) {
      setBanner(err.response?.data?.message || "Could not create department");
    }
  };

  const handleCreateJob = async (e) => {
    e.preventDefault();
    setBanner("");
    try {
      await axiosClient.post("/jobs", {
        title: jobTitle,
        departmentId: departments[0]?.id || null,
        location: jobLocation,
        employmentType: "FULL_TIME",
        vacancyCount: 1,
      });
      setJobTitle("");
      setBanner("Job opening published.");
      loadWorkspace();
    } catch (err) {
      setBanner(err.response?.data?.message || "Could not publish job");
    }
  };

  const handleApplyJob = async (jobId) => {
    setBanner("");
    try {
      await axiosClient.post("/applications", {
        jobId,
        coverLetter: "Interested in this role",
      });
      setBanner("Application submitted.");
      loadWorkspace();
    } catch (err) {
      setBanner(err.response?.data?.message || "Could not apply");
    }
  };

  return (
    <div style={{ maxWidth: 1040, margin: "28px auto", fontFamily: "system-ui, sans-serif", padding: "0 16px" }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 20 }}>
        <div>
          <h2 style={{ margin: 0 }}>Smart HR & Recruitment Platform</h2>
          <small style={{ color: "#4b5563" }}>
            {auth?.fullName} ({auth?.email}) — <strong>{auth?.roles?.join(", ")}</strong>
          </small>
        </div>
        <button
          onClick={() => {
            logout();
            navigate("/login");
          }}
          style={{ padding: "8px 14px", borderRadius: 6, border: "1px solid #cbd5e1", cursor: "pointer" }}
        >
          Logout
        </button>
      </div>

      {banner && (
        <div style={{ background: "#eff6ff", border: "1px solid #93c5fd", color: "#1e3a8a", padding: 10, borderRadius: 6, marginBottom: 18 }}>
          {banner}
        </div>
      )}

      {metrics && (
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(170px, 1fr))", gap: 12, marginBottom: 24 }}>
          {Object.entries(metrics).map(([key, val]) => (
            <div key={key} style={{ border: "1px solid #e5e7eb", borderRadius: 8, padding: 12 }}>
              <div style={{ fontSize: 12, color: "#6b7280" }}>{key}</div>
              <div style={{ fontSize: 22, fontWeight: 700, marginTop: 4 }}>{String(val)}</div>
            </div>
          ))}
        </div>
      )}

      {isStaff && (
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(300px, 1fr))", gap: 16, marginBottom: 24 }}>
          <form onSubmit={handleCreateDepartment} style={{ border: "1px solid #e5e7eb", borderRadius: 8, padding: 14, display: "flex", flexDirection: "column", gap: 8 }}>
            <h4 style={{ margin: 0 }}>Create Department</h4>
            <input placeholder="Department Name (e.g. Engineering)" value={deptName} onChange={(e) => setDeptName(e.target.value)} required style={{ padding: 8 }} />
            <input placeholder="Code (e.g. ENG)" value={deptCode} onChange={(e) => setDeptCode(e.target.value)} required style={{ padding: 8 }} />
            <button type="submit" style={{ padding: 8, cursor: "pointer" }}>Add Department</button>
          </form>

          <form onSubmit={handleCreateJob} style={{ border: "1px solid #e5e7eb", borderRadius: 8, padding: 14, display: "flex", flexDirection: "column", gap: 8 }}>
            <h4 style={{ margin: 0 }}>Post Job Opening</h4>
            <input placeholder="Job Title (e.g. Java Developer)" value={jobTitle} onChange={(e) => setJobTitle(e.target.value)} required style={{ padding: 8 }} />
            <input placeholder="Location" value={jobLocation} onChange={(e) => setJobLocation(e.target.value)} required style={{ padding: 8 }} />
            <button type="submit" style={{ padding: 8, cursor: "pointer" }}>Publish Job</button>
          </form>
        </div>
      )}

      <h3>Job Openings ({jobs.length})</h3>
      <div style={{ display: "grid", gap: 10, marginBottom: 24 }}>
        {jobs.map((job) => (
          <div key={job.id} style={{ border: "1px solid #e5e7eb", borderRadius: 8, padding: 12, display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <strong>{job.title}</strong> — {job.location} ({job.status})
              {job.department && <div style={{ fontSize: 12, color: "#6b7280" }}>Dept: {job.department.name}</div>}
            </div>
            <button onClick={() => handleApplyJob(job.id)} style={{ padding: "8px 14px", cursor: "pointer" }}>
              Apply
            </button>
          </div>
        ))}
        {jobs.length === 0 && <p style={{ color: "#6b7280" }}>No job openings posted yet.</p>}
      </div>

      {isStaff && (
        <p style={{ fontSize: 13, color: "#4b5563" }}>
          Departments: {departments.length} | Employees: {employees.length} | Applications: {applications.length}
        </p>
      )}
    </div>
  );
}
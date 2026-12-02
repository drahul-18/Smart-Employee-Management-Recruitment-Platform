import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const { login, register } = useAuth();
  const navigate = useNavigate();

  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("admin@quillance-hr.local");
  const [password, setPassword] = useState("Admin@123");
  const [phone, setPhone] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      if (isRegister) {
        await register({ fullName, email, password, phone });
      } else {
        await login(email, password);
      }
      navigate("/dashboard");
    } catch (err) {
      setError(err.response?.data?.message || "Authentication failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 420, margin: "60px auto", fontFamily: "system-ui, sans-serif", padding: 24, border: "1px solid #d1d5db", borderRadius: 10 }}>
      <h2 style={{ marginTop: 0 }}>{isRegister ? "Candidate Registration" : "Smart HR & Recruitment Login"}</h2>
      {error && (
        <div style={{ color: "#991b1b", background: "#fee2e2", padding: 10, borderRadius: 6, marginBottom: 12 }}>
          {error}
        </div>
      )}
      <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: 12 }}>
        {isRegister && (
          <input
            type="text"
            placeholder="Full Name"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            required
            style={{ padding: 10, borderRadius: 6, border: "1px solid #cbd5e1" }}
          />
        )}
        <input
          type="email"
          placeholder="Email Address"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
          style={{ padding: 10, borderRadius: 6, border: "1px solid #cbd5e1" }}
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
          style={{ padding: 10, borderRadius: 6, border: "1px solid #cbd5e1" }}
        />
        {isRegister && (
          <input
            type="text"
            placeholder="Phone Number"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            style={{ padding: 10, borderRadius: 6, border: "1px solid #cbd5e1" }}
          />
        )}
        <button type="submit" disabled={loading} style={{ padding: 10, borderRadius: 6, border: "none", background: "#1d4ed8", color: "#fff", fontWeight: 600, cursor: "pointer" }}>
          {loading ? "Please wait..." : isRegister ? "Register & Continue" : "Sign In"}
        </button>
      </form>

      <button
        type="button"
        onClick={() => {
          setIsRegister(!isRegister);
          setError("");
        }}
        style={{ marginTop: 14, background: "none", border: "none", color: "#1d4ed8", cursor: "pointer", padding: 0 }}
      >
        {isRegister ? "Already have an account? Sign in" : "New candidate? Create an account"}
      </button>
    </div>
  );
}
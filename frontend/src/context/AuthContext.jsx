import { createContext, useContext, useState } from "react";
import axiosClient from "../api/axiosClient";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    const saved = localStorage.getItem("hr_auth");
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (email, password) => {
    const { data } = await axiosClient.post("/auth/login", { email, password });
    localStorage.setItem("hr_token", data.token);
    localStorage.setItem("hr_auth", JSON.stringify(data));
    setAuth(data);
    return data;
  };

  const register = async (payload) => {
    const { data } = await axiosClient.post("/auth/register", payload);
    localStorage.setItem("hr_token", data.token);
    localStorage.setItem("hr_auth", JSON.stringify(data));
    setAuth(data);
    return data;
  };

  const logout = () => {
    localStorage.removeItem("hr_token");
    localStorage.removeItem("hr_auth");
    setAuth(null);
  };

  return (
    <AuthContext.Provider value={{ auth, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
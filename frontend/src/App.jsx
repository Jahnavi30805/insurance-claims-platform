import { useState } from "react";
import axios from "axios";

function App() {
  const [isSignup, setIsSignup] = useState(false);

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("POLICYHOLDER");

  const [message, setMessage] = useState("");

  const handleLogin = async () => {
    try {
      const response = await axios.post(
        "http://localhost:8080/api/auth/login",
        {
          email: email,
          password: password
        }
      );

      localStorage.setItem("token", response.data);

      setMessage("Login successful!");
    } catch (error) {
      console.error(error);

      if (error.response) {
        setMessage(
          "Login failed: " +
          error.response.status +
          " " +
          error.response.statusText
        );
      } else {
        setMessage("Login failed: Cannot connect to server");
      }
    }
  };

  const handleSignup = async () => {
    try {
      await axios.post(
        "http://localhost:8080/api/auth/register",
        {
          name: name,
          email: email,
          password: password,
          role: role
        }
      );

      setMessage("Registration successful! You can now login.");

      setIsSignup(false);
      setName("");
      setEmail("");
      setPassword("");
    } catch (error) {
      console.error(error);

      if (error.response) {
        setMessage(
          "Registration failed: " +
          error.response.status +
          " " +
          error.response.statusText
        );
      } else {
        setMessage("Registration failed: Cannot connect to server");
      }
    }
  };

  return (
    <div>
      <h1>Insurance Claims Platform</h1>

      {isSignup ? (
        <>
          <h2>Sign Up</h2>

          <input
            type="text"
            placeholder="Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />

          <br />
          <br />

          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          <br />
          <br />

          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />

          <br />
          <br />

          <select
            value={role}
            onChange={(e) => setRole(e.target.value)}
          >
            <option value="POLICYHOLDER">Policyholder</option>
            <option value="ADJUSTER">Adjuster</option>
            <option value="ADMIN">Admin</option>
          </select>

          <br />
          <br />

          <button onClick={handleSignup}>
            Sign Up
          </button>

          <p>
            Already have an account?{" "}
            <button onClick={() => {
              setIsSignup(false);
              setMessage("");
            }}>
              Login
            </button>
          </p>
        </>
      ) : (
        <>
          <h2>Login</h2>

          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          <br />
          <br />

          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />

          <br />
          <br />

          <button onClick={handleLogin}>
            Login
          </button>

          <p>
            Don't have an account?{" "}
            <button onClick={() => {
              setIsSignup(true);
              setMessage("");
            }}>
              Sign Up
            </button>
          </p>
        </>
      )}

      <p>{message}</p>
    </div>
  );
}

export default App;
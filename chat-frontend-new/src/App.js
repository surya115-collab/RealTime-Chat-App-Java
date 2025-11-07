// import logo from './logo.svg';
// import './App.css';

// function App() {
//   return (
//     <div className="App">
//       <header className="App-header">
//         <img src={logo} className="App-logo" alt="logo" />
//         <p>
//           Edit <code>src/App.js</code> and save to reload.
//         </p>
//         <a
//           className="App-link"
//           href="https://reactjs.org"
//           target="_blank"
//           rel="noopener noreferrer"
//         >
//           Learn React
//         </a>
//       </header>
//     </div>
//   );
// }

// export default App;

import React, { useState } from 'react';
import ChatFrontend from './ChatFrontend';

function App() {
  const [username, setUsername] = useState('');
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (username.trim()) {
      setSubmitted(true);
    }
  };

  if (!submitted) {
    return (
      <div style={{ padding: 20 }}>
        <h2>Welcome to Surya's Chat App</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Enter your username:
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              style={{ marginLeft: 10, padding: 5 }}
            />
          </label>
          <button type="submit" style={{ marginLeft: 10 }}>Join Chat</button>
        </form>
      </div>
    );
  }

  return <ChatFrontend username={username} />;
}

export default App;




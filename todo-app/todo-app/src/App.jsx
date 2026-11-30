import { useState, useRef } from "react";

export default function App() {
  const [tasks, setTasks] = useState([]);
  const [search, setSearch] = useState("");
  const inputRef = useRef(null);

  const total = tasks.length;
  const completed = tasks.filter((t) => t.done).length;
  const pending = total - completed;

  const addTask = () => {
    const text = inputRef.current.value.trim();
    if (!text) return;
    setTasks([...tasks, { id: Date.now(), text, done: false }]);
    inputRef.current.value = "";
    inputRef.current.focus();
  };

  const toggleTask = (id) => {
    setTasks(tasks.map((t) => (t.id === id ? { ...t, done: !t.done } : t)));
  };

  const deleteTask = (id) => {
    setTasks(tasks.filter((t) => t.id !== id));
  };

  const clearAll = () => setTasks([]);

  const visibleTasks = tasks.filter((t) =>
    t.text.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div style={{ padding: 12 }}>
      <h1>To Do App</h1>
      <h3>Total Task :{total}</h3>
      <h3>Total Completed Task: {completed}</h3>
      <h3>Total Pending Task: {pending}</h3>

      <hr />

      <input
        type="text"
        placeholder="enter a search"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
      />
      <br />
      <input
        type="text"
        ref={inputRef}
        onKeyDown={(e) => e.key === "Enter" && addTask()}
      />
      <button onClick={addTask}>Add</button>
      <button onClick={clearAll}>Clear All</button>

      <hr />

      <ul style={{ listStyle: "none", padding: 0 }}>
        {visibleTasks.map((t) => (
          <li key={t.id} style={{ marginBottom: 6 }}>
            <input
              type="checkbox"
              checked={t.done}
              onChange={() => toggleTask(t.id)}
            />{" "}
            <span style={{ textDecoration: t.done ? "line-through" : "none" }}>
              {t.text}
            </span>{" "}
            <button onClick={() => deleteTask(t.id)}>Delete</button>
          </li>
        ))}
      </ul>
    </div>
  );
}

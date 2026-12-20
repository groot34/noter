# 📝 noter

**noter** is a sleek, terminal-based note-taking application written in Java with [Lanterna](https://lanterna.migcomponents.com/). It offers a distraction-free environment for managing your thoughts, ideas, and tasks directly from your terminal.

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Java](https://img.shields.io/badge/Java-17+-orange.svg)
![Lanterna](https://img.shields.io/badge/Lanterna-3.1-blue.svg)

## ✨ Features

- **Terminal-Based UI**: Keyboard-centric interface powered by Lanterna.
- **Optional REST API**: Run with `--api` to expose the same notes over HTTP (Spring Boot).
- **Markdown Notes**: Write and view notes stored as plain `.md` files.
- **File Management**: Create, list, open, edit, and delete notes seamlessly.
- **Auto-Persisted**: Notes are automatically saved to the `notes/` folder inside the project.
- **Mouse Support**: Buttons are clickable; keyboard shortcuts mirror the original design.

## 🚀 Installation

### Prerequisites

- **Java 17 or higher** (JDK)
- **Maven 3.6+**

### Build from Source

1. Clone the repository:
   ```bash
   git clone https://github.com/groot34/noter.git
   cd noter
   ```

2. Build the application:
   ```bash
   mvn package
   ```
   *Alternatively, using Make:*
   ```bash
   make build
   ```

3. Run the app:
   ```bash
   java -jar target/noter-1.0.0.jar
   ```

   **REST API mode** (Spring Boot, same `notes/` vault):
   ```bash
   java -jar target/noter-1.0.0.jar --api
   ```
   Then `http://localhost:8080/api/notes` — endpoints:
   - `GET /api/notes` — list notes
   - `POST /api/notes` — create (`{"name": "my-note"}`)
   - `GET /api/notes/{name}/content` — read
   - `PUT /api/notes/{name}` — save (`{"content": "..."}`)
   - `DELETE /api/notes/{name}` — delete

## 📖 Usage

Once the application is running, use the following keybindings to navigate and control the interface:

| Keybinding | Action |
| :--- | :--- |
| **Ctrl + N** | Create a **New** note |
| **Ctrl + L** | **List** all existing notes |
| **Ctrl + S** | **Save** the current note |
| **Ctrl + D** | **Delete** selected note (in List View) |
| **Enter** | **Open** selected note / **Create** note (in New View) |
| **Esc** | **Back** / Cancel input |
| **Y / N** | Confirm / cancel delete |
| **Ctrl + C** / **Q** | **Quit** the application |

## 🛠️ Configuration

`noter` stores all your notes as `.md` files in the `notes/` folder inside the project directory:

- **Vault Location**: `notes/` (inside the project folder)

You can manually back up or sync this folder to keep your notes safe.

## 🏗️ Tech Stack

- **Language**: [Java 17+](https://java.com/)
- **TUI Framework**: [Lanterna](https://lanterna.migcomponents.com/)
- **REST API**: [Spring Boot 3.3](https://spring.io/projects/spring-boot) (optional `--api` mode, embedded Tomcat)
- **Build Tool**: [Maven](https://maven.apache.org/) (Spring Boot repackage for fat jar)

## 🤝 Contributing

Contributions are welcome! Feel free to submit a Pull Request.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

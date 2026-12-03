# Real Estate Management System

A lightweight, full-stack Real Estate Management System built with **core Java** and a **single-file HTML/CSS/JS frontend**—requiring zero external libraries, frameworks, or database installations.

---

## Features

- **Property Listings**
  - Add new properties (title, type, location, price, area in sq. ft.)
  - View all listed properties
  - Update property status (`Available`, `Sold`, `Rented`)
  - Delete properties
- **Buyer Management**
  - Register buyers with contact details, budget, and preferred location
  - View all registered buyers
- **Viewing Appointments**
  - Schedule property viewings by linking available properties with registered buyers
  - Track appointment dates, times, and notes
  - Update appointment status (`Scheduled`, `Completed`, `Cancelled`)
- **Automatic Data Persistence**
  - All records are automatically saved to a local `real_estate_data.ser` file between server restarts

---

## Tech Stack

- **Backend:** Java (built-in `com.sun.net.httpserver.HttpServer`)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **Storage:** Local Java Serialization (`real_estate_data.ser`)

---

## Project Structure

```text
Real-estate-management-system-/
├── RealEstateServer.java   # Java HTTP server, API endpoints, and data persistence
├── index.html              # Web dashboard UI
├── .gitignore              # Ignores compiled .class and local .ser files
└── README.md               # Project documentation

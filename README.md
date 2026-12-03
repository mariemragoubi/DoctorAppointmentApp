
# DoctorAppointmentApp 🩺

An Android application designed to simplify the process of booking medical appointments.

## 📱 Project Overview

DoctorAppointmentApp is a mobile application that allows users to access doctor information and manage their medical appointments through an Android interface.

The project combines an Android mobile application with a PHP backend connected to a MySQL database.

## ✨ Features

- User registration.
- User login.
- Browse available doctors.
- Book medical appointments.
- View personal reservations.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| PHP | Backend development |
| MySQL | Database management |
| XAMPP | Local server environment |
| Android Studio | Android development |
| Visual Studio Code | Backend development |
| Git & GitHub | Version control |

## 🏗️ Project Structure

```text
DoctorAppointmentApp/
│
├── Android/
│   └── projet/
│       ├── app/
│       ├── gradle/
│       └── build.gradle.kts
│
├── Backend/
│   └── reservation_api/
│       ├── db.php
│       ├── login.php
│       ├── register.php
│       ├── reserve.php
│       └── my_reservations.php
│
└── .gitignore
```

## ⚙️ Installation & Setup

### 1. Backend Setup

- Install XAMPP.
- Start Apache and MySQL.
- Copy the `reservation_api` folder into the XAMPP `htdocs` directory.
- Configure the database connection in `db.php`.
- Make sure the Android application uses the correct API address.

### 2. Android Setup

- Open Android Studio.
- Open the `Android/projet` folder.
- Configure the Android emulator or connect an Android device.
- Run the application.

## 🔗 Repository

GitHub: https://github.com/mariemragoubi/DoctorAppointmentApp

## 👩‍💻 Developer

**Mariem Ragoubi**

Third-year Telecommunications Student  
ISITCOM – Hammam Sousse, Tunisia

---

*Academic Project – Android Application Development*

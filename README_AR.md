FitTrack Full Stack - Spring Boot + MySQL

This version of the project is organized exactly as requested: each file type is placed inside its own dedicated folder. For example, all Controllers are inside the controller package, all Services are inside service, all Entities are inside model, and so on.

## Project Structure Inside IntelliJ
```text
src
└── main
    ├── java
    │   └── com.fitness
    │       ├── config
    │       ├── controller
    │       ├── dto
    │       ├── exception
    │       ├── model
    │       ├── repository
    │       ├── security
    │       ├── service
    │       ├── util
    │       ├── validation
    │       └── FitnessApplication.java
    └── resources
        ├── application.properties
        └── static
```

---

## How to Run the Project

1. Open the project in IntelliJ IDEA using the project root folder, not the `src` folder.
2. Make sure IntelliJ recognizes the `pom.xml` file as a Maven project.
3. Create the MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS fittrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

4. Configure MySQL credentials inside:

```text
src/main/resources/application.properties
```

If your MySQL root account has a password, update it here:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

5. Run the following file:

```text
src/main/java/com/fitness/FitnessApplication.java
```

6. Open the website:

```text
http://localhost:8080/Home.html
```

---

## Default Admin Credentials

When the application starts for the first time, the `DataSeeder` class automatically creates a default admin account if it does not already exist.

```text
Email: admin@fittrack.com
Password: Admin@12345
```

After logging in, open:

```text
http://localhost:8080/admin.html
```

---

# Folder Explanation

## 1. `com.fitness`

### `FitnessApplication.java`

This is the main entry point of the application.
When you run this file, Spring Boot starts the embedded Tomcat server and automatically scans all Controllers, Services, Repositories, and Configurations inside the com.fitness package.

---

## 2. `config`
This package contains the global configuration classes of the project.

### `AppConfig.java`
Contains general Beans required by the application.
The most important Bean here is the `PasswordEncoder`.

`BCryptPasswordEncoder` is used so passwords are never stored as plain text in the database.

### `StaticPageConfig.java`
Configures the application so `Home.html` opens automatically when accessing `/` instead of manually typing the page name.

### `DataSeeder.java`
Checks at application startup whether an Admin user exists.
If not, it automatically creates the default admin account.

---

## 3. `controller`
This package contains all Controller classes.

Controllers act as the communication layer between the frontend and backend.
Any URL starting with `/api/...` is usually handled by a Controller.

### `AuthController.java`
Responsible for:

- User registration `/api/auth/register`
- User login `/api/auth/login`
- Getting current user `/api/auth/me`
- User logout `/api/auth/logout`

### `ProfileController.java`
Handles user profile information such as:

Height
Current weight
Target weight
Activity level
Calorie goals

### `WeightController.java`
Responsible for storing and retrieving weight records.
The frontend uses it to render weight progress charts instead of using `localStorage`.

### `WorkoutController.java`
Handles workout progress, completed workouts, and streak tracking.

### `FavoriteController.java`
Responsible for adding, removing, and retrieving user favorites.
Each user has their own favorites stored in MySQL.

### `PhotoController.java`
Handles Before and After progress photos.
Images are stored as Base64 inside the database.

### `ContactController.java`
Handles the Contact Us form.
Messages submitted from the website are stored in the `contact_messages` table.

### `SubscriptionController.java`
Responsible for subscription package selection and user subscription management.

### `PlanController.java`
Returns workout plans, meal plans, and calorie calculation results.
Provides dynamic APIs for the frontend instead of relying on static data only.

### `AdminController.java`
Handles admin dashboard operations.
Returns summaries, users, and contact messages.
It also verifies whether the current user is an Admin.

---

## 4. `dto`
DTO stands for Data Transfer Object.

These classes are used to transfer data between the frontend and backend.
DTOs are not necessarily database tables.

### Auth DTOs
- `RegisterRequest.java:` Request body for user registration.
- `LoginRequest.java:` Request body for login.
- `AuthResponse.java:` Response after login/register containing token and user data.
- `UserResponse.java:` Safe user data returned to the frontend without passwords.

### Profile DTOs
- `ProfileRequest.java:` Data sent from frontend to update profile.
- `ProfileResponse.java:` Profile data returned to frontend.

### Weight DTOs
- `WeightEntryRequest.java:` Request for adding a new weight entry.
- `WeightEntryResponse.java:` Weight data returned after saving or reading.

### Workout DTOs
- `WorkoutProgressResponse.java`: User workout progress response.

### Favorite DTOs
- `FavoriteRequest.java:` Data of item added to favorites.
- `FavoriteResponse.java:` Favorite item returned to frontend.
- `FavoriteToggleResponse.java:` Response after toggling favorites.

### Photo DTOs
- `PhotoRequest.java`: Photo data and type (Before/After).
- `PhotoResponse.java`: Returned photo data.

### Contact DTOs
- `ContactRequest.java`: Contact form request.
- `ContactResponse.java`: Saved or retrieved contact message.

### Subscription DTOs
- `SubscriptionRequest.java`: Selected subscription package.
- `SubscriptionResponse.java`: Returned subscription details.

### Plan DTOs
- `PlanResponse.java`: Workout plan data.
- `FoodResponse.java`: Meal or food data.
- `CalorieResultResponse.java`: Calorie calculation result.

### Admin DTOs
- `AdminSummaryResponse.java`: Dashboard summary including users, messages, and subscriptions count.

---

## 5. `model`
This package contains all Entities and Enums.
An Entity is a class mapped to a MySQL database table.

### `UserAccount.java`
Represents the users table.
Contains:
- username
- email
- passwordHash
- role
- createdAt
No plain text passwords are stored.

### `Role.java`
Enum representing user roles: `USER` , `ADMIN`

### `AuthSession.java`
Stores login sessions.
After login, a token is generated and stored with the associated user and expiration date.

### `UserProfile.java`
Stores profile information linked to the user.
Contains:
- height
- currentWeight
- targetWeight
- activityLevel
- calorieGoal

### `WeightEntry.java`
Stores user weight records with dates.

### `WorkoutProgress.java`
Stores completed workouts and streak data.

### `Favorite.java`
Stores user favorite items.

### `PhotoType.java`
Enum representing photo types: `BEFORE` , `AFTER`.

### `ProgressPhoto.java`
Stores progress photos.

### `ContactMessage.java`
Stores Contact Us messages.

### `Subscription.java`
Stores user subscription data.

---

## 6. `repository`
This package contains direct database access classes.

Each Repository extends `JpaRepository`, which provides built-in methods such as:
- save
- findAll
- findById
- delete
- count

Repository files include:
- `UserAccountRepository.java`
- `AuthSessionRepository.java`
- `UserProfileRepository.java`
- `WeightEntryRepository.java`
- `WorkoutProgressRepository.java`
- `FavoriteRepository.java`
- `ProgressPhotoRepository.java`
- `ContactMessageRepository.java`
- `SubscriptionRepository.java`

Example:
`UserAccountRepository` contains methods for searching by email and checking whether an email already exists before registration.

---

## 7. `service`
This package contains the main Business Logic of the application.
Controllers should stay lightweight and delegate logic to Services.

### `AuthService.java`
Responsible for:
- User registration
- Login
- Logout
- Token validation
- Admin verification

Uses `PasswordEncoder` for password hashing and `AuthTokenGenerator` for secure token generation.

### `ProfileService.java`
Handles creating, updating, and retrieving user profiles.

### `WeightService.java`
Handles adding, reading, and deleting weight entries.

### `WorkoutService.java`
Handles workout progress updates.

### `FavoriteService.java`
Handles adding/removing/toggling favorites.

### `PhotoService.java`
Handles storing and retrieving progress photos.

### `ContactService.java`
Handles saving contact messages and displaying them for admins.

### `SubscriptionService.java`
Handles user subscription management.

---

## 8. `security`
This package contains security-related classes.

### `AuthTokenGenerator.java`
Generates secure random tokens using SecureRandom and Base64 URL-safe encoding.
The frontend stores this token and sends it in every request header:

```text
Authorization: Bearer TOKEN_HERE
```

---

## 9. `util`
Contains helper utility classes not related to a specific Controller or Entity.

### `StringNormalizer.java`
Contains helper methods for cleaning text input such as:

- converting emails to lowercase
- trimming extra spaces from usernames

---

## 10. `validation/customAnnotation`
Contains custom validation annotations.

### `ValidPassword.java`
Custom annotation applied to password fields inside `RegisterRequest`.

### `PasswordValidator.java`
Implements password validation rules.

Current password requirements:
- Between 8 and 80 characters
- Contains uppercase letters
- Contains lowercase letters
- Contains numbers

---

## 11. `resources`

### `application.properties`
Contains project configuration such as:

- MySQL connection settings
- JPA configuration
- Server port

### `static`
Contains all frontend files:

- HTML
- CSS
- JavaScript
- Images

Spring Boot serves these files directly from the backend server.
This means both frontend and backend run inside the same project and on the same port.

---

# Main APIs

```text
POST   /api/auth/register
POST   /api/auth/login
GET    /api/auth/me
POST   /api/auth/logout
GET    /api/profile
PUT    /api/profile
GET    /api/weights
POST   /api/weights
DELETE /api/weights/{id}
GET    /api/favorites
POST   /api/favorites/toggle
GET    /api/photos
POST   /api/photos
POST   /api/contact
POST   /api/subscriptions
GET    /api/admin/summary
GET    /api/admin/users
GET    /api/admin/messages
```

---

# Important Notes

    Passwords are encrypted using BCrypt.
    All important user data is stored in MySQL instead of localStorage.
    localStorage is only used for storing tokens and simple frontend-related data.
    If you change the package name, all imports must also be updated. This version is fully configured under com.fitness.
    If IntelliJ does not display the folder structure correctly, switch to Project View or enable Compact Middle Packages.
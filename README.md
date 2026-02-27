# Gym Management App Design

## Data Models

### 1. Member
- `id`: Unique ID
- `name`: String
- `phone`: String (for WhatsApp)
- `joinDate`: Date
- `paymentSchedule`: Enum (Monthly, Quarterly, Yearly)
- `lastPaymentDate`: Date

### 2. Attendance
- `id`: Unique ID
- `memberId`: Foreign Key
- `timestamp`: DateTime

### 3. WorkoutLog
- `id`: Unique ID
- `memberId`: Foreign Key
- `exerciseType`: String (Biceps, Shoulder, etc.)
- `date`: Date

### 4. WeightLog
- `id`: Unique ID
- `memberId`: Foreign Key
- `weight`: Float
- `date`: Date

## Key Features to Implement
- [ ] Member Registration Form
- [ ] Daily Attendance Dashboard
- [ ] Workout Selection Grid
- [ ] Payment Due Reminders
- [ ] WhatsApp Intent Integration
# gym-admin

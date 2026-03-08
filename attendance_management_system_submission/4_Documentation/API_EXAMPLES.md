# REST API Examples

## Base URL
```
http://localhost:8080
```

## Endpoints

### 1. Start Class Session
**POST** `/sessions/start`

**Request Body:**
```json
{
  "course_id": "CS101",
  "expiration_seconds": 60
}
```

**Response (201 Created) - JSON Format:**
```json
{
  "success": true,
  "session_id": "CS101-2025-03-01T10:00:00",
  "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev",
  "expires_at": "2025-03-01T10:01:00",
  "qr_data": {
    "session_id": "CS101-2025-03-01T10:00:00",
    "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev",
    "expires_at": "2025-03-01T10:01:00"
  },
  "qr_code_image": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..."
}
```

**Get QR Code Image Directly (Query Parameter):**
```
POST /sessions/start?format=image
```

**Response:** Returns PNG image directly (for Postman preview)

**Note:** The `qr_code_image` field contains a Base64-encoded PNG image that can be:
- Displayed in HTML: `<img src="data:image/png;base64,...">`
- Decoded and saved as PNG file
- Used in web/mobile applications

---

### 2. Get QR Code Image
**GET** `/qr/{token}`

**Example:** `GET /qr/YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev`

**Response (200 OK):**
- **Content-Type:** `image/png`
- **Body:** PNG image bytes

**Usage:**
- Open URL directly in browser to view QR code
- Use in HTML: `<img src="http://localhost:8080/qr/{token}">`
- Download image: `curl http://localhost:8080/qr/{token} --output qrcode.png`

---

### 3. Mark Attendance
**POST** `/attendance`

**Request Body:**
```json
{
  "student_id": "S001",
  "session_id": "CS101-2025-03-01T10:00:00",
  "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "record_id": "ATT-S001-CS101-2025-03-01T10:00:00-1234567890",
  "message": "Attendance marked successfully"
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "error": "Invalid or expired token"
}
```

**Common Errors:**
- `"Invalid or expired token"` - Token doesn't exist, expired, or already used
- `"Session is not active"` - Session has ended
- `"Student is not enrolled in this course"` - Student not enrolled
- `"Student has already marked attendance for this session"` - Duplicate attendance

---

### 4. Get Attendance by Session
**GET** `/attendance/session/{sessionId}`

**Example:** `GET /attendance/session/CS101-2025-03-01T10:00:00`

**Response (200 OK):**
```json
{
  "success": true,
  "records": [
    {
      "record_id": "ATT-S001-CS101-2025-03-01T10:00:00-1234567890",
      "student_id": "S001",
      "student_name": "Alice Johnson",
      "session_id": "CS101-2025-03-01T10:00:00",
      "status": "PRESENT",
      "marked_at": "2025-03-01T10:00:30"
    }
  ],
  "count": 1
}
```

---

### 5. Get Attendance by Student
**GET** `/attendance/student/{studentId}`

**Example:** `GET /attendance/student/S001`

**Response (200 OK):**
```json
{
  "success": true,
  "records": [
    {
      "record_id": "ATT-S001-CS101-2025-03-01T10:00:00-1234567890",
      "student_id": "S001",
      "student_name": "Alice Johnson",
      "session_id": "CS101-2025-03-01T10:00:00",
      "status": "PRESENT",
      "marked_at": "2025-03-01T10:00:30"
    }
  ],
  "count": 1
}
```

---

### 6. Update Attendance Record
**PUT** `/attendance/update/{recordId}`

**Example:** `PUT /attendance/update/ATT-S001-CS101-2025-03-01T10:00:00-1234567890`

**Request Body:**
```json
{
  "status": "LATE"
}
```

**Valid Status Values:**
- `"PRESENT"`
- `"ABSENT"`
- `"LATE"`
- `"EXCUSED"`

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Attendance record updated"
}
```

---

### 7. Delete Attendance Record
**DELETE** `/attendance/delete/{recordId}`

**Example:** `DELETE /attendance/delete/ATT-S001-CS101-2025-03-01T10:00:00-1234567890`

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Attendance record deleted"
}
```

---

## Complete Workflow Example

### Step 1: Teacher Starts Session
```bash
curl -X POST http://localhost:8080/sessions/start \
  -H "Content-Type: application/json" \
  -d '{"course_id": "CS101", "expiration_seconds": 60}'
```

**Response:**
```json
{
  "success": true,
  "session_id": "CS101-2025-03-01T10:00:00",
  "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev",
  "expires_at": "2025-03-01T10:01:00",
  "qr_code_image": "data:image/png;base64,..."
}
```

### Step 2: Get QR Code Image (Alternative)
```bash
curl http://localhost:8080/qr/YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev --output qrcode.png
```

### Step 3: Student Scans QR Code
- QR code contains JSON: `{"session_id": "...", "token": "...", "expires_at": "..."}`
- Student's app extracts token from scanned data

### Step 4: Student Marks Attendance
```bash
curl -X POST http://localhost:8080/attendance \
  -H "Content-Type: application/json" \
  -d '{
    "student_id": "S001",
    "session_id": "CS101-2025-03-01T10:00:00",
    "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev"
  }'
```

### Step 5: View Attendance Records
```bash
# Get all attendance for this session
curl http://localhost:8080/attendance/session/CS101-2025-03-01T10:00:00

# Get all attendance for this student
curl http://localhost:8080/attendance/student/S001
```

---

## Testing with cURL

### Start Session (Get Token and QR Code)
```bash
curl -X POST http://localhost:8080/sessions/start \
  -H "Content-Type: application/json" \
  -d '{"course_id": "CS101", "expiration_seconds": 60}'
```

### Start Session (Get QR Code Image Directly)
```bash
curl -X POST "http://localhost:8080/sessions/start?format=image" \
  -H "Content-Type: application/json" \
  -d '{"course_id": "CS101"}' \
  --output qrcode.png
```

### Get QR Code Image
```bash
curl http://localhost:8080/qr/YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev --output qrcode.png
```

### Mark Attendance
```bash
curl -X POST http://localhost:8080/attendance \
  -H "Content-Type: application/json" \
  -d '{
    "student_id": "S001",
    "session_id": "CS101-2025-03-01T10:00:00",
    "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev"
  }'
```

### Get Attendance by Session
```bash
curl http://localhost:8080/attendance/session/CS101-2025-03-01T10:00:00
```

### Get Attendance by Student
```bash
curl http://localhost:8080/attendance/student/S001
```

### Update Attendance
```bash
curl -X PUT http://localhost:8080/attendance/update/ATT-S001-CS101-2025-03-01T10:00:00-1234567890 \
  -H "Content-Type: application/json" \
  -d '{"status": "LATE"}'
```

### Delete Attendance
```bash
curl -X DELETE http://localhost:8080/attendance/delete/ATT-S001-CS101-2025-03-01T10:00:00-1234567890
```

---

## Postman Testing

### View QR Code Image in Postman

**Method 1: Query Parameter (Recommended)**
```
POST http://localhost:8080/sessions/start?format=image
Body: {"course_id": "CS101"}
```
Postman will display the QR code image directly in the response!

**Method 2: Image Endpoint**
```
GET http://localhost:8080/qr/{token}
```
Replace `{token}` with actual token from start session response.

**Method 3: Base64 in JSON**
The default response includes `qr_code_image` field with Base64-encoded image. You can:
- Copy the base64 string
- Use online Base64 decoder
- Or embed in HTML: `<img src="data:image/png;base64,...">`

---

## QR Code Details

### QR Code Content
When scanned, the QR code contains JSON:
```json
{
  "session_id": "CS101-2025-03-01T10:00:00",
  "token": "YwXsZlY7gpNT0jWvjlM4rtAZkS1SIjev",
  "expires_at": "2025-03-01T10:01:00"
}
```

### Token Expiration
- Default expiration: **60 seconds** from generation
- Token can only be used **once**
- After expiration or use, token becomes invalid

### Session Duration
- Session lasts **1 hour** from start time
- Students can only mark attendance while:
  - Token is valid (within 60 seconds)
  - Session is active (within 1 hour)

---

## Error Handling

All endpoints return appropriate HTTP status codes:

- **200 OK** - Successful GET/PUT/DELETE
- **201 Created** - Successful POST (resource created)
- **400 Bad Request** - Invalid request data
- **404 Not Found** - Resource not found
- **405 Method Not Allowed** - Wrong HTTP method
- **500 Internal Server Error** - Server error

Error responses follow this format:
```json
{
  "success": false,
  "error": "Error message description"
}
```

---

## Notes

1. **Token Security**: Tokens are unique, time-limited, and single-use
2. **QR Code Size**: Default 300x300 pixels (configurable)
3. **Image Format**: PNG format for QR codes
4. **Base64 Encoding**: Used for embedding images in JSON responses
5. **Database**: All data is persisted in MySQL database
6. **Validation**: Comprehensive validation for all operations

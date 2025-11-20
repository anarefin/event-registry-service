# Bug Fixes Summary

## Issues Fixed

### 1. SDK Type Validation Error (400 Bad Request)
**Problem**: The API was rejecting `"PRODUCER"` and `"CONSUMER"` in uppercase.

**Solution**: Updated the validation pattern in `SdkGenerationRequest.java` to accept case-insensitive values:
- Changed regex from `"producer|consumer"` to `"(?i)producer|consumer"`
- Now accepts: `producer`, `PRODUCER`, `Producer`, `consumer`, `CONSUMER`, `Consumer`

**Files Modified**:
- `src/main/java/com/eventregistry/dto/SdkGenerationRequest.java`

---

### 2. Query Non-Unique Result Error (500 Internal Server Error)
**Problem**: `findLatestActiveVersionByEventId` query was returning multiple results when expecting 0 or 1, causing "Query did not return a unique result: 2 results were returned" error.

**Root Cause**: Multiple ACTIVE event versions existed for the same event without proper constraints.

**Solution**: 
- Changed return type from `Optional<EventVersion>` to `List<EventVersion>`
- Updated service to get first element from the list
- Added unique constraints to prevent duplicates in the future

**Files Modified**:
- `src/main/java/com/eventregistry/repository/EventVersionRepository.java`
- `src/main/java/com/eventregistry/generator/SdkGeneratorService.java`

---

### 3. Added Database Constraints
**Problem**: Database lacked unique constraints, allowing duplicate entries that caused query errors.

**Solution**: Added unique constraints to entities:

1. **Project**: `name` must be unique
2. **Event**: `(project_id, name)` combination must be unique
3. **EventVersion**: `(event_id, version)` combination must be unique
4. **SdkGenerationHistory**: `maven_coordinates` must be unique (when not null)

**Files Modified**:
- `src/main/java/com/eventregistry/entity/Project.java`
- `src/main/java/com/eventregistry/entity/Event.java`
- `src/main/java/com/eventregistry/entity/EventVersion.java`
- `src/main/java/com/eventregistry/entity/SdkGenerationHistory.java`

---

### 4. Improved Error Handling
**Problem**: Generic error messages for database constraint violations.

**Solution**: Added specific exception handlers:
- `DataIntegrityViolationException` → Returns 409 CONFLICT with user-friendly messages
- `EntityNotFoundException` → Returns 404 NOT FOUND
- Better error messages for common constraint violations

**Files Modified**:
- `src/main/java/com/eventregistry/exception/GlobalExceptionHandler.java`

---

## How to Apply These Fixes

### Step 1: Clean Up Existing Duplicates (if any)

If you have existing duplicate data, you need to clean it up before restarting:

```bash
# Connect to your PostgreSQL database
docker exec -i freemarker-demo-postgres-1 psql -U eventuser -d eventregistry < cleanup-duplicates.sql
```

Or manually:
```bash
docker exec -it freemarker-demo-postgres-1 psql -U eventuser -d eventregistry
```

Then run the SQL commands from `cleanup-duplicates.sql`.

### Step 2: Restart the Application

The application will automatically create the new unique constraints on startup:

```bash
# Stop the application
docker-compose down

# Rebuild and restart
docker-compose up --build -d
```

### Step 3: Verify the Fixes

Test the API with your original request:

```bash
curl -X POST "{{baseUrl}}/api/projects/{{projectId}}/generate-sdk" \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "PRODUCER",
    "version": "1.0.0",
    "eventNames": ["order.created"]
  }'
```

---

## Expected Behavior After Fixes

1. ✅ SDK type accepts both uppercase and lowercase values
2. ✅ Queries return unique results or properly handle multiple results
3. ✅ Database prevents duplicate entries at schema level
4. ✅ Clear error messages when duplicates are attempted:
   - "A project with this name already exists"
   - "An event with this name already exists in this project"
   - "This event version already exists"
   - "SDK with these Maven coordinates already exists"

---

## Error Response Examples

### Before:
```json
{
  "status": 400,
  "message": "Validation failed: {sdkType=SDK type must be 'producer' or 'consumer'}",
  "timestamp": "2025-11-19T10:54:34.959416856"
}
```

### After:
```json
{
  "status": 201,
  "message": "SDK generation started successfully",
  ...
}
```

### Duplicate Project:
```json
{
  "status": 409,
  "message": "A project with this name already exists",
  "timestamp": "2025-11-19T11:30:00.000000000"
}
```

---

## Files Created

- `cleanup-duplicates.sql` - SQL script to remove duplicate data
- `FIXES_SUMMARY.md` - This summary document


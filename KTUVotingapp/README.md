# KTU Voting Application

A high-performance voting system built with Spring Boot, designed to handle 1500+ concurrent users voting simultaneously without data loss or duplication.

## Features

- **High Concurrency Support**: Handles 1500+ simultaneous users with zero data loss
- **Duplicate Prevention**: Database-level constraints and pessimistic locking prevent duplicate votes
- **Device Tracking**: Unique device ID tracking prevents multiple votes from the same device
- **Bulk Voting**: Submit multiple votes in a single atomic transaction
- **Performance Optimized**: 
  - HikariCP connection pooling (100 max connections)
  - Caffeine caching for frequently accessed data
  - Batch processing for database operations
  - Optimized indexes for fast queries
- **Real-time Results**: Cached voting results with automatic cache invalidation

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA / Hibernate
- **Connection Pool**: HikariCP
- **Caching**: Caffeine Cache
- **Java**: 21

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- PostgreSQL 12+ (running on localhost:5432)
- Database: `ktuvoting` (will be created automatically)

## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE ktuvoting;
```

Update database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ktuvoting
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 2. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Database Schema

The database schema will be created automatically on first run (using `spring.jpa.hibernate.ddl-auto=update`).

Sample candidates will be loaded from `src/main/resources/data.sql`.

## API Endpoints

### Authentication

#### Verify PIN
```
POST /api/auth/verify-pin
Content-Type: application/json

{
  "pin": "12345"
}

Response:
{
  "valid": true,
  "alreadyVoted": false
}
```

### Candidates

#### Get Candidates by Category
```
GET /api/candidates/{category}

Categories: KING, QUEEN, PRINCE, PRINCESS, COUPLE

Response: Array of candidate objects
```

### Voting

#### Submit Single Vote
```
POST /api/voting/vote
Content-Type: application/json

{
  "deviceId": "unique-device-id-12345",
  "pin": "12345",
  "category": "KING",
  "candidateNumber": 1
}

Response:
{
  "success": true,
  "message": "Vote submitted successfully"
}
```

#### Submit Bulk Votes
```
POST /api/voting/bulk-vote
Content-Type: application/json

{
  "deviceId": "unique-device-id-12345",
  "pin": "12345",
  "votes": [
    {
      "category": "KING",
      "candidateNumber": 1
    },
    {
      "category": "QUEEN",
      "candidateNumber": 2
    }
  ]
}

Response:
{
  "success": true,
  "message": "All votes submitted successfully"
}
```

#### Check if Voted
```
GET /api/voting/has-voted?pin=12345&category=KING

Response: true or false
```

#### Check Device Voting Status
```
GET /api/voting/device-has-voted?deviceId=unique-device-id-12345

Response: true or false
```

### Results

#### Get Results by Category
```
GET /api/results/{category}

Categories: KING, QUEEN, PRINCE, PRINCESS, COUPLE

Response:
{
  "category": "KING",
  "totalVotes": 150,
  "candidates": [
    {
      "id": 1,
      "candidateNumber": 1,
      "name": "Candidate King 1",
      "department": "Computer Science",
      "imageUrl": "/images/king1.jpg",
      "voteCount": 50,
      "percentage": 33.33
    },
    ...
  ]
}
```

#### Get All Results
```
GET /api/results/all

Response: Array of result objects for all categories
```

### Admin

#### Get Results (Admin)
```
GET /api/admin/results?adminPin=99999

Response: Aggregated vote counts by category
```

## Performance Configuration

### Connection Pool (HikariCP)
- **Maximum Pool Size**: 100 connections
- **Minimum Idle**: 20 connections
- **Connection Timeout**: 20 seconds
- **Idle Timeout**: 5 minutes
- **Max Lifetime**: 10 minutes

### Caching
- **Cache Type**: Caffeine
- **Maximum Size**: 1000 entries per cache
- **TTL**: 5 minutes
- **Cached Data**: Candidates and Results

### Database Optimizations
- **Batch Size**: 50 operations per batch
- **Indexes**: Optimized indexes on frequently queried columns
- **Unique Constraints**: Database-level enforcement for data integrity

## Concurrency Protection

The system implements multiple layers of protection against race conditions:

1. **Database-Level Constraints**: Unique constraints on `device_id` and `(voter_id, category)`
2. **Pessimistic Locking**: `SELECT ... FOR UPDATE` on critical sections
3. **Transaction Isolation**: `READ_COMMITTED` isolation level
4. **Exception Handling**: Graceful handling of constraint violations

## Testing

### Load Testing

Test with 1500 concurrent users using Apache Bench:

```bash
ab -n 1500 -c 50 -p vote_request.json -T application/json \
   http://localhost:8080/api/voting/bulk-vote
```

### Expected Performance

- **Response Time (p95)**: < 500ms
- **Throughput**: > 3000 req/min
- **Connection Pool Usage**: < 80% at peak
- **Error Rate**: < 0.1%
- **Duplicate Rate**: 0%

## Project Structure

```
src/main/java/com/KTU/KTUVotingapp/
├── config/              # Configuration classes (CacheConfig)
├── controller/          # REST controllers
│   ├── AuthController.java
│   ├── CandidateController.java
│   ├── VotingController.java
│   ├── ResultController.java
│   └── AdminController.java
├── dto/                 # Data Transfer Objects
├── model/               # JPA entities
│   ├── Voter.java
│   ├── Vote.java
│   ├── Candidate.java
│   ├── Category.java
│   └── Role.java (legacy)
├── repository/          # Data repositories
│   ├── VoterRepository.java
│   ├── VoteRepository.java
│   └── CandidateRepository.java
├── service/             # Business logic
│   ├── VotingService.java
│   ├── CandidateService.java
│   └── ResultService.java
└── KtuVotingappApplication.java
```

## Configuration Files

- `application.properties`: Main configuration (database, cache, connection pool)
- `data.sql`: Sample candidate data
- `pom.xml`: Maven dependencies

## Troubleshooting

### High Lock Wait Times
- Increase connection pool size
- Optimize transaction duration
- Review lock acquisition order

### Constraint Violation Errors
- Verify device ID uniqueness
- Check for duplicate submissions
- Ensure proper exception handling

### Missing Votes
- Check transaction rollback logs
- Verify exception handling
- Review database constraint enforcement

## Security Considerations

- PIN-based authentication
- Device ID tracking prevents duplicate device voting
- Database-level constraints prevent data corruption
- CORS configured for cross-origin requests

## License

This project is for educational/demonstration purposes.

## Support

For issues or questions, please refer to the documentation files:
- `Architecture.md`: System architecture overview
- `Concurrency.md`: Concurrency and performance guide
- `DatabaseBaseDesign.md`: Database design documentation


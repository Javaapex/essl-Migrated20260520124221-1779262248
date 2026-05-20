# Test Plan: Migrated Java Spring Boot Attendance Project

---

## 1. Unit Test Inventory

### 1.1 `ProjectApplication`

| Class | Method/Behavior | Assertions |
|---|---|---|
| `ProjectApplication` | Application context loads | Context is not null; no startup exceptions thrown |
| `ProjectApplication` | `@EnableScheduling` is active | Scheduled tasks are registered in the application context |
| `ProjectApplication` | `main()` runs without error | `SpringApplication.run()` completes; embedded server starts on expected port |

---

### 1.2 `AttendanceController`

| Method | Assertions |
|---|---|
| `buildSummary(1, "Manual")` | Returns `"1 Employee (Manual)"` |
| `buildSummary(5, "Manual")` | Returns `"5 Employees (Manual)"` |
| `buildSummary(1, "Auto")` | Returns `"1 Employee"` (non-manual label) |
| `buildSummary(0, "Manual")` | Returns `"0 Employees (Manual)"` |
| `sendAttendanceEmailHtml(null, null, null, "Cron")` | Calls `emailService.send*()` exactly once; no exception thrown |
| `sendAttendanceEmailHtml(date, date, empId, "Manual")` | Returns `HTTP 200`; response body contains summary string |
| Controller — missing dependency | Returns `HTTP 500` or appropriate error response |
| SOAP failure path | Returns `HTTP 500` or fallback; logs error |

**Mocking Strategy:**
- Mock `AttendanceService`, `SoapClient`, `EmailService`, `WeeklyAttendanceReportService`, `AttendanceReportLogService`
- Use `@ExtendWith(MockitoExtension.class)` + `@InjectMocks`

---

### 1.3 `AttendanceCronPM`

| Method | Assertions |
|---|---|
| `sendDailyEmail()` — happy path | `attendanceController.sendAttendanceEmailHtml()` called once with `(null, null, null, "Cron")` |
| `sendDailyEmail()` — controller throws exception | Exception is caught; error is logged; no exception propagates |
| Cron expression `"0 0 21 * * *"` | Validates cron fires at 21:00 daily using `CronExpression.parse()` |
| Constructor injection | `weeklyReportService` and `attendanceController` are not null after construction |

---

### 1.4 Supporting Services *(stubs — expand when full source is available)*

| Class | Key Assertions |
|---|---|
| `AttendanceService` | Returns correct `AttendanceRecord` list for a given date range |
| `EmailService` | Sends email with correct recipient, subject, and HTML body |
| `WeeklyAttendanceReportService` | Generates report for correct week boundary dates |
| `AttendanceReportLogService` | Persists log entry; retrieves log by date |
| `SoapClient` | Builds and sends valid `SOAPMessage`; handles timeout gracefully |
| `SoapParser` | Parses `SOAPMessage` into `AttendanceSoapData`; handles malformed XML |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

> **Stack:** `@SpringBootTest`, `MockMvc` or `WebTestClient`, `@MockBean` for external dependencies (SOAP, Email)

#### Context Load Test
```java
@SpringBootTest
class ApplicationContextTest {
    @Test
    void contextLoads() { }
}
```

#### REST API Integration Tests — `/api/attendance`

| Test ID | Endpoint | Input | Expected Result |
|---|---|---|---|
| `INT-01` | `POST /api/attendance/send-email` | Valid date range + source=Manual | `200 OK`, body contains employee summary |
| `INT-02` | `POST /api/attendance/send-email` | No date params (Cron trigger) | `200 OK`, uses today's date |
| `INT-03` | `POST /api/attendance/send-email` | Invalid date format | `400 Bad Request` |
| `INT-04` | `GET /api/attendance/records` | Valid employee ID + date | `200 OK`, returns JSON array |
| `INT-05` | `GET /api/attendance/records` | Non-existent employee ID | `200 OK` with empty list OR `404 Not Found` |
| `INT-06` | Any endpoint | SOAP service unavailable (mocked) | `500 Internal Server Error` with error message |
| `INT-07` | Any endpoint | Email service throws exception | `500` or graceful degradation; error logged |

#### Scheduler Integration Test

| Test ID | Behavior | Expected Result |
|---|---|---|
| `INT-08` | Trigger `sendDailyEmail()` manually in test | `attendanceController.sendAttendanceEmailHtml()` invoked; no exception |
| `INT-09` | Verify `@Scheduled` bean is registered | `ScheduledTaskHolder` contains task with cron `"0 0 21 * * *"` |

---

### 2.2 Regression Suite

> Run on every build via CI/CD pipeline (GitHub Actions / Jenkins)

```
Regression Suite
├── Unit Tests (JUnit 5 + Mockito)
│   ├── AttendanceControllerTest
│   ├── AttendanceCronPMTest
│   ├── SoapClientTest
│   ├── SoapParserTest
│   ├── EmailServiceTest
│   └── AttendanceServiceTest
├── Integration Tests (@SpringBootTest)
│   ├── ApplicationContextTest
│   ├── AttendanceControllerIntegrationTest
│   └── SchedulerIntegrationTest
└── Contract/API Tests (optional: REST Assured or Postman/Newman)
    └── AttendanceApiContractTest
```

**Regression Execution Criteria:**
- All unit tests must pass: **100%**
- Integration test
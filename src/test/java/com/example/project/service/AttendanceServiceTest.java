package com.example.project.service;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceServiceTest {

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceService();
    }

    private AttendanceSoapData createSoapData(String userId, String userName, String timestamp, String direction) {
        AttendanceSoapData data = new AttendanceSoapData();
        data.setUserId(userId);
        data.setUserName(userName);
        data.setTimeStamp(timestamp);
        data.setDirection(direction);
        return data;
    }

    // -------------------------------------------------------------------------
    // processSoapData - null / empty input
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_emptyList_returnsEmptyList() {
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_listWithSingleNullElement_returnsEmptyList() {
        List<AttendanceSoapData> input = new ArrayList<>();
        input.add(null);
        List<AttendanceRecord> result = attendanceService.processSoapData(input);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_elementWithNullTimestamp_isSkipped() {
        AttendanceSoapData data = createSoapData("1", "Alice", null, "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_elementWithNullUserId_isSkipped() {
        AttendanceSoapData data = createSoapData(null, "Alice", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    @Test
    void processSoapData_elementWithInvalidTimestamp_isSkipped() {
        AttendanceSoapData data = createSoapData("1", "Alice", "not-a-date", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));
        assertTrue(result.isEmpty());
    }

    // -------------------------------------------------------------------------
    // processSoapData - single record with IN only
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_singleInRecord_setsFirstInAndNullOut() {
        AttendanceSoapData data = createSoapData("1", "Alice", "2025-11-25T10:00:00", "IN");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        assertEquals(1, result.size());
        AttendanceRecord rec = result.get(0);
        assertEquals("1", rec.getUserId());
        assertEquals("Alice", rec.getUserName());
        assertEquals(LocalDate.of(2025, 11, 25), rec.getDate());
        assertEquals(LocalDateTime.of(2025, 11, 25, 10, 0, 0), rec.getInTime());
        assertNull(rec.getOutTime());
    }

    // -------------------------------------------------------------------------
    // processSoapData - single record with OUT only
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_singleOutRecord_setsNullInAndLastOut() {
        AttendanceSoapData data = createSoapData("2", "Bob", "2025-11-25T18:00:00", "OUT");
        List<AttendanceRecord> result = attendanceService.processSoapData(Collections.singletonList(data));

        assertEquals(1, result.size());
        AttendanceRecord rec = result.get(0);
        assertEquals("2", rec.getUserId());
        assertNull(rec.getInTime());
        assertEquals(LocalDateTime.of(2025, 11, 25, 18, 0, 0), rec.getOutTime());
    }

    // -------------------------------------------------------------------------
    // processSoapData - IN and OUT for same user/date
    // -------------------------------------------------------------------------

    @Test
    void processSoapData_inAndOutSameUserDate_setsFirstInAndLastOut() {
        AttendanceSoapData in = createSoapData("1", "Alice", "2025-11-25T09:00:00", "IN");
        AttendanceSoapData out = createSoapData("1", "Alice", "2025-11-25T17:30:00", "OUT");

        List<AttendanceRecord> result = attendanceService.processSoapData(Arrays.asList(in, out));

        assertEquals(1, result.size());
        AttendanceRecord rec = result.get(0);
        assertEquals(LocalDateTime.of(2025, 11, 25, 9, 0, 0), rec.getInTime());
        assertEquals(LocalDateTime.of(2025, 11, 25, 17, 30, 0), rec.getOutTime());
    }

    @Test
    void processSoapData_multipleInTimes_usesEarliestIn() {
        AttendanceSoapData in1 = createSoapData("1", "Alice", "2025-11-25T10:00:00", "IN");
        AttendanceS
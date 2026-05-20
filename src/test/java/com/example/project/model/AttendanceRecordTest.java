package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceRecordTest {

    private AttendanceRecord record;

    @BeforeEach
    void setUp() {
        record = new AttendanceRecord();
    }

    @Test
    void testSetAndGetUserId() {
        record.setUserId("user123");
        assertEquals("user123", record.getUserId());
    }

    @Test
    void testSetUserIdNull() {
        record.setUserId(null);
        assertNull(record.getUserId());
    }

    @Test
    void testSetUserIdOverwrite() {
        record.setUserId("first");
        record.setUserId("second");
        assertEquals("second", record.getUserId());
    }

    @Test
    void testSetAndGetUserName() {
        record.setUserName("John Doe");
        assertEquals("John Doe", record.getUserName());
    }

    @Test
    void testSetUserNameNull() {
        record.setUserName(null);
        assertNull(record.getUserName());
    }

    @Test
    void testSetUserNameEmpty() {
        record.setUserName("");
        assertEquals("", record.getUserName());
    }

    @Test
    void testSetAndGetDate() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        record.setDate(date);
        assertEquals(date, record.getDate());
    }

    @Test
    void testSetDateNull() {
        record.setDate(null);
        assertNull(record.getDate());
    }

    @Test
    void testSetDateOverwrite() {
        LocalDate first = LocalDate.of(2024, 1, 1);
        LocalDate second = LocalDate.of(2024, 12, 31);
        record.setDate(first);
        record.setDate(second);
        assertEquals(second, record.getDate());
    }

    @Test
    void testSetAndGetInTime() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        record.setInTime(inTime);
        assertEquals(inTime, record.getInTime());
    }

    @Test
    void testSetInTimeNull() {
        record.setInTime(null);
        assertNull(record.getInTime());
    }

    @Test
    void testSetAndGetOutTime() {
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 17, 30);
        record.setOutTime(outTime);
        assertEquals(outTime, record.getOutTime());
    }

    @Test
    void testSetOutTimeNull() {
        record.setOutTime(null);
        assertNull(record.getOutTime());
    }

    @Test
    void testDurationIsNullWhenOnlyInTimeSet() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 9, 0));
        assertNull(record.getDuration());
    }

    @Test
    void testDurationIsNullWhenOnlyOutTimeSet() {
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 17, 0));
        assertNull(record.getDuration());
    }

    @Test
    void testDurationIsNullWhenBothTimesNull() {
        assertNull(record.getDuration());
    }

    @Test
    void testDurationCalculatedWhenBothTimesSet() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 9, 0));
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 15, 4));
        assertEquals("6h 4m", record.getDuration());
    }

    @Test
    void testDurationExactHours() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 8, 0));
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 16, 0));
        assertEquals("8h 0m", record.getDuration());
    }

    @Test
    void testDurationZeroHoursWithMinutes() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 9, 0));
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 9, 45));
        assertEquals("0h 45m", record.getDuration());
    }

    @Test
    void testDurationUpdatesWhenOutTimeChanges() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 9, 0));
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 15, 0));
        assertEquals("6h 0m", record.getDuration());

        record.setOutTime(LocalDateTime.of(2024, 6, 15, 17, 30));
        assertEquals("8h 30m", record.getDuration());
    }

    @Test
    void testDurationUpdatesWhenInTimeChanges() {
        record.setInTime(LocalDateTime.of(2024, 6, 15, 9, 0));
        record.setOutTime(LocalDateTime.of(2024, 6, 15, 17, 0));
        assertEquals("8h 0m", record.getDuration());

        record.setInTime(LocalDateTime.of(2024, 6, 15, 10, 0));
        assertEquals("7h 0m", record.getDuration());
    }

    @Test
    void testDurationClearedWhenInTimeSetToNull() {
        record.setInTime(LocalDateTime.of(2024,
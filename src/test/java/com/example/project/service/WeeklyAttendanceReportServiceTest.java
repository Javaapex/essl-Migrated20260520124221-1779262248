package com.example.project.service;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeeklyAttendanceReportServiceTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private SOAPMessage soapMessage;

    private WeeklyAttendanceReportService service;

    @BeforeEach
    void setUp() {
        service = new WeeklyAttendanceReportService(attendanceService, soapClient, emailService);
    }

    // -------------------------------------------------------------------------
    // buildWeeklyReportHtml – empty records
    // -------------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_emptyRecords_returnsHtmlWithZeroEmployees() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(Collections.emptyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertNotNull(html);
            assertTrue(html.contains("Total Employees: 0"));
            assertTrue(html.contains("Dear Team"));
            assertTrue(html.contains("01/01/2024 - 07/01/2024"));
        }
    }

    @Test
    void buildWeeklyReportHtml_singleRecord_containsUserIdAndName() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        AttendanceRecord record = new AttendanceRecord();
        record.setUserId("42");
        record.setUserName("Alice");
        record.setDate(LocalDate.of(2024, 1, 2));
        record.setDuration("8hr 30m");

        List<AttendanceSoapData> rawData = Collections.singletonList(new AttendanceSoapData());
        List<AttendanceRecord> records = Collections.singletonList(record);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(rawData);
            when(attendanceService.processSoapData(rawData)).thenReturn(records);

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertNotNull(html);
            assertTrue(html.contains("Total Employees: 1"));
            assertTrue(html.contains("42"));
            assertTrue(html.contains("Alice"));
        }
    }

    @Test
    void buildWeeklyReportHtml_subjectContainsCorrectDateRange() throws Exception {
        LocalDate monday = LocalDate.of(2024, 3, 4);
        LocalDate sunday = LocalDate.of(2024, 3, 10);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertTrue(html.contains("04/03/2024 - 10/03/2024"));
            assertTrue(html.contains("Weekly Attendance Report"));
        }
    }

    // -------------------------------------------------------------------------
    // buildWeeklyReportHtml – colour coding (red / yellow / green)
    // -------------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_userWithLessThan25Hours_showsRedBackground() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        // 4 weekdays × 4hr = 16 hrs total → red
        List<AttendanceRecord> records = buildWeekdayRecords("10", "Bob", monday, 4, "4hr 0m");

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<S
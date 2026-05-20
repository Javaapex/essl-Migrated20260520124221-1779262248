package com.example.project.soap;

import jakarta.xml.soap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        soapClient = new SoapClient();
    }

    @Test
    void callSoap_returnsValidSoapResponse_whenConnectionSucceeds() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        MessageFactory realMsgFactory = MessageFactory.newInstance();
        SOAPMessage mockResponse = realMsgFactory.createMessage();
        SOAPEnvelope responseEnvelope = mockResponse.getSOAPPart().getEnvelope();
        SOAPBody responseBody = responseEnvelope.getBody();
        responseBody.addChildElement("GetTransactionsLogResponse");
        mockResponse.saveChanges();

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");

            assertNotNull(result);
            verify(mockConnection, times(1)).call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx"));
        }
    }

    @Test
    void callSoap_throwsException_whenConnectionFails() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenThrow(new SOAPException("Connection refused"));

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            Exception exception = assertThrows(Exception.class, () -> soapClient.callSoap("2024-01-01", "2024-01-31"));
            assertEquals("Connection refused", exception.getMessage());
        }
    }

    @Test
    void callSoap_sendsRequestWithCorrectSoapAction() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        MessageFactory realMsgFactory = MessageFactory.newInstance();
        SOAPMessage mockResponse = realMsgFactory.createMessage();
        mockResponse.saveChanges();

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenAnswer(invocation -> {
            SOAPMessage sentRequest = invocation.getArgument(0);
            String[] soapActions = sentRequest.getMimeHeaders().getHeader("SOAPAction");
            assertNotNull(soapActions);
            assertEquals(1, soapActions.length);
            assertEquals("http://tempuri.org/GetTransactionsLog", soapActions[0]);
            return mockResponse;
        });

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");
            assertNotNull(result);
        }
    }

    @Test
    void callSoap_sendsRequestWithCorrectDateParameters() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        MessageFactory realMsgFactory = MessageFactory.newInstance();
        SOAPMessage mockResponse = realMsgFactory.createMessage();
        mockResponse.saveChanges();

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenAnswer(invocation -> {
            SOAPMessage sentRequest = invocation.getArgument(0);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            sentRequest.writeTo(baos);
            String requestXml = baos.toString();

            assertTrue(requestXml.contains("2024-01-01 00:00:00"), "Request should contain FromDateTime with time suffix");
            assertTrue(requestXml.contains("2024-01-31 23:59:59"), "Request should contain ToDateTime with time suffix");
            return mockResponse;
        });

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");
            assertNotNull(result);
        }
```java
package com.example.project.soap;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import jakarta.xml.soap.SOAPConnectionFactory;
import jakarta.xml.soap.SOAPConnection;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.soap.SOAPPart;
import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.MessageFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.assertThrows;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
public class SoapClientTest {

    private static final String SOAP_URL = "http://192.168.0.100:90/iclock/WebAPIService.asmx";
    private static final String SOAP_ACTION = "http://tempuri.org/GetTransactionsLog";
    private static final String USERNAME = "dummy";
    private static final String PASSWORD = "Dummy@123";
    private static final String SERIAL_NUMBER = "JJA1251900136";

    @Test
    void testCallSoapValidDates() throws Exception {
        SoapClient soapClient = new SoapClient();
        SOAPMessage response = soapClient.callSoap("2022-01-01", "2022-01-31");
        assertNotNull(response);
    }

    @Test
    void testCallSoapInvalidDates() {
        SoapClient soapClient = new SoapClient();
        Assertions.assertThrows(Exception.class, () -> soapClient.callSoap("2022-01-01", "2022-01-00"));
    }

    @Test
    void testCallSoapNullDates() {
        SoapClient soapClient = new SoapClient();
        Assertions.assertThrows(Exception.class, () -> soapClient.callSoap(null, "2022-01-31"));
    }

    @Test
    void testBuildRequestValidDates() throws Exception {
        SoapClient soapClient = new SoapClient();
        SOAPMessage request = soapClient.buildRequest("2022-01-01", "2022-01-31");
        assertNotNull(request);
    }

    @Test
    void testBuildRequestInvalidDates() {
        SoapClient soapClient = new SoapClient();
        Assertions.assertThrows(Exception.class, () -> soapClient.buildRequest("2022-01-01", "2022-01-00"));
    }

    @Test
    void testBuildRequestNullDates() {
        SoapClient soapClient = new SoapClient();
        Assertions.assertThrows(Exception.class, () -> soapClient.buildRequest(null, "2022-01-31"));
    }

    @Test
    void testCallSoapSystemOut() throws Exception {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        SoapClient soapClient = new SoapClient();
        soapClient.callSoap("2022-01-01", "2022-01-31");
        String output = outContent.toString();
        Assertions.assertTrue(output.contains("===== SOAP RESPONSE ====="));
    }
}
```
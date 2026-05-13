```java
package com.example.project.soap;

import com.example.project.model.AttendanceSoapData;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import jakarta.xml.parsers.DocumentBuilderFactory;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SoapParserTest {

    @Test
    public void testParseNullResponse() {
        assertThrows(NullPointerException.class, () -> SoapParser.parse(null));
    }

    @Test
    public void testParseEmptyResponse() throws SOAPException {
        SOAPMessage message = MessageFactory.newInstance().createMessage();
        List<AttendanceSoapData> result = SoapParser.parse(message);
        assertEquals(0, result.size());
    }

    @Test
    public void testParseXmlString() throws Exception {
        String xml = "<root><row><userid>1</userid><time>2022-01-01 12:00:00</time><direction>IN</direction></row></root>";
        List<AttendanceSoapData> result = SoapParser.parseXMLString(xml);
        assertEquals(1, result.size());
        AttendanceSoapData data = result.get(0);
        assertEquals("1", data.getUserId());
        assertEquals("2022-01-01 12:00:00", data.getTimeStamp());
        assertEquals("IN", data.getDirection());
    }

    @Test
    public void testParseXmlStringMultipleRows() throws Exception {
        String xml = "<root><row><userid>1</userid><time>2022-01-01 12:00:00</time><direction>IN</direction></row><row><userid>2</userid><time>2022-01-01 13:00:00</time><direction>OUT</direction></row></root>";
        List<AttendanceSoapData> result = SoapParser.parseXMLString(xml);
        assertEquals(2, result.size());
        AttendanceSoapData data1 = result.get(0);
        assertEquals("1", data1.getUserId());
        assertEquals("2022-01-01 12:00:00", data1.getTimeStamp());
        assertEquals("IN", data1.getDirection());
        AttendanceSoapData data2 = result.get(1);
        assertEquals("2", data2.getUserId());
        assertEquals("2022-01-01 13:00:00", data2.getTimeStamp());
        assertEquals("OUT", data2.getDirection());
    }

    @Test
    public void testParseTextFormat() {
        String text = "strDataList>1 2022-01-01 12:00:00 IN\n2 2022-01-01 13:00:00 OUT";
        List<AttendanceSoapData> result = SoapParser.parseTextFormat(text);
        assertEquals(2, result.size());
        AttendanceSoapData data1 = result.get(0);
        assertEquals("1", data1.getUserId());
        assertEquals("2022-01-01 12:00:00", data1.getTimeStamp());
        assertEquals("IN", data1.getDirection());
        AttendanceSoapData data2 = result.get(1);
        assertEquals("2", data2.getUserId());
        assertEquals("2022-01-01 13:00:00", data2.getTimeStamp());
        assertEquals("OUT", data2.getDirection());
    }

    @Test
    public void testParseTextFormatEmpty() {
        String text = "";
        List<AttendanceSoapData> result = SoapParser.parseTextFormat(text);
        assertEquals(0, result.size());
    }

    @Test
    public void testExtractStrDataList() throws SOAPException {
        SOAPMessage message = MessageFactory.newInstance().createMessage();
        SOAPBody body = message.getSOAPBody();
        SOAPElement element = body.addChildElement("strDataList");
        element.setValue("1 2022-01-01 12:00:00 IN");
        String result = SoapParser.extractStrDataList(body);
        assertEquals("1 2022-01-01 12:00:00 IN", result);
    }

    @Test
    public void testExtractStrDataListNull() throws SOAPException {
        SOAPMessage message = MessageFactory.newInstance().createMessage();
        SOAPBody body = message.getSOAPBody();
        SOAPElement element = body.addChildElement("strDataList");
        element.setValue(null);
        String result = SoapParser.extractStrDataList(body);
        assertEquals("", result);
    }

    @Test
    public void testTraverse() throws SOAPException, IOException {
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream("<root><row><userid>1</userid><time>2022-01-01 12:00:00</time><direction>IN</direction></row></root>".getBytes()));
        Element root = document.getDocumentElement();
        SOAPElement soapElement = new SOAPElement(root);
        List<AttendanceSoapData> result = new ArrayList<>();
        SoapParser.traverse(soapElement, result);
        assertEquals(1, result.size());
        AttendanceSoapData data = result.get(0);
        assertEquals("1", data.getUserId());
        assertEquals("2022-01-01 12:00:00", data.getTimeStamp());
        assertEquals("IN", data.getDirection());
    }

    @Test
    public void testParse() throws SOAPException {
        SOAPMessage message = MessageFactory.newInstance().createMessage();
        SOAPBody body = message.getSOAPBody();
        SOAPElement element = body.addChildElement("strDataList");
        element.setValue("1 2022-01-01 12:00:00 IN");
        List<AttendanceSoapData> result = SoapParser.parse(message);
        assertEquals(1, result.size());
        AttendanceSoapData data = result.get(0);
        assertEquals("1", data.getUserId());
        assertEquals("2022-01-01 12:00:00", data.getTimeStamp());
        assertEquals("IN", data.getDirection());
    }
}
```
/*
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.sun.xml.bind.unmarshaller;

import javax.xml.parsers.DocumentBuilderFactory;
import junit.framework.TestCase;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class DOMScannerTest extends TestCase {
    private final Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();

    public DOMScannerTest() throws Exception {
    }

    public void testDeepDocumentAndSubtree() throws Exception {
        Element root = doc.createElement("root");
        doc.appendChild(root);
        Element leaf = root;
        for (int i = 0; i < 10000; i++) {
            Element child = doc.createElement("child");
            leaf.appendChild(child);
            leaf = child;
        }
        DOMScanner scanner = new DOMScanner();
        scanner.setContentHandler(new DefaultHandler());
        scanner.scan(doc);
        assertSame(root, scanner.getCurrentLocation());
        scanner.scan(leaf);
        assertSame(leaf, scanner.getCurrentLocation());
    }

    public void testSubtreeEvents() throws Exception {
        Element parent = doc.createElement("parent");
        parent.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:p", "urn:outer");
        Element root = doc.createElement("root");
        parent.appendChild(root);
        parent.appendChild(doc.createElement("outside"));
        root.appendChild(doc.createTextNode("a"));
        root.appendChild(doc.createElementNS("urn:outer", "p:child"));
        root.appendChild(doc.createCDATASection("b"));

        StringBuilder events = new StringBuilder();
        DOMScanner scanner = new DOMScanner();
        scanner.setContentHandler(new DefaultHandler() {
            public void startPrefixMapping(String prefix, String uri) {
                if ("p".equals(prefix)) events.append(uri);
            }

            public void startElement(String uri, String local, String name, Attributes atts) {
                events.append("<").append(name).append(">");
            }

            public void endElement(String uri, String local, String name) {
                events.append("</").append(name).append(">");
            }

            public void characters(char[] chars, int start, int length) {
                events.append(chars, start, length);
            }
        });
        scanner.scan(root);
        assertEquals("urn:outer<root>a<p:child></p:child>b</root>", events.toString());
    }
}

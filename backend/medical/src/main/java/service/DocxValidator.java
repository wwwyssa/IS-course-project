package service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.zip.ZipInputStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.stereotype.Component;

@Component
public class DocxValidator {
    public static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final int MAX_BYTES = 10 * 1024 * 1024;
    private static final int MAX_EXPANDED_BYTES = 32 * 1024 * 1024;

    public void validate(String filename, byte[] content) {
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".docx")) {
            throw new IllegalArgumentException("A DOCX filename is required");
        }
        if (content == null || content.length == 0 || content.length > MAX_BYTES) {
            throw new IllegalArgumentException("DOCX size must be between 1 byte and 10 MiB");
        }
        byte[] types = null;
        byte[] document = null;
        int expanded = 0;
        int entries = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(content))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                if (++entries > 1024) {
                    throw new IllegalArgumentException("Too many entries in DOCX");
                }
                byte[] bytes = zip.readNBytes(MAX_EXPANDED_BYTES - expanded + 1);
                expanded += bytes.length;
                if (expanded > MAX_EXPANDED_BYTES) {
                    throw new IllegalArgumentException("DOCX uncompressed content exceeds 32 MiB");
                }
                if ("[Content_Types].xml".equals(entry.getName())) {
                    if (types != null) { throw new IllegalArgumentException("Duplicate DOCX content types"); }
                    types = bytes;
                } else if ("word/document.xml".equals(entry.getName())) {
                    if (document != null) { throw new IllegalArgumentException("Duplicate DOCX document"); }
                    document = bytes;
                }
            }
            validateXml(types, document);
        } catch (IOException failure) {
            throw new IllegalArgumentException("Invalid DOCX archive", failure);
        }
    }

    private void validateXml(byte[] types, byte[] document) {
        if (types == null || document == null) {
            throw new IllegalArgumentException("DOCX must contain content types and word/document.xml");
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var builder = factory.newDocumentBuilder();
            var contentTypes = builder.parse(new ByteArrayInputStream(types));
            boolean mainDocument = false;
            var overrides = contentTypes.getElementsByTagNameNS("http://schemas.openxmlformats.org/package/2006/content-types", "Override");
            for (int i = 0; i < overrides.getLength(); i++) {
                var attributes = overrides.item(i).getAttributes();
                var part = attributes.getNamedItem("PartName");
                var type = attributes.getNamedItem("ContentType");
                if (part != null && type != null && "/word/document.xml".equals(part.getNodeValue())
                        && (CONTENT_TYPE + ".main+xml").equals(type.getNodeValue())) {
                    mainDocument = true;
                }
            }
            var root = builder.parse(new ByteArrayInputStream(document)).getDocumentElement();
            String namespace = root.getNamespaceURI();
            if (!mainDocument || !"document".equals(root.getLocalName())
                    || !("http://schemas.openxmlformats.org/wordprocessingml/2006/main".equals(namespace)
                    || "http://purl.oclc.org/ooxml/wordprocessingml/main".equals(namespace))) {
                throw new IllegalArgumentException("Archive is not a Word DOCX document");
            }
        } catch (IllegalArgumentException failure) {
            throw failure;
        } catch (Exception failure) {
            throw new IllegalArgumentException("Invalid DOCX XML", failure);
        }
    }
}

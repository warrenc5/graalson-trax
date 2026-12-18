package au.com.devnull.graalson.trax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import jakarta.json.Json;
import jakarta.json.JsonReader;
import jakarta.json.JsonWriter;
import jakarta.json.JsonWriterFactory;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import org.json.JSONException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

/**
 *
 * @author wozza
 */
public class GraalsonTransformerTest {

    @Test
    public void testTransformer()
            throws TransformerConfigurationException, TransformerException, IOException, JSONException {
        GraalsonTransformerFactory.useJavaxXmlTransformTransformerFactory();

        Map<String, Object> config = new HashMap<>();
        config.put("spaces", Integer.valueOf(4));

        StringWriter writer = new StringWriter();
        JsonWriterFactory wfactory = Json.createWriterFactory(config);
        JsonWriter jwriter = wfactory.createWriter(writer);

        JsonReader jreader = Json.createReader(ClassLoader.getSystemClassLoader().getResourceAsStream("default.json"));

        Source template = new GraalsonSource("template1.js");
        Source source = new GraalsonSource(jreader);
        Result result = new GraalsonResult(jwriter);

        long then = System.nanoTime();
        int i = 0;
        int n = 1;

        for (i = 0; i < n; i++) {
            TransformerFactory.newInstance().newTemplates(template).newTransformer().transform(source, result);
        }

        System.out.println((System.nanoTime() - then) / n);
        assertNotNull(((GraalsonResult) result).getValue());

        String expected = new Scanner(GraalsonTransformerTest.class.getResourceAsStream("/expected.json"))
                .useDelimiter("\\Z")
                .next();
        String actual = writer.getBuffer().toString();
        System.out.println("actual -->" + actual + "<--");

        assertEquals(expected.length(), actual.length());
        JSONAssert.assertEquals(expected, actual, JSONCompareMode.STRICT_ORDER);
    }

    @Test
    public void testTransformerJsConfig()
            throws TransformerConfigurationException, TransformerException, IOException, JSONException {
        GraalsonTransformerFactory.useJavaxXmlTransformTransformerFactory();

        StringWriter writer = new StringWriter();
        JsonWriterFactory wfactory = Json.createWriterFactory(Collections.EMPTY_MAP);
        JsonWriter jwriter = wfactory.createWriter(writer);

        JsonReader jreader = Json.createReader(ClassLoader.getSystemClassLoader().getResourceAsStream("default.json"));

        Source template = new GraalsonSource("identity_config.js");
        Source source = new GraalsonSource(jreader);
        Result result = new GraalsonResult(jwriter);

        TransformerFactory.newInstance().newTemplates(template).newTransformer().transform(source, result);

        assertNotNull(((GraalsonResult) result).getValue());

        String expected = new Scanner(GraalsonTransformerTest.class.getResourceAsStream("/expected_config.json"))
                .useDelimiter("\\Z")
                .next();
        String actual = writer.getBuffer().toString();
        System.out.println("actual -->" + actual + "<--");

        assertEquals(expected.length(), actual.length());
        JSONAssert.assertEquals(expected, actual, JSONCompareMode.STRICT_ORDER);
    }

    @Test
    public void testTransformerNoResult()
            throws TransformerConfigurationException, TransformerException, IOException, JSONException {
        GraalsonTransformerFactory.useJavaxXmlTransformTransformerFactory();

        StringWriter writer = new StringWriter();
        JsonWriterFactory wfactory = Json.createWriterFactory(Collections.EMPTY_MAP);
        JsonWriter jwriter = wfactory.createWriter(writer);

        JsonReader jreader = Json.createReader(ClassLoader.getSystemClassLoader().getResourceAsStream("default.json"));

        Source template = new GraalsonSource("no_result_template", new StringReader(""));

        Source source = new GraalsonSource(jreader);
        Result result = new GraalsonResult(jwriter);

        Assertions.assertThrows(TransformerException.class, 
                () -> TransformerFactory.newInstance().newTemplates(template).newTransformer().transform(source, result));
    }
}

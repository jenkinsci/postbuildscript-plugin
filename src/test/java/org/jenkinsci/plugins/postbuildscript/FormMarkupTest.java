package org.jenkinsci.plugins.postbuildscript;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class FormMarkupTest {

    /**
     * Build steps bring their own markup, including tables. A table around them is closed by browsers
     * as soon as a nested one starts, which breaks the whole job configuration page (JENKINS-66519).
     * HtmlUnit does not parse this like a browser, so the template is checked directly.
     */
    @Test
    void formDoesNotWrapBuildStepsInTables() throws IOException {
        try (InputStream form = getClass().getResourceAsStream("/lib/postbuildscript/form.jelly")) {
            assertFalse(new String(form.readAllBytes(), StandardCharsets.UTF_8).contains("<table"));
        }
    }
}

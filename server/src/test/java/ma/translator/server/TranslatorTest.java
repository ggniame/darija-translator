package ma.translator.server;

import org.junit.jupiter.api.Test;

import static org.testng.AssertJUnit.assertNotNull;

class TranslatorTest {

    @Test
    void translatorShouldInitialize() {
        Translator translator = new Translator();
        assertNotNull(translator);
    }
}
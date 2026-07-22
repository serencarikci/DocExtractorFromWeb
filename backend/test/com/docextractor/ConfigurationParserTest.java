package com.docextractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.docextractor.management.ConfigurationParser;
import com.docextractor.management.SystemConfig;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigurationParserTest {

    @TempDir
    File tempDir;

    @Test
    void loadsConfigEnvSections() throws Exception {
        File config = new File(tempDir, "config.env");
        Files.write(config.toPath(),
                ("[app]\n" + "source_provider=mock\n" + "http_connect_timeout=1234\n" + "mock_enabled=true\n")
                        .getBytes(StandardCharsets.UTF_8));

        ConfigurationParser<SystemConfig> parser = new ConfigurationParser<SystemConfig>("config.env",
                tempDir.getAbsolutePath(), SystemConfig.class);
        HashMap<String, SystemConfig> map = parser.loadConfigFromFile();
        assertTrue(map.containsKey("app"));
        assertEquals("mock", map.get("app").getSourceProvider());
        assertEquals(1234L, map.get("app").getHttpConnectTimeout());
        assertTrue(map.get("app").isMockEnabled());
    }

    @Test
    void toSnakeCaseConvertsCamelCaseFieldNames() {
        assertEquals("http_connect_timeout", ConfigurationParser.toSnakeCase("httpConnectTimeout"));
        assertEquals("mock_enabled", ConfigurationParser.toSnakeCase("mockEnabled"));
        assertEquals("source_provider", ConfigurationParser.toSnakeCase("sourceProvider"));
    }
}

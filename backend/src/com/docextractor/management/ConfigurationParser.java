package com.docextractor.management;

import com.docextractor.util.Handler;
import com.docextractor.util.StringUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;
import org.ini4j.Ini;
import org.ini4j.Profile.Section;

public class ConfigurationParser<T> {

    public static final String APP_CONFIG_KEY = "app";

    private final String propertyFileName;
    private final String urlParent;
    private final Class<T> configClazz;
    private HashMap<String, T> systemConfigMap;

    public ConfigurationParser(String propertyFileName, String urlParent, Class<T> configClazz) {
        this.propertyFileName = propertyFileName;
        this.urlParent = urlParent;
        this.configClazz = configClazz;
    }

    public HashMap<String, T> loadConfigFromFile() throws InstantiationException, IllegalAccessException, IOException {
        Ini ini = new Ini();
        File envFile = new File(urlParent + File.separator + this.propertyFileName);
        if (envFile.exists()) {
            Handler handler = new Handler();
            InputStream input = handler.readFile(envFile.getAbsolutePath());
            try {
                ini.load(input);
            } finally {
                input.close();
            }
        }

        systemConfigMap = new HashMap<String, T>();
        Field[] configClazzFieldList = configClazz.getDeclaredFields();

        Section appSection = ini.get(APP_CONFIG_KEY);
        if (appSection == null) {
            ini.add(APP_CONFIG_KEY);
            appSection = ini.get(APP_CONFIG_KEY);
        }

        Set<String> configSectionKeyList = ini.keySet();
        for (String configSectionKey : configSectionKeyList) {
            Section currentSection = ini.get(configSectionKey);
            T newConfigClazz = configClazz.newInstance();

            for (int i = 0; i < configClazzFieldList.length; i++) {
                Field configClazzField = configClazzFieldList[i];
                String data = resolveValue(appSection, configClazzField.getName());
                String sectionValue = resolveValue(currentSection, configClazzField.getName());
                if (sectionValue != null) {
                    data = sectionValue;
                }
                if (data != null) {
                    setField(newConfigClazz, configClazzField, data);
                }
            }
            systemConfigMap.put(configSectionKey, newConfigClazz);
        }
        return systemConfigMap;
    }

    private static String resolveValue(Section section, String fieldName) {
        if (section == null) {
            return null;
        }
        if (section.containsKey(fieldName)) {
            return section.get(fieldName);
        }
        String snakeCaseKey = toSnakeCase(fieldName);
        if (section.containsKey(snakeCaseKey)) {
            return section.get(snakeCaseKey);
        }
        return null;
    }

    public static String toSnakeCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < camelCase.length(); i++) {
            char ch = camelCase.charAt(i);
            if (Character.isUpperCase(ch)) {
                if (i > 0) {
                    builder.append('_');
                }
                builder.append(Character.toLowerCase(ch));
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }

    private void setField(T newConfigClazz, Field configClazzField, String data)
            throws IllegalArgumentException, IllegalAccessException {
        configClazzField.setAccessible(true);

        if (configClazzField.getType().isAssignableFrom(String.class)) {
            configClazzField.set(newConfigClazz, data);
        } else if (configClazzField.getType() == long.class && !StringUtils.isNullOrEmpty(data)) {
            configClazzField.setLong(newConfigClazz, Long.parseLong(data.trim()));
        } else if (configClazzField.getType() == int.class && !StringUtils.isNullOrEmpty(data)) {
            configClazzField.setInt(newConfigClazz, Integer.parseInt(data.trim()));
        } else if (configClazzField.getType() == boolean.class && !StringUtils.isNullOrEmpty(data)) {
            configClazzField.setBoolean(newConfigClazz, Boolean.parseBoolean(data.trim()));
        } else if (configClazzField.getType() == double.class && !StringUtils.isNullOrEmpty(data)) {
            configClazzField.setDouble(newConfigClazz, Double.parseDouble(data.trim()));
        }
    }

    public HashMap<String, T> getSystemConfigMap() {
        return systemConfigMap;
    }
}

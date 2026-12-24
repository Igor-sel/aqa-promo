package org.aqa.sandbox.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigProvider {

    // Единственный экземпляр Singleton (инициализируется потокобезопасно при загрузке класса)
    private static final ConfigProvider INSTANCE = new ConfigProvider();
    private final Properties properties = new Properties();

    private ConfigProvider() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new RuntimeException("Файл config.properties не найден в src/test/resources");
            }
            properties.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении config.properties", e);
        }
    }

    public static ConfigProvider getInstance() {
        return INSTANCE;
    }

    public String getProperty(String key) {
        // Приоритет: 1) системное свойство (-Dkey=val), 2) переменная окружения, 3) файл config.properties
        String sysProp = System.getProperty(key);
        if (sysProp != null) {
            return sysProp;
        }
        String envProp = System.getenv(key.toUpperCase().replace('.', '_'));
        if (envProp != null) {
            return envProp;
        }
        return properties.getProperty(key);
    }

    public String getDbUrl() { return getProperty("db.url"); }
    public String getDbUser() { return getProperty("db.user"); }
    public String getDbPassword() { return getProperty("db.password"); }
    public String getApiBaseUrl() { return getProperty("api.base.url"); }
    public String getUiBaseUrl() { return getProperty("ui.base.url"); }
    public String getBrowser() { return getProperty("ui.browser"); }
    public String getBrowserSize() { return getProperty("ui.browser.size"); }
    public long getTimeout() { return Long.parseLong(getProperty("ui.timeout")); }

    public boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("ui.headless"));
    }
}

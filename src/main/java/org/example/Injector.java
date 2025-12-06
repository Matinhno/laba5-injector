package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * Класс, отвечающий за внедрение зависимостей (Dependency Injection).
 * Анализирует объекты на наличие полей с аннотацией {@link AutoInjectable}
 * и инициализирует их экземплярами классов, указанных в конфигурации.
 */
public class Injector {

    private static final String PROPERTIES_FILE = "config.properties";

    /**
     * Внедряет зависимости в переданный объект.
     *
     * @param object объект, в который нужно внедрить зависимости.
     * @param <T>    тип объекта.
     * @return тот же объект с инициализированными полями.
     * @throws RuntimeException если возникает ошибка при чтении конфигурации или создании экземпляров.
     */
    public <T> T inject(T object) {
        Properties properties = loadProperties();
        Class<?> clazz = object.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(AutoInjectable.class)) {
                injectField(object, field, properties);
            }
        }
        return object;
    }

    /**
     * Загружает настройки из файла properties.
     */
    private Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("Файл конфигурации '" + PROPERTIES_FILE + "' не найден в classpath.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла конфигурации.", e);
        }
        return properties;
    }

    /**
     * Инициализирует конкретное поле объекта.
     */
    private void injectField(Object object, Field field, Properties properties) {
        String interfaceName = field.getType().getName();
        String implClassName = properties.getProperty(interfaceName);

        if (implClassName == null) {
            System.err.println("WARN: Не найдена реализация для интерфейса: " + interfaceName);
            return;
        }

        try {
            Class<?> implClass = Class.forName(implClassName);
            Object implInstance = implClass.getDeclaredConstructor().newInstance();

            field.setAccessible(true); // Разрешаем доступ к приватным полям
            field.set(object, implInstance);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Ошибка внедрения зависимости для " + interfaceName, e);
        }
    }
}
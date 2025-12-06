package org.example;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Набор модульных тестов для проверки работоспособности {@link Injector}.
 */
class InjectorTest {

    /**
     * Интеграционный тест: проверяет, что программа выдает ожидаемый результат "AC"
     * при стандартной конфигурации.
     */
    @Test
    void verifyStandardOutput() {
        Injector injector = new Injector();
        SomeBean sb = injector.inject(new SomeBean());

        // Перехват стандартного потока вывода
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOutput));

        sb.foo();

        assertEquals("AC", capturedOutput.toString(), "Вывод программы не совпадает с ожидаемым");

        // Возврат стандартного потока
        System.setOut(System.out);
    }

    /**
     * Проверка корректности инъекции: поле должно быть инициализировано
     * и содержать объект правильного класса-реализации.
     */
    @Test
    void checkFieldInitializationAndType() throws NoSuchFieldException, IllegalAccessException {
        Injector injector = new Injector();
        SomeBean sb = injector.inject(new SomeBean());

        Field field = SomeBean.class.getDeclaredField("field1");
        field.setAccessible(true);
        Object injectedObject = field.get(sb);

        assertNotNull(injectedObject, "Внедренная зависимость не должна быть null");
        assertTrue(injectedObject instanceof SomeImpl, "Тип внедренного объекта должен соответствовать SomeImpl");
    }

    /**
     * Проверка безопасности: инжектор должен игнорировать поля,
     * которые не помечены аннотацией @AutoInjectable.
     */
    @Test
    void testNonAnnotatedFieldIgnored() throws NoSuchFieldException, IllegalAccessException {
        Injector injector = new Injector();
        TestBeanNoAnnotations testBean = new TestBeanNoAnnotations();

        injector.inject(testBean);

        Field ignoredField = TestBeanNoAnnotations.class.getDeclaredField("simpleField");
        ignoredField.setAccessible(true);
        Object value = ignoredField.get(testBean);

        assertNull(value, "Поле без аннотации не должно быть изменено инжектором");
    }

    /**
     * Проверка создания экземпляров: убеждаемся, что внедряются новые объекты,
     * а не один и тот же (Singleton).
     */
    @Test
    void ensureDependenciesAreNotSingletons() throws NoSuchFieldException, IllegalAccessException {
        Injector injector = new Injector();

        SomeBean firstBean = injector.inject(new SomeBean());
        SomeBean secondBean = injector.inject(new SomeBean());

        Field field = SomeBean.class.getDeclaredField("field1");
        field.setAccessible(true);

        Object dependency1 = field.get(firstBean);
        Object dependency2 = field.get(secondBean);

        assertNotSame(dependency1, dependency2, "Для каждого внедрения должен создаваться новый экземпляр объекта");
    }

    // --- Тестовый класс для проверки игнорирования полей ---
    static class TestBeanNoAnnotations {
        // Аннотация отсутствует, поле должно остаться null
        private SomeInterface simpleField;
    }
}
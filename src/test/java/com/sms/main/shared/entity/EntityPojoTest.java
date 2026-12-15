package com.sms.main.shared.entity;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.ClassSchedule;
import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.InitialGrade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.entity.QuarterGrade;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.entity.Ranking;
import com.sms.main.academics.entity.Subject;
import com.sms.main.academics.entity.SummaryOfGrade;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.entity.TeacherLoad;
import com.sms.main.academics.entity.TeacherSchedule;
import com.sms.main.finance.entity.Asset;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.entity.JournalLine;
import com.sms.main.finance.entity.PaymentMonth;
import com.sms.main.finance.entity.PaymentOrder;
import com.sms.main.finance.entity.PointOfSale;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.health.entity.MedicalActivity;
import com.sms.main.health.entity.MedicalRecord;
import com.sms.main.health.entity.StudentMedicalRecord;
import com.sms.main.inventory.entity.Book;
import com.sms.main.inventory.entity.BookInventory;
import com.sms.main.people.entity.CreditDebitReference;
import com.sms.main.people.entity.PayAmount;
import com.sms.main.people.entity.PersonnelStatus;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.entity.StudentActivity;
import com.sms.main.students.entity.StudentAttendance;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EntityPojoTest {

    private static final Map<Class<?>, Object> SAMPLE_VALUES = new HashMap<>();

    static {
        SAMPLE_VALUES.put(String.class, "test-value");
        SAMPLE_VALUES.put(Long.class, 1L);
        SAMPLE_VALUES.put(long.class, 1L);
        SAMPLE_VALUES.put(Integer.class, 1);
        SAMPLE_VALUES.put(int.class, 1);
        SAMPLE_VALUES.put(Double.class, 1.23);
        SAMPLE_VALUES.put(double.class, 1.23);
        SAMPLE_VALUES.put(Boolean.class, true);
        SAMPLE_VALUES.put(boolean.class, true);
        SAMPLE_VALUES.put(LocalDate.class, LocalDate.of(2026, 1, 1));
        SAMPLE_VALUES.put(LocalDateTime.class, LocalDateTime.of(2026, 1, 1, 12, 0));
        SAMPLE_VALUES.put(LocalTime.class, LocalTime.of(12, 0));
        SAMPLE_VALUES.put(BigDecimal.class, BigDecimal.valueOf(1.23));
    }

    @Test
    void entityGetterSetterPairsShouldWork() throws Exception {
        List<Class<?>> entities = List.of(
            Book.class,
            BookInventory.class,
            MedicalActivity.class,
            InitialGrade.class,
            Grade.class,
            ClassSchedule.class,
            CharacterTraits.class,
            PayAmount.class,
            MedicalRecord.class,
            PointOfSale.class,
            QuarterGrade.class,
            QuarterlyRemarks.class,
            Ranking.class,
            StudentMedicalRecord.class,
            StudentFee.class,
            StudentAttendance.class,
            StudentActivity.class,
            Student.class,
            TeacherLoad.class,
            Teacher.class,
            SummaryOfGrade.class,
            Subject.class,
            TuitionFee.class,
            TeacherSchedule.class,
            User.class,
            CreditDebitReference.class,
            Asset.class,
            ChartAccount.class,
            JournalEntry.class,
            JournalLine.class
        );

        for (Class<?> entityClass : entities) {
            Object instance = entityClass.getDeclaredConstructor().newInstance();
            for (Field field : entityClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }

                String fieldName = field.getName();
                Class<?> fieldType = field.getType();
                Object sample = sampleValueFor(fieldType);
                if (sample == null) {
                    continue;
                }

                Method setter = findMethod(entityClass, "set" + capitalize(fieldName), fieldType);
                Method getter = findGetter(entityClass, fieldName, fieldType);
                if (setter != null && getter != null) {
                    setter.invoke(instance, sample);
                    Object actual = getter.invoke(instance);
                    assertEquals(sample, actual, "Field " + fieldName + " failed for " + entityClass.getSimpleName());
                }
            }
        }
    }

    @Test
    void enumTypesShouldProvideValues() {
        assertEquals(8, Level.values().length);
        assertEquals(16, Section.values().length);
        assertEquals(4, Quarter.values().length);
        assertEquals(5, PaymentOrder.values().length);
        assertEquals(12, PaymentMonth.values().length);
        assertTrue(Arrays.asList(Roles.values()).contains(Roles.STUDENT));
        assertTrue(Arrays.asList(PersonnelStatus.values()).contains(PersonnelStatus.ACTIVE));
        assertTrue(Arrays.asList(EnrollmentStatus.values()).contains(EnrollmentStatus.ENROLLED));
    }

    @Test
    void studentFeePaymentOrderShouldBeStoredAsTextWithEnoughRoom() throws Exception {
        Field paymentOrder = StudentFee.class.getDeclaredField("paymentOrder");

        assertEquals(EnumType.STRING, paymentOrder.getAnnotation(Enumerated.class).value());
        assertTrue(paymentOrder.getAnnotation(Column.class).length() >= PaymentOrder.RESERVATION.name().length());
    }

    private Object sampleValueFor(Class<?> type) {
        if (type.isEnum()) {
            Object[] values = type.getEnumConstants();
            return values.length > 0 ? values[0] : null;
        }
        return SAMPLE_VALUES.get(type);
    }

    private Method findMethod(Class<?> target, String name, Class<?> parameterType) {
        try {
            return target.getMethod(name, parameterType);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Method findGetter(Class<?> target, String fieldName, Class<?> fieldType) {
        String capitalized = capitalize(fieldName);
        Method method = findNoArgMethod(target, "get" + capitalized);
        if (method != null) {
            return method;
        }
        if (fieldType.equals(boolean.class) || fieldType.equals(Boolean.class)) {
            return findNoArgMethod(target, "is" + capitalized);
        }
        return null;
    }

    private Method findNoArgMethod(Class<?> target, String name) {
        try {
            return target.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
    
}
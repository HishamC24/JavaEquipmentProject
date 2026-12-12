package edu.oakland.csi3370.equipment.repository;

import java.lang.reflect.Field;


final class GeneratedIds {

    private GeneratedIds() {
    }

    static void assign(Object entity, String fieldName, Long id) {
        try {
            field(entity, fieldName).set(entity, id);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot assign " + fieldName, e);
        }
    }

    private static Field field(Object entity, String fieldName) {
        try {
            Field field = entity.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(entity.getClass().getSimpleName() + " has no field " + fieldName, e);
        }
    }
}

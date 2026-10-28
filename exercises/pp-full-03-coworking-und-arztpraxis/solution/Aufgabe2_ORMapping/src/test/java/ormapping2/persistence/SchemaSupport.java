package ormapping2.persistence;

import jakarta.persistence.EntityManager;

import java.util.List;

/** Reads the generated schema from H2's INFORMATION_SCHEMA (names in upper case). */
final class SchemaSupport {

    private SchemaSupport() {
    }

    static boolean constraintExists(EntityManager em, String table, String constraint) {
        List<?> rows = em.createNativeQuery("""
                        select CONSTRAINT_NAME from INFORMATION_SCHEMA.TABLE_CONSTRAINTS
                        where TABLE_NAME = ?1 and CONSTRAINT_NAME = ?2""")
                .setParameter(1, table.toUpperCase())
                .setParameter(2, constraint.toUpperCase())
                .getResultList();
        return !rows.isEmpty();
    }

    /** "DATA_TYPE(precision,scale)" or "DATA_TYPE(length)" of a column. */
    static String columnType(EntityManager em, String table, String column) {
        Object[] row = (Object[]) em.createNativeQuery("""
                        select DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION, NUMERIC_SCALE, IS_NULLABLE
                        from INFORMATION_SCHEMA.COLUMNS where TABLE_NAME = ?1 and COLUMN_NAME = ?2""")
                .setParameter(1, table.toUpperCase())
                .setParameter(2, column.toUpperCase())
                .getSingleResult();
        String size = row[1] != null ? "(" + row[1] + ")"
                : row[0].toString().contains("NUMERIC") ? "(" + row[2] + "," + row[3] + ")" : "";
        return row[0] + size + ("NO".equals(row[4]) ? " not null" : "");
    }
}

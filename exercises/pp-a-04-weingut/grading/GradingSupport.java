package ormapping.grading;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

import javax.sql.DataSource;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.fail;

/** Shared checks. Constraints may come from @Column (database) or Bean Validation (@NotNull, @Size). */
final class GradingSupport {

    private GradingSupport() {
    }

    static void assertRejected(Runnable save, String what) {
        Throwable thrown = catchThrowable(save::run);
        if (thrown == null) {
            fail(what + ": wurde gespeichert, muss aber abgelehnt werden");
        }
        assertThat(thrown)
                .as(what + ": falsche Exception")
                .isInstanceOfAny(DataIntegrityViolationException.class, ConstraintViolationException.class);
    }

    static void assertProtectedNoArgsConstructor(Class<?> type) throws NoSuchMethodException {
        int modifiers = type.getDeclaredConstructor().getModifiers();
        assertThat(Modifier.isProtected(modifiers))
                .as("%s braucht einen protected Konstruktor ohne Parameter", type.getSimpleName())
                .isTrue();
    }

    record ColumnInfo(String type, Integer precision, Integer scale) {
    }

    /** Column metadata from H2's INFORMATION_SCHEMA; table and column names in upper case. */
    static Optional<ColumnInfo> column(DataSource dataSource, String table, String column) throws SQLException {
        String sql = """
                select DATA_TYPE, NUMERIC_PRECISION, NUMERIC_SCALE from INFORMATION_SCHEMA.COLUMNS
                where TABLE_NAME = ? and COLUMN_NAME = ?""";
        try (Connection c = dataSource.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, table);
            s.setString(2, column);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) return Optional.empty();
                return Optional.of(new ColumnInfo(r.getString(1), (Integer) r.getObject(2), (Integer) r.getObject(3)));
            }
        }
    }

    /** Table name of a foreign key constraint, if it exists; constraint name in upper case. */
    static Optional<String> foreignKeyTable(DataSource dataSource, String constraint) throws SQLException {
        String sql = """
                select TABLE_NAME from INFORMATION_SCHEMA.TABLE_CONSTRAINTS
                where CONSTRAINT_NAME = ? and CONSTRAINT_TYPE = 'FOREIGN KEY'""";
        try (Connection c = dataSource.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, constraint);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(r.getString(1)) : Optional.empty();
            }
        }
    }

    /** First value of a column in a table, read with plain JDBC. */
    static Optional<String> firstValue(DataSource dataSource, String table, String column) throws SQLException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement s = c.prepareStatement("select " + column + " from " + table);
             ResultSet r = s.executeQuery()) {
            return r.next() ? Optional.ofNullable(r.getString(1)) : Optional.empty();
        }
    }
}

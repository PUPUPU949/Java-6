package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDAO<T> {

    @FunctionalInterface
    protected interface StatementSetter {
        void setValues(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    protected interface RowMapper<R> {
        R map(ResultSet rs) throws SQLException;
    }

    public abstract List<T> getAll();

    public abstract T getById(int id);

    public abstract boolean insert(T item);

    public abstract boolean update(T item);

    public abstract boolean delete(int id);

    protected <R> List<R> queryList(String sql, StatementSetter setter, RowMapper<R> mapper) {
        List<R> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (setter != null) {
                setter.setValues(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Ошибка выполнения запроса: " + e.getMessage());
        }
        return list;
    }

    protected <R> R queryOne(String sql, StatementSetter setter, RowMapper<R> mapper) {
        List<R> list = queryList(sql, setter, mapper);
        return list.isEmpty() ? null : list.get(0);
    }

    protected int executeInsert(String sql, StatementSetter setter) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (setter != null) {
                setter.setValues(ps);
            }
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Ошибка добавления записи: " + e.getMessage());
        }
        return -1;
    }

    protected boolean executeUpdate(String sql, StatementSetter setter) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (setter != null) {
                setter.setValues(ps);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Ошибка изменения данных: " + e.getMessage());
            return false;
        }
    }
}

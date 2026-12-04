package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CourseDAO extends BaseDAO<Course> {

    private Course mapRow(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("id"),
                rs.getString("title")
        );
    }

    @Override
    public List<Course> getAll() {
        return queryList(
                "SELECT id, title FROM courses ORDER BY id",
                null,
                this::mapRow
        );
    }

    @Override
    public Course getById(int id) {
        return queryOne(
                "SELECT id, title FROM courses WHERE id = ?",
                ps -> ps.setInt(1, id),
                this::mapRow
        );
    }

    @Override
    public boolean insert(Course c) {
        int id = executeInsert(
                "INSERT INTO courses (title) VALUES (?)",
                ps -> ps.setString(1, c.getTitle())
        );
        if (id > 0) {
            c.setId(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean update(Course c) {
        return executeUpdate(
                "UPDATE courses SET title = ? WHERE id = ?",
                ps -> {
                    ps.setString(1, c.getTitle());
                    ps.setInt(2, c.getId());
                }
        );
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate(
                "DELETE FROM courses WHERE id = ?",
                ps -> ps.setInt(1, id)
        );
    }
}

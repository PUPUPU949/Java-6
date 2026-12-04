package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EnrollmentDAO extends BaseDAO<Enrollment> {

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        return new Enrollment(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("course_id")
        );
    }

    @Override
    public List<Enrollment> getAll() {
        return queryList(
                "SELECT id, student_id, course_id FROM enrollments ORDER BY id",
                null,
                this::mapRow
        );
    }

    @Override
    public Enrollment getById(int id) {
        return queryOne(
                "SELECT id, student_id, course_id FROM enrollments WHERE id = ?",
                ps -> ps.setInt(1, id),
                this::mapRow
        );
    }

    @Override
    public boolean insert(Enrollment e) {
        int id = executeInsert(
                "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)",
                ps -> {
                    ps.setInt(1, e.getStudentId());
                    ps.setInt(2, e.getCourseId());
                }
        );
        if (id > 0) {
            e.setId(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean update(Enrollment e) {
        return executeUpdate(
                "UPDATE enrollments SET student_id = ?, course_id = ? WHERE id = ?",
                ps -> {
                    ps.setInt(1, e.getStudentId());
                    ps.setInt(2, e.getCourseId());
                    ps.setInt(3, e.getId());
                }
        );
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate(
                "DELETE FROM enrollments WHERE id = ?",
                ps -> ps.setInt(1, id)
        );
    }

    public List<String> getAllDetailed() {
        String sql = "SELECT e.id, s.name AS student_name, s.group_name, c.title AS course_title " +
                "FROM enrollments e " +
                "JOIN students s ON e.student_id = s.id " +
                "JOIN courses c ON e.course_id = c.id " +
                "ORDER BY e.id";
        return queryList(
                sql,
                null,
                rs -> String.format("ID: %-3d | Студент: %-20s (%s) | Курс: %s",
                        rs.getInt("id"),
                        rs.getString("student_name"),
                        rs.getString("group_name"),
                        rs.getString("course_title"))
        );
    }
}

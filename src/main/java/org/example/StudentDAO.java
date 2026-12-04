package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class StudentDAO extends BaseDAO<Student> {

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("group_name")
        );
    }

    @Override
    public List<Student> getAll() {
        return queryList(
                "SELECT id, name, group_name FROM students ORDER BY id",
                null,
                this::mapRow
        );
    }

    @Override
    public Student getById(int id) {
        return queryOne(
                "SELECT id, name, group_name FROM students WHERE id = ?",
                ps -> ps.setInt(1, id),
                this::mapRow
        );
    }

    @Override
    public boolean insert(Student s) {
        int id = executeInsert(
                "INSERT INTO students (name, group_name) VALUES (?, ?)",
                ps -> {
                    ps.setString(1, s.getName());
                    ps.setString(2, s.getGroupName());
                }
        );
        if (id > 0) {
            s.setId(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean update(Student s) {
        return executeUpdate(
                "UPDATE students SET name = ?, group_name = ? WHERE id = ?",
                ps -> {
                    ps.setString(1, s.getName());
                    ps.setString(2, s.getGroupName());
                    ps.setInt(3, s.getId());
                }
        );
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate(
                "DELETE FROM students WHERE id = ?",
                ps -> ps.setInt(1, id)
        );
    }
}

package co.edu.poli.ces3.universitas.repositories;

import co.edu.poli.ces3.universitas.dto.StatusEnum;
import co.edu.poli.ces3.universitas.dto.Subject;
import com.google.gson.JsonObject;

import java.sql.*;
import java.util.Vector;

public class SubjectRepository extends MySQLConnect implements Crud<Subject, String> {

    public SubjectRepository() {}

    // -------------------------------
    // MÉTODO UTIL PARA HASH SHA-256
    // -------------------------------

    private String hash(String input) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -----------------------------------
    // CREATE
    // -----------------------------------
    @Override
    public Subject create(JsonObject jsonDto) {
        Connection cnn = super.connect();
        try {
            Subject s = new Subject();
            s.setCode(jsonDto.get("code").getAsString());

            // Hash al ID generado
            String hashedId = hash(super.generarId());
            s.setId(hashedId);

            s.setDescription(new StringBuilder(jsonDto.get("description").getAsString()));
            s.setName(jsonDto.get("name").getAsString());
            s.setStatus(StatusEnum.ACTIVE);

            String sql = "INSERT INTO subject(id,name,code,description,status) VALUES (?,?,?,?,?)";
            PreparedStatement ps = cnn.prepareStatement(sql);
            ps.setString(1, s.getId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getCode());
            ps.setString(4, s.getDescription().toString());
            ps.setString(5, s.getStatus().toString());
            ps.execute();

            return s;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            super.disconnect();
        }
        return null;
    }

    // -----------------------------------
    // UPDATE
    // -----------------------------------
    @Override
    public void update(Subject subject) {
        Connection cnn = super.connect();
        try {
            String sql = "UPDATE subject SET name = ?, code = ?, description = ?, status = ? WHERE id = ?";
            PreparedStatement ps = cnn.prepareStatement(sql);
            ps.setString(1, subject.getName());
            ps.setString(2, subject.getCode());
            ps.setString(3, subject.getDescription().toString());
            ps.setString(4, subject.getStatus().toString());
            ps.setString(5, subject.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            super.disconnect();
        }
    }

    // -----------------------------------
    // DELETE
    // -----------------------------------
    @Override
    public void delete(String id) {
        Connection cnn = super.connect();
        try {
            String sql = "DELETE FROM subject WHERE id = ?";
            PreparedStatement ps = cnn.prepareStatement(sql);
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            super.disconnect();
        }
    }

    // -----------------------------------
    // FIND ALL
    // -----------------------------------
    @Override
    public Vector<Subject> findAll() {
        Vector<Subject> list = new Vector<>();
        Connection cnn = super.connect();

        try {
            String sql = "SELECT * FROM subject";
            PreparedStatement ps = cnn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Subject s = new Subject();
                s.setId(rs.getString("id"));
                s.setName(rs.getString("name"));
                s.setCode(rs.getString("code"));
                s.setDescription(new StringBuilder(rs.getString("description")));
                s.setStatus(StatusEnum.valueOf(rs.getString("status")));

                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            super.disconnect();
        }
        return list;
    }

    // -----------------------------------
    // FIND BY ID
    // -----------------------------------
    @Override
    public Subject findById(String id) {
        Connection cnn = super.connect();

        try {
            String sql = "SELECT * FROM subject WHERE id = ?";
            PreparedStatement ps = cnn.prepareStatement(sql);
            ps.setString(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Subject s = new Subject();
                s.setId(rs.getString("id"));
                s.setName(rs.getString("name"));
                s.setCode(rs.getString("code"));
                s.setDescription(new StringBuilder(rs.getString("description")));
                s.setStatus(StatusEnum.valueOf(rs.getString("status")));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            super.disconnect();
        }
        return null;
    }
}

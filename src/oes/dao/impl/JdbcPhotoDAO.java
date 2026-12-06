package oes.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import oes.dao.PhotoDAO;
import oes.db.DBConnection;
import oes.exception.DataAccessException;

/** MySQL-backed PhotoDAO: one row per user in user_photos. */
public class JdbcPhotoDAO implements PhotoDAO {

    @Override
    public void save(int userId, byte[] png) {
        String sql = "INSERT INTO user_photos (user_id, image) VALUES (?, ?) "
                   + "ON DUPLICATE KEY UPDATE image = VALUES(image)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setBytes(2, png);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the profile picture.", e);
        }
    }

    @Override
    public Optional<byte[]> find(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT image FROM user_photos WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getBytes(1)) : Optional.<byte[]>empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the profile picture.", e);
        }
    }
}

package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import laundry.model.User;

public class UserDao {

    private static final String SELECT_COLUMNS = "id, username, password, nama, role";
    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = connection;
    }

    /** Mengembalikan user dengan username tersebut, atau null bila tidak ada. */
    public User cariBerdasarkanUsername(String username) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM users WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet hasil = statement.executeQuery()) {
                return hasil.next() ? bacaUser(hasil) : null;
            }
        }
    }

    private User bacaUser(ResultSet hasil) throws SQLException {
        return new User(hasil.getInt("id"), hasil.getString("username"),
                hasil.getString("password"), hasil.getString("nama"),
                hasil.getString("role"));
    }
}

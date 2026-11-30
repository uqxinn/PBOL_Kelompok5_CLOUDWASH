package laundry.service;

import java.sql.SQLException;

import laundry.dao.UserDao;
import laundry.exception.ValidasiException;
import laundry.model.User;
import laundry.util.PasswordHasher;

public class AuthService {

    private static final String PESAN_INPUT_KOSONG = "Username dan password wajib diisi";
    private static final String PESAN_LOGIN_GAGAL = "Username atau password salah";
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String username, char[] password)
            throws SQLException, ValidasiException {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            throw new ValidasiException(PESAN_INPUT_KOSONG);
        }
        String hashInput = PasswordHasher.hash(password);
        User user = userDao.cariBerdasarkanUsername(username.trim());
        if (user == null || !PasswordHasher.cocok(hashInput, user.getPasswordHash())) {
            throw new ValidasiException(PESAN_LOGIN_GAGAL);
        }
        return user.salinTanpaPassword();
    }
}

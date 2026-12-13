package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class UserSqlMapper {
    private UserSqlMapper() {}

    public static List<User> readAll(ResultSet rs) throws SQLException {
        List<User> users = new ArrayList<>();
        while (rs.next()) users.add(read(rs));
        return users;
    }

    public static User read(ResultSet rs) throws SQLException {
        return new User(rs.getString(1), rs.getString(2), rs.getString(3));
    }

    public static void bind(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.id());
        ps.setString(2, user.passwordHash());
        ps.setString(3, user.role());
    }
}

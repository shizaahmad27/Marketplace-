package no.ntnu.aganBackend.utils;

import no.ntnu.aganBackend.utils.JdbcKeyUtil;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JdbcKeyUtilTest {
  @Test
  public void testExecuteUpdateAndReturnKeySuccess() throws SQLException {
    Connection conn = mock(Connection.class);
    PreparedStatement ps = mock(PreparedStatement.class);
    ResultSet rs = mock(ResultSet.class);

    when(ps.executeUpdate()).thenReturn(1);
    when(ps.getGeneratedKeys()).thenReturn(rs);
    when(rs.next()).thenReturn(true);
    when(rs.getLong(1)).thenReturn(42L);

    Long key = JdbcKeyUtil.executeUpdateAndReturnKey(conn, ps);
    assertEquals(42L, key);
  }

  @Test
  public void testExecuteUpdateAndReturnKeyNoRowsAffected() throws SQLException {
    Connection conn = mock(Connection.class);
    PreparedStatement ps = mock(PreparedStatement.class);
    when(ps.executeUpdate()).thenReturn(0);

    SQLException thrown = assertThrows(SQLException.class, () ->
            JdbcKeyUtil.executeUpdateAndReturnKey(conn, ps)
    );
    assertTrue(thrown.getMessage().contains("no rows affected"));
  }

  @Test
  public void testExecuteUpdateAndReturnKeyNoGeneratedKey() throws SQLException {
    Connection conn = mock(Connection.class);
    PreparedStatement ps = mock(PreparedStatement.class);
    ResultSet rs = mock(ResultSet.class);

    when(ps.executeUpdate()).thenReturn(1);
    when(ps.getGeneratedKeys()).thenReturn(rs);
    when(rs.next()).thenReturn(false);

    SQLException thrown = assertThrows(SQLException.class, () ->
            JdbcKeyUtil.executeUpdateAndReturnKey(conn, ps)
    );
    assertTrue(thrown.getMessage().contains("no ID obtained"));
  }
}

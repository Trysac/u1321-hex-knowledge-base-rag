package io.github.trysac.hex_knowledge_base_rag.adapters.outbound.persistence;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/** Hand-written fake JDBC data source for the pgvector adapter tests (no Docker needed). */
final class FakeJdbcDatabase implements DataSource {

  private static final String INSERT =
      "INSERT INTO kb_chunks (id, document_id, position, text, embedding)";

  private final List<Map<String, String>> rows = new ArrayList<>();
  private boolean failConnections;

  void failConnections() {
    failConnections = true;
  }

  List<Map<String, String>> rows() {
    return rows;
  }

  @Override
  public Connection getConnection() throws SQLException {
    if (failConnections) {
      throw new SQLException("no database");
    }
    return (Connection)
        Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[] {Connection.class}, new JdbcHandler());
  }

  @Override
  public Connection getConnection(String username, String password) throws SQLException {
    return getConnection();
  }

  @Override
  public java.io.PrintWriter getLogWriter() {
    return null;
  }

  @Override
  public void setLogWriter(java.io.PrintWriter out) {
    // no-op
  }

  @Override
  public void setLoginTimeout(int seconds) {
    // no-op
  }

  @Override
  public int getLoginTimeout() {
    return 0;
  }

  @Override
  public java.util.logging.Logger getParentLogger() {
    return java.util.logging.Logger.getLogger("fake");
  }

  @Override
  public <T> T unwrap(Class<T> iface) throws SQLException {
    throw new SQLException("not a wrapper");
  }

  @Override
  public boolean isWrapperFor(Class<?> iface) {
    return false;
  }

  private ResultSet resultSet(List<Map<String, String>> data) {
    return (ResultSet)
        Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[] {ResultSet.class}, new RowHandler(data));
  }

  private static Object defaultValue(Class<?> type) {
    if (type == boolean.class) {
      return false;
    }
    if (type == int.class) {
      return 0;
    }
    if (type == long.class) {
      return 0L;
    }
    if (type == double.class) {
      return 0.0;
    }
    if (type == float.class) {
      return 0.0f;
    }
    return null;
  }

  private final class JdbcHandler implements InvocationHandler {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
      return switch (method.getName()) {
        case "createStatement" ->
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {Statement.class},
                new StatementHandler());
        case "prepareStatement" ->
            Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                new PreparedStatementHandler((String) args[0]));
        case "isClosed" -> false;
        default -> defaultValue(method.getReturnType());
      };
    }
  }

  private final class StatementHandler implements InvocationHandler {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
      return switch (method.getName()) {
        case "execute" -> false;
        case "executeQuery" -> resultSet(rows);
        case "getResultSet" -> resultSet(rows);
        case "executeUpdate" -> 0;
        default -> defaultValue(method.getReturnType());
      };
    }
  }

  private final class PreparedStatementHandler implements InvocationHandler {

    private final String sql;
    private final Map<Integer, String> params = new LinkedHashMap<>();

    PreparedStatementHandler(String sql) {
      this.sql = sql;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
      return switch (method.getName()) {
        case "setString", "setInt", "setObject" -> {
          params.put((Integer) args[0], String.valueOf(args[1]));
          yield null;
        }
        case "executeUpdate" -> {
          if (sql.startsWith(INSERT)) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("id", params.get(1));
            row.put("document_id", params.get(2));
            row.put("position", params.get(3));
            row.put("text", params.get(4));
            row.put("embedding", params.get(5));
            rows.add(row);
          }
          yield 1;
        }
        case "executeQuery" -> resultSet(select(sql, params));
        default -> defaultValue(method.getReturnType());
      };
    }
  }

  private List<Map<String, String>> select(String sql, Map<Integer, String> params) {
    if (sql.contains("WHERE id = ?")) {
      List<Map<String, String>> matches = new ArrayList<>();
      for (Map<String, String> row : rows) {
        if (row.get("id").equals(params.get(1))) {
          matches.add(row);
        }
      }
      return matches;
    }
    List<Map<String, String>> scored = new ArrayList<>();
    for (Map<String, String> row : rows) {
      Map<String, String> copy = new LinkedHashMap<>(row);
      copy.put("score", "0.75");
      scored.add(copy);
    }
    return scored;
  }

  private static final class RowHandler implements InvocationHandler {

    private final List<Map<String, String>> data;
    private int index = -1;

    RowHandler(List<Map<String, String>> data) {
      this.data = data;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
      return switch (method.getName()) {
        case "next" -> {
          index++;
          yield index < data.size();
        }
        case "getString" -> data.get(index).get(column(args[0]));
        case "getInt" -> Integer.parseInt(data.get(index).get(column(args[0])));
        case "getDouble" -> Double.parseDouble(data.get(index).get(column(args[0])));
        case "wasNull" -> false;
        default -> defaultValue(method.getReturnType());
      };
    }

    private static String column(Object key) {
      return String.valueOf(key);
    }
  }
}

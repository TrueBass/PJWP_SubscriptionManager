package com.yurtar.subman.db;

import com.yurtar.subman.model.PaymentMethod;
import com.yurtar.subman.model.PaymentMethodType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// payment_methods table in the local database
public class PaymentMethodRepository {

  public List<PaymentMethod> findAll() throws SQLException {
    String sql = "SELECT id, label, type, last_four_digits FROM payment_methods ORDER BY label";
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement(sql);
         ResultSet rs = st.executeQuery()) {
      List<PaymentMethod> methods = new ArrayList<>();
      while (rs.next()) {
        methods.add(new PaymentMethod(
                rs.getObject("id", UUID.class),
                rs.getString("label"),
                PaymentMethodType.valueOf(rs.getString("type")),
                rs.getString("last_four_digits")));
      }
      return methods;
    }
  }

  public void insert(PaymentMethod m) throws SQLException {
    String sql = "INSERT INTO payment_methods (id, label, type, last_four_digits) VALUES (?, ?, ?, ?)";
    try (Connection c = Database.getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
      st.setObject(1, m.id());
      fill(st, m, 2);
      st.executeUpdate();
    }
  }

  public void update(PaymentMethod m) throws SQLException {
    String sql = "UPDATE payment_methods SET label = ?, type = ?, last_four_digits = ? WHERE id = ?";
    try (Connection c = Database.getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
      fill(st, m, 1);
      st.setObject(4, m.id());
      st.executeUpdate();
    }
  }

  public void delete(UUID id) throws SQLException {
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement("DELETE FROM payment_methods WHERE id = ?")) {
      st.setObject(1, id);
      st.executeUpdate();
    }
  }

  // label, type, last digits starting at parameter index `from`
  private static void fill(PreparedStatement st, PaymentMethod m, int from) throws SQLException {
    st.setString(from, m.label());
    st.setString(from + 1, m.type().name());
    st.setString(from + 2, m.lastFourDigits());
  }
}

package com.yurtar.subman.db;

import com.yurtar.subman.model.BillingCycle;
import com.yurtar.subman.model.Subscription;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// subscriptions table in the local database
public class SubscriptionRepository {

  private static final String COLUMNS =
          "title, plan, price, billing_cycle, next_billing_date, payment_method_id, color, pinned";

  public List<Subscription> findAll() throws SQLException {
    String sql = "SELECT id, " + COLUMNS + " FROM subscriptions ORDER BY next_billing_date, title";
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement(sql);
         ResultSet rs = st.executeQuery()) {
      List<Subscription> subs = new ArrayList<>();
      while (rs.next()) {
        subs.add(new Subscription(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("plan"),
                rs.getBigDecimal("price"),
                BillingCycle.valueOf(rs.getString("billing_cycle")),
                rs.getDate("next_billing_date").toLocalDate(),
                rs.getObject("payment_method_id", UUID.class),
                rs.getString("color"),
                rs.getBoolean("pinned")));
      }
      return subs;
    }
  }

  public void insert(Subscription s) throws SQLException {
    String sql = "INSERT INTO subscriptions (" + COLUMNS + ", id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection c = Database.getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
      fill(st, s);
      st.executeUpdate();
    }
  }

  public void update(Subscription s) throws SQLException {
    String sql = "UPDATE subscriptions SET title = ?, plan = ?, price = ?, billing_cycle = ?, "
            + "next_billing_date = ?, payment_method_id = ?, color = ?, pinned = ? WHERE id = ?";
    try (Connection c = Database.getConnection(); PreparedStatement st = c.prepareStatement(sql)) {
      fill(st, s);
      st.executeUpdate();
    }
  }

  public void delete(UUID id) throws SQLException {
    try (Connection c = Database.getConnection();
         PreparedStatement st = c.prepareStatement("DELETE FROM subscriptions WHERE id = ?")) {
      st.setObject(1, id);
      st.executeUpdate();
    }
  }

  // the 8 columns in COLUMNS order, then the id (last in both INSERT and UPDATE)
  private static void fill(PreparedStatement st, Subscription s) throws SQLException {
    st.setString(1, s.title());
    st.setString(2, s.plan());
    st.setBigDecimal(3, s.price());
    st.setString(4, s.billingCycle().name());
    st.setDate(5, Date.valueOf(s.nextBillingDate()));
    st.setObject(6, s.paymentMethodId());
    st.setString(7, s.color());
    st.setBoolean(8, s.pinned());
    st.setObject(9, s.id());
  }
}

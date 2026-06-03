package medicineavailabilityfinder;

import medicineavailabilityfinder.Medicine;
import medicineavailabilityfinder.Pharmacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    // MEDICINE OPERATIONS

    public List<Medicine> searchByName(String keyword) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE LOWER(name) LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapMedicine(rs));
        } catch (SQLException e) {
            System.err.println("searchByName error: " + e.getMessage());
        }
        return list;
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapMedicine(rs));
        } catch (SQLException e) {
            System.err.println("getAllMedicines error: " + e.getMessage());
        }
        return list;
    }

    public List<Medicine> getByCategory(String category) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE category = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapMedicine(rs));
        } catch (SQLException e) {
            System.err.println("getByCategory error: " + e.getMessage());
        }
        return list;
    }

    public boolean addMedicine(Medicine m) {
        String sql = "INSERT INTO medicines (name, category, manufacturer, price, quantity, expiry_date, description) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCategory());
            ps.setString(3, m.getManufacturer());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setString(6, m.getExpiryDate());
            ps.setString(7, m.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("addMedicine error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateMedicine(Medicine m) {
        String sql = "UPDATE medicines SET name=?, category=?, manufacturer=?, price=?, quantity=?, expiry_date=?, description=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCategory());
            ps.setString(3, m.getManufacturer());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setString(6, m.getExpiryDate());
            ps.setString(7, m.getDescription());
            ps.setInt(8, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("updateMedicine error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteMedicine(int id) {
        String sql = "DELETE FROM medicines WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("deleteMedicine error: " + e.getMessage());
            return false;
        }
    }

    public List<String> getCategories() {
        List<String> cats = new ArrayList<>();
        cats.add("All");
        String sql = "SELECT DISTINCT category FROM medicines ORDER BY category";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cats.add(rs.getString("category"));
        } catch (SQLException e) {
            System.err.println("getCategories error: " + e.getMessage());
        }
        return cats;
    }

    // PHARMACY OPERATIONS

    public List<Pharmacy> getPharmaciesForMedicine(int medicineId) {
        List<Pharmacy> list = new ArrayList<>();
        String sql = "SELECT p.* FROM pharmacies p " +
                     "JOIN pharmacy_stock ps ON p.id = ps.pharmacy_id " +
                     "WHERE ps.medicine_id = ? AND ps.stock_qty > 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapPharmacy(rs));
        } catch (SQLException e) {
            System.err.println("getPharmaciesForMedicine error: " + e.getMessage());
        }
        return list;
    }

    public List<Pharmacy> getAllPharmacies() {
        List<Pharmacy> list = new ArrayList<>();
        String sql = "SELECT * FROM pharmacies ORDER BY area, name";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapPharmacy(rs));
        } catch (SQLException e) {
            System.err.println("getAllPharmacies error: " + e.getMessage());
        }
        return list;
    }

    // ADMIN AUTH

    public boolean validateAdmin(String username, String password) {
        String sql = "SELECT * FROM admin_users WHERE username=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("validateAdmin error: " + e.getMessage());
            return false;
        }
    }

    // HELPERS

    private Medicine mapMedicine(ResultSet rs) throws SQLException {
        return new Medicine(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("manufacturer"),
            rs.getDouble("price"),
            rs.getInt("quantity"),
            rs.getString("expiry_date"),
            rs.getString("description")
        );
    }

    private Pharmacy mapPharmacy(ResultSet rs) throws SQLException {
        return new Pharmacy(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getString("phone"),
            rs.getString("area"),
            rs.getString("open_hours")
        );
    }
}
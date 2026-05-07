package service;

import database.DatabaseConnection;
import model.Vehicule;

import java.sql.*;
import java.util.ArrayList;

public class VehiculeService {

    public Vehicule ajouterVehicule(String immat, String marque,
                                    String modele, boolean leasing,
                                    boolean estNeuf, double valNeuf,
                                    double valVenale) throws SQLException {

        String sql = "INSERT INTO vehicules "
                + "(immatriculation, marque, modele, leasing, "
                + "est_neuf, valeur_a_neuf, valeur_venale) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, immat);
        ps.setString(2, marque);
        ps.setString(3, modele);
        ps.setBoolean(4, leasing);
        ps.setBoolean(5, estNeuf);
        ps.setDouble(6, valNeuf);
        ps.setDouble(7, valVenale);
        ps.executeUpdate();

        return new Vehicule(immat, marque, modele,
                leasing, estNeuf, valNeuf, valVenale);
    }

    public ArrayList<Vehicule> getTousLesVehicules() throws SQLException {
        ArrayList<Vehicule> vehicules = new ArrayList<>();
        String sql = "SELECT * FROM vehicules";

        Connection conn = DatabaseConnection.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            vehicules.add(new Vehicule(
                    rs.getString("immatriculation"),
                    rs.getString("marque"),
                    rs.getString("modele"),
                    rs.getBoolean("leasing"),
                    rs.getBoolean("est_neuf"),
                    rs.getDouble("valeur_a_neuf"),
                    rs.getDouble("valeur_venale")
            ));
        }
        return vehicules;
    }

    public Vehicule chercherParImmat(String immat) throws SQLException {
        String sql = "SELECT * FROM vehicules WHERE immatriculation = ?";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, immat);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Vehicule(
                    rs.getString("immatriculation"),
                    rs.getString("marque"),
                    rs.getString("modele"),
                    rs.getBoolean("leasing"),
                    rs.getBoolean("est_neuf"),
                    rs.getDouble("valeur_a_neuf"),
                    rs.getDouble("valeur_venale")
            );
        }
        return null;
    }

    // ← NOUVEAU : Supprimer un véhicule
    public boolean supprimerVehicule(String immat) throws SQLException {
        String sql = "DELETE FROM vehicules WHERE immatriculation = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, immat);
        return ps.executeUpdate() > 0;
    }

    // ← NOUVEAU : Modifier un véhicule
    public boolean modifierVehicule(String immat, String marque, String modele,
                                    boolean leasing, boolean estNeuf,
                                    double valNeuf, double valVenale) throws SQLException {
        String sql = "UPDATE vehicules SET marque=?, modele=?, leasing=?, est_neuf=?, "
                + "valeur_a_neuf=?, valeur_venale=? WHERE immatriculation=?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, marque);
        ps.setString(2, modele);
        ps.setBoolean(3, leasing);
        ps.setBoolean(4, estNeuf);
        ps.setDouble(5, valNeuf);
        ps.setDouble(6, valVenale);
        ps.setString(7, immat);
        return ps.executeUpdate() > 0;
    }
}
package service;

import database.DatabaseConnection;
import model.Client;

import java.sql.*;
import java.util.ArrayList;

public class ClientService {

    // Ajouter un client en base
    public Client ajouterClient(String nom, String email,
                                String telephone, String adresse)
            throws SQLException {

        String sql = "INSERT INTO utilisateurs "
                + "(type, nom, email, telephone, adresse) "
                + "VALUES ('CLIENT', ?, ?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, nom);
        ps.setString(2, email);
        ps.setString(3, telephone);
        ps.setString(4, adresse);
        ps.executeUpdate();

        // Récupérer l'id généré par MySQL
        ResultSet rs = ps.getGeneratedKeys();
        int id = 0;
        if (rs.next()) { id = rs.getInt(1); }

        return new Client(id, nom, email, telephone, adresse);
    }

    // Chercher un client par son id
    public Client chercherParId(int id) throws SQLException {
        String sql = "SELECT * FROM utilisateurs "
                + "WHERE type = 'CLIENT' AND id = ?";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Client(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("email"),
                    rs.getString("telephone"),
                    rs.getString("adresse")
            );
        }
        return null;
    }

    // Récupérer tous les clients
    public ArrayList<Client> getTousLesClients() throws SQLException {
        ArrayList<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE type = 'CLIENT'";

        Connection conn = DatabaseConnection.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            clients.add(new Client(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("email"),
                    rs.getString("telephone"),
                    rs.getString("adresse")
            ));
        }
        return clients;
    }

    // Supprimer un client
    public boolean supprimerClient(int id) throws SQLException {
        String sql = "DELETE FROM utilisateurs WHERE id = ? AND type = 'CLIENT'";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    // Chercher par nom
    public Client chercherParNom(String nom) throws SQLException {
        String sql = "SELECT * FROM utilisateurs "
                + "WHERE type = 'CLIENT' AND nom = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, nom);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Client(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("email"),
                    rs.getString("telephone"),
                    rs.getString("adresse")
            );
        }
        return null;
    }
}
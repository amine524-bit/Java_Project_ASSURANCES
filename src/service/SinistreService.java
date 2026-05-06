package service;

import database.DatabaseConnection;
import model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class SinistreService {

    // Ajouter un sinistre en base
    public Sinistre ajouterSinistre(Contrat contrat, String description)
            throws SQLException {
        String sql = "INSERT INTO sinistres (description, date_sin, contrat_id) "
                + "VALUES (?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, description);
        ps.setDate(2, Date.valueOf(LocalDate.now()));
        ps.setInt(3, contrat.getId());
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        Sinistre sinistre = new Sinistre(contrat, description);
        if (rs.next()) { sinistre.setId(rs.getInt(1)); }

        return sinistre;
    }

    // Récupérer les sinistres d'un contrat
    public ArrayList<Sinistre> getSinistresParContrat(Contrat contrat)
            throws SQLException {
        ArrayList<Sinistre> sinistres = new ArrayList<>();
        String sql = "SELECT * FROM sinistres WHERE contrat_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, contrat.getId());
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            sinistres.add(new Sinistre(
                    rs.getInt("id"),
                    contrat,
                    rs.getString("description"),
                    rs.getDate("date_sin").toLocalDate()
            ));
        }
        return sinistres;
    }
}
package service;

import database.DatabaseConnection;
import model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class PaiementService {

    // Enregistrer un paiement en base
    public Paiement effectuerPaiement(Contrat contrat, double montant)
            throws Exception {
        Paiement paiement = new Paiement(contrat);
        paiement.payer(montant);

        String sql = "INSERT INTO paiements (contrat_id, montant, date_paie) "
                + "VALUES (?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);

        ps.setInt(1, contrat.getId());
        ps.setDouble(2, montant);
        ps.setDate(3, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) { paiement.setId(rs.getInt(1)); }

        return paiement;
    }

    // Récupérer les paiements d'un contrat
    public ArrayList<Paiement> getPaiementsParContrat(Contrat contrat)
            throws SQLException {
        ArrayList<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiements WHERE contrat_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, contrat.getId());
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            paiements.add(new Paiement(
                    rs.getInt("id"),
                    contrat,
                    rs.getDouble("montant"),
                    rs.getDate("date_paie").toLocalDate()
            ));
        }
        return paiements;
    }
}